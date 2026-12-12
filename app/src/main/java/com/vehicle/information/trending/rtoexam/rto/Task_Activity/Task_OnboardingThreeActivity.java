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
import android.widget.ImageView;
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
 * Onboarding Screen 3: Smart Tools, Live Fuel & Document Vault Tour (Step 3 of 3)
 * Syncs a 3D feature spotlight carousel with animated tool rows.
 */
public class Task_OnboardingThreeActivity extends AllBaseActivity {

    private static final String TAG = "OnboardingActivity_3";
    private static final long TOOL_CYCLE_MS = 1700L;

    private FrameLayout btnNextContainer;
    private TextView btnNextText;
    private ProgressBar btnNextProgress;
    private RelativeLayout nativeAdContainer;
    private View cardNativeAd;

    private Task_PreferenceClass taskPreferenceClass;

    // App Tour Stage views
    private ImageView ivSpotlightIcon;
    private TextView tvSpotlightLabel;
    private View[] toolRows;

    private static final int[] TOOL_ICONS = {
            R.drawable.img_3d_fuel_pump,
            R.drawable.ic_hero_sports_car,
            R.drawable.img_3d_rto_license_emblem
    };
    private static final String[] TOOL_LABELS = {
            "LIVE FUEL",
            "SMART MATH",
            "EXPIRY VAULT"
    };
    private static final String[] TOOL_LABEL_COLORS = {
            "#059669",
            "#2563EB",
            "#059669"
    };

    // Animators
    private AnimatorSet haloPulseSet;
    private ObjectAnimator iconFloatAnim;
    private ObjectAnimator readyBadgePulseAnim;

    private final Handler tourHandler = new Handler(Looper.getMainLooper());
    private int activeToolIndex = 0;

    private boolean isNavigatingAway = false;
    private boolean isProcessingNext = false;

