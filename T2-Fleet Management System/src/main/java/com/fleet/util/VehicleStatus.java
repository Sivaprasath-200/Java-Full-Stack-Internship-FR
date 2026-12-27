package com.fleet.util;

public enum VehicleStatus {
    ACTIVE("Active", "success"),
    INACTIVE("Inactive", "secondary"),
    MAINTENANCE("Maintenance", "warning"),
    OUT_OF_SERVICE("Out of Service", "danger");

    private final String label;
    private final String badgeClass;

    VehicleStatus(String label, String badgeClass) {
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
