package com.bloomberg.fxdeals.controller;

import com.bloomberg.fxdeals.model.FxDeal;
import com.bloomberg.fxdeals.model.FxDealRequest;
import com.bloomberg.fxdeals.model.ImportResponse;
import com.bloomberg.fxdeals.service.FxDealService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for FX Deal operations.
 * 
 * <p>Provides endpoints for importing deals and retrieving deal information.
 * All endpoints include proper validation and error handling.</p>
 */
@RestController
@RequestMapping("/api/deals")
@RequiredArgsConstructor
@Slf4j
public class FxDealController {

    private final FxDealService fxDealService;

    /**
     * Imports a batch of FX deals.
     *
     * <p>Accepts a list of deal requests and processes them independently.
     * Returns a response indicating success/failure for each deal.</p>
     *
     * <p>HTTP Status Codes:</p>
     * <ul>
     *   <li>201 Created - All deals imported successfully</li>
     *   <li>207 Multi-Status - Partial success (some deals failed)</li>
     *   <li>400 Bad Request - All deals failed or empty request</li>
     * </ul>
     *
     * @param dealRequests list of deal requests to import
     * @return ImportResponse with results for each deal
     */
    @PostMapping("/import")
    public ResponseEntity<ImportResponse> importDeals(
            @Valid @RequestBody List<FxDealRequest> dealRequests) {

        log.info("Received import request for {} deals", dealRequests.size());

        if (dealRequests == null || dealRequests.isEmpty()) {
            log.warn("Empty request received");
            return ResponseEntity.badRequest().build();
        }

        ImportResponse response = fxDealService.importDeals(dealRequests);

        // Determine appropriate HTTP status based on results
        HttpStatus status;
        if (response.getFailureCount() == 0) {
            // All succeeded
            status = HttpStatus.CREATED;
            log.info("All {} deals imported successfully", response.getSuccessCount());
        } else if (response.getSuccessCount() == 0) {
            // All failed
            status = HttpStatus.BAD_REQUEST;
            log.warn("All {} deals failed to import", response.getFailureCount());
        } else {
            // Partial success
            status = HttpStatus.MULTI_STATUS;
            log.info("Partial success: {} succeeded, {} failed",
                    response.getSuccessCount(), response.getFailureCount());
        }

        return ResponseEntity.status(status).body(response);
    }

    /**
     * Retrieves all deals from the database.
     * 
     * @return list of all FX deals
     */
    @GetMapping
    public ResponseEntity<List<FxDeal>> getAllDeals() {
        log.info("Received request to retrieve all deals");
        List<FxDeal> deals = fxDealService.getAllDeals();
        return ResponseEntity.ok(deals);
    }

    /**
     * Retrieves a specific deal by its unique identifier.
     * 
     * @param dealId the unique identifier of the deal
     * @return the requested FX deal
     */
    @GetMapping("/{dealId}")
    public ResponseEntity<FxDeal> getDealById(@PathVariable String dealId) {
        log.info("Received request to retrieve deal: {}", dealId);
        try {
            FxDeal deal = fxDealService.getDealById(dealId);
            return ResponseEntity.ok(deal);
        } catch (IllegalArgumentException e) {
            log.warn("Deal not found: {}", dealId);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Health check endpoint.
     * 
     * @return simple status message
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("FX Deals Service is running");
    }
}
