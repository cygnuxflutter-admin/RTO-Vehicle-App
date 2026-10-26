package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.animation.ValueAnimator;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

/**
 * High-performance, visible, native ViewPropertyAnimator & ValueAnimator helper.
 * Zero external dependencies, pure Android SDK APIs.
 * Engineered for clear visual feedback without delaying user clicks or ad lifecycles.
 */
public class Task_AnimationHelper {

    private static final float TOUCH_SCALE_DOWN = 0.92f;
    private static final int TOUCH_DOWN_DURATION = 90;
    private static final int TOUCH_UP_DURATION = 200;

    /**
     * Applies a visible, tactile spring scale feedback (0.92x) on finger press.
     * Springs back with overshoot on finger release.
     * Returns false so standard onClick listeners, accessibility, and ripple events
     * continue to fire with zero delay.
     */
    public static void applyTouchFeedback(View view) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate()
                            .scaleX(TOUCH_SCALE_DOWN)
                            .scaleY(TOUCH_SCALE_DOWN)
                            .setDuration(TOUCH_DOWN_DURATION)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(TOUCH_UP_DURATION)
                            .setInterpolator(new OvershootInterpolator(1.8f))
                            .start();
                    break;
            }
            return false;
        });
    }

    /**
     * Explicit click punch animation (down to 0.92x then overshoot spring back to 1.0x).
     * Useful when a tap happens extremely fast.
     */
    public static void performClickPunch(View view) {
        if (view == null) return;
        view.animate()
                .scaleX(TOUCH_SCALE_DOWN)
                .scaleY(TOUCH_SCALE_DOWN)
                .setDuration(80)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    view.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(TOUCH_UP_DURATION)
                            .setInterpolator(new OvershootInterpolator(1.8f))
                            .start();
                })
                .start();
    }

    /**
     * Horizontal slide-in from right with fade-in for question and card transitions.
     */
    public static void animateSlideInFromRight(View view, float distancePx, long duration, long startDelay) {
        if (view == null) return;
        view.setTranslationX(distancePx > 0 ? distancePx : 120f);
        view.setAlpha(0f);
        view.setVisibility(View.VISIBLE);

        view.animate()
                .translationX(0f)
                .alpha(1f)
                .setStartDelay(Math.max(0, startDelay))
                .setDuration(duration > 0 ? duration : 260)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    /**
     * Smooth vertical entrance animation (slide-up + fade-in).
     */
    public static void animateSlideUpEntrance(View view, float startTranslationY, long duration, long startDelay) {
        if (view == null) return;
        view.setTranslationY(startTranslationY > 0 ? startTranslationY : 60f);
        view.setAlpha(0f);
        view.setVisibility(View.VISIBLE);

        view.animate()
                .translationY(0f)
                .alpha(1f)
                .setStartDelay(Math.max(0, startDelay))
                .setDuration(duration > 0 ? duration : 360)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    /**
     * Prominent pop / bounce animation for badges (e.g. quiz score increment).
     */
    public static void animatePop(View view) {
        if (view == null) return;
        view.animate()
                .scaleX(1.45f)
                .scaleY(1.45f)
                .setDuration(120)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    view.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(180)
                            .setInterpolator(new OvershootInterpolator(2.0f))
                            .start();
                })
                .start();
    }

    /**
     * Celebratory overshoot pop-in for emojis/icons with post-delay to guarantee
     * the screen is visible before the animation plays.
     */
    public static void animateOvershootEntrance(View view, long duration, long startDelay) {
        if (view == null) return;
        view.setScaleX(0.1f);
        view.setScaleY(0.1f);
        view.setAlpha(0f);
        view.setVisibility(View.VISIBLE);

        view.postDelayed(() -> {
            view.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(duration > 0 ? duration : 500)
                    .setInterpolator(new OvershootInterpolator(2.2f))
                    .start();
        }, Math.max(50, startDelay));
    }

    /**
     * Animated number count-up for score labels (e.g. 0 to 12).
     * Includes a delay so that it runs after the activity window is fully visible to the user,
     * plus a celebratory scale pop when the target number is reached.
     */
    public static void animateScoreCount(TextView textView, int targetScore, int totalQuestions, long duration, long startDelay) {
        if (textView == null) return;
        textView.setText("0 / " + totalQuestions);

        textView.postDelayed(() -> {
            ValueAnimator animator = ValueAnimator.ofInt(0, targetScore);
            animator.setDuration(duration > 0 ? duration : 800);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(animation -> {
                int val = (int) animation.getAnimatedValue();
                textView.setText(val + " / " + totalQuestions);
            });
            animator.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    textView.animate()
                            .scaleX(1.18f)
                            .scaleY(1.18f)
                            .setDuration(120)
                            .withEndAction(() -> textView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(140).start())
                            .start();
                }
            });
            animator.start();
        }, Math.max(100, startDelay));
    }
}
