package com.gravityguild.currencyexchange.provider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AggregatedRateProvider {

    private final List<ExchangeRateProvider> providers;

    public Map<String, BigDecimal> fetchAggregatedRates(String baseCurrency) {
        List<ExchangeRateProvider> enabledProviders = providers.stream()
                .filter(ExchangeRateProvider::isEnabled)
                .collect(Collectors.toList());

        log.info("Fetching rates from {} enabled providers", enabledProviders.size());

        // Fetch rates from all providers in parallel
        List<CompletableFuture<Map<String, BigDecimal>>> futures = enabledProviders.stream()
                .map(provider -> CompletableFuture.supplyAsync(() -> {
                    try {
                        Map<String, BigDecimal> rates = provider.fetchRates(baseCurrency);
                        log.debug("Fetched {} rates from {}", rates.size(), provider.getProviderName());
                        return rates;
                    } catch (Exception e) {
                        log.error("Failed to fetch from {}: {}", provider.getProviderName(), e.getMessage());
                        return Collections.<String, BigDecimal>emptyMap();
                    }
                }))
                .collect(Collectors.toList());

        // Wait for all futures to complete
        CompletableFuture<Void> allOf = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );

        allOf.join();

        // Collect all results
        List<Map<String, BigDecimal>> allRates = futures.stream()
                .map(CompletableFuture::join)
                .filter(map -> !map.isEmpty())
                .collect(Collectors.toList());

        if (allRates.isEmpty()) {
            log.warn("No rates available from any provider");
            return Collections.emptyMap();
        }

        // Calculate median for each currency
        return calculateMedianRates(allRates);
    }

    private Map<String, BigDecimal> calculateMedianRates(List<Map<String, BigDecimal>> allRates) {
        Map<String, List<BigDecimal>> ratesByCurrency = new HashMap<>();

        // Group rates by currency
        for (Map<String, BigDecimal> rates : allRates) {
            rates.forEach((currency, rate) -> 
                ratesByCurrency.computeIfAbsent(currency, k -> new ArrayList<>()).add(rate)
            );
        }

        // Calculate median for each currency
        Map<String, BigDecimal> medianRates = new HashMap<>();
        ratesByCurrency.forEach((currency, rates) -> {
            BigDecimal median = calculateMedian(rates);
            medianRates.put(currency, median);
        });

        log.info("Calculated median rates for {} currencies", medianRates.size());
        return medianRates;
    }

    private BigDecimal calculateMedian(List<BigDecimal> values) {
        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }

        List<BigDecimal> sorted = values.stream()
                .sorted()
                .collect(Collectors.toList());

        int size = sorted.size();
        if (size % 2 == 0) {
            // Even number of elements - average of middle two
            BigDecimal mid1 = sorted.get(size / 2 - 1);
            BigDecimal mid2 = sorted.get(size / 2);
            return mid1.add(mid2).divide(BigDecimal.valueOf(2), 6, RoundingMode.HALF_UP);
        } else {
            // Odd number of elements - middle element
            return sorted.get(size / 2);
        }
    }
}