    private final Runnable toolCycleRunnable = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) return;
            activeToolIndex = (activeToolIndex + 1) % 3;
            applyToolSpotlight(activeToolIndex, true);
            tourHandler.postDelayed(this, TOOL_CYCLE_MS);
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
        setContentView(R.layout.task_activity_onboarding_three);

        taskPreferenceClass = new Task_PreferenceClass(this);

        initViews();
        loadNativeAd();
        Task_AnalyticsManager.getInstance(this).trackOnboardingPageViewed(2, "App Tour - Smart Tools");

        playEntranceAnimations();
    }

    private void initViews() {
        btnNextContainer = findViewById(R.id.btn_next_container);
        btnNextText = findViewById(R.id.btn_next_text);
        btnNextProgress = findViewById(R.id.btn_next_progress);
        nativeAdContainer = findViewById(R.id.native_ad_container);
        cardNativeAd = findViewById(R.id.card_native_ad);

        ivSpotlightIcon = findViewById(R.id.iv_tour3_spotlight_icon);
        tvSpotlightLabel = findViewById(R.id.tv_tour3_spotlight_label);
        toolRows = new View[]{
                findViewById(R.id.ll_tour3_row_fuel),
                findViewById(R.id.ll_tour3_row_calc),
                findViewById(R.id.ll_tour3_row_vault)
        };

        Task_AnimationHelper.applyTouchFeedback(btnNextContainer);
        btnNextContainer.setOnClickListener(v -> onNextClicked());
    }

    private void playEntranceAnimations() {
        Task_AnimationHelper.animateOvershootEntrance(findViewById(R.id.rl_tour3_spotlight_stage), 460, 60);
        Task_AnimationHelper.animateSlideInFromRight(findViewById(R.id.ll_tour3_tools_card), 80f, 380, 100);
        Task_AnimationHelper.animateSlideUpEntrance(findViewById(R.id.tv_slide3_title), 28f, 360, 140);
        Task_AnimationHelper.animateSlideUpEntrance(findViewById(R.id.tv_slide3_desc), 24f, 360, 200);
        Task_AnimationHelper.animateSlideUpEntrance(findViewById(R.id.ll_slide3_chips), 20f, 360, 260);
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
        boolean isNativeEnabled = rc.isNativeAdEnabled("onboarding_3") && rc.isNativeAdEnabled(this);
        if (cardNativeAd != null) {
            cardNativeAd.setVisibility(isNativeEnabled ? View.VISIBLE : View.GONE);
        }
        if (isNativeEnabled && nativeAdContainer != null && !Task_NativeAdUtil.hasLoadedNativeAdView(nativeAdContainer)) {
            // 400ms settle delay: eliminates wasted native ad requests if user quickly clicks Next
            nativeAdContainer.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isFinishing() || isDestroyed() || isProcessingNext || isNavigatingAway) return;
                    Task_NativeAdUtil.loadNativeAd(nativeAdContainer, Task_OnboardingThreeActivity.this);
                }
            }, 400);
        }
    }

    private void onNextClicked() {
        if (isNavigatingAway || isProcessingNext || MyApplication.isFastDoubleClick(1000)) return;
        isProcessingNext = true;
        showButtonLoader();

        Log.d(TAG, "🎉 [ONBOARDING_AD] 'Get Started' clicked on Screen 3 -> Triggering Interstitial Ad (3/3)");
        MyApplication.showOnboardingInterstitialAd(this, 3, () -> runOnUiThread(() -> {
            completeOnboardingAndNavigate();
        }));
    }

    private void completeOnboardingAndNavigate() {
        if (isNavigatingAway) return;
        isNavigatingAway = true;

        Task_AnalyticsManager.getInstance(this).trackOnboardingCompleted();
        taskPreferenceClass.setFirstTimeLaunch(false);

        Intent intent = new Intent(Task_OnboardingThreeActivity.this, Task_AnticipationActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(R.anim.task_fade_in, R.anim.task_stay_still);
        finish();
    }

    private void startStageAnimations() {
        stopStageAnimations();

        View halo = findViewById(R.id.view_tour3_halo);
        if (halo != null) {
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(halo, "scaleX", 0.85f, 1.3f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(halo, "scaleY", 0.85f, 1.3f);
            ObjectAnimator alpha = ObjectAnimator.ofFloat(halo, "alpha", 0.7f, 0.0f);
            for (ObjectAnimator anim : new ObjectAnimator[]{scaleX, scaleY, alpha}) {
                anim.setRepeatCount(ValueAnimator.INFINITE);
                anim.setRepeatMode(ValueAnimator.RESTART);
                anim.setDuration(1800);
                anim.setInterpolator(new DecelerateInterpolator());
            }
            haloPulseSet = new AnimatorSet();
            haloPulseSet.playTogether(scaleX, scaleY, alpha);
            haloPulseSet.start();
        }

        if (ivSpotlightIcon != null) {
            iconFloatAnim = ObjectAnimator.ofFloat(ivSpotlightIcon, "translationY", 0f, -5.5f, 0f);
            iconFloatAnim.setDuration(2200);
            iconFloatAnim.setRepeatCount(ValueAnimator.INFINITE);
            iconFloatAnim.setRepeatMode(ValueAnimator.RESTART);
            iconFloatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            iconFloatAnim.start();
        }

        View readyBadge = findViewById(R.id.pill_tour3_ready);
        if (readyBadge != null) {
            readyBadgePulseAnim = ObjectAnimator.ofFloat(readyBadge, "scaleX", 1.0f, 1.06f, 1.0f);
            readyBadgePulseAnim.setDuration(1400);
            readyBadgePulseAnim.setRepeatCount(ValueAnimator.INFINITE);
            readyBadgePulseAnim.setRepeatMode(ValueAnimator.RESTART);
            readyBadgePulseAnim.start();
        }

        applyToolSpotlight(activeToolIndex, false);
        tourHandler.postDelayed(toolCycleRunnable, TOOL_CYCLE_MS);
    }

    private void applyToolSpotlight(int index, boolean animate) {
        if (toolRows != null) {
            for (int i = 0; i < toolRows.length; i++) {
                View row = toolRows[i];
                if (row == null) continue;
                boolean isActive = (i == index);
                int activeBg = (i == 1) ? R.drawable.bg_milestone_active : R.drawable.bg_onboarding_quiz_correct;
                row.setBackgroundResource(isActive ? activeBg : R.drawable.bg_onboarding_tool_item);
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

        if (tvSpotlightLabel != null) {
            tvSpotlightLabel.setText(TOOL_LABELS[index]);
            tvSpotlightLabel.setTextColor(Color.parseColor(TOOL_LABEL_COLORS[index]));
        }

        if (ivSpotlightIcon != null) {
            if (animate) {
                ivSpotlightIcon.animate().cancel();
                ivSpotlightIcon.setScaleX(0.7f);
                ivSpotlightIcon.setScaleY(0.7f);
                ivSpotlightIcon.setAlpha(0.35f);
                ivSpotlightIcon.setImageResource(TOOL_ICONS[index]);
                ivSpotlightIcon.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .alpha(1.0f)
                        .setDuration(320)
                        .setInterpolator(new OvershootInterpolator(2.0f))
                        .start();
            } else {
                ivSpotlightIcon.setImageResource(TOOL_ICONS[index]);
            }
        }
    }

    private void stopStageAnimations() {
        tourHandler.removeCallbacksAndMessages(null);
        if (haloPulseSet != null) {
            haloPulseSet.cancel();
            haloPulseSet = null;
        }
        if (iconFloatAnim != null) {
            iconFloatAnim.cancel();
            iconFloatAnim = null;
        }
        if (readyBadgePulseAnim != null) {
            readyBadgePulseAnim.cancel();
            readyBadgePulseAnim = null;
        }
    }

    @Override
    public void onBackPressed() {
        // Pressing back returns to Screen 2
        finish();
        overridePendingTransition(R.anim.task_fade_in, R.anim.task_stay_still);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopStageAnimations();
    }
}
