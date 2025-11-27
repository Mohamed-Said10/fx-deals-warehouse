package com.bloomberg.fxdeals.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Response object for batch import operations.
 * Contains overall statistics and individual results for each deal.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ImportResponse {

    private int successCount;
    private int failureCount;
    
    @Builder.Default
    private List<DealResult> results = new ArrayList<>();

    /**
     * Represents the result of processing a single deal.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DealResult {
        private String dealId;
        private ResultStatus status;
        private String message;
    }

    /**
     * Enum representing the status of a deal import operation.
     */
    public enum ResultStatus {
        SUCCESS,
        FAILURE
    }

    /**
     * Adds a successful result to the response.
     * 
     * @param dealId the unique identifier of the deal
     */
    public void addSuccess(String dealId) {
        successCount++;
        results.add(DealResult.builder()
                .dealId(dealId)
                .status(ResultStatus.SUCCESS)
                .message("Deal imported successfully")
                .build());
    }

    /**
     * Adds a failure result to the response.
     * 
     * @param dealId the unique identifier of the deal
     * @param errorMessage the error message describing the failure
     */
    public void addFailure(String dealId, String errorMessage) {
        failureCount++;
        results.add(DealResult.builder()
                .dealId(dealId)
                .status(ResultStatus.FAILURE)
                .message(errorMessage)
                .build());
    }
}
