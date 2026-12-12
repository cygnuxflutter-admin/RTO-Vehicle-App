package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;

/**
 * Onboarding Screen 2: Guided Exam & RTO Info Tour (Step 2 of 3)
 * Demonstrates the animated Readiness Meter and 3-step learning workflow.
 */
public class Task_OnboardingTwoActivity extends AllBaseActivity {

    private static final String TAG = "OnboardingActivity_2";
    private static final long STEP_CYCLE_MS = 1500L;
    private static final long GAUGE_RESTART_DELAY_MS = 1400L;

    private FrameLayout btnNextContainer;
    private TextView btnNextText;
    private ProgressBar btnNextProgress;
    private RelativeLayout nativeAdContainer;
    private View cardNativeAd;

    // App Tour Stage views
    private CircularProgressIndicator cpiReadiness;
    private TextView tvScoreNum;
    private TextView tvScoreLabel;
    private View[] stepRows;
    private TextView[] stepBadges;

    // Animators
    private ValueAnimator gaugeSweepAnim;
    private ObjectAnimator stepsFloatAnim;
    private ObjectAnimator liveDotPulseAnim;

    private final Handler tourHandler = new Handler(Looper.getMainLooper());
    private int activeStepIndex = 0;
    private boolean isProcessingNext = false;

