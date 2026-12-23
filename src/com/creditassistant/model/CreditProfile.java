package com.creditassistant.model;

import java.util.Objects;

/**
 * Immutable snapshot of validated user-entered credit details.
 */
public record CreditProfile(
        double creditCardLimit,
        double creditCardUsed,
        int missedPaymentsLast12Months,
        double oldestAccountAgeYears,
        LoanType loanType,
        int recentApplicationsLast6Months
) {
    public CreditProfile {
        Objects.requireNonNull(loanType, "Loan type must not be null.");
    }

    public boolean hasCreditCard() {
        return creditCardLimit > 0;
    }

    public boolean hasRunningLoan() {
        return loanType.hasActiveLoan();
    }

    /**
     * Returns whether the user appears to have any active or prior credit footprint.
     */
    public boolean hasCreditHistory() {
        return hasCreditCard() || hasRunningLoan() || oldestAccountAgeYears > 0;
    }

    /**
     * Calculates credit card utilisation as a percentage, or 0.0 when no card is held.
     */
    public double utilisationPercentage() {
        if (!hasCreditCard()) {
            return 0.0;
        }
        return (creditCardUsed / creditCardLimit) * 100.0;
    }
}
