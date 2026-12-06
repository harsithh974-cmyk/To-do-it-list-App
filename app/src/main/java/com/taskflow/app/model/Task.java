package com.taskflow.app.model;

import java.util.Calendar;
import java.util.Objects;

/**
 * Core domain model representing a user task stored in SQLite.
 */
public class Task {
    private long id;
    private String title;
    private String description;
    private Priority priority;
    private Category category;
    private long dueDateMillis;
    private boolean reminderEnabled;
    private long reminderTimeMillis;
    private boolean completed;
    private long createdAtMillis;
    private long updatedAtMillis;
    private long completedAtMillis;

    public Task() {
        this.title = "";
        this.description = "";
        this.priority = Priority.MEDIUM;
        this.category = Category.GENERAL;
        long now = System.currentTimeMillis();
        this.createdAtMillis = now;
        this.updatedAtMillis = now;
    }

    public Task(long id,
                String title,
                String description,
                Priority priority,
                Category category,
                long dueDateMillis,
                boolean reminderEnabled,
                long reminderTimeMillis,
                boolean completed,
                long createdAtMillis,
                long updatedAtMillis,
                long completedAtMillis) {
        this.id = id;
        this.title = title != null ? title : "";
        this.description = description != null ? description : "";
        this.priority = priority != null ? priority : Priority.MEDIUM;
        this.category = category != null ? category : Category.GENERAL;
        this.dueDateMillis = dueDateMillis;
        this.reminderEnabled = reminderEnabled;
        this.reminderTimeMillis = reminderTimeMillis;
        this.completed = completed;
        this.createdAtMillis = createdAtMillis;
        this.updatedAtMillis = updatedAtMillis;
        this.completedAtMillis = completedAtMillis;
    }

    /**
     * Creates a deep copy of this task for safe UI editing or DiffUtil comparison.
     */
    public Task copy() {
        return new Task(
                id,
                title,
                description,
                priority,
                category,
                dueDateMillis,
                reminderEnabled,
                reminderTimeMillis,
                completed,
                createdAtMillis,
                updatedAtMillis,
                completedAtMillis
        );
    }

    public boolean hasDueDate() {
        return dueDateMillis > 0L;
    }

    public boolean isOverdue(long nowMillis) {
        return !completed && dueDateMillis > 0L && dueDateMillis < nowMillis;
    }

    public boolean isDueToday(long nowMillis) {
        if (dueDateMillis <= 0L) {
            return false;
        }
        Calendar dueCal = Calendar.getInstance();
        dueCal.setTimeInMillis(dueDateMillis);
        Calendar nowCal = Calendar.getInstance();
        nowCal.setTimeInMillis(nowMillis);
        return dueCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR)
                && dueCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title != null ? title : "";
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority != null ? priority : Priority.MEDIUM;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category != null ? category : Category.GENERAL;
    }

    public long getDueDateMillis() {
        return dueDateMillis;
    }

    public void setDueDateMillis(long dueDateMillis) {
        this.dueDateMillis = dueDateMillis;
    }

    public boolean isReminderEnabled() {
        return reminderEnabled;
    }

    public void setReminderEnabled(boolean reminderEnabled) {
        this.reminderEnabled = reminderEnabled;
    }

    public long getReminderTimeMillis() {
        return reminderTimeMillis;
    }

    public void setReminderTimeMillis(long reminderTimeMillis) {
        this.reminderTimeMillis = reminderTimeMillis;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public long getCreatedAtMillis() {
        return createdAtMillis;
    }

    public void setCreatedAtMillis(long createdAtMillis) {
        this.createdAtMillis = createdAtMillis;
    }

    public long getUpdatedAtMillis() {
        return updatedAtMillis;
    }

    public void setUpdatedAtMillis(long updatedAtMillis) {
        this.updatedAtMillis = updatedAtMillis;
    }

    public long getCompletedAtMillis() {
        return completedAtMillis;
    }

    public void setCompletedAtMillis(long completedAtMillis) {
        this.completedAtMillis = completedAtMillis;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Task)) return false;
        Task task = (Task) o;
        return id == task.id
                && dueDateMillis == task.dueDateMillis
                && reminderEnabled == task.reminderEnabled
                && reminderTimeMillis == task.reminderTimeMillis
                && completed == task.completed
                && createdAtMillis == task.createdAtMillis
                && updatedAtMillis == task.updatedAtMillis
                && completedAtMillis == task.completedAtMillis
                && Objects.equals(title, task.title)
                && Objects.equals(description, task.description)
                && priority == task.priority
                && category == task.category;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, priority, category, dueDateMillis,
                reminderEnabled, reminderTimeMillis, completed, createdAtMillis,
                updatedAtMillis, completedAtMillis);
    }
}
