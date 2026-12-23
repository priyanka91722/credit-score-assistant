package com.creditassistant.model;

import java.util.Objects;

/**
 * Assessment result for a proposed loan affordability check.
 */
public record LoanAffordabilityResult(
        LoanAffordabilityInput input,
        AffordabilityRating rating,
        double maxSafeAdditionalEmi,
        String reason,
        String recommendation
) {
    public LoanAffordabilityResult {
        Objects.requireNonNull(input, "Input must not be null.");
        Objects.requireNonNull(rating, "Rating must not be null.");
        Objects.requireNonNull(reason, "Reason must not be null.");
        Objects.requireNonNull(recommendation, "Recommendation must not be null.");
    }
}
