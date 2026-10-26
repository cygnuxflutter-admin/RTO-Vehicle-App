package com.vehicle.information.trending.rtoexam.rto.Task_adManager;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd;

public class Task_RewardVideoManager {

    private static final String TAG = "RewardVideoManager";
    private static Task_PreferenceClass taskPreferenceClass;
    private static RewardedAd googleRewardedAd = null;
    private static RewardedInterstitialAd mRewardedInterstitialAd = null;
    private static boolean isLoading = false;
    private static boolean isUserEarnReward = false;
    private static AlertDialog alertDialog;
    private static Handler animHandler = null;
    private static Runnable animRunnable = null;

    /**
     * Preloading is intentionally disabled to maintain an optimal AdMob Show Rate (close to 100%).
     * Rewarded ads are loaded strictly ON-DEMAND when the user confirms 'Watch Ad' / 'Yes'.
     */
    public static void preloadRewardAd(final Context context) {
        // No-op to avoid early AdMob requests that hurt Show Rate.
    }

    public static boolean isRewardAdAvailable() {
        return googleRewardedAd != null || mRewardedInterstitialAd != null;
    }

    /**
     * Shows a rewarded video ad. If not already cached, loads it ON-DEMAND while showing
     * a friendly animated loading dialog with a safety timeout and cancel option.
     */
    public static void showRewardVideoAd(final Activity context, final OnRewardAdLoadInterface onAdLoadInterface) {
        if (context == null || context.isFinishing() || context.isDestroyed()) {
            Log.e(TAG, "🔴 [REWARD_AD] Cannot show - Activity is null or destroyed.");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose(true);
            return;
        }

        final String screenName = context.getClass().getSimpleName();
        final String placement = "reward_video_" + screenName;

        if (!Task_RemoteConfigManager.getInstance(context).isRewardAdGloballyEnabled()) {
            Log.d(TAG, "🔴 [REWARD_AD] Rewarded Ads disabled via Remote Config.");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose(true);
            return;
        }

        isUserEarnReward = false;
        if (taskPreferenceClass == null) {
            taskPreferenceClass = new Task_PreferenceClass(context);
        }

        // Case 1: Rewarded Ad already cached
        if (googleRewardedAd != null) {
            Log.d(TAG, "🟢 [REWARD_AD] Showing cached Rewarded Ad to user NOW!");
            Task_AnalyticsManager.getInstance(context).trackAdCacheHit(
                    Task_AnalyticsManager.FORMAT_REWARDED, placement, screenName);

            final RewardedAd adToShow = googleRewardedAd;
            googleRewardedAd = null;
            final String adUnitId = taskPreferenceClass.getAdsId("GoogleRewardedAd");

            Task_AnalyticsManager.getInstance(context).trackAdShowAttempt(
                    Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName, true);

            adToShow.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    super.onAdDismissedFullScreenContent();
                    Log.d(TAG, "👋 [REWARD_AD] User dismissed Ad. Reward earned: " + isUserEarnReward);
                    Task_AnalyticsManager.getInstance(context).trackAdDismissed(
                            Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName);
                    if (onAdLoadInterface != null) onAdLoadInterface.onAdClose(isUserEarnReward);
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                    super.onAdFailedToShowFullScreenContent(adError);
                    Log.e(TAG, "❌ [REWARD_AD] Failed to show: " + adError.getMessage());
                    Task_AnalyticsManager.getInstance(context).trackAdShowFailed(
                            Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName,
                            adError.getCode(), adError.getMessage());
                    if (onAdLoadInterface != null) onAdLoadInterface.onAdFail();
                }

                @Override
                public void onAdShowedFullScreenContent() {
                    Log.d(TAG, "✅ [REWARD_AD] Ad is now visible on screen!");
                    Task_AnalyticsManager.getInstance(context).trackAdImpression(
                            Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName);
                }

                @Override
                public void onAdClicked() {
                    super.onAdClicked();
                    Task_AppOpenManager.onUserClickedAd();
                    Task_AnalyticsManager.getInstance(context).trackAdClicked(
                            Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName);
                }
            });

            adToShow.setImmersiveMode(true);
            adToShow.show(context, rewardItem -> {
                isUserEarnReward = true;
                Log.d(TAG, "🏆 [REWARD_AD] User earned reward!");
                Task_AnalyticsManager.getInstance(context).trackAdRewardEarned(
                        Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName,
                        rewardItem.getType(), rewardItem.getAmount());
            });
            return;
        }

        // Case 2: On-demand loading with animated dialog and safety timeout
        Log.d(TAG, "📡 [REWARD_AD] User confirmed. Requesting Rewarded Ad ON-DEMAND now...");
        Task_AnalyticsManager.getInstance(context).trackAdCacheMiss(
                Task_AnalyticsManager.FORMAT_REWARDED, placement, screenName);

        // Check network connection first
        if (!Task_NetworkUtils.isNetworkAvailable(context)) {
            Toast.makeText(context, "ઇન્ટરનેટ કનેક્શન નથી. કૃપા કરીને નેટવર્ક ચેક કરો.", Toast.LENGTH_SHORT).show();
            if (onAdLoadInterface != null) onAdLoadInterface.onAdFail();
            return;
        }

        final String adUnitId = taskPreferenceClass.getAdsId("GoogleRewardedAd");
        if (adUnitId == null || adUnitId.trim().isEmpty()) {
            Task_AnalyticsManager.getInstance(context).trackAdMissingConfig(
                    Task_AnalyticsManager.FORMAT_REWARDED, placement, screenName, "GoogleRewardedAd ID empty");
            Log.e(TAG, "🔴 [REWARD_AD] No Reward Ad ID found. Skipping.");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdFail();
            return;
        }

        final Handler timeoutHandler = new Handler(Looper.getMainLooper());
        final boolean[] isRequestFinished = {false};

        // 8-second safety timeout so user is NEVER frozen if network is slow or ad network hangs
        final Runnable timeoutRunnable = () -> {
            if (!isRequestFinished[0]) {
                isRequestFinished[0] = true;
                isLoading = false;
                dismissLoadingDialog();
                Log.w(TAG, "⏱️ [REWARD_AD] Ad load timed out after 8s.");
                if (!context.isFinishing() && !context.isDestroyed()) {
                    Toast.makeText(context, "જાહેરાત લોડ થવામાં વધુ સમય લાગી રહ્યો છે. કૃપા કરીને થોડીવાર પછી પ્રયત્ન કરો.", Toast.LENGTH_SHORT).show();
                }
                if (onAdLoadInterface != null) {
                    onAdLoadInterface.onAdFail();
                }
            }
        };
        timeoutHandler.postDelayed(timeoutRunnable, 8000);

        // Show friendly loading dialog with cancel option
        showRewardLoadingDialog(context, () -> {
            if (!isRequestFinished[0]) {
                isRequestFinished[0] = true;
                isLoading = false;
                timeoutHandler.removeCallbacks(timeoutRunnable);
                Log.d(TAG, "🛑 [REWARD_AD] User clicked Cancel on loading dialog.");
                if (onAdLoadInterface != null) {
                    onAdLoadInterface.onAdFail();
                }
            }
        });

        isLoading = true;
        final long loadStartTime = System.currentTimeMillis();
        final Task_AnalyticsManager.AdRequestTracker tracker = Task_AnalyticsManager.getInstance(context)
                .trackAdRequest(Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName);

        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(context, adUnitId, adRequest, new RewardedAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                if (isRequestFinished[0] || context.isFinishing() || context.isDestroyed()) {
                    isLoading = false;
                    return;
                }

                // Minimum 2-second presentation so user gets to enjoy the funny animation & copy
                long elapsed = System.currentTimeMillis() - loadStartTime;
                long minDisplayDelay = Math.max(0, 2000 - elapsed);

                timeoutHandler.postDelayed(() -> {
                    if (isRequestFinished[0] || context.isFinishing() || context.isDestroyed()) {
                        isLoading = false;
                        return;
                    }
                    isRequestFinished[0] = true;
                    isLoading = false;
                    timeoutHandler.removeCallbacks(timeoutRunnable);
                    dismissLoadingDialog();

                    Task_AnalyticsManager.getInstance(context).trackAdLoaded(tracker, false);

                    rewardedAd.setOnPaidEventListener(adValue -> {
                        Task_AnalyticsManager.getInstance(context).trackAdRevenue(
                                Task_AnalyticsManager.FORMAT_REWARDED,
                                adUnitId,
                                placement,
                                screenName,
                                adValue,
                                "AdMob"
                        );
                    });

                    Log.d(TAG, "🎉 [REWARD_AD] On-demand ad loaded & presented! Showing ad now...");
                    Task_AnalyticsManager.getInstance(context).trackAdShowAttempt(
                            Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName, false);

                    rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdDismissedFullScreenContent() {
                            super.onAdDismissedFullScreenContent();
                            Log.d(TAG, "👋 [REWARD_AD] User dismissed on-demand Ad. Reward earned: " + isUserEarnReward);
                            Task_AnalyticsManager.getInstance(context).trackAdDismissed(
                                    Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName);
                            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose(isUserEarnReward);
                        }

                        @Override
                        public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                            super.onAdFailedToShowFullScreenContent(adError);
                            Log.e(TAG, "❌ [REWARD_AD] On-demand ad failed to show: " + adError.getMessage());
                            Task_AnalyticsManager.getInstance(context).trackAdShowFailed(
                                    Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName,
                                    adError.getCode(), adError.getMessage());
                            if (onAdLoadInterface != null) onAdLoadInterface.onAdFail();
                        }

                        @Override
                        public void onAdShowedFullScreenContent() {
                            Log.d(TAG, "✅ [REWARD_AD] On-demand ad visible on screen! (Impression counted)");
                            Task_AnalyticsManager.getInstance(context).trackAdImpression(
                                    Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName);
                        }

                        @Override
                        public void onAdClicked() {
                            super.onAdClicked();
                            Task_AppOpenManager.onUserClickedAd();
                    Task_AnalyticsManager.getInstance(context).trackAdClicked(
                                    Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName);
                        }
                    });

                    rewardedAd.setImmersiveMode(true);
                    rewardedAd.show(context, rewardItem -> {
                        isUserEarnReward = true;
                        Log.d(TAG, "🏆 [REWARD_AD] User EARNED reward!");
                        Task_AnalyticsManager.getInstance(context).trackAdRewardEarned(
                                Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName,
                                rewardItem != null ? rewardItem.getType() : "on_demand_reward",
                                rewardItem != null ? rewardItem.getAmount() : 1);
                    });
                }, minDisplayDelay);
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                if (isRequestFinished[0]) {
                    isLoading = false;
                    return;
                }
                isRequestFinished[0] = true;
                isLoading = false;
                timeoutHandler.removeCallbacks(timeoutRunnable);
                dismissLoadingDialog();

                Task_AnalyticsManager.getInstance(context).trackAdLoadFailed(
                        tracker, loadAdError.getCode(), loadAdError.getMessage());
                Log.e(TAG, "❌ [REWARD_AD] On-demand load FAILED (Code " + loadAdError.getCode() + "): " + loadAdError.getMessage());

                if (onAdLoadInterface != null) {
                    onAdLoadInterface.onAdFail();
                }
            }
        });
    }

    private static void showRewardLoadingDialog(final Activity activity, final Runnable onCancel) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        dismissLoadingDialog();
        try {
            AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(activity);
            LayoutInflater inflater = LayoutInflater.from(activity);
            View dialogView = inflater.inflate(R.layout.task_dialog_reward_loading, null);
            dialogBuilder.setView(dialogView);
            alertDialog = dialogBuilder.create();
            alertDialog.setCancelable(false);
            alertDialog.setCanceledOnTouchOutside(false);
            if (alertDialog.getWindow() != null) {
                alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
            }

            // Ensure equal 24dp padding on all 4 sides regardless of system window decorations
            FrameLayout cardRoot = dialogView.findViewById(R.id.cardRoot);
            if (cardRoot != null) {
                int padPx = (int) (24 * activity.getResources().getDisplayMetrics().density);
                cardRoot.setPadding(padPx, padPx, padPx, padPx);
            }

            // Dynamic entertaining micro-copy rotation to keep user amused and attentive
            final TextView tvTitle = dialogView.findViewById(R.id.tvRewardLoadingTitle);
            final TextView tvSubtitle = dialogView.findViewById(R.id.tvRewardLoadingSubtitle);

            final String[][] funnyMessages = {
                    {"ટ્રાફિક સિગ્નલ ક્લિયર થઈ રહ્યું છે! 👮‍♂️🚦", "સીટી વાગી રહી છે... બસ થોડી સેકન્ડમાં વિડિયો શરૂ થશે!\nAd is loading, please wait 2-3 sec..."},
                    {"લાલ લાઈટમાંથી લીલી લાઈટ થઈ રહી છે... 🔴🟡🟢", "જાહેરાત બસ લોડ થઈ જ ગઈ છે, થોડીવાર રાહ જુઓ...\nTraffic clearing, almost ready..."},
                    {"ગાડી આગળ વધારવા માટે તૈયાર રહો! 🚗💨", "વિડિયો જોઈને ફીચર ફ્રીમાં અનલોક કરો 🎁\nStarting reward video now..."}
            };

            final int[] msgIndex = {0};
            animHandler = new Handler(Looper.getMainLooper());
            animRunnable = new Runnable() {
                @Override
                public void run() {
                    if (alertDialog != null && alertDialog.isShowing()) {
                        msgIndex[0] = (msgIndex[0] + 1) % funnyMessages.length;
                        if (tvTitle != null) {
                            tvTitle.setText(funnyMessages[msgIndex[0]][0]);
                        }
                        if (tvSubtitle != null) {
                            tvSubtitle.setText(funnyMessages[msgIndex[0]][1]);
                        }
                        if (animHandler != null) {
                            animHandler.postDelayed(this, 1800);
                        }
                    }
                }
            };
            animHandler.postDelayed(animRunnable, 1800);

            View btnCancel = dialogView.findViewById(R.id.btnCancelRewardLoading);
            if (btnCancel != null) {
                btnCancel.setOnClickListener(v -> {
                    dismissLoadingDialog();
                    if (onCancel != null) {
                        onCancel.run();
                    }
                });
            }

            alertDialog.show();
        } catch (Exception ignored) {}
    }

    private static void dismissLoadingDialog() {
        if (animHandler != null) {
            if (animRunnable != null) {
                animHandler.removeCallbacks(animRunnable);
                animRunnable = null;
            }
            animHandler = null;
        }
        if (alertDialog != null && alertDialog.isShowing()) {
            try {
                alertDialog.dismiss();
            } catch (Exception ignored) {}
            alertDialog = null;
        }
    }

    public interface OnRewardAdLoadInterface {
        void onAdClose(boolean isWithReward);
        void onAdFail();
    }
}
