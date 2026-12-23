package com.creditassistant.service;

import com.creditassistant.model.CreditProfile;
import com.creditassistant.model.FactorAssessment;
import com.creditassistant.model.FactorName;
import com.creditassistant.model.Rating;

/**
 * Evaluates repayment reliability based on missed or late payments in the last 12 months.
 */
public class PaymentHistoryEvaluator implements FactorEvaluator {

    @Override
    public FactorAssessment evaluate(CreditProfile profile) {
        int missed = profile.missedPaymentsLast12Months();

        if (missed == 0 && !profile.hasCreditHistory()) {
            return new FactorAssessment(
                    FactorName.PAYMENT_HISTORY,
                    Rating.FAIR,
                    "No history yet",
                    "No credit accounts are recorded yet, so there is no repayment track record to evaluate.",
                    "Start with one manageable starter or secured credit card and pay every bill in full on time."
            );
        }

        if (missed == 0) {
            return new FactorAssessment(
                    FactorName.PAYMENT_HISTORY,
                    Rating.EXCELLENT,
                    "0 missed (12 mo)",
                    "All payments have been made on time over the last 12 months.",
                    ""
            );
        }

        if (missed == 1) {
            return new FactorAssessment(
                    FactorName.PAYMENT_HISTORY,
                    Rating.FAIR,
                    "1 missed (12 mo)",
                    "A single late or missed payment can weaken lender confidence in the short term.",
                    "Enable auto-debit for at least the minimum due and set payment reminders 5 days before each due date."
            );
        }

        if (missed == 2) {
            return new FactorAssessment(
                    FactorName.PAYMENT_HISTORY,
                    Rating.POOR,
                    "2 missed (12 mo)",
                    "Two missed or late payments signal inconsistent repayment habits.",
                    "Clear all overdue dues immediately, turn on auto-pay, and build 6+ consecutive months of on-time payments."
            );
        }

        return new FactorAssessment(
                FactorName.PAYMENT_HISTORY,
                Rating.CRITICAL,
                missed + " missed (12 mo)",
                "Multiple missed or late payments heavily hurt your perceived credit reliability.",
                "Prioritise clearing overdue balances first, ask your lender about a repayment plan if strained, and automate all upcoming EMIs/bills."
        );
    }
}
