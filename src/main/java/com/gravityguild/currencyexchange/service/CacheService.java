package com.gravityguild.currencyexchange.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${cache.rates.ttl:7200}")
    private long cacheTtl;

    private static final String RATES_KEY_PREFIX = "rates:";

    /**
     * Get exchange rate from cache
     */
    public Optional<BigDecimal> getRate(String baseCurrency, String targetCurrency) {
        try {
            String key = RATES_KEY_PREFIX + baseCurrency;
            Object rate = redisTemplate.opsForHash().get(key, targetCurrency);
            
            if (rate != null) {
                log.debug("Cache hit for {}/{}", baseCurrency, targetCurrency);
                return Optional.of(new BigDecimal(rate.toString()));
            }
            
            log.debug("Cache miss for {}/{}", baseCurrency, targetCurrency);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error getting rate from cache: {}", e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Store exchange rate in cache
     */
    public void storeRate(String baseCurrency, String targetCurrency, BigDecimal rate) {
        try {
            String key = RATES_KEY_PREFIX + baseCurrency;
            redisTemplate.opsForHash().put(key, targetCurrency, rate.toString());
            redisTemplate.expire(key, cacheTtl, TimeUnit.SECONDS);
            log.debug("Stored rate in cache: {}/{} = {}", baseCurrency, targetCurrency, rate);
        } catch (Exception e) {
            log.error("Error storing rate in cache: {}", e.getMessage());
        }
    }

    /**
     * Store multiple exchange rates in cache
     */
    public void storeRates(String baseCurrency, Map<String, BigDecimal> rates) {
        try {
            String key = RATES_KEY_PREFIX + baseCurrency;
            
            Map<String, String> stringRates = rates.entrySet().stream()
                    .collect(java.util.stream.Collectors.toMap(
                            Map.Entry::getKey,
                            entry -> entry.getValue().toString()
                    ));
            
            redisTemplate.opsForHash().putAll(key, stringRates);
            redisTemplate.expire(key, cacheTtl, TimeUnit.SECONDS);
            log.info("Stored {} rates in cache for base currency {}", rates.size(), baseCurrency);
        } catch (Exception e) {
            log.error("Error storing rates in cache: {}", e.getMessage());
        }
    }

    /**
     * Get all exchange rates for a base currency
     */
    public Map<Object, Object> getAllRates(String baseCurrency) {
        try {
            String key = RATES_KEY_PREFIX + baseCurrency;
            return redisTemplate.opsForHash().entries(key);
        } catch (Exception e) {
            log.error("Error getting all rates from cache: {}", e.getMessage());
            return java.util.Collections.emptyMap();
        }
    }

    /**
     * Clear all cached rates
     */
    public void clearCache() {
        try {
            redisTemplate.keys(RATES_KEY_PREFIX + "*").forEach(redisTemplate::delete);
            log.info("Cache cleared successfully");
        } catch (Exception e) {
            log.error("Error clearing cache: {}", e.getMessage());
        }
    }

    /**
     * Clear cached rates for a specific base currency
     */
    public void clearCacheForCurrency(String baseCurrency) {
        try {
            String key = RATES_KEY_PREFIX + baseCurrency;
            redisTemplate.delete(key);
            log.info("Cache cleared for currency: {}", baseCurrency);
        } catch (Exception e) {
            log.error("Error clearing cache for currency {}: {}", baseCurrency, e.getMessage());
        }
    }
}
