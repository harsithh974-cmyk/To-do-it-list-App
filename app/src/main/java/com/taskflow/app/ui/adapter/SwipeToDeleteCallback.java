package com.taskflow.app.ui.adapter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.app.R;
import com.taskflow.app.model.Task;

/**
 * Enables left/right swipe-to-delete on task cards while keeping section headers stationary.
 */
public class SwipeToDeleteCallback extends ItemTouchHelper.SimpleCallback {

    public interface OnSwipeDeleteListener {
        void onTaskSwiped(Task task);
    }

    private final TaskAdapter adapter;
    private final OnSwipeDeleteListener listener;
    private final Paint bgPaint;
    private final Paint textPaint;
    private final Drawable deleteIcon;
    private final float cornerRadiusPx;
    private final float horizontalMarginPx;

    public SwipeToDeleteCallback(Context context, TaskAdapter adapter, OnSwipeDeleteListener listener) {
        super(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT);
        this.adapter = adapter;
        this.listener = listener;

        float density = context.getResources().getDisplayMetrics().density;
        this.cornerRadiusPx = 16f * density;
        this.horizontalMarginPx = 16f * density;

        this.bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.bgPaint.setColor(ContextCompat.getColor(context, R.color.swipe_delete_bg));

        this.textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.textPaint.setColor(Color.WHITE);
        this.textPaint.setTextSize(13f * density);
        this.textPaint.setFakeBoldText(true);

        Drawable icon = ContextCompat.getDrawable(context, R.drawable.ic_delete);
        if (icon != null) {
            icon = icon.mutate();
            icon.setTint(Color.WHITE);
        }
        this.deleteIcon = icon;
    }

    @Override
    public int getSwipeDirs(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
        int pos = viewHolder.getBindingAdapterPosition();
        TaskListItem item = adapter.getItemAt(pos);
        if (item == null || item.getViewType() == TaskListItem.TYPE_HEADER) {
            return 0;
        }
        return super.getSwipeDirs(recyclerView, viewHolder);
    }

    @Override
    public boolean onMove(@NonNull RecyclerView recyclerView,
                          @NonNull RecyclerView.ViewHolder viewHolder,
                          @NonNull RecyclerView.ViewHolder target) {
        return false;
    }

    @Override
    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
        int pos = viewHolder.getBindingAdapterPosition();
        TaskListItem item = adapter.getItemAt(pos);
        if (item != null && item.getViewType() == TaskListItem.TYPE_TASK && listener != null) {
            listener.onTaskSwiped(item.getTask());
        }
    }

    @Override
    public void onChildDraw(@NonNull Canvas c,
                            @NonNull RecyclerView recyclerView,
                            @NonNull RecyclerView.ViewHolder viewHolder,
                            float dX,
                            float dY,
                            int actionState,
                            boolean isCurrentlyActive) {
        View itemView = viewHolder.itemView;
        if (Math.abs(dX) < 1f) {
            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            return;
        }

        float top = itemView.getTop() + 6f;
        float bottom = itemView.getBottom() - 6f;
        float left = itemView.getLeft() + horizontalMarginPx;
        float right = itemView.getRight() - horizontalMarginPx;

        RectF bgRect = new RectF(left, top, right, bottom);
        c.drawRoundRect(bgRect, cornerRadiusPx, cornerRadiusPx, bgPaint);

        if (deleteIcon != null) {
            int iconSize = deleteIcon.getIntrinsicWidth();
            int iconTop = (int) ((top + bottom - iconSize) / 2f);
            int iconBottom = iconTop + iconSize;
            float textY = (top + bottom) / 2f + (textPaint.getTextSize() / 3f);

            if (dX > 0) {
                int iconLeft = (int) (left + 44);
                int iconRight = iconLeft + iconSize;
                deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                deleteIcon.draw(c);
                c.drawText("Delete", iconRight + 16f, textY, textPaint);
            } else {
                int iconRight = (int) (right - 44);
                int iconLeft = iconRight - iconSize;
                deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                deleteIcon.draw(c);
                float labelWidth = textPaint.measureText("Delete");
                c.drawText("Delete", iconLeft - 16f - labelWidth, textY, textPaint);
            }
        }

        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
    }
}
