package com.bloomberg.fxdeals.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Currency;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Validator implementation for ISO 4217 currency codes.
 * 
 * <p>This validator checks if a given string represents a valid ISO 4217 currency code
 * by comparing it against Java's built-in Currency class which maintains the official
 * ISO 4217 currency list.</p>
 */
public class CurrencyValidator implements ConstraintValidator<ValidCurrency, String> {

    private static final Set<String> VALID_CURRENCY_CODES;

    static {
        // Initialize with all available ISO 4217 currency codes
        VALID_CURRENCY_CODES = Currency.getAvailableCurrencies()
                .stream()
                .map(Currency::getCurrencyCode)
                .collect(Collectors.toSet());
    }

    @Override
    public void initialize(ValidCurrency constraintAnnotation) {
        // No initialization needed
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true; // Let @NotBlank handle null validation
        }

        // Check if the currency code exists in the valid set
        return VALID_CURRENCY_CODES.contains(value.toUpperCase());
    }

    /**
     * Gets the set of all valid ISO 4217 currency codes.
     * This is exposed for testing purposes.
     * 
     * @return unmodifiable set of valid currency codes
     */
    public static Set<String> getValidCurrencyCodes() {
        return Set.copyOf(VALID_CURRENCY_CODES);
    }
}
