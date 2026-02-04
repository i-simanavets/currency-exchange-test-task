package com.gravityguild.currencyexchange.provider;

import com.gravityguild.currencyexchange.client.MockProvider2Client;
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
public class MockProvider2 implements ExchangeRateProvider {

    private final MockProvider2Client mockProvider2Client;

    @Value("${exchange-rate-providers.mock-provider-2.enabled:true}")
    private boolean enabled;

    @Override
    public String getProviderName() {
        return "mock-provider-2";
    }

    @Override
    public Map<String, BigDecimal> fetchRates(String baseCurrency) throws Exception {
        try {
            ExternalRatesResponse response = mockProvider2Client.getRates(baseCurrency);
            
            return Optional.ofNullable(response)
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
