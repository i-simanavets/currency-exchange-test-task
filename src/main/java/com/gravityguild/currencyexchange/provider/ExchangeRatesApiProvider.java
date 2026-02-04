package com.gravityguild.currencyexchange.provider;

import com.gravityguild.currencyexchange.client.ExchangeRatesApiClient;
import com.gravityguild.currencyexchange.client.dto.ExternalRatesResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExchangeRatesApiProvider implements ExchangeRateProvider {

    private final ExchangeRatesApiClient exchangeRatesApiClient;

    @Value("${exchange-rate-providers.exchangerates.api-key}")
    private String apiKey;

    @Value("${exchange-rate-providers.exchangerates.enabled:false}")
    private boolean enabled;

    @Override
    public String getProviderName() {
        return "exchangeratesapi.io";
    }

    @Override
    public Map<String, BigDecimal> fetchRates(String baseCurrency) throws Exception {
        try {
            ExternalRatesResponse response = exchangeRatesApiClient.getLatestRates(apiKey, baseCurrency);
            
            return Optional.ofNullable(response)
                    .filter(r -> Boolean.TRUE.equals(r.getSuccess()))
                    .map(ExternalRatesResponse::getRates)
                    .orElseThrow(() -> new Exception("Failed to fetch rates from " + getProviderName()));
        } catch (Exception e) {
            log.error("Error fetching rates from {}: {}", getProviderName(), e.getMessage());
            throw e;
        }
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
