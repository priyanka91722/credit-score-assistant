package com.creditassistant.service;

import com.creditassistant.model.CreditProfile;
import com.creditassistant.model.FactorAssessment;
import com.creditassistant.model.FactorName;
import com.creditassistant.model.Rating;

/**
 * Evaluates recent credit-seeking behaviour based on loan/card applications in the last 6 months.
 */
public class RecentApplicationsEvaluator implements FactorEvaluator {

    @Override
    public FactorAssessment evaluate(CreditProfile profile) {
        int applications = profile.recentApplicationsLast6Months();
        String summary = applications + (applications == 1 ? " app (6 mo)" : " apps (6 mo)");

        if (applications == 0) {
            return new FactorAssessment(
                    FactorName.RECENT_APPLICATIONS,
                    Rating.EXCELLENT,
                    summary,
                    "No recent loan or card applications in the past 6 months.",
                    ""
            );
        }

        if (applications == 1) {
            return new FactorAssessment(
                    FactorName.RECENT_APPLICATIONS,
                    Rating.GOOD,
                    summary,
                    "A single application in 6 months is normal and has minimal short-term effect.",
                    ""
            );
        }

        if (applications == 2) {
            return new FactorAssessment(
                    FactorName.RECENT_APPLICATIONS,
                    Rating.FAIR,
                    summary,
                    "Two recent applications in 6 months can slightly increase lender caution.",
                    "Pause new card or loan applications for the next 3–6 months so recent inquiries can cool down."
            );
        }

        if (applications <= 4) {
            return new FactorAssessment(
                    FactorName.RECENT_APPLICATIONS,
                    Rating.POOR,
                    summary,
                    "Multiple applications in 6 months (" + applications + ") suggest frequent credit seeking.",
                    "Avoid submitting new credit applications for at least 6 months and compare eligibility before applying again."
            );
        }

        return new FactorAssessment(
                FactorName.RECENT_APPLICATIONS,
                Rating.CRITICAL,
                summary,
                "High application volume (" + applications + " in 6 months) raises rejection risk with lenders.",
                "Stop all new loan and credit card applications for 6–12 months and focus on strengthening existing accounts."
        );
    }
}
