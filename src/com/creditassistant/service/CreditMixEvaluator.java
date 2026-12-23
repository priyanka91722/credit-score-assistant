package com.creditassistant.service;

import com.creditassistant.model.CreditProfile;
import com.creditassistant.model.FactorAssessment;
import com.creditassistant.model.FactorName;
import com.creditassistant.model.LoanType;
import com.creditassistant.model.Rating;

/**
 * Evaluates diversity between revolving credit (cards) and instalment credit (loans).
 */
public class CreditMixEvaluator implements FactorEvaluator {

    @Override
    public FactorAssessment evaluate(CreditProfile profile) {
        boolean hasCard = profile.hasCreditCard();
        LoanType loanType = profile.loanType();

        if (!hasCard && loanType == LoanType.NONE) {
            return new FactorAssessment(
                    FactorName.CREDIT_MIX,
                    Rating.POOR,
                    "No active credit",
                    "You currently have neither an active credit card nor a running loan (thin credit file).",
                    "Build gradually with one low-risk starter credit account rather than taking multiple credit lines at once."
            );
        }

        if (hasCard && loanType == LoanType.NONE) {
            return new FactorAssessment(
                    FactorName.CREDIT_MIX,
                    Rating.FAIR,
                    "Card only",
                    "Your active credit consists only of revolving credit card(s) with no instalment loan.",
                    "Do not take a loan just to improve credit mix; when you genuinely need financing later, a secured loan can diversify your profile."
            );
        }

        if (!hasCard && loanType.includesSecuredLoan()) {
            return new FactorAssessment(
                    FactorName.CREDIT_MIX,
                    Rating.FAIR,
                    loanLabel(loanType),
                    "You show instalment loan experience, but lack an active revolving credit card.",
                    "If comfortable managing monthly bills, adding one low-fee credit card and paying it in full can broaden your credit mix."
            );
        }

        if (!hasCard) {
            return new FactorAssessment(
                    FactorName.CREDIT_MIX,
                    Rating.POOR,
                    "Unsecured loan only",
                    "Your profile currently relies solely on unsecured loan(s), with no secured credit or credit card.",
                    "Focus on repaying existing loans on time first; avoid adding new unsecured debt and consider a secured card later if needed."
            );
        }

        if (loanType.includesSecuredLoan()) {
            return new FactorAssessment(
                    FactorName.CREDIT_MIX,
                    Rating.EXCELLENT,
                    "Card + " + loanLabel(loanType),
                    "Balanced mix of revolving credit card and secured instalment loan(s).",
                    ""
            );
        }

        return new FactorAssessment(
                FactorName.CREDIT_MIX,
                Rating.GOOD,
                "Card + Unsecured loan",
                "Good blend of revolving credit and instalment loan, though all active credit is currently unsecured.",
                ""
        );
    }

    private String loanLabel(LoanType loanType) {
        return switch (loanType) {
            case SECURED -> "Secured loan";
            case UNSECURED -> "Unsecured loan";
            case BOTH -> "Secured & unsecured";
            case NONE -> "No loan";
        };
    }
}
