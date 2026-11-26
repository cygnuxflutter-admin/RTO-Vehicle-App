package com.vehicle.information.trending.rtoexam.rto.Task_Activity;



import android.animation.ObjectAnimator;

import android.animation.ValueAnimator;

import android.content.Intent;

import android.graphics.Color;

import android.os.Bundle;

import android.util.Log;

import android.view.View;

import android.view.animation.AccelerateDecelerateInterpolator;

import android.widget.FrameLayout;

import android.widget.ProgressBar;

import android.widget.RelativeLayout;

import android.widget.TextView;



import com.airbnb.lottie.LottieAnimationView;

import com.vehicle.information.trending.rtoexam.rto.MyApplication;

import com.vehicle.information.trending.rtoexam.rto.R;

import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;

import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;



/**

 * Onboarding Screen 2: Live Fuel Rates & Smart Calculators (Step 2 of 3)

 * Standalone Activity with integrated button loader & double-click protection.

 */

public class Task_OnboardingTwoActivity extends AllBaseActivity {



    private static final String TAG = "OnboardingActivity_2";



    private FrameLayout btnNextContainer;

    private TextView btnNextText;

    private ProgressBar btnNextProgress;

    private RelativeLayout nativeAdContainer;

    private View cardNativeAd;



    // Stage animators for Live Fuel & Calculators

    private ObjectAnimator toolsFloatAnim;

    private ObjectAnimator fuelLivePulseAnim;

    private ObjectAnimator toolsBadgeAnim;



    private boolean isProcessingNext = false;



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

        Task_AnalyticsManager.getInstance(this).trackOnboardingPageViewed(1, "Live Fuel & Calculators");



        startStageAnimations();

    }



    private void initViews() {

        btnNextContainer = findViewById(R.id.btn_next_container);

        btnNextText = findViewById(R.id.btn_next_text);

        btnNextProgress = findViewById(R.id.btn_next_progress);

        nativeAdContainer = findViewById(R.id.native_ad_container);

        cardNativeAd = findViewById(R.id.card_native_ad);



        Task_AnimationHelper.applyTouchFeedback(btnNextContainer);

        btnNextContainer.setOnClickListener(v -> onNextClicked());

    }



    @Override

    protected void onResume() {

        super.onResume();

        // Reset button state and loading spinner when resuming (e.g., if user presses back from Screen 3)

        isProcessingNext = false;

        hideButtonLoader();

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

// Next screen handles ad on-demand

            }

        }));

    }



    private void startStageAnimations() {

        LottieAnimationView lottieFuel = findViewById(R.id.lottie_fuel);

        if (lottieFuel != null && !lottieFuel.isAnimating()) {

            lottieFuel.playAnimation();

        }



        View toolsCard = findViewById(R.id.ll_tools_stage_card);

        if (toolsCard != null) {

            if (toolsFloatAnim != null) toolsFloatAnim.cancel();

            toolsFloatAnim = ObjectAnimator.ofFloat(toolsCard, "translationY", 0f, -4f, 0f);

            toolsFloatAnim.setDuration(2200);

            toolsFloatAnim.setRepeatCount(ValueAnimator.INFINITE);

            toolsFloatAnim.setRepeatMode(ValueAnimator.RESTART);

            toolsFloatAnim.setInterpolator(new AccelerateDecelerateInterpolator());

            toolsFloatAnim.start();

        }



        View fuelLiveDot = findViewById(R.id.dot_fuel_live);

        if (fuelLiveDot != null) {

            if (fuelLivePulseAnim != null) fuelLivePulseAnim.cancel();

            fuelLivePulseAnim = ObjectAnimator.ofFloat(fuelLiveDot, "alpha", 1.0f, 0.3f, 1.0f);

            fuelLivePulseAnim.setDuration(800);

            fuelLivePulseAnim.setRepeatCount(ValueAnimator.INFINITE);

            fuelLivePulseAnim.setRepeatMode(ValueAnimator.RESTART);

            fuelLivePulseAnim.start();

        }



        View toolsBadge = findViewById(R.id.pill_tools_badge);

        if (toolsBadge != null) {

            if (toolsBadgeAnim != null) toolsBadgeAnim.cancel();

            toolsBadgeAnim = ObjectAnimator.ofFloat(toolsBadge, "scaleX", 1.0f, 1.04f, 1.0f);

            toolsBadgeAnim.setDuration(1600);

            toolsBadgeAnim.setRepeatCount(ValueAnimator.INFINITE);

            toolsBadgeAnim.setRepeatMode(ValueAnimator.RESTART);

            toolsBadgeAnim.start();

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

        if (toolsFloatAnim != null) toolsFloatAnim.cancel();

        if (fuelLivePulseAnim != null) fuelLivePulseAnim.cancel();

        if (toolsBadgeAnim != null) toolsBadgeAnim.cancel();

    }

}

