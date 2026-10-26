package com.vehicle.information.trending.rtoexam.rto.Task_adManager;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.vehicle.information.trending.rtoexam.rto.BuildConfig;
import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.Task_Activity.Task_SplashScreenActivity;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder;

public class Task_AppOpenManager implements DefaultLifecycleObserver, Application.ActivityLifecycleCallbacks {

    private static final String LOG_TAG = "RTO_ADS";
    public static final String TEST_AD_UNIT_ID = "ca-app-pub-3940256099942544/9257395921";

    private AppOpenAd appOpenAd = null;
    private final MyApplication myApplication;
    private static Task_PreferenceClass taskPreferenceClass;

    // Architecture & Lifecycle state flags
    private static boolean isShowingAd = false;
    private static boolean isLoadingAd = false;
    public static boolean isLoading = false; // Legacy alias
    private static boolean isCurrentActivityResumed = false;
    public static Integer AppOpenAdShow = 1;

    // Activity reference & Cache timing
    private Activity currentActivity = null;
    private long loadTime = 0;

    // Suppression flags
    private static boolean isReturningFromAdClick = false;
    private static boolean isReturningFromIntent = false;

    // Cooldown tracking
    private static long lastAppOpenShowTime = 0;

    // Splash ad completion listener for 0ms prefetch synchronization
    private interface SplashAdLoadCallback {
        void onAdReady(AppOpenAd ad);
        void onAdFailed(LoadAdError error);
    }
    private SplashAdLoadCallback pendingSplashCallback = null;

    private static void logAd(String msg) {
        Task_AdLogRecorder.log(LOG_TAG, msg);
    }

    /**
     * Production-grade AppOpenManager Constructor.
     * Registers ActivityLifecycleCallbacks and ProcessLifecycleOwner with DefaultLifecycleObserver.
     */
    public Task_AppOpenManager(MyApplication myApplication) {
        this.myApplication = myApplication;
        this.myApplication.registerActivityLifecycleCallbacks(this);
        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
        logAd("🟢 [APP_OPEN_AD] Production-Grade AppOpenManager initialized with DefaultLifecycleObserver.");
    }

    // =========================================================================
    // SUPPRESSION & STATE CONTROLLERS
    // =========================================================================

    public static void setReturningFromIntent(boolean returning) {
        isReturningFromIntent = returning;
        logAd("🛡️ [APP_OPEN_AD] setReturningFromIntent=" + returning);
    }

    public static void onUserClickedAd() {
        isReturningFromAdClick = true;
        logAd("🛡️ [APP_OPEN_AD] onUserClickedAd triggered: Foreground suppression active.");
    }

    public static boolean isShowingAd() {
        return isShowingAd;
    }

    public static boolean isLoadingAd() {
        return isLoadingAd;
    }

    public static boolean isCurrentActivityResumed() {
        return isCurrentActivityResumed;
    }

    /**
     * Resolves effective Ad Unit ID:
     * In DEBUG mode -> Google's official test ID (ca-app-pub-3940256099942544/9257395921).
     * In RELEASE mode -> Firebase Remote Config JSON ID.
     */
    public String getEffectiveAdUnitId() {
        if (BuildConfig.DEBUG) {
            logAd("🧪 [APP_OPEN_AD] DEBUG mode active: Using Google official test ID: " + TEST_AD_UNIT_ID);
            return TEST_AD_UNIT_ID;
        }

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(myApplication);
        Task_RemoteConfigManager.ForegroundAppOpenConfig config = rc.getForegroundAppOpenConfig();
        if (config != null && config.adId != null && !config.adId.trim().isEmpty()) {
            return config.adId.trim();
        }

        if (taskPreferenceClass == null) {
            taskPreferenceClass = new Task_PreferenceClass(myApplication);
        }
        String id = taskPreferenceClass.getAdsId("GoogleAppopenAd");
        if (id != null && !id.trim().isEmpty()) {
            return id.trim();
        }
        return TEST_AD_UNIT_ID;
    }