    private final Runnable stepCycleRunnable = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) return;
            activeStepIndex = (activeStepIndex + 1) % 3;
            applyStepHighlight(activeStepIndex, true);
            tourHandler.postDelayed(this, STEP_CYCLE_MS);
        }
    };

    private final Runnable gaugeLoopRunnable = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) return;
            startReadinessSweep();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#F8FAFC"));
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        getWindow().setBackgroundDrawableResource(R.color.theme_bg);
        setContentView(R.layout.task_activity_onboarding_two);

        initViews();
        loadNativeAd();
        Task_AnalyticsManager.getInstance(this).trackOnboardingPageViewed(1, "App Tour - Exam & Guides");

        playEntranceAnimations();
    }

    private void initViews() {
        btnNextContainer = findViewById(R.id.btn_next_container);
        btnNextText = findViewById(R.id.btn_next_text);
        btnNextProgress = findViewById(R.id.btn_next_progress);
        nativeAdContainer = findViewById(R.id.native_ad_container);
        cardNativeAd = findViewById(R.id.card_native_ad);

        cpiReadiness = findViewById(R.id.cpi_tour2_readiness);
        tvScoreNum = findViewById(R.id.tv_tour2_score_num);
        tvScoreLabel = findViewById(R.id.tv_tour2_score_label);

        stepRows = new View[]{
                findViewById(R.id.ll_tour2_step_1),
                findViewById(R.id.ll_tour2_step_2),
                findViewById(R.id.ll_tour2_step_3)
        };
        stepBadges = new TextView[]{
                findViewById(R.id.tv_tour2_num_1),
                findViewById(R.id.tv_tour2_num_2),
                findViewById(R.id.tv_tour2_num_3)
        };

        Task_AnimationHelper.applyTouchFeedback(btnNextContainer);
        btnNextContainer.setOnClickListener(v -> onNextClicked());
    }

    private void playEntranceAnimations() {
        Task_AnimationHelper.animateOvershootEntrance(findViewById(R.id.ll_tour2_gauge_stage), 460, 60);
        Task_AnimationHelper.animateSlideInFromRight(findViewById(R.id.ll_tour2_steps_card), 80f, 380, 100);
        Task_AnimationHelper.animateSlideUpEntrance(findViewById(R.id.tv_slide2_title), 28f, 360, 140);
        Task_AnimationHelper.animateSlideUpEntrance(findViewById(R.id.tv_slide2_desc), 24f, 360, 200);
        Task_AnimationHelper.animateSlideUpEntrance(findViewById(R.id.ll_slide2_chips), 20f, 360, 260);
    }

    @Override
    protected void onResume() {
        super.onResume();
        isProcessingNext = false;
        hideButtonLoader();
        startStageAnimations();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopStageAnimations();
    }

    private void showButtonLoader() {
        if (btnNextText != null) btnNextText.setVisibility(View.INVISIBLE);
        if (btnNextProgress != null) btnNextProgress.setVisibility(View.VISIBLE);
        if (btnNextContainer != null) btnNextContainer.setEnabled(false);
    }

    private void hideButtonLoader() {
        if (btnNextText != null) btnNextText.setVisibility(View.VISIBLE);
        if (btnNextProgress != null) btnNextProgress.setVisibility(View.GONE);
        if (btnNextContainer != null) btnNextContainer.setEnabled(true);
    }

    private void loadNativeAd() {
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        boolean isNativeEnabled = rc.isNativeAdEnabled("onboarding_2") && rc.isNativeAdEnabled(this);
        if (cardNativeAd != null) {
            cardNativeAd.setVisibility(isNativeEnabled ? View.VISIBLE : View.GONE);
        }
        if (isNativeEnabled && nativeAdContainer != null && !Task_NativeAdUtil.hasLoadedNativeAdView(nativeAdContainer)) {
            // 400ms settle delay: eliminates wasted native ad requests if user quickly clicks Next
            nativeAdContainer.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isFinishing() || isDestroyed() || isProcessingNext) return;
                    Task_NativeAdUtil.loadNativeAd(nativeAdContainer, Task_OnboardingTwoActivity.this);
                }
            }, 400);
        }
    }

    private void onNextClicked() {
        if (isProcessingNext || MyApplication.isFastDoubleClick(1000)) return;
        isProcessingNext = true;
        showButtonLoader();

        Log.d(TAG, "🟢 [ONBOARDING_AD] Next clicked on Screen 2 -> Triggering Interstitial Ad (2/3)");
        MyApplication.showOnboardingInterstitialAd(this, 2, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                Intent intent = new Intent(Task_OnboardingTwoActivity.this, Task_OnboardingThreeActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.task_fade_in, R.anim.task_stay_still);
            }
        }));
    }

    private void startStageAnimations() {
        stopStageAnimations();

        View stepsCard = findViewById(R.id.ll_tour2_steps_card);
        if (stepsCard != null) {
            stepsFloatAnim = ObjectAnimator.ofFloat(stepsCard, "translationY", 0f, -3.5f, 0f);
            stepsFloatAnim.setDuration(2400);
            stepsFloatAnim.setRepeatCount(ValueAnimator.INFINITE);
            stepsFloatAnim.setRepeatMode(ValueAnimator.RESTART);
            stepsFloatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            stepsFloatAnim.start();
        }

        View liveDot = findViewById(R.id.dot_tour2_live);
        if (liveDot != null) {
            liveDotPulseAnim = ObjectAnimator.ofFloat(liveDot, "alpha", 1.0f, 0.3f, 1.0f);
            liveDotPulseAnim.setDuration(850);
            liveDotPulseAnim.setRepeatCount(ValueAnimator.INFINITE);
            liveDotPulseAnim.setRepeatMode(ValueAnimator.RESTART);
            liveDotPulseAnim.start();
        }

        startReadinessSweep();
        applyStepHighlight(activeStepIndex, false);
        tourHandler.postDelayed(stepCycleRunnable, STEP_CYCLE_MS);
    }

    private void startReadinessSweep() {
        if (cpiReadiness == null || tvScoreNum == null) return;
        if (gaugeSweepAnim != null) {
            gaugeSweepAnim.cancel();
        }
        gaugeSweepAnim = ValueAnimator.ofInt(0, 87);
        gaugeSweepAnim.setDuration(1900);
        gaugeSweepAnim.setInterpolator(new DecelerateInterpolator(1.3f));
        gaugeSweepAnim.addUpdateListener(anim -> {
            int val = (int) anim.getAnimatedValue();
            cpiReadiness.setProgress(val);
            tvScoreNum.setText(val + "%");
            boolean isPassing = val >= 60;
            int color = Color.parseColor(isPassing ? "#059669" : "#2563EB");
            cpiReadiness.setIndicatorColor(color);
            tvScoreNum.setTextColor(color);
            if (tvScoreLabel != null) {
                tvScoreLabel.setText(isPassing ? "PASS READY" : "READINESS");
                tvScoreLabel.setTextColor(Color.parseColor(isPassing ? "#059669" : "#64748B"));
            }
        });
        gaugeSweepAnim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (!isFinishing() && !isDestroyed()) {
                    tourHandler.postDelayed(gaugeLoopRunnable, GAUGE_RESTART_DELAY_MS);
                }
            }
        });
        gaugeSweepAnim.start();
    }

    private void applyStepHighlight(int index, boolean animate) {
        if (stepRows == null || stepBadges == null) return;
        for (int i = 0; i < stepRows.length; i++) {
            View row = stepRows[i];
            TextView badge = stepBadges[i];
            if (row == null) continue;
            boolean isActive = (i == index);
            row.setBackgroundResource(isActive ? R.drawable.bg_milestone_active : R.drawable.bg_onboarding_tool_item);
            if (badge != null) {
                badge.setBackgroundTintList(ColorStateList.valueOf(
                        Color.parseColor(isActive ? "#2563EB" : "#CBD5E1")));
                badge.setTextColor(Color.parseColor(isActive ? "#FFFFFF" : "#0F172A"));
            }
            if (animate) {
                row.animate()
                        .scaleX(isActive ? 1.025f : 1.0f)
                        .scaleY(isActive ? 1.025f : 1.0f)
                        .setDuration(220)
                        .setInterpolator(isActive ? new OvershootInterpolator(1.6f) : new DecelerateInterpolator())
                        .start();
            } else {
                row.setScaleX(isActive ? 1.025f : 1.0f);
                row.setScaleY(isActive ? 1.025f : 1.0f);
            }
        }
    }

    private void stopStageAnimations() {
        tourHandler.removeCallbacksAndMessages(null);
        if (gaugeSweepAnim != null) {
            gaugeSweepAnim.removeAllListeners();
            gaugeSweepAnim.cancel();
            gaugeSweepAnim = null;
        }
        if (stepsFloatAnim != null) {
            stepsFloatAnim.cancel();
            stepsFloatAnim = null;
        }
        if (liveDotPulseAnim != null) {
            liveDotPulseAnim.cancel();
            liveDotPulseAnim = null;
        }
    }

    @Override
    public void onBackPressed() {
        // Pressing back returns to Screen 1
        finish();
        overridePendingTransition(R.anim.task_fade_in, R.anim.task_stay_still);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopStageAnimations();
    }
}
