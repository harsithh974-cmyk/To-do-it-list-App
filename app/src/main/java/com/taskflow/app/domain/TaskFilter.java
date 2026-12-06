package com.taskflow.app.domain;

import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;
import com.taskflow.app.model.Task;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Pure Java search, filter, and sort engine for tasks.
 */
public class TaskFilter {

    public enum StatusFilter {
        ALL,
        PENDING,
        COMPLETED,
        OVERDUE
    }

    private String query = "";
    private Priority priorityFilter = null;
    private Category categoryFilter = null;
    private StatusFilter statusFilter = StatusFilter.ALL;
    private SortOrder sortOrder = SortOrder.DUE_DATE;

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query != null ? query.trim() : "";
    }

    public Priority getPriorityFilter() {
        return priorityFilter;
    }

    public void setPriorityFilter(Priority priorityFilter) {
        this.priorityFilter = priorityFilter;
    }

    public Category getCategoryFilter() {
        return categoryFilter;
    }

    public void setCategoryFilter(Category categoryFilter) {
        this.categoryFilter = categoryFilter;
    }

    public StatusFilter getStatusFilter() {
        return statusFilter;
    }

    public void setStatusFilter(StatusFilter statusFilter) {
        this.statusFilter = statusFilter != null ? statusFilter : StatusFilter.ALL;
    }

    public SortOrder getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(SortOrder sortOrder) {
        this.sortOrder = sortOrder != null ? sortOrder : SortOrder.DUE_DATE;
    }

    public void clearAllFilters() {
        this.query = "";
        this.priorityFilter = null;
        this.categoryFilter = null;
        this.statusFilter = StatusFilter.ALL;
    }

    public boolean hasActiveFilters() {
        return !query.isEmpty()
                || priorityFilter != null
                || categoryFilter != null
                || statusFilter != StatusFilter.ALL;
    }

    public List<Task> apply(List<Task> source, long nowMillis) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        String normalizedQuery = query.toLowerCase(Locale.ROOT);
        List<Task> filtered = new ArrayList<>();

        for (Task task : source) {
            if (task == null) {
                continue;
            }
            if (!matchesStatus(task, nowMillis)) {
                continue;
            }
            if (priorityFilter != null && task.getPriority() != priorityFilter) {
                continue;
            }
            if (categoryFilter != null && task.getCategory() != categoryFilter) {
                continue;
            }
            if (!normalizedQuery.isEmpty() && !matchesQuery(task, normalizedQuery)) {
                continue;
            }
            filtered.add(task);
        }

        Collections.sort(filtered, comparatorFor(sortOrder));
        return filtered;
    }

    private boolean matchesStatus(Task task, long nowMillis) {
        switch (statusFilter) {
            case PENDING:
                return !task.isCompleted();
            case COMPLETED:
                return task.isCompleted();
            case OVERDUE:
                return task.isOverdue(nowMillis);
            case ALL:
            default:
                return true;
        }
    }

    private boolean matchesQuery(Task task, String normalizedQuery) {
        String title = task.getTitle().toLowerCase(Locale.ROOT);
        String desc = task.getDescription().toLowerCase(Locale.ROOT);
        String category = task.getCategory().getDisplayName().toLowerCase(Locale.ROOT);
        return title.contains(normalizedQuery)
                || desc.contains(normalizedQuery)
                || category.contains(normalizedQuery);
    }

    public static Comparator<Task> comparatorFor(SortOrder order) {
        switch (order) {
            case PRIORITY:
                return (a, b) -> {
                    int cmp = Integer.compare(b.getPriority().getLevel(), a.getPriority().getLevel());
                    if (cmp != 0) return cmp;
                    return compareDueDates(a.getDueDateMillis(), b.getDueDateMillis());
                };
            case TITLE_ASC:
                return (a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle());
            case CREATED_DESC:
                return (a, b) -> Long.compare(b.getCreatedAtMillis(), a.getCreatedAtMillis());
            case DUE_DATE:
            default:
                return (a, b) -> {
                    int cmp = compareDueDates(a.getDueDateMillis(), b.getDueDateMillis());
                    if (cmp != 0) return cmp;
                    return Integer.compare(b.getPriority().getLevel(), a.getPriority().getLevel());
                };
        }
    }

    private static int compareDueDates(long aDue, long bDue) {
        if (aDue <= 0L && bDue <= 0L) return 0;
        if (aDue <= 0L) return 1;
        if (bDue <= 0L) return -1;
        return Long.compare(aDue, bDue);
    }
}
