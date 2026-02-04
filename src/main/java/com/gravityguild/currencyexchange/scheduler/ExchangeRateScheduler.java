package com.gravityguild.currencyexchange.scheduler;

import com.gravityguild.currencyexchange.service.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateScheduler {

    private final ExchangeRateService exchangeRateService;

    /**
     * Run on application startup
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onStartup() {
        log.info("Application started - running initial exchange rate update");
        try {
            exchangeRateService.refreshExchangeRates();
        } catch (Exception e) {
            log.error("Failed to refresh exchange rates on startup: {}", e.getMessage(), e);
        }
    }

    /**
     * Scheduled task to refresh exchange rates every hour
     * Cron: "0 0 * * * *" = At minute 0 of every hour
     */
    @Scheduled(cron = "${scheduler.exchange-rates.cron:0 0 * * * *}")
    public void refreshExchangeRates() {
        log.info("Starting scheduled exchange rate refresh");
        try {
            exchangeRateService.refreshExchangeRates();
            log.info("Scheduled exchange rate refresh completed successfully");
        } catch (Exception e) {
            log.error("Failed to refresh exchange rates: {}", e.getMessage(), e);
        }
    }
}
