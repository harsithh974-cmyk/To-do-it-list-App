package com.taskflow.app.data;

import android.provider.BaseColumns;

/**
 * SQLite schema contract for TaskFlow local storage.
 */
public final class TaskContract {

    private TaskContract() {
    }

    public static final class TaskEntry implements BaseColumns {
        public static final String TABLE_NAME = "tasks";
        public static final String COL_TITLE = "title";
        public static final String COL_DESCRIPTION = "description";
        public static final String COL_PRIORITY = "priority";
        public static final String COL_CATEGORY = "category";
        public static final String COL_DUE_DATE = "due_date";
        public static final String COL_REMINDER_ENABLED = "reminder_enabled";
        public static final String COL_REMINDER_TIME = "reminder_time";
        public static final String COL_IS_COMPLETED = "is_completed";
        public static final String COL_CREATED_AT = "created_at";
        public static final String COL_UPDATED_AT = "updated_at";
        public static final String COL_COMPLETED_AT = "completed_at";

        public static final String SQL_CREATE_TABLE =
                "CREATE TABLE " + TABLE_NAME + " ("
                        + _ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + COL_TITLE + " TEXT NOT NULL, "
                        + COL_DESCRIPTION + " TEXT DEFAULT '', "
                        + COL_PRIORITY + " TEXT NOT NULL DEFAULT 'MEDIUM', "
                        + COL_CATEGORY + " TEXT NOT NULL DEFAULT 'GENERAL', "
                        + COL_DUE_DATE + " INTEGER NOT NULL DEFAULT 0, "
                        + COL_REMINDER_ENABLED + " INTEGER NOT NULL DEFAULT 0, "
                        + COL_REMINDER_TIME + " INTEGER NOT NULL DEFAULT 0, "
                        + COL_IS_COMPLETED + " INTEGER NOT NULL DEFAULT 0, "
                        + COL_CREATED_AT + " INTEGER NOT NULL, "
                        + COL_UPDATED_AT + " INTEGER NOT NULL, "
                        + COL_COMPLETED_AT + " INTEGER NOT NULL DEFAULT 0"
                        + ")";

        public static final String SQL_CREATE_INDEX_COMPLETED =
                "CREATE INDEX idx_tasks_completed ON " + TABLE_NAME + " (" + COL_IS_COMPLETED + ")";

        public static final String SQL_CREATE_INDEX_DUE_DATE =
                "CREATE INDEX idx_tasks_due_date ON " + TABLE_NAME + " (" + COL_DUE_DATE + ")";
    }
}
