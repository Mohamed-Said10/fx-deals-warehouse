package com.bloomberg.fxdeals.service;

import com.bloomberg.fxdeals.model.FxDeal;
import com.bloomberg.fxdeals.model.FxDealRequest;
import com.bloomberg.fxdeals.model.ImportResponse;
import com.bloomberg.fxdeals.repository.FxDealRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FxDealServiceTest {

    @Mock
    private FxDealRepository fxDealRepository;

    @InjectMocks
    private FxDealService fxDealService;

    private FxDealRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = FxDealRequest.builder()
                .dealUniqueId("DEAL001")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.now().minusHours(1))
                .dealAmount(new BigDecimal("1000000.50"))
                .build();
    }

    @Test
    void importDeals_WithValidDeals_ShouldSucceed() {
        // Arrange
        when(fxDealRepository.existsByDealUniqueId(anyString())).thenReturn(false);
        when(fxDealRepository.save(any(FxDeal.class))).thenAnswer(i -> i.getArguments()[0]);

        List<FxDealRequest> requests = Arrays.asList(validRequest);

        // Act
        ImportResponse response = fxDealService.importDeals(requests);

        // Assert
        assertEquals(1, response.getSuccessCount());
        assertEquals(0, response.getFailureCount());
        assertEquals(ImportResponse.ResultStatus.SUCCESS, response.getResults().get(0).getStatus());
        verify(fxDealRepository, times(1)).save(any(FxDeal.class));
    }

    @Test
    void importDeals_WithDuplicateDeal_ShouldFailGracefully() {
        // Arrange
        when(fxDealRepository.existsByDealUniqueId("DEAL001")).thenReturn(true);

        List<FxDealRequest> requests = Arrays.asList(validRequest);

        // Act
        ImportResponse response = fxDealService.importDeals(requests);

        // Assert
        assertEquals(0, response.getSuccessCount());
        assertEquals(1, response.getFailureCount());
        assertEquals(ImportResponse.ResultStatus.FAILURE, response.getResults().get(0).getStatus());
        assertTrue(response.getResults().get(0).getMessage().contains("already exists"));
        verify(fxDealRepository, never()).save(any(FxDeal.class));
    }

    @Test
    void importDeals_WithSameCurrencies_ShouldFail() {
        // Arrange
        FxDealRequest invalidRequest = FxDealRequest.builder()
                .dealUniqueId("DEAL002")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("USD") // Same as from currency
                .dealTimestamp(LocalDateTime.now().minusHours(1))
                .dealAmount(new BigDecimal("1000.00"))
                .build();

        List<FxDealRequest> requests = Arrays.asList(invalidRequest);

        // Act
        ImportResponse response = fxDealService.importDeals(requests);

        // Assert
        assertEquals(0, response.getSuccessCount());
        assertEquals(1, response.getFailureCount());
        assertTrue(response.getResults().get(0).getMessage().contains("must be different"));
        verify(fxDealRepository, never()).save(any(FxDeal.class));
    }

    @Test
    void importDeals_WithMixedResults_ShouldProcessAll() {
        // Arrange
        FxDealRequest validRequest2 = FxDealRequest.builder()
                .dealUniqueId("DEAL002")
                .fromCurrencyIsoCode("GBP")
                .toCurrencyIsoCode("JPY")
                .dealTimestamp(LocalDateTime.now().minusHours(1))
                .dealAmount(new BigDecimal("500000.00"))
                .build();

        when(fxDealRepository.existsByDealUniqueId("DEAL001")).thenReturn(false);
        when(fxDealRepository.existsByDealUniqueId("DEAL002")).thenReturn(true);
        when(fxDealRepository.save(any(FxDeal.class))).thenAnswer(i -> i.getArguments()[0]);

        List<FxDealRequest> requests = Arrays.asList(validRequest, validRequest2);

        // Act
        ImportResponse response = fxDealService.importDeals(requests);

        // Assert
        assertEquals(1, response.getSuccessCount());
        assertEquals(1, response.getFailureCount());
        assertEquals(2, response.getResults().size());
        verify(fxDealRepository, times(1)).save(any(FxDeal.class));
    }

    @Test
    void getAllDeals_ShouldReturnAllDeals() {
        // Arrange
        FxDeal deal1 = FxDeal.builder()
                .id(1L)
                .dealUniqueId("DEAL001")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.now())
                .dealAmount(new BigDecimal("1000.00"))
                .build();

        when(fxDealRepository.findAll()).thenReturn(Arrays.asList(deal1));

        // Act
        List<FxDeal> deals = fxDealService.getAllDeals();

        // Assert
        assertNotNull(deals);
        assertEquals(1, deals.size());
        assertEquals("DEAL001", deals.get(0).getDealUniqueId());
        verify(fxDealRepository, times(1)).findAll();
    }

    @Test
    void getDealById_WithExistingDeal_ShouldReturnDeal() {
        // Arrange
        FxDeal deal = FxDeal.builder()
                .id(1L)
                .dealUniqueId("DEAL001")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.now())
                .dealAmount(new BigDecimal("1000.00"))
                .build();

        when(fxDealRepository.findByDealUniqueId("DEAL001")).thenReturn(Optional.of(deal));

        // Act
        FxDeal result = fxDealService.getDealById("DEAL001");

        // Assert
        assertNotNull(result);
        assertEquals("DEAL001", result.getDealUniqueId());
        verify(fxDealRepository, times(1)).findByDealUniqueId("DEAL001");
    }

    @Test
    void getDealById_WithNonExistingDeal_ShouldThrowException() {
        // Arrange
        when(fxDealRepository.findByDealUniqueId("NONEXISTENT")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, 
            () -> fxDealService.getDealById("NONEXISTENT"));
        verify(fxDealRepository, times(1)).findByDealUniqueId("NONEXISTENT");
    }

    @Test
    void importDeals_WithEmptyList_ShouldReturnEmptyResponse() {
        // Arrange
        List<FxDealRequest> requests = Arrays.asList();

        // Act
        ImportResponse response = fxDealService.importDeals(requests);

        // Assert
        assertEquals(0, response.getSuccessCount());
        assertEquals(0, response.getFailureCount());
        assertTrue(response.getResults().isEmpty());
    }
}
