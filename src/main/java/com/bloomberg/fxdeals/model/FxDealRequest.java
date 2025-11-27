package com.bloomberg.fxdeals.model;

import com.bloomberg.fxdeals.validation.ValidCurrency;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for FX Deal import requests.
 * 
 * <p>This class includes comprehensive validation annotations to ensure
 * data integrity before persisting to the database.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FxDealRequest {

    @NotBlank(message = "Deal Unique ID must not be blank")
    @Size(max = 255, message = "Deal Unique ID must not exceed 255 characters")
    private String dealUniqueId;

    @NotBlank(message = "From Currency ISO Code must not be blank")
    @Size(min = 3, max = 3, message = "From Currency ISO Code must be exactly 3 characters")
    @ValidCurrency(message = "From Currency ISO Code must be a valid ISO 4217 currency code")
    private String fromCurrencyIsoCode;

    @NotBlank(message = "To Currency ISO Code must not be blank")
    @Size(min = 3, max = 3, message = "To Currency ISO Code must be exactly 3 characters")
    @ValidCurrency(message = "To Currency ISO Code must be a valid ISO 4217 currency code")
    private String toCurrencyIsoCode;

    @NotNull(message = "Deal Timestamp must not be null")
    @PastOrPresent(message = "Deal Timestamp cannot be in the future")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    private LocalDateTime dealTimestamp;

    @NotNull(message = "Deal Amount must not be null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Deal Amount must be greater than zero")
    @Digits(integer = 15, fraction = 4, message = "Deal Amount must have at most 15 integer digits and 4 decimal places")
    private BigDecimal dealAmount;

    /**
     * Validates that from and to currencies are different.
     * This is a business rule validation.
     * 
     * @return true if currencies are valid
     */
    public boolean areCurrenciesDifferent() {
        if (fromCurrencyIsoCode == null || toCurrencyIsoCode == null) {
            return true; // Let @NotBlank handle null validation
        }
        return !fromCurrencyIsoCode.equalsIgnoreCase(toCurrencyIsoCode);
    }
}
