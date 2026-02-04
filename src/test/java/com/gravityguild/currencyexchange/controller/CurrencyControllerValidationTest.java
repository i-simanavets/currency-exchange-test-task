package com.gravityguild.currencyexchange.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gravityguild.currencyexchange.dto.CurrencyDto;
import com.gravityguild.currencyexchange.service.CurrencyService;
import com.gravityguild.currencyexchange.service.ExchangeRateService;
import com.gravityguild.currencyexchange.service.TrendsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CurrencyController.class)
@Import(TestSecurityConfig.class)
@DisplayName("CurrencyController Validation Tests")
class CurrencyControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CurrencyService currencyService;

    @MockBean
    private ExchangeRateService exchangeRateService;

    @MockBean
    private TrendsService trendsService;

    @Test
    @DisplayName("Should return 200 when getting all currencies without authentication")
    void getAllCurrencies_WithoutAuth_ShouldReturn200() throws Exception {
        // Given
        List<CurrencyDto> currencies = Arrays.asList(
                CurrencyDto.builder().id(1L).code("USD").name("US Dollar").build(),
                CurrencyDto.builder().id(2L).code("EUR").name("Euro").build()
        );
        when(currencyService.getAllCurrencies()).thenReturn(currencies);

        // When & Then
        mockMvc.perform(get("/api/v1/currencies"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should return 400 when currency code is missing")
    void addCurrency_WithMissingCode_ShouldReturn400() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/currencies")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should return 400 when currency code is too short")
    void addCurrency_WithShortCode_ShouldReturn400() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/currencies")
                        .param("currency", "US")
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should return 400 when currency code is too long")
    void addCurrency_WithLongCode_ShouldReturn400() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/currencies")
                        .param("currency", "USDD")
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should return 400 when currency code contains invalid characters")
    void addCurrency_WithInvalidChars_ShouldReturn400() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/currencies")
                        .param("currency", "US1")
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Should return 200 when adding valid currency")
    void addCurrency_WithValidCode_ShouldReturn200() throws Exception {
        // Given
        CurrencyDto currency = CurrencyDto.builder()
                .id(1L)
                .code("CAD")
                .name("Canadian Dollar")
                .build();
        when(currencyService.addCurrency(anyString())).thenReturn(currency);

        // When & Then
        mockMvc.perform(post("/api/v1/currencies")
                        .param("currency", "CAD")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("CAD"));
    }

    @Test
    @DisplayName("Should return 400 when amount is zero")
    void getExchangeRate_WithZeroAmount_ShouldReturn400() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/currencies/exchange-rates")
                        .param("amount", "0")
                        .param("from", "USD")
                        .param("to", "EUR"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when amount is negative")
    void getExchangeRate_WithNegativeAmount_ShouldReturn400() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/currencies/exchange-rates")
                        .param("amount", "-10")
                        .param("from", "USD")
                        .param("to", "EUR"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when from currency is missing")
    void getExchangeRate_WithMissingFrom_ShouldReturn400() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/currencies/exchange-rates")
                        .param("amount", "100")
                        .param("to", "EUR"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 400 when to currency is missing")
    void getExchangeRate_WithMissingTo_ShouldReturn400() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/currencies/exchange-rates")
                        .param("amount", "100")
                        .param("from", "USD"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = {"ADMIN", "PREMIUM_USER"})
    @DisplayName("Should return 400 when period format is invalid")
    void getTrend_WithInvalidPeriod_ShouldReturn400() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/currencies/trends")
                        .param("from", "USD")
                        .param("to", "EUR")
                        .param("period", "invalid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Should return 403 when user without proper role tries to access trends")
    void getTrend_WithUserRole_ShouldReturn403() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/currencies/trends")
                        .param("from", "USD")
                        .param("to", "EUR")
                        .param("period", "12H"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Should return 403 when user tries to add currency")
    void addCurrency_WithUserRole_ShouldReturn403() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/currencies")
                        .param("currency", "CAD")
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }
}
