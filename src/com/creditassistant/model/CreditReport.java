package com.creditassistant.model;

import java.util.List;
import java.util.Objects;

/**
 * Final assessment report containing all factor ratings and up to 3 prioritised actions.
 */
public record CreditReport(
        CreditProfile profile,
        List<FactorAssessment> assessments,
        List<FactorAssessment> topActions
) {
    public CreditReport {
        Objects.requireNonNull(profile, "Profile must not be null.");
        assessments = List.copyOf(Objects.requireNonNull(assessments, "Assessments must not be null."));
        topActions = List.copyOf(Objects.requireNonNull(topActions, "Top actions must not be null."));
    }

    public int countByRating(Rating rating) {
        return (int) assessments.stream().filter(a -> a.rating() == rating).count();
    }

    public String overallStanding() {
        if (!profile.hasCreditHistory()) {
            return "Thin Credit File (Ready to Build)";
        }

        boolean hasCritical = assessments.stream().anyMatch(a -> a.rating() == Rating.CRITICAL);
        long poorCount = assessments.stream().filter(a -> a.rating() == Rating.POOR).count();
        long fairCount = assessments.stream().filter(a -> a.rating() == Rating.FAIR).count();

        if (hasCritical || poorCount >= 2) {
            return "Needs Immediate Attention";
        }
        if (poorCount == 1 || fairCount >= 2) {
            return "Needs Improvement";
        }
        if (fairCount == 1) {
            return "Mostly Healthy (minor gaps)";
        }
        return "Strong Credit Habits";
    }
}
