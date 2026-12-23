package com.creditassistant.model;

/**
 * Immutable snapshot of validated inputs for the "Can I Afford This Loan?" check.
 */
public record LoanAffordabilityInput(
        double monthlyIncome,
        double currentMonthlyEmis,
        double proposedMonthlyEmi
) {
    public double totalMonthlyEmis() {
        return currentMonthlyEmis + proposedMonthlyEmi;
    }

    public double currentEmiRatioPercentage() {
        if (monthlyIncome <= 0) {
            return 0.0;
        }
        return (currentMonthlyEmis / monthlyIncome) * 100.0;
    }

    public double totalEmiRatioPercentage() {
        if (monthlyIncome <= 0) {
            return 0.0;
        }
        return (totalMonthlyEmis() / monthlyIncome) * 100.0;
    }

    public double remainingMonthlyIncome() {
        return monthlyIncome - totalMonthlyEmis();
    }
}
