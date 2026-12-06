package com.taskflow.app.ui.taskform;

import android.widget.Toast;

import com.taskflow.app.model.Task;

/**
 * Screen 3: Create New Task screen.
 */
public class AddTaskActivity extends BaseTaskFormActivity {

    @Override
    protected boolean isEditMode() {
        return false;
    }

    @Override
    protected Task provideTaskForForm() {
        return null;
    }

    @Override
    protected void onSaveTask(Task task) {
        long id = repository.addTask(task);
        if (id != -1L) {
            Toast.makeText(this, "Task created", Toast.LENGTH_SHORT).show();
        }
    }
}
