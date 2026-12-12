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
    private static long loadRequestTimestamp = 0;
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

            final long[] showStartTimeHolder = {System.currentTimeMillis()};
            adToShow.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdDismissedFullScreenContent() {
                    super.onAdDismissedFullScreenContent();
                    long duration = System.currentTimeMillis() - showStartTimeHolder[0];
                    boolean isHalfWatched = !isUserEarnReward;
                    Log.d(TAG, "👋 [REWARD_AD] User dismissed Ad. Duration: " + duration + "ms, Reward earned: " + isUserEarnReward);
                    Task_AnalyticsManager.getInstance(context).trackAdDismissed(
                            Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName, duration, isHalfWatched);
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
                    showStartTimeHolder[0] = System.currentTimeMillis();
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

            try {
                adToShow.setImmersiveMode(true);
                adToShow.show(context, rewardItem -> {
                    isUserEarnReward = true;
                    Log.d(TAG, "🏆 [REWARD_AD] User earned reward!");
                    Task_AnalyticsManager.getInstance(context).trackAdRewardEarned(
                            Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName,
                            rewardItem.getType(), rewardItem.getAmount());
                });
            } catch (Exception e) {
                Log.e(TAG, "❌ [REWARD_AD] Exception in adToShow.show: " + e.getMessage());
                if (onAdLoadInterface != null) onAdLoadInterface.onAdFail();
            }
            return;
        }

        // Case 2: On-demand loading with animated dialog and safety timeout
        if (isLoading && (System.currentTimeMillis() - loadRequestTimestamp) < 9000L) {
            Log.d(TAG, "⏳ [REWARD_AD] Request already in progress. Ignoring duplicate tap.");
            return;
        }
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
        loadRequestTimestamp = System.currentTimeMillis();
        final long loadStartTime = loadRequestTimestamp;
        final Task_AnalyticsManager.AdRequestTracker tracker = Task_AnalyticsManager.getInstance(context)
                .trackAdRequest(Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName);

        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder.incrementCounter(context, "ad_requests_ui");
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder.log(TAG, "📡 [REWARD_AD] Requesting Rewarded Ad for " + screenName);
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

                    final long[] showStartTimeHolder = {System.currentTimeMillis()};
                    rewardedAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                        @Override
                        public void onAdDismissedFullScreenContent() {
                            super.onAdDismissedFullScreenContent();
                            long duration = System.currentTimeMillis() - showStartTimeHolder[0];
                            boolean isHalfWatched = !isUserEarnReward;
                            Log.d(TAG, "👋 [REWARD_AD] User dismissed on-demand Ad. Duration: " + duration + "ms, Reward earned: " + isUserEarnReward);
                            Task_AnalyticsManager.getInstance(context).trackAdDismissed(
                                    Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName, duration, isHalfWatched);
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
                            showStartTimeHolder[0] = System.currentTimeMillis();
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

                    try {
                        rewardedAd.setImmersiveMode(true);
                        rewardedAd.show(context, rewardItem -> {
                            isUserEarnReward = true;
                            Log.d(TAG, "🏆 [REWARD_AD] User EARNED reward!");
                            Task_AnalyticsManager.getInstance(context).trackAdRewardEarned(
                                    Task_AnalyticsManager.FORMAT_REWARDED, adUnitId, placement, screenName,
                                    rewardItem != null ? rewardItem.getType() : "on_demand_reward",
                                    rewardItem != null ? rewardItem.getAmount() : 1);
                        });
                    } catch (Exception e) {
                        Log.e(TAG, "❌ [REWARD_AD] Exception in rewardedAd.show: " + e.getMessage());
                        if (onAdLoadInterface != null) onAdLoadInterface.onAdFail();
                    }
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

        private static String getResolvedLanguage(Activity activity) {
        if (activity == null) return "english";
        String lang = null;
        if (activity.getIntent() != null) {
            lang = activity.getIntent().getStringExtra("language");
            if (lang == null || lang.trim().isEmpty()) {
                lang = activity.getIntent().getStringExtra("user_selected_language");
            }
        }
        if (lang == null || lang.trim().isEmpty()) {
            try {
                Task_PreferenceClass pref = new Task_PreferenceClass(activity);
                lang = pref.getDataType("user_selected_language", "");
                if (lang.isEmpty()) {
                    lang = pref.getDataType("last_selected_language", "");
                }
            } catch (Exception ignored) {}
        }
        if (lang == null || lang.trim().isEmpty()) {
            return "english";
        }
        return lang.trim().toLowerCase();
    }

    private static String getBadgeText(String lang) {
        switch (lang) {
            case "gujarati":
                return "🎬 રિવોર્ડ વિડિયો લોડિંગ...";
            case "hindi":
                return "🎬 रिवॉर्ड वीडियो लोड हो रहा है...";
            case "marathi":
                return "🎬 रिवॉर्ड व्हिडिओ लोड होत आहे...";
            case "kannada":
                return "🎬 ರಿವಾರ್ಡ್ ವೀಡಿಯೊ ಲೋಡ್ ಆಗುತ್ತಿದೆ...";
            case "telugu":
                return "🎬 రివార్డ్ వీడియో లోడ్ అవుతోంది...";
            case "tamil":
                return "🎬 வெகுமதி வீடியோ ஏற்றப்படுகிறது...";
            default:
                return "🎬 Loading Reward Video...";
        }
    }

    private static String getCancelText(String lang) {
        switch (lang) {
            case "gujarati":
                return "રદ કરો (Cancel)";
            case "hindi":
                return "रद्द करें (Cancel)";
            case "marathi":
                return "रद्द करा (Cancel)";
            case "kannada":
                return "ರದ್ದುಮಾಡಿ (Cancel)";
            case "telugu":
                return "రద్దు చేయండి (Cancel)";
            case "tamil":
                return "ரத்து செய் (Cancel)";
            default:
                return "Cancel";
        }
    }

    private static String[][] getMessagesForLanguage(String lang) {
        switch (lang) {
            case "gujarati":
                return new String[][]{
                        {"ટ્રાફિક સિગ્નલ ક્લિયર થઈ રહ્યું છે! 👮‍♂️🚦", "સીટી વાગી રહી છે... બસ થોડી સેકન્ડમાં વિડિયો શરૂ થશે!\nAd is loading, please wait 2-3 sec..."},
                        {"લાલ લાઈટમાંથી લીલી લાઈટ થઈ રહી છે... 🔴🟡🟢", "જાહેરાત બસ લોડ થઈ જ ગઈ છે, થોડીવાર રાહ જુઓ...\nTraffic clearing, almost ready..."},
                        {"ગાડી આગળ વધારવા માટે તૈયાર રહો! 🚗💨", "વિડિયો જોઈને ફીચર ફ્રીમાં અનલોક કરો 🎁\nStarting reward video now..."}
                };
            case "hindi":
                return new String[][]{
                        {"ट्रैफिक सिग्नल क्लियर हो रहा है! 👮‍♂️🚦", "सीटी बज रही है... बस कुछ ही सेकंड में वीडियो शुरू होगा!\nAd is loading, please wait 2-3 sec..."},
                        {"लाल बत्ती से हरी बत्ती हो रही है... 🔴🟡🟢", "विज्ञापन लोड हो चुका है, थोड़ा इंतजार करें...\nTraffic clearing, almost ready..."},
                        {"गाड़ी आगे बढ़ाने के लिए तैयार रहें! 🚗💨", "वीडियो देखकर फीचर मुफ्त में अनलॉक करें 🎁\nStarting reward video now..."}
                };
            case "marathi":
                return new String[][]{
                        {"ट्रॅफिक सिग्नल क्लिअर होत आहे! 👮‍♂️🚦", "शिट्टी वाजत आहे... अवघ्या काही सेकंदात व्हिडिओ सुरू होईल!\nAd is loading, please wait 2-3 sec..."},
                        {"लाल दिव्याचा हिरवा दिवा होत आहे... 🔴🟡🟢", "जाहिरात लोड झाली आहे, थोडा वेळ थांबा...\nTraffic clearing, almost ready..."},
                        {"गाडी पुढे नेण्यासाठी तयार राहा! 🚗💨", "व्हिडिओ पाहून फीचर मोफत अनलॉक करा 🎁\nStarting reward video now..."}
                };
            case "kannada":
                return new String[][]{
                        {"ಟ್ರಾಫಿಕ್ ಸಿಗ್ನಲ್ ತೆರವಾಗುತ್ತಿದೆ! 👮‍♂️🚦", "ಶಿಳ್ಳೆ ಮೊಳಗುತ್ತಿದೆ... ಕೆಲವೇ ಸೆಕೆಂಡುಗಳಲ್ಲಿ ವೀಡಿಯೊ ಪ್ರಾರಂಭವಾಗಲಿದೆ!\nAd is loading, please wait 2-3 sec..."},
                        {"ಕೆಂಪು ದೀಪ ಹಸಿರು ದೀಪವಾಗುತ್ತಿದೆ... 🔴🟡🟢", "ಜಾಹೀರಾತು ಲೋಡ್ ಆಗಿದೆ, ದಯವಿಟ್ಟು ಸ್ವಲ್ಪ ನಿರೀಕ್ಷಿಸಿ...\nTraffic clearing, almost ready..."},
                        {"ವಾಹನ ಚಾಲನೆಗೆ ಸಿದ್ಧರಾಗಿ! 🚗💨", "ವೀಡಿಯೊ ವೀಕ್ಷಿಸಿ ಉಚಿತವಾಗಿ ಅನ್‌ಲಾಕ್ ಮಾಡಿ 🎁\nStarting reward video now..."}
                };
            case "telugu":
                return new String[][]{
                        {"ట్రాఫిక్ సిగ్నల్ క్లియర్ అవుతోంది! 👮‍♂️🚦", "విజిల్ మోగుతోంది... కొద్ది సెకన్లలో వీడియో ప్రారంభమవుతుంది!\nAd is loading, please wait 2-3 sec..."},
                        {"ఎరుపు లైట్ నుండి ఆకుపచ్చ లైట్ అవుతోంది... 🔴🟡🟢", "యాడ్ లోడ్ అయ్యింది, కాసేపు వేచి ఉండండి...\nTraffic clearing, almost ready..."},
                        {"ముందుకు వెళ్ళడానికి సిద్ధంగా ఉండండి! 🚗💨", "వీడియో చూసి ఉచితంగా అన్‌లాక్ చేయండి 🎁\nStarting reward video now..."}
                };
            case "tamil":
                return new String[][]{
                        {"போக்குவரத்து சிக்னல் தெளிவாகிறது! 👮‍♂️🚦", "விசில் சத்தம் கேட்கிறது... சில நொடிகளில் வீடியோ தொடங்கும்!\nAd is loading, please wait 2-3 sec..."},
                        {"சிவப்பு விளக்கு பச்சையாக மாறுகிறது... 🔴🟡🟢", "விளம்பரம் தயாராகிவிட்டது, சிறிது நேரம் காத்திருக்கவும்...\nTraffic clearing, almost ready..."},
                        {"வாகனத்தை இயக்க தயாராகுங்கள்! 🚗💨", "வீடியோ பார்த்து இலவசமாக அன்லாக் செய்யுங்கள் 🎁\nStarting reward video now..."}
                };
            default: // English
                return new String[][]{
                        {"Traffic Signal Clearing! 👮‍♂️🚦", "Whistle is blowing... Video starting in a few seconds!\nAd is loading, please wait 2-3 sec..."},
                        {"Red Light Turning Green... 🔴🟡🟢", "Ad is loaded, almost ready...\nTraffic clearing, please wait..."},
                        {"Get Ready to Accelerate! 🚗💨", "Watch video to unlock feature for free 🎁\nStarting reward video now..."}
                };
        }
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

            String lang = getResolvedLanguage(activity);
            final String[][] funnyMessages = getMessagesForLanguage(lang);

            final TextView tvBadge = dialogView.findViewById(R.id.tvRewardLoadingBadge);
            if (tvBadge != null) {
                tvBadge.setText(getBadgeText(lang));
            }

            final TextView tvTitle = dialogView.findViewById(R.id.tvRewardLoadingTitle);
            final TextView tvSubtitle = dialogView.findViewById(R.id.tvRewardLoadingSubtitle);

            if (tvTitle != null) {
                tvTitle.setText(funnyMessages[0][0]);
            }
            if (tvSubtitle != null) {
                tvSubtitle.setText(funnyMessages[0][1]);
            }

            final TextView btnCancel = dialogView.findViewById(R.id.btnCancelRewardLoading);
            if (btnCancel != null) {
                btnCancel.setText(getCancelText(lang));
                btnCancel.setOnClickListener(v -> {
                    dismissLoadingDialog();
                    if (onCancel != null) {
                        onCancel.run();
                    }
                });
            }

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
        if (alertDialog != null) {
            try {
                if (alertDialog.isShowing()) {
                    alertDialog.dismiss();
                }
            } catch (Exception ignored) {}
            alertDialog = null;
        }
    }

    public interface OnRewardAdLoadInterface {
        void onAdClose(boolean isWithReward);
        void onAdFail();
    }
}
