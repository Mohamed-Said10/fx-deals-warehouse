package com.bloomberg.fxdeals.controller;

import com.bloomberg.fxdeals.model.FxDeal;
import com.bloomberg.fxdeals.model.FxDealRequest;
import com.bloomberg.fxdeals.model.ImportResponse;
import com.bloomberg.fxdeals.service.FxDealService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FxDealController.class)
class FxDealControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FxDealService fxDealService;

    @Test
    void importDeals_WithValidRequest_ShouldReturnCreated() throws Exception {
        // Arrange
        FxDealRequest request = FxDealRequest.builder()
                .dealUniqueId("DEAL001")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.of(2024, 1, 15, 10, 30))
                .dealAmount(new BigDecimal("1000000.50"))
                .build();

        ImportResponse response = ImportResponse.builder().build();
        response.addSuccess("DEAL001");

        when(fxDealService.importDeals(any())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/deals/import")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Collections.singletonList(request))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.successCount").value(1))
                .andExpect(jsonPath("$.failureCount").value(0));
    }

    @Test
    void importDeals_WithInvalidCurrency_ShouldReturnBadRequest() throws Exception {
        // Arrange
        FxDealRequest request = FxDealRequest.builder()
                .dealUniqueId("DEAL001")
                .fromCurrencyIsoCode("ZZZ") // Invalid currency (not in ISO 4217)
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.of(2024, 1, 15, 10, 30))
                .dealAmount(new BigDecimal("1000000.50"))
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/deals/import")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Collections.singletonList(request))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void importDeals_WithMissingFields_ShouldReturnBadRequest() throws Exception {
        // Arrange
        String invalidJson = "[{\"dealUniqueId\":\"DEAL001\"}]"; // Missing required fields

        // Act & Assert
        mockMvc.perform(post("/api/deals/import")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void importDeals_WithNegativeAmount_ShouldReturnBadRequest() throws Exception {
        // Arrange
        FxDealRequest request = FxDealRequest.builder()
                .dealUniqueId("DEAL001")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.of(2024, 1, 15, 10, 30))
                .dealAmount(new BigDecimal("-100.00"))
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/deals/import")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Collections.singletonList(request))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllDeals_ShouldReturnListOfDeals() throws Exception {
        // Arrange
        FxDeal deal = FxDeal.builder()
                .id(1L)
                .dealUniqueId("DEAL001")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.of(2024, 1, 15, 10, 30))
                .dealAmount(new BigDecimal("1000000.50"))
                .build();

        when(fxDealService.getAllDeals()).thenReturn(Collections.singletonList(deal));

        // Act & Assert
        mockMvc.perform(get("/api/deals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].dealUniqueId").value("DEAL001"))
                .andExpect(jsonPath("$[0].fromCurrencyIsoCode").value("USD"));
    }

    @Test
    void getDealById_WithExistingDeal_ShouldReturnDeal() throws Exception {
        // Arrange
        FxDeal deal = FxDeal.builder()
                .id(1L)
                .dealUniqueId("DEAL001")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.of(2024, 1, 15, 10, 30))
                .dealAmount(new BigDecimal("1000000.50"))
                .build();

        when(fxDealService.getDealById(anyString())).thenReturn(deal);

        // Act & Assert
        mockMvc.perform(get("/api/deals/DEAL001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dealUniqueId").value("DEAL001"));
    }

    @Test
    void getDealById_WithNonExistingDeal_ShouldReturnNotFound() throws Exception {
        // Arrange
        when(fxDealService.getDealById(anyString()))
                .thenThrow(new IllegalArgumentException("Deal not found"));

        // Act & Assert
        mockMvc.perform(get("/api/deals/NONEXISTENT"))
                .andExpect(status().isNotFound());
    }

    @Test
    void health_ShouldReturnOk() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/deals/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("FX Deals Service is running"));
    }

    @Test
    void importDeals_WithAllFailures_ShouldReturnBadRequest() throws Exception {
        // Arrange
        FxDealRequest request = FxDealRequest.builder()
                .dealUniqueId("DEAL001")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.of(2024, 1, 15, 10, 30))
                .dealAmount(new BigDecimal("1000000.50"))
                .build();

        ImportResponse response = ImportResponse.builder().build();
        response.addFailure("DEAL001", "Deal with ID DEAL001 already exists");

        when(fxDealService.importDeals(any())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/deals/import")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Collections.singletonList(request))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.successCount").value(0))
                .andExpect(jsonPath("$.failureCount").value(1));
    }

    @Test
    void importDeals_WithPartialSuccess_ShouldReturnMultiStatus() throws Exception {
        // Arrange
        FxDealRequest request1 = FxDealRequest.builder()
                .dealUniqueId("DEAL001")
                .fromCurrencyIsoCode("USD")
                .toCurrencyIsoCode("EUR")
                .dealTimestamp(LocalDateTime.of(2024, 1, 15, 10, 30))
                .dealAmount(new BigDecimal("1000000.50"))
                .build();

        FxDealRequest request2 = FxDealRequest.builder()
                .dealUniqueId("DEAL002")
                .fromCurrencyIsoCode("GBP")
                .toCurrencyIsoCode("JPY")
                .dealTimestamp(LocalDateTime.of(2024, 1, 15, 11, 0))
                .dealAmount(new BigDecimal("500000.00"))
                .build();

        ImportResponse response = ImportResponse.builder().build();
        response.addSuccess("DEAL001");
        response.addFailure("DEAL002", "Deal with ID DEAL002 already exists");

        when(fxDealService.importDeals(any())).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/api/deals/import")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Arrays.asList(request1, request2))))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$.successCount").value(1))
                .andExpect(jsonPath("$.failureCount").value(1));
    }
}
