package com.bloomberg.fxdeals.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity class representing an FX Deal in the database.
 * 
 * <p>This entity stores foreign exchange deal information including currencies,
 * amounts, and timestamps. The dealUniqueId field is unique to prevent duplicate imports.</p>
 */
@Entity
@Table(name = "fx_deals", indexes = {
    @Index(name = "idx_deal_unique_id", columnList = "dealUniqueId"),
    @Index(name = "idx_deal_timestamp", columnList = "dealTimestamp"),
    @Index(name = "idx_currencies", columnList = "fromCurrencyIsoCode,toCurrencyIsoCode")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FxDeal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String dealUniqueId;

    @Column(nullable = false, length = 3)
    private String fromCurrencyIsoCode;

    @Column(nullable = false, length = 3)
    private String toCurrencyIsoCode;

    @Column(nullable = false)
    private LocalDateTime dealTimestamp;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal dealAmount;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
