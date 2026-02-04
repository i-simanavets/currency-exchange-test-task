package com.gravityguild.currencyexchange.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Currency trend response")
public class TrendResponse {

    @Schema(description = "Source currency", example = "USD")
    private String from;

    @Schema(description = "Target currency", example = "EUR")
    private String to;

    @Schema(description = "Period", example = "12H")
    private String period;

    @Schema(description = "Previous rate", example = "0.920000")
    private BigDecimal previousRate;

    @Schema(description = "Current rate", example = "0.912000")
    private BigDecimal currentRate;

    @Schema(description = "Change percentage", example = "-0.87")
    private BigDecimal changePercentage;

    @Schema(description = "Previous timestamp", example = "2026-02-03T22:00:00")
    private String previousTimestamp;

    @Schema(description = "Current timestamp", example = "2026-02-04T10:00:00")
    private String currentTimestamp;
}
