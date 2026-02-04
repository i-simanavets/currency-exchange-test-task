package com.gravityguild.currencyexchange.service;

import com.gravityguild.currencyexchange.dto.TrendResponse;
import com.gravityguild.currencyexchange.entity.ExchangeRate;
import com.gravityguild.currencyexchange.exception.ExchangeRateException;
import com.gravityguild.currencyexchange.exception.ResourceNotFoundException;
import com.gravityguild.currencyexchange.repository.CurrencyRepository;
import com.gravityguild.currencyexchange.repository.ExchangeRateRepository;
import com.gravityguild.currencyexchange.util.PeriodParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrendsService {

    private final ExchangeRateRepository exchangeRateRepository;
    private final CurrencyRepository currencyRepository;
    
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Transactional(readOnly = true)
    public TrendResponse getTrend(String from, String to, String period) {
        validateCurrency(from);
        validateCurrency(to);

        String baseCurrency = from.toUpperCase();
        String targetCurrency = to.toUpperCase();

        // Parse period and get start time
        LocalDateTime startTime = PeriodParser.parseAndCalculateStartTime(period);
        LocalDateTime now = LocalDateTime.now();

        // Get current (latest) rate
        ExchangeRate currentRate = exchangeRateRepository
                .findTopByBaseCurrencyAndTargetCurrencyOrderByTimestampDesc(baseCurrency, targetCurrency)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Current exchange rate not found for %s/%s", from, to)));

        // Get historical rate (earliest rate after the start time)
        ExchangeRate previousRate = exchangeRateRepository
                .findEarliestRateAfter(baseCurrency, targetCurrency, startTime)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Historical exchange rate not found for %s/%s in period %s", 
                                from, to, period)));

        // Calculate percentage change
        BigDecimal changePercentage = calculatePercentageChange(
                previousRate.getRate(), currentRate.getRate());

        return TrendResponse.builder()
                .from(baseCurrency)
                .to(targetCurrency)
                .period(period.toUpperCase())
                .previousRate(previousRate.getRate())
                .currentRate(currentRate.getRate())
                .changePercentage(changePercentage)
                .previousTimestamp(previousRate.getTimestamp().format(FORMATTER))
                .currentTimestamp(currentRate.getTimestamp().format(FORMATTER))
                .build();
    }

    private BigDecimal calculatePercentageChange(BigDecimal oldValue, BigDecimal newValue) {
        if (oldValue.compareTo(BigDecimal.ZERO) == 0) {
            throw new ExchangeRateException("Cannot calculate percentage change from zero");
        }

        // Formula: ((newValue - oldValue) / oldValue) * 100
        return newValue.subtract(oldValue)
                .divide(oldValue, 6, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void validateCurrency(String currencyCode) {
        if (!currencyRepository.existsByCode(currencyCode.toUpperCase())) {
            throw new ResourceNotFoundException("Currency not found: " + currencyCode);
        }
    }
}
