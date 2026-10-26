package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.util.Log;
import android.graphics.Color;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_LoadAds;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RewardVideoManager;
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
                native_banner_ad_container2.postDelayed(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Task_NativeAdUtil.loadNativeAd(native_banner_ad_container2, Task_MainActivity.this);
                    }
                }, 1500);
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

        // 3. Exam Preparation Bank
        View cardExamPrep = findViewById(R.id.card_rto_exam_prep);
        if (cardExamPrep != null) {
            Task_AnimationHelper.applyTouchFeedback(cardExamPrep);
            cardExamPrep.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardExamPrep);
                MyApplication.showInterstitialAd(Task_MainActivity.this, this::Next_LanguageSelectActivity1);
            });
        }

        // 4. RTO Mock Exam
        View cardExam = findViewById(R.id.card_rto_exam);
        if (cardExam != null) {
            Task_AnimationHelper.applyTouchFeedback(cardExam);
            cardExam.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardExam);
                MyApplication.showInterstitialAd(Task_MainActivity.this, this::Next_LanguageSelectActivity2);
            });
        }

        // 5. RTO Rules & Forms
        View cardRules = findViewById(R.id.card_rules_rto);
        if (cardRules != null) {
            Task_AnimationHelper.applyTouchFeedback(cardRules);
            cardRules.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardRules);
                MyApplication.showInterstitialAd(Task_MainActivity.this, this::Next_RulesActivity);
            });
        }



        // Special Modules 24h Unlock Banner Bar
        View cardSpecialBanner = findViewById(R.id.card_special_banner);
        if (cardSpecialBanner != null) {
            Task_AnimationHelper.applyTouchFeedback(cardSpecialBanner);
            cardSpecialBanner.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardSpecialBanner);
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
                MyApplication.showInterstitialAd(Task_MainActivity.this, () ->
                        Task_MainActivity.this.startActivity(new Intent(Task_MainActivity.this, Task_NotificationActivity.class))
                );
            });
        }
        updateTrafficSignsBadge();
        updateSpecialModulesBadges();

        // Request runtime Notification permission for Android 13+ (API 33+)
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        // Ensure offline local scheduled notifications (1000 static templates) are running
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LocalNotificationScheduler.ensureScheduled(this);

        // Handle direct deep-linking when opened from a notification
        handleNotificationIntent(getIntent());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateNotificationBadge();
        updateTrafficSignsBadge();
        updateSpecialModulesBadges();
    }

    private void updateTrafficSignsBadge() {
        TextView tvBadge = findViewById(R.id.tv_traffic_signs_badge);
        View contentView = findViewById(R.id.layout_symbols_content);
        View overlayView = findViewById(R.id.overlay_symbols_locked);

        boolean isUnlocked = Task_TrafficSignsLimitManager.isUnlocked(this);
        applyModuleLockVisuals(contentView, overlayView, tvBadge, isUnlocked, isUnlocked ? Task_TrafficSignsLimitManager.getRemainingMillis(this) : 0);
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
        boolean isUnlocked = Task_SpecialModulesLimitManager.isUnlocked(this, moduleKey);
        long remaining = isUnlocked ? Task_SpecialModulesLimitManager.getRemainingMillis(this, moduleKey) : 0;
        applyModuleLockVisuals(contentView, overlayView, tvBadge, isUnlocked, remaining);
    }

    private void applyModuleLockVisuals(View contentView, View overlayView, TextView tvBadge, boolean isUnlocked, long remainingMillis) {
        if (isUnlocked) {
            // UNLOCKED: Clear blur, hide overlay, show green badge
            if (overlayView != null) {
                overlayView.setVisibility(View.GONE);
            }
            if (contentView != null) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    try {
                        contentView.setRenderEffect(null);
                    } catch (Throwable ignored) {}
                }
                contentView.setAlpha(1.0f);
            }
            if (tvBadge != null) {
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
        } else {
            // LOCKED: Blur content, show frosted glass lock overlay, amber badge
            if (overlayView != null) {
                overlayView.setVisibility(View.VISIBLE);
            }
            if (contentView != null) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                    try {
                        contentView.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(26f, 26f, android.graphics.Shader.TileMode.CLAMP));
                    } catch (Throwable ignored) {}
                }
                contentView.setAlpha(0.55f);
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
        MyApplication.showInterstitialAd(this, () -> super.onBackPressed());
    }

    private void Next_LanguageSelectActivity1() {
        Intent intent = new Intent(Task_MainActivity.this, Task_LanguageSelectActivity.class);
        intent.putExtra("from", "from_preparation");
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
    }

    private void handleNotificationIntent(Intent intent) {
        if (intent == null) return;
        String target = intent.getStringExtra(com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LocalNotificationReceiver.EXTRA_TARGET_TYPE);
        if (target == null || target.trim().isEmpty()) return;

        // Clear intent extra to avoid duplicate handling on configuration change
        intent.removeExtra(com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LocalNotificationReceiver.EXTRA_TARGET_TYPE);

        Log.d(TAG, "🚀 Navigating from offline Notification to: " + target);

        String upperTarget = target.trim().toUpperCase(java.util.Locale.ROOT);
        switch (upperTarget) {
            case "EXAM":
                Next_LanguageSelectActivity1();
                break;
            case "SYMBOL":
                if (Task_TrafficSignsLimitManager.isUnlocked(this)) {
                    Intent sIntent = new Intent(this, Task_LanguageSelectActivity.class);
                    sIntent.putExtra("from", "from_symbol");
                    startActivity(sIntent);
                } else {
                    Task_TrafficSignsLimitManager.showUnlockDialog(this, "english", () -> {
                        updateTrafficSignsBadge();
                        Intent sIntent = new Intent(this, Task_LanguageSelectActivity.class);
                        sIntent.putExtra("from", "from_symbol");
                        startActivity(sIntent);
                    });
                }
                break;
            case "RULES":
            case "SAFETY":
                Next_RulesActivity();
                break;
            case "FUEL":
                startActivity(new Intent(this, Task_FuelCityActivity.class));
                break;
            case "DOCUMENT":
            case "PUC":
            case "INSURANCE":
                startActivity(new Intent(this, Task_ExpiryReminderActivity.class));
                break;
            case "LOAN":
            case "CALCULATOR":
                startActivity(new Intent(this, Task_LoanEmiActivity.class));
                break;
            case "MILEAGE":
                startActivity(new Intent(this, Task_MileageCalculatorActivity.class));
                break;
            case "OFFICE":
                startActivity(new Intent(this, Task_OficeActivity.class));
                break;
            case "CHALLAN":
                startActivity(new Intent(this, Task_ChallanSearchActivity.class));
                break;
            case "RESALE":
                startActivity(new Intent(this, Task_ResaleEstimatorActivity.class));
                break;
            default:
                break;
        }
    }
}
