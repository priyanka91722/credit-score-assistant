package com.creditassistant.model;

/**
 * Affordability label for a proposed loan based on total EMI-to-income ratio (FOIR).
 */
public enum AffordabilityRating {
    SAFE("Safe"),
    RISKY("Risky"),
    AVOID("Avoid");

    private final String label;

    AffordabilityRating(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
