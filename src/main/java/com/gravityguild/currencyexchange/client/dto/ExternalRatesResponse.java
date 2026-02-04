package com.gravityguild.currencyexchange.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExternalRatesResponse {

    private Boolean success;
    private Long timestamp;
    private String base;
    private Map<String, BigDecimal> rates;
    private String provider;
    private String error;
}
