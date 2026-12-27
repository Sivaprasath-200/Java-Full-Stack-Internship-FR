package com.fulfillment.util;

public enum TrackingStatus {
    LABEL_CREATED("Label Created", "primary"),
    PICKED_UP("Picked Up", "info"),
    IN_TRANSIT("In Transit", "info"),
    OUT_FOR_DELIVERY("Out for Delivery", "warning"),
    DELIVERED("Delivered", "success"),
    EXCEPTION("Exception", "danger");

    private final String displayName;
    private final String badgeClass;

    TrackingStatus(String displayName, String badgeClass) {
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
