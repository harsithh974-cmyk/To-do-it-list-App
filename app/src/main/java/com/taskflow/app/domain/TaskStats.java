package com.taskflow.app.domain;

import com.taskflow.app.model.Category;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Aggregated productivity statistics across tasks.
 */
public class TaskStats {
    private final int totalCount;
    private final int pendingCount;
    private final int completedCount;
    private final int overdueCount;
    private final int dueTodayCount;
    private final int dueTodayCompletedCount;
    private final int progressPercent;
    private final int todayProgressPercent;
    private final int highPriorityPendingCount;
    private final int mediumPriorityPendingCount;
    private final int lowPriorityPendingCount;
    private final int highPriorityTotalCount;
    private final int mediumPriorityTotalCount;
    private final int lowPriorityTotalCount;
    private final Map<Category, Integer> categoryTotalCounts;
    private final Map<Category, Integer> categoryPendingCounts;
    private final Map<Category, Integer> categoryCompletedCounts;

    public TaskStats(int totalCount,
                     int pendingCount,
                     int completedCount,
                     int overdueCount,
                     int dueTodayCount,
                     int dueTodayCompletedCount,
                     int progressPercent,
                     int todayProgressPercent,
                     int highPriorityPendingCount,
                     int mediumPriorityPendingCount,
                     int lowPriorityPendingCount,
                     int highPriorityTotalCount,
                     int mediumPriorityTotalCount,
                     int lowPriorityTotalCount,
                     Map<Category, Integer> categoryTotalCounts,
                     Map<Category, Integer> categoryPendingCounts,
                     Map<Category, Integer> categoryCompletedCounts) {
        this.totalCount = totalCount;
        this.pendingCount = pendingCount;
        this.completedCount = completedCount;
        this.overdueCount = overdueCount;
        this.dueTodayCount = dueTodayCount;
        this.dueTodayCompletedCount = dueTodayCompletedCount;
        this.progressPercent = progressPercent;
        this.todayProgressPercent = todayProgressPercent;
        this.highPriorityPendingCount = highPriorityPendingCount;
        this.mediumPriorityPendingCount = mediumPriorityPendingCount;
        this.lowPriorityPendingCount = lowPriorityPendingCount;
        this.highPriorityTotalCount = highPriorityTotalCount;
        this.mediumPriorityTotalCount = mediumPriorityTotalCount;
        this.lowPriorityTotalCount = lowPriorityTotalCount;
        this.categoryTotalCounts = Collections.unmodifiableMap(new EnumMap<>(categoryTotalCounts));
        this.categoryPendingCounts = Collections.unmodifiableMap(new EnumMap<>(categoryPendingCounts));
        this.categoryCompletedCounts = Collections.unmodifiableMap(new EnumMap<>(categoryCompletedCounts));
    }

    public int getTotalCount() {
        return totalCount;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public int getOverdueCount() {
        return overdueCount;
    }

    public int getDueTodayCount() {
        return dueTodayCount;
    }

    public int getDueTodayCompletedCount() {
        return dueTodayCompletedCount;
    }

    public int getProgressPercent() {
        return progressPercent;
    }

    public int getTodayProgressPercent() {
        return todayProgressPercent;
    }

    public int getHighPriorityPendingCount() {
        return highPriorityPendingCount;
    }

    public int getMediumPriorityPendingCount() {
        return mediumPriorityPendingCount;
    }

    public int getLowPriorityPendingCount() {
        return lowPriorityPendingCount;
    }

    public int getHighPriorityTotalCount() {
        return highPriorityTotalCount;
    }

    public int getMediumPriorityTotalCount() {
        return mediumPriorityTotalCount;
    }

    public int getLowPriorityTotalCount() {
        return lowPriorityTotalCount;
    }

    public int getCategoryTotalCount(Category category) {
        Integer count = categoryTotalCounts.get(category);
        return count != null ? count : 0;
    }

    public int getCategoryPendingCount(Category category) {
        Integer count = categoryPendingCounts.get(category);
        return count != null ? count : 0;
    }

    public int getCategoryCompletedCount(Category category) {
        Integer count = categoryCompletedCounts.get(category);
        return count != null ? count : 0;
    }
}
