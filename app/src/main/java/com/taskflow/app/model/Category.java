package com.taskflow.app.model;

/**
 * Built-in productivity categories for TaskFlow.
 */
public enum Category {
    WORK("Work"),
    PERSONAL("Personal"),
    STUDY("Study"),
    HEALTH("Health"),
    SHOPPING("Shopping"),
    FINANCE("Finance"),
    GENERAL("General");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Category fromName(String value) {
        if (value == null) {
            return GENERAL;
        }
        for (Category category : values()) {
            if (category.name().equalsIgnoreCase(value) || category.displayName.equalsIgnoreCase(value)) {
                return category;
            }
        }
        return GENERAL;
    }
}
