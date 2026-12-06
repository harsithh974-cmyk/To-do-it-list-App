package com.taskflow.app.ui.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.app.R;
import com.taskflow.app.domain.DateUtils;
import com.taskflow.app.model.Category;
import com.taskflow.app.model.Priority;
import com.taskflow.app.model.Task;

import java.util.ArrayList;
import java.util.List;

/**
 * Multi-view-type RecyclerView adapter displaying collapsible section headers and SaaS task cards.
 */
public class TaskAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface TaskInteractionListener {
        void onTaskClicked(Task task);
        void onTaskCheckChanged(Task task, boolean isCompleted);
        void onSectionHeaderClicked(String sectionId);
    }

    private final List<TaskListItem> items = new ArrayList<>();
    private final TaskInteractionListener listener;

    public TaskAdapter(TaskInteractionListener listener) {
        this.listener = listener;
        setHasStableIds(true);
    }

    public void submitItems(List<TaskListItem> newItems) {
        List<TaskListItem> target = new ArrayList<>();
        if (newItems != null) {
            for (TaskListItem item : newItems) {
                if (item.getViewType() == TaskListItem.TYPE_TASK && item.getTask() != null) {
                    target.add(TaskListItem.task(item.getTask().copy()));
                } else {
                    target.add(item);
                }
            }
        }
        DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return items.size();
            }

            @Override
            public int getNewListSize() {
                return target.size();
            }

            @Override
            public boolean areItemsTheSame(int oldPos, int newPos) {
                TaskListItem oldItem = items.get(oldPos);
                TaskListItem newItem = target.get(newPos);
                if (oldItem.getViewType() != newItem.getViewType()) {
                    return false;
                }
                if (oldItem.getViewType() == TaskListItem.TYPE_HEADER) {
                    return oldItem.getSectionId().equals(newItem.getSectionId());
                }
                return oldItem.getTask().getId() == newItem.getTask().getId();
            }

            @Override
            public boolean areContentsTheSame(int oldPos, int newPos) {
                return items.get(oldPos).equals(target.get(newPos));
            }
        });

        items.clear();
        items.addAll(target);
        diffResult.dispatchUpdatesTo(this);
    }

    public TaskListItem getItemAt(int position) {
        if (position < 0 || position >= items.size()) {
            return null;
        }
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        TaskListItem item = items.get(position);
        if (item.getViewType() == TaskListItem.TYPE_HEADER) {
            return -1000L - Math.abs(item.getSectionId().hashCode());
        }
        return item.getTask().getId();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position).getViewType();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TaskListItem.TYPE_HEADER) {
            View view = inflater.inflate(R.layout.item_section_header, parent, false);
            return new HeaderViewHolder(view);
        }
        View view = inflater.inflate(R.layout.item_task_card, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        TaskListItem item = items.get(position);
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind(item, listener);
        } else if (holder instanceof TaskViewHolder) {
            ((TaskViewHolder) holder).bind(item.getTask(), listener);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle;
        private final TextView tvCount;
        private final ImageView ivChevron;

        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_section_title);
            tvCount = itemView.findViewById(R.id.tv_section_count);
            ivChevron = itemView.findViewById(R.id.iv_section_chevron);
        }

        void bind(TaskListItem item, TaskInteractionListener listener) {
            tvTitle.setText(item.getHeaderTitle());
            tvCount.setText(String.valueOf(item.getHeaderCount()));
            ivChevron.animate().rotation(item.isExpanded() ? 0f : -90f).setDuration(180).start();
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSectionHeaderClicked(item.getSectionId());
                }
            });
        }
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        private final View viewPriorityStrip;
        private final CheckBox cbComplete;
        private final TextView tvTitle;
        private final TextView tvDescription;
        private final TextView tvCategory;
        private final TextView tvPriority;
        private final TextView tvDue;
        private final TextView tvOverdue;
        private final ImageView ivReminder;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            viewPriorityStrip = itemView.findViewById(R.id.view_priority_strip);
            cbComplete = itemView.findViewById(R.id.cb_task_complete);
            tvTitle = itemView.findViewById(R.id.tv_task_title);
            tvDescription = itemView.findViewById(R.id.tv_task_description);
            tvCategory = itemView.findViewById(R.id.tv_category_badge);
            tvPriority = itemView.findViewById(R.id.tv_priority_badge);
            tvDue = itemView.findViewById(R.id.tv_due_badge);
            tvOverdue = itemView.findViewById(R.id.tv_overdue_badge);
            ivReminder = itemView.findViewById(R.id.iv_reminder_icon);
        }

        void bind(Task task, TaskInteractionListener listener) {
            Context ctx = itemView.getContext();
            long now = System.currentTimeMillis();

            tvTitle.setText(task.getTitle());
            if (task.getDescription().isEmpty()) {
                tvDescription.setVisibility(View.GONE);
            } else {
                tvDescription.setVisibility(View.VISIBLE);
                tvDescription.setText(task.getDescription());
            }

            // Completion visual state + strikethrough
            boolean completed = task.isCompleted();
            cbComplete.setOnCheckedChangeListener(null);
            cbComplete.setChecked(completed);

            if (completed) {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                itemView.setAlpha(0.72f);
            } else {
                tvTitle.setPaintFlags(tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                itemView.setAlpha(1.0f);
            }

            cbComplete.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onTaskCheckChanged(task, isChecked);
                }
            });

            // Priority colors
            int priorityColor = colorForPriority(ctx, task.getPriority());
            int priorityBg = bgColorForPriority(ctx, task.getPriority());
            viewPriorityStrip.setBackgroundColor(priorityColor);
            tvPriority.setText(task.getPriority().getLabel());
            tvPriority.setTextColor(priorityColor);
            tvPriority.setBackgroundTintList(ColorStateList.valueOf(priorityBg));

            // Category badge
            tvCategory.setText(task.getCategory().getDisplayName());
            int catColor = colorForCategory(ctx, task.getCategory());
            tvCategory.setTextColor(catColor);

            // Due Date & Overdue indicator
            if (task.hasDueDate()) {
                tvDue.setVisibility(View.VISIBLE);
                tvDue.setText(DateUtils.formatCompactDue(task.getDueDateMillis(), now));
            } else {
                tvDue.setVisibility(View.GONE);
            }

            boolean overdue = task.isOverdue(now);
            tvOverdue.setVisibility(overdue ? View.VISIBLE : View.GONE);
            tvDue.setTextColor(ContextCompat.getColor(
                    ctx, overdue ? R.color.overdue_red : R.color.text_secondary));

            ivReminder.setVisibility(!completed && task.isReminderEnabled() ? View.VISIBLE : View.GONE);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTaskClicked(task);
                }
            });
        }
    }

    public static int colorForPriority(Context ctx, Priority priority) {
        switch (priority) {
            case HIGH:
                return ContextCompat.getColor(ctx, R.color.priority_high);
            case LOW:
                return ContextCompat.getColor(ctx, R.color.priority_low);
            case MEDIUM:
            default:
                return ContextCompat.getColor(ctx, R.color.priority_medium);
        }
    }

    public static int bgColorForPriority(Context ctx, Priority priority) {
        switch (priority) {
            case HIGH:
                return ContextCompat.getColor(ctx, R.color.priority_high_bg);
            case LOW:
                return ContextCompat.getColor(ctx, R.color.priority_low_bg);
            case MEDIUM:
            default:
                return ContextCompat.getColor(ctx, R.color.priority_medium_bg);
        }
    }

    public static int colorForCategory(Context ctx, Category category) {
        switch (category) {
            case WORK:
                return ContextCompat.getColor(ctx, R.color.cat_work);
            case PERSONAL:
                return ContextCompat.getColor(ctx, R.color.cat_personal);
            case STUDY:
                return ContextCompat.getColor(ctx, R.color.cat_study);
            case HEALTH:
                return ContextCompat.getColor(ctx, R.color.cat_health);
            case SHOPPING:
                return ContextCompat.getColor(ctx, R.color.cat_shopping);
            case FINANCE:
                return ContextCompat.getColor(ctx, R.color.cat_finance);
            case GENERAL:
            default:
                return ContextCompat.getColor(ctx, R.color.cat_general);
        }
    }
}
