package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.util.Log;
import android.graphics.Color;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.content.res.ColorStateList;
import android.widget.ProgressBar;
import android.widget.LinearLayout;
import androidx.core.content.ContextCompat;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.animation.ValueAnimator;
import android.animation.ObjectAnimator;

import androidx.appcompat.app.AppCompatActivity;

import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_LoadAds;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RewardVideoManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.GlobalTracker;
import com.vehicle.information.trending.rtoexam.rto.Task_service.Task_FcmMessagingService;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FcmBackendManager;

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_SpecialModulesLimitManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_TrafficSignsLimitManager;

import java.util.concurrent.TimeUnit;

public class Task_MainActivity extends AllBaseActivity {
    private static final String TAG = "Task_MainActivity";

    private Task_PreferenceClass taskPreferenceClass;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.task_activity_main);

        taskPreferenceClass = new Task_PreferenceClass(this);

        RelativeLayout native_banner_ad_container = findViewById(R.id.native_banner_ad_container);
        RelativeLayout native_banner_ad_container2 = findViewById(R.id.native_banner_ad_container2);
        RelativeLayout rl_ad = findViewById(R.id.rl_ad);
        View adsView = findViewById(R.id.ads);
        View adsView2 = findViewById(R.id.ads2);
        View rlBottom = findViewById(R.id.rlBottom);

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        boolean isNativeEnabled = rc.isNativeAdEnabled(this) && taskPreferenceClass.getInt("NativeAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(this);
        boolean isBannerEnabled = rc.isBannerAdEnabled(this) && taskPreferenceClass.getInt("BannerAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(this);
        Log.e("FIREBASE_ADS", "📱 [MAIN_SCREEN_AD] NativeAdShow enabled: " + isNativeEnabled + ", BannerAdShow enabled: " + isBannerEnabled);

        if (isNativeEnabled) {
            // Google AdMob Policy Compliant Native Ad Mode:
            // 1. Show Native Ad in-feed between hero cards with distinct card border and "AD" badge
            // 2. Hide sticky bottom banner to comply with Google Ad Density Policy (<30%) and avoid accidental click hazards
            if (rlBottom != null) rlBottom.setVisibility(View.GONE);
            if (adsView != null) adsView.setVisibility(View.VISIBLE);
            if (native_banner_ad_container != null) {
                native_banner_ad_container.setVisibility(View.VISIBLE);
                Task_NativeAdUtil.loadNativeAd(native_banner_ad_container, this);
            }
            if (adsView2 != null) adsView2.setVisibility(View.VISIBLE);
            if (native_banner_ad_container2 != null) {
                native_banner_ad_container2.setVisibility(View.VISIBLE);
                final boolean[] isSecondAdRequested = {false};
                native_banner_ad_container2.getViewTreeObserver().addOnScrollChangedListener(() -> {
                    if (isSecondAdRequested[0] || isFinishing() || isDestroyed()) return;
                    android.graphics.Rect scrollBounds = new android.graphics.Rect();
                    if (native_banner_ad_container2.getGlobalVisibleRect(scrollBounds)) {
                        isSecondAdRequested[0] = true;
                        Log.d("FIREBASE_ADS", "📱 [NATIVE_LAZY_LOAD] User scrolled to bottom native ad -> Loading now for high show-rate");
                        Task_NativeAdUtil.loadNativeAd(native_banner_ad_container2, Task_MainActivity.this);
                    }
                });
            }
        } else if (isBannerEnabled) {
            // Fallback: Standard Bottom Banner when Native Ad is disabled or offline
            if (adsView != null) adsView.setVisibility(View.GONE);
            if (adsView2 != null) adsView2.setVisibility(View.GONE);
            if (native_banner_ad_container != null) native_banner_ad_container.setVisibility(View.GONE);
            if (native_banner_ad_container2 != null) native_banner_ad_container2.setVisibility(View.GONE);
            if (rlBottom != null) rlBottom.setVisibility(View.VISIBLE);
            if (rl_ad != null) {
                Task_LoadAds.loadAdmobBannerAd(this, rl_ad);
            }
        } else {
            // Both Native and Banner disabled
            if (adsView != null) adsView.setVisibility(View.GONE);
            if (adsView2 != null) adsView2.setVisibility(View.GONE);
            if (native_banner_ad_container != null) native_banner_ad_container.setVisibility(View.GONE);
            if (native_banner_ad_container2 != null) native_banner_ad_container2.setVisibility(View.GONE);
            if (rlBottom != null) rlBottom.setVisibility(View.GONE);
            if (rl_ad != null) rl_ad.setVisibility(View.GONE);
        }



        View ivBack = findViewById(R.id.iv_back);
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> onBackPressed());
        }

        View contentContainer = findViewById(R.id.rl_main);
        if (contentContainer != null) {
            Task_AnimationHelper.animateSlideUpEntrance(contentContainer, 50f, 400, 50);
        }

        // 1. RTO Office
        View cardOffice = findViewById(R.id.card_rto_office);
        if (cardOffice != null) {
            Task_AnimationHelper.applyTouchFeedback(cardOffice);
            cardOffice.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardOffice);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("rto_office", "main_dashboard");
                MyApplication.showInterstitialAd(Task_MainActivity.this, () ->
                        Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_OficeActivity.class))
                );
            });
        }

        // 2. Symbols / Traffic Signs (24-Hour Rewarded Ad Lock Gate)
        View cardSymbols = findViewById(R.id.card_rto_symbols);
        if (cardSymbols != null) {
            Task_AnimationHelper.applyTouchFeedback(cardSymbols);
            cardSymbols.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardSymbols);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("traffic_signs", "main_dashboard");
                if (Task_TrafficSignsLimitManager.isUnlocked(Task_MainActivity.this)) {
                    MyApplication.showInterstitialAd(Task_MainActivity.this, () -> {
                        Intent intent = new Intent(Task_MainActivity.this, Task_LanguageSelectActivity.class);
                        intent.putExtra("from", "from_symbol");
                        Task_MainActivity.this.startActivity(intent);
                    });
                } else {
                    Task_TrafficSignsLimitManager.showUnlockDialog(Task_MainActivity.this, "english", () -> {
                        updateTrafficSignsBadge();
                        Intent intent = new Intent(Task_MainActivity.this, Task_LanguageSelectActivity.class);
                        intent.putExtra("from", "from_symbol");
                        Task_MainActivity.this.startActivity(intent);
                    });
                }
            });
        }

        // Hero: RTO Exam Readiness Meter (Mock Test Based)
        View cardReadiness = findViewById(R.id.card_exam_readiness);
        if (cardReadiness != null) {
            Task_AnimationHelper.applyTouchFeedback(cardReadiness);
            cardReadiness.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardReadiness);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("exam_readiness_meter", "main_dashboard");
                MyApplication.showInterstitialAd(Task_MainActivity.this, this::Next_LanguageSelectActivity2);
            });
        }

        // 3. Preparation & Practice Hub (Consolidated Learning Portal)
        View cardPrepHub = findViewById(R.id.card_rto_prep_hub);
        if (cardPrepHub != null) {
            Task_AnimationHelper.applyTouchFeedback(cardPrepHub);
            cardPrepHub.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardPrepHub);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("prep_hub", "main_dashboard");
                MyApplication.showInterstitialAd(Task_MainActivity.this, () -> {
                    Intent intent = new Intent(Task_MainActivity.this, Task_PreparationHubActivity.class);
                    Task_MainActivity.this.startActivity(intent);
                });
            });
        }

        // 4. RTO Mock Exam
        View cardExam = findViewById(R.id.card_rto_exam);
        if (cardExam != null) {
            Task_AnimationHelper.applyTouchFeedback(cardExam);
            cardExam.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardExam);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("mock_exam", "main_dashboard");
                MyApplication.showInterstitialAd(Task_MainActivity.this, this::Next_LanguageSelectActivity2);
            });
        }

        // 5. RTO Rules & Forms
        View cardRules = findViewById(R.id.card_rules_rto);
        if (cardRules != null) {
            Task_AnimationHelper.applyTouchFeedback(cardRules);
            cardRules.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardRules);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("traffic_rules", "main_dashboard");
                MyApplication.showInterstitialAd(Task_MainActivity.this, this::Next_RulesActivity);
            });
        }



        // Special Modules 24h Unlock Banner Bar
        View cardSpecialBanner = findViewById(R.id.card_special_banner);
        if (cardSpecialBanner != null) {
            Task_AnimationHelper.applyTouchFeedback(cardSpecialBanner);
            cardSpecialBanner.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardSpecialBanner);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("special_modules_banner", "main_dashboard");
                if (Task_SpecialModulesLimitManager.isUnlocked(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_ALL_SPECIAL)) {
                    android.widget.Toast.makeText(Task_MainActivity.this, "✓ All special modules are unlocked!", android.widget.Toast.LENGTH_SHORT).show();
                } else {
                    Task_SpecialModulesLimitManager.showUnlockDialog(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_ALL_SPECIAL, "english", () -> {
                        updateSpecialModulesBadges();
                    });
                }
            });
        }

        // 7. Vehicle Loan & EMI Calculator (Special Module)
        View cardLoanEmi = findViewById(R.id.card_loan_emi);
        if (cardLoanEmi != null) {
            Task_AnimationHelper.applyTouchFeedback(cardLoanEmi);
            cardLoanEmi.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardLoanEmi);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("loan_emi", "main_dashboard");
                if (Task_SpecialModulesLimitManager.isUnlocked(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_LOAN_EMI)) {
                    MyApplication.showInterstitialAd(Task_MainActivity.this, () ->
                            Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_LoanEmiActivity.class))
                    );
                } else {
                    Task_SpecialModulesLimitManager.showUnlockDialog(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_LOAN_EMI, "english", () -> {
                        updateSpecialModulesBadges();
                        Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_LoanEmiActivity.class));
                    });
                }
            });
        }

        // 8. Mileage & Trip Cost Calculator (Special Module)
        View cardMileage = findViewById(R.id.card_mileage_calc);
        if (cardMileage != null) {
            Task_AnimationHelper.applyTouchFeedback(cardMileage);
            cardMileage.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardMileage);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("mileage_calc", "main_dashboard");
                if (Task_SpecialModulesLimitManager.isUnlocked(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_MILEAGE)) {
                    MyApplication.showInterstitialAd(Task_MainActivity.this, () ->
                            Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_MileageCalculatorActivity.class))
                    );
                } else {
                    Task_SpecialModulesLimitManager.showUnlockDialog(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_MILEAGE, "english", () -> {
                        updateSpecialModulesBadges();
                        Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_MileageCalculatorActivity.class));
                    });
                }
            });
        }

        // 9. Resale Value Estimator (Special Module)
        View cardResale = findViewById(R.id.card_resale_calc);
        if (cardResale != null) {
            Task_AnimationHelper.applyTouchFeedback(cardResale);
            cardResale.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardResale);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("resale_calc", "main_dashboard");
                if (Task_SpecialModulesLimitManager.isUnlocked(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_RESALE)) {
                    MyApplication.showInterstitialAd(Task_MainActivity.this, () ->
                            Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_ResaleEstimatorActivity.class))
                    );
                } else {
                    Task_SpecialModulesLimitManager.showUnlockDialog(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_RESALE, "english", () -> {
                        updateSpecialModulesBadges();
                        Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_ResaleEstimatorActivity.class));
                    });
                }
            });
        }

        // 10. RTO Forms Hub (Special Module)
        View cardFormsHub = findViewById(R.id.card_forms_hub);
        if (cardFormsHub != null) {
            Task_AnimationHelper.applyTouchFeedback(cardFormsHub);
            cardFormsHub.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardFormsHub);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("forms_hub", "main_dashboard");
                if (Task_SpecialModulesLimitManager.isUnlocked(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_FORMS_HUB)) {
                    MyApplication.showInterstitialAd(Task_MainActivity.this, () ->
                            Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_FormsHubActivity.class))
                    );
                } else {
                    Task_SpecialModulesLimitManager.showUnlockDialog(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_FORMS_HUB, "english", () -> {
                        updateSpecialModulesBadges();
                        Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_FormsHubActivity.class));
                    });
                }
            });
        }

        // 11. PUC & Insurance Expiry Reminder (Special Module - Document Vault)
        View cardExpiry = findViewById(R.id.card_expiry_reminder);
        if (cardExpiry != null) {
            Task_AnimationHelper.applyTouchFeedback(cardExpiry);
            cardExpiry.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardExpiry);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("expiry_reminder", "main_dashboard");
                if (Task_SpecialModulesLimitManager.isUnlocked(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_EXPIRY_REMINDER)) {
                    MyApplication.showInterstitialAd(Task_MainActivity.this, () ->
                            Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_ExpiryReminderActivity.class))
                    );
                } else {
                    Task_SpecialModulesLimitManager.showUnlockDialog(Task_MainActivity.this, Task_SpecialModulesLimitManager.KEY_EXPIRY_REMINDER, "english", () -> {
                        updateSpecialModulesBadges();
                        Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_ExpiryReminderActivity.class));
                    });
                }
            });
        }

        // Header Notification Bell Icon
        View ivNotification = findViewById(R.id.fl_notification_main != 0 ? R.id.fl_notification_main : R.id.iv_notification);
        if (ivNotification != null) {
            Task_AnimationHelper.applyTouchFeedback(ivNotification);
            ivNotification.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(ivNotification);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("notification_bell", "main_dashboard");
                MyApplication.showInterstitialAd(Task_MainActivity.this, () ->
                        Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_NotificationActivity.class))
                );
            });
        }
        updateTrafficSignsBadge();
        updateSpecialModulesBadges();
        updateExamReadinessCard();

        // Request runtime Notification permission for Android 13+ (API 33+)
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
        // Handle direct deep-linking when opened from a notification
        handleNotificationIntent(getIntent());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateNotificationBadge();
        updateTrafficSignsBadge();
        updateSpecialModulesBadges();
        updateExamReadinessCard();
    }

    private void updateExamReadinessCard() {
        MaterialCardView cardReadiness = findViewById(R.id.card_exam_readiness);
        if (cardReadiness == null) return;

        TextView tvBadge = findViewById(R.id.tv_readiness_badge);
        TextView tvAttempts = findViewById(R.id.tv_readiness_attempts);
        TextView tvPercentNum = findViewById(R.id.tv_readiness_percent_num);
        TextView tvPercentLabel = findViewById(R.id.tv_readiness_percent_label);
        TextView tvHeadline = findViewById(R.id.tv_readiness_headline);
        TextView tvSubtext = findViewById(R.id.tv_readiness_subtext);
        ProgressBar pbBar = findViewById(R.id.pb_readiness_bar);
        TextView tvTip = findViewById(R.id.tv_readiness_tip);
        LinearLayout llBg = findViewById(R.id.ll_readiness_bg);
        CircularProgressIndicator cpiRing = findViewById(R.id.cpi_readiness_ring);

        // Always keep the card background clean white to look ultra-professional
        cardReadiness.setCardBackgroundColor(Color.WHITE);
        if (llBg != null) llBg.setBackgroundColor(Color.WHITE);

        Task_PreferenceClass pref = new Task_PreferenceClass(this);
        int testsTaken = pref.getInt("total_mock_tests_taken", 0);
        int lastScore = pref.getInt("latest_mock_score", 0);
        int lastTotal = pref.getInt("latest_mock_total", 15);
        int percentage = pref.getInt("latest_mock_percentage", 0);

        if (testsTaken == 0) {
            // State 1: No Mock Test Taken Yet
            cardReadiness.setStrokeColor(Color.parseColor("#CBD5E1"));
            if (tvBadge != null) {
                tvBadge.setText("🎯 RTO READINESS METER");
                tvBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EFF6FF")));
                tvBadge.setTextColor(Color.parseColor("#1E40AF"));
            }
            if (tvAttempts != null) {
                tvAttempts.setText("GET STARTED");
                tvAttempts.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F1F5F9")));
                tvAttempts.setTextColor(Color.parseColor("#64748B"));
            }
            if (cpiRing != null) {
                cpiRing.setIndicatorColor(Color.parseColor("#2563EB"));
                cpiRing.setTrackColor(Color.parseColor("#EFF6FF"));
                cpiRing.setProgressCompat(0, false);
            }
            if (tvPercentNum != null) {
                tvPercentNum.setText("--%");
                tvPercentNum.setTextColor(Color.parseColor("#64748B"));
            }
            if (tvPercentLabel != null) {
                tvPercentLabel.setText("SCORE");
            }
            if (tvHeadline != null) {
                tvHeadline.setText("RTO Pass Probability %");
            }
            if (tvSubtext != null) {
                tvSubtext.setText("Take a mock test below to see your pass probability!");
            }
            if (pbBar != null) {
                pbBar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.bg_readiness_progress_blue));
                pbBar.setProgress(0);
            }
            if (tvTip != null) {
                tvTip.setText("Passing Score: 60% (9/15) • Based on Mock Test");
            }
        } else if (percentage >= 80) {
            // State 2: Ready / Excellent (>= 80%)
            cardReadiness.setStrokeColor(Color.parseColor("#86EFAC")); // Soft green border
            if (tvBadge != null) {
                tvBadge.setText("🏆 EXAM READY");
                tvBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DCFCE7")));
                tvBadge.setTextColor(Color.parseColor("#166534"));
                triggerBadgeBounce(tvBadge);
            }
            if (tvAttempts != null) {
                tvAttempts.setText("Score: " + lastScore + "/" + lastTotal + " (Test #" + testsTaken + ")");
                tvAttempts.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DCFCE7")));
                tvAttempts.setTextColor(Color.parseColor("#15803D"));
            }
            if (cpiRing != null) {
                cpiRing.setIndicatorColor(Color.parseColor("#16A34A"));
                cpiRing.setTrackColor(Color.parseColor("#DCFCE7"));
                cpiRing.setProgressCompat(percentage, true);
            }
            if (tvPercentNum != null) {
                tvPercentNum.setTextColor(Color.parseColor("#16A34A"));
                animatePercentNumber(tvPercentNum, percentage);
            }
            if (tvPercentLabel != null) {
                tvPercentLabel.setText("EXCELLENT");
            }
            if (tvHeadline != null) {
                tvHeadline.setText("Pass Probability: " + percentage + "% 🎉");
            }
            if (tvSubtext != null) {
                tvSubtext.setText("Great job! You are well prepared to pass the RTO exam.");
            }
            if (pbBar != null) {
                pbBar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.bg_readiness_progress_green));
                animateProgressBar(pbBar, percentage);
            }
            if (tvTip != null) {
                tvTip.setText("Last Score: " + lastScore + "/" + lastTotal + " correct • Passing Score: 60%");
            }
        } else if (percentage >= 60) {
            // State 3: Passing Zone (60% - 79%)
            cardReadiness.setStrokeColor(Color.parseColor("#93C5FD")); // Soft blue border
            if (tvBadge != null) {
                tvBadge.setText("👍 PASSING ZONE");
                tvBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DBEAFE")));
                tvBadge.setTextColor(Color.parseColor("#1E40AF"));
                triggerBadgeBounce(tvBadge);
            }
            if (tvAttempts != null) {
                tvAttempts.setText("Score: " + lastScore + "/" + lastTotal + " (Test #" + testsTaken + ")");
                tvAttempts.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DBEAFE")));
                tvAttempts.setTextColor(Color.parseColor("#1D4ED8"));
            }
            if (cpiRing != null) {
                cpiRing.setIndicatorColor(Color.parseColor("#2563EB"));
                cpiRing.setTrackColor(Color.parseColor("#DBEAFE"));
                cpiRing.setProgressCompat(percentage, true);
            }
            if (tvPercentNum != null) {
                tvPercentNum.setTextColor(Color.parseColor("#2563EB"));
                animatePercentNumber(tvPercentNum, percentage);
            }
            if (tvPercentLabel != null) {
                tvPercentLabel.setText("PASSING");
            }
            if (tvHeadline != null) {
                tvHeadline.setText("Pass Probability: " + percentage + "% 👍");
            }
            if (tvSubtext != null) {
                tvSubtext.setText("You meet the passing mark. Score 80%+ for guaranteed confidence!");
            }
            if (pbBar != null) {
                pbBar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.bg_readiness_progress_blue));
                animateProgressBar(pbBar, percentage);
            }
            if (tvTip != null) {
                tvTip.setText("Target: 80%+ (Score: " + lastScore + "/" + lastTotal + ") • Passing: 60%");
            }
        } else {
            // State 4: Needs Practice (< 60%)
            cardReadiness.setStrokeColor(Color.parseColor("#FCA5A5")); // Soft subtle red border, NOT harsh pink background!
            if (tvBadge != null) {
                tvBadge.setText("⚠️ NEEDS PRACTICE");
                tvBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEE2E2")));
                tvBadge.setTextColor(Color.parseColor("#B91C1C"));
                triggerBadgeBounce(tvBadge);
            }
            if (tvAttempts != null) {
                tvAttempts.setText("Score: " + lastScore + "/" + lastTotal + " (Test #" + testsTaken + ")");
                tvAttempts.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEE2E2")));
                tvAttempts.setTextColor(Color.parseColor("#DC2626"));
            }
            if (cpiRing != null) {
                cpiRing.setIndicatorColor(Color.parseColor("#EF4444")); // Modern warm coral red ring
                cpiRing.setTrackColor(Color.parseColor("#FEE2E2"));
                cpiRing.setProgressCompat(percentage, true);
            }
            if (tvPercentNum != null) {
                tvPercentNum.setTextColor(Color.parseColor("#EF4444"));
                animatePercentNumber(tvPercentNum, percentage);
            }
            if (tvPercentLabel != null) {
                tvPercentLabel.setText("LOW");
            }
            if (tvHeadline != null) {
                tvHeadline.setText("Pass Probability: " + percentage + "%");
            }
            if (tvSubtext != null) {
                tvSubtext.setText("Passing requires at least 60% (9/15). Take more mock tests below!");
            }
            if (pbBar != null) {
                pbBar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.bg_readiness_progress_red));
                animateProgressBar(pbBar, percentage);
            }
            if (tvTip != null) {
                tvTip.setText("Need 9/15 to pass (Current: " + lastScore + "/" + lastTotal + ")");
            }
        }
    }

    private void animatePercentNumber(TextView tv, int target) {
        if (tv == null) return;
        ValueAnimator animator = ValueAnimator.ofInt(0, target);
        animator.setDuration(900);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> tv.setText(animation.getAnimatedValue() + "%"));
        animator.start();
    }

    private void animateProgressBar(ProgressBar pb, int target) {
        if (pb == null) return;
        ObjectAnimator anim = ObjectAnimator.ofInt(pb, "progress", 0, target);
        anim.setDuration(900);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.start();
    }

    private void triggerBadgeBounce(View badge) {
        if (badge == null) return;
        badge.setScaleX(0.92f);
        badge.setScaleY(0.92f);
        badge.animate().scaleX(1.0f).scaleY(1.0f).setDuration(400).setInterpolator(new OvershootInterpolator()).start();
    }

    private void updateTrafficSignsBadge() {
        TextView tvBadge = findViewById(R.id.tv_traffic_signs_badge);
        View contentView = findViewById(R.id.layout_symbols_content);
        View overlayView = findViewById(R.id.overlay_symbols_locked);

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        boolean isGateActive = rc.isRewardModuleEnabled("traffic_signs");
        boolean isUnlocked = Task_TrafficSignsLimitManager.isUnlocked(this);
        applyModuleLockVisuals(contentView, overlayView, tvBadge, isUnlocked, isUnlocked ? Task_TrafficSignsLimitManager.getRemainingMillis(this) : 0, isGateActive);
    }

    private void updateSpecialModulesBadges() {
        updateSingleModule(
                findViewById(R.id.layout_loan_emi_content),
                findViewById(R.id.overlay_loan_emi_locked),
                findViewById(R.id.tv_loan_emi_badge),
                Task_SpecialModulesLimitManager.KEY_LOAN_EMI
        );
        updateSingleModule(
                findViewById(R.id.layout_mileage_content),
                findViewById(R.id.overlay_mileage_locked),
                findViewById(R.id.tv_mileage_badge),
                Task_SpecialModulesLimitManager.KEY_MILEAGE
        );
        updateSingleModule(
                findViewById(R.id.layout_resale_content),
                findViewById(R.id.overlay_resale_locked),
                findViewById(R.id.tv_resale_badge),
                Task_SpecialModulesLimitManager.KEY_RESALE
        );
        updateSingleModule(
                findViewById(R.id.layout_forms_hub_content),
                findViewById(R.id.overlay_forms_hub_locked),
                findViewById(R.id.tv_forms_hub_badge),
                Task_SpecialModulesLimitManager.KEY_FORMS_HUB
        );
        updateSingleModule(
                findViewById(R.id.layout_expiry_content),
                findViewById(R.id.overlay_expiry_locked),
                findViewById(R.id.tv_expiry_badge),
                Task_SpecialModulesLimitManager.KEY_EXPIRY_REMINDER
        );

        View cardSpecialBanner = findViewById(R.id.card_special_banner);
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        boolean anySpecialActive = rc.isRewardModuleEnabled(Task_SpecialModulesLimitManager.KEY_LOAN_EMI) ||
                rc.isRewardModuleEnabled(Task_SpecialModulesLimitManager.KEY_MILEAGE) ||
                rc.isRewardModuleEnabled(Task_SpecialModulesLimitManager.KEY_RESALE) ||
                rc.isRewardModuleEnabled(Task_SpecialModulesLimitManager.KEY_FORMS_HUB) ||
                rc.isRewardModuleEnabled(Task_SpecialModulesLimitManager.KEY_EXPIRY_REMINDER);

        if (cardSpecialBanner != null) {
            cardSpecialBanner.setVisibility(anySpecialActive ? View.VISIBLE : View.GONE);
        }

        TextView tvBannerAction = findViewById(R.id.tv_special_banner_action);
        if (tvBannerAction != null) {
            boolean allUnlocked = Task_SpecialModulesLimitManager.isUnlocked(this, Task_SpecialModulesLimitManager.KEY_ALL_SPECIAL)
                    || (Task_SpecialModulesLimitManager.isUnlocked(this, Task_SpecialModulesLimitManager.KEY_LOAN_EMI)
                    && Task_SpecialModulesLimitManager.isUnlocked(this, Task_SpecialModulesLimitManager.KEY_MILEAGE)
                    && Task_SpecialModulesLimitManager.isUnlocked(this, Task_SpecialModulesLimitManager.KEY_RESALE)
                    && Task_SpecialModulesLimitManager.isUnlocked(this, Task_SpecialModulesLimitManager.KEY_FORMS_HUB)
                    && Task_SpecialModulesLimitManager.isUnlocked(this, Task_SpecialModulesLimitManager.KEY_EXPIRY_REMINDER));

            if (allUnlocked) {
                tvBannerAction.setBackgroundResource(R.drawable.bg_badge_signs_unlocked);
                tvBannerAction.setTextColor(Color.parseColor("#15803D"));
                tvBannerAction.setText("✓ Unlocked");
            } else {
                tvBannerAction.setBackgroundResource(R.drawable.bg_badge_signs_locked);
                tvBannerAction.setTextColor(Color.parseColor("#B45309"));
                tvBannerAction.setText("🎬 Unlock");
            }
        }
    }

    private void updateSingleModule(View contentView, View overlayView, TextView tvBadge, String moduleKey) {
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        boolean isGateActive = rc.isRewardModuleEnabled(moduleKey);
        boolean isUnlocked = Task_SpecialModulesLimitManager.isUnlocked(this, moduleKey);
        long remaining = isUnlocked ? Task_SpecialModulesLimitManager.getRemainingMillis(this, moduleKey) : 0;
        applyModuleLockVisuals(contentView, overlayView, tvBadge, isUnlocked, remaining, isGateActive);
    }

    private void applyModuleLockVisuals(View contentView, View overlayView, TextView tvBadge, boolean isUnlocked, long remainingMillis, boolean isGateActive) {
        if (!isGateActive || isUnlocked) {
            // UNLOCKED: Show real content, hide lock overlay
            if (overlayView != null) {
                overlayView.setVisibility(View.GONE);
            }
            if (contentView != null) {
                contentView.setVisibility(View.VISIBLE);
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    try {
                        contentView.setRenderEffect(null);
                    } catch (Throwable ignored) {}
                }
                contentView.setAlpha(1.0f);
            }
            if (tvBadge != null) {
                if (!isGateActive) {
                    tvBadge.setVisibility(View.GONE);
                } else {
                    tvBadge.setVisibility(View.VISIBLE);
                    tvBadge.setBackgroundResource(R.drawable.bg_badge_signs_unlocked);
                    tvBadge.setTextColor(Color.parseColor("#15803D"));
                    long hours = TimeUnit.MILLISECONDS.toHours(remainingMillis);
                    if (hours > 0) {
                        tvBadge.setText("✓ " + hours + "h left");
                    } else {
                        tvBadge.setText("✓ Unlocked");
                    }
                }
            }
        } else {
            // LOCKED: Hide original content completely with INVISIBLE to preserve exact card layout size,
            // while eliminating all messy background blur and duplicate text collisions!
            if (contentView != null) {
                contentView.setVisibility(View.INVISIBLE);
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    try {
                        contentView.setRenderEffect(null);
                    } catch (Throwable ignored) {}
                }
                contentView.setAlpha(1.0f);
            }
            if (overlayView != null) {
                overlayView.setVisibility(View.VISIBLE);
            }
            if (tvBadge != null) {
                tvBadge.setVisibility(View.VISIBLE);
                tvBadge.setBackgroundResource(R.drawable.bg_badge_signs_locked);
                tvBadge.setTextColor(Color.parseColor("#B45309"));
                tvBadge.setText("🔒 24 Hours");
            }
        }
    }

    private void updateNotificationBadge() {
        View badgeView = findViewById(R.id.view_badge_main);
        if (badgeView != null) {
            boolean hasUnread = com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NotificationStorage.hasUnreadNotifications(this);
            badgeView.setVisibility(hasUnread ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    private void Next_LanguageSelectActivity1() {
        Intent intent = new Intent(Task_MainActivity.this, Task_LanguageSelectActivity.class);
        intent.putExtra("from", "from_preparation");
        Task_MainActivity.this.startActivity(intent);
    }

    private void Next_LanguageSelectActivityPractice() {
        Intent intent = new Intent(Task_MainActivity.this, Task_LanguageSelectActivity.class);
        intent.putExtra("from", "from_practice");
        Task_MainActivity.this.startActivity(intent);
    }

    private void Next_LanguageSelectActivity2() {
        Intent intent = new Intent(Task_MainActivity.this, Task_LanguageSelectActivity.class);
        intent.putExtra("from", "from_exam");
        Task_MainActivity.this.startActivity(intent);
    }

    private void Next_RulesActivity() {
        Intent intent = new Intent(Task_MainActivity.this, Task_RulesActivity.class);
        intent.putExtra("from", "from_exam");
        Task_MainActivity.this.startActivity(intent);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleNotificationIntent(intent);
        updateExamReadinessCard();
    }

    private void handleNotificationIntent(Intent intent) {
        if (intent == null) return;

        // 1. Click Telemetry: If EXTRA_CAMPAIGN_ID is present, asynchronously send OPENED event
        String campaignId = intent.getStringExtra(Task_FcmMessagingService.EXTRA_CAMPAIGN_ID);
        if (campaignId == null || campaignId.trim().isEmpty()) {
            campaignId = intent.getStringExtra("campaign_id");
        }
        if (campaignId != null && !campaignId.trim().isEmpty()) {
            Log.d(TAG, "📊 FCM Notification opened: Sending OPENED telemetry for campaign: " + campaignId);
            Task_FcmBackendManager.trackNotification(this, campaignId.trim(), "OPENED");
            intent.removeExtra(Task_FcmMessagingService.EXTRA_CAMPAIGN_ID);
            intent.removeExtra("campaign_id");
        }

        // 2. Extract Target Screen Module Key
        String target = intent.getStringExtra(Task_FcmMessagingService.EXTRA_TARGET_TYPE);
        if (target == null || target.trim().isEmpty()) {
            target = intent.getStringExtra(com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LocalNotificationReceiver.EXTRA_TARGET_TYPE);
        }
        if (target == null || target.trim().isEmpty()) {
            target = intent.getStringExtra("target_screen");
        }
        if (target == null || target.trim().isEmpty()) {
            target = intent.getStringExtra("target");
        }
        if (target == null || target.trim().isEmpty()) return;

        // Clear intent extra to avoid duplicate handling on configuration change
        intent.removeExtra(Task_FcmMessagingService.EXTRA_TARGET_TYPE);
        intent.removeExtra(com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LocalNotificationReceiver.EXTRA_TARGET_TYPE);
        intent.removeExtra("target_screen");
        intent.removeExtra("target");
        intent.removeExtra(Task_FcmMessagingService.EXTRA_FROM_NOTIFICATION);

        Log.d(TAG, "🚀 Navigating from notification to: " + target);

        String upperTarget = target.trim().toUpperCase(java.util.Locale.ROOT);
        switch (upperTarget) {
            case "RC":
            case "VEHICLE": {
                Intent rcIntent = new Intent(this, Task_SearchVehicleDetailActivity.class);
                if (intent.getExtras() != null) {
                    rcIntent.putExtras(intent.getExtras());
                }
                startActivity(rcIntent);
                break;
            }
            case "CHALLAN":
                startActivity(new Intent(this, Task_ChallanSearchActivity.class));
                break;
            case "DL":
                startActivity(new Intent(this, DLActivity.class));
                break;
            case "PRACTICE":
                Next_LanguageSelectActivityPractice();
                break;
            case "EXAM":
                Next_LanguageSelectActivity1();
                break;
            case "SYMBOL":
                startActivity(new Intent(this, Task_SymbolActivity.class));
                break;
            case "RULES":
            case "SAFETY":
                Next_RulesActivity();
                break;
            case "FUEL":
                MyApplication.showInterstitialAd(Task_MainActivity.this, () ->
                    startActivity(new Intent(Task_MainActivity.this, Task_FuelCityActivity.class))
                );
                break;
            case "RESALE":
                startActivity(new Intent(this, Task_ResaleEstimatorActivity.class));
                break;
            case "MILEAGE":
                startActivity(new Intent(this, Task_MileageCalculatorActivity.class));
                break;
            case "LOAN":
            case "CALCULATOR":
                startActivity(new Intent(this, Task_LoanEmiActivity.class));
                break;
            case "DOCUMENT":
            case "PUC":
            case "INSURANCE":
                startActivity(new Intent(this, Task_ExpiryReminderActivity.class));
                break;
            case "CELEBRITY":
                startActivity(new Intent(this, Task_CelebrityListActivity.class));
                break;
            case "OFFICE":
                startActivity(new Intent(this, Task_OficeActivity.class));
                break;
            case "FORMS":
                startActivity(new Intent(this, Task_FormsHubActivity.class));
                break;
            default:
                Log.d(TAG, "Unhandled notification target: " + target);
                break;
        }
    }
}

