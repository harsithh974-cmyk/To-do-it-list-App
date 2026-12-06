package com.taskflow.app.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.taskflow.app.R;
import com.taskflow.app.data.TaskRepository;
import com.taskflow.app.domain.TaskFilter;
import com.taskflow.app.domain.TaskStats;
import com.taskflow.app.domain.TaskStatsCalculator;
import com.taskflow.app.model.Category;
import com.taskflow.app.ui.completed.CompletedTasksFragment;
import com.taskflow.app.ui.dashboard.DashboardFragment;
import com.taskflow.app.ui.settings.SettingsFragment;
import com.taskflow.app.ui.stats.StatisticsFragment;
import com.taskflow.app.ui.taskform.AddTaskActivity;
import com.taskflow.app.ui.tasks.AllTasksFragment;

/**
 * Main host activity coordinating the 5 primary navigation tabs, live remaining counter, and Add Task FAB.
 */
public class MainActivity extends AppCompatActivity implements TaskRepository.OnTasksChangedListener {

    private static final String STATE_TAB_ID = "state_selected_tab_id";

    private TaskRepository repository;
    private TextView tvToolbarTitle;
    private TextView tvRemainingBadge;
    private BottomNavigationView bottomNavigation;
    private FloatingActionButton fabAddTask;

    private Category pendingCategoryFilter = null;
    private TaskFilter.StatusFilter pendingStatusFilter = null;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    repository.rescheduleAllReminders();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = TaskRepository.getInstance(this);
        repository.seedDemoTasksIfFirstLaunch();

        tvToolbarTitle = findViewById(R.id.tv_toolbar_title);
        tvRemainingBadge = findViewById(R.id.tv_toolbar_remaining_badge);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        fabAddTask = findViewById(R.id.fab_add_task);

        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddTaskActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            showTab(id);
            return true;
        });

        int initialTab = savedInstanceState != null
                ? savedInstanceState.getInt(STATE_TAB_ID, R.id.nav_dashboard)
                : R.id.nav_dashboard;
        bottomNavigation.setSelectedItemId(initialTab);

        requestNotificationPermissionIfNeeded();
        refreshRemainingBadge();
    }

    @Override
    protected void onStart() {
        super.onStart();
        repository.addListener(this);
        refreshRemainingBadge();
    }

    @Override
    protected void onStop() {
        repository.removeListener(this);
        super.onStop();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (bottomNavigation != null) {
            outState.putInt(STATE_TAB_ID, bottomNavigation.getSelectedItemId());
        }
    }

    @Override
    public void onTasksChanged() {
        refreshRemainingBadge();
    }

    public void refreshRemainingBadge() {
        TaskStats stats = TaskStatsCalculator.calculate(
                repository.getAllTasks(), System.currentTimeMillis());
        int remaining = stats.getPendingCount();
        tvRemainingBadge.setText(remaining == 1 ? "1 remaining" : remaining + " remaining");
    }

    public void openAllTasks() {
        pendingCategoryFilter = null;
        pendingStatusFilter = null;
        bottomNavigation.setSelectedItemId(R.id.nav_tasks);
    }

    public void openTasksWithCategory(Category category) {
        pendingCategoryFilter = category;
        pendingStatusFilter = null;
        bottomNavigation.setSelectedItemId(R.id.nav_tasks);
    }

    public void openTasksFilteredOverdue() {
        pendingCategoryFilter = null;
        pendingStatusFilter = TaskFilter.StatusFilter.OVERDUE;
        bottomNavigation.setSelectedItemId(R.id.nav_tasks);
    }

    private void showTab(int itemId) {
        Fragment fragment;
        String title;
        boolean showFab = true;

        if (itemId == R.id.nav_tasks) {
            AllTasksFragment allTasksFragment = AllTasksFragment.newInstance(
                    pendingCategoryFilter, pendingStatusFilter);
            pendingCategoryFilter = null;
            pendingStatusFilter = null;
            fragment = allTasksFragment;
            title = getString(R.string.all_tasks_title);
        } else if (itemId == R.id.nav_completed) {
            fragment = new CompletedTasksFragment();
            title = getString(R.string.completed_title);
        } else if (itemId == R.id.nav_stats) {
            fragment = new StatisticsFragment();
            title = getString(R.string.stats_title);
            showFab = false;
        } else if (itemId == R.id.nav_settings) {
            fragment = new SettingsFragment();
            title = getString(R.string.settings_title);
            showFab = false;
        } else {
            fragment = new DashboardFragment();
            title = getString(R.string.dashboard_title);
        }

        tvToolbarTitle.setText(title);
        if (showFab) {
            fabAddTask.show();
        } else {
            fabAddTask.hide();
        }

        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }
}
