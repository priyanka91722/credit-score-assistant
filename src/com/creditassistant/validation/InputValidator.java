package com.creditassistant.validation;

import com.creditassistant.model.CreditProfile;
import com.creditassistant.model.LoanAffordabilityInput;
import com.creditassistant.model.LoanType;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates raw user-entered credit inputs and enforces domain rules.
 * Designed so future modules (e.g., Loan Affordability) can add reusable validation helpers here.
 */
public final class InputValidator {

    public static final double MAX_MONETARY_AMOUNT = 100_000_000.0; // Rs. 10 crore sanity cap
    public static final int MAX_MISSED_PAYMENTS = 120;
    public static final double MAX_ACCOUNT_AGE_YEARS = 80.0;
    public static final int MAX_RECENT_APPLICATIONS = 50;

    private InputValidator() {
    }

    public static String validateCreditCardLimit(double limit) {
        if (!Double.isFinite(limit)) {
            return "Credit card limit must be a valid finite number.";
        }
        if (limit < 0) {
            return "Credit card limit cannot be negative. Enter 0 if you do not have a credit card.";
        }
        if (limit > MAX_MONETARY_AMOUNT) {
            return "Credit card limit seems unrealistically high (max Rs. 10,00,00,000).";
        }
        return null;
    }

    public static String validateCreditCardUsed(double amountUsed, double creditCardLimit) {
        if (!Double.isFinite(amountUsed)) {
            return "Amount used must be a valid finite number.";
        }
        if (amountUsed < 0) {
            return "Amount used cannot be negative.";
        }
        if (amountUsed > MAX_MONETARY_AMOUNT) {
            return "Amount used seems unrealistically high (max Rs. 10,00,00,000).";
        }
        if (creditCardLimit == 0 && amountUsed > 0) {
            return "Amount used must be 0 when credit card limit is 0.";
        }
        return null;
    }

    public static String validateMissedPayments(int missedPayments) {
        if (missedPayments < 0) {
            return "Missed or late payments cannot be negative.";
        }
        if (missedPayments > MAX_MISSED_PAYMENTS) {
            return "Please enter a realistic count between 0 and " + MAX_MISSED_PAYMENTS + ".";
        }
        return null;
    }

    public static String validateOldestAccountAge(double ageYears) {
        if (!Double.isFinite(ageYears)) {
            return "Account age must be a valid finite number.";
        }
        if (ageYears < 0) {
            return "Age of the oldest credit account cannot be negative. Enter 0 if you have none.";
        }
        if (ageYears > MAX_ACCOUNT_AGE_YEARS) {
            return "Account age cannot exceed " + (int) MAX_ACCOUNT_AGE_YEARS + " years.";
        }
        return null;
    }

    public static String validateRecentApplications(int recentApplications) {
        if (recentApplications < 0) {
            return "Recent applications count cannot be negative.";
        }
        if (recentApplications > MAX_RECENT_APPLICATIONS) {
            return "Please enter a realistic count between 0 and " + MAX_RECENT_APPLICATIONS + ".";
        }
        return null;
    }

    /**
     * Validates a complete {@link CreditProfile} and returns all error messages found.
     * An empty list means the profile is valid.
     */
    public static List<String> validateProfile(CreditProfile profile) {
        List<String> errors = new ArrayList<>();
        if (profile == null) {
            errors.add("Credit profile cannot be null.");
            return errors;
        }

        addIfPresent(errors, validateCreditCardLimit(profile.creditCardLimit()));
        addIfPresent(errors, validateCreditCardUsed(profile.creditCardUsed(), profile.creditCardLimit()));
        addIfPresent(errors, validateMissedPayments(profile.missedPaymentsLast12Months()));
        addIfPresent(errors, validateOldestAccountAge(profile.oldestAccountAgeYears()));
        if (profile.loanType() == null) {
            errors.add("Loan type must be specified.");
        }
        addIfPresent(errors, validateRecentApplications(profile.recentApplicationsLast6Months()));
        return errors;
    }

    public static String validateMonthlyIncome(double income) {
        if (!Double.isFinite(income)) {
            return "Monthly income must be a valid finite number.";
        }
        if (income <= 0) {
            return "Monthly income must be greater than 0.";
        }
        if (income > MAX_MONETARY_AMOUNT) {
            return "Monthly income seems unrealistically high (max Rs. 10,00,00,000).";
        }
        return null;
    }

    public static String validateCurrentEmis(double currentEmis) {
        if (!Double.isFinite(currentEmis)) {
            return "Current EMIs must be a valid finite number.";
        }
        if (currentEmis < 0) {
            return "Current EMIs cannot be negative. Enter 0 if you have none.";
        }
        if (currentEmis > MAX_MONETARY_AMOUNT) {
            return "Current EMIs seem unrealistically high (max Rs. 10,00,00,000).";
        }
        return null;
    }

    public static String validateProposedEmi(double proposedEmi) {
        if (!Double.isFinite(proposedEmi)) {
            return "Proposed EMI must be a valid finite number.";
        }
        if (proposedEmi <= 0) {
            return "Proposed EMI must be greater than 0.";
        }
        if (proposedEmi > MAX_MONETARY_AMOUNT) {
            return "Proposed EMI seems unrealistically high (max Rs. 10,00,00,000).";
        }
        return null;
    }

    /**
     * Validates a {@link LoanAffordabilityInput} and returns all error messages found.
     * An empty list means the input is valid.
     */
    public static List<String> validateAffordabilityInput(LoanAffordabilityInput input) {
        List<String> errors = new ArrayList<>();
        if (input == null) {
            errors.add("Loan affordability input cannot be null.");
            return errors;
        }

        addIfPresent(errors, validateMonthlyIncome(input.monthlyIncome()));
        addIfPresent(errors, validateCurrentEmis(input.currentMonthlyEmis()));
        addIfPresent(errors, validateProposedEmi(input.proposedMonthlyEmi()));
        return errors;
    }

    /**
     * Helper for yes/no string parsing.
     */
    public static Boolean parseYesNo(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.trim().toLowerCase();
        if (normalized.equals("y") || normalized.equals("yes")) {
            return Boolean.TRUE;
        }
        if (normalized.equals("n") || normalized.equals("no")) {
            return Boolean.FALSE;
        }
        return null;
    }

    /**
     * Parses a menu selection for running loan type.
     */
    public static LoanType parseLoanTypeChoice(int choice) {
        return switch (choice) {
            case 1 -> LoanType.SECURED;
            case 2 -> LoanType.UNSECURED;
            case 3 -> LoanType.BOTH;
            default -> null;
        };
    }

    private static void addIfPresent(List<String> errors, String message) {
        if (message != null) {
            errors.add(message);
        }
    }
}
