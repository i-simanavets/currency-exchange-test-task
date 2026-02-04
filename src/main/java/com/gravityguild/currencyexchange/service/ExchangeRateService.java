package com.gravityguild.currencyexchange.service;

import com.gravityguild.currencyexchange.dto.ExchangeRateResponse;
import com.gravityguild.currencyexchange.entity.Currency;
import com.gravityguild.currencyexchange.entity.ExchangeRate;
import com.gravityguild.currencyexchange.exception.ExchangeRateException;
import com.gravityguild.currencyexchange.exception.ResourceNotFoundException;
import com.gravityguild.currencyexchange.provider.AggregatedRateProvider;
import com.gravityguild.currencyexchange.repository.CurrencyRepository;
import com.gravityguild.currencyexchange.repository.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateService {

    private final ExchangeRateRepository exchangeRateRepository;
    private final CurrencyRepository currencyRepository;
    private final CacheService cacheService;
    private final AggregatedRateProvider aggregatedRateProvider;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Transactional(readOnly = true)
    public ExchangeRateResponse getExchangeRate(String from, String to, BigDecimal amount) {
        validateCurrency(from);
        validateCurrency(to);

        if (from.equalsIgnoreCase(to)) {
            return buildResponse(from, to, BigDecimal.ONE, amount, LocalDateTime.now());
        }

        // Try to get rate from cache first
        Optional<BigDecimal> cachedRate = cacheService.getRate(from.toUpperCase(), to.toUpperCase());
        
        if (cachedRate.isPresent()) {
            log.debug("Using cached rate for {}/{}", from, to);
            ExchangeRate latestRate = exchangeRateRepository
                    .findTopByBaseCurrencyAndTargetCurrencyOrderByTimestampDesc(
                            from.toUpperCase(), to.toUpperCase())
                    .orElse(null);
            
            LocalDateTime timestamp = latestRate != null ? latestRate.getTimestamp() : LocalDateTime.now();
            return buildResponse(from, to, cachedRate.get(), amount, timestamp);
        }

        // Get from database
        ExchangeRate latestRate = exchangeRateRepository
                .findTopByBaseCurrencyAndTargetCurrencyOrderByTimestampDesc(
                        from.toUpperCase(), to.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Exchange rate not found for %s/%s", from, to)));

        // Store in cache
        cacheService.storeRate(from.toUpperCase(), to.toUpperCase(), latestRate.getRate());

        return buildResponse(from, to, latestRate.getRate(), amount, latestRate.getTimestamp());
    }

    @Transactional
    public void refreshExchangeRates() {
        log.info("Starting exchange rates refresh");

        List<Currency> activeCurrencies = currencyRepository.findAllByActiveTrue();
        
        if (activeCurrencies.isEmpty()) {
            log.warn("No active currencies found");
            return;
        }

        int totalSaved = 0;
        for (Currency baseCurrency : activeCurrencies) {
            try {
                Map<String, BigDecimal> rates = aggregatedRateProvider
                        .fetchAggregatedRates(baseCurrency.getCode());

                if (!rates.isEmpty()) {
                    saveRates(baseCurrency.getCode(), rates);
                    cacheService.storeRates(baseCurrency.getCode(), rates);
                    totalSaved += rates.size();
                }
            } catch (Exception e) {
                log.error("Failed to refresh rates for {}: {}", baseCurrency.getCode(), e.getMessage());
            }
        }

        log.info("Exchange rates refresh completed. Saved {} rates", totalSaved);
    }

    @Transactional
    public void saveRates(String baseCurrency, Map<String, BigDecimal> rates) {
        LocalDateTime timestamp = LocalDateTime.now();
        
        List<ExchangeRate> exchangeRates = rates.entrySet().stream()
                .filter(entry -> currencyRepository.existsByCode(entry.getKey()))
                .map(entry -> ExchangeRate.builder()
                        .baseCurrency(baseCurrency.toUpperCase())
                        .targetCurrency(entry.getKey().toUpperCase())
                        .rate(entry.getValue())
                        .timestamp(timestamp)
                        .provider("aggregated")
                        .build())
                .toList();

        exchangeRateRepository.saveAll(exchangeRates);
        log.info("Saved {} exchange rates for base currency {}", exchangeRates.size(), baseCurrency);
    }

    private void validateCurrency(String currencyCode) {
        if (!currencyRepository.existsByCode(currencyCode.toUpperCase())) {
            throw new ResourceNotFoundException("Currency not found: " + currencyCode);
        }
    }

    private ExchangeRateResponse buildResponse(String from, String to, BigDecimal rate, 
                                              BigDecimal amount, LocalDateTime timestamp) {
        BigDecimal convertedAmount = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        
        return ExchangeRateResponse.builder()
                .from(from.toUpperCase())
                .to(to.toUpperCase())
                .rate(rate)
                .amount(amount)
                .convertedAmount(convertedAmount)
                .timestamp(timestamp.format(FORMATTER))
                .build();
    }
}
