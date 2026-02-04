package com.gravityguild.currencyexchange.config;

import feign.Retryer;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@Slf4j
public class FeignConfig {

    @Bean
    public Retryer retryer() {
        // Max attempts: 5, Initial interval: 100ms, Max interval: 1000ms, Multiplier: 1.5 (exponential backoff)
        return new Retryer.Default(100L, TimeUnit.SECONDS.toMillis(1), 5);
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return (methodKey, response) -> {
            log.error("Feign error for method: {}, status: {}", methodKey, response.status());
            return new ErrorDecoder.Default().decode(methodKey, response);
        };
    }
}
