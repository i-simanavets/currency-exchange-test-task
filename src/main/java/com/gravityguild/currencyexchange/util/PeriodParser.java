package com.gravityguild.currencyexchange.util;

import com.gravityguild.currencyexchange.exception.ExchangeRateException;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class PeriodParser {

    private static final Pattern PERIOD_PATTERN = Pattern.compile("^(\\d+)([HDMY])$");
    private static final int MIN_HOURS = 12;

    public static LocalDateTime parseAndCalculateStartTime(String period) {
        if (period == null || period.isBlank()) {
            throw new ExchangeRateException("Period cannot be empty");
        }

        Matcher matcher = PERIOD_PATTERN.matcher(period.toUpperCase());
        
        if (!matcher.matches()) {
            throw new ExchangeRateException(
                    "Invalid period format. Expected format: <number><unit> (e.g., 12H, 10D, 3M, 1Y)");
        }

        int value = Integer.parseInt(matcher.group(1));
        String unit = matcher.group(2);

        LocalDateTime startTime = calculateStartTime(value, unit);
        
        // Validate minimum period
        if (startTime.isAfter(LocalDateTime.now().minusHours(MIN_HOURS))) {
            throw new ExchangeRateException(
                    String.format("Minimum period is %dH. Provided: %s", MIN_HOURS, period));
        }

        log.debug("Parsed period {} to start time: {}", period, startTime);
        return startTime;
    }

    private static LocalDateTime calculateStartTime(int value, String unit) {
        LocalDateTime now = LocalDateTime.now();
        
        return switch (unit) {
            case "H" -> now.minusHours(value);
            case "D" -> now.minusDays(value);
            case "M" -> now.minusMonths(value);
            case "Y" -> now.minusYears(value);
            default -> throw new ExchangeRateException("Invalid time unit: " + unit);
        };
    }
}
