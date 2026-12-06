package com.taskflow.app;

import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;
import com.taskflow.app.model.Task;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for Task, Priority, and Category domain models.
 */
public class TaskModelTest {

    @Test
    public void overdueDetection_handlesPendingCompletedAndFutureDates() {
        long now = 1_700_000_000_000L;

        Task overduePending = new Task();
        overduePending.setDueDateMillis(now - 60_000L);
        overduePending.setCompleted(false);
        assertTrue(overduePending.isOverdue(now));

        Task overdueCompleted = new Task();
        overdueCompleted.setDueDateMillis(now - 60_000L);
        overdueCompleted.setCompleted(true);
        assertFalse(overdueCompleted.isOverdue(now));

        Task futureTask = new Task();
        futureTask.setDueDateMillis(now + 60_000L);
        futureTask.setCompleted(false);
        assertFalse(futureTask.isOverdue(now));

        Task noDueDateTask = new Task();
        noDueDateTask.setDueDateMillis(0L);
        noDueDateTask.setCompleted(false);
        assertFalse(noDueDateTask.isOverdue(now));
    }

    @Test
    public void isDueToday_matchesSameCalendarDayOnly() {
        long now = 1_700_000_000_000L;
        Task sameMoment = new Task();
        sameMoment.setDueDateMillis(now + 1_000L);
        assertTrue(sameMoment.isDueToday(now));

        Task nextWeek = new Task();
        nextWeek.setDueDateMillis(now + 7L * 24L * 3600L * 1000L);
        assertFalse(nextWeek.isDueToday(now));
    }

    @Test
    public void copy_producesEqualIndependentInstance() {
        Task original = new Task();
        original.setId(42L);
        original.setTitle("Prepare demo");
        original.setDescription("Slide deck");
        original.setPriority(Priority.HIGH);
        original.setCategory(Category.WORK);

        Task copy = original.copy();
        assertNotSame(original, copy);
        assertEquals(original, copy);

        copy.setTitle("Changed");
        assertEquals("Prepare demo", original.getTitle());
    }

    @Test
    public void enumParsers_handleValidAndFallbackValues() {
        assertEquals(Priority.HIGH, Priority.fromString("high"));
        assertEquals(Priority.LOW, Priority.fromLevel(1));
        assertEquals(Priority.MEDIUM, Priority.fromString("unknown"));

        assertEquals(Category.FINANCE, Category.fromName("Finance"));
        assertEquals(Category.GENERAL, Category.fromName("nonexistent"));
    }
}
