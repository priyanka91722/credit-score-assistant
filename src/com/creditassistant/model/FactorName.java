package com.creditassistant.model;

/**
 * Supported credit factors evaluated by the assistant.
 * The relative weight is used solely to prioritise which issues to fix first
 * and does not represent any credit bureau's proprietary scoring formula.
 */
public enum FactorName {
    PAYMENT_HISTORY("Payment History", 35),
    CARD_UTILISATION("Card Utilisation", 30),
    CREDIT_AGE("Credit Age", 15),
    CREDIT_MIX("Credit Mix", 10),
    RECENT_APPLICATIONS("Recent Applications", 10);

    private final String displayName;
    private final int priorityWeight;

    FactorName(String displayName, int priorityWeight) {
        this.displayName = displayName;
        this.priorityWeight = priorityWeight;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getPriorityWeight() {
        return priorityWeight;
    }
}
