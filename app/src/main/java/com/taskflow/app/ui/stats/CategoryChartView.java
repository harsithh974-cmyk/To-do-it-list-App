package com.taskflow.app.ui.stats;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.taskflow.app.R;
import com.taskflow.app.domain.TaskStats;
import com.taskflow.app.model.Category;

/**
 * Custom Canvas bar chart visualizing Completed vs Pending tasks across categories.
 */
public class CategoryChartView extends View {

    private final Paint completedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pendingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint countPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private TaskStats stats;
    private float density;

    public CategoryChartView(Context context) {
        super(context);
        init(context);
    }

    public CategoryChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public CategoryChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        density = context.getResources().getDisplayMetrics().density;
        completedPaint.setColor(ContextCompat.getColor(context, R.color.violet_600));
        pendingPaint.setColor(ContextCompat.getColor(context, R.color.navy_700));
        trackPaint.setColor(ContextCompat.getColor(context, R.color.bg_surface_alt));

        labelPaint.setColor(ContextCompat.getColor(context, R.color.text_secondary));
        labelPaint.setTextSize(11.5f * density);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        countPaint.setColor(ContextCompat.getColor(context, R.color.text_primary));
        countPaint.setTextSize(11f * density);
        countPaint.setFakeBoldText(true);
        countPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setStats(TaskStats stats) {
        this.stats = stats;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Category[] categories = Category.values();
        int count = categories.length;
        if (count == 0) {
            return;
        }

        int width = getWidth();
        int height = getHeight();
        float bottomPadding = 28f * density;
        float topPadding = 22f * density;
        float chartHeight = Math.max(20f, height - bottomPadding - topPadding);

        int maxTotal = 1;
        if (stats != null) {
            for (Category c : categories) {
                maxTotal = Math.max(maxTotal, stats.getCategoryTotalCount(c));
            }
        }

        float slotWidth = width / (float) count;
        float barWidth = Math.min(26f * density, slotWidth * 0.48f);
        float radius = 6f * density;

        for (int i = 0; i < count; i++) {
            Category c = categories[i];
            int total = stats != null ? stats.getCategoryTotalCount(c) : 0;
            int completed = stats != null ? stats.getCategoryCompletedCount(c) : 0;
            int pending = Math.max(0, total - completed);

            float centerX = slotWidth * i + slotWidth / 2f;
            float left = centerX - barWidth / 2f;
            float right = centerX + barWidth / 2f;
            float baseBottom = height - bottomPadding;

            // Track background bar
            RectF trackRect = new RectF(left, topPadding, right, baseBottom);
            canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

            if (total > 0) {
                float totalBarHeight = chartHeight * (total / (float) maxTotal);
                float totalTop = baseBottom - totalBarHeight;

                // Draw full pending bar, then overlay completed portion from bottom
                RectF fullRect = new RectF(left, totalTop, right, baseBottom);
                canvas.drawRoundRect(fullRect, radius, radius, pendingPaint);

                if (completed > 0) {
                    float completedHeight = chartHeight * (completed / (float) maxTotal);
                    RectF compRect = new RectF(left, baseBottom - completedHeight, right, baseBottom);
                    canvas.drawRoundRect(compRect, radius, radius, completedPaint);
                }

                canvas.drawText(String.valueOf(total), centerX, totalTop - 6f * density, countPaint);
            } else {
                canvas.drawText("0", centerX, baseBottom - 6f * density, labelPaint);
            }

            String shortName = c.getDisplayName().length() > 6
                    ? c.getDisplayName().substring(0, 5) + "."
                    : c.getDisplayName();
            canvas.drawText(shortName, centerX, height - 8f * density, labelPaint);
        }
    }
}
