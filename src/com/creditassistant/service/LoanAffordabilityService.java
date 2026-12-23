package com.creditassistant.service;

import com.creditassistant.model.AffordabilityRating;
import com.creditassistant.model.LoanAffordabilityInput;
import com.creditassistant.model.LoanAffordabilityResult;
import com.creditassistant.validation.InputValidator;

import java.text.DecimalFormat;
import java.util.List;

/**
 * Evaluates whether a proposed loan EMI fits comfortably within a borrower's monthly income
 * using rule-based Fixed Obligation to Income Ratio (FOIR) thresholds:
 *   - Up to 35% of monthly income: Safe
 *   - Over 35% up to 50% of monthly income: Risky
 *   - Over 50% of monthly income: Avoid
 */
public class LoanAffordabilityService {

    public static final double SAFE_RATIO_LIMIT = 35.0;
    public static final double RISKY_RATIO_LIMIT = 50.0;

    private static final DecimalFormat PCT_FORMAT = new DecimalFormat("0.0");
    private static final DecimalFormat AMT_FORMAT = new DecimalFormat("#,##0.##");

    /**
     * Evaluates a proposed loan against monthly income and existing EMIs.
     *
     * @throws IllegalArgumentException if the input fails validation
     */
    public LoanAffordabilityResult evaluate(LoanAffordabilityInput input) {
        List<String> errors = InputValidator.validateAffordabilityInput(input);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid loan affordability input: " + String.join(" ", errors));
        }

        double income = input.monthlyIncome();
        double currentEmis = input.currentMonthlyEmis();
        double totalRatio = input.totalEmiRatioPercentage();
        double currentRatio = input.currentEmiRatioPercentage();
        double safeBudgetTotal = income * (SAFE_RATIO_LIMIT / 100.0);
        double maxSafeAdditional = Math.max(0.0, safeBudgetTotal - currentEmis);
        double remaining = input.remainingMonthlyIncome();

        if (totalRatio <= SAFE_RATIO_LIMIT) {
            return new LoanAffordabilityResult(
                    input,
                    AffordabilityRating.SAFE,
                    maxSafeAdditional,
                    "Total EMIs take up " + PCT_FORMAT.format(totalRatio)
                            + "% of your monthly income (within the comfortable 35% limit), leaving Rs. "
                            + AMT_FORMAT.format(remaining) + " for living expenses and savings.",
                    "This loan looks manageable. Still keep an emergency buffer and ensure you pay every EMI on time via auto-debit."
            );
        }

        if (totalRatio <= RISKY_RATIO_LIMIT) {
            String rec = maxSafeAdditional > 0
                    ? "To stay in the Safe range (<= 35%), keep the new EMI at or below Rs. "
                            + AMT_FORMAT.format(maxSafeAdditional)
                            + " (consider a smaller loan, larger down payment, or clearing an existing EMI first)."
                    : "Your current EMIs already exceed 35% of income. Avoid taking new debt until existing EMIs drop or income rises.";
            return new LoanAffordabilityResult(
                    input,
                    AffordabilityRating.RISKY,
                    maxSafeAdditional,
                    "Total EMIs take up " + PCT_FORMAT.format(totalRatio)
                            + "% of your monthly income (above 35% but within 50%), leaving Rs. "
                            + AMT_FORMAT.format(remaining) + " for everything else.",
                    rec
            );
        }

        String reason;
        if (currentEmis >= income) {
            reason = "Your existing EMIs alone are " + PCT_FORMAT.format(currentRatio)
                    + "% of monthly income. Adding this loan pushes total EMIs to "
                    + PCT_FORMAT.format(totalRatio) + "% (shortfall of Rs. "
                    + AMT_FORMAT.format(Math.abs(remaining)) + "/month).";
        } else if (remaining < 0) {
            reason = "Total EMIs reach " + PCT_FORMAT.format(totalRatio)
                    + "% of your monthly income and exceed what you earn by Rs. "
                    + AMT_FORMAT.format(Math.abs(remaining)) + " each month.";
        } else {
            reason = "Total EMIs reach " + PCT_FORMAT.format(totalRatio)
                    + "% of your monthly income (above the 50% ceiling), leaving only Rs. "
                    + AMT_FORMAT.format(remaining) + " for household expenses and savings.";
        }

        String rec = maxSafeAdditional > 0
                ? "Avoid this EMI for now. For a comfortable Safe budget (<= 35%), aim for a new EMI under Rs. "
                        + AMT_FORMAT.format(maxSafeAdditional) + " or clear existing obligations first."
                : "Hold off on new borrowing and focus on reducing existing EMIs below 35% of monthly income before reapplying.";

        return new LoanAffordabilityResult(
                input,
                AffordabilityRating.AVOID,
                maxSafeAdditional,
                reason,
                rec
        );
    }
}
