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

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;



/**

 * Onboarding Screen 1: Master Traffic Rules & Road Signs (Step 1 of 3)

 * Standalone Activity with integrated button loader & double-click protection.

 */

public class Task_OnboardingActivity extends AllBaseActivity {



    private static final String TAG = "OnboardingActivity_1";



    private FrameLayout btnNextContainer;

    private TextView btnNextText;

    private ProgressBar btnNextProgress;

    private RelativeLayout nativeAdContainer;

    private View cardNativeAd;



    private Task_PreferenceClass taskPreferenceClass;



    // Stage animators for Traffic Rules

    private ObjectAnimator signsFloatAnim;

    private ObjectAnimator signalPulseAnim;



    private boolean isNavigatingAway = false;

    private boolean isProcessingNext = false;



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



        // Preload Interstitial ad in RAM cache for zero-latency presentation

        // Interstitial ad is loaded on-demand when user clicks Next button



        initViews();

        loadNativeAd();

        Task_AnalyticsManager.getInstance(this).trackOnboardingStarted();

        Task_AnalyticsManager.getInstance(this).trackOnboardingPageViewed(0, "Traffic Rules & Signs");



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

        // Reset button state and loading spinner when resuming (e.g., if user presses back from Screen 2)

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

// Next screen handles ad on-demand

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

        LottieAnimationView lottieTraffic = findViewById(R.id.lottie_traffic);

        if (lottieTraffic != null && !lottieTraffic.isAnimating()) {

            lottieTraffic.playAnimation();

        }



        View signsCard = findViewById(R.id.ll_signs_stage_card);

        if (signsCard != null) {

            if (signsFloatAnim != null) signsFloatAnim.cancel();

            signsFloatAnim = ObjectAnimator.ofFloat(signsCard, "translationY", 0f, -4f, 0f);

            signsFloatAnim.setDuration(2200);

            signsFloatAnim.setRepeatCount(ValueAnimator.INFINITE);

            signsFloatAnim.setRepeatMode(ValueAnimator.RESTART);

            signsFloatAnim.setInterpolator(new AccelerateDecelerateInterpolator());

            signsFloatAnim.start();

        }



        View signalGreen = findViewById(R.id.dot_signal_green);

        if (signalGreen != null) {

            if (signalPulseAnim != null) signalPulseAnim.cancel();

            signalPulseAnim = ObjectAnimator.ofFloat(signalGreen, "alpha", 1.0f, 0.35f, 1.0f);

            signalPulseAnim.setDuration(900);

            signalPulseAnim.setRepeatCount(ValueAnimator.INFINITE);

            signalPulseAnim.setRepeatMode(ValueAnimator.RESTART);

            signalPulseAnim.start();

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

        if (signsFloatAnim != null) signsFloatAnim.cancel();

        if (signalPulseAnim != null) signalPulseAnim.cancel();

    }

}

