package com.taskflow.app.ui.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.app.R;
import com.taskflow.app.domain.TaskStats;
import com.taskflow.app.model.Category;

/**
 * Horizontal category summary cards displayed on the Daily Dashboard.
 */
public class CategoryCardAdapter extends RecyclerView.Adapter<CategoryCardAdapter.CategoryViewHolder> {

    public interface OnCategoryClickListener {
        void onCategorySelected(Category category);
    }

    private final Category[] categories = Category.values();
    private TaskStats stats;
    private final OnCategoryClickListener listener;

    public CategoryCardAdapter(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    public void updateStats(TaskStats stats) {
        this.stats = stats;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category_card, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories[position];
        int pendingCount = stats != null ? stats.getCategoryPendingCount(category) : 0;
        holder.bind(category, pendingCount, listener);
    }

    @Override
    public int getItemCount() {
        return categories.length;
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        private final View viewDot;
        private final TextView tvName;
        private final TextView tvCount;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            viewDot = itemView.findViewById(R.id.view_cat_dot);
            tvName = itemView.findViewById(R.id.tv_cat_name);
            tvCount = itemView.findViewById(R.id.tv_cat_count);
        }

        void bind(Category category, int pendingCount, OnCategoryClickListener listener) {
            Context ctx = itemView.getContext();
            int color = TaskAdapter.colorForCategory(ctx, category);
            viewDot.setBackgroundTintList(ColorStateList.valueOf(color));
            tvName.setText(category.getDisplayName());
            tvCount.setText(pendingCount == 1 ? "1 pending" : pendingCount + " pending");

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCategorySelected(category);
                }
            });
        }
    }
}
