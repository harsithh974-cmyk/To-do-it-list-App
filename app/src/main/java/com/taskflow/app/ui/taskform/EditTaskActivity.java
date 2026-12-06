package com.taskflow.app.ui.taskform;

import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.taskflow.app.model.Task;

/**
 * Screen 4: Edit Existing Task screen.
 */
public class EditTaskActivity extends BaseTaskFormActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";
    private Task loadedTask;

    @Override
    protected boolean isEditMode() {
        return true;
    }

    @Override
    protected Task provideTaskForForm() {
        if (loadedTask == null) {
            long taskId = getIntent().getLongExtra(EXTRA_TASK_ID, -1L);
            if (taskId > 0L) {
                loadedTask = repository.getTaskById(taskId);
            }
        }
        return loadedTask;
    }

    @Override
    protected void onSaveTask(Task task) {
        if (repository.updateTask(task)) {
            Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDeleteTaskRequested() {
        if (loadedTask == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete \"" + loadedTask.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    repository.deleteTask(loadedTask.getId());
                    Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
