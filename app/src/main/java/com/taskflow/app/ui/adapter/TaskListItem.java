package com.taskflow.app.ui.adapter;

import com.taskflow.app.model.Task;

import java.util.Objects;

/**
 * Union item model for sectioned RecyclerView lists (section headers and task rows).
 */
public class TaskListItem {

    public static final int TYPE_HEADER = 0;
    public static final int TYPE_TASK = 1;

    private final int viewType;
    private final String sectionId;
    private final String headerTitle;
    private final int headerCount;
    private final boolean expanded;
    private final Task task;

    private TaskListItem(int viewType,
                         String sectionId,
                         String headerTitle,
                         int headerCount,
                         boolean expanded,
                         Task task) {
        this.viewType = viewType;
        this.sectionId = sectionId;
        this.headerTitle = headerTitle;
        this.headerCount = headerCount;
        this.expanded = expanded;
        this.task = task;
    }

    public static TaskListItem header(String sectionId, String title, int count, boolean expanded) {
        return new TaskListItem(TYPE_HEADER, sectionId, title, count, expanded, null);
    }

    public static TaskListItem task(Task task) {
        return new TaskListItem(TYPE_TASK, "", "", 0, true, task);
    }

    public int getViewType() {
        return viewType;
    }

    public String getSectionId() {
        return sectionId;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public int getHeaderCount() {
        return headerCount;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public Task getTask() {
        return task;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaskListItem)) return false;
        TaskListItem that = (TaskListItem) o;
        return viewType == that.viewType
                && headerCount == that.headerCount
                && expanded == that.expanded
                && Objects.equals(sectionId, that.sectionId)
                && Objects.equals(headerTitle, that.headerTitle)
                && Objects.equals(task, that.task);
    }

    @Override
    public int hashCode() {
        return Objects.hash(viewType, sectionId, headerTitle, headerCount, expanded, task);
    }
}
