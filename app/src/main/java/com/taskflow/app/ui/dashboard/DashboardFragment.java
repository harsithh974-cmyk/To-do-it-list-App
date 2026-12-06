package com.taskflow.app.ui.dashboard;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.taskflow.app.R;
import com.taskflow.app.data.SettingsManager;
import com.taskflow.app.data.TaskRepository;
import com.taskflow.app.domain.DateUtils;
import com.taskflow.app.domain.SortOrder;
import com.taskflow.app.domain.TaskFilter;
import com.taskflow.app.domain.TaskStats;
import com.taskflow.app.domain.TaskStatsCalculator;
import com.taskflow.app.model.Task;
import com.taskflow.app.ui.MainActivity;
import com.taskflow.app.ui.adapter.CategoryCardAdapter;
import com.taskflow.app.ui.adapter.SwipeToDeleteCallback;
import com.taskflow.app.ui.adapter.TaskAdapter;
import com.taskflow.app.ui.adapter.TaskListItem;
import com.taskflow.app.ui.common.TaskActionHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Screen 1: Daily Dashboard showing greeting, remaining counter, progress bar, overdue alert,
 * quick-add EditText, category cards, and Today's Focus tasks.
 */
public class DashboardFragment extends Fragment implements
        TaskRepository.OnTasksChangedListener,
        TaskAdapter.TaskInteractionListener {

    private TaskRepository repository;
    private SettingsManager settingsManager;

    private TextView tvDate, tvGreeting, tvRemaining, tvProgressPct, tvProgressSub;
    private LinearProgressIndicator progressDashboard;
    private MaterialCardView cardOverdueAlert;
    private TextView tvOverdueBanner, tvEmpty;
    private EditText etQuickAdd;

    private CategoryCardAdapter categoryAdapter;
    private TaskAdapter taskAdapter;
    private View rootView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        this.rootView = view;

        repository = TaskRepository.getInstance(requireContext());
        settingsManager = repository.getSettingsManager();

        tvDate = view.findViewById(R.id.tv_dashboard_date);
        tvGreeting = view.findViewById(R.id.tv_dashboard_greeting);
        tvRemaining = view.findViewById(R.id.tv_dashboard_remaining);
        tvProgressPct = view.findViewById(R.id.tv_dashboard_progress_pct);
        tvProgressSub = view.findViewById(R.id.tv_dashboard_progress_sub);
        progressDashboard = view.findViewById(R.id.progress_dashboard);
        cardOverdueAlert = view.findViewById(R.id.card_overdue_alert);
        tvOverdueBanner = view.findViewById(R.id.tv_overdue_banner);
        tvEmpty = view.findViewById(R.id.tv_dashboard_empty);
        etQuickAdd = view.findViewById(R.id.et_dashboard_quick_add);

        view.findViewById(R.id.btn_dashboard_quick_add).setOnClickListener(v -> submitQuickAdd());
        etQuickAdd.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitQuickAdd();
                return true;
            }
            return false;
        });

        cardOverdueAlert.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openTasksFilteredOverdue();
            }
        });

        view.findViewById(R.id.tv_dashboard_see_all_cats).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openAllTasks();
            }
        });

        view.findViewById(R.id.tv_dashboard_view_all_tasks).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openAllTasks();
            }
        });

        RecyclerView rvCategories = view.findViewById(R.id.rv_dashboard_categories);
        rvCategories.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        categoryAdapter = new CategoryCardAdapter(category -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openTasksWithCategory(category);
            }
        });
        rvCategories.setAdapter(categoryAdapter);

        RecyclerView rvTasks = view.findViewById(R.id.rv_dashboard_tasks);
        rvTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        taskAdapter = new TaskAdapter(this);
        rvTasks.setAdapter(taskAdapter);

        new ItemTouchHelper(new SwipeToDeleteCallback(
                requireContext(),
                taskAdapter,
                task -> TaskActionHelper.deleteWithUndo(rootView, repository, task)
        )).attachToRecyclerView(rvTasks);
    }

    @Override
    public void onStart() {
        super.onStart();
        repository.addListener(this);
        refreshDashboard();
    }

    @Override
    public void onStop() {
        repository.removeListener(this);
        super.onStop();
    }

    @Override
    public void onTasksChanged() {
        if (isAdded()) {
            refreshDashboard();
        }
    }

    private void submitQuickAdd() {
        String title = etQuickAdd.getText() != null ? etQuickAdd.getText().toString().trim() : "";
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(requireContext(), "Enter a task title first", Toast.LENGTH_SHORT).show();
            return;
        }
        repository.quickAddTask(title);
        etQuickAdd.setText("");
    }

    private void refreshDashboard() {
        long now = System.currentTimeMillis();
        List<Task> allTasks = repository.getAllTasks();
        TaskStats stats = TaskStatsCalculator.calculate(allTasks, now);

        tvDate.setText(DateUtils.formatFullTodayHeader(now));
        tvGreeting.setText(DateUtils.getGreeting(now) + ", " + settingsManager.getUserName() + "!");

        int remaining = stats.getPendingCount();
        tvRemaining.setText(remaining == 1
                ? "You have 1 pending task to tackle."
                : "You have " + remaining + " pending tasks to tackle.");

        int pct = stats.getProgressPercent();
        tvProgressPct.setText(pct + "%");
        progressDashboard.setProgressCompat(pct, true);
        tvProgressSub.setText(stats.getCompletedCount() + " of " + stats.getTotalCount() + " tasks completed");

        int overdue = stats.getOverdueCount();
        if (overdue > 0) {
            cardOverdueAlert.setVisibility(View.VISIBLE);
            tvOverdueBanner.setText(overdue == 1
                    ? "1 overdue task needs attention"
                    : overdue + " overdue tasks need attention");
        } else {
            cardOverdueAlert.setVisibility(View.GONE);
        }

        categoryAdapter.updateStats(stats);

        boolean showCompleted = settingsManager.isShowCompletedOnDashboard();
        List<Task> focusCandidates = new ArrayList<>();
        for (Task task : allTasks) {
            if (task.isCompleted() && !showCompleted) {
                continue;
            }
            if (task.isOverdue(now) || task.isDueToday(now) || !task.hasDueDate()) {
                focusCandidates.add(task);
            }
        }
        // Fallback: if nothing is due today, show top pending tasks so dashboard feels actionable
        if (focusCandidates.isEmpty()) {
            for (Task task : allTasks) {
                if (!task.isCompleted() || showCompleted) {
                    focusCandidates.add(task);
                }
            }
        }
        Collections.sort(focusCandidates, TaskFilter.comparatorFor(SortOrder.DUE_DATE));

        int limit = Math.min(focusCandidates.size(), 8);
        List<TaskListItem> items = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            items.add(TaskListItem.task(focusCandidates.get(i)));
        }

        taskAdapter.submitItems(items);
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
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
        // Dashboard focus list has no collapsible headers
    }
}
