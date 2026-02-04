package com.gravityguild.currencyexchange.provider;

import java.math.BigDecimal;
import java.util.Map;

public interface ExchangeRateProvider {
    
    String getProviderName();
    
    Map<String, BigDecimal> fetchRates(String baseCurrency) throws Exception;
    
    boolean isEnabled();
}
