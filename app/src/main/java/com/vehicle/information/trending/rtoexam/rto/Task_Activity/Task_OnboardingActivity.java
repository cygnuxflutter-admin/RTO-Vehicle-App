package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.airbnb.lottie.LottieAnimationView;
import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NonSwipeableViewPager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import java.util.ArrayList;
import java.util.List;

public class Task_OnboardingActivity extends AllBaseActivity {

    private static final String TAG = "OnboardingActivity";
    private static final int TOTAL_PAGES = 3;

    private Task_NonSwipeableViewPager vpOnboarding;
    private TextView tvStepCounter;
    private View dot1, dot2, dot3;
    private Button btnNext;
    private RelativeLayout nativeAdContainer;

    private Task_PreferenceClass taskPreferenceClass;
    private final List<View> slideViews = new ArrayList<>();

    // Stage animators for rich vehicle animations
    private ObjectAnimator signsFloatAnim;
    private ObjectAnimator signalPulseAnim;
    private ObjectAnimator toolsFloatAnim;
    private ObjectAnimator fuelLivePulseAnim;
    private ObjectAnimator toolsBadgeAnim;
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
        setContentView(R.layout.task_activity_onboarding);

        taskPreferenceClass = new Task_PreferenceClass(this);
        // Permanently persist false so onboarding screen is strictly shown only once
        taskPreferenceClass.setFirstTimeLaunch(false);

        // Preload Interstitial ad right away for zero-latency presentation
        MyApplication.getInstance().loadInterstitialAd();

