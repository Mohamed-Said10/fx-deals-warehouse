package com.bloomberg.fxdeals.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom validation annotation for ISO 4217 currency codes.
 * 
 * <p>Validates that a string represents a valid ISO 4217 currency code (e.g., USD, EUR, GBP).
 * The validation is performed by the {@link CurrencyValidator} class.</p>
 * 
 * @see CurrencyValidator
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CurrencyValidator.class)
@Documented
public @interface ValidCurrency {
    
    String message() default "Invalid ISO 4217 currency code";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
