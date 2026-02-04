package com.gravityguild.currencyexchange.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Currency information")
public class CurrencyDto {

    @Schema(description = "Currency ID", example = "1")
    private Long id;

    @Schema(description = "Currency code", example = "USD")
    private String code;

    @Schema(description = "Currency name", example = "US Dollar")
    private String name;

    @Schema(description = "Currency symbol", example = "$")
    private String symbol;

    @Schema(description = "Active status", example = "true")
    private Boolean active;
}
