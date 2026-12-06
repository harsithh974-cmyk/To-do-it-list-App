package com.taskflow.app.domain;

/**
 * Supported sort orders for task lists.
 */
public enum SortOrder {
    DUE_DATE("Due Date"),
    PRIORITY("Priority (High First)"),
    CREATED_DESC("Newest First"),
    TITLE_ASC("Title (A-Z)");

    private final String label;

    SortOrder(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static SortOrder fromName(String value) {
        if (value == null) {
            return DUE_DATE;
        }
        for (SortOrder order : values()) {
            if (order.name().equalsIgnoreCase(value)) {
                return order;
            }
        }
        return DUE_DATE;
    }
}
