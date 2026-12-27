package com.fleet.util;

public enum DriverStatus {
    AVAILABLE("Available", "success"),
    ON_DUTY("On Duty", "primary"),
    OFF_DUTY("Off Duty", "secondary"),
    ON_LEAVE("On Leave", "warning");

    private final String label;
    private final String badgeClass;

    DriverStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
