package com.taskflow.app.ui.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.taskflow.app.R;
import com.taskflow.app.data.SettingsManager;
import com.taskflow.app.data.TaskRepository;
import com.taskflow.app.domain.SortOrder;
import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;

/**
 * Screen 7: Settings screen backed by SharedPreferences.
 */
public class SettingsFragment extends Fragment {

    private TaskRepository repository;
    private SettingsManager settings;

    private TextInputEditText etUserName;
    private TextView tvDefaultPriority, tvDefaultCategory, tvDefaultSort;
    private SwitchMaterial switchReminders, switchShowCompleted, switchDarkMode;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = TaskRepository.getInstance(requireContext());
        settings = repository.getSettingsManager();

        etUserName = view.findViewById(R.id.et_settings_user_name);
        tvDefaultPriority = view.findViewById(R.id.tv_default_priority_value);
        tvDefaultCategory = view.findViewById(R.id.tv_default_category_value);
        tvDefaultSort = view.findViewById(R.id.tv_default_sort_value);
        switchReminders = view.findViewById(R.id.switch_settings_reminders);
        switchShowCompleted = view.findViewById(R.id.switch_settings_show_completed);
        switchDarkMode = view.findViewById(R.id.switch_settings_dark_mode);

        loadValuesIntoViews();

        view.findViewById(R.id.btn_save_user_name).setOnClickListener(v -> {
            String entered = etUserName.getText() != null ? etUserName.getText().toString().trim() : "";
            settings.setUserName(entered);
            etUserName.setText(settings.getUserName());
            Toast.makeText(requireContext(), "Profile name updated", Toast.LENGTH_SHORT).show();
        });

        view.findViewById(R.id.row_default_priority).setOnClickListener(v -> pickDefaultPriority());
        view.findViewById(R.id.row_default_category).setOnClickListener(v -> pickDefaultCategory());
        view.findViewById(R.id.row_default_sort).setOnClickListener(v -> pickDefaultSort());

        switchReminders.setOnCheckedChangeListener((buttonView, isChecked) -> {
            settings.setRemindersEnabled(isChecked);
            repository.rescheduleAllReminders();
        });

        switchShowCompleted.setOnCheckedChangeListener((buttonView, isChecked) ->
                settings.setShowCompletedOnDashboard(isChecked));

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked != settings.isDarkThemeEnabled()) {
                settings.setDarkThemeEnabled(isChecked);
                AppCompatDelegate.setDefaultNightMode(
                        isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        view.findViewById(R.id.btn_load_sample_tasks).setOnClickListener(v -> {
            repository.loadSampleTasks();
            Toast.makeText(requireContext(), "Sample tasks added", Toast.LENGTH_SHORT).show();
        });

        view.findViewById(R.id.btn_clear_all_tasks).setOnClickListener(v -> confirmClearAllTasks());
    }

    private void loadValuesIntoViews() {
        etUserName.setText(settings.getUserName());
        tvDefaultPriority.setText(settings.getDefaultPriority().getLabel());
        tvDefaultCategory.setText(settings.getDefaultCategory().getDisplayName());
        tvDefaultSort.setText(settings.getSortOrder().getLabel());
        switchReminders.setChecked(settings.isRemindersEnabled());
        switchShowCompleted.setChecked(settings.isShowCompletedOnDashboard());
        switchDarkMode.setChecked(settings.isDarkThemeEnabled());
    }

    private void pickDefaultPriority() {
        Priority[] values = Priority.values();
        String[] labels = new String[values.length];
        int checked = 0;
        Priority current = settings.getDefaultPriority();
        for (int i = 0; i < values.length; i++) {
            labels[i] = values[i].getLabel();
            if (values[i] == current) checked = i;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("Default Priority")
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    settings.setDefaultPriority(values[which]);
                    tvDefaultPriority.setText(values[which].getLabel());
                    dialog.dismiss();
                })
                .show();
    }

    private void pickDefaultCategory() {
        Category[] values = Category.values();
        String[] labels = new String[values.length];
        int checked = 0;
        Category current = settings.getDefaultCategory();
        for (int i = 0; i < values.length; i++) {
            labels[i] = values[i].getDisplayName();
            if (values[i] == current) checked = i;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("Default Category")
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    settings.setDefaultCategory(values[which]);
                    tvDefaultCategory.setText(values[which].getDisplayName());
                    dialog.dismiss();
                })
                .show();
    }

    private void pickDefaultSort() {
        SortOrder[] values = SortOrder.values();
        String[] labels = new String[values.length];
        int checked = 0;
        SortOrder current = settings.getSortOrder();
        for (int i = 0; i < values.length; i++) {
            labels[i] = values[i].getLabel();
            if (values[i] == current) checked = i;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("Default Sort Order")
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    settings.setSortOrder(values[which]);
                    tvDefaultSort.setText(values[which].getLabel());
                    dialog.dismiss();
                })
                .show();
    }

    private void confirmClearAllTasks() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Clear All Tasks")
                .setMessage("This will permanently delete every task in TaskFlow. Continue?")
                .setPositiveButton("Delete All", (dialog, which) -> {
                    repository.deleteAllTasks();
                    Toast.makeText(requireContext(), "All tasks cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
