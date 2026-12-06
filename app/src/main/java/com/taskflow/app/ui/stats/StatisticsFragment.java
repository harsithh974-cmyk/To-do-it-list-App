package com.taskflow.app.ui.stats;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.taskflow.app.R;
import com.taskflow.app.data.TaskRepository;
import com.taskflow.app.domain.TaskStats;
import com.taskflow.app.domain.TaskStatsCalculator;
import com.taskflow.app.model.Task;

import java.util.List;

/**
 * Screen 6: Productivity Statistics screen displaying completion %, KPI counters,
 * priority distribution bars, and category breakdown chart.
 */
public class StatisticsFragment extends Fragment implements TaskRepository.OnTasksChangedListener {

    private TaskRepository repository;

    private TextView tvPercent, tvRatio, tvTodaySummary;
    private LinearProgressIndicator progressOverall;
    private TextView tvTotal, tvPending, tvCompleted, tvOverdue;
    private TextView tvHighCount, tvMediumCount, tvLowCount;
    private LinearProgressIndicator progressHigh, progressMedium, progressLow;
    private CategoryChartView categoryChartView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_statistics, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = TaskRepository.getInstance(requireContext());

        tvPercent = view.findViewById(R.id.tv_stats_percent);
        tvRatio = view.findViewById(R.id.tv_stats_ratio);
        tvTodaySummary = view.findViewById(R.id.tv_stats_today_summary);
        progressOverall = view.findViewById(R.id.progress_stats_overall);

        tvTotal = view.findViewById(R.id.tv_kpi_total);
        tvPending = view.findViewById(R.id.tv_kpi_pending);
        tvCompleted = view.findViewById(R.id.tv_kpi_completed);
        tvOverdue = view.findViewById(R.id.tv_kpi_overdue);

        tvHighCount = view.findViewById(R.id.tv_priority_high_count);
        tvMediumCount = view.findViewById(R.id.tv_priority_medium_count);
        tvLowCount = view.findViewById(R.id.tv_priority_low_count);
        progressHigh = view.findViewById(R.id.progress_priority_high);
        progressMedium = view.findViewById(R.id.progress_priority_medium);
        progressLow = view.findViewById(R.id.progress_priority_low);

        categoryChartView = view.findViewById(R.id.category_chart_view);
    }

    @Override
    public void onStart() {
        super.onStart();
        repository.addListener(this);
        refreshStats();
    }

    @Override
    public void onStop() {
        repository.removeListener(this);
        super.onStop();
    }

    @Override
    public void onTasksChanged() {
        if (isAdded()) {
            refreshStats();
        }
    }

    private void refreshStats() {
        List<Task> all = repository.getAllTasks();
        TaskStats stats = TaskStatsCalculator.calculate(all, System.currentTimeMillis());

        tvPercent.setText(stats.getProgressPercent() + "%");
        tvRatio.setText(stats.getCompletedCount() + " of " + stats.getTotalCount() + " completed");
        progressOverall.setProgressCompat(stats.getProgressPercent(), true);
        tvTodaySummary.setText("Today's due tasks: " + stats.getDueTodayCompletedCount()
                + " / " + stats.getDueTodayCount()
                + " (" + stats.getTodayProgressPercent() + "%)");

        tvTotal.setText(String.valueOf(stats.getTotalCount()));
        tvPending.setText(String.valueOf(stats.getPendingCount()));
        tvCompleted.setText(String.valueOf(stats.getCompletedCount()));
        tvOverdue.setText(String.valueOf(stats.getOverdueCount()));

        int maxBase = Math.max(1, stats.getTotalCount());
        tvHighCount.setText(stats.getHighPriorityPendingCount() + " pending / "
                + stats.getHighPriorityTotalCount() + " total");
        progressHigh.setProgressCompat(Math.round((stats.getHighPriorityTotalCount() * 100f) / maxBase), true);

        tvMediumCount.setText(stats.getMediumPriorityPendingCount() + " pending / "
                + stats.getMediumPriorityTotalCount() + " total");
        progressMedium.setProgressCompat(Math.round((stats.getMediumPriorityTotalCount() * 100f) / maxBase), true);

        tvLowCount.setText(stats.getLowPriorityPendingCount() + " pending / "
                + stats.getLowPriorityTotalCount() + " total");
        progressLow.setProgressCompat(Math.round((stats.getLowPriorityTotalCount() * 100f) / maxBase), true);

        categoryChartView.setStats(stats);
    }
}
