package com.bloomberg.fxdeals.validation;

import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CurrencyValidatorTest {

    private CurrencyValidator validator;

    @Mock
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        validator = new CurrencyValidator();
        validator.initialize(null);
    }

    @Test
    void isValid_WithValidCurrency_ShouldReturnTrue() {
        assertTrue(validator.isValid("USD", context));
        assertTrue(validator.isValid("EUR", context));
        assertTrue(validator.isValid("GBP", context));
        assertTrue(validator.isValid("JPY", context));
        assertTrue(validator.isValid("CHF", context));
    }

    @Test
    void isValid_WithLowercaseCurrency_ShouldReturnTrue() {
        assertTrue(validator.isValid("usd", context));
        assertTrue(validator.isValid("eur", context));
    }

    @Test
    void isValid_WithInvalidCurrency_ShouldReturnFalse() {
        assertFalse(validator.isValid("ZZZ", context)); // Not a valid ISO 4217 code
        assertFalse(validator.isValid("ABC", context));
        assertFalse(validator.isValid("123", context));
        assertFalse(validator.isValid("QQQ", context));
    }

    @Test
    void isValid_WithNull_ShouldReturnTrue() {
        // Null handling is delegated to @NotBlank
        assertTrue(validator.isValid(null, context));
    }

    @Test
    void isValid_WithEmptyString_ShouldReturnFalse() {
        assertFalse(validator.isValid("", context));
    }

    @Test
    void isValid_WithTooShortCode_ShouldReturnFalse() {
        assertFalse(validator.isValid("US", context));
    }

    @Test
    void isValid_WithTooLongCode_ShouldReturnFalse() {
        assertFalse(validator.isValid("USDD", context));
    }

    @Test
    void getValidCurrencyCodes_ShouldReturnNonEmptySet() {
        var codes = CurrencyValidator.getValidCurrencyCodes();
        
        assertNotNull(codes);
        assertFalse(codes.isEmpty());
        assertTrue(codes.contains("USD"));
        assertTrue(codes.contains("EUR"));
        assertTrue(codes.contains("GBP"));
        assertTrue(codes.size() > 100); // Should have many currency codes
    }
}
