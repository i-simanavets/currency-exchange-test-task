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
@Schema(description = "Exchange rate response")
public class ExchangeRateResponse {

    @Schema(description = "Source currency", example = "USD")
    private String from;

    @Schema(description = "Target currency", example = "EUR")
    private String to;

    @Schema(description = "Exchange rate", example = "0.912000")
    private BigDecimal rate;

    @Schema(description = "Amount in source currency", example = "15")
    private BigDecimal amount;

    @Schema(description = "Converted amount in target currency", example = "13.68")
    private BigDecimal convertedAmount;

    @Schema(description = "Timestamp of the rate", example = "2026-02-04T10:00:00")
    private String timestamp;
}
