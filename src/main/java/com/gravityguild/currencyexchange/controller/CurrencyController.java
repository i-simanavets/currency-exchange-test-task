package com.gravityguild.currencyexchange.controller;

import com.gravityguild.currencyexchange.dto.CurrencyDto;
import com.gravityguild.currencyexchange.dto.ExchangeRateResponse;
import com.gravityguild.currencyexchange.dto.TrendResponse;
import com.gravityguild.currencyexchange.service.CurrencyService;
import com.gravityguild.currencyexchange.service.ExchangeRateService;
import com.gravityguild.currencyexchange.service.TrendsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/currencies")
@RequiredArgsConstructor
@Validated
@Tag(name = "Currency Exchange", description = "Currency exchange rate management APIs")
public class CurrencyController {

    private final CurrencyService currencyService;
    private final ExchangeRateService exchangeRateService;
    private final TrendsService trendsService;

    @GetMapping
    @Operation(
            summary = "Get all currencies",
            description = "Retrieve a list of all active currencies. Available to everyone."
    )
    public ResponseEntity<List<CurrencyDto>> getAllCurrencies() {
        List<CurrencyDto> currencies = currencyService.getAllCurrencies();
        return ResponseEntity.ok(currencies);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Add a new currency",
            description = "Add a new currency to the system. Available to ADMIN only."
    )
    public ResponseEntity<CurrencyDto> addCurrency(
            @RequestParam
            @NotBlank(message = "Currency code is required")
            @Size(min = 3, max = 3, message = "Currency code must be exactly 3 characters")
            @Pattern(regexp = "^[A-Z]{3}$", message = "Currency code must contain only uppercase letters")
            @Parameter(description = "Currency code (ISO 4217)", example = "USD")
            String currency) {
        
        CurrencyDto addedCurrency = currencyService.addCurrency(currency);
        return ResponseEntity.ok(addedCurrency);
    }

    @GetMapping("/exchange-rates")
    @Operation(
            summary = "Get exchange rate",
            description = "Get the current exchange rate for converting from one currency to another. Available to everyone."
    )
    public ResponseEntity<ExchangeRateResponse> getExchangeRate(
            @RequestParam
            @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
            @Parameter(description = "Amount to convert", example = "15")
            BigDecimal amount,
            
            @RequestParam
            @NotBlank(message = "Source currency is required")
            @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
            @Parameter(description = "Source currency code", example = "USD")
            String from,
            
            @RequestParam
            @NotBlank(message = "Target currency is required")
            @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
            @Parameter(description = "Target currency code", example = "EUR")
            String to) {
        
        ExchangeRateResponse response = exchangeRateService.getExchangeRate(from, to, amount);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Refresh exchange rates",
            description = "Manually trigger an update of exchange rates from external providers. Available to ADMIN only."
    )
    public ResponseEntity<String> refreshExchangeRates() {
        exchangeRateService.refreshExchangeRates();
        return ResponseEntity.ok("Exchange rates refresh initiated successfully");
    }

    @GetMapping("/trends")
    @PreAuthorize("hasAnyRole('ADMIN', 'PREMIUM_USER')")
    @SecurityRequirement(name = "Bearer Authentication")
    @Operation(
            summary = "Get currency trend",
            description = "Get the percentage change in exchange rate over a specified period. " +
                    "Available to ADMIN and PREMIUM_USER only. Minimum period: 12H."
    )
    public ResponseEntity<TrendResponse> getTrend(
            @RequestParam
            @NotBlank(message = "Source currency is required")
            @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
            @Parameter(description = "Source currency code", example = "USD")
            String from,
            
            @RequestParam
            @NotBlank(message = "Target currency is required")
            @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
            @Parameter(description = "Target currency code", example = "EUR")
            String to,
            
            @RequestParam
            @NotBlank(message = "Period is required")
            @Pattern(regexp = "^\\d+[HDMY]$", 
                    message = "Period format must be <number><unit> (H=hours, D=days, M=months, Y=years)")
            @Parameter(description = "Time period (e.g., 12H, 10D, 3M, 1Y)", example = "12H")
            String period) {
        
        TrendResponse trend = trendsService.getTrend(from, to, period);
        return ResponseEntity.ok(trend);
    }
}
