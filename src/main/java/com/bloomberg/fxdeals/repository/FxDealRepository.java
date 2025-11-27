package com.bloomberg.fxdeals.repository;

import com.bloomberg.fxdeals.model.FxDeal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for FX Deal data access operations.
 * 
 * <p>This interface extends Spring Data JPA's JpaRepository, providing
 * standard CRUD operations and custom query methods for FxDeal entities.</p>
 */
@Repository
public interface FxDealRepository extends JpaRepository<FxDeal, Long> {

    /**
     * Finds a deal by its unique identifier.
     * 
     * @param dealUniqueId the unique identifier of the deal
     * @return an Optional containing the deal if found, or empty if not found
     */
    Optional<FxDeal> findByDealUniqueId(String dealUniqueId);

    /**
     * Checks if a deal with the given unique identifier exists.
     * 
     * @param dealUniqueId the unique identifier to check
     * @return true if a deal with this ID exists, false otherwise
     */
    boolean existsByDealUniqueId(String dealUniqueId);
}
