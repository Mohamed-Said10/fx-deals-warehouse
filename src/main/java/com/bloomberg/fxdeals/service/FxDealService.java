package com.bloomberg.fxdeals.service;

import com.bloomberg.fxdeals.model.FxDeal;
import com.bloomberg.fxdeals.model.FxDealRequest;
import com.bloomberg.fxdeals.model.ImportResponse;
import com.bloomberg.fxdeals.repository.FxDealRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class containing business logic for FX Deal operations.
 * 
 * <p>This service handles the import of FX deals, including validation,
 * duplicate checking, and persistence. Each deal is processed independently
 * to ensure that successful imports are saved even if some deals fail.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FxDealService {

    private final FxDealRepository fxDealRepository;

    /**
     * Imports a batch of FX deals.
     * 
     * <p>Each deal is processed independently in its own transaction.
     * Successful imports are saved even if other deals in the batch fail.
     * This implements the "no rollback" requirement - what is imported stays imported.</p>
     * 
     * @param dealRequests list of deal requests to import
     * @return ImportResponse containing success/failure counts and individual results
     */
    public ImportResponse importDeals(List<FxDealRequest> dealRequests) {
        log.info("Starting import process for {} deals", dealRequests.size());
        
        ImportResponse response = ImportResponse.builder().build();

        for (FxDealRequest request : dealRequests) {
            try {
                // Validate business rules
                validateBusinessRules(request);
                
                // Process the deal in its own transaction
                processSingleDeal(request);
                
                response.addSuccess(request.getDealUniqueId());
                log.info("Successfully imported deal: {}", request.getDealUniqueId());
                
            } catch (IllegalArgumentException e) {
                response.addFailure(request.getDealUniqueId(), e.getMessage());
                log.warn("Validation failed for deal {}: {}", request.getDealUniqueId(), e.getMessage());
                
            } catch (DataIntegrityViolationException e) {
                String message = "Deal with ID " + request.getDealUniqueId() + " already exists";
                response.addFailure(request.getDealUniqueId(), message);
                log.warn("Duplicate deal attempted: {}", request.getDealUniqueId());
                
            } catch (Exception e) {
                String message = "Failed to import deal: " + e.getMessage();
                response.addFailure(request.getDealUniqueId(), message);
                log.error("Unexpected error importing deal {}: {}", request.getDealUniqueId(), e.getMessage(), e);
            }
        }

        log.info("Import completed. Success: {}, Failures: {}", 
                response.getSuccessCount(), response.getFailureCount());
        
        return response;
    }

    /**
     * Processes a single deal in its own transaction.
     * Using REQUIRES_NEW to ensure each deal gets its own transaction
     * that can commit independently.
     * 
     * @param request the deal request to process
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    protected void processSingleDeal(FxDealRequest request) {
        // Check for duplicates
        if (fxDealRepository.existsByDealUniqueId(request.getDealUniqueId())) {
            throw new DataIntegrityViolationException(
                    "Deal with ID " + request.getDealUniqueId() + " already exists");
        }

        // Convert request to entity
        FxDeal deal = convertToEntity(request);

        // Save to database
        fxDealRepository.save(deal);
    }

    /**
     * Validates business rules for a deal request.
     * 
     * @param request the deal request to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateBusinessRules(FxDealRequest request) {
        // Check that from and to currencies are different
        if (!request.areCurrenciesDifferent()) {
            throw new IllegalArgumentException(
                    "From Currency and To Currency must be different");
        }
    }

    /**
     * Converts a deal request DTO to an entity.
     * 
     * @param request the deal request to convert
     * @return the converted FxDeal entity
     */
    private FxDeal convertToEntity(FxDealRequest request) {
        return FxDeal.builder()
                .dealUniqueId(request.getDealUniqueId())
                .fromCurrencyIsoCode(request.getFromCurrencyIsoCode().toUpperCase())
                .toCurrencyIsoCode(request.getToCurrencyIsoCode().toUpperCase())
                .dealTimestamp(request.getDealTimestamp())
                .dealAmount(request.getDealAmount())
                .build();
    }

    /**
     * Retrieves all deals from the database.
     * 
     * @return list of all FX deals
     */
    @Transactional(readOnly = true)
    public List<FxDeal> getAllDeals() {
        log.info("Retrieving all deals from database");
        return fxDealRepository.findAll();
    }

    /**
     * Retrieves a specific deal by its unique identifier.
     * 
     * @param dealUniqueId the unique identifier of the deal
     * @return the FxDeal if found
     * @throws IllegalArgumentException if deal not found
     */
    @Transactional(readOnly = true)
    public FxDeal getDealById(String dealUniqueId) {
        log.info("Retrieving deal with ID: {}", dealUniqueId);
        return fxDealRepository.findByDealUniqueId(dealUniqueId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Deal with ID " + dealUniqueId + " not found"));
    }
}