    /**
     * Continuous Preload Loop: Preloads an ad into memory if none is currently cached.
     */
    public void fetchAd() {
        if (!Task_RemoteConfigManager.getInstance(myApplication).isAdsGloballyEnabled() ||
                !Task_RemoteConfigManager.getInstance(myApplication).isAppOpenAdGloballyEnabled()) {
            logAd("🔴 [APP_OPEN_AD] RemoteConfig disabled ads globally or App Open Ad. Skipping fetch.");
            return;
        }

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(myApplication);
        Task_RemoteConfigManager.ForegroundAppOpenConfig config = rc.getForegroundAppOpenConfig();
        if (config != null && !config.enabled) {
            logAd("🔴 [APP_OPEN_AD] Foreground App Open ad disabled in Remote Config. Skipping fetch.");
            return;
        }

        if (isAdAvailable()) {
            logAd("⚡ [APP_OPEN_AD] Ad already cached and valid in memory. No new request needed.");
            return;
        }

        if (isLoadingAd) {
            logAd("⏳ [APP_OPEN_AD] Ad is already loading. Skipping duplicate request.");
            return;
        }

        final String finalAdUnitId = getEffectiveAdUnitId();
        final String placement = "app_open_background";
        final String screenName = (currentActivity != null) ? currentActivity.getClass().getSimpleName() : "Application";

        isLoadingAd = true;
        isLoading = true;

        final Task_AnalyticsManager.AdRequestTracker tracker = Task_AnalyticsManager.getInstance(myApplication)
                .trackAdRequest(Task_AnalyticsManager.FORMAT_APP_OPEN, finalAdUnitId, placement, screenName);

        logAd("📡 [APP_OPEN_AD] >>> Requesting App Open Ad (ID: " + finalAdUnitId + ") <<<");

        AdRequest request = new AdRequest.Builder().build();
        AppOpenAd.load(myApplication, finalAdUnitId, request, AppOpenAd.APP_OPEN_AD_ORIENTATION_PORTRAIT,
                new AppOpenAd.AppOpenAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull AppOpenAd ad) {
                        isLoadingAd = false;
                        isLoading = false;
                        Task_AppOpenManager.this.appOpenAd = ad;
                        Task_AppOpenManager.this.loadTime = System.currentTimeMillis();
                        Task_AnalyticsManager.getInstance(myApplication).trackAdLoaded(tracker, false);

                        ad.setOnPaidEventListener(adValue -> {
                            Task_AnalyticsManager.getInstance(myApplication).trackAdRevenue(
                                    Task_AnalyticsManager.FORMAT_APP_OPEN,
                                    finalAdUnitId,
                                    placement,
                                    screenName,
                                    adValue,
                                    "AdMob"
                            );
                        });

                        logAd("🎉 [APP_OPEN_AD] ✅ Ad LOADED successfully into memory! Ready for next foreground.");

                        if (pendingSplashCallback != null) {
                            SplashAdLoadCallback cb = pendingSplashCallback;
                            pendingSplashCallback = null;
                            cb.onAdReady(ad);
                        }
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        isLoadingAd = false;
                        isLoading = false;
                        Task_AnalyticsManager.getInstance(myApplication).trackAdLoadFailed(
                                tracker, loadAdError.getCode(), loadAdError.getMessage());
                        logAd("❌ [APP_OPEN_AD] Load failed (Code " + loadAdError.getCode() + "): " + loadAdError.getMessage());

                        if (pendingSplashCallback != null) {
                            SplashAdLoadCallback cb = pendingSplashCallback;
                            pendingSplashCallback = null;
                            cb.onAdFailed(loadAdError);
                        }
                    }
                });
    }

    /**
     * Checks if ad exists and is not expired (within 4 hours).
     */
    public boolean isAdAvailable() {
        return appOpenAd != null && wasLoadTimeLessThanNHoursAgo(4);
    }

    private boolean wasLoadTimeLessThanNHoursAgo(long numHours) {
        long dateDifference = System.currentTimeMillis() - this.loadTime;
        long numMilliSecondsPerHour = 3600000;
        return (dateDifference < (numMilliSecondsPerHour * numHours));
    }

    // =========================================================================
    // LIFECYCLE OBSERVER & TIMING FIX FOR ANDROID 13/14/15 & SAMSUNG ONE UI
    // =========================================================================

    @Override
    public void onStart(@NonNull LifecycleOwner owner) {
        logAd("🔵 [APP_OPEN_AD] Foreground detected (ProcessLifecycle onStart).");
        if (MyApplication.isAdsSplash) {
            logAd("🔵 [APP_OPEN_AD] Splash screen active. Skipping foreground open ad.");
            return;
        }

        // Android 13/14 & Samsung One UI Window Focus Fix:
        // DO NOT call appOpenAd.show() immediately on onStart().
        // Post a 400ms safe delay on Looper.getMainLooper() to avoid OS window animation timing errors.
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                showForegroundAdWithFocusCheck(0);
            }
        }, 400);
    }

    @Override
    public void onStop(@NonNull LifecycleOwner owner) {
        logAd("🟠 [APP_OPEN_AD] Background detected (ProcessLifecycle onStop).");
        if (!isAdAvailable() && !isLoadingAd && !MyApplication.isAdsSplash) {
            fetchAd();
        }
    }

    /**
     * Validates currentActivity state, Window Focus, Cooldown, and Suppression before showing ad.
     */
    private void showForegroundAdWithFocusCheck(final int retryCount) {
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(myApplication);
        if (!rc.isAdsGloballyEnabled() || !rc.isAppOpenAdGloballyEnabled()) {
            logAd("⚠️ [APP_OPEN_AD] Ads globally disabled or App Open Ads disabled.");
            return;
        }

        Task_RemoteConfigManager.ForegroundAppOpenConfig config = rc.getForegroundAppOpenConfig();
        if (config != null && !config.enabled) {
            logAd("⚠️ [APP_OPEN_AD] Foreground App Open ad disabled in Remote Config.");
            return;
        }

        // 1. Verify currentActivity is not null, not finishing, and not destroyed
        if (currentActivity == null || currentActivity.isFinishing() || currentActivity.isDestroyed()) {
            logAd("🔴 [APP_OPEN_AD] Current activity is null, finishing, or destroyed. Aborting.");
            return;
        }

        // 2. Verify current activity is NOT Splash screen or AdActivity
        String activityName = currentActivity.getClass().getName();
        if (currentActivity instanceof Task_SplashScreenActivity ||
                activityName.contains("SplashScreen") ||
                activityName.contains("AdActivity")) {
            logAd("🛡️ [APP_OPEN_AD] Current activity is Splash or AdActivity (" + activityName + "). Skipping show.");
            return;
        }

        // 3. Suppression on Ad Click
        if (config != null && config.suppressOnAdClick && isReturningFromAdClick) {
            logAd("🛡️ [APP_OPEN_AD] Suppressed: User returned after clicking an ad.");
            isReturningFromAdClick = false;
            return;
        }
        isReturningFromAdClick = false;

        // 4. Suppression on External Intent (Camera / Gallery Picker)
        if (config != null && config.suppressOnIntent && isReturningFromIntent) {
            logAd("🛡️ [APP_OPEN_AD] Suppressed: User returned from external intent.");
            isReturningFromIntent = false;
            return;
        }
        isReturningFromIntent = false;

        // 5. Cooldown check
        int cooldownSeconds = (config != null && config.cooldownSeconds > 0) ? config.cooldownSeconds : 5;
        long timeSinceLastAd = System.currentTimeMillis() - lastAppOpenShowTime;
        if (lastAppOpenShowTime > 0 && timeSinceLastAd < (cooldownSeconds * 1000L)) {
            logAd("⏳ [APP_OPEN_AD] Cooldown active (" + (timeSinceLastAd / 1000) + "s < " + cooldownSeconds + "s). Skipping to prevent excessive popups.");
            return;
        }

        // Interstitial Ad conflict guard: prevent App Open Ad immediately after closing an Interstitial
        long timeSinceLastInterstitial = System.currentTimeMillis() - Task_InterstitialAdManager.lastInterstitialShowTime;
        if (Task_InterstitialAdManager.lastInterstitialShowTime > 0 && timeSinceLastInterstitial < (cooldownSeconds * 1000L)) {
            logAd("⏳ [APP_OPEN_AD] Interstitial cooldown active (" + (timeSinceLastInterstitial / 1000) + "s < " + cooldownSeconds + "s). Skipping to prevent double ad popup.");
            return;
        }

        // 6. Samsung One UI & Android 13/14 Window Focus Check
        if (!currentActivity.hasWindowFocus()) {
            if (retryCount < 3) {
                logAd("⚠️ [APP_OPEN_AD] Activity lacks window focus. Retrying in 300ms window buffer (attempt " + (retryCount + 1) + ")...");
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        showForegroundAdWithFocusCheck(retryCount + 1);
                    }
                }, 300);
                return;
            } else {
                logAd("🔴 [APP_OPEN_AD] Window focus not acquired after retry buffer. Proceeding with safe display check.");
                if (isCurrentActivityResumed && !currentActivity.isFinishing() && !currentActivity.isDestroyed() && !isShowingAd && isAdAvailable()) {
                    showAd(currentActivity, null);
                    return;
                }
                return;
            }
        }

        // 7. Show ad if available, else fetch
        if (!isShowingAd && isAdAvailable()) {
            logAd("🟢 [APP_OPEN_AD] >>> SHOWING FOREGROUND APP OPEN AD NOW <<<");
            showAd(currentActivity, null);
        } else {
            logAd("ℹ️ [APP_OPEN_AD] Ad not ready. Preloading into cache for future foreground...");
            if (!isAdAvailable() && !isLoadingAd) {
                fetchAd();
            }
        }
    }

    /**
     * Displays the AppOpenAd and handles dismissal/failure callbacks with Continuous Preload.
     */
    private void showAd(final Activity activity, final MyApplication.OnShowAdCompleteListener listener) {
        if (appOpenAd == null) {
            if (listener != null) listener.onShowAdComplete();
            return;
        }

        final String adUnitId = getEffectiveAdUnitId();
        final String screenName = activity.getClass().getSimpleName();
        final String placement = "foreground_app_open_" + screenName;

        Task_AnalyticsManager.getInstance(activity).trackAdShowAttempt(
                Task_AnalyticsManager.FORMAT_APP_OPEN, adUnitId, placement, screenName, true);

        appOpenAd.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdShowedFullScreenContent() {
                isShowingAd = true;
                logAd("✅ [APP_OPEN_AD] Ad impression recorded.");
                Task_AnalyticsManager.getInstance(myApplication).trackAdImpression(
                        Task_AnalyticsManager.FORMAT_APP_OPEN, adUnitId, placement, screenName);
            }

            @Override
            public void onAdDismissedFullScreenContent() {
                logAd("👋 [APP_OPEN_AD] Ad dismissed by user.");
                lastAppOpenShowTime = System.currentTimeMillis();
                Task_AnalyticsManager.getInstance(myApplication).trackAdDismissed(
                        Task_AnalyticsManager.FORMAT_APP_OPEN, adUnitId, placement, screenName);
                appOpenAd = null;
                isShowingAd = false;

                if (listener != null) {
                    listener.onShowAdComplete();
                }

                // CONTINUOUS PRELOAD LOOP: Immediately fetch next ad into memory
                fetchAd();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                logAd("❌ [APP_OPEN_AD] Failed to show ad: " + adError.getMessage());
                lastAppOpenShowTime = System.currentTimeMillis();
                Task_AnalyticsManager.getInstance(myApplication).trackAdShowFailed(
                        Task_AnalyticsManager.FORMAT_APP_OPEN, adUnitId, placement, screenName,
                        adError.getCode(), adError.getMessage());
                appOpenAd = null;
                isShowingAd = false;

                if (listener != null) {
                    listener.onShowAdComplete();
                }

                // CONTINUOUS PRELOAD LOOP: Immediately fetch next ad into memory
                fetchAd();
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                isReturningFromAdClick = true;
                Task_AnalyticsManager.getInstance(myApplication).trackAdClicked(
                        Task_AnalyticsManager.FORMAT_APP_OPEN, adUnitId, placement, screenName);
            }
        });

        isShowingAd = true;
        appOpenAd.setImmersiveMode(false);
        appOpenAd.show(activity);
    }

    // =========================================================================
    // SPLASH SCREEN (COLD START) FLOW WITH SMART TIMEOUT BUFFER
    // =========================================================================

    public void showAdIfSplashAvailable(@NonNull final Activity activity, @NonNull final MyApplication.OnShowAdCompleteListener onShowAdCompleteListener) {
        final String screenName = activity.getClass().getSimpleName();
        final String placement = "splash_app_open";

        if (!Task_RemoteConfigManager.getInstance(myApplication).isAdsGloballyEnabled() ||
                !Task_RemoteConfigManager.getInstance(myApplication).isAppOpenAdGloballyEnabled()) {
            logAd("⚠️ [APP_OPEN_AD] Splash: Ads globally disabled or App Open disabled.");
            onShowAdCompleteListener.onShowAdComplete();
            return;
        }

        if (activity.isFinishing() || activity.isDestroyed()) {
            onShowAdCompleteListener.onShowAdComplete();
            return;
        }

        if (taskPreferenceClass == null) {
            taskPreferenceClass = new Task_PreferenceClass(myApplication);
        }

        int isAppOpenEnabled = (AppOpenAdShow != null) ? AppOpenAdShow : 1;
        final int isFallbackEnabled = taskPreferenceClass.getInt("AppOpenFallbackInterstitial", 1);

        if (isAppOpenEnabled == 0 && isFallbackEnabled == 1) {
            logAd("🔄 [APP_OPEN_AD] Splash: AppOpen disabled, falling back to Interstitial immediately.");
            MyApplication.forceShowInterstitialAd(activity, new Task_InterstitialAdManager.OnAdLoadInterface() {
                @Override
                public void onAdClose() {
                    onShowAdCompleteListener.onShowAdComplete();
                }
            });
            return;
        }

        if (isAppOpenEnabled == 0) {
            onShowAdCompleteListener.onShowAdComplete();
            return;
        }

        // Flow 1: Already cached in memory from 0ms prefetch -> 0ms INSTANT SHOW!
        if (!isShowingAd && isAdAvailable()) {
            logAd("🟢 [APP_OPEN_AD] Splash: Cached ad found in RAM (0ms latency). Showing immediately.");
            Task_AnalyticsManager.getInstance(activity).trackAdCacheHit(
                    Task_AnalyticsManager.FORMAT_APP_OPEN, placement, screenName);
            showAd(activity, onShowAdCompleteListener);
            return;
        }

        // Flow 2: Ad is loading or needs to load -> Smart 3.5s timeout buffer
        logAd("⏳ [APP_OPEN_AD] Splash: Waiting for App Open ad (3.5s smart timeout buffer)...");
        final Handler timeoutHandler = new Handler(Looper.getMainLooper());
        final boolean[] isHandled = new boolean[]{false};

        final Runnable timeoutRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isHandled[0]) {
                    isHandled[0] = true;
                    pendingSplashCallback = null;
                    logAd("⏱️ [APP_OPEN_AD] Splash timeout buffer (3.5s) expired. Proceeding safely.");
                    if (isFallbackEnabled == 1) {
                        MyApplication.forceShowInterstitialAd(activity, new Task_InterstitialAdManager.OnAdLoadInterface() {
                            @Override
                            public void onAdClose() {
                                onShowAdCompleteListener.onShowAdComplete();
                            }
                        });
                    } else {
                        onShowAdCompleteListener.onShowAdComplete();
                    }
                }
            }
        };

        // 2000ms safe timeout buffer (instant fallback)
        timeoutHandler.postDelayed(timeoutRunnable, 2000);

        // Register callback for when the ad finishes loading
        pendingSplashCallback = new SplashAdLoadCallback() {
            @Override
            public void onAdReady(AppOpenAd ad) {
                if (!isHandled[0]) {
                    isHandled[0] = true;
                    timeoutHandler.removeCallbacks(timeoutRunnable);
                    logAd("🎉 [APP_OPEN_AD] Splash ad finished loading during buffer! Showing now.");
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        onShowAdCompleteListener.onShowAdComplete();
                        return;
                    }
                    showAd(activity, onShowAdCompleteListener);
                }
            }

            @Override
            public void onAdFailed(LoadAdError error) {
                if (!isHandled[0]) {
                    isHandled[0] = true;
                    timeoutHandler.removeCallbacks(timeoutRunnable);
                    logAd("❌ [APP_OPEN_AD] Splash AppOpen failed: " + error.getMessage());
                    if (isFallbackEnabled == 1) {
                        MyApplication.forceShowInterstitialAd(activity, new Task_InterstitialAdManager.OnAdLoadInterface() {
                            @Override
                            public void onAdClose() {
                                onShowAdCompleteListener.onShowAdComplete();
                            }
                        });
                    } else {
                        onShowAdCompleteListener.onShowAdComplete();
                    }
                }
            }
        };

        // If not currently loading, trigger fetchAd() right now
        if (!isLoadingAd) {
            fetchAd();
        }
    }

    // =========================================================================
    // LEGACY HELPERS FOR EXISTING ACTIVITY CALLERS
    // =========================================================================

    public void showAdIfAvailable() {
        showForegroundAdWithFocusCheck(0);
    }

    public void showAdIfAvailable(@NonNull final Activity activity, @NonNull final MyApplication.OnShowAdCompleteListener onShowAdCompleteListener) {
        if (!isShowingAd && isAdAvailable()) {
            showAd(activity, onShowAdCompleteListener);
        } else {
            fetchAd();
            onShowAdCompleteListener.onShowAdComplete();
        }
    }

    public void sendRequest() {
        if (!isShowingAd && !isAdAvailable()) {
            fetchAd();
        }
    }

    // =========================================================================
    // ACTIVITY LIFECYCLE CALLBACKS (LEAK-SAFE TRACKING & FAILSAFES)
    // =========================================================================

    @Override
    public void onActivityCreated(@NonNull Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
        currentActivity = activity;
    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
        currentActivity = activity;
        isCurrentActivityResumed = true;
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
        isCurrentActivityResumed = false;
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle bundle) {
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
        // Failsafe: When AdActivity is destroyed, ensure isShowingAd is false to prevent deadlocks
        if (activity.getClass().getName().contains("AdActivity")) {
            logAd("🛡️ [APP_OPEN_AD] AdActivity destroyed -> Resetting isShowingAd=false (failsafe).");
            isShowingAd = false;
        }

        if (currentActivity == activity) {
            currentActivity = null;
            isCurrentActivityResumed = false;
        }
    }
}
