package com.creditassistant.model;

import java.util.Objects;

/**
 * Evaluation output for a single credit factor.
 */
public record FactorAssessment(
        FactorName factor,
        Rating rating,
        String summaryValue,
        String reason,
        String recommendedAction
) {
    public FactorAssessment {
        Objects.requireNonNull(factor, "Factor must not be null.");
        Objects.requireNonNull(rating, "Rating must not be null.");
        Objects.requireNonNull(summaryValue, "Summary value must not be null.");
        Objects.requireNonNull(reason, "Reason must not be null.");
        recommendedAction = recommendedAction == null ? "" : recommendedAction.trim();
    }

    /**
     * Computes a prioritisation score combining severity and factor impact weight.
     */
    public int priorityScore() {
        return rating.getSeverity() * factor.getPriorityWeight();
    }

    public boolean isProblemArea() {
        return rating.isProblem() && !recommendedAction.isEmpty();
    }
}
