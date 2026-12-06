package com.taskflow.app;

import com.taskflow.app.domain.SortOrder;
import com.taskflow.app.domain.TaskFilter;
import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;
import com.taskflow.app.model.Task;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for search, filtering, and sorting logic.
 */
public class TaskFilterTest {

    private static final long NOW = 1_700_000_000_000L;
    private List<Task> sampleTasks;

    @Before
    public void setUp() {
        Task t1 = new Task(1, "Design SaaS dashboard", "Navy and violet UI", Priority.HIGH,
                Category.WORK, NOW + 3_600_000L, false, 0L, false, NOW - 5_000L, NOW, 0L);

        Task t2 = new Task(2, "Pay electricity bill", "Auto-debit check", Priority.HIGH,
                Category.FINANCE, NOW - 3_600_000L, false, 0L, false, NOW - 4_000L, NOW, 0L);

        Task t3 = new Task(3, "Buy coffee beans", "Espresso roast", Priority.LOW,
                Category.SHOPPING, NOW + 7_200_000L, false, 0L, true, NOW - 3_000L, NOW, NOW);

        Task t4 = new Task(4, "Algorithm practice", "Graph traversal notes", Priority.MEDIUM,
                Category.STUDY, 0L, false, 0L, false, NOW - 2_000L, NOW, 0L);

        sampleTasks = Arrays.asList(t1, t2, t3, t4);
    }

    @Test
    public void searchQuery_matchesTitleDescriptionAndCategory() {
        TaskFilter filter = new TaskFilter();
        filter.setQuery("violet");
        List<Task> byDesc = filter.apply(sampleTasks, NOW);
        assertEquals(1, byDesc.size());
        assertEquals(1L, byDesc.get(0).getId());

        filter.setQuery("finance");
        List<Task> byCat = filter.apply(sampleTasks, NOW);
        assertEquals(1, byCat.size());
        assertEquals(2L, byCat.get(0).getId());
    }

    @Test
    public void statusFilter_filtersPendingCompletedAndOverdue() {
        TaskFilter filter = new TaskFilter();

        filter.setStatusFilter(TaskFilter.StatusFilter.PENDING);
        assertEquals(3, filter.apply(sampleTasks, NOW).size());

        filter.setStatusFilter(TaskFilter.StatusFilter.COMPLETED);
        List<Task> completed = filter.apply(sampleTasks, NOW);
        assertEquals(1, completed.size());
        assertEquals(3L, completed.get(0).getId());

        filter.setStatusFilter(TaskFilter.StatusFilter.OVERDUE);
        List<Task> overdue = filter.apply(sampleTasks, NOW);
        assertEquals(1, overdue.size());
        assertEquals(2L, overdue.get(0).getId());
    }

    @Test
    public void priorityAndCategoryFilters_combineCleanly() {
        TaskFilter filter = new TaskFilter();
        filter.setPriorityFilter(Priority.HIGH);
        filter.setCategoryFilter(Category.WORK);

        List<Task> result = filter.apply(sampleTasks, NOW);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }

    @Test
    public void sortOrders_orderTasksCorrectly() {
        TaskFilter filter = new TaskFilter();

        filter.setSortOrder(SortOrder.DUE_DATE);
        List<Task> byDue = filter.apply(sampleTasks, NOW);
        assertEquals(2L, byDue.get(0).getId());
        assertEquals(4L, byDue.get(3).getId()); // no due date comes last

        filter.setSortOrder(SortOrder.TITLE_ASC);
        List<Task> byTitle = filter.apply(sampleTasks, NOW);
        assertEquals("Algorithm practice", byTitle.get(0).getTitle());

        filter.setSortOrder(SortOrder.PRIORITY);
        List<Task> byPriority = filter.apply(sampleTasks, NOW);
        assertEquals(Priority.HIGH, byPriority.get(0).getPriority());
        assertEquals(Priority.LOW, byPriority.get(3).getPriority());
    }
}
