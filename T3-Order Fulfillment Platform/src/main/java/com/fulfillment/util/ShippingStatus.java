package com.fulfillment.util;

public enum ShippingStatus {
    PENDING("Pending", "warning"),
    LABEL_CREATED("Label Created", "primary"),
    IN_TRANSIT("In Transit", "info"),
    DELIVERED("Delivered", "success");

    private final String displayName;
    private final String badgeClass;

    ShippingStatus(String displayName, String badgeClass) {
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
