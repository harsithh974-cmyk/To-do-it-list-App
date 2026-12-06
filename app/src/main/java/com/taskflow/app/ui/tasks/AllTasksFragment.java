package com.taskflow.app.ui.tasks;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.taskflow.app.R;
import com.taskflow.app.data.TaskRepository;
import com.taskflow.app.domain.SortOrder;
import com.taskflow.app.domain.TaskFilter;
import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;
import com.taskflow.app.model.Task;
import com.taskflow.app.ui.adapter.SwipeToDeleteCallback;
import com.taskflow.app.ui.adapter.TaskAdapter;
import com.taskflow.app.ui.adapter.TaskListItem;
import com.taskflow.app.ui.common.TaskActionHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen 2: All Tasks screen with quick-add EditText, search, multi-filter chips, sorting,
 * collapsible Pending & Completed sections, CheckBox completion, and swipe-to-delete.
 */
public class AllTasksFragment extends Fragment implements
        TaskRepository.OnTasksChangedListener,
        TaskAdapter.TaskInteractionListener {

    private static final String ARG_CATEGORY = "arg_category";
    private static final String ARG_STATUS = "arg_status";
    private static final String SECTION_PENDING = "section_pending";
    private static final String SECTION_COMPLETED = "section_completed";

    private TaskRepository repository;
    private final TaskFilter filter = new TaskFilter();

    private EditText etQuickAdd;
    private EditText etSearch;
    private ImageButton btnClearSearch;
    private Chip chipAll, chipPending, chipOverdue, chipHigh, chipMedium, chipLow, chipActiveCategory;
    private TextView tvRemainingSummary;
    private View layoutEmpty;

    private TaskAdapter adapter;
    private View rootView;

    private boolean pendingExpanded = true;
    private boolean completedExpanded = true;

    public static AllTasksFragment newInstance(@Nullable Category category,
                                               @Nullable TaskFilter.StatusFilter statusFilter) {
        AllTasksFragment fragment = new AllTasksFragment();
        Bundle args = new Bundle();
        if (category != null) {
            args.putString(ARG_CATEGORY, category.name());
        }
        if (statusFilter != null) {
            args.putString(ARG_STATUS, statusFilter.name());
        }
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_all_tasks, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        this.rootView = view;

        repository = TaskRepository.getInstance(requireContext());
        filter.setSortOrder(repository.getSettingsManager().getSortOrder());

        readArguments();
        bindViews(view);
        setupListeners(view);
        syncFilterChipsUI();
    }

    private void readArguments() {
        Bundle args = getArguments();
        if (args == null) {
            return;
        }
        String catName = args.getString(ARG_CATEGORY);
        if (catName != null) {
            filter.setCategoryFilter(Category.fromName(catName));
        }
        String statusName = args.getString(ARG_STATUS);
        if (statusName != null) {
            try {
                filter.setStatusFilter(TaskFilter.StatusFilter.valueOf(statusName));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    private void bindViews(View view) {
        etQuickAdd = view.findViewById(R.id.et_tasks_quick_add);
        etSearch = view.findViewById(R.id.et_search_tasks);
        btnClearSearch = view.findViewById(R.id.btn_clear_search);
        tvRemainingSummary = view.findViewById(R.id.tv_tasks_remaining_summary);
        layoutEmpty = view.findViewById(R.id.layout_all_tasks_empty);

        chipAll = view.findViewById(R.id.chip_filter_all);
        chipPending = view.findViewById(R.id.chip_filter_pending);
        chipOverdue = view.findViewById(R.id.chip_filter_overdue);
        chipHigh = view.findViewById(R.id.chip_filter_high);
        chipMedium = view.findViewById(R.id.chip_filter_medium);
        chipLow = view.findViewById(R.id.chip_filter_low);
        chipActiveCategory = view.findViewById(R.id.chip_active_category);

        RecyclerView rv = view.findViewById(R.id.rv_all_tasks);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TaskAdapter(this);
        rv.setAdapter(adapter);

        new ItemTouchHelper(new SwipeToDeleteCallback(
                requireContext(),
                adapter,
                task -> TaskActionHelper.deleteWithUndo(rootView, repository, task)
        )).attachToRecyclerView(rv);
    }

    private void setupListeners(View view) {
        view.findViewById(R.id.btn_tasks_quick_add).setOnClickListener(v -> submitQuickAdd());
        etQuickAdd.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submitQuickAdd();
                return true;
            }
            return false;
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String q = s != null ? s.toString() : "";
                filter.setQuery(q);
                btnClearSearch.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);
                refreshList();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnClearSearch.setOnClickListener(v -> etSearch.setText(""));

        view.findViewById(R.id.btn_sort_tasks).setOnClickListener(this::showSortMenu);

        chipAll.setOnClickListener(v -> {
            filter.setStatusFilter(TaskFilter.StatusFilter.ALL);
            filter.setPriorityFilter(null);
            syncFilterChipsUI();
            refreshList();
        });
        chipPending.setOnClickListener(v -> {
            filter.setStatusFilter(TaskFilter.StatusFilter.PENDING);
            filter.setPriorityFilter(null);
            syncFilterChipsUI();
            refreshList();
        });
        chipOverdue.setOnClickListener(v -> {
            filter.setStatusFilter(TaskFilter.StatusFilter.OVERDUE);
            filter.setPriorityFilter(null);
            syncFilterChipsUI();
            refreshList();
        });
        chipHigh.setOnClickListener(v -> togglePriorityFilter(Priority.HIGH));
        chipMedium.setOnClickListener(v -> togglePriorityFilter(Priority.MEDIUM));
        chipLow.setOnClickListener(v -> togglePriorityFilter(Priority.LOW));

        chipActiveCategory.setOnCloseIconClickListener(v -> {
            filter.setCategoryFilter(null);
            syncFilterChipsUI();
            refreshList();
        });
    }

    private void togglePriorityFilter(Priority priority) {
        if (filter.getPriorityFilter() == priority) {
            filter.setPriorityFilter(null);
        } else {
            filter.setPriorityFilter(priority);
            filter.setStatusFilter(TaskFilter.StatusFilter.ALL);
        }
        syncFilterChipsUI();
        refreshList();
    }

    private void syncFilterChipsUI() {
        Priority p = filter.getPriorityFilter();
        TaskFilter.StatusFilter s = filter.getStatusFilter();

        chipAll.setChecked(p == null && s == TaskFilter.StatusFilter.ALL);
        chipPending.setChecked(p == null && s == TaskFilter.StatusFilter.PENDING);
        chipOverdue.setChecked(p == null && s == TaskFilter.StatusFilter.OVERDUE);
        chipHigh.setChecked(p == Priority.HIGH);
        chipMedium.setChecked(p == Priority.MEDIUM);
        chipLow.setChecked(p == Priority.LOW);

        if (filter.getCategoryFilter() != null) {
            chipActiveCategory.setVisibility(View.VISIBLE);
            chipActiveCategory.setText("Category: " + filter.getCategoryFilter().getDisplayName());
        } else {
            chipActiveCategory.setVisibility(View.GONE);
        }
    }

    private void showSortMenu(View anchor) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.inflate(R.menu.menu_sort);
        menu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.sort_due_date) {
                filter.setSortOrder(SortOrder.DUE_DATE);
            } else if (id == R.id.sort_priority) {
                filter.setSortOrder(SortOrder.PRIORITY);
            } else if (id == R.id.sort_created_desc) {
                filter.setSortOrder(SortOrder.CREATED_DESC);
            } else if (id == R.id.sort_title_asc) {
                filter.setSortOrder(SortOrder.TITLE_ASC);
            }
            refreshList();
            return true;
        });
        menu.show();
    }

    private void submitQuickAdd() {
        String title = etQuickAdd.getText() != null ? etQuickAdd.getText().toString().trim() : "";
        if (TextUtils.isEmpty(title)) {
            Toast.makeText(requireContext(), "Enter a task title", Toast.LENGTH_SHORT).show();
            return;
        }
        repository.quickAddTask(title);
        etQuickAdd.setText("");
    }

    @Override
    public void onStart() {
        super.onStart();
        repository.addListener(this);
        refreshList();
    }

    @Override
    public void onStop() {
        repository.removeListener(this);
        super.onStop();
    }

    @Override
    public void onTasksChanged() {
        if (isAdded()) {
            refreshList();
        }
    }

    private void refreshList() {
        long now = System.currentTimeMillis();
        List<Task> allTasks = repository.getAllTasks();
        List<Task> filtered = filter.apply(allTasks, now);

        List<Task> pendingTasks = new ArrayList<>();
        List<Task> completedTasks = new ArrayList<>();
        for (Task task : filtered) {
            if (task.isCompleted()) {
                completedTasks.add(task);
            } else {
                pendingTasks.add(task);
            }
        }

        int totalRemaining = 0;
        for (Task t : allTasks) {
            if (!t.isCompleted()) {
                totalRemaining++;
            }
        }
        tvRemainingSummary.setText(totalRemaining == 1
                ? "1 task remaining • Swipe to delete"
                : totalRemaining + " tasks remaining • Swipe to delete");

        List<TaskListItem> listItems = new ArrayList<>();
        if (!pendingTasks.isEmpty()) {
            listItems.add(TaskListItem.header(
                    SECTION_PENDING, "In Progress", pendingTasks.size(), pendingExpanded));
            if (pendingExpanded) {
                for (Task t : pendingTasks) {
                    listItems.add(TaskListItem.task(t));
                }
            }
        }

        if (!completedTasks.isEmpty()) {
            listItems.add(TaskListItem.header(
                    SECTION_COMPLETED, "Completed", completedTasks.size(), completedExpanded));
            if (completedExpanded) {
                for (Task t : completedTasks) {
                    listItems.add(TaskListItem.task(t));
                }
            }
        }

        adapter.submitItems(listItems);
        layoutEmpty.setVisibility(listItems.isEmpty() ? View.VISIBLE : View.GONE);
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
        if (SECTION_PENDING.equals(sectionId)) {
            pendingExpanded = !pendingExpanded;
        } else if (SECTION_COMPLETED.equals(sectionId)) {
            completedExpanded = !completedExpanded;
        }
        refreshList();
    }
}
