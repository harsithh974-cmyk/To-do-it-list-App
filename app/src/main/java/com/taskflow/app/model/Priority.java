package com.taskflow.app.model;

/**
 * Task priority levels ordered by urgency.
 */
public enum Priority {
    LOW(1, "Low"),
    MEDIUM(2, "Medium"),
    HIGH(3, "High");

    private final int level;
    private final String label;

    Priority(int level, String label) {
        this.level = level;
        this.label = label;
    }

    public int getLevel() {
        return level;
    }

    public String getLabel() {
        return label;
    }

    public static Priority fromString(String value) {
        if (value == null) {
            return MEDIUM;
        }
        for (Priority priority : values()) {
            if (priority.name().equalsIgnoreCase(value) || priority.label.equalsIgnoreCase(value)) {
                return priority;
            }
        }
        return MEDIUM;
    }

    public static Priority fromLevel(int level) {
        for (Priority priority : values()) {
            if (priority.level == level) {
                return priority;
            }
        }
        return MEDIUM;
    }
}
