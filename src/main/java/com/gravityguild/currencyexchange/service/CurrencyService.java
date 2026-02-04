package com.gravityguild.currencyexchange.service;

import com.gravityguild.currencyexchange.dto.CurrencyDto;
import com.gravityguild.currencyexchange.entity.Currency;
import com.gravityguild.currencyexchange.exception.ResourceAlreadyExistsException;
import com.gravityguild.currencyexchange.exception.ResourceNotFoundException;
import com.gravityguild.currencyexchange.repository.CurrencyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CurrencyService {

    private final CurrencyRepository currencyRepository;

    @Transactional(readOnly = true)
    public List<CurrencyDto> getAllCurrencies() {
        return currencyRepository.findAllByActiveTrue().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CurrencyDto getCurrencyByCode(String code) {
        Currency currency = currencyRepository.findByCode(code.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found with code: " + code));
        return convertToDto(currency);
    }

    @Transactional
    public CurrencyDto addCurrency(String code) {
        String upperCode = code.toUpperCase();
        
        if (currencyRepository.existsByCode(upperCode)) {
            throw new ResourceAlreadyExistsException("Currency already exists with code: " + upperCode);
        }

        Currency currency = Currency.builder()
                .code(upperCode)
                .name(getCurrencyName(upperCode))
                .symbol(getCurrencySymbol(upperCode))
                .active(true)
                .build();

        Currency savedCurrency = currencyRepository.save(currency);
        log.info("Added new currency: {}", upperCode);

        return convertToDto(savedCurrency);
    }

    private CurrencyDto convertToDto(Currency currency) {
        return CurrencyDto.builder()
                .id(currency.getId())
                .code(currency.getCode())
                .name(currency.getName())
                .symbol(currency.getSymbol())
                .active(currency.getActive())
                .build();
    }

    private String getCurrencyName(String code) {
        // Simple mapping - in production, use a comprehensive currency service
        return switch (code) {
            case "USD" -> "US Dollar";
            case "EUR" -> "Euro";
            case "GBP" -> "British Pound Sterling";
            case "JPY" -> "Japanese Yen";
            case "CHF" -> "Swiss Franc";
            case "CAD" -> "Canadian Dollar";
            case "AUD" -> "Australian Dollar";
            case "NZD" -> "New Zealand Dollar";
            case "CNY" -> "Chinese Yuan";
            case "INR" -> "Indian Rupee";
            default -> code;
        };
    }

    private String getCurrencySymbol(String code) {
        // Simple mapping - in production, use a comprehensive currency service
        return switch (code) {
            case "USD" -> "$";
            case "EUR" -> "€";
            case "GBP" -> "£";
            case "JPY" -> "¥";
            case "CHF" -> "CHF";
            case "CAD" -> "C$";
            case "AUD" -> "A$";
            case "NZD" -> "NZ$";
            case "CNY" -> "¥";
            case "INR" -> "₹";
            default -> code;
        };
    }
}
