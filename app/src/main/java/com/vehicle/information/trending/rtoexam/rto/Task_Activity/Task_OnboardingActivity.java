package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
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

import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

/**
 * Onboarding Screen 1: App Overview Tour (Step 1 of 3)
 * Showcases the 3 core hubs inside the app with an animated spotlight tour.
 */
public class Task_OnboardingActivity extends AllBaseActivity {

    private static final String TAG = "OnboardingActivity_1";
    private static final long TOUR_CYCLE_MS = 1600L;

    private FrameLayout btnNextContainer;
    private TextView btnNextText;
    private ProgressBar btnNextProgress;
    private RelativeLayout nativeAdContainer;
    private View cardNativeAd;

    private Task_PreferenceClass taskPreferenceClass;

    // App Tour stage animators
    private AnimatorSet radarPulseSet;
    private ObjectAnimator emblemFloatAnim;
    private ObjectAnimator emblemTiltAnim;
    private ObjectAnimator liveDotPulseAnim;

    // Tour spotlight cycle
    private final Handler tourHandler = new Handler(Looper.getMainLooper());
    private View[] hubRows;
    private TextView[] hubTags;
    private int activeHubIndex = 0;

    private boolean isNavigatingAway = false;
    private boolean isProcessingNext = false;

    private final Runnable tourCycleRunnable = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) return;
            activeHubIndex = (activeHubIndex + 1) % 3;
            applyHubHighlight(activeHubIndex, true);
            tourHandler.postDelayed(this, TOUR_CYCLE_MS);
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
        setContentView(R.layout.task_activity_onboarding);

        taskPreferenceClass = new Task_PreferenceClass(this);

        initViews();
        loadNativeAd();
        Task_AnalyticsManager.getInstance(this).trackOnboardingStarted();
        Task_AnalyticsManager.getInstance(this).trackOnboardingPageViewed(0, "App Tour - Overview");

        playEntranceAnimations();
    }

    private void initViews() {
        btnNextContainer = findViewById(R.id.btn_next_container);
        btnNextText = findViewById(R.id.btn_next_text);
        btnNextProgress = findViewById(R.id.btn_next_progress);
        nativeAdContainer = findViewById(R.id.native_ad_container);
        cardNativeAd = findViewById(R.id.card_native_ad);

        hubRows = new View[]{
                findViewById(R.id.ll_tour1_hub_exam),
                findViewById(R.id.ll_tour1_hub_guides),
                findViewById(R.id.ll_tour1_hub_tools)
        };
        hubTags = new TextView[]{
                findViewById(R.id.tv_tour1_tag_exam),
                findViewById(R.id.tv_tour1_tag_guides),
                findViewById(R.id.tv_tour1_tag_tools)
        };

        Task_AnimationHelper.applyTouchFeedback(btnNextContainer);
        btnNextContainer.setOnClickListener(v -> onNextClicked());
    }

    private void playEntranceAnimations() {
        Task_AnimationHelper.animateOvershootEntrance(findViewById(R.id.rl_tour1_emblem_stage), 480, 60);
        Task_AnimationHelper.animateSlideInFromRight(findViewById(R.id.ll_tour1_hub_card), 80f, 380, 100);
        Task_AnimationHelper.animateSlideUpEntrance(findViewById(R.id.tv_slide1_title), 28f, 360, 140);
        Task_AnimationHelper.animateSlideUpEntrance(findViewById(R.id.tv_slide1_desc), 24f, 360, 200);
        Task_AnimationHelper.animateSlideUpEntrance(findViewById(R.id.ll_slide1_chips), 20f, 360, 260);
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
        boolean isNativeEnabled = rc.isNativeAdEnabled("onboarding_1") && rc.isNativeAdEnabled(this);
        if (cardNativeAd != null) {
            cardNativeAd.setVisibility(isNativeEnabled ? View.VISIBLE : View.GONE);
        }
        if (isNativeEnabled && nativeAdContainer != null && !Task_NativeAdUtil.hasLoadedNativeAdView(nativeAdContainer)) {
            // 400ms settle delay: eliminates wasted native ad requests if user quickly clicks Next
            nativeAdContainer.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isFinishing() || isDestroyed() || isProcessingNext || isNavigatingAway) return;
                    Task_NativeAdUtil.loadNativeAd(nativeAdContainer, Task_OnboardingActivity.this);
                }
            }, 400);
        }
    }

    private void onNextClicked() {
        if (isNavigatingAway || isProcessingNext || MyApplication.isFastDoubleClick(1000)) return;
        isProcessingNext = true;
        showButtonLoader();

        Log.d(TAG, "🟢 [ONBOARDING_AD] Next clicked on Screen 1 -> Triggering Interstitial Ad (1/3)");
        MyApplication.showOnboardingInterstitialAd(this, 1, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                Intent intent = new Intent(Task_OnboardingActivity.this, Task_OnboardingTwoActivity.class);
                startActivity(intent);
                overridePendingTransition(R.anim.task_fade_in, R.anim.task_stay_still);
            }
        }));
    }

    private void completeOnboardingAndNavigate() {
        if (isNavigatingAway) return;
        isNavigatingAway = true;

        taskPreferenceClass.setFirstTimeLaunch(false);
        Intent intent = new Intent(Task_OnboardingActivity.this, Task_AnticipationActivity.class);
        startActivity(intent);
        overridePendingTransition(R.anim.task_fade_in, R.anim.task_stay_still);
        finish();
    }

    private void startStageAnimations() {
        stopStageAnimations();

        View radarRing = findViewById(R.id.view_tour1_radar_ring);
        if (radarRing != null) {
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(radarRing, "scaleX", 0.82f, 1.32f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(radarRing, "scaleY", 0.82f, 1.32f);
            ObjectAnimator alpha = ObjectAnimator.ofFloat(radarRing, "alpha", 0.75f, 0.0f);
            for (ObjectAnimator anim : new ObjectAnimator[]{scaleX, scaleY, alpha}) {
                anim.setRepeatCount(ValueAnimator.INFINITE);
                anim.setRepeatMode(ValueAnimator.RESTART);
                anim.setDuration(1800);
                anim.setInterpolator(new DecelerateInterpolator());
            }
            radarPulseSet = new AnimatorSet();
            radarPulseSet.playTogether(scaleX, scaleY, alpha);
            radarPulseSet.start();
        }

        View emblem = findViewById(R.id.iv_tour1_app_emblem);
        if (emblem != null) {
            emblemFloatAnim = ObjectAnimator.ofFloat(emblem, "translationY", 0f, -6f, 0f);
            emblemFloatAnim.setDuration(2400);
            emblemFloatAnim.setRepeatCount(ValueAnimator.INFINITE);
            emblemFloatAnim.setRepeatMode(ValueAnimator.RESTART);
            emblemFloatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            emblemFloatAnim.start();

            emblemTiltAnim = ObjectAnimator.ofFloat(emblem, "rotation", -2.5f, 2.5f, -2.5f);
            emblemTiltAnim.setDuration(3200);
            emblemTiltAnim.setRepeatCount(ValueAnimator.INFINITE);
            emblemTiltAnim.setRepeatMode(ValueAnimator.RESTART);
            emblemTiltAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            emblemTiltAnim.start();
        }

        View liveDot = findViewById(R.id.dot_tour1_live);
        if (liveDot != null) {
            liveDotPulseAnim = ObjectAnimator.ofFloat(liveDot, "alpha", 1.0f, 0.3f, 1.0f);
            liveDotPulseAnim.setDuration(900);
            liveDotPulseAnim.setRepeatCount(ValueAnimator.INFINITE);
            liveDotPulseAnim.setRepeatMode(ValueAnimator.RESTART);
            liveDotPulseAnim.start();
        }

        applyHubHighlight(activeHubIndex, false);
        tourHandler.postDelayed(tourCycleRunnable, TOUR_CYCLE_MS);
    }

    private void applyHubHighlight(int index, boolean animate) {
        if (hubRows == null || hubTags == null) return;
        for (int i = 0; i < hubRows.length; i++) {
            View row = hubRows[i];
            TextView tag = hubTags[i];
            if (row == null) continue;
            boolean isActive = (i == index);
            row.setBackgroundResource(isActive ? R.drawable.bg_milestone_active : R.drawable.bg_onboarding_tool_item);
            if (tag != null) {
                tag.setTextColor(Color.parseColor(isActive ? "#2563EB" : "#64748B"));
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
        if (radarPulseSet != null) {
            radarPulseSet.cancel();
            radarPulseSet = null;
        }
        if (emblemFloatAnim != null) {
            emblemFloatAnim.cancel();
            emblemFloatAnim = null;
        }
        if (emblemTiltAnim != null) {
            emblemTiltAnim.cancel();
            emblemTiltAnim = null;
        }
        if (liveDotPulseAnim != null) {
            liveDotPulseAnim.cancel();
            liveDotPulseAnim = null;
        }
    }

    @Override
    public void onBackPressed() {
        // Pressing back on first onboarding screen advances to Start Activity
        completeOnboardingAndNavigate();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopStageAnimations();
    }
}
