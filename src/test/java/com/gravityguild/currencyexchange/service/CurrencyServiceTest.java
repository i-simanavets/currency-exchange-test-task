package com.gravityguild.currencyexchange.service;

import com.gravityguild.currencyexchange.dto.CurrencyDto;
import com.gravityguild.currencyexchange.entity.Currency;
import com.gravityguild.currencyexchange.exception.ResourceAlreadyExistsException;
import com.gravityguild.currencyexchange.exception.ResourceNotFoundException;
import com.gravityguild.currencyexchange.repository.CurrencyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CurrencyService Unit Tests")
class CurrencyServiceTest {

    @Mock
    private CurrencyRepository currencyRepository;

    @InjectMocks
    private CurrencyService currencyService;

    private Currency usdCurrency;
    private Currency eurCurrency;

    @BeforeEach
    void setUp() {
        usdCurrency = Currency.builder()
                .id(1L)
                .code("USD")
                .name("US Dollar")
                .symbol("$")
                .active(true)
                .build();

        eurCurrency = Currency.builder()
                .id(2L)
                .code("EUR")
                .name("Euro")
                .symbol("€")
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Should return all active currencies")
    void getAllCurrencies_ShouldReturnAllActiveCurrencies() {
        // Given
        List<Currency> currencies = Arrays.asList(usdCurrency, eurCurrency);
        when(currencyRepository.findAllByActiveTrue()).thenReturn(currencies);

        // When
        List<CurrencyDto> result = currencyService.getAllCurrencies();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getCode()).isEqualTo("USD");
        assertThat(result.get(1).getCode()).isEqualTo("EUR");
        verify(currencyRepository, times(1)).findAllByActiveTrue();
    }

    @Test
    @DisplayName("Should return currency by code")
    void getCurrencyByCode_WhenCurrencyExists_ShouldReturnCurrency() {
        // Given
        when(currencyRepository.findByCode("USD")).thenReturn(Optional.of(usdCurrency));

        // When
        CurrencyDto result = currencyService.getCurrencyByCode("USD");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("USD");
        assertThat(result.getName()).isEqualTo("US Dollar");
        verify(currencyRepository, times(1)).findByCode("USD");
    }

    @Test
    @DisplayName("Should throw exception when currency not found")
    void getCurrencyByCode_WhenCurrencyNotExists_ShouldThrowException() {
        // Given
        when(currencyRepository.findByCode(anyString())).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> currencyService.getCurrencyByCode("XXX"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Currency not found with code: XXX");
    }

    @Test
    @DisplayName("Should add new currency successfully")
    void addCurrency_WhenCurrencyNotExists_ShouldAddCurrency() {
        // Given
        when(currencyRepository.existsByCode("GBP")).thenReturn(false);
        when(currencyRepository.save(any(Currency.class))).thenReturn(
                Currency.builder()
                        .id(3L)
                        .code("GBP")
                        .name("British Pound Sterling")
                        .symbol("£")
                        .active(true)
                        .build()
        );

        // When
        CurrencyDto result = currencyService.addCurrency("GBP");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("GBP");
        assertThat(result.getName()).isEqualTo("British Pound Sterling");
        verify(currencyRepository, times(1)).existsByCode("GBP");
        verify(currencyRepository, times(1)).save(any(Currency.class));
    }

    @Test
    @DisplayName("Should throw exception when adding existing currency")
    void addCurrency_WhenCurrencyExists_ShouldThrowException() {
        // Given
        when(currencyRepository.existsByCode("USD")).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> currencyService.addCurrency("USD"))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessageContaining("Currency already exists with code: USD");
        
        verify(currencyRepository, times(1)).existsByCode("USD");
        verify(currencyRepository, never()).save(any(Currency.class));
    }

    @Test
    @DisplayName("Should convert lowercase currency code to uppercase")
    void addCurrency_ShouldConvertToUppercase() {
        // Given
        when(currencyRepository.existsByCode("CAD")).thenReturn(false);
        when(currencyRepository.save(any(Currency.class))).thenReturn(
                Currency.builder()
                        .id(4L)
                        .code("CAD")
                        .name("Canadian Dollar")
                        .symbol("C$")
                        .active(true)
                        .build()
        );

        // When
        CurrencyDto result = currencyService.addCurrency("cad");

        // Then
        assertThat(result.getCode()).isEqualTo("CAD");
        verify(currencyRepository, times(1)).existsByCode("CAD");
    }
}