        initViews();
        setupViewPager();
        loadNativeAd();
        Task_AnalyticsManager.getInstance(this).trackOnboardingStarted();
        updatePageUI(0);
    }

    private void initViews() {
        vpOnboarding = findViewById(R.id.vp_onboarding);
        tvStepCounter = findViewById(R.id.tv_step_counter);
        dot1 = findViewById(R.id.dot_1);
        dot2 = findViewById(R.id.dot_2);
        dot3 = findViewById(R.id.dot_3);
        btnNext = findViewById(R.id.btn_next);
        nativeAdContainer = findViewById(R.id.native_ad_container);

        Task_AnimationHelper.applyTouchFeedback(btnNext);
        btnNext.setOnClickListener(v -> onNextClicked());
    }

    private void setupViewPager() {
        LayoutInflater inflater = LayoutInflater.from(this);
        View slide1 = inflater.inflate(R.layout.task_onboarding_slide_1, null, false);
        View slide2 = inflater.inflate(R.layout.task_onboarding_slide_2, null, false);
        View slide3 = inflater.inflate(R.layout.task_onboarding_slide_3, null, false);

        slideViews.add(slide1);
        slideViews.add(slide2);
        slideViews.add(slide3);

        OnboardingPagerAdapter adapter = new OnboardingPagerAdapter(slideViews);
        vpOnboarding.setAdapter(adapter);
        vpOnboarding.setSwipeEnabled(false);

        vpOnboarding.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {}

            @Override
            public void onPageSelected(int position) {
                updatePageUI(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {}
        });

        // Initialize Slide 1 animations on launch
        startSlide1Animations(slide1);
    }

    private void updatePageUI(int position) {
        tvStepCounter.setText("STEP " + (position + 1) + " OF " + TOTAL_PAGES);
        String title = (position == 0) ? "Traffic Rules & Signs" : (position == 1 ? "Live Fuel & Calculators" : "Exam Preparation");
        Task_AnalyticsManager.getInstance(this).trackOnboardingPageViewed(position, title);

        // Update Dots Indicator with smooth animated dimensions
        animateDot(dot1, position == 0);
        animateDot(dot2, position == 1);
        animateDot(dot3, position == 2);

        // Update Action Button Text
        if (position == TOTAL_PAGES - 1) {
            btnNext.setText("Get Started  ➔");
        } else {
            btnNext.setText("Next  ➔");
        }

        // Trigger contextual animations for current slide
        switch (position) {
            case 0:
                if (slideViews.size() > 0) startSlide1Animations(slideViews.get(0));
                break;
            case 1:
                if (slideViews.size() > 1) startSlide2Animations(slideViews.get(1));
                break;
            case 2:
                if (slideViews.size() > 2) startSlide3Animations(slideViews.get(2));
                break;
        }
    }

    private void animateDot(final View dot, boolean isActive) {
        if (dot == null) return;
        int targetWidth = (int) ((isActive ? 26 : 8) * getResources().getDisplayMetrics().density);

        ValueAnimator animator = ValueAnimator.ofInt(dot.getWidth() > 0 ? dot.getWidth() : targetWidth, targetWidth);
        animator.setDuration(180);
        animator.addUpdateListener(animation -> {
            ViewGroup.LayoutParams lp = dot.getLayoutParams();
            if (lp != null) {
                lp.width = (int) animation.getAnimatedValue();
                dot.setLayoutParams(lp);
            }
        });
        animator.start();

        dot.setBackgroundResource(isActive ? R.drawable.bg_onboarding_dot_active : R.drawable.bg_onboarding_dot_inactive);
    }

    private void loadNativeAd() {
        if (nativeAdContainer != null) {
            Task_NativeAdUtil.loadNativeAd(nativeAdContainer, this);
        }
    }

    /**
     * Handles progression logic across the 3 layers:
     * - Next click 1 (Layer 1 -> Layer 2): Shows Interstitial Ad 1 of 3.
     * - Next click 2 (Layer 2 -> Layer 3): Shows Interstitial Ad 2 of 3.
     * - Next click 3 (Layer 3 -> App Entry): Shows Interstitial Ad 3 of 3.
     */
    private void onNextClicked() {
        if (isNavigatingAway || isProcessingNext) return;
        isProcessingNext = true;

        int currentPosition = vpOnboarding.getCurrentItem();

        if (currentPosition == 0) {
            // STEP 1 -> STEP 2: SHOW INTERSTITIAL AD (1/3)
            Log.d(TAG, "🟢 [ONBOARDING_AD] Next clicked on Layer 1 -> Triggering Interstitial Ad (1/3)");
            MyApplication.showOnboardingInterstitialAd(this, () -> {
                isProcessingNext = false;
                if (!isFinishing() && !isDestroyed()) {
                    vpOnboarding.setCurrentItem(1, true);
                    // Preload the next interstitial ad immediately in the background
                    MyApplication.getInstance().loadInterstitialAd();
                }
            });

        } else if (currentPosition == 1) {
            // STEP 2 -> STEP 3: SHOW INTERSTITIAL AD (2/3)
            Log.d(TAG, "🟢 [ONBOARDING_AD] Next clicked on Layer 2 -> Triggering Interstitial Ad (2/3)");
            MyApplication.showOnboardingInterstitialAd(this, () -> {
                isProcessingNext = false;
                if (!isFinishing() && !isDestroyed()) {
                    vpOnboarding.setCurrentItem(2, true);
                    // Preload the next interstitial ad immediately in the background
                    MyApplication.getInstance().loadInterstitialAd();
                }
            });

        } else {
            // STEP 3 -> GET STARTED: SHOW INTERSTITIAL AD (3/3)
            Log.d(TAG, "🎉 [ONBOARDING_AD] 'Get Started' clicked on Layer 3 -> Triggering Interstitial Ad (3/3)");
            MyApplication.showOnboardingInterstitialAd(this, () -> {
                isProcessingNext = false;
                completeOnboardingAndNavigate();
            });
        }
    }

    private void completeOnboardingAndNavigate() {
        if (isNavigatingAway) return;
        isNavigatingAway = true;

        Task_AnalyticsManager.getInstance(this).trackOnboardingCompleted();

        // Persist completion flag
        taskPreferenceClass.setFirstTimeLaunch(false);



        Intent intent = new Intent(Task_OnboardingActivity.this, Task_StartActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    /**
     * Slide 1 Animations:
     * - Lottie Traffic Police officer & changing traffic light
     * - Traffic signs showcase card subtle hover bounce
     * - Green signal indicator pulse
     */
    private void startSlide1Animations(View slide) {
        if (slide == null) return;
        LottieAnimationView lottieTraffic = slide.findViewById(R.id.lottie_traffic);
        if (lottieTraffic != null && !lottieTraffic.isAnimating()) {
            lottieTraffic.playAnimation();
        }

        View signsCard = slide.findViewById(R.id.ll_signs_stage_card);
        if (signsCard != null) {
            if (signsFloatAnim != null) signsFloatAnim.cancel();
            signsFloatAnim = ObjectAnimator.ofFloat(signsCard, "translationY", 0f, -4f, 0f);
            signsFloatAnim.setDuration(2200);
            signsFloatAnim.setRepeatCount(ValueAnimator.INFINITE);
            signsFloatAnim.setRepeatMode(ValueAnimator.RESTART);
            signsFloatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            signsFloatAnim.start();
        }

        View signalGreen = slide.findViewById(R.id.dot_signal_green);
        if (signalGreen != null) {
            if (signalPulseAnim != null) signalPulseAnim.cancel();
            signalPulseAnim = ObjectAnimator.ofFloat(signalGreen, "alpha", 1.0f, 0.35f, 1.0f);
            signalPulseAnim.setDuration(900);
            signalPulseAnim.setRepeatCount(ValueAnimator.INFINITE);
            signalPulseAnim.setRepeatMode(ValueAnimator.RESTART);
            signalPulseAnim.start();
        }
    }

    /**
     * Slide 2 Animations:
     * - Lottie Fuel Pump dispenser & running meter
     * - Live Fuel Rates & Calculators card hover bounce
     * - Green live rate indicator pulse
     * - Smart Tools badge subtle scale
     */
    private void startSlide2Animations(View slide) {
        if (slide == null) return;
        LottieAnimationView lottieFuel = slide.findViewById(R.id.lottie_fuel);
        if (lottieFuel != null && !lottieFuel.isAnimating()) {
            lottieFuel.playAnimation();
        }

        View toolsCard = slide.findViewById(R.id.ll_tools_stage_card);
        if (toolsCard != null) {
            if (toolsFloatAnim != null) toolsFloatAnim.cancel();
            toolsFloatAnim = ObjectAnimator.ofFloat(toolsCard, "translationY", 0f, -4f, 0f);
            toolsFloatAnim.setDuration(2200);
            toolsFloatAnim.setRepeatCount(ValueAnimator.INFINITE);
            toolsFloatAnim.setRepeatMode(ValueAnimator.RESTART);
            toolsFloatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            toolsFloatAnim.start();
        }

        View fuelLiveDot = slide.findViewById(R.id.dot_fuel_live);
        if (fuelLiveDot != null) {
            if (fuelLivePulseAnim != null) fuelLivePulseAnim.cancel();
            fuelLivePulseAnim = ObjectAnimator.ofFloat(fuelLiveDot, "alpha", 1.0f, 0.3f, 1.0f);
            fuelLivePulseAnim.setDuration(800);
            fuelLivePulseAnim.setRepeatCount(ValueAnimator.INFINITE);
            fuelLivePulseAnim.setRepeatMode(ValueAnimator.RESTART);
            fuelLivePulseAnim.start();
        }

        View toolsBadge = slide.findViewById(R.id.pill_tools_badge);
        if (toolsBadge != null) {
            if (toolsBadgeAnim != null) toolsBadgeAnim.cancel();
            toolsBadgeAnim = ObjectAnimator.ofFloat(toolsBadge, "scaleX", 1.0f, 1.04f, 1.0f);
            toolsBadgeAnim.setDuration(1600);
            toolsBadgeAnim.setRepeatCount(ValueAnimator.INFINITE);
            toolsBadgeAnim.setRepeatMode(ValueAnimator.RESTART);
            toolsBadgeAnim.start();
        }
    }

    /**
     * Slide 3 Animations:
     * - Lottie animated exam sheet & timer
     * - Live quiz card floating hover
     * - Correct option glow pulse
     * - Pass guarantee trophy badge scale
     */
    private void startSlide3Animations(View slide) {
        if (slide == null) return;
        LottieAnimationView lottieExam = slide.findViewById(R.id.lottie_exam);
        if (lottieExam != null && !lottieExam.isAnimating()) {
            lottieExam.playAnimation();
        }

        View quizCard = slide.findViewById(R.id.ll_quiz_stage_card);
        if (quizCard != null) {
            if (quizFloatAnim != null) quizFloatAnim.cancel();
            quizFloatAnim = ObjectAnimator.ofFloat(quizCard, "translationY", 0f, -4f, 0f);
            quizFloatAnim.setDuration(2200);
            quizFloatAnim.setRepeatCount(ValueAnimator.INFINITE);
            quizFloatAnim.setRepeatMode(ValueAnimator.RESTART);
            quizFloatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            quizFloatAnim.start();
        }

        View correctOpt = slide.findViewById(R.id.ll_correct_answer);
        if (correctOpt != null) {
            if (quizOptionPulseAnim != null) quizOptionPulseAnim.cancel();
            quizOptionPulseAnim = ObjectAnimator.ofFloat(correctOpt, "alpha", 1.0f, 0.75f, 1.0f);
            quizOptionPulseAnim.setDuration(1200);
            quizOptionPulseAnim.setRepeatCount(ValueAnimator.INFINITE);
            quizOptionPulseAnim.setRepeatMode(ValueAnimator.RESTART);
            quizOptionPulseAnim.start();
        }

        View passBadge = slide.findViewById(R.id.pill_pass_guarantee);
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
        if (vpOnboarding != null && vpOnboarding.getCurrentItem() > 0) {
            // Move back to previous layer
            vpOnboarding.setCurrentItem(vpOnboarding.getCurrentItem() - 1, true);
        } else {
            // When pressing back on slide 0, complete onboarding and advance safely to Start Activity
            completeOnboardingAndNavigate();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (signsFloatAnim != null) signsFloatAnim.cancel();
        if (signalPulseAnim != null) signalPulseAnim.cancel();
        if (toolsFloatAnim != null) toolsFloatAnim.cancel();
        if (fuelLivePulseAnim != null) fuelLivePulseAnim.cancel();
        if (toolsBadgeAnim != null) toolsBadgeAnim.cancel();
        if (quizFloatAnim != null) quizFloatAnim.cancel();
        if (quizOptionPulseAnim != null) quizOptionPulseAnim.cancel();
        if (passBadgeAnim != null) passBadgeAnim.cancel();
    }

    /**
     * Simple PagerAdapter for inflating the 3 onboarding slides
     */
    private static class OnboardingPagerAdapter extends PagerAdapter {
        private final List<View> views;

        OnboardingPagerAdapter(List<View> views) {
            this.views = views;
        }

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            View view = views.get(position);
            container.addView(view);
            return view;
        }

        @Override
        public int getCount() {
            return views.size();
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return view == object;
        }

        @Override
        public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
            container.removeView((View) object);
        }
    }
}
