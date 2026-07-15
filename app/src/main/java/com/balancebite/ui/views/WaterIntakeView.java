package com.balancebite.ui.views;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.Nullable;

public class WaterIntakeView extends View {

    private Paint backgroundArcPaint;
    private Paint progressArcPaint;
    private Paint textPaint;
    private Paint subtextPaint;
    private RectF arcRect;

    private int glasses = 0;
    private int goal = 8;
    private float animatedProgress = 0f;

    public WaterIntakeView(Context context) {
        super(context);
        init();
    }

    public WaterIntakeView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public WaterIntakeView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        backgroundArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundArcPaint.setStyle(Paint.Style.STROKE);
        backgroundArcPaint.setStrokeWidth(24f);
        backgroundArcPaint.setStrokeCap(Paint.Cap.ROUND);
        backgroundArcPaint.setColor(Color.parseColor("#E0E8F0"));

        progressArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressArcPaint.setStyle(Paint.Style.STROKE);
        progressArcPaint.setStrokeWidth(24f);
        progressArcPaint.setStrokeCap(Paint.Cap.ROUND);
        progressArcPaint.setColor(Color.parseColor("#4A90D9"));

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(48f);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setColor(Color.parseColor("#2B2B2B"));
        textPaint.setFakeBoldText(true);

        subtextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subtextPaint.setTextSize(20f);
        subtextPaint.setTextAlign(Paint.Align.CENTER);
        subtextPaint.setColor(Color.parseColor("#6B6B6B"));

        arcRect = new RectF();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int size = Math.min(MeasureSpec.getSize(widthMeasureSpec), 400);
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float padding = 40f;
        arcRect.set(padding, padding, getWidth() - padding, getHeight() - padding);

        // Background arc
        canvas.drawArc(arcRect, 135, 270, false, backgroundArcPaint);

        // Progress arc
        float sweepAngle = (animatedProgress / goal) * 270;
        if (sweepAngle > 270) sweepAngle = 270;
        canvas.drawArc(arcRect, 135, sweepAngle, false, progressArcPaint);

        // Center text
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        canvas.drawText(glasses + "/" + goal, centerX, centerY + 10, textPaint);
        canvas.drawText("glasses", centerX, centerY + 40, subtextPaint);
    }

    public void setProgress(int glasses, int goal) {
        this.glasses = glasses;
        this.goal = goal;

        ValueAnimator animator = ValueAnimator.ofFloat(animatedProgress, glasses);
        animator.setDuration(500);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            animatedProgress = (float) animation.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    public int getGlasses() {
        return glasses;
    }

    public int getGoal() {
        return goal;
    }
}
