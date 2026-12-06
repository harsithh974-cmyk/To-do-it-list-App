package com.taskflow.app.ui.completed;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.taskflow.app.R;
import com.taskflow.app.data.TaskRepository;
import com.taskflow.app.domain.TaskStats;
import com.taskflow.app.domain.TaskStatsCalculator;
import com.taskflow.app.model.Task;
import com.taskflow.app.ui.adapter.SwipeToDeleteCallback;
import com.taskflow.app.ui.adapter.TaskAdapter;
import com.taskflow.app.ui.adapter.TaskListItem;
import com.taskflow.app.ui.common.TaskActionHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Screen 5: Completed Tasks screen allowing review, restoration to pending, or bulk clearing.
 */
public class CompletedTasksFragment extends Fragment implements
        TaskRepository.OnTasksChangedListener,
        TaskAdapter.TaskInteractionListener {

    private TaskRepository repository;
    private TextView tvHeadline, tvRateSub;
    private MaterialButton btnClearCompleted;
    private View layoutEmpty;
    private TaskAdapter adapter;
    private View rootView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_completed_tasks, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        this.rootView = view;

        repository = TaskRepository.getInstance(requireContext());
        tvHeadline = view.findViewById(R.id.tv_completed_count_headline);
        tvRateSub = view.findViewById(R.id.tv_completed_rate_sub);
        btnClearCompleted = view.findViewById(R.id.btn_clear_completed);
        layoutEmpty = view.findViewById(R.id.layout_completed_empty);

        RecyclerView rv = view.findViewById(R.id.rv_completed_tasks);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TaskAdapter(this);
        rv.setAdapter(adapter);

        new ItemTouchHelper(new SwipeToDeleteCallback(
                requireContext(),
                adapter,
                task -> TaskActionHelper.deleteWithUndo(rootView, repository, task)
        )).attachToRecyclerView(rv);

        btnClearCompleted.setOnClickListener(v -> confirmClearCompleted());
    }

    @Override
    public void onStart() {
        super.onStart();
        repository.addListener(this);
        refreshCompleted();
    }

    @Override
    public void onStop() {
        repository.removeListener(this);
        super.onStop();
    }

    @Override
    public void onTasksChanged() {
        if (isAdded()) {
            refreshCompleted();
        }
    }

    private void confirmClearCompleted() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Clear Completed Tasks")
                .setMessage("Permanently remove all completed tasks?")
                .setPositiveButton("Clear All", (dialog, which) -> repository.deleteCompletedTasks())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void refreshCompleted() {
        List<Task> all = repository.getAllTasks();
        TaskStats stats = TaskStatsCalculator.calculate(all, System.currentTimeMillis());

        List<Task> completed = new ArrayList<>();
        for (Task task : all) {
            if (task.isCompleted()) {
                completed.add(task);
            }
        }
        Collections.sort(completed, (a, b) -> Long.compare(b.getCompletedAtMillis(), a.getCompletedAtMillis()));

        List<TaskListItem> items = new ArrayList<>();
        for (Task task : completed) {
            items.add(TaskListItem.task(task));
        }

        int count = completed.size();
        tvHeadline.setText(count == 1 ? "1 Completed Task" : count + " Completed Tasks");
        tvRateSub.setText(stats.getProgressPercent() + "% overall completion • Uncheck to restore");
        btnClearCompleted.setEnabled(count > 0);
        btnClearCompleted.setAlpha(count > 0 ? 1.0f : 0.45f);

        adapter.submitItems(items);
        layoutEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onTaskClicked(Task task) {
        TaskActionHelper.openEditTask(requireContext(), task);
    }

    @Override
    public void onTaskCheckChanged(Task task, boolean isCompleted) {
        repository.setTaskCompleted(task.getId(), isCompleted);
    }

    @Override
    public void onSectionHeaderClicked(String sectionId) {
    }
}
