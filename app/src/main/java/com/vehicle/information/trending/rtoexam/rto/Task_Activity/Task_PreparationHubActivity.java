package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.content.Intent;
import android.graphics.Color;
import android.content.res.ColorStateList;
import java.util.concurrent.TimeUnit;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.GlobalTracker;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_MistakesManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_TrafficSignsLimitManager;

public class Task_PreparationHubActivity extends AllBaseActivity {

    private RelativeLayout nativeAdContainer;
    private TextView tvMistakesBadge;
    private TextView tvMistakesSub;
    private TextView tvPrepSignsLockBadge;
    private TextView tvPrepSignsAction;
    private View btnPrepSignsAction;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#1E40AF"));
        setContentView(R.layout.task_activity_preparation_hub);

        initViews();
        loadNativeAd();
    }

    private void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> onBackPressed());
        }

        tvMistakesBadge = findViewById(R.id.tv_mistakes_badge);
        tvMistakesSub = findViewById(R.id.tv_mistakes_sub);
        tvPrepSignsLockBadge = findViewById(R.id.tv_prep_signs_lock_badge);
        tvPrepSignsAction = findViewById(R.id.tv_prep_signs_action);
        btnPrepSignsAction = findViewById(R.id.btn_prep_signs_action);
        nativeAdContainer = findViewById(R.id.native_ad_container);
        updateTrafficSignsVisuals();

        // 1. Practice Quiz (No Timer)
        View cardPractice = findViewById(R.id.card_prep_practice_quiz);
        if (cardPractice != null) {
            Task_AnimationHelper.applyTouchFeedback(cardPractice);
            cardPractice.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardPractice);
                GlobalTracker.from(Task_PreparationHubActivity.this).logFeatureOpened("hub_practice_quiz", "prep_hub");
                MyApplication.showInterstitialAd(Task_PreparationHubActivity.this, () -> {
                    Intent intent = new Intent(Task_PreparationHubActivity.this, Task_LanguageSelectActivity.class);
                    intent.putExtra("from", "from_practice");
                    startActivity(intent);
                });
            });
        }

        // 2. Official Question Bank
        View cardQuestions = findViewById(R.id.card_prep_question_bank);
        if (cardQuestions != null) {
            Task_AnimationHelper.applyTouchFeedback(cardQuestions);
            cardQuestions.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardQuestions);
                GlobalTracker.from(Task_PreparationHubActivity.this).logFeatureOpened("hub_question_bank", "prep_hub");
                MyApplication.showInterstitialAd(Task_PreparationHubActivity.this, () -> {
                    Intent intent = new Intent(Task_PreparationHubActivity.this, Task_LanguageSelectActivity.class);
                    intent.putExtra("from", "from_preparation");
                    startActivity(intent);
                });
            });
        }

        // 3. Traffic Signs & Rules
        View cardSigns = findViewById(R.id.card_prep_traffic_signs);
        if (cardSigns != null) {
            Task_AnimationHelper.applyTouchFeedback(cardSigns);
            cardSigns.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardSigns);
                GlobalTracker.from(Task_PreparationHubActivity.this).logFeatureOpened("hub_traffic_signs", "prep_hub");
                Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(Task_PreparationHubActivity.this);
                boolean isGateActive = rc.isRewardModuleEnabled("traffic_signs");
                boolean isUnlocked = Task_TrafficSignsLimitManager.isUnlocked(Task_PreparationHubActivity.this);

                if (!isGateActive || isUnlocked) {
                    MyApplication.showInterstitialAd(Task_PreparationHubActivity.this, () -> {
                        Intent intent = new Intent(Task_PreparationHubActivity.this, Task_LanguageSelectActivity.class);
                        intent.putExtra("from", "from_symbol");
                        startActivity(intent);
                    });
                } else {
                    Task_TrafficSignsLimitManager.showUnlockDialog(Task_PreparationHubActivity.this, "english", () -> {
                        updateTrafficSignsVisuals();
                        Intent intent = new Intent(Task_PreparationHubActivity.this, Task_LanguageSelectActivity.class);
                        intent.putExtra("from", "from_symbol");
                        startActivity(intent);
                    });
                }
            });
        }

        // 4. Review Mistakes
        View cardMistakes = findViewById(R.id.card_prep_mistakes);
        if (cardMistakes != null) {
            Task_AnimationHelper.applyTouchFeedback(cardMistakes);
            cardMistakes.setOnClickListener(v -> {
                Task_AnimationHelper.performClickPunch(cardMistakes);
                GlobalTracker.from(Task_PreparationHubActivity.this).logFeatureOpened("hub_mistakes", "prep_hub");
                MyApplication.showInterstitialAd(Task_PreparationHubActivity.this, () -> {
                    Intent intent = new Intent(Task_PreparationHubActivity.this, Task_LanguageSelectActivity.class);
                    intent.putExtra("from", "from_practice_mistakes");
                    startActivity(intent);
                });
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateMistakesCount();
        updateTrafficSignsVisuals();
    }

    private void updateTrafficSignsVisuals() {
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        boolean isGateActive = rc.isRewardModuleEnabled("traffic_signs");
        boolean isUnlocked = Task_TrafficSignsLimitManager.isUnlocked(this);

        if (tvPrepSignsLockBadge == null) return;

        if (!isGateActive) {
            tvPrepSignsLockBadge.setVisibility(View.GONE);
            if (tvPrepSignsAction != null) tvPrepSignsAction.setText("EXPLORE SIGNS");
            if (btnPrepSignsAction != null) {
                btnPrepSignsAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D97706")));
            }
        } else if (isUnlocked) {
            long remaining = Task_TrafficSignsLimitManager.getRemainingMillis(this);
            long hours = TimeUnit.MILLISECONDS.toHours(remaining);
            tvPrepSignsLockBadge.setVisibility(View.VISIBLE);
            tvPrepSignsLockBadge.setText(hours > 0 ? "🔓 " + hours + "h left" : "🔓 Unlocked");
            tvPrepSignsLockBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DCFCE7")));
            tvPrepSignsLockBadge.setTextColor(Color.parseColor("#15803D"));
            if (tvPrepSignsAction != null) tvPrepSignsAction.setText("EXPLORE SIGNS");
            if (btnPrepSignsAction != null) {
                btnPrepSignsAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#16A34A")));
            }
        } else {
            // Locked: 24h lock active
            tvPrepSignsLockBadge.setVisibility(View.VISIBLE);
            tvPrepSignsLockBadge.setText("🔒 24 Hours");
            tvPrepSignsLockBadge.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FEF3C7")));
            tvPrepSignsLockBadge.setTextColor(Color.parseColor("#D97706"));
            if (tvPrepSignsAction != null) tvPrepSignsAction.setText("🎬 UNLOCK (24H)");
            if (btnPrepSignsAction != null) {
                btnPrepSignsAction.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D97706")));
            }
        }
    }

    private void updateMistakesCount() {
        Task_PreferenceClass pref = new Task_PreferenceClass(this);
        String lang = pref.getDataType("user_selected_language", "gujarati").toLowerCase().trim();
        int mistakes = Task_MistakesManager.getMistakesCount(this, lang);

        if (tvMistakesBadge != null) {
            if (mistakes > 0) {
                tvMistakesBadge.setText("❌ " + mistakes + " MISTAKES SAVED");
            } else {
                tvMistakesBadge.setText("✓ 0 MISTAKES");
            }
        }

        if (tvMistakesSub != null) {
            if (mistakes > 0) {
                tvMistakesSub.setText("You have " + mistakes + " incorrectly answered questions. Practice now to clear all mistakes!");
            } else {
                tvMistakesSub.setText("Great job! No mistakes recorded yet. Keep practicing to build high confidence.");
            }
        }
    }

    private void loadNativeAd() {
        Task_PreferenceClass pref = new Task_PreferenceClass(this);
        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(this);

        boolean isEnabled = rcManager.isNativeAdEnabled(this)
                && pref.getInt("PreparationHubNativeAdShow", 1) == 1;

        if (nativeAdContainer != null && isEnabled && Task_NetworkUtils.isNetworkAvailable(this)) {
            Task_NativeAdUtil.LayoutType layoutType = rcManager.getPreparationHubNativeLayoutType();
            Task_NativeAdUtil.loadNativeAd(nativeAdContainer, this, layoutType);
        } else if (nativeAdContainer != null) {
            nativeAdContainer.setVisibility(View.GONE);
        }
    }

    @Override
    public void onBackPressed() {
        MyApplication.showInterstitialAd(this, () -> super.onBackPressed());
    }
}
