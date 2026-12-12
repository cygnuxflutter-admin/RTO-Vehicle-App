package com.vehicle.information.trending.rtoexam.rto.Task_adManager;

import android.util.Log;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.vehicle.information.trending.rtoexam.rto.BuildConfig;
import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Task_InterstitialAdManager {

    public static final String TAG = "RTO_ADS";
    private static final String LOG_PREFIX = "[INTERSTITIAL] ";
    private static final String TEST_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712";
    private static final long COOLDOWN_MS = 2000; // 2s Anti-Spam cooldown timer
    private static final long TIMEOUT_FALLBACK_MS = 4000; // 4s non-blocking fallback dialog

    // Timestamp tracking for Cooldown and App Open Ad synchronization
    private static long lastInterstitialDismissTime = 0;
    public static volatile long lastInterstitialShowTime = 0;

    // Double-click / rapid-click throttling & in-flight state tracking
    private static long lastAdClickTime = 0;
    private static volatile boolean isAdInProgress = false;

    public static synchronized boolean isFastAdClick() {
        long now = android.os.SystemClock.elapsedRealtime();
        if (isAdInProgress || (now - lastAdClickTime < 900L)) {
            return true;
        }
        lastAdClickTime = now;
        return false;
    }

    public static synchronized void setAdInProgress(boolean inProgress) {
        isAdInProgress = inProgress;
    }

    private final Context context;
    private final Task_PreferenceClass preferenceClass;
    private InterstitialAd admobInterstitialAd = null;
    private boolean isLoading = false;
    private long loadTime = 0;
    private long showStartTime = 0;

    public interface OnAdLoadInterface {
        void onAdClose();
    }

    private interface PendingAdLoadCallback {
        void onAdReady(InterstitialAd ad);
        void onAdFailed(LoadAdError error);
    }
    private PendingAdLoadCallback pendingAdLoadCallback = null;

    private static void recordLog(String message) {
        Task_AdLogRecorder.log(TAG, LOG_PREFIX + message);
    }

    public Task_InterstitialAdManager(Context context) {
        this.context = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        this.preferenceClass = new Task_PreferenceClass(this.context);
        recordLog("⚙️ [" + getFormattedTime() + "] [INITIALIZED] InterstitialAdManager ready | TestMode=" + BuildConfig.DEBUG);
    }

    public static String getFormattedTime() {
        return new SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(new Date());
    }

    public static String getAdMobErrorReason(int code) {
        switch (code) {
            case 0:
                return "Code 0 (INTERNAL_ERROR - Google AdMob server issue)";
            case 1:
                return "Code 1 (INVALID_REQUEST - Invalid Ad Unit ID or parameters)";
            case 2:
                return "Code 2 (NETWORK_ERROR - Slow connection or device offline)";
            case 3:
                return "Code 3 (NO_FILL - AdMob inventory unavailable for this request)";
            default:
                return "Code " + code + " (UNKNOWN_ERROR)";
        }
    }

    public String getAdmobInterstitialAdId() {
        if (BuildConfig.DEBUG) {
            recordLog("🧪 [INTERSTITIAL] DEBUG mode: Using Google test ID (" + TEST_AD_UNIT_ID + ")");
            return TEST_AD_UNIT_ID;
        }
        String id = preferenceClass.getAdsId("interstitial_ad");
        recordLog("🔑 [INTERSTITIAL] Strictly resolving Ad ID from key 'interstitial_ad' -> " + id);
        return (id != null && id.trim().startsWith("ca-app-pub-")) ? id.trim() : "";
    }

    public String getAdUnitId() {
        return getAdmobInterstitialAdId();
    }

    public boolean isAdmobAdAvailable() {
        return admobInterstitialAd != null && (System.currentTimeMillis() - loadTime) < 3600000; // 1-hour TTL
    }

    public boolean isAdAvailable() {
        return isAdmobAdAvailable();
    }

    public void fetchAdMobAd() {
        fetchAdMobAd("Background");
    }

    public void loadAd(final String fromScreen) {
        fetchAdMobAd(fromScreen);
    }

    public void fetchAdMobAd(final String fromScreen) {
        MyApplication app = MyApplication.getInstance();
        if (app != null && !app.hasUiStarted()) {
            Task_AdLogRecorder.incrementCounter(context, "ad_bg_blocked");
            recordLog("🛡️ [" + getFormattedTime() + "] [BLOCKED] Aborting interstitial request in background process (no UI Activity started).");
            return;
        }
        if (app != null) {
            app.ensureAdsInitialized();
        }
        String screen = (fromScreen != null && !fromScreen.trim().isEmpty()) ? fromScreen : "Background";
        if ("Background".equalsIgnoreCase(screen)) {
            Activity currentAct = MyApplication.getInstance().getCurrentActivity();
            if (currentAct != null) {
                screen = currentAct.getClass().getSimpleName();
            }
        }
        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(context);
        if (!rcManager.isAdsGloballyEnabled() || !rcManager.isInterstitialAdGloballyEnabled()) {
            recordLog("🔴 [" + getFormattedTime() + "] [BLOCKED] Interstitial ads globally disabled in Remote Config for Screen: '" + screen + "'");
            return;
        }

        // Tier-Wise Hourly & Daily Capping Guard: completely abort ad request to AdMob if limit reached!
        if (Task_InterstitialLimitManager.getInstance(context).isLimitReached()) {
            String reason = Task_InterstitialLimitManager.getInstance(context).getLimitReason();
            recordLog("🛑 [" + getFormattedTime() + "] [CAPPING_BLOCKED] Interstitial " + reason 
                + " limit reached! Aborting AdMob request to preserve high match rate.");
            return;
        }

        // Strict Screen-Level / Tier guard: if this screen has interstitial disabled, do NOT preload!
        if (!"Background".equalsIgnoreCase(screen) && !rcManager.isInterstitialAdEnabled(screen)) {
            recordLog("🔴 [" + getFormattedTime() + "] [BLOCKED] Interstitial ad disabled for screen '" + screen + "' via Remote Config / Tier. Aborting preload request.");
            return;
        }

        final String finalScreen = screen;
        final String adUnitId = getAdmobInterstitialAdId();
        if (adUnitId.isEmpty()) {
            recordLog("🔴 [" + getFormattedTime() + "] [CONFIG_MISSING] Valid Interstitial AdUnitId not found for Screen: '" + screen + "'");
            return;
        }

        if (isAdmobAdAvailable()) {
            recordLog("⚡ [" + getFormattedTime() + "] [ALREADY_CACHED] Interstitial already in RAM cache and ready for Screen: '" + screen + "'");
            return;
        }

        if (isLoading) {
            recordLog("⏳ [" + getFormattedTime() + "] [ALREADY_LOADING] Request already in progress for Screen: '" + screen + "'");
            return;
        }

        isLoading = true;
        Task_AdLogRecorder.incrementCounter(context, "ad_requests_ui");
        final long requestStartTime = System.currentTimeMillis();
        recordLog("🔄 [" + getFormattedTime() + "] [AD_REQUEST] Starting load for Screen: '" + screen + "' | AdUnitID: " + adUnitId);

        final Task_AnalyticsManager.AdRequestTracker tracker = Task_AnalyticsManager.getInstance(context)
                .trackAdRequest(Task_AnalyticsManager.FORMAT_INTERSTITIAL, adUnitId, "interstitial_" + finalScreen, finalScreen);

        AdRequest request = new AdRequest.Builder().build();
        InterstitialAd.load(context, adUnitId, request, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                isLoading = false;
                loadTime = System.currentTimeMillis();
                admobInterstitialAd = interstitialAd;

                final long duration = loadTime - requestStartTime;
                recordLog("✅ [" + getFormattedTime() + "] [AD_LOADED] Successfully loaded in " + duration + "ms! (Screen: '" + finalScreen + "') -> Stored in RAM cache");
                Task_AnalyticsManager.getInstance(context).trackAdLoaded(tracker, false);

                if (pendingAdLoadCallback != null) {
                    PendingAdLoadCallback cb = pendingAdLoadCallback;
                    pendingAdLoadCallback = null;
                    cb.onAdReady(interstitialAd);
                }

                admobInterstitialAd.setOnPaidEventListener(adValue -> {
                    recordLog("💰 [" + getFormattedTime() + "] [REVENUE_ILRD] Screen: '" + finalScreen + "' | Value: " + adValue.getValueMicros()
                            + " micros (" + adValue.getCurrencyCode() + ") | Precision: " + adValue.getPrecisionType());
                    Task_AnalyticsManager.getInstance(context).trackAdRevenue(
                            Task_AnalyticsManager.FORMAT_INTERSTITIAL,
                            adUnitId,
                            "interstitial_" + finalScreen,
                            finalScreen,
                            adValue,
                            "AdMob"
                    );
                });
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                isLoading = false;
                admobInterstitialAd = null;
                final long duration = System.currentTimeMillis() - requestStartTime;
                recordLog("❌ [" + getFormattedTime() + "] [AD_LOAD_FAILED] Failed on Screen: '" + finalScreen + "' after " + duration + "ms"
                        + " | Reason: " + getAdMobErrorReason(loadAdError.getCode()) + " | Message: " + loadAdError.getMessage());
                Task_AnalyticsManager.getInstance(context).trackAdLoadFailed(tracker, loadAdError.getCode(), loadAdError.getMessage());

                if (pendingAdLoadCallback != null) {
                    PendingAdLoadCallback cb = pendingAdLoadCallback;
                    pendingAdLoadCallback = null;
                    cb.onAdFailed(loadAdError);
                }
            }
        });
    }

    public void showAdIfAvailable(Activity activity, OnAdLoadInterface onAdLoadInterface) {
        showInterstitialAd(activity, onAdLoadInterface);
    }

    public void showInterstitialAd(Activity activity, OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            recordLog("⚠️ [" + getFormattedTime() + "] [SKIPPED] Activity is null or finishing.");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }

        if (isFastAdClick()) {
            recordLog("🛑 [" + getFormattedTime() + "] [DOUBLE_CLICK_PREVENTED] Rapid double click blocked in showInterstitialAd.");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }

        final String screenName = activity.getClass().getSimpleName();
        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isInterstitialAdEnabled(activity)) {
            recordLog("🔴 [" + getFormattedTime() + "] [DISABLED] Interstitial Ads disabled for Screen: '" + screenName + "'");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }

        int targetInterval = rcManager.getInterstitialClickCount(activity);
        if (targetInterval <= 0) {
            targetInterval = preferenceClass.getAdsStatus("interstitial_count");
        }
        if (targetInterval <= 0) targetInterval = 4; // Default to 4 clicks

        int currentCount = preferenceClass.getInt("getClickCount", 0) + 1;
        int userTier = preferenceClass.getUserVisitTier();
        int totalOpens = preferenceClass.getUserAppOpenCount();
        recordLog("📊 [" + getFormattedTime() + "] [CLICK_COUNT] Screen: '" + screenName + "' | UserTier: Tier " + userTier + " (Launch #" + totalOpens + ") | Click: " + currentCount + " / Target: " + targetInterval);
        Log.d("USER_TIER", "👉 [CLICK_EVENT] Screen: " + screenName + " | User Tier " + userTier + " | Click " + currentCount + " of " + targetInterval + (currentCount >= targetInterval ? " -> AD SHOWING NOW! 🎬" : ""));

        try {
            android.os.Bundle clickBundle = new android.os.Bundle();
            clickBundle.putString("screen_name", screenName);
            clickBundle.putInt("click_count", currentCount);
            clickBundle.putInt("target_interval", targetInterval);
            clickBundle.putInt("user_tier", userTier);
            clickBundle.putInt("total_opens", totalOpens);
            Task_AnalyticsManager.getInstance(activity).trackCustomEvent("user_click_counter", clickBundle);
        } catch (Exception ignored) {}

        int preLoadTarget = Math.max(1, targetInterval - 1);
        if (currentCount == preLoadTarget && !isAdmobAdAvailable() && !isLoading) {
            recordLog("⚡ [" + getFormattedTime() + "] [SMART_PRELOAD] Click " + currentCount + "/" + targetInterval + " reached. Silently preloading in background for Screen: '" + screenName + "'...");
            fetchAdMobAd(screenName);
        }

        if (currentCount < targetInterval) {
            preferenceClass.setInt("getClickCount", currentCount);
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }

        // Check Interstitial Limits before attempting to show or load
        if (Task_InterstitialLimitManager.getInstance(activity).isLimitReached()) {
            Task_InterstitialLimitManager lm = Task_InterstitialLimitManager.getInstance(activity);
            String reason = lm.getLimitReason();
            recordLog("🛑 [" + getFormattedTime() + "] [LIMIT_REACHED] Interstitial " + reason 
                + " limit reached at target clicks. Resetting counter and skipping ad.");
            Task_AnalyticsManager.getInstance(activity).trackInterstitialLimitReached(
                screenName, reason, lm.getHourlyCount(), lm.getTodayCount(), 
                rcManager.getInterstitialHourlyLimit(), rcManager.getInterstitialDailyLimit());
            preferenceClass.setInt("getClickCount", 0);
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }

        preferenceClass.setInt("getClickCount", 0);
        recordLog("🎯 [" + getFormattedTime() + "] [TARGET_REACHED] Target met (" + targetInterval + ")! Showing ad on Screen: '" + screenName + "'");
        try {
            android.os.Bundle targetBundle = new android.os.Bundle();
            targetBundle.putString("screen_name", screenName);
            targetBundle.putInt("target_interval", targetInterval);
            Task_AnalyticsManager.getInstance(activity).trackCustomEvent("interstitial_target_reached", targetBundle);
        } catch (Exception ignored) {}
        loadAndShowAdmob(activity, screenName, onAdLoadInterface);
    }

    public void showSearchAdIfAvailable(Activity activity, OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }

        if (isFastAdClick()) {
            recordLog("🛑 [" + getFormattedTime() + "] [DOUBLE_CLICK_PREVENTED] Rapid double click blocked in showSearchAdIfAvailable.");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }

        final String screenName = activity.getClass().getSimpleName();
        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isAdsGloballyEnabled() || !rcManager.isInterstitialAdGloballyEnabled() || !rcManager.isInterstitialAdEnabled(activity)) {
            recordLog("🔴 [" + getFormattedTime() + "] [DISABLED] Search Interstitial ad disabled for Screen: '" + screenName + "'");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        int searchTarget = preferenceClass.getAdsStatus("search_interstitial_count");
        if (searchTarget <= 0) searchTarget = 3;

        int currentSearchCount = preferenceClass.getInt("getSearchClickCount", 0) + 1;
        recordLog("🔍 [" + getFormattedTime() + "] [SEARCH_CLICK_COUNT] Screen: '" + screenName + "' | Click: " + currentSearchCount + " / Target: " + searchTarget);

        int preloadTrigger = Math.max(1, searchTarget - 1);
        if (currentSearchCount == preloadTrigger && !isAdmobAdAvailable() && !isLoading) {
            recordLog("⚡ [" + getFormattedTime() + "] [SEARCH_PRELOAD] Search click " + currentSearchCount + "/" + searchTarget + ". Preloading for Screen: '" + screenName + "'...");
            fetchAdMobAd("search_" + screenName);
        }

        if (currentSearchCount < searchTarget) {
            preferenceClass.setInt("getSearchClickCount", currentSearchCount);
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }

        preferenceClass.setInt("getSearchClickCount", 0);
        recordLog("🎯 [" + getFormattedTime() + "] [SEARCH_TARGET_REACHED] Search target met (" + searchTarget + ") on Screen: '" + screenName + "'");
        loadAndShowAdmob(activity, "search_" + screenName, onAdLoadInterface);
    }

    public void showInterstitialAdWithOutCount(Activity activity, OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        if (isFastAdClick()) {
            recordLog("🛑 [" + getFormattedTime() + "] [DOUBLE_CLICK_PREVENTED] Rapid double click blocked in showInterstitialAdWithOutCount.");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        final String screenName = activity.getClass().getSimpleName();
        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isAdsGloballyEnabled() || !rcManager.isInterstitialAdGloballyEnabled() || !rcManager.isInterstitialAdEnabled(activity)) {
            recordLog("🔴 [" + getFormattedTime() + "] [DISABLED] Interstitial ad disabled for Screen: '" + screenName + "'");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        setAdInProgress(true);
        recordLog("🚀 [" + getFormattedTime() + "] [DIRECT_SHOW] Showing ad directly for high-intent action on Screen: '" + screenName + "'");
        loadAndShowAdmob(activity, "high_intent_" + screenName, onAdLoadInterface);
    }

    public void forceShowInterstitialAd(Activity activity, OnAdLoadInterface onAdLoadInterface) {
        showInterstitialAdWithOutCount(activity, onAdLoadInterface);
    }

    public void showInterstitialAdWithLoader(Activity activity, OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        if (isFastAdClick()) {
            recordLog("🛑 [" + getFormattedTime() + "] [DOUBLE_CLICK_PREVENTED] Rapid double click blocked in showInterstitialAdWithLoader.");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        final String screenName = activity.getClass().getSimpleName();
        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isAdsGloballyEnabled() || !rcManager.isInterstitialAdGloballyEnabled() || !rcManager.isInterstitialAdEnabled(activity)) {
            recordLog("🔴 [" + getFormattedTime() + "] [DISABLED] Interstitial ad disabled for Screen: '" + screenName + "'");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        setAdInProgress(true);
        recordLog("🚀 [" + getFormattedTime() + "] [DIRECT_SHOW] Showing ad with loader for high-intent action on Screen: '" + screenName + "'");
        loadAndShowAdmob(activity, "high_intent_" + screenName, true, onAdLoadInterface);
    }

    public void showEDitAdIfAvailable(Activity activity, OnAdLoadInterface onAdLoadInterface) {
        int editAdCount = preferenceClass.getInt("EditScreenAdCount", 0);
        if (editAdCount <= 0) {
            recordLog("🛡️ [" + getFormattedTime() + "] [EDITOR_BYPASS] Editor ad bypassed to protect user workflow.");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        showInterstitialAd(activity, onAdLoadInterface);
    }

    public void showOnboardingInterstitialAd(Activity activity, OnAdLoadInterface onAdLoadInterface) {
        showOnboardingInterstitialAd(activity, 1, onAdLoadInterface);
    }

    public void showOnboardingInterstitialAd(Activity activity, int stepNumber, OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        if (isFastAdClick()) {
            recordLog("🛑 [" + getFormattedTime() + "] [DOUBLE_CLICK_PREVENTED] Rapid double click blocked in showOnboardingInterstitialAd.");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        final String screenName = "onboarding_" + stepNumber;
        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isAdsGloballyEnabled() || !rcManager.isInterstitialAdGloballyEnabled()
                || !rcManager.isInterstitialAdEnabled(activity)
                || !rcManager.isInterstitialAdEnabled(screenName)) {
            recordLog("🔴 [" + getFormattedTime() + "] [DISABLED] Interstitial ad disabled for step " + stepNumber + " via Remote Config ('" + screenName + "')");
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        recordLog("🚀 [" + getFormattedTime() + "] [ONBOARDING_DIRECT_SHOW] Showing onboarding interstitial (step " + stepNumber + ") on Screen: '" + screenName + "'");
        loadAndShowAdmob(activity, screenName, true, onAdLoadInterface);
    }

    public void loadAndShowAdmob(final Activity activity, final String screenName, final OnAdLoadInterface callback) {
        loadAndShowAdmob(activity, screenName, false, callback);
    }

    public void loadAndShowAdmob(final Activity activity, final String screenName, final boolean bypassCooldown, final OnAdLoadInterface callback) {
        setAdInProgress(true);
        final java.util.concurrent.atomic.AtomicBoolean callbackTriggered = new java.util.concurrent.atomic.AtomicBoolean(false);
        final OnAdLoadInterface safeCallback = () -> {
            setAdInProgress(false);
            if (callbackTriggered.compareAndSet(false, true)) {
                if (callback != null) {
                    callback.onAdClose();
                }
            }
        };

        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            safeCallback.onAdClose();
            return;
        }

        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isAdsGloballyEnabled() || !rcManager.isInterstitialAdGloballyEnabled()
                || !rcManager.isInterstitialAdEnabled(activity)
                || !rcManager.isInterstitialAdEnabled(screenName)) {
            recordLog("🔴 [" + getFormattedTime() + "] [DISABLED] Interstitial ads disabled via Remote Config for Screen: '" + screenName + "'");
            safeCallback.onAdClose();
            return;
        }

        // Interstitial Limit Guard
        if (Task_InterstitialLimitManager.getInstance(activity).isLimitReached()) {
            Task_InterstitialLimitManager lm = Task_InterstitialLimitManager.getInstance(activity);
            String reason = lm.getLimitReason();
            recordLog("🛑 [" + getFormattedTime() + "] [LIMIT_REACHED] Interstitial " + reason 
                + " limit reached (Hourly: " + lm.getHourlyCount() + "/" + rcManager.getInterstitialHourlyLimit() 
                + ", Daily: " + lm.getTodayCount() + "/" + rcManager.getInterstitialDailyLimit() 
                + "). Skipping show & preventing ad request.");
            Task_AnalyticsManager.getInstance(activity).trackInterstitialLimitReached(
                screenName, reason, lm.getHourlyCount(), lm.getTodayCount(), 
                rcManager.getInterstitialHourlyLimit(), rcManager.getInterstitialDailyLimit());
            safeCallback.onAdClose();
            return;
        }

        if (!bypassCooldown) {
            long timeSinceLastDismiss = System.currentTimeMillis() - lastInterstitialDismissTime;
            if (lastInterstitialDismissTime > 0 && timeSinceLastDismiss < COOLDOWN_MS) {
                recordLog("⏳ [" + getFormattedTime() + "] [COOLDOWN_ACTIVE] Only " + timeSinceLastDismiss + "ms (< " + COOLDOWN_MS + "ms) since last ad. Skipping show.");
                safeCallback.onAdClose();
                return;
            }
        }

        if (isAdmobAdAvailable()) {
            recordLog("⚡ [" + getFormattedTime() + "] [CACHE_HIT] 0ms Latency Instant Show on Screen: '" + screenName + "'");
            presentCachedAd(activity, screenName, safeCallback);
            return;
        }

        recordLog("⏳ [" + getFormattedTime() + "] [FALLBACK_DIALOG_SHOWN] Ad not in cache. Displaying 4s fallback loader for Screen: '" + screenName + "'...");
        final Dialog[] dialogHolder = new Dialog[1];
        try {
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.task_lottie_anim_dialog);
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            dialog.show();
            dialogHolder[0] = dialog;
        } catch (Exception ignored) {}

        final Handler timeoutHandler = new Handler(Looper.getMainLooper());
        final boolean[] isCompleted = {false};
        final long fallbackStartTime = System.currentTimeMillis();

        final Runnable timeoutRunnable = () -> {
            if (!isCompleted[0]) {
                isCompleted[0] = true;
                pendingAdLoadCallback = null;
                recordLog("⏱️ [" + getFormattedTime() + "] [TIMEOUT] Ad load timed out (4s) on Screen: '" + screenName + "'. Safely dismissing dialog and resuming app flow.");
                dismissDialogSafely(dialogHolder[0]);
                safeCallback.onAdClose();
            }
        };
        timeoutHandler.postDelayed(timeoutRunnable, TIMEOUT_FALLBACK_MS);

        if (isLoading) {
            recordLog("⏳ [" + getFormattedTime() + "] [IN_FLIGHT_ATTACH] Ad already loading in background! Attaching to existing request without duplicate fetch...");
            pendingAdLoadCallback = new PendingAdLoadCallback() {
                @Override
                public void onAdReady(InterstitialAd ad) {
                    timeoutHandler.removeCallbacks(timeoutRunnable);
                    if (isCompleted[0] || activity.isFinishing() || activity.isDestroyed()) {
                        dismissDialogSafely(dialogHolder[0]);
                        return;
                    }
                    isCompleted[0] = true;
                    dismissDialogSafely(dialogHolder[0]);
                    presentCachedAd(activity, screenName, safeCallback);
                }

                @Override
                public void onAdFailed(LoadAdError error) {
                    timeoutHandler.removeCallbacks(timeoutRunnable);
                    if (!isCompleted[0]) {
                        isCompleted[0] = true;
                        dismissDialogSafely(dialogHolder[0]);
                        safeCallback.onAdClose();
                    }
                }
            };
            return;
        }

        final String adUnitId = getAdmobInterstitialAdId();
        if (adUnitId.isEmpty()) {
            timeoutHandler.removeCallbacks(timeoutRunnable);
            dismissDialogSafely(dialogHolder[0]);
            safeCallback.onAdClose();
            return;
        }

        final Task_AnalyticsManager.AdRequestTracker tracker = Task_AnalyticsManager.getInstance(activity)
                .trackAdRequest(Task_AnalyticsManager.FORMAT_INTERSTITIAL, adUnitId, "interstitial_loader_" + screenName, screenName);

        isLoading = true;
        AdRequest request = new AdRequest.Builder().build();
        InterstitialAd.load(activity.getApplicationContext(), adUnitId, request, new InterstitialAdLoadCallback() {
            @Override
            public void onAdLoaded(@NonNull InterstitialAd ad) {
                isLoading = false;
                timeoutHandler.removeCallbacks(timeoutRunnable);
                final long elapsed = System.currentTimeMillis() - fallbackStartTime;
                recordLog("✅ [" + getFormattedTime() + "] [LOADED_DURING_FALLBACK] Ad loaded in " + elapsed + "ms while dialog was visible! (Screen: '" + screenName + "')");
                Task_AnalyticsManager.getInstance(activity).trackAdLoaded(tracker, false);

                ad.setOnPaidEventListener(adValue -> {
                    recordLog("💰 [" + getFormattedTime() + "] [REVENUE_ILRD] Screen: '" + screenName + "' | Value: " + adValue.getValueMicros() + " micros");
                    Task_AnalyticsManager.getInstance(activity).trackAdRevenue(
                            Task_AnalyticsManager.FORMAT_INTERSTITIAL, adUnitId, "interstitial_" + screenName, screenName, adValue, "AdMob");
                });

                if (isCompleted[0] || activity.isFinishing() || activity.isDestroyed()) {
                    admobInterstitialAd = ad;
                    loadTime = System.currentTimeMillis();
                    dismissDialogSafely(dialogHolder[0]);
                    return;
                }
                isCompleted[0] = true;
                dismissDialogSafely(dialogHolder[0]);

                admobInterstitialAd = ad;
                loadTime = System.currentTimeMillis();
                presentCachedAd(activity, screenName, safeCallback);
            }

            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                isLoading = false;
                timeoutHandler.removeCallbacks(timeoutRunnable);
                final long elapsed = System.currentTimeMillis() - fallbackStartTime;
                recordLog("❌ [" + getFormattedTime() + "] [FALLBACK_FAILED] Load failed after " + elapsed + "ms on Screen: '" + screenName + "' | " + loadAdError.getMessage());
                Task_AnalyticsManager.getInstance(activity).trackAdLoadFailed(tracker, loadAdError.getCode(), loadAdError.getMessage());
                if (!isCompleted[0]) {
                    isCompleted[0] = true;
                    dismissDialogSafely(dialogHolder[0]);
                    safeCallback.onAdClose();
                }
            }
        });
    }

    private void presentCachedAd(final Activity activity, final String screenName, final OnAdLoadInterface safeCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || admobInterstitialAd == null) {
            safeCallback.onAdClose();
            return;
        }

        final String adUnitId = getAdmobInterstitialAdId();
        final boolean[] callbackTriggered = {false};

        Task_AnalyticsManager.getInstance(activity).trackAdShowAttempt(
                Task_AnalyticsManager.FORMAT_INTERSTITIAL, adUnitId, "interstitial_" + screenName, screenName, true);

        admobInterstitialAd.setOnPaidEventListener(adValue -> {
            recordLog("💰 [" + getFormattedTime() + "] [REVENUE_ILRD] Screen: '" + screenName + "' | Value: " + adValue.getValueMicros()
                    + " micros (" + adValue.getCurrencyCode() + ") | Precision: " + adValue.getPrecisionType());
            Task_AnalyticsManager.getInstance(activity).trackAdRevenue(
                    Task_AnalyticsManager.FORMAT_INTERSTITIAL, adUnitId, "interstitial_" + screenName, screenName, adValue, "AdMob");
        });

        admobInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdShowedFullScreenContent() {
                super.onAdShowedFullScreenContent();
                showStartTime = System.currentTimeMillis();
                lastInterstitialShowTime = showStartTime;
                Task_InterstitialLimitManager.getInstance(activity).recordImpression();
                recordLog("📺 [" + getFormattedTime() + "] [FULLSCREEN_OPENED] Interstitial now VISIBLE to user on Screen: '" + screenName + "'");
                Task_AnalyticsManager.getInstance(activity).trackAdImpression(
                        Task_AnalyticsManager.FORMAT_INTERSTITIAL, adUnitId, "interstitial_" + screenName, screenName);
            }

            @Override
            public void onAdDismissedFullScreenContent() {
                super.onAdDismissedFullScreenContent();
                final long durationShown = System.currentTimeMillis() - showStartTime;
                final boolean isHalfWatched = durationShown < 5000;
                lastInterstitialDismissTime = System.currentTimeMillis();
                lastInterstitialShowTime = lastInterstitialDismissTime;
                recordLog("🚪 [" + getFormattedTime() + "] [DISMISSED] User closed Interstitial on Screen: '" + screenName 
                        + "' (Viewed for " + durationShown + "ms, halfWatched=" + isHalfWatched + ") -> Resuming app flow.");
                recordLog("⏳ [" + getFormattedTime() + "] [COOLDOWN_STARTED] 2000ms cooldown window active.");
                Task_AnalyticsManager.getInstance(activity).trackAdDismissed(
                        Task_AnalyticsManager.FORMAT_INTERSTITIAL, adUnitId, "interstitial_" + screenName, screenName, durationShown, isHalfWatched);
                admobInterstitialAd = null;
                if (!callbackTriggered[0]) {
                    callbackTriggered[0] = true;
                    safeCallback.onAdClose();
                }
                // Smart preloading (targetInterval - 1) will load next ad just-in-time on user click,
                // avoiding unused ad requests and preserving high show rate.
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                super.onAdFailedToShowFullScreenContent(adError);
                lastInterstitialDismissTime = System.currentTimeMillis();
                recordLog("❌ [" + getFormattedTime() + "] [SHOW_FAILED] Error displaying full screen on Screen: '" + screenName + "' | " + adError.getMessage());
                Task_AnalyticsManager.getInstance(activity).trackAdShowFailed(
                        Task_AnalyticsManager.FORMAT_INTERSTITIAL, adUnitId, "interstitial_" + screenName, screenName,
                        adError.getCode(), adError.getMessage());
                admobInterstitialAd = null;
                if (!callbackTriggered[0]) {
                    callbackTriggered[0] = true;
                    safeCallback.onAdClose();
                }
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                recordLog("👆 [" + getFormattedTime() + "] [CLICKED] User clicked Interstitial ad on Screen: '" + screenName + "'");
                Task_AppOpenManager.onUserClickedAd();
                Task_AnalyticsManager.getInstance(activity).trackAdClicked(
                        Task_AnalyticsManager.FORMAT_INTERSTITIAL, adUnitId, "interstitial_" + screenName, screenName);
            }
        });

        try {
            admobInterstitialAd.setImmersiveMode(false);
            admobInterstitialAd.show(activity);
        } catch (Exception e) {
            recordLog("❌ [" + getFormattedTime() + "] [SHOW_EXCEPTION] Error invoking admobInterstitialAd.show(): " + e.getMessage());
            admobInterstitialAd = null;
            if (!callbackTriggered[0]) {
                callbackTriggered[0] = true;
                safeCallback.onAdClose();
            }
        }
    }

    private void dismissDialogSafely(Dialog dialog) {
        if (dialog != null && dialog.isShowing()) {
            try {
                dialog.dismiss();
            } catch (Exception ignored) {}
        }
    }

    public void showFaceBookInterstitial(Activity activity, OnAdLoadInterface onAdLoadInterface) {
        if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
    }
}
