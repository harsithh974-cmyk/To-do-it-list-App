package com.taskflow.app.ui.taskform;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.taskflow.app.R;
import com.taskflow.app.data.SettingsManager;
import com.taskflow.app.data.TaskRepository;
import com.taskflow.app.domain.DateUtils;
import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;
import com.taskflow.app.model.Task;

import java.util.Calendar;

/**
 * Shared form controller for AddTaskActivity and EditTaskActivity.
 */
public abstract class BaseTaskFormActivity extends AppCompatActivity {

    protected TaskRepository repository;
    protected SettingsManager settingsManager;

    private TextInputLayout tilTitle;
    private TextInputEditText etTitle;
    private TextInputEditText etDescription;
    private LinearLayout cardLow, cardMedium, cardHigh;
    private ChipGroup chipGroupCategory;
    private MaterialButton btnPickDate, btnPickTime, btnSave, btnDeleteTop;
    private SwitchMaterial switchReminder;
    private TextView tvReminderSummary, tvScreenTitle;
    private MaterialCardView cardEditStatus;
    private MaterialCheckBox cbEditCompleted;

    private Priority selectedPriority = Priority.MEDIUM;
    private Category selectedCategory = Category.WORK;
    private long selectedDueMillis = 0L;

    protected abstract boolean isEditMode();
    protected abstract Task provideTaskForForm();
    protected abstract void onSaveTask(Task task);
    protected void onDeleteTaskRequested() {
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_form);

        repository = TaskRepository.getInstance(this);
        settingsManager = repository.getSettingsManager();

        bindViews();
        populateCategoryChips();

        Task initial = provideTaskForForm();
        if (initial == null && isEditMode()) {
            finish();
            return;
        }

        if (isEditMode()) {
            tvScreenTitle.setText(R.string.edit_task_title);
            btnSave.setText(R.string.save_task_edit);
            btnDeleteTop.setVisibility(View.VISIBLE);
            cardEditStatus.setVisibility(View.VISIBLE);
            applyTaskToForm(initial);
        } else {
            tvScreenTitle.setText(R.string.create_task_title);
            btnSave.setText(R.string.save_task_create);
            selectedPriority = settingsManager.getDefaultPriority();
            selectedCategory = settingsManager.getDefaultCategory();
            selectedDueMillis = DateUtils.todayEndOfDay(System.currentTimeMillis());
            updatePrioritySelectionUI();
            selectCategoryChip(selectedCategory);
            updateDateTimeButtonsUI();
        }

