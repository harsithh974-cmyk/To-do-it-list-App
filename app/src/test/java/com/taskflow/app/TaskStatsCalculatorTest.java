package com.taskflow.app;

import com.taskflow.app.domain.TaskStats;
import com.taskflow.app.domain.TaskStatsCalculator;
import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;
import com.taskflow.app.model.Task;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for task progress percentage, remaining counter, overdue count, and breakdowns.
 */
public class TaskStatsCalculatorTest {

    @Test
    public void calculate_emptyList_returnsZeroedStats() {
        TaskStats stats = TaskStatsCalculator.calculate(Collections.emptyList(), 1_700_000_000_000L);
        assertEquals(0, stats.getTotalCount());
        assertEquals(0, stats.getPendingCount());
        assertEquals(0, stats.getCompletedCount());
        assertEquals(0, stats.getOverdueCount());
        assertEquals(0, stats.getProgressPercent());
    }

    @Test
    public void calculate_computesProgressOverdueAndCategoryCounts() {
        long now = 1_700_000_000_000L;

        Task doneWork = new Task(1, "A", "", Priority.HIGH, Category.WORK,
                now, false, 0L, true, now, now, now);
        Task pendingWork = new Task(2, "B", "", Priority.MEDIUM, Category.WORK,
                now + 3_600_000L, false, 0L, false, now, now, 0L);
        Task overdueFinance = new Task(3, "C", "", Priority.HIGH, Category.FINANCE,
                now - 3_600_000L, false, 0L, false, now, now, 0L);
        Task doneStudy = new Task(4, "D", "", Priority.LOW, Category.STUDY,
                now + 86_400_000L * 3, false, 0L, true, now, now, now);

        TaskStats stats = TaskStatsCalculator.calculate(
                Arrays.asList(doneWork, pendingWork, overdueFinance, doneStudy), now);

        assertEquals(4, stats.getTotalCount());
        assertEquals(2, stats.getPendingCount());
        assertEquals(2, stats.getCompletedCount());
        assertEquals(1, stats.getOverdueCount());
        assertEquals(50, stats.getProgressPercent());

        assertEquals(2, stats.getCategoryTotalCount(Category.WORK));
        assertEquals(1, stats.getCategoryPendingCount(Category.WORK));
        assertEquals(1, stats.getCategoryCompletedCount(Category.WORK));

        assertEquals(1, stats.getHighPriorityPendingCount());
        assertEquals(2, stats.getHighPriorityTotalCount());
        assertEquals(1, stats.getMediumPriorityPendingCount());
        assertEquals(0, stats.getLowPriorityPendingCount());
    }
}
