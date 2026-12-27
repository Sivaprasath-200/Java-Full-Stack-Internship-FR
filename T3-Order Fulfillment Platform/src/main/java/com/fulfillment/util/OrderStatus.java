package com.fulfillment.util;

public enum OrderStatus {
    PENDING("Pending", "warning"),
    PICKING("Picking", "info"),
    PACKED("Packed", "primary"),
    SHIPPED("Shipped", "secondary"),
    IN_TRANSIT("In Transit", "info"),
    DELIVERED("Delivered", "success"),
    CANCELLED("Cancelled", "danger");

    private final String displayName;
    private final String badgeClass;

    OrderStatus(String displayName, String badgeClass) {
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
