package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

public class Task_AnticipationActivity extends AllBaseActivity {

    public static final String EXTRA_MODE = "EXTRA_MODE";
    public static final String MODE_STARTUP = "STARTUP";
    public static final String MODE_VEHICLE = "VEHICLE";

    public static final String EXTRA_REG_NO = "EXTRA_REG_NO";

    private String mode = MODE_STARTUP;
    private String regNo = "";

    // Container & Indicators
    private View cardAnticipation;
    private View viewOnlineDot;
    private TextView tvServerTitle;
    private TextView tvVehicleRegBadge;

    // Animation & Progress
    private LottieAnimationView lottieCrashTow;
    private TextView tvProgressPercent;
    private ProgressBar progressBarAnticipation;

    // Status & Milestones
    private TextView tvSyncStatus, tvSyncSubstatus;
    private TextView pillStep0, pillStep50, pillStep100;
    private RelativeLayout nativeAdContainer;

    // Animators
    private ValueAnimator progressAnimator;
    private ObjectAnimator onlineDotAnim;

    private boolean isNavigated = false;
    private int lastPhase = -1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.task_activity_anticipation);

        if (getIntent() != null) {
            String intentMode = getIntent().getStringExtra(EXTRA_MODE);
            if (intentMode != null && !intentMode.trim().isEmpty()) {
                this.mode = intentMode;
            }
            this.regNo = getIntent().getStringExtra(EXTRA_REG_NO);
        }

        initViews();
        setupModeDetails();
        startOnlineDotAnimation();
        loadNativeAd();

        if (lottieCrashTow != null) {
            if (lottieCrashTow.getComposition() != null) {
                lottieCrashTow.setProgress(0f);
                startProgressTimerLoader();
            } else {
                lottieCrashTow.addLottieOnCompositionLoadedListener(composition -> {
                    lottieCrashTow.setProgress(0f);
                    if (progressAnimator == null || !progressAnimator.isStarted()) {
                        startProgressTimerLoader();
                    }
                });
                // Fallback timer in case listener callback is delayed on slower devices
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (!isFinishing() && !isDestroyed() && (progressAnimator == null || !progressAnimator.isStarted())) {
                        startProgressTimerLoader();
                    }
                }, 800);
            }
        } else {
            startProgressTimerLoader();
        }
    }

    private void initViews() {
        cardAnticipation = findViewById(R.id.card_anticipation);
        viewOnlineDot = findViewById(R.id.view_online_dot);
        tvServerTitle = findViewById(R.id.tv_server_title);
        tvVehicleRegBadge = findViewById(R.id.tv_vehicle_reg_badge);

        lottieCrashTow = findViewById(R.id.lottie_crash_tow);
        tvProgressPercent = findViewById(R.id.tv_progress_percent);
        progressBarAnticipation = findViewById(R.id.progress_bar_anticipation);

        tvSyncStatus = findViewById(R.id.tv_sync_status);
        tvSyncSubstatus = findViewById(R.id.tv_sync_substatus);
        pillStep0 = findViewById(R.id.pill_step_0);
        pillStep50 = findViewById(R.id.pill_step_50);
        pillStep100 = findViewById(R.id.pill_step_100);
        nativeAdContainer = findViewById(R.id.native_ad_container);

        // Entrance card animation
        if (cardAnticipation != null) {
            cardAnticipation.setAlpha(0f);
            cardAnticipation.setTranslationY(40f);
            cardAnticipation.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(450)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    private void setupModeDetails() {
        if (MODE_VEHICLE.equalsIgnoreCase(mode) && regNo != null && !regNo.trim().isEmpty()) {
            if (tvVehicleRegBadge != null) {
                tvVehicleRegBadge.setVisibility(View.VISIBLE);
                tvVehicleRegBadge.setText("Vehicle No: " + regNo.toUpperCase().trim());
            }
            if (tvSyncStatus != null) {
                tvSyncStatus.setText("Scanning RTO Database...");
            }
            if (tvSyncSubstatus != null) {
                tvSyncSubstatus.setText("Checking Parivahan vehicle records for " + regNo.toUpperCase().trim() + "...");
            }
        } else {
            if (tvVehicleRegBadge != null) {
                tvVehicleRegBadge.setVisibility(View.GONE);
            }
        }
    }

    private void startOnlineDotAnimation() {
        if (viewOnlineDot == null) return;
        onlineDotAnim = ObjectAnimator.ofFloat(viewOnlineDot, "alpha", 1f, 0.25f, 1f);
        onlineDotAnim.setDuration(800);
        onlineDotAnim.setRepeatCount(ValueAnimator.INFINITE);
        onlineDotAnim.setRepeatMode(ValueAnimator.RESTART);
        onlineDotAnim.start();
    }

    private void loadNativeAd() {
        if (nativeAdContainer != null) {
            Task_PreferenceClass pref = new Task_PreferenceClass(this);
            if (pref.getInt("NativeAdShow", 1) == 1) {
                Task_NativeAdUtil.loadNativeAd(nativeAdContainer, this);
            } else {
                nativeAdContainer.setVisibility(View.GONE);
            }
        }
    }

    private void startProgressTimerLoader() {
        updateProgress(0, 0f);

        // 5300ms smoothly drives the Lottie animation and progress bar from 0.0f to 1.0f in exact lockstep
        progressAnimator = ValueAnimator.ofFloat(0f, 1f);
        progressAnimator.setDuration(5300);
        progressAnimator.setInterpolator(new LinearInterpolator());

        progressAnimator.addUpdateListener(animation -> {
            if (isFinishing() || isDestroyed()) return;
            float frac = (float) animation.getAnimatedValue();
            int progress = Math.min(100, Math.round(frac * 100));
            updateProgress(progress, frac);
        });

        progressAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (isFinishing() || isDestroyed() || isNavigated) return;
                completeAndNavigate();
            }
        });

        progressAnimator.start();
    }

    private void updateProgress(int progress, float frac) {
        if (tvProgressPercent != null) {
            tvProgressPercent.setText(progress + "%");
        }
        if (progressBarAnticipation != null) {
            progressBarAnticipation.setProgress(progress);
        }
        if (lottieCrashTow != null) {
            lottieCrashTow.setProgress(frac);
        }

        // Milestone Pills Updating
        if (progress >= 50) {
            if (pillStep50 != null) {
                pillStep50.setBackgroundResource(R.drawable.bg_milestone_active);
                pillStep50.setTextColor(Color.parseColor("#0284C7")); // Active Cyan/Blue
                pillStep50.setText("● 50% Tow Van 🚜💨");
            }
        }

        if (progress >= 95) {
            if (pillStep100 != null) {
                pillStep100.setBackgroundResource(R.drawable.bg_milestone_active);
                pillStep100.setTextColor(Color.parseColor("#16A34A")); // Vibrant Emerald Green
                pillStep100.setText("● 100% Passed! 🎉");
            }
        }

        updateStatusByProgress(progress);
    }

    private void updateStatusByProgress(int progress) {
        int currentPhase;

        if (progress < 25) {
            currentPhase = 0;
        } else if (progress < 50) {
            currentPhase = 1;
        } else if (progress < 75) {
            currentPhase = 2;
        } else if (progress < 95) {
            currentPhase = 3;
        } else {
            currentPhase = 4;
        }

        if (currentPhase != lastPhase) {
            lastPhase = currentPhase;
            String headerBadge;
            String title;
            String subtitle;
            int dotColor;

            if (MODE_VEHICLE.equalsIgnoreCase(mode)) {
                switch (currentPhase) {
                    case 0:
                        headerBadge = "🔍 LOCATING VEHICLE RECORD";
                        title = "Locating Vehicle Records...";
                        subtitle = "Connecting to national Parivahan registry...";
                        dotColor = Color.parseColor("#F59E0B");
                        break;
                    case 1:
                        headerBadge = "📋 FETCHING SPECIFICATIONS";
                        title = "Fetching Registration Details...";
                        subtitle = "Retrieving vehicle maker, model & fuel type...";
                        dotColor = Color.parseColor("#EF4444");
                        break;
                    case 2:
                        headerBadge = "🚜 VERIFYING FITNESS & PUC";
                        title = "Verifying Insurance & PUC...";
                        subtitle = "Validating emission standards & road safety status...";
                        dotColor = Color.parseColor("#0EA5E9");
                        break;
                    case 3:
                        headerBadge = "⚡ COMPILING FINAL REPORT";
                        title = "Compiling Vehicle Report...";
                        subtitle = "Finalizing vehicle specifications & challan history...";
                        dotColor = Color.parseColor("#10B981");
                        break;
                    default:
                        headerBadge = "✅ VEHICLE DATA READY";
                        title = "100% Complete! Opening Details...";
                        subtitle = "Vehicle record retrieved successfully!";
                        dotColor = Color.parseColor("#10B981");
                        break;
                }
            } else {
                switch (currentPhase) {
                    case 0:
                        headerBadge = "🚗 DRIVING TEST MANEUVER";
                        title = "Examiner: 'Parallel park here!' 🚗👀";
                        subtitle = "Candidate sweating... attempting reverse parking...";
                        dotColor = Color.parseColor("#F59E0B");
                        break;
                    case 1:
                        headerBadge = "💥 DRIVING TEST ACCIDENT";
                        title = "Oops! Hit the barrier at 60 km/h! 💥😱";
                        subtitle = "Bumper flying! Calling 24/7 RTO Towing Van... 🚨";
                        dotColor = Color.parseColor("#EF4444");
                        break;
                    case 2:
                        headerBadge = "🚜 RTO TOW VAN TO THE RESCUE";
                        title = "Tow Van Arrived! Hooking Up Car... 🚜💨";
                        subtitle = "Lowering towing crane & fastening steel recovery cables...";
                        dotColor = Color.parseColor("#0EA5E9");
                        break;
                    case 3:
                        headerBadge = "⚡ TOWED TO RTO SERVICE STATION";
                        title = "Towed to Safety! Syncing Database... 📋✨";
                        subtitle = "Examiner gave 2nd chance! Preloading 2026 RTO exam bank...";
                        dotColor = Color.parseColor("#10B981");
                        break;
                    default:
                        headerBadge = "🎉 TEST PASSED & READY";
                        title = "Driving Test Cleared! Fasten Seatbelts! 🎉🚀";
                        subtitle = "Welcome to official RTO Vehicle & License Guide!";
                        dotColor = Color.parseColor("#10B981");
                        break;
                }
            }

            if (tvServerTitle != null) {
                tvServerTitle.setText(headerBadge);
            }
            if (viewOnlineDot != null) {
                viewOnlineDot.setBackgroundTintList(ColorStateList.valueOf(dotColor));
            }

            animateTextChange(tvSyncStatus, title);
            animateTextChange(tvSyncSubstatus, subtitle);
        }
    }

    private void animateTextChange(final TextView textView, final String newText) {
        if (textView == null) return;
        textView.animate()
                .alpha(0f)
                .setDuration(120)
                .withEndAction(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        textView.setText(newText);
                        textView.animate().alpha(1f).setDuration(160).start();
                    }
                })
                .start();
    }

    private void completeAndNavigate() {
        if (isNavigated) return;
        isNavigated = true;

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;



            Task_PreferenceClass pref = new Task_PreferenceClass(Task_AnticipationActivity.this);
            Intent intent;
            // Onboarding is strictly ONE TIME ONLY upon initial install
            if (pref.isFirstTimeLaunch()) {
                pref.setFirstTimeLaunch(false);
                intent = new Intent(Task_AnticipationActivity.this, Task_OnboardingActivity.class);
            } else {
                intent = new Intent(Task_AnticipationActivity.this, Task_StartActivity.class);
            }
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 250);
    }

    @Override
    public void onBackPressed() {
        if (isNavigated) {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (progressAnimator != null) {
            progressAnimator.cancel();
            progressAnimator.removeAllUpdateListeners();
        }
        if (onlineDotAnim != null) {
            onlineDotAnim.cancel();
        }
        if (lottieCrashTow != null) {
            lottieCrashTow.cancelAnimation();
        }
    }
}
