package com.creditassistant.cli;

import com.creditassistant.model.AffordabilityRating;
import com.creditassistant.model.CreditProfile;
import com.creditassistant.model.CreditReport;
import com.creditassistant.model.FactorAssessment;
import com.creditassistant.model.LoanAffordabilityInput;
import com.creditassistant.model.LoanAffordabilityResult;
import com.creditassistant.model.Rating;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Formats a {@link CreditReport} into a clear, readable terminal report.
 */
public class ReportFormatter {

    private static final int LINE_WIDTH = 76;
    private static final DecimalFormat AMT_FORMAT = new DecimalFormat("#,##0.##");
    private static final DecimalFormat PCT_FORMAT = new DecimalFormat("0.0");
    private static final DecimalFormat YR_FORMAT = new DecimalFormat("0.#");

    public String format(CreditReport report) {
        StringBuilder out = new StringBuilder();
        String heavyRule = "=".repeat(LINE_WIDTH);
        String lightRule = "-".repeat(LINE_WIDTH);

        out.append('\n').append(heavyRule).append('\n');
        out.append(center("CREDIT SCORE IMPROVEMENT REPORT")).append('\n');
        out.append(heavyRule).append('\n');

        appendInputSummary(out, report.profile());

        out.append(lightRule).append('\n');
        out.append("OVERALL HABIT CHECK: ").append(report.overallStanding()).append('\n');
        out.append(lightRule).append('\n');

        out.append(String.format("%-22s %-22s %-12s %s%n", "FACTOR", "YOUR DATA", "RATING", "INDICATOR"));
        out.append(lightRule).append('\n');

        for (FactorAssessment assessment : report.assessments()) {
            out.append(String.format("%-22s %-22s %-12s %s%n",
                    assessment.factor().getDisplayName(),
                    assessment.summaryValue(),
                    assessment.rating().getLabel().toUpperCase(),
                    ratingBar(assessment.rating())));
            appendWrapped(out, "  Reason: " + assessment.reason(), "          ", LINE_WIDTH);
            out.append('\n');
        }

        out.append(lightRule).append('\n');
        appendTopActions(out, report.topActions());
        out.append(lightRule).append('\n');

        appendWrapped(out,
                "DISCLAIMER: This prototype uses user-entered data and rule-based logic. "
                        + "It does not fetch bureau reports, calculate a CIBIL score, or guarantee score improvement.",
                "            ",
                LINE_WIDTH);
        out.append(heavyRule).append('\n');

        return out.toString();
    }

    private void appendInputSummary(StringBuilder out, CreditProfile profile) {
        out.append("ENTERED CREDIT DETAILS\n");
        if (profile.hasCreditCard()) {
            out.append(String.format("  - Credit Card      : Rs. %s used of Rs. %s limit (%s%%)%n",
                    AMT_FORMAT.format(profile.creditCardUsed()),
                    AMT_FORMAT.format(profile.creditCardLimit()),
                    PCT_FORMAT.format(profile.utilisationPercentage())));
        } else {
            out.append("  - Credit Card      : None (limit Rs. 0)\n");
        }
        out.append("  - Missed Payments  : ").append(profile.missedPaymentsLast12Months()).append(" (last 12 months)\n");
        out.append("  - Oldest Account   : ").append(YR_FORMAT.format(profile.oldestAccountAgeYears())).append(" year(s)\n");
        out.append("  - Running Loan     : ").append(profile.loanType().getDescription()).append('\n');
        out.append("  - Recent Apps      : ").append(profile.recentApplicationsLast6Months()).append(" (last 6 months)\n");
    }

    private void appendTopActions(StringBuilder out, List<FactorAssessment> topActions) {
        if (topActions.isEmpty()) {
            out.append("TOP RECOMMENDED ACTIONS\n");
            appendWrapped(out,
                    "  Great work! No major problem areas were detected. Keep paying every bill "
                            + "on time, stay below 30% card utilisation, and avoid unnecessary applications.",
                    "  ",
                    LINE_WIDTH);
            return;
        }

        out.append("TOP ").append(topActions.size()).append(" PRIORITY ACTION")
                .append(topActions.size() == 1 ? "" : "S")
                .append(" (RANKED BY IMPACT)\n");
        out.append('\n');

        for (int i = 0; i < topActions.size(); i++) {
            FactorAssessment action = topActions.get(i);
            String header = String.format("  %d. [%s] %s",
                    i + 1,
                    action.rating().getLabel().toUpperCase(),
                    action.factor().getDisplayName());
            out.append(header).append('\n');
            appendWrapped(out, "     Action: " + action.recommendedAction(), "             ", LINE_WIDTH);
            if (i < topActions.size() - 1) {
                out.append('\n');
            }
        }
    }