        setupInteractions();
    }

    private void bindViews() {
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        tvScreenTitle = findViewById(R.id.tv_form_screen_title);
        btnDeleteTop = findViewById(R.id.btn_delete_top);
        tilTitle = findViewById(R.id.til_title);
        etTitle = findViewById(R.id.et_task_title);
        etDescription = findViewById(R.id.et_task_description);

        cardLow = findViewById(R.id.card_priority_low);
        cardMedium = findViewById(R.id.card_priority_medium);
        cardHigh = findViewById(R.id.card_priority_high);

        chipGroupCategory = findViewById(R.id.chip_group_category);
        btnPickDate = findViewById(R.id.btn_pick_date);
        btnPickTime = findViewById(R.id.btn_pick_time);
        switchReminder = findViewById(R.id.switch_reminder);
        tvReminderSummary = findViewById(R.id.tv_reminder_summary);
        cardEditStatus = findViewById(R.id.card_edit_status);
        cbEditCompleted = findViewById(R.id.cb_edit_completed);
        btnSave = findViewById(R.id.btn_save_task);
    }

    private void populateCategoryChips() {
        chipGroupCategory.removeAllViews();
        for (Category category : Category.values()) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setText(category.getDisplayName());
            chip.setCheckable(true);
            chip.setTag(category);
            chip.setChipStrokeWidth(1f);
            chipGroupCategory.addView(chip);
        }
        chipGroupCategory.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                View checkedView = group.findViewById(checkedIds.get(0));
                if (checkedView != null && checkedView.getTag() instanceof Category) {
                    selectedCategory = (Category) checkedView.getTag();
                }
            }
        });
    }

    private void selectCategoryChip(Category category) {
        for (int i = 0; i < chipGroupCategory.getChildCount(); i++) {
            View child = chipGroupCategory.getChildAt(i);
            if (child instanceof Chip && child.getTag() == category) {
                ((Chip) child).setChecked(true);
                break;
            }
        }
    }

    private void applyTaskToForm(Task task) {
        etTitle.setText(task.getTitle());
        etDescription.setText(task.getDescription());
        selectedPriority = task.getPriority();
        selectedCategory = task.getCategory();
        selectedDueMillis = task.getDueDateMillis();
        switchReminder.setChecked(task.isReminderEnabled());
        cbEditCompleted.setChecked(task.isCompleted());

        updatePrioritySelectionUI();
        selectCategoryChip(selectedCategory);
        updateDateTimeButtonsUI();
    }

    private void setupInteractions() {
        cardLow.setOnClickListener(v -> {
            selectedPriority = Priority.LOW;
            updatePrioritySelectionUI();
        });
        cardMedium.setOnClickListener(v -> {
            selectedPriority = Priority.MEDIUM;
            updatePrioritySelectionUI();
        });
        cardHigh.setOnClickListener(v -> {
            selectedPriority = Priority.HIGH;
            updatePrioritySelectionUI();
        });

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnPickTime.setOnClickListener(v -> showTimePicker());

        findViewById(R.id.chip_due_today).setOnClickListener(v -> {
            selectedDueMillis = DateUtils.addDaysAtHour(System.currentTimeMillis(), 0, 18, 0);
            updateDateTimeButtonsUI();
        });
        findViewById(R.id.chip_due_tomorrow).setOnClickListener(v -> {
            selectedDueMillis = DateUtils.addDaysAtHour(System.currentTimeMillis(), 1, 9, 0);
            updateDateTimeButtonsUI();
        });
        findViewById(R.id.chip_due_next_week).setOnClickListener(v -> {
            selectedDueMillis = DateUtils.addDaysAtHour(System.currentTimeMillis(), 7, 9, 0);
            updateDateTimeButtonsUI();
        });
        findViewById(R.id.chip_due_clear).setOnClickListener(v -> {
            selectedDueMillis = 0L;
            switchReminder.setChecked(false);
            updateDateTimeButtonsUI();
        });

        switchReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && selectedDueMillis <= 0L) {
                selectedDueMillis = DateUtils.addDaysAtHour(System.currentTimeMillis(), 0, 18, 0);
                updateDateTimeButtonsUI();
            }
            updateReminderSummaryText();
        });

        btnDeleteTop.setOnClickListener(v -> onDeleteTaskRequested());
        btnSave.setOnClickListener(v -> submitForm());
    }

    private void updatePrioritySelectionUI() {
        cardLow.setBackgroundResource(selectedPriority == Priority.LOW
                ? R.drawable.bg_priority_selected : R.drawable.bg_priority_unselected);
        cardMedium.setBackgroundResource(selectedPriority == Priority.MEDIUM
                ? R.drawable.bg_priority_selected : R.drawable.bg_priority_unselected);
        cardHigh.setBackgroundResource(selectedPriority == Priority.HIGH
                ? R.drawable.bg_priority_selected : R.drawable.bg_priority_unselected);
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        if (selectedDueMillis > 0L) {
            cal.setTimeInMillis(selectedDueMillis);
        }
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar updated = Calendar.getInstance();
                    if (selectedDueMillis > 0L) {
                        updated.setTimeInMillis(selectedDueMillis);
                    } else {
                        updated.set(Calendar.HOUR_OF_DAY, 18);
                        updated.set(Calendar.MINUTE, 0);
                    }
                    updated.set(Calendar.YEAR, year);
                    updated.set(Calendar.MONTH, month);
                    updated.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updated.set(Calendar.SECOND, 0);
                    updated.set(Calendar.MILLISECOND, 0);
                    selectedDueMillis = updated.getTimeInMillis();
                    updateDateTimeButtonsUI();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void showTimePicker() {
        Calendar cal = Calendar.getInstance();
        if (selectedDueMillis > 0L) {
            cal.setTimeInMillis(selectedDueMillis);
        }
        new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    Calendar updated = Calendar.getInstance();
                    if (selectedDueMillis > 0L) {
                        updated.setTimeInMillis(selectedDueMillis);
                    }
                    updated.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    updated.set(Calendar.MINUTE, minute);
                    updated.set(Calendar.SECOND, 0);
                    updated.set(Calendar.MILLISECOND, 0);
                    selectedDueMillis = updated.getTimeInMillis();
                    updateDateTimeButtonsUI();
                },
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                false
        ).show();
    }

    private void updateDateTimeButtonsUI() {
        if (selectedDueMillis > 0L) {
            btnPickDate.setText(DateUtils.formatDueDate(selectedDueMillis));
            btnPickTime.setText(DateUtils.formatTime(selectedDueMillis));
        } else {
            btnPickDate.setText("Pick Date");
            btnPickTime.setText("Pick Time");
        }
        updateReminderSummaryText();
    }

    private void updateReminderSummaryText() {
        if (switchReminder.isChecked() && selectedDueMillis > 0L) {
            tvReminderSummary.setText("Alert on " + DateUtils.formatDueDate(selectedDueMillis)
                    + " at " + DateUtils.formatTime(selectedDueMillis));
        } else if (switchReminder.isChecked()) {
            tvReminderSummary.setText("Select a due date & time for notification");
        } else {
            tvReminderSummary.setText("Send notification at due time");
        }
    }

    private void submitForm() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        if (TextUtils.isEmpty(title)) {
            tilTitle.setError("Please enter a task title");
            etTitle.requestFocus();
            return;
        }
        tilTitle.setError(null);

        String desc = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";

        Task task = isEditMode() ? provideTaskForForm().copy() : new Task();
        task.setTitle(title);
        task.setDescription(desc);
        task.setPriority(selectedPriority);
        task.setCategory(selectedCategory);
        task.setDueDateMillis(selectedDueMillis);
        boolean reminder = switchReminder.isChecked() && selectedDueMillis > 0L;
        task.setReminderEnabled(reminder);
        task.setReminderTimeMillis(reminder ? selectedDueMillis : 0L);

        if (isEditMode()) {
            boolean nowCompleted = cbEditCompleted.isChecked();
            if (nowCompleted != task.isCompleted()) {
                task.setCompleted(nowCompleted);
                task.setCompletedAtMillis(nowCompleted ? System.currentTimeMillis() : 0L);
            }
        }

        onSaveTask(task);
        finish();
    }
}
