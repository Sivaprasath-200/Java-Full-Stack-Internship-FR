package com.supplychain.util;

public enum ForecastConfidence {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low");

    private final String label;

    ForecastConfidence(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
