package com.taskflow.app.domain;

import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;
import com.taskflow.app.model.Task;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Pure Java calculator for task counters, progress percentages, and breakdowns.
 */
public final class TaskStatsCalculator {

    private TaskStatsCalculator() {
    }

    public static TaskStats calculate(List<Task> tasks, long nowMillis) {
        Map<Category, Integer> catTotals = new EnumMap<>(Category.class);
        Map<Category, Integer> catPending = new EnumMap<>(Category.class);
        Map<Category, Integer> catCompleted = new EnumMap<>(Category.class);
        for (Category c : Category.values()) {
            catTotals.put(c, 0);
            catPending.put(c, 0);
            catCompleted.put(c, 0);
        }

        if (tasks == null || tasks.isEmpty()) {
            return new TaskStats(0, 0, 0, 0, 0, 0, 0, 0,
                    0, 0, 0, 0, 0, 0,
                    catTotals, catPending, catCompleted);
        }

        int total = 0;
        int completed = 0;
        int pending = 0;
        int overdue = 0;
        int dueTodayTotal = 0;
        int dueTodayCompleted = 0;
        int highPending = 0, medPending = 0, lowPending = 0;
        int highTotal = 0, medTotal = 0, lowTotal = 0;

        for (Task task : tasks) {
            if (task == null) {
                continue;
            }
            total++;
            Category cat = task.getCategory();
            catTotals.put(cat, catTotals.get(cat) + 1);

            Priority priority = task.getPriority();
            if (priority == Priority.HIGH) highTotal++;
            else if (priority == Priority.MEDIUM) medTotal++;
            else lowTotal++;

            if (task.isDueToday(nowMillis)) {
                dueTodayTotal++;
                if (task.isCompleted()) {
                    dueTodayCompleted++;
                }
            }

            if (task.isCompleted()) {
                completed++;
                catCompleted.put(cat, catCompleted.get(cat) + 1);
            } else {
                pending++;
                catPending.put(cat, catPending.get(cat) + 1);
                if (priority == Priority.HIGH) highPending++;
                else if (priority == Priority.MEDIUM) medPending++;
                else lowPending++;

                if (task.isOverdue(nowMillis)) {
                    overdue++;
                }
            }
        }

        int progressPercent = total > 0 ? Math.round((completed * 100f) / total) : 0;
        int todayProgressPercent = dueTodayTotal > 0 ? Math.round((dueTodayCompleted * 100f) / dueTodayTotal) : 0;

        return new TaskStats(
                total,
                pending,
                completed,
                overdue,
                dueTodayTotal,
                dueTodayCompleted,
                progressPercent,
                todayProgressPercent,
                highPending,
                medPending,
                lowPending,
                highTotal,
                medTotal,
                lowTotal,
                catTotals,
                catPending,
                catCompleted
        );
    }
}
