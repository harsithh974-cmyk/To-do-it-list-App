package com.taskflow.app.ui.common;

import android.content.Context;
import android.content.Intent;
import android.view.View;

import com.google.android.material.snackbar.Snackbar;
import com.taskflow.app.R;
import com.taskflow.app.data.TaskRepository;
import com.taskflow.app.model.Task;
import com.taskflow.app.ui.taskform.EditTaskActivity;

/**
 * Shared UI actions for opening, deleting (with undo), and toggling task completion.
 */
public final class TaskActionHelper {

    private TaskActionHelper() {
    }

    public static void openEditTask(Context context, Task task) {
        if (context == null || task == null) {
            return;
        }
        Intent intent = new Intent(context, EditTaskActivity.class);
        intent.putExtra(EditTaskActivity.EXTRA_TASK_ID, task.getId());
        context.startActivity(intent);
    }

    public static void deleteWithUndo(View anchorView, TaskRepository repository, Task task) {
        if (anchorView == null || repository == null || task == null) {
            return;
        }
        Task snapshot = task.copy();
        repository.deleteTask(task.getId());
        Snackbar snackbar = Snackbar.make(
                anchorView,
                "Deleted \"" + snapshot.getTitle() + "\"",
                Snackbar.LENGTH_LONG
        );
        snackbar.setAction("UNDO", v -> repository.restoreTask(snapshot));
        snackbar.setActionTextColor(anchorView.getResources().getColor(R.color.violet_200, null));
        snackbar.show();
    }
}
