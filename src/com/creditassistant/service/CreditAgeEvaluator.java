package com.creditassistant.service;

import com.creditassistant.model.CreditProfile;
import com.creditassistant.model.FactorAssessment;
import com.creditassistant.model.FactorName;
import com.creditassistant.model.Rating;

import java.text.DecimalFormat;

/**
 * Evaluates the length of credit history using the age of the oldest credit account.
 */
public class CreditAgeEvaluator implements FactorEvaluator {

    private static final DecimalFormat YEAR_FORMAT = new DecimalFormat("0.#");

    @Override
    public FactorAssessment evaluate(CreditProfile profile) {
        double years = profile.oldestAccountAgeYears();
        String summary = formatAge(years);

        if (years == 0.0) {
            return new FactorAssessment(
                    FactorName.CREDIT_AGE,
                    Rating.POOR,
                    summary,
                    "No established credit history yet, which makes it harder for lenders to judge long-term behaviour.",
                    "Open one starter credit account you can manage responsibly and keep it active over the long term."
            );
        }

        if (years < 1.0) {
            return new FactorAssessment(
                    FactorName.CREDIT_AGE,
                    Rating.POOR,
                    summary,
                    "Credit history is very short (under 1 year).",
                    "Keep your oldest no-fee credit account open and avoid closing it or opening unnecessary new accounts."
            );
        }

        if (years < 3.0) {
            return new FactorAssessment(
                    FactorName.CREDIT_AGE,
                    Rating.FAIR,
                    summary,
                    "Credit history is still developing (1 to under 3 years).",
                    "Maintain your oldest credit account in good standing and let your credit age grow steadily."
            );
        }

        if (years < 5.0) {
            return new FactorAssessment(
                    FactorName.CREDIT_AGE,
                    Rating.GOOD,
                    summary,
                    "Solid credit history length (3 to under 5 years).",
                    ""
            );
        }

        return new FactorAssessment(
                FactorName.CREDIT_AGE,
                Rating.EXCELLENT,
                summary,
                "Well-established credit history (5+ years) adds stability to your profile.",
                ""
        );
    }

    private String formatAge(double years) {
        if (years == 0.0) {
            return "0 yrs";
        }
        return YEAR_FORMAT.format(years) + (years == 1.0 ? " yr" : " yrs");
    }
}
