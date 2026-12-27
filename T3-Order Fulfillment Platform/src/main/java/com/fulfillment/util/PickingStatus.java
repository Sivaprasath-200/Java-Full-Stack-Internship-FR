package com.fulfillment.util;

public enum PickingStatus {
    PENDING("Pending", "warning"),
    IN_PROGRESS("In Progress", "info"),
    COMPLETED("Completed", "success");

    private final String displayName;
    private final String badgeClass;

    PickingStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
