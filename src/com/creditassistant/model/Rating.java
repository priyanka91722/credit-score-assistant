package com.creditassistant.model;

/**
 * Qualitative rating assigned to each credit factor.
 * Higher severity values indicate bigger problem areas that should be prioritised first.
 */
public enum Rating {
    EXCELLENT("Excellent", 0),
    GOOD("Good", 1),
    FAIR("Fair", 2),
    POOR("Poor", 3),
    CRITICAL("Critical", 4);

    private final String label;
    private final int severity;

    Rating(String label, int severity) {
        this.label = label;
        this.severity = severity;
    }

    public String getLabel() {
        return label;
    }

    public int getSeverity() {
        return severity;
    }

    public boolean isProblem() {
        return severity >= FAIR.severity;
    }
}