    public String formatAffordability(LoanAffordabilityResult result) {
        LoanAffordabilityInput in = result.input();
        StringBuilder out = new StringBuilder();
        String heavyRule = "=".repeat(LINE_WIDTH);
        String lightRule = "-".repeat(LINE_WIDTH);

        out.append('\n').append(heavyRule).append('\n');
        out.append(center("LOAN AFFORDABILITY CHECK")).append('\n');
        out.append(heavyRule).append('\n');

        out.append("ENTERED DETAILS\n");
        out.append(String.format("  - Monthly Income     : Rs. %s%n", AMT_FORMAT.format(in.monthlyIncome())));
        out.append(String.format("  - Current EMIs       : Rs. %s (%s%% of income)%n",
                AMT_FORMAT.format(in.currentMonthlyEmis()),
                PCT_FORMAT.format(in.currentEmiRatioPercentage())));
        out.append(String.format("  - Proposed New EMI   : Rs. %s%n", AMT_FORMAT.format(in.proposedMonthlyEmi())));
        out.append(String.format("  - Total Monthly EMIs : Rs. %s (%s%% of income)%n",
                AMT_FORMAT.format(in.totalMonthlyEmis()),
                PCT_FORMAT.format(in.totalEmiRatioPercentage())));

        double remaining = in.remainingMonthlyIncome();
        if (remaining >= 0) {
            out.append(String.format("  - Remaining Income   : Rs. %s / month%n", AMT_FORMAT.format(remaining)));
        } else {
            out.append(String.format("  - Monthly Shortfall  : Rs. %s / month (over budget)%n",
                    AMT_FORMAT.format(Math.abs(remaining))));
        }

        out.append(lightRule).append('\n');
        out.append(String.format("VERDICT: %-10s %s%n",
                result.rating().getLabel().toUpperCase(),
                affordabilityBar(result.rating())));
        out.append(lightRule).append('\n');

        appendWrapped(out, "  Reason: " + result.reason(), "          ", LINE_WIDTH);
        out.append('\n');
        appendWrapped(out, "  Recommendation: " + result.recommendation(), "                  ", LINE_WIDTH);
        out.append(lightRule).append('\n');

        appendWrapped(out,
                "DISCLAIMER: This check uses simple FOIR thresholds (<=35% Safe, 35-50% Risky, "
                        + ">50% Avoid) on user-entered figures. It does not guarantee loan approval or "
                        + "account for taxes, rent, or other personal expenses.",
                "            ",
                LINE_WIDTH);
        out.append(heavyRule).append('\n');

        return out.toString();
    }

    private String ratingBar(Rating rating) {
        return switch (rating) {
            case EXCELLENT -> "[#####] Strong";
            case GOOD -> "[####-] Healthy";
            case FAIR -> "[###--] Watch";
            case POOR -> "[##---] Risk";
            case CRITICAL -> "[#----] Urgent";
        };
    }

    private String affordabilityBar(AffordabilityRating rating) {
        return switch (rating) {
            case SAFE -> "[#####] Within comfortable means";
            case RISKY -> "[###--] Tight monthly budget";
            case AVOID -> "[#----] Overstretched obligation";
        };
    }

    private String center(String text) {
        if (text.length() >= LINE_WIDTH) {
            return text;
        }
        int pad = (LINE_WIDTH - text.length()) / 2;
        return " ".repeat(pad) + text;
    }

    private void appendWrapped(StringBuilder out, String text, String continuationIndent, int width) {
        for (String line : wrapText(text, continuationIndent, width)) {
            out.append(line).append('\n');
        }
    }

    private List<String> wrapText(String text, String continuationIndent, int width) {
        List<String> lines = new ArrayList<>();
        int firstNonSpace = 0;
        while (firstNonSpace < text.length() && text.charAt(firstNonSpace) == ' ') {
            firstNonSpace++;
        }
        String leadingIndent = text.substring(0, firstNonSpace);
        String[] words = text.substring(firstNonSpace).trim().split("\\s+");
        StringBuilder current = new StringBuilder(leadingIndent);

        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (current.length() == leadingIndent.length() && lines.isEmpty()) {
                current.append(word);
            } else if (current.length() == continuationIndent.length() && !lines.isEmpty()) {
                current.append(word);
            } else if (current.length() + 1 + word.length() <= width) {
                current.append(' ').append(word);
            } else {
                lines.add(current.toString());
                current = new StringBuilder(continuationIndent).append(word);
            }
        }
        if (current.length() > leadingIndent.length() || !lines.isEmpty()) {
            lines.add(current.toString());
        }
        return lines;
    }
}
