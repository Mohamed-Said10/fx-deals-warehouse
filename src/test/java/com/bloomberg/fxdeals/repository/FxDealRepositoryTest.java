package com.bloomberg.fxdeals.repository;

import com.bloomberg.fxdeals.model.FxDeal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class FxDealRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private FxDealRepository fxDealRepository;

    @Test
    void findByDealUniqueId_WithExistingDeal_ShouldReturnDeal() {
        // Arrange
        FxDeal deal = FxDeal.builder()
                .dealUniqueId("TEST001")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.now())
                .dealAmount(new BigDecimal("1000.00"))
                .build();
        entityManager.persist(deal);
        entityManager.flush();

        // Act
        Optional<FxDeal> found = fxDealRepository.findByDealUniqueId("TEST001");

        // Assert
        assertTrue(found.isPresent());
        assertEquals("TEST001", found.get().getDealUniqueId());
        assertEquals("USD", found.get().getFromCurrencyIsoCode());
        assertEquals("EUR", found.get().getToCurrencyIsoCode());
    }

    @Test
    void findByDealUniqueId_WithNonExistingDeal_ShouldReturnEmpty() {
        // Act
        Optional<FxDeal> found = fxDealRepository.findByDealUniqueId("NONEXISTENT");

        // Assert
        assertFalse(found.isPresent());
    }

    @Test
    void existsByDealUniqueId_WithExistingDeal_ShouldReturnTrue() {
        // Arrange
        FxDeal deal = FxDeal.builder()
                .dealUniqueId("TEST002")
                .fromCurrencyIsoCode("GBP")
                .toCurrencyIsoCode("JPY")
                .dealTimestamp(LocalDateTime.now())
                .dealAmount(new BigDecimal("500.00"))
                .build();
        entityManager.persist(deal);
        entityManager.flush();

        // Act
        boolean exists = fxDealRepository.existsByDealUniqueId("TEST002");

        // Assert
        assertTrue(exists);
    }

    @Test
    void existsByDealUniqueId_WithNonExistingDeal_ShouldReturnFalse() {
        // Act
        boolean exists = fxDealRepository.existsByDealUniqueId("NONEXISTENT");

        // Assert
        assertFalse(exists);
    }

    @Test
    void save_WithValidDeal_ShouldPersist() {
        // Arrange
        FxDeal deal = FxDeal.builder()
                .dealUniqueId("TEST003")
                .fromCurrencyIsoCode("CHF")
                .toCurrencyIsoCode("SEK")
                .dealTimestamp(LocalDateTime.now())
                .dealAmount(new BigDecimal("750.25"))
                .build();

        // Act
        FxDeal saved = fxDealRepository.save(deal);
        entityManager.flush();
        FxDeal found = entityManager.find(FxDeal.class, saved.getId());

        // Assert
        assertNotNull(saved.getId());
        assertNotNull(found);
        assertEquals("TEST003", found.getDealUniqueId());
        assertNotNull(found.getCreatedAt());
    }

    @Test
    void findAll_WithMultipleDeals_ShouldReturnAll() {
        // Arrange
        FxDeal deal1 = FxDeal.builder()
                .dealUniqueId("TEST004")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.now())
                .dealAmount(new BigDecimal("1000.00"))
                .build();

        FxDeal deal2 = FxDeal.builder()
                .dealUniqueId("TEST005")
                .fromCurrencyIsoCode("GBP")
                .toCurrencyIsoCode("JPY")
                .dealTimestamp(LocalDateTime.now())
                .dealAmount(new BigDecimal("2000.00"))
                .build();

        entityManager.persist(deal1);
        entityManager.persist(deal2);
        entityManager.flush();

        // Act
        var deals = fxDealRepository.findAll();

        // Assert
        assertEquals(2, deals.size());
    }

    @Test
    void save_WithDuplicateDealUniqueId_ShouldFail() {
        // Arrange
        FxDeal deal1 = FxDeal.builder()
                .dealUniqueId("DUPLICATE")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.now())
                .dealAmount(new BigDecimal("1000.00"))
                .build();

        FxDeal deal2 = FxDeal.builder()
                .dealUniqueId("DUPLICATE")
                .fromCurrencyIsoCode("GBP")
                .toCurrencyIsoCode("JPY")
                .dealTimestamp(LocalDateTime.now())
                .dealAmount(new BigDecimal("2000.00"))
                .build();

        // Act & Assert
        entityManager.persist(deal1);
        entityManager.flush();

        assertThrows(Exception.class, () -> {
            entityManager.persist(deal2);
            entityManager.flush();
        });
    }
}
