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
 * Onboarding Screen 3: 100% Guaranteed Exam Preparation (Step 3 of 3)
 * Standalone Activity with integrated button loader & double-click protection.
 */
public class Task_OnboardingThreeActivity extends AllBaseActivity {

    private static final String TAG = "OnboardingActivity_3";

    private FrameLayout btnNextContainer;
    private TextView btnNextText;
    private ProgressBar btnNextProgress;
    private RelativeLayout nativeAdContainer;
    private View cardNativeAd;

    private Task_PreferenceClass taskPreferenceClass;

    // Stage animators for Exam Preparation
    private ObjectAnimator quizFloatAnim;
    private ObjectAnimator quizOptionPulseAnim;
    private ObjectAnimator passBadgeAnim;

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
        setContentView(R.layout.task_activity_onboarding_three);

        taskPreferenceClass = new Task_PreferenceClass(this);

        initViews();
        loadNativeAd();
        Task_AnalyticsManager.getInstance(this).trackOnboardingPageViewed(2, "Exam Preparation");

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
        LottieAnimationView lottieExam = findViewById(R.id.lottie_exam);
        if (lottieExam != null && !lottieExam.isAnimating()) {
            lottieExam.playAnimation();
        }

        View quizCard = findViewById(R.id.ll_quiz_stage_card);
        if (quizCard != null) {
            if (quizFloatAnim != null) quizFloatAnim.cancel();
            quizFloatAnim = ObjectAnimator.ofFloat(quizCard, "translationY", 0f, -4f, 0f);
            quizFloatAnim.setDuration(2200);
            quizFloatAnim.setRepeatCount(ValueAnimator.INFINITE);
            quizFloatAnim.setRepeatMode(ValueAnimator.RESTART);
            quizFloatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            quizFloatAnim.start();
        }

        View correctOpt = findViewById(R.id.ll_correct_answer);
        if (correctOpt != null) {
            if (quizOptionPulseAnim != null) quizOptionPulseAnim.cancel();
            quizOptionPulseAnim = ObjectAnimator.ofFloat(correctOpt, "alpha", 1.0f, 0.75f, 1.0f);
            quizOptionPulseAnim.setDuration(1200);
            quizOptionPulseAnim.setRepeatCount(ValueAnimator.INFINITE);
            quizOptionPulseAnim.setRepeatMode(ValueAnimator.RESTART);
            quizOptionPulseAnim.start();
        }

        View passBadge = findViewById(R.id.pill_pass_guarantee);
        if (passBadge != null) {
            if (passBadgeAnim != null) passBadgeAnim.cancel();
            passBadgeAnim = ObjectAnimator.ofFloat(passBadge, "scaleX", 1.0f, 1.05f, 1.0f);
            passBadgeAnim.setDuration(1400);
            passBadgeAnim.setRepeatCount(ValueAnimator.INFINITE);
            passBadgeAnim.setRepeatMode(ValueAnimator.RESTART);
            passBadgeAnim.start();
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
        if (quizFloatAnim != null) quizFloatAnim.cancel();
        if (quizOptionPulseAnim != null) quizOptionPulseAnim.cancel();
        if (passBadgeAnim != null) passBadgeAnim.cancel();
    }
}
