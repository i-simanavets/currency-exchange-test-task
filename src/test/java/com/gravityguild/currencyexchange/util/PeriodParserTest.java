package com.gravityguild.currencyexchange.util;

import com.gravityguild.currencyexchange.exception.ExchangeRateException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("PeriodParser Unit Tests")
class PeriodParserTest {

    @Test
    @DisplayName("Should parse hours correctly")
    void parseHours_ShouldReturnCorrectStartTime() {
        // When
        LocalDateTime startTime = PeriodParser.parseAndCalculateStartTime("24H");
        LocalDateTime expected = LocalDateTime.now().minusHours(24);

        // Then
        assertThat(startTime).isBetween(expected.minusSeconds(5), expected.plusSeconds(5));
    }

    @Test
    @DisplayName("Should parse days correctly")
    void parseDays_ShouldReturnCorrectStartTime() {
        // When
        LocalDateTime startTime = PeriodParser.parseAndCalculateStartTime("7D");
        LocalDateTime expected = LocalDateTime.now().minusDays(7);

        // Then
        assertThat(startTime).isBetween(expected.minusSeconds(5), expected.plusSeconds(5));
    }

    @Test
    @DisplayName("Should parse months correctly")
    void parseMonths_ShouldReturnCorrectStartTime() {
        // When
        LocalDateTime startTime = PeriodParser.parseAndCalculateStartTime("3M");
        LocalDateTime expected = LocalDateTime.now().minusMonths(3);

        // Then
        assertThat(startTime).isBetween(expected.minusSeconds(5), expected.plusSeconds(5));
    }

    @Test
    @DisplayName("Should parse years correctly")
    void parseYears_ShouldReturnCorrectStartTime() {
        // When
        LocalDateTime startTime = PeriodParser.parseAndCalculateStartTime("1Y");
        LocalDateTime expected = LocalDateTime.now().minusYears(1);

        // Then
        assertThat(startTime).isBetween(expected.minusSeconds(5), expected.plusSeconds(5));
    }

    @Test
    @DisplayName("Should handle lowercase period format")
    void parseLowercase_ShouldWorkCorrectly() {
        // When
        LocalDateTime startTime = PeriodParser.parseAndCalculateStartTime("12h");
        LocalDateTime expected = LocalDateTime.now().minusHours(12);

        // Then
        assertThat(startTime).isBetween(expected.minusSeconds(5), expected.plusSeconds(5));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "12", "H12", "12X", "12HH", "abc", "12.5H"})
    @DisplayName("Should throw exception for invalid period formats")
    void parseInvalidFormat_ShouldThrowException(String period) {
        // When & Then
        assertThatThrownBy(() -> PeriodParser.parseAndCalculateStartTime(period))
                .isInstanceOf(ExchangeRateException.class)
                .hasMessageContaining("period");
    }

    @Test
    @DisplayName("Should throw exception for null period")
    void parseNull_ShouldThrowException() {
        // When & Then
        assertThatThrownBy(() -> PeriodParser.parseAndCalculateStartTime(null))
                .isInstanceOf(ExchangeRateException.class)
                .hasMessageContaining("Period cannot be empty");
    }

    @ParameterizedTest
    @ValueSource(strings = {"1H", "5H", "11H"})
    @DisplayName("Should throw exception for periods less than minimum (12H)")
    void parseLessThanMinimum_ShouldThrowException(String period) {
        // When & Then
        assertThatThrownBy(() -> PeriodParser.parseAndCalculateStartTime(period))
                .isInstanceOf(ExchangeRateException.class)
                .hasMessageContaining("Minimum period is 12H");
    }

    @Test
    @DisplayName("Should accept minimum period of 12H")
    void parseMinimumPeriod_ShouldSucceed() {
        // When
        LocalDateTime startTime = PeriodParser.parseAndCalculateStartTime("12H");

        // Then
        assertThat(startTime).isNotNull();
        assertThat(startTime).isBefore(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should accept large period values")
    void parseLargePeriod_ShouldSucceed() {
        // When
        LocalDateTime startTime = PeriodParser.parseAndCalculateStartTime("100Y");
        LocalDateTime expected = LocalDateTime.now().minusYears(100);

        // Then
        assertThat(startTime).isBetween(expected.minusSeconds(5), expected.plusSeconds(5));
    }
}
