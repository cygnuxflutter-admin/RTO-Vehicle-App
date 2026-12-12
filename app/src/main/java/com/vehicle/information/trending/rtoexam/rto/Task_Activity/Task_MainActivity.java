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
import androidx.core.widget.ImageViewCompat;
import androidx.core.widget.NestedScrollView;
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
    private View navExamBtn, navGuidesBtn, navToolsBtn;
    private ImageView ivNavExam, ivNavGuides, ivNavTools;
    private TextView tvNavExam, tvNavGuides, tvNavTools;
    private View indicatorNavExam, indicatorNavGuides, indicatorNavTools;
    private int currentTabId = R.id.nav_exam;
    private View tabExamContainer;
    private View tabGuidesContainer;
    private View tabToolsContainer;
    private NestedScrollView nestedScrollMain;
    private TextView tvHeaderTitle;
    private TextView tvHeaderSubtitle;
    private boolean isSecondNativeAdRequested = false;
    private boolean isThirdNativeAdRequested = false;
    private boolean isNativeAdModeEnabled = false;
    private RelativeLayout nativeAdContainer2;
    private RelativeLayout nativeAdContainer3;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.task_activity_main);

        taskPreferenceClass = new Task_PreferenceClass(this);

        RelativeLayout native_banner_ad_container = findViewById(R.id.native_banner_ad_container);
        RelativeLayout native_banner_ad_container2 = findViewById(R.id.native_banner_ad_container2);
        RelativeLayout native_banner_ad_container3 = findViewById(R.id.native_banner_ad_container3);
        RelativeLayout rl_ad = findViewById(R.id.rl_ad);
        View adsView = findViewById(R.id.ads);
        View adsView2 = findViewById(R.id.ads2);
        View adsView3 = findViewById(R.id.ads3);
        View rlBottom = findViewById(R.id.rlBottom);

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        boolean isNativeEnabled = rc.isNativeAdEnabled(this) && taskPreferenceClass.getInt("NativeAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(this);
        boolean isBannerEnabled = rc.isBannerAdEnabled(this) && taskPreferenceClass.getInt("BannerAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(this);
        this.isNativeAdModeEnabled = isNativeEnabled;
        this.nativeAdContainer2 = native_banner_ad_container2;
        this.nativeAdContainer3 = native_banner_ad_container3;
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
            }
            if (adsView3 != null) adsView3.setVisibility(View.VISIBLE);
            if (native_banner_ad_container3 != null) {
                native_banner_ad_container3.setVisibility(View.VISIBLE);
            }
        } else if (isBannerEnabled) {
            // Fallback: Standard Bottom Banner when Native Ad is disabled or offline
            if (adsView != null) adsView.setVisibility(View.GONE);
            if (adsView2 != null) adsView2.setVisibility(View.GONE);
            if (adsView3 != null) adsView3.setVisibility(View.GONE);
            if (native_banner_ad_container != null) native_banner_ad_container.setVisibility(View.GONE);
            if (native_banner_ad_container2 != null) native_banner_ad_container2.setVisibility(View.GONE);
            if (native_banner_ad_container3 != null) native_banner_ad_container3.setVisibility(View.GONE);
            if (rlBottom != null) rlBottom.setVisibility(View.VISIBLE);
            if (rl_ad != null) {
                Task_LoadAds.loadAdmobBannerAd(this, rl_ad);
            }
        } else {
            // Both Native and Banner disabled
            if (adsView != null) adsView.setVisibility(View.GONE);
            if (adsView2 != null) adsView2.setVisibility(View.GONE);
            if (adsView3 != null) adsView3.setVisibility(View.GONE);
            if (native_banner_ad_container != null) native_banner_ad_container.setVisibility(View.GONE);
            if (native_banner_ad_container2 != null) native_banner_ad_container2.setVisibility(View.GONE);
            if (native_banner_ad_container3 != null) native_banner_ad_container3.setVisibility(View.GONE);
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

        setupBottomNavigation();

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
                Next_LanguageSelectActivity2();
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
                Next_LanguageSelectActivity2();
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

        // Overnight Diagnostic Logs & Export button (hidden automatically when ENABLE_DIAGNOSTIC_LOGS = false)
        View btnDiagLogs = findViewById(R.id.btn_diag_logs);
        if (btnDiagLogs != null) {
            btnDiagLogs.setVisibility(Task_AdLogRecorder.ENABLE_DIAGNOSTIC_LOGS ? View.VISIBLE : View.GONE);
            if (Task_AdLogRecorder.ENABLE_DIAGNOSTIC_LOGS) {
                btnDiagLogs.setOnClickListener(v -> Task_AdLogRecorder.showDiagnosticsDialog(Task_MainActivity.this));
            }
        }
        View headerTitle = findViewById(R.id.tv_main_header_title);
        if (headerTitle != null && Task_AdLogRecorder.ENABLE_DIAGNOSTIC_LOGS) {
            headerTitle.setOnLongClickListener(v -> {
                Task_AdLogRecorder.showDiagnosticsDialog(Task_MainActivity.this);
                return true;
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
        android.widget.Button btnExamCta = findViewById(R.id.btn_readiness_exam);
        android.widget.Button btnPracticeCta = findViewById(R.id.btn_readiness_practice);

        Task_PreferenceClass pref = new Task_PreferenceClass(this);
        String savedLang = pref.getDataType("user_selected_language", "");
        String lang = (savedLang != null && !savedLang.trim().isEmpty())
                ? savedLang.trim().toLowerCase(java.util.Locale.ROOT)
                : "english";

        int testsTaken = pref.getInt("total_mock_tests_taken", 0);
        int lastScore = pref.getInt("latest_mock_score", 0);
        int lastTotal = pref.getInt("latest_mock_total", 15);
        int percentage = pref.getInt("latest_mock_percentage", 0);
        int savedMistakes = (savedLang != null && !savedLang.trim().isEmpty())
                ? com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_MistakesManager.getMistakesCount(this, lang)
                : 0;

        int cardBgColor;
        int strokeColor;
        int primaryBtnColor;
        int outlineStrokeColor;
        int headlineColor;

        if (testsTaken == 0) {
            // State 1: Untested — Challenge & Fear of Failing First RTO Attempt
            cardBgColor = Color.parseColor("#FFFBEB");
            strokeColor = Color.parseColor("#F59E0B");
            primaryBtnColor = Color.parseColor("#EA580C");
            outlineStrokeColor = Color.parseColor("#EA580C");
            headlineColor = Color.parseColor("#9A3412");

            if (tvBadge != null) {
                tvBadge.setText(getHomeReadinessText(lang, "badge_untested", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
                tvBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEF3C7")));
                tvBadge.setTextColor(Color.parseColor("#B45309"));
            }
            if (tvAttempts != null) {
                tvAttempts.setText("0 / 15 TESTED");
                tvAttempts.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEF3C7")));
                tvAttempts.setTextColor(Color.parseColor("#B45309"));
            }
            if (cpiRing != null) {
                cpiRing.setIndicatorColor(Color.parseColor("#EA580C"));
                cpiRing.setTrackColor(Color.parseColor("#FDE68A"));
                cpiRing.setProgressCompat(12, false);
            }
            if (tvPercentNum != null) {
                tvPercentNum.setText("0%");
                tvPercentNum.setTextColor(Color.parseColor("#C2410C"));
            }
            if (tvPercentLabel != null) {
                tvPercentLabel.setText("RISK");
            }
            if (tvHeadline != null) {
                tvHeadline.setText(getHomeReadinessText(lang, "head_untested", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
                tvHeadline.setTextColor(headlineColor);
            }
            if (tvSubtext != null) {
                tvSubtext.setText(getHomeReadinessText(lang, "sub_untested", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
            }
            if (pbBar != null) {
                pbBar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.bg_readiness_progress_red));
                pbBar.setProgress(8);
            }
            if (tvTip != null) {
                tvTip.setText(getHomeReadinessText(lang, "tip_untested", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
            }
        } else if (percentage < 60) {
            // State 2: Failed (< 60%, < 9/15) — Strong Red Danger & Fear Trigger
            cardBgColor = Color.parseColor("#FEF2F2");
            strokeColor = Color.parseColor("#EF4444");
            primaryBtnColor = Color.parseColor("#DC2626");
            outlineStrokeColor = Color.parseColor("#DC2626");
            headlineColor = Color.parseColor("#991B1B");

            if (tvBadge != null) {
                tvBadge.setText(getHomeReadinessText(lang, "badge_fail", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
                tvBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEE2E2")));
                tvBadge.setTextColor(Color.parseColor("#B91C1C"));
                triggerBadgeBounce(tvBadge);
            }
            if (tvAttempts != null) {
                tvAttempts.setText(lastScore + "/" + lastTotal + " (Test #" + testsTaken + ")");
                tvAttempts.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEE2E2")));
                tvAttempts.setTextColor(Color.parseColor("#B91C1C"));
            }
            if (cpiRing != null) {
                cpiRing.setIndicatorColor(Color.parseColor("#DC2626"));
                cpiRing.setTrackColor(Color.parseColor("#FECACA"));
                cpiRing.setProgressCompat(percentage, true);
            }
            if (tvPercentNum != null) {
                tvPercentNum.setTextColor(Color.parseColor("#DC2626"));
                animatePercentNumber(tvPercentNum, percentage);
            }
            if (tvPercentLabel != null) {
                tvPercentLabel.setText("FAIL");
            }
            if (tvHeadline != null) {
                tvHeadline.setText(getHomeReadinessText(lang, "head_fail", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
                tvHeadline.setTextColor(headlineColor);
            }
            if (tvSubtext != null) {
                tvSubtext.setText(getHomeReadinessText(lang, "sub_fail", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
            }
            if (pbBar != null) {
                pbBar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.bg_readiness_progress_red));
                animateProgressBar(pbBar, percentage);
            }
            if (tvTip != null) {
                tvTip.setText(getHomeReadinessText(lang, "tip_fail", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
            }
        } else if (percentage < 80) {
            // State 3: Borderline Pass (60%-79%, 9-11/15) — Danger Zone Warning
            cardBgColor = Color.parseColor("#FFF7ED");
            strokeColor = Color.parseColor("#F97316");
            primaryBtnColor = Color.parseColor("#EA580C");
            outlineStrokeColor = Color.parseColor("#EA580C");
            headlineColor = Color.parseColor("#9A3412");

            if (tvBadge != null) {
                tvBadge.setText(getHomeReadinessText(lang, "badge_border", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
                tvBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEDD5")));
                tvBadge.setTextColor(Color.parseColor("#C2410C"));
                triggerBadgeBounce(tvBadge);
            }
            if (tvAttempts != null) {
                tvAttempts.setText(lastScore + "/" + lastTotal + " (Test #" + testsTaken + ")");
                tvAttempts.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEDD5")));
                tvAttempts.setTextColor(Color.parseColor("#C2410C"));
            }
            if (cpiRing != null) {
                cpiRing.setIndicatorColor(Color.parseColor("#EA580C"));
                cpiRing.setTrackColor(Color.parseColor("#FED7AA"));
                cpiRing.setProgressCompat(percentage, true);
            }
            if (tvPercentNum != null) {
                tvPercentNum.setTextColor(Color.parseColor("#EA580C"));
                animatePercentNumber(tvPercentNum, percentage);
            }
            if (tvPercentLabel != null) {
                tvPercentLabel.setText("RISK");
            }
            if (tvHeadline != null) {
                tvHeadline.setText(getHomeReadinessText(lang, "head_border", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
                tvHeadline.setTextColor(headlineColor);
            }
            if (tvSubtext != null) {
                tvSubtext.setText(getHomeReadinessText(lang, "sub_border", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
            }
            if (pbBar != null) {
                pbBar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.bg_readiness_progress_red));
                animateProgressBar(pbBar, percentage);
            }
            if (tvTip != null) {
                tvTip.setText(getHomeReadinessText(lang, "tip_border", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
            }
        } else {
            // State 4: High Score (>= 80%, 12-15/15)
            cardBgColor = Color.WHITE;
            strokeColor = Color.parseColor("#22C55E");
            primaryBtnColor = Color.parseColor("#1E40AF");
            outlineStrokeColor = Color.parseColor("#1E40AF");
            headlineColor = Color.parseColor("#166534");

            if (tvBadge != null) {
                tvBadge.setText(getHomeReadinessText(lang, "badge_ready", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
                tvBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DCFCE7")));
                tvBadge.setTextColor(Color.parseColor("#166534"));
                triggerBadgeBounce(tvBadge);
            }
            if (tvAttempts != null) {
                tvAttempts.setText(lastScore + "/" + lastTotal + " (Test #" + testsTaken + ")");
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
                tvPercentLabel.setText(lastScore >= lastTotal ? "PERFECT" : "PASS");
            }
            if (tvHeadline != null) {
                tvHeadline.setText(getHomeReadinessText(lang, "head_ready", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
                tvHeadline.setTextColor(headlineColor);
            }
            if (tvSubtext != null) {
                tvSubtext.setText(getHomeReadinessText(lang, "sub_ready", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
            }
            if (pbBar != null) {
                pbBar.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.bg_readiness_progress_green));
                animateProgressBar(pbBar, percentage);
            }
            if (tvTip != null) {
                tvTip.setText(getHomeReadinessText(lang, "tip_ready", percentage, lastScore, lastTotal, testsTaken, savedMistakes));
            }
        }

        float density = getResources().getDisplayMetrics().density;
        cardReadiness.setCardBackgroundColor(cardBgColor);
        cardReadiness.setStrokeColor(strokeColor);
        cardReadiness.setStrokeWidth(Math.round(1.6f * density));
        if (llBg != null) {
            llBg.setBackgroundColor(cardBgColor);
        }

        if (btnExamCta != null) {
            android.graphics.drawable.GradientDrawable examBg = new android.graphics.drawable.GradientDrawable();
            examBg.setColor(primaryBtnColor);
            examBg.setCornerRadius(11f * density);
            btnExamCta.setBackground(examBg);
            btnExamCta.setText(getHomeReadinessText(lang, testsTaken == 0 ? "btn_exam_start" : "btn_exam_retry",
                    percentage, lastScore, lastTotal, testsTaken, savedMistakes));
            Task_AnimationHelper.applyTouchFeedback(btnExamCta);
            btnExamCta.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(v);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("readiness_exam_cta", "main_dashboard");
                Next_LanguageSelectActivity2();
            });
        }

        if (btnPracticeCta != null) {
            android.graphics.drawable.GradientDrawable pracBg = new android.graphics.drawable.GradientDrawable();
            pracBg.setColor(Color.WHITE);
            pracBg.setCornerRadius(11f * density);
            pracBg.setStroke(Math.round(1.5f * density), outlineStrokeColor);
            btnPracticeCta.setBackground(pracBg);
            btnPracticeCta.setTextColor(outlineStrokeColor);
            btnPracticeCta.setText(getHomeReadinessText(lang, savedMistakes > 0 ? "btn_prac_mistakes" : "btn_prac_traps",
                    percentage, lastScore, lastTotal, testsTaken, savedMistakes));
            Task_AnimationHelper.applyTouchFeedback(btnPracticeCta);
            btnPracticeCta.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(v);
                GlobalTracker.from(Task_MainActivity.this).logFeatureOpened("readiness_practice_cta", "main_dashboard");
                openPracticeFromHome(savedLang, savedMistakes > 0);
            });
        }
    }

    private void openPracticeFromHome(String savedLang, boolean openMistakes) {
        if (savedLang != null && !savedLang.trim().isEmpty()) {
            final String targetLang = savedLang.trim().toLowerCase(java.util.Locale.ROOT);
            MyApplication.showInterstitialAd(Task_MainActivity.this, () -> {
                Intent intent = new Intent(Task_MainActivity.this, Task_PracticeQuizActivity.class);
                intent.putExtra("language", targetLang);
                intent.putExtra("initial_filter", openMistakes ? "mistakes" : "hard");
                startActivity(intent);
            });
        } else {
            MyApplication.showInterstitialAd(Task_MainActivity.this, this::Next_LanguageSelectActivityPractice);
        }
    }

    private String getHomeReadinessText(String lang, String key, int pct, int score, int total, int testsTaken, int mistakes) {
        int needed = Math.max(0, 9 - score);
        int missed = Math.max(0, total - score);
        switch (lang) {
            case "gujarati":
                switch (key) {
                    case "badge_untested": return "⚠️ પરીક્ષા બાકી છે";
                    case "head_untested": return "શું તમે અસલી RTO પરીક્ષા પાસ કરી શકશો?";
                    case "sub_untested": return "પહેલીવારના 65% ઉમેદવારો ટ્રિકી નિયમોમાં ફેલ થાય છે. હમણાં જ ટેસ્ટ આપી સ્કોર ચેક કરો!";
                    case "tip_untested": return "પાસ થવા ઓછામાં ઓછા 9/15 (60%) જરૂરી છે — ટ્રિકી પ્રશ્નો ચૂકશો નહીં!";
                    case "badge_fail": return "🚨 ફેલ થવાનું મોટું જોખમ";
                    case "head_fail": return "ખતરો: માત્ર " + pct + "% — અસલી RTO માં ફેલ થશો!";
                    case "sub_fail": return "અસલી RTO ટેસ્ટમાં ફેલ થવાથી ફી અને દિવસો બગડે છે. " + (mistakes > 0 ? mistakes + " ભૂલો સુધારી " : missed + " ભૂલો સુધારી ") + "ફરી ટેસ્ટ આપો!";
                    case "tip_fail": return "પાસ થવા હજુ " + needed + " સાચા જવાબ ખૂટે છે (હાલ: " + score + "/" + total + ")";
                    case "badge_border": return "😰 માંડ માંડ પાસ (બોર્ડર સ્કોર)";
                    case "head_border": return "ચેતવણી: " + pct + "% માંડ પાસ — RTO માં જોખમ!";
                    case "sub_border": return "ટાઈમરના દબાણ વચ્ચે માત્ર 1 ટ્રિકી પ્રશ્ન પણ તમને ફેલ કરાવી શકે છે! 80%+ સુધી પહોંચો.";
                    case "tip_border": return "તમારા " + missed + " ખોટા પ્રશ્નો હમણાં જ પ્રેક્ટિસમાં સુધારો (લક્ષ્ય: 12+/15)";
                    case "badge_ready": return score >= total ? "🏆 100% તૈયારી પૂર્ણ" : "⚡ સારો સ્કોર — ભૂલો સુધારો";
                    case "head_ready": return "તમારો સ્કોર: " + pct + "% (" + score + "/" + total + ")";
                    case "sub_ready": return score >= total ? "શાનદાર! નિયમિત પ્રેક્ટિસ રાખો જેથી પરીક્ષાના દિવસે ભૂલ ન થાય." : "હજુ " + missed + " પ્રશ્નો ખોટા પડ્યા છે — 15/15 માટે પ્રેક્ટિસ કરો!";
                    case "tip_ready": return "છેલ્લો સ્કોર: " + score + "/" + total + " • પાસ માર્ક: 9/15";
                    case "btn_exam_start": return "⚡ મોક ટેસ્ટ આપો";
                    case "btn_exam_retry": return "⚡ ફરી ટેસ્ટ આપો";
                    case "btn_prac_mistakes": return "🎯 " + mistakes + " ભૂલો સુધારો";
                    default: return "🔥 અઘરા પ્રશ્નો પ્રેક્ટિસ";
                }
            case "hindi":
                switch (key) {
                    case "badge_untested": return "⚠️ परीक्षा अभी बाकी";
                    case "head_untested": return "क्या आप असली RTO परीक्षा पास कर पाएंगे?";
                    case "sub_untested": return "पहली बार में 65% लोग ट्रिकी नियमों में फेल हो जाते हैं। अभी टेस्ट देकर अपनी तैयारी जांचें!";
                    case "tip_untested": return "पास होने के लिए 9/15 (60%) ज़रूरी हैं — देर न करें!";
                    case "badge_fail": return "🚨 फेल होने का बड़ा खतरा";
                    case "head_fail": return "खतरा: सिर्फ " + pct + "% — असली RTO में फेल होंगे!";
                    case "sub_fail": return "असली RTO में फेल होने पर फीस व स्लॉट दोनों बर्बाद होते हैं। अपनी " + (mistakes > 0 ? mistakes : missed) + " गलतियाँ सुधारें!";
                    case "tip_fail": return "पास होने के लिए " + needed + " और सही जवाब चाहिए (अभी: " + score + "/" + total + ")";
                    case "badge_border": return "😰 मुश्किल से पास (बॉर्डर खतरा)";
                    case "head_border": return "सावधान: " + pct + "% बॉर्डर स्कोर — RTO में जोखिम!";
                    case "sub_border": return "असली टाइमर दबाव में सिर्फ 1 कठिन सवाल आपको फेल कर सकता है! 80%+ स्कोर करें।";
                    case "tip_border": return "गलत हुए " + missed + " सवालों का अभी अभ्यास करें (लक्ष्य: 12+/15)";
                    case "badge_ready": return score >= total ? "🏆 100% परीक्षा तैयार" : "⚡ अच्छा स्कोर — कमियाँ सुधारें";
                    case "head_ready": return "आपका स्कोर: " + pct + "% (" + score + "/" + total + ")";
                    case "sub_ready": return score >= total ? "शानदार! परीक्षा के दिन आत्मविश्वास के लिए अभ्यास जारी रखें।" : "अभी भी " + missed + " सवाल गलत थे — 15/15 के लिए अभ्यास करें!";
                    case "tip_ready": return "पिछला स्कोर: " + score + "/" + total + " • पास मार्क: 9/15";
                    case "btn_exam_start": return "⚡ मॉक टेस्ट दें";
                    case "btn_exam_retry": return "⚡ फिर टेस्ट दें";
                    case "btn_prac_mistakes": return "🎯 " + mistakes + " गलतियाँ सुधारें";
                    default: return "🔥 कठिन सवाल अभ्यास";
                }
            case "marathi":
                switch (key) {
                    case "badge_untested": return "⚠️ परीक्षा बाकी आहे";
                    case "head_untested": return "तुम्ही खरी RTO परीक्षा पास होऊ शकाल का?";
                    case "sub_untested": return "पहिल्या प्रयत्नात अनेक जण कठीण प्रश्नांत नापास होतात. आताच चाचणी देऊन खात्री करा!";
                    case "tip_untested": return "पास होण्यासाठी किमान 9/15 (60%) आवश्यक आहेत!";
                    case "badge_fail": return "🚨 नापास होण्याचा मोठा धोका";
                    case "head_fail": return "धोका: फक्त " + pct + "% — खऱ्या RTO मध्ये नापास व्हाल!";
                    case "sub_fail": return "खऱ्या RTO परीक्षेत नापास झाल्यास फी व वेळ वाया जातो. तुमच्या " + (mistakes > 0 ? mistakes : missed) + " चुका सुधारा!";
                    case "tip_fail": return "पास होण्यासाठी अजून " + needed + " बरोबर उत्तरे हवीत (सध्या: " + score + "/" + total + ")";
                    case "badge_border": return "😰 कसेबसे पास (काठावर धोका)";
                    case "head_border": return "सावधान: " + pct + "% काठावर — RTO मध्ये धोका!";
                    case "sub_border": return "वेळेच्या दबावाखाली फक्त 1 अवघड प्रश्न तुम्हाला नापास करू शकतो! 80%+ मिळवा.";
                    case "tip_border": return "चुकलेल्या " + missed + " प्रश्नांचा आताच सराव करा (लक्ष्य: 12+/15)";
                    case "badge_ready": return score >= total ? "🏆 100% परीक्षा तयार" : "⚡ चांगला स्कोअर — चुका सुधारा";
                    case "head_ready": return "तुमचा स्कोअर: " + pct + "% (" + score + "/" + total + ")";
                    case "sub_ready": return score >= total ? "उत्कृष्ट! परीक्षेच्या दिवसासाठी सराव सुरू ठेवा." : "अजून " + missed + " प्रश्न चुकले आहेत — 15/15 साठी सराव करा!";
                    case "tip_ready": return "मागील स्कोअर: " + score + "/" + total + " • पास गुण: 9/15";
                    case "btn_exam_start": return "⚡ मॉक टेस्ट द्या";
                    case "btn_exam_retry": return "⚡ पुन्हा टेस्ट द्या";
                    case "btn_prac_mistakes": return "🎯 " + mistakes + " चुका सुधारा";
                    default: return "🔥 अवघड प्रश्न सराव";
                }
            case "kannada":
                switch (key) {
                    case "badge_untested": return "⚠️ ಪರೀಕ್ಷೆ ಬಾಕಿ ಇದೆ";
                    case "head_untested": return "ನಿಜವಾದ RTO ಪರೀಕ್ಷೆಯಲ್ಲಿ ನೀವು ಪಾಸ್ ಆಗಬಲ್ಲಿರಾ?";
                    case "sub_untested": return "ಮೊದಲ ಪ್ರಯತ್ನದಲ್ಲಿ ಅನೇಕರು ಟ್ರಿಕಿ ನಿಯಮಗಳಲ್ಲಿ ಫೇಲ್ ಆಗುತ್ತಾರೆ. ಈಗಲೇ ಪರೀಕ್ಷೆ ಬರೆಯಿರಿ!";
                    case "tip_untested": return "ಪಾಸ್ ಆಗಲು ಕನಿಷ್ಠ 9/15 (60%) ಅಂಕಗಳು ಅಗತ್ಯ!";
                    case "badge_fail": return "🚨 ಫೇಲ್ ಆಗುವ ಅಪಾಯ";
                    case "head_fail": return "ಅಪಾಯ: ಕೇವಲ " + pct + "% — ನಿಜವಾದ RTO ನಲ್ಲಿ ಫೇಲ್!";
                    case "sub_fail": return "ನಿಜವಾದ ಪರೀಕ್ಷೆಯಲ್ಲಿ ಫೇಲ್ ಆದರೆ ಶುಲ್ಕ ಮತ್ತು ಸಮಯ ವ್ಯರ್ಥವಾಗುತ್ತದೆ. ತಪ್ಪುಗಳನ್ನು ಸರಿಪಡಿಸಿ!";
                    case "tip_fail": return "ಪಾಸ್ ಆಗಲು ಇನ್ನೂ " + needed + " ಸರಿ ಉತ್ತರಗಳು ಬೇಕು (ಪ್ರಸ್ತುತ: " + score + "/" + total + ")";
                    case "badge_border": return "😰 ಅಂಚಿನಲ್ಲಿ ಪಾಸ್ (ಅಪಾಯ)";
                    case "head_border": return "ಎಚ್ಚರಿಕೆ: " + pct + "% ಅಂಚಿನ ಅಂಕ — RTO ನಲ್ಲಿ ಅಪಾಯ!";
                    case "sub_border": return "ಪರೀಕ್ಷೆಯ ಒತ್ತಡದಲ್ಲಿ ಕೇವಲ 1 ಟ್ರಿಕಿ ಪ್ರಶ್ನೆಯೂ ನಿಮ್ಮನ್ನು ಫೇಲ್ ಮಾಡಬಹುದು! 80%+ ಗಳಿಸಿ.";
                    case "tip_border": return "ತಪ್ಪಾದ " + missed + " ಪ್ರಶ್ನೆಗಳನ್ನು ಈಗಲೇ ಅಭ್ಯಾಸ ಮಾಡಿ";
                    case "badge_ready": return score >= total ? "🏆 100% ಸಿದ್ಧ" : "⚡ ಉತ್ತಮ ಅಂಕ — ತಪ್ಪು ತಿದ್ದಿ";
                    case "head_ready": return "ನಿಮ್ಮ ಅಂಕ: " + pct + "% (" + score + "/" + total + ")";
                    case "sub_ready": return score >= total ? "ಅತ್ಯುತ್ತಮ! ಪರೀಕ್ಷೆಯ ದಿನದವರೆಗೆ ಅಭ್ಯಾಸ ಮುಂದುವರಿಸಿ." : "ಇನ್ನೂ " + missed + " ತಪ್ಪುಗಳಿವೆ — 15/15 ಗಾಗಿ ಅಭ್ಯಾಸ ಮಾಡಿ!";
                    case "tip_ready": return "ಕೊನೆಯ ಅಂಕ: " + score + "/" + total + " • ಪಾಸ್: 9/15";
                    case "btn_exam_start": return "⚡ ಮಾಕ್ ಟೆಸ್ಟ್ ಬರೆಯಿರಿ";
                    case "btn_exam_retry": return "⚡ ಮತ್ತೆ ಪರೀಕ್ಷೆ ಬರೆಯಿರಿ";
                    case "btn_prac_mistakes": return "🎯 " + mistakes + " ತಪ್ಪು ಸರಿಪಡಿಸಿ";
                    default: return "🔥 ಕಠಿಣ ಪ್ರಶ್ನೆ ಅಭ್ಯಾಸ";
                }
            case "telugu":
                switch (key) {
                    case "badge_untested": return "⚠️ పరీక్ష ఇంకా రాయలేదు";
                    case "head_untested": return "అసలు RTO పరీక్షలో మీరు పాస్ అవ్వగలరా?";
                    case "sub_untested": return "మొదటిసారి చాలామంది కష్టమైన నియమాల్లో ఫెయిల్ అవుతారు. ఇప్పుడే మాక్ టెస్ట్ రాయండి!";
                    case "tip_untested": return "పాస్ కావడానికి కనీసం 9/15 (60%) మార్కులు అవసరం!";
                    case "badge_fail": return "🚨 ఫెయిల్ అయ్యే ప్రమాదం";
                    case "head_fail": return "ప్రమాదం: కేవలం " + pct + "% — అసలు RTO లో ఫెయిల్ అవుతారు!";
                    case "sub_fail": return "అసలు పరీక్షలో ఫెయిల్ అయితే ఫీజు, రోజులు వృథా అవుతాయి. మీ తప్పులు సరిదిద్దండి!";
                    case "tip_fail": return "పాస్ కావడానికి ఇంకా " + needed + " సరైన సమాధానాలు కావాలి (ప్రస్తుతం: " + score + "/" + total + ")";
                    case "badge_border": return "😰 తృటిలో పాస్ (ప్రమాదకరం)";
                    case "head_border": return "హెచ్చరిక: " + pct + "% బోర్డర్ స్కోర్ — RTO లో రిస్క్!";
                    case "sub_border": return "టైమర్ ఒత్తిడిలో ఒక్క ట్రికీ ప్రశ్న కూడా మిమ్మల్ని ఫెయిల్ చేయగలదు! 80%+ సాధించండి.";
                    case "tip_border": return "తప్పు చేసిన " + missed + " ప్రశ్నలను ఇప్పుడే ప్రాక్టీస్ చేయండి";
                    case "badge_ready": return score >= total ? "🏆 100% సిద్ధం" : "⚡ మంచి స్కోర్ — తప్పులు దిద్దండి";
                    case "head_ready": return "మీ స్కోర్: " + pct + "% (" + score + "/" + total + ")";
                    case "sub_ready": return score >= total ? "అద్భుతం! పరీక్ష రోజు కోసం ప్రాక్టీస్ కొనసాగించండి." : "ఇంకా " + missed + " తప్పులు ఉన్నాయి — 15/15 కోసం ప్రాక్టీస్ చేయండి!";
                    case "tip_ready": return "చివరి స్కోర్: " + score + "/" + total + " • పాస్: 9/15";
                    case "btn_exam_start": return "⚡ మాక్ టెస్ట్ రాయండి";
                    case "btn_exam_retry": return "⚡ మళ్ళీ టెస్ట్ రాయండి";
                    case "btn_prac_mistakes": return "🎯 " + mistakes + " తప్పులు దిద్దండి";
                    default: return "🔥 కష్టమైనవి ప్రాక్టీస్";
                }
            case "tamil":
                switch (key) {
                    case "badge_untested": return "⚠️ தேர்வு இன்னும் எழுதவில்லை";
                    case "head_untested": return "உண்மையான RTO தேர்வில் நீங்கள் தேர்ச்சி பெறுவீர்களா?";
                    case "sub_untested": return "முதல் முறை எழுதுபவர்களில் பலர் கடின விதிகளில் தோற்கிறார்கள். இப்போதே சோதித்துப் பாருங்கள்!";
                    case "tip_untested": return "தேர்ச்சி பெற குறைந்தபட்சம் 9/15 (60%) தேவை!";
                    case "badge_fail": return "🚨 தோல்வியடையும் அபாயம்";
                    case "head_fail": return "ஆபத்து: " + pct + "% மட்டுமே — உண்மையான RTO-வில் தோல்வி!";
                    case "sub_fail": return "உண்மையான தேர்வில் தோற்றால் கட்டணமும் நேரமும் வீணாகும். தவறுகளைச் சரிசெய்யுங்கள்!";
                    case "tip_fail": return "தேர்ச்சி பெற இன்னும் " + needed + " சரியான பதில்கள் தேவை (தற்போது: " + score + "/" + total + ")";
                    case "badge_border": return "😰 மயிரிழையில் தேர்ச்சி (ஆபத்து)";
                    case "head_border": return "எச்சரிக்கை: " + pct + "% குறைந்தபட்ச தேர்ச்சி — RTO-வில் ஆபத்து!";
                    case "sub_border": return "தேர்வு நேர அழுத்தத்தில் ஒரே ஒரு கடினக் கேள்வியும் தோல்வியைத் தரும்! 80%+ எடுங்கள்.";
                    case "tip_border": return "தவறவிட்ட " + missed + " கேள்விகளை இப்போதே பயிற்சி செய்யுங்கள்";
                    case "badge_ready": return score >= total ? "🏆 100% தயார்" : "⚡ நல்ல மதிப்பெண் — பயிற்சி தொடரவும்";
                    case "head_ready": return "உங்கள் மதிப்பெண்: " + pct + "% (" + score + "/" + total + ")";
                    case "sub_ready": return score >= total ? "சிறப்பு! தேர்வு நாளுக்காகப் பயிற்சியைத் தொடருங்கள்." : "இன்னும் " + missed + " தவறுகள் உள்ளன — 15/15 எடுக்கப் பயிற்சி செய்யுங்கள்!";
                    case "tip_ready": return "கடைசி மதிப்பெண்: " + score + "/" + total + " • தேர்ச்சி: 9/15";
                    case "btn_exam_start": return "⚡ மாதிரி தேர்வு";
                    case "btn_exam_retry": return "⚡ மீண்டும் தேர்வு";
                    case "btn_prac_mistakes": return "🎯 " + mistakes + " தவறுகளைத் திருத்து";
                    default: return "🔥 கடின கேள்விகள்";
                }
            default:
                switch (key) {
                    case "badge_untested": return "⚠️ NOT TESTED YET";
                    case "head_untested": return "Can You Pass Real RTO Test Today?";
                    case "sub_untested": return "65% of first-timers fail tricky RTO rules & lose slot fees. Test your score now!";
                    case "tip_untested": return "Passing requires 9/15 (60%) — Don't risk failing at the RTO!";
                    case "badge_fail": return "🚨 HIGH FAIL RISK";
                    case "head_fail": return "Danger: Only " + pct + "% — You Will Fail Real RTO!";
                    case "sub_fail": return "Failing at the RTO wastes test fees & days waiting. Fix your " + (mistakes > 0 ? mistakes : missed) + " wrong answers now!";
                    case "tip_fail": return "Need " + needed + " more right to pass (Current: " + score + "/" + total + ")";
                    case "badge_border": return "😰 BARELY PASSING (RISK)";
                    case "head_border": return "Warning: " + pct + "% Is Unsafe for Real RTO!";
                    case "sub_border": return "Just 1 extra tricky question under exam timer can fail you! Reach 80%+ first.";
                    case "tip_border": return "Fix your " + missed + " wrong questions in practice now (Goal: 12+/15)";
                    case "badge_ready": return score >= total ? "🏆 100% EXAM READY" : "⚡ GOOD — FIX REMAINING TRAPS";
                    case "head_ready": return "Pass Score: " + pct + "% (" + score + "/" + total + ")";
                    case "sub_ready": return score >= total ? "Perfect! Keep practicing tough traps so exam timer pressure never trips you." : "Still missed " + missed + " tricky questions — practice them to hit 15/15!";
                    case "tip_ready": return "Last Score: " + score + "/" + total + " • Pass Mark: 9/15 (60%)";
                    case "btn_exam_start": return "⚡ Take Mock Test";
                    case "btn_exam_retry": return "⚡ Retake Exam Now";
                    case "btn_prac_mistakes": return "🎯 Fix " + mistakes + " Mistakes";
                    default: return "🔥 Practice Traps";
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

    private void setupBottomNavigation() {
        navExamBtn = findViewById(R.id.nav_exam);
        navGuidesBtn = findViewById(R.id.nav_guides);
        navToolsBtn = findViewById(R.id.nav_tools);
        ivNavExam = findViewById(R.id.iv_nav_exam);
        ivNavGuides = findViewById(R.id.iv_nav_guides);
        ivNavTools = findViewById(R.id.iv_nav_tools);
        tvNavExam = findViewById(R.id.tv_nav_exam);
        tvNavGuides = findViewById(R.id.tv_nav_guides);
        tvNavTools = findViewById(R.id.tv_nav_tools);
        indicatorNavExam = findViewById(R.id.indicator_nav_exam);
        indicatorNavGuides = findViewById(R.id.indicator_nav_guides);
        indicatorNavTools = findViewById(R.id.indicator_nav_tools);

        tabExamContainer = findViewById(R.id.ll_tab_exam);
        tabGuidesContainer = findViewById(R.id.ll_tab_guides);
        tabToolsContainer = findViewById(R.id.ll_tab_tools);
        nestedScrollMain = findViewById(R.id.nested_scroll_main);
        tvHeaderTitle = findViewById(R.id.tv_main_header_title);
        tvHeaderSubtitle = findViewById(R.id.tv_main_header_subtitle);

        if (navExamBtn != null) navExamBtn.setOnClickListener(v -> switchHomeTab(R.id.nav_exam));
        if (navGuidesBtn != null) navGuidesBtn.setOnClickListener(v -> switchHomeTab(R.id.nav_guides));
        if (navToolsBtn != null) navToolsBtn.setOnClickListener(v -> switchHomeTab(R.id.nav_tools));

        switchHomeTab(R.id.nav_exam);
    }

    private void switchHomeTab(int itemId) {
        currentTabId = itemId;
        if (tabExamContainer != null) tabExamContainer.setVisibility(itemId == R.id.nav_exam ? View.VISIBLE : View.GONE);
        if (tabGuidesContainer != null) tabGuidesContainer.setVisibility(itemId == R.id.nav_guides ? View.VISIBLE : View.GONE);
        if (tabToolsContainer != null) tabToolsContainer.setVisibility(itemId == R.id.nav_tools ? View.VISIBLE : View.GONE);

        updateBottomTabStyle(navExamBtn, ivNavExam, tvNavExam, indicatorNavExam, itemId == R.id.nav_exam);
        updateBottomTabStyle(navGuidesBtn, ivNavGuides, tvNavGuides, indicatorNavGuides, itemId == R.id.nav_guides);
        updateBottomTabStyle(navToolsBtn, ivNavTools, tvNavTools, indicatorNavTools, itemId == R.id.nav_tools);

        View activeContainer = tabExamContainer;
        if (itemId == R.id.nav_guides) {
            activeContainer = tabGuidesContainer;
            if (tvHeaderTitle != null) tvHeaderTitle.setText("RTO Guides & Rules");
            if (tvHeaderSubtitle != null) tvHeaderSubtitle.setText("Traffic Signs, RTO Codes & Road Rules");
            if (isNativeAdModeEnabled && !isSecondNativeAdRequested && nativeAdContainer2 != null && !isFinishing() && !isDestroyed()) {
                isSecondNativeAdRequested = true;
                Task_NativeAdUtil.loadNativeAd(nativeAdContainer2, Task_MainActivity.this);
            }
        } else if (itemId == R.id.nav_tools) {
            activeContainer = tabToolsContainer;
            if (tvHeaderTitle != null) tvHeaderTitle.setText("Calculators & Vault");
            if (tvHeaderSubtitle != null) tvHeaderSubtitle.setText("EMI, Mileage, Resale, Forms & Reminders");
            if (isNativeAdModeEnabled && !isThirdNativeAdRequested && nativeAdContainer3 != null && !isFinishing() && !isDestroyed()) {
                isThirdNativeAdRequested = true;
                Task_NativeAdUtil.loadNativeAd(nativeAdContainer3, Task_MainActivity.this);
            }
        } else {
            if (tvHeaderTitle != null) tvHeaderTitle.setText("RTO Exam & Guides");
            if (tvHeaderSubtitle != null) tvHeaderSubtitle.setText("Prepare, Practice & Pass Driving Test");
        }

        if (nestedScrollMain != null) {
            nestedScrollMain.scrollTo(0, 0);
        }
        if (activeContainer != null) {
            activeContainer.setAlpha(0.84f);
            activeContainer.animate().alpha(1.0f).setDuration(160).start();
        }
    }

    private void updateBottomTabStyle(View tabView, ImageView icon, TextView label, View indicator, boolean isSelected) {
        if (tabView != null) {
            if (isSelected) {
                tabView.setBackgroundResource(R.drawable.bg_bottom_nav_pill_active);
                tabView.animate().scaleX(1.02f).scaleY(1.02f).setDuration(140).start();
            } else {
                tabView.setBackground(null);
                tabView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(140).start();
            }
        }
        int tintColor = isSelected ? Color.WHITE : Color.parseColor("#475569");
        if (icon != null) {
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(tintColor));
        }
        if (label != null) {
            label.setTextColor(tintColor);
            label.setTypeface(null, isSelected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        }
        if (indicator != null) {
            indicator.setVisibility(View.GONE);
        }
    }

    @Override
    public void onBackPressed() {
        if (currentTabId != R.id.nav_exam) {
            switchHomeTab(R.id.nav_exam);
            return;
        }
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

