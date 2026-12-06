package com.taskflow.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.taskflow.app.data.TaskContract.TaskEntry;
import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;
import com.taskflow.app.model.Task;

import java.util.ArrayList;
import java.util.List;

/**
 * SQLiteOpenHelper managing local persistence of all TaskFlow tasks.
 */
public class TaskDatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "taskflow.db";
    public static final int DATABASE_VERSION = 1;

    public TaskDatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TaskEntry.SQL_CREATE_TABLE);
        db.execSQL(TaskEntry.SQL_CREATE_INDEX_COMPLETED);
        db.execSQL(TaskEntry.SQL_CREATE_INDEX_DUE_DATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TaskEntry.TABLE_NAME);
        onCreate(db);
    }

    public synchronized long insertTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();
        long now = System.currentTimeMillis();
        if (task.getCreatedAtMillis() <= 0L) {
            task.setCreatedAtMillis(now);
        }
        task.setUpdatedAtMillis(now);
        ContentValues values = toContentValues(task);
        long id = db.insert(TaskEntry.TABLE_NAME, null, values);
        if (id != -1L) {
            task.setId(id);
        }
        return id;
    }

    public synchronized int updateTask(Task task) {
        SQLiteDatabase db = getWritableDatabase();
        task.setUpdatedAtMillis(System.currentTimeMillis());
        ContentValues values = toContentValues(task);
        return db.update(
                TaskEntry.TABLE_NAME,
                values,
                TaskEntry._ID + " = ?",
                new String[]{String.valueOf(task.getId())}
        );
    }

    public synchronized int setTaskCompleted(long taskId, boolean completed) {
        SQLiteDatabase db = getWritableDatabase();
        long now = System.currentTimeMillis();
        ContentValues values = new ContentValues();
        values.put(TaskEntry.COL_IS_COMPLETED, completed ? 1 : 0);
        values.put(TaskEntry.COL_UPDATED_AT, now);
        values.put(TaskEntry.COL_COMPLETED_AT, completed ? now : 0L);
        return db.update(
                TaskEntry.TABLE_NAME,
                values,
                TaskEntry._ID + " = ?",
                new String[]{String.valueOf(taskId)}
        );
    }

    public synchronized int deleteTask(long taskId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(
                TaskEntry.TABLE_NAME,
                TaskEntry._ID + " = ?",
                new String[]{String.valueOf(taskId)}
        );
    }

    public synchronized int deleteCompletedTasks() {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(
                TaskEntry.TABLE_NAME,
                TaskEntry.COL_IS_COMPLETED + " = ?",
                new String[]{"1"}
        );
    }

    public synchronized int deleteAllTasks() {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TaskEntry.TABLE_NAME, null, null);
    }

    public synchronized Task getTaskById(long taskId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TaskEntry.TABLE_NAME,
                null,
                TaskEntry._ID + " = ?",
                new String[]{String.valueOf(taskId)},
                null,
                null,
                null
        );
        try {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    public synchronized List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(
                TaskEntry.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                TaskEntry.COL_IS_COMPLETED + " ASC, " + TaskEntry.COL_CREATED_AT + " DESC"
        );
        try {
            while (cursor.moveToNext()) {
                tasks.add(fromCursor(cursor));
            }
        } finally {
            cursor.close();
        }
        return tasks;
    }

    private ContentValues toContentValues(Task task) {
        ContentValues values = new ContentValues();
        values.put(TaskEntry.COL_TITLE, task.getTitle());
        values.put(TaskEntry.COL_DESCRIPTION, task.getDescription());
        values.put(TaskEntry.COL_PRIORITY, task.getPriority().name());
        values.put(TaskEntry.COL_CATEGORY, task.getCategory().name());
        values.put(TaskEntry.COL_DUE_DATE, task.getDueDateMillis());
        values.put(TaskEntry.COL_REMINDER_ENABLED, task.isReminderEnabled() ? 1 : 0);
        values.put(TaskEntry.COL_REMINDER_TIME, task.getReminderTimeMillis());
        values.put(TaskEntry.COL_IS_COMPLETED, task.isCompleted() ? 1 : 0);
        values.put(TaskEntry.COL_CREATED_AT, task.getCreatedAtMillis());
        values.put(TaskEntry.COL_UPDATED_AT, task.getUpdatedAtMillis());
        values.put(TaskEntry.COL_COMPLETED_AT, task.getCompletedAtMillis());
        return values;
    }

    private Task fromCursor(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(TaskEntry._ID));
        String title = cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COL_TITLE));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COL_DESCRIPTION));
        Priority priority = Priority.fromString(
                cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COL_PRIORITY)));
        Category category = Category.fromName(
                cursor.getString(cursor.getColumnIndexOrThrow(TaskEntry.COL_CATEGORY)));
        long dueDate = cursor.getLong(cursor.getColumnIndexOrThrow(TaskEntry.COL_DUE_DATE));
        boolean reminderEnabled = cursor.getInt(cursor.getColumnIndexOrThrow(TaskEntry.COL_REMINDER_ENABLED)) == 1;
        long reminderTime = cursor.getLong(cursor.getColumnIndexOrThrow(TaskEntry.COL_REMINDER_TIME));
        boolean completed = cursor.getInt(cursor.getColumnIndexOrThrow(TaskEntry.COL_IS_COMPLETED)) == 1;
        long createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(TaskEntry.COL_CREATED_AT));
        long updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow(TaskEntry.COL_UPDATED_AT));
        long completedAt = cursor.getLong(cursor.getColumnIndexOrThrow(TaskEntry.COL_COMPLETED_AT));

        return new Task(
                id,
                title,
                description,
                priority,
                category,
                dueDate,
                reminderEnabled,
                reminderTime,
                completed,
                createdAt,
                updatedAt,
                completedAt
        );
    }
}
