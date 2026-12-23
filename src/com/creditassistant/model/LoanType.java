package com.creditassistant.model;

/**
 * Describes the type of any currently running instalment loan(s).
 */
public enum LoanType {
    NONE("No running loan"),
    SECURED("Secured loan (e.g., Home, Auto, Gold)"),
    UNSECURED("Unsecured loan (e.g., Personal, Consumer, Education)"),
    BOTH("Both secured and unsecured loans");

    private final String description;

    LoanType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean hasActiveLoan() {
        return this != NONE;
    }

    public boolean includesSecuredLoan() {
        return this == SECURED || this == BOTH;
    }
}
