package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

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

    private static final float SPEEDO_MAX_FRACTION = 0.66f;

    private String mode = MODE_STARTUP;
    private String regNo = "";

    // Container & Indicators
    private View cardAnticipation;
    private View viewOnlineDot;
    private TextView tvServerTitle;
    private TextView tvVehicleRegBadge;

    // Cockpit Stage Views
    private LottieAnimationView lottieSpeedometer;
    private LottieAnimationView lottieStageCar;
    private TextView tvSpeedReadout;
    private View dotSigRed, dotSigAmber, dotSigGreen;
    private View viewStageRadar;
    private View viewLaserScanner;
    private View viewSpeedTrail;
    private View viewRoadDash1, viewRoadDash2;
    private View rlAsphaltStrip;

    // Progress & Milestones
    private TextView tvProgressPercent;
    private ProgressBar progressBarAnticipation;
    private TextView tvSyncStatus, tvSyncSubstatus;
    private TextView pillStep0, pillStep50, pillStep100;
    private RelativeLayout nativeAdContainer;

    // Animators
    private ValueAnimator progressAnimator;
    private ObjectAnimator onlineDotAnim;
    private AnimatorSet radarPulseSet;
    private ObjectAnimator laserScanAnim;
    private ObjectAnimator trailPulseAnim;
    private ValueAnimator roadScrollAnim;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private boolean isNavigated = false;
    private int lastPhase = -1;
    private int lastSignalState = -1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawableResource(R.color.theme_bg);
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
        startCockpitAnimations();
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FuelRateHelper.prefetchPinnedCities(this);
        loadNativeAd();

        if (lottieSpeedometer != null) {
            if (lottieSpeedometer.getComposition() != null) {
                lottieSpeedometer.setProgress(0f);
                startProgressTimerLoader();
            } else {
                lottieSpeedometer.addLottieOnCompositionLoadedListener(composition -> {
                    lottieSpeedometer.setProgress(0f);
                    if (progressAnimator == null || !progressAnimator.isStarted()) {
                        startProgressTimerLoader();
                    }
                });
                // Fallback timer in case listener callback is delayed on slower devices
                mainHandler.postDelayed(() -> {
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

        lottieSpeedometer = findViewById(R.id.lottie_speedometer);
        lottieStageCar = findViewById(R.id.lottie_stage_car);
        tvSpeedReadout = findViewById(R.id.tv_speed_readout);
        dotSigRed = findViewById(R.id.dot_sig_red);
        dotSigAmber = findViewById(R.id.dot_sig_amber);
        dotSigGreen = findViewById(R.id.dot_sig_green);
        viewStageRadar = findViewById(R.id.view_stage_radar);
        viewLaserScanner = findViewById(R.id.view_laser_scanner);
        viewSpeedTrail = findViewById(R.id.view_speed_trail);
        viewRoadDash1 = findViewById(R.id.view_road_dash_1);
        viewRoadDash2 = findViewById(R.id.view_road_dash_2);
        rlAsphaltStrip = findViewById(R.id.rl_asphalt_strip);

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

    private void startCockpitAnimations() {
        if (viewStageRadar != null) {
            ObjectAnimator sx = ObjectAnimator.ofFloat(viewStageRadar, "scaleX", 0.78f, 1.32f);
            ObjectAnimator sy = ObjectAnimator.ofFloat(viewStageRadar, "scaleY", 0.78f, 1.32f);
            ObjectAnimator alpha = ObjectAnimator.ofFloat(viewStageRadar, "alpha", 0.75f, 0.0f);
            for (ObjectAnimator a : new ObjectAnimator[]{sx, sy, alpha}) {
                a.setDuration(1500);
                a.setRepeatCount(ValueAnimator.INFINITE);
                a.setRepeatMode(ValueAnimator.RESTART);
                a.setInterpolator(new DecelerateInterpolator());
            }
            radarPulseSet = new AnimatorSet();
            radarPulseSet.playTogether(sx, sy, alpha);
            radarPulseSet.start();
        }

        if (viewLaserScanner != null) {
            laserScanAnim = ObjectAnimator.ofFloat(viewLaserScanner, "translationY", 0f, 54f, 0f);
            laserScanAnim.setDuration(1350);
            laserScanAnim.setRepeatCount(ValueAnimator.INFINITE);
            laserScanAnim.setRepeatMode(ValueAnimator.RESTART);
            laserScanAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            laserScanAnim.start();
        }

        if (viewSpeedTrail != null) {
            trailPulseAnim = ObjectAnimator.ofFloat(viewSpeedTrail, "scaleX", 0.92f, 1.06f, 0.92f);
            trailPulseAnim.setDuration(750);
            trailPulseAnim.setRepeatCount(ValueAnimator.INFINITE);
            trailPulseAnim.setRepeatMode(ValueAnimator.RESTART);
            trailPulseAnim.start();
        }

        if (rlAsphaltStrip != null && viewRoadDash1 != null && viewRoadDash2 != null) {
            rlAsphaltStrip.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                int width = rlAsphaltStrip.getWidth();
                if (width <= 0) return;
                viewRoadDash2.setTranslationX(width);
                roadScrollAnim = ValueAnimator.ofFloat(0f, -width);
                roadScrollAnim.setDuration(900);
                roadScrollAnim.setRepeatCount(ValueAnimator.INFINITE);
                roadScrollAnim.setRepeatMode(ValueAnimator.RESTART);
                roadScrollAnim.setInterpolator(new LinearInterpolator());
                roadScrollAnim.addUpdateListener(anim -> {
                    float x = (float) anim.getAnimatedValue();
                    viewRoadDash1.setTranslationX(x);
                    viewRoadDash2.setTranslationX(x + width);
                });
                roadScrollAnim.start();
            });
        }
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

        // 5300ms smoothly drives the Speedometer Lottie and progress bar from 0% to 100%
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
        if (lottieSpeedometer != null) {
            lottieSpeedometer.setProgress(Math.min(SPEEDO_MAX_FRACTION, frac * SPEEDO_MAX_FRACTION));
        }
        if (lottieStageCar != null) {
            lottieStageCar.setSpeed(1.1f + frac * 0.9f);
        }
        if (tvSpeedReadout != null) {
            int speedKmh = Math.round(frac * 120f);
            tvSpeedReadout.setText("⚡ " + speedKmh + " km/h");
        }

        updateTrafficSignal(progress);

        // Milestone Pills Updating
        if (progress >= 50 && pillStep50 != null) {
            pillStep50.setBackgroundResource(R.drawable.bg_milestone_active);
            pillStep50.setTextColor(Color.parseColor("#0284C7"));
            pillStep50.setText("● 50% Synced ⚡");
        }

        if (progress >= 95 && pillStep100 != null) {
            pillStep100.setBackgroundResource(R.drawable.bg_milestone_active);
            pillStep100.setTextColor(Color.parseColor("#16A34A"));
            pillStep100.setText("● 100% Ready! 🏁");
        }

        updateStatusByProgress(progress);
    }

    private void updateTrafficSignal(int progress) {
        int state = progress < 40 ? 0 : (progress < 80 ? 1 : 2);
        if (state == lastSignalState) return;
        lastSignalState = state;

        setSignalLight(dotSigRed, state == 0);
        setSignalLight(dotSigAmber, state == 1);
        setSignalLight(dotSigGreen, state == 2);
    }

    private void setSignalLight(View light, boolean active) {
        if (light == null) return;
        light.animate()
                .alpha(active ? 1.0f : 0.25f)
                .scaleX(active ? 1.25f : 0.95f)
                .scaleY(active ? 1.25f : 0.95f)
                .setDuration(200)
                .start();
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
                        dotColor = Color.parseColor("#2563EB");
                        break;
                    case 2:
                        headerBadge = "🛡️ VERIFYING FITNESS & PUC";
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
                        headerBadge = "🚗 INITIALIZING RTO ENGINE";
                        title = "Warming Up RTO Dashboard...";
                        subtitle = "Connecting to live fuel, road signs & exam modules...";
                        dotColor = Color.parseColor("#F59E0B");
                        break;
                    case 1:
                        headerBadge = "📡 SCANNING RTO SYSTEM";
                        title = "Scanning Vehicle & RTO Guides...";
                        subtitle = "Preparing all-India RTO codes, rules & forms...";
                        dotColor = Color.parseColor("#2563EB");
                        break;
                    case 2:
                        headerBadge = "🚦 SYNCING ROAD SIGNS & RULES";
                        title = "Cruising Through Traffic Signs...";
                        subtitle = "Syncing 100+ road signs & safety guidelines...";
                        dotColor = Color.parseColor("#0EA5E9");
                        break;
                    case 3:
                        headerBadge = "⚡ LOADING 2026 EXAM BANK";
                        title = "Calibrating Mock Exam Engine...";
                        subtitle = "Loading timed practice questions & readiness meter...";
                        dotColor = Color.parseColor("#10B981");
                        break;
                    default:
                        headerBadge = "🏁 GREEN SIGNAL • ALL READY!";
                        title = "Green Light! Ready to Explore! 🎉";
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

        mainHandler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            Intent intent = new Intent(Task_AnticipationActivity.this, Task_StartActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.task_fade_in, R.anim.task_stay_still);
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
        mainHandler.removeCallbacksAndMessages(null);
        if (progressAnimator != null) {
            progressAnimator.cancel();
            progressAnimator.removeAllUpdateListeners();
        }
        if (onlineDotAnim != null) {
            onlineDotAnim.cancel();
        }
        if (radarPulseSet != null) {
            radarPulseSet.cancel();
        }
        if (laserScanAnim != null) {
            laserScanAnim.cancel();
        }
        if (trailPulseAnim != null) {
            trailPulseAnim.cancel();
        }
        if (roadScrollAnim != null) {
            roadScrollAnim.cancel();
            roadScrollAnim.removeAllUpdateListeners();
        }
        if (lottieSpeedometer != null) {
            lottieSpeedometer.cancelAnimation();
        }
        if (lottieStageCar != null) {
            lottieStageCar.cancelAnimation();
        }
    }
}
