package com.example.onlinepermitmanagementsystem;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

public class BarChartView extends View {

    private Paint barPaint;
    private Paint monthTextPaint;
    private Paint valueTextPaint;
    private Paint gridPaint;
    private final RectF barRect = new RectF();

    private static final String[] MONTHS = {"Jan", "Feb", "Mar", "Apr", "May", "Jun"};
    private static final float[] VALUES = {320f, 480f, 650f, 820f, 1100f, 1450f};
    private static final float MAX_VALUE = 1600f;

    private int startColor;
    private int endColor;
    private Shader[] cachedShaders;

    public BarChartView(Context context) {
        super(context);
        init();
    }

    public BarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        barPaint.setStyle(Paint.Style.FILL);

        monthTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        monthTextPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        monthTextPaint.setTextSize(32f);
        monthTextPaint.setTextAlign(Paint.Align.CENTER);

        valueTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        valueTextPaint.setColor(ContextCompat.getColor(getContext(), R.color.navy_primary));
        valueTextPaint.setTextSize(26f);
        valueTextPaint.setTextAlign(Paint.Align.CENTER);

        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setColor(ContextCompat.getColor(getContext(), R.color.card_stroke));
        gridPaint.setStrokeWidth(1.5f);
        gridPaint.setStyle(Paint.Style.STROKE);

        startColor = ContextCompat.getColor(getContext(), R.color.accent_cyan);
        endColor = ContextCompat.getColor(getContext(), R.color.navy_primary);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        float paddingLeft = 60f;
        float paddingBottom = 60f;
        float paddingTop = 40f;
        float paddingRight = 40f;

        float chartWidth = w - paddingLeft - paddingRight;
        float chartHeight = h - paddingTop - paddingBottom;

        int count = VALUES.length;
        float barWidth = (chartWidth / count) * 0.5f;
        float spacing = (chartWidth / count);

        cachedShaders = new Shader[count];
        for (int i = 0; i < count; i++) {
            float left = paddingLeft + (i * spacing) + (spacing - barWidth) / 2f;
            float barHeight = (VALUES[i] / MAX_VALUE) * chartHeight;
            float top = paddingTop + (chartHeight - barHeight);
            float bottom = paddingTop + chartHeight;
            cachedShaders[i] = new LinearGradient(left, top, left, bottom, startColor, endColor, Shader.TileMode.CLAMP);
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        float paddingLeft = 60f;
        float paddingBottom = 60f;
        float paddingTop = 40f;
        float paddingRight = 40f;

        float chartWidth = width - paddingLeft - paddingRight;
        float chartHeight = height - paddingTop - paddingBottom;

        // Draw horizontal grid lines
        int numLines = 4;
        for (int lineIndex = 0; lineIndex <= numLines; lineIndex++) {
            float y = paddingTop + (chartHeight / numLines) * lineIndex;
            canvas.drawLine(paddingLeft, y, width - paddingRight, y, gridPaint);
        }

        // Draw Bars
        int count = VALUES.length;
        float barWidth = (chartWidth / count) * 0.5f;
        float spacing = (chartWidth / count);

        for (int i = 0; i < count; i++) {
            float left = paddingLeft + (i * spacing) + (spacing - barWidth) / 2f;
            float right = left + barWidth;
            float barHeight = (VALUES[i] / MAX_VALUE) * chartHeight;
            float top = paddingTop + (chartHeight - barHeight);
            float bottom = paddingTop + chartHeight;

            if (cachedShaders != null && i < cachedShaders.length) {
                barPaint.setShader(cachedShaders[i]);
            }

            barRect.set(left, top, right, bottom);
            canvas.drawRoundRect(barRect, 16f, 16f, barPaint);

            // Draw month label underneath
            float labelX = left + barWidth / 2f;
            float labelY = height - 15f;
            canvas.drawText(MONTHS[i], labelX, labelY, monthTextPaint);

            // Draw value on top of bar
            canvas.drawText(String.valueOf((int) VALUES[i]), labelX, top - 12f, valueTextPaint);
        }
    }
}