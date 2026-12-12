package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Compact stock-market style mini sparkline chart with area gradient,
 * dashed reference baseline, left-to-right draw animation, and pulsing live dot.
 */
public class Task_FuelSparklineView extends View {

    public static final int TREND_UP = 1;
    public static final int TREND_DOWN = -1;
    public static final int TREND_FLAT = 0;

    private final List<Double> points = new ArrayList<>();
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint baselinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path linePath = new Path();
    private final Path fillPath = new Path();

    private int trendMode = TREND_FLAT;
    private int strokeColor = Color.parseColor("#64748B");
    private int fillTopColor = Color.parseColor("#3364748B");
    private float drawProgress = 1.0f;
    private float pulsePhase = 0.0f;

    private ValueAnimator revealAnimator;
    private ValueAnimator pulseAnimator;

    public Task_FuelSparklineView(Context context) {
        super(context);
        init();
    }

    public Task_FuelSparklineView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public Task_FuelSparklineView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float density = getResources().getDisplayMetrics().density;

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(1.8f * density);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint.setStyle(Paint.Style.FILL);

        baselinePaint.setStyle(Paint.Style.STROKE);
        baselinePaint.setStrokeWidth(1.0f * density);
        baselinePaint.setColor(Color.parseColor("#3394A3B8"));
        baselinePaint.setPathEffect(new DashPathEffect(new float[]{3f * density, 3f * density}, 0f));

        dotPaint.setStyle(Paint.Style.FILL);
        haloPaint.setStyle(Paint.Style.FILL);

        applyPalette();
    }

    public void setTrendData(List<Double> values, int mode, boolean animate, long startDelayMs) {
        this.points.clear();
        if (values != null) {
            for (Double v : values) {
                if (v != null && !v.isNaN() && !v.isInfinite()) {
                    this.points.add(v);
                }
            }
        }
        this.trendMode = mode;
        applyPalette();
        rebuildGradient(getHeight());

        if (animate) {
            startRevealAnimation(startDelayMs);
        } else {
            cancelReveal();
            drawProgress = 1.0f;
            invalidate();
        }
        ensurePulseRunning();
    }

    private void applyPalette() {
        if (trendMode == TREND_UP) {
            strokeColor = Color.parseColor("#DC2626");
            fillTopColor = Color.parseColor("#42DC2626");
        } else if (trendMode == TREND_DOWN) {
            strokeColor = Color.parseColor("#16A34A");
            fillTopColor = Color.parseColor("#4216A34A");
        } else {
            strokeColor = Color.parseColor("#64748B");
            fillTopColor = Color.parseColor("#2A64748B");
        }
        linePaint.setColor(strokeColor);
        dotPaint.setColor(strokeColor);
        haloPaint.setColor(strokeColor);
    }

    private void startRevealAnimation(long delayMs) {
        cancelReveal();
        drawProgress = 0.02f;
        revealAnimator = ValueAnimator.ofFloat(0.02f, 1.0f);
        revealAnimator.setDuration(580);
        revealAnimator.setStartDelay(Math.max(0L, delayMs));
        revealAnimator.setInterpolator(new DecelerateInterpolator());
        revealAnimator.addUpdateListener(anim -> {
            drawProgress = (float) anim.getAnimatedValue();
            invalidate();
        });
        revealAnimator.start();
    }

    private void ensurePulseRunning() {
        if (pulseAnimator != null && pulseAnimator.isRunning()) {
            return;
        }
        pulseAnimator = ValueAnimator.ofFloat(0f, 1f);
        pulseAnimator.setDuration(1400);
        pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnimator.setRepeatMode(ValueAnimator.REVERSE);
        pulseAnimator.addUpdateListener(anim -> {
            pulsePhase = (float) anim.getAnimatedValue();
            if (drawProgress >= 0.95f && isAttachedToWindow()) {
                invalidate();
            }
        });
        pulseAnimator.start();
    }

    private void cancelReveal() {
        if (revealAnimator != null) {
            revealAnimator.cancel();
            revealAnimator = null;
        }
    }

    private void cancelAllAnimations() {
        cancelReveal();
        if (pulseAnimator != null) {
            pulseAnimator.cancel();
            pulseAnimator = null;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!points.isEmpty()) {
            ensurePulseRunning();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelAllAnimations();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        rebuildGradient(h);
    }

    private void rebuildGradient(int height) {
        if (height <= 0) return;
        fillPaint.setShader(new LinearGradient(
                0f, 0f, 0f, height,
                fillTopColor,
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
        ));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0 || points.size() < 2) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;
        float padX = 4f * density;
        float padY = 4f * density;
        float usableW = Math.max(1f, width - padX * 2f);
        float usableH = Math.max(1f, height - padY * 2f);

        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (Double v : points) {
            if (v < min) min = v;
            if (v > max) max = v;
        }

        double range = max - min;
        if (range < 0.0001d) {
            range = 1.0d;
            min -= 0.5d;
        }

        int count = points.size();
        float[] xs = new float[count];
        float[] ys = new float[count];
        for (int i = 0; i < count; i++) {
            xs[i] = padX + (usableW * i) / (float) (count - 1);
            double norm = (points.get(i) - min) / range;
            ys[i] = padY + (float) ((1.0d - norm) * usableH);
        }

        // Subtle dashed reference baseline at starting price level
        canvas.drawLine(padX, ys[0], width - padX, ys[0], baselinePaint);

        linePath.reset();
        fillPath.reset();
        linePath.moveTo(xs[0], ys[0]);
        fillPath.moveTo(xs[0], height - padY * 0.3f);
        fillPath.lineTo(xs[0], ys[0]);

        for (int i = 0; i < count - 1; i++) {
            float ctrlX = (xs[i] + xs[i + 1]) * 0.5f;
            linePath.cubicTo(ctrlX, ys[i], ctrlX, ys[i + 1], xs[i + 1], ys[i + 1]);
            fillPath.cubicTo(ctrlX, ys[i], ctrlX, ys[i + 1], xs[i + 1], ys[i + 1]);
        }
        fillPath.lineTo(xs[count - 1], height - padY * 0.3f);
        fillPath.close();

        canvas.save();
        float revealRight = padX + usableW * drawProgress + 4f * density;
        canvas.clipRect(0f, 0f, revealRight, height);
        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(linePath, linePaint);
        canvas.restore();

        if (drawProgress >= 0.92f) {
            float endX = xs[count - 1];
            float endY = ys[count - 1];
            float haloRadius = (3.2f + 2.2f * pulsePhase) * density;
            haloPaint.setAlpha((int) (95 - 55 * pulsePhase));
            canvas.drawCircle(endX, endY, haloRadius, haloPaint);
            canvas.drawCircle(endX, endY, 2.3f * density, dotPaint);
        }
    }
}
