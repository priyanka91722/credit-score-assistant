package com.creditassistant.service;

import com.creditassistant.model.CreditProfile;
import com.creditassistant.model.FactorAssessment;
import com.creditassistant.model.FactorName;
import com.creditassistant.model.Rating;

import java.text.DecimalFormat;

/**
 * Evaluates revolving credit card utilisation relative to the total credit limit.
 */
public class CardUtilisationEvaluator implements FactorEvaluator {

    private static final DecimalFormat PCT_FORMAT = new DecimalFormat("0.0");
    private static final DecimalFormat AMT_FORMAT = new DecimalFormat("#,##0.##");

    @Override
    public FactorAssessment evaluate(CreditProfile profile) {
        if (!profile.hasCreditCard()) {
            return new FactorAssessment(
                    FactorName.CARD_UTILISATION,
                    Rating.FAIR,
                    "No credit card",
                    "Without an active credit card, you are not building a revolving credit utilisation record.",
                    "Consider a low-fee or secured credit card for small planned expenses and pay the full statement balance every month."
            );
        }

        double limit = profile.creditCardLimit();
        double used = profile.creditCardUsed();
        double pct = profile.utilisationPercentage();
        String summary = PCT_FORMAT.format(pct) + "% used";
        double targetAt30 = limit * 0.30;
        double paydownTo30 = Math.max(0.0, used - targetAt30);

        if (pct == 0.0) {
            return new FactorAssessment(
                    FactorName.CARD_UTILISATION,
                    Rating.EXCELLENT,
                    summary,
                    "Very low balance (0% used). Light, regular spending paid in full helps keep the card active.",
                    ""
            );
        }

        if (pct <= 10.0) {
            return new FactorAssessment(
                    FactorName.CARD_UTILISATION,
                    Rating.EXCELLENT,
                    summary,
                    "Utilisation is very low (10% or under), which strongly supports healthy credit habits.",
                    ""
            );
        }

        if (pct <= 30.0) {
            return new FactorAssessment(
                    FactorName.CARD_UTILISATION,
                    Rating.GOOD,
                    summary,
                    "Utilisation is within the recommended 30% limit.",
                    ""
            );
        }

        if (pct <= 50.0) {
            return new FactorAssessment(
                    FactorName.CARD_UTILISATION,
                    Rating.FAIR,
                    summary,
                    "Utilisation is above the ideal 30% threshold (" + summary + ").",
                    "Pay down roughly Rs. " + AMT_FORMAT.format(paydownTo30)
                            + " (or pre-pay before the statement date) to bring utilisation under 30%."
            );
        }

        if (pct <= 100.0) {
            return new FactorAssessment(
                    FactorName.CARD_UTILISATION,
                    Rating.POOR,
                    summary,
                    "High card utilisation (" + summary + ") suggests heavy reliance on revolving credit.",
                    "Reduce your card balance by at least Rs. " + AMT_FORMAT.format(paydownTo30)
                            + " to get below 30%, and pause non-essential card spends until paid down."
            );
        }

        double overLimitAmount = used - limit;
        return new FactorAssessment(
                FactorName.CARD_UTILISATION,
                Rating.CRITICAL,
                summary,
                "Over-limit balance (" + summary + ") exceeds your credit limit by Rs. "
                        + AMT_FORMAT.format(overLimitAmount) + ".",
                "Immediately repay at least Rs. " + AMT_FORMAT.format(overLimitAmount)
                        + " to clear the over-limit breach, then aim to pay down Rs. "
                        + AMT_FORMAT.format(paydownTo30) + " total to drop below 30%."
        );
    }
}
