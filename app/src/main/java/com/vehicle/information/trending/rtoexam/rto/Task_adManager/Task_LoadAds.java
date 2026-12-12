package com.vehicle.information.trending.rtoexam.rto.Task_adManager;

import android.app.Activity;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;

import com.google.ads.mediation.admob.AdMobAdapter;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;

import java.util.UUID;
import java.util.Map;
import java.util.WeakHashMap;
import android.os.Handler;
import android.os.Looper;
import android.view.WindowManager;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.DefaultLifecycleObserver;

public class Task_LoadAds {

    private static final String TAG = "RTO_ADS";
    private static final String LOG_PREFIX = "[BANNER] ";

    private static final Map<Activity, Runnable> activeGateTimeouts = new WeakHashMap<>();
    private static final Map<View, Runnable> pendingCollapsibleRunnables = new WeakHashMap<>();
    private static final Handler gateHandler = new Handler(Looper.getMainLooper());

    private static void destroyExistingAdViews(ViewGroup container) {
        if (container == null) return;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof AdView) {
                try {
                    ((AdView) child).destroy();
                } catch (Exception ignored) {}
            }
        }
    }

    private static void attachAdViewLifecycle(final Activity activity, final AdView adView) {
        if (adView == null || !(activity instanceof LifecycleOwner)) return;
        ((LifecycleOwner) activity).getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override
            public void onPause(@NonNull LifecycleOwner owner) {
                try { adView.pause(); } catch (Exception ignored) {}
            }

            @Override
            public void onResume(@NonNull LifecycleOwner owner) {
                try { adView.resume(); } catch (Exception ignored) {}
            }

            @Override
            public void onDestroy(@NonNull LifecycleOwner owner) {
                try { adView.destroy(); } catch (Exception ignored) {}
                owner.getLifecycle().removeObserver(this);
            }
        });
    }

    public static void lockScreenTouches(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        try {
            activity.getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            );
        } catch (Exception e) {
            Log.e(TAG, "Error locking screen touches: " + e.getMessage());
        }
    }

    public static void unlockScreenTouches(Activity activity) {
        if (activity == null) return;
        try {
            Runnable pending = activeGateTimeouts.remove(activity);
            if (pending != null) {
                gateHandler.removeCallbacks(pending);
            }
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error unlocking screen touches: " + e.getMessage());
        }
    }

    public static boolean isScreenLocked(Activity activity) {
        return activity != null && activeGateTimeouts.containsKey(activity);
    }

    private static void recordLog(String message) {
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder.log(TAG, LOG_PREFIX + message);
        Log.d("FIREBASE_ADS", LOG_PREFIX + message);
    }

    public static void loadAdmobBannerAd(final Activity activity, final RelativeLayout mainLayout) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || mainLayout == null) return;
        final String screenName = activity.getClass().getSimpleName();
        final String placement = "banner_" + screenName;

        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isBannerAdEnabled(activity) || !Task_NetworkUtils.isNetworkAvailable(activity)) {
            Log.d(TAG, "🔴 [BANNER_AD] Banner Ads disabled via Remote Config or offline for " + screenName);
            mainLayout.removeAllViews();
            mainLayout.setVisibility(View.GONE);
            unlockScreenTouches(activity);
            return;
        }

        Task_PreferenceClass taskPreferenceClass = new Task_PreferenceClass(activity);
        final String bannerAdunitID = taskPreferenceClass.getAdsId("GoogleBannerAd");
        if (bannerAdunitID == null || bannerAdunitID.trim().isEmpty()) {
            Task_AnalyticsManager.getInstance(activity).trackAdMissingConfig(
                    Task_AnalyticsManager.FORMAT_BANNER, placement, screenName, "GoogleBannerAd ID empty");
            destroyExistingAdViews(mainLayout);
            mainLayout.removeAllViews();
            mainLayout.setVisibility(View.GONE);
            unlockScreenTouches(activity);
            return;
        }

        mainLayout.setVisibility(View.VISIBLE);
        destroyExistingAdViews(mainLayout);
        mainLayout.removeAllViews();
        final View loadingView = getBannerLoadingView(activity, mainLayout);
        mainLayout.addView(loadingView);

        final AdView adView = new AdView(activity);
        AdSize adSize = getAdSize(activity);
        adView.setAdSize(adSize);
        adView.setAdUnitId(bannerAdunitID);
        attachAdViewLifecycle(activity, adView);

        final RelativeLayout.LayoutParams bannerParameters =
                new RelativeLayout.LayoutParams(
                        RelativeLayout.LayoutParams.WRAP_CONTENT,
                        RelativeLayout.LayoutParams.WRAP_CONTENT);
        bannerParameters.addRule(RelativeLayout.CENTER_IN_PARENT);

        // Smart Touch Gating: pauses touches on screen until banner loads or timeout expires
        if (rcManager.isBannerGateEnabled() && !activeGateTimeouts.containsKey(activity)) {
            int timeoutSec = rcManager.getBannerGateTimeoutSeconds();
            long timeoutMs = timeoutSec * 1000L;
            lockScreenTouches(activity);
            recordLog("🔒 [GATE_LOCKED] Screen touches paused on '" + screenName + "' until banner loads (max " + timeoutSec + "s)");

            Runnable timeoutRunnable = () -> {
                activeGateTimeouts.remove(activity);
                unlockScreenTouches(activity);
                recordLog("⏱️ [GATE_TIMEOUT] Screen unlocked after " + timeoutMs + "ms timeout on '" + screenName + "'");
            };
            activeGateTimeouts.put(activity, timeoutRunnable);
            gateHandler.postDelayed(timeoutRunnable, timeoutMs);

            if (activity instanceof LifecycleOwner) {
                ((LifecycleOwner) activity).getLifecycle().addObserver(new DefaultLifecycleObserver() {
                    @Override
                    public void onPause(@NonNull LifecycleOwner owner) {
                        unlockScreenTouches(activity);
                    }

                    @Override
                    public void onDestroy(@NonNull LifecycleOwner owner) {
                        unlockScreenTouches(activity);
                    }
                });
            }
        }

        final long[] bannerStartTime = {System.currentTimeMillis()};
        recordLog("🔄 [REQUEST] Screen: '" + screenName + "' | AdUnitID: " + bannerAdunitID);
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder.incrementCounter(activity, "ad_requests_ui");

        final Task_AnalyticsManager.AdRequestTracker tracker = Task_AnalyticsManager.getInstance(activity)
                .trackAdRequest(Task_AnalyticsManager.FORMAT_BANNER, bannerAdunitID, placement, screenName);

        adView.setOnPaidEventListener(adValue -> {
            recordLog("💰 [REVENUE_ILRD] Screen: '" + screenName + "' | Value: " + adValue.getValueMicros() + " micros");
            Task_AnalyticsManager.getInstance(activity).trackAdRevenue(
                    Task_AnalyticsManager.FORMAT_BANNER,
                    bannerAdunitID,
                    placement,
                    screenName,
                    adValue,
                    "AdMob"
            );
        });

        adView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                final long duration = System.currentTimeMillis() - bannerStartTime[0];
                Task_AnalyticsManager.getInstance(activity).trackAdLoadFailed(
                        tracker, loadAdError.getCode(), loadAdError.getMessage());
                unlockScreenTouches(activity);
                recordLog("🔓 [GATE_UNLOCKED] Banner failed -> Touches enabled immediately on '" + screenName + "'");
                recordLog("❌ [FAILED] Screen: '" + screenName + "' after " + duration + "ms | Error: " + loadAdError.getMessage());
                // loadADXBannerAd(activity, mainLayout);
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                final long duration = System.currentTimeMillis() - bannerStartTime[0];
                bannerStartTime[0] = System.currentTimeMillis(); // Reset timer for AdMob auto-refresh
                Task_AnalyticsManager.getInstance(activity).trackAdLoaded(tracker, false);
                Task_AnalyticsManager.getInstance(activity).trackAdShowAttempt(
                        Task_AnalyticsManager.FORMAT_BANNER, bannerAdunitID, placement, screenName, false);
                unlockScreenTouches(activity);
                recordLog("🔓 [GATE_UNLOCKED] Banner loaded -> Touches enabled immediately on '" + screenName + "'");
                recordLog("✅ [LOADED] Screen: '" + screenName + "' in " + duration + "ms!");
                if (activity.isFinishing() || activity.isDestroyed()) {
                    adView.destroy();
                    return;
                }

                // Dynamically ensure container wraps content so fixed 55dp in XML layouts never clips the adaptive banner
                if (mainLayout.getLayoutParams() != null) {
                    mainLayout.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
                }
                if (mainLayout.getParent() instanceof ViewGroup) {
                    ViewGroup parent = (ViewGroup) mainLayout.getParent();
                    if (parent.getLayoutParams() != null && parent.getLayoutParams().height > 0) {
                        parent.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    }
                }

                // Clean safe padding (4dp) to avoid clipping and satisfy AdMob viewability
                float density = activity.getResources().getDisplayMetrics().density;
                int paddingPx = (int)(4 * density);
                mainLayout.setPadding(0, paddingPx, 0, paddingPx);

                mainLayout.removeAllViews();
                mainLayout.addView(adView, bannerParameters);
                mainLayout.setVisibility(View.VISIBLE);
                recordLog("📺 [DISPLAYED] Banner visible on Screen: '" + screenName + "'");
            }

            @Override
            public void onAdImpression() {
                super.onAdImpression();
                recordLog("👀 [IMPRESSION] Screen: '" + screenName + "'");
                Task_AnalyticsManager.getInstance(activity).trackAdImpression(
                        Task_AnalyticsManager.FORMAT_BANNER, bannerAdunitID, placement, screenName);
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                recordLog("👆 [CLICKED] User clicked Banner on Screen: '" + screenName + "'");
                Task_AppOpenManager.onUserClickedAd();
                Task_AnalyticsManager.getInstance(activity).trackAdClicked(
                        Task_AnalyticsManager.FORMAT_BANNER, bannerAdunitID, placement, screenName);
            }
        });

        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);
    }

    private static void loadADXBannerAd(final Activity activity, final RelativeLayout mainLayout) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || mainLayout == null) return;
        final String screenName = activity.getClass().getSimpleName();
        final String placement = "adx_banner_" + screenName;

        Task_PreferenceClass taskPreferenceClass = new Task_PreferenceClass(activity);
        String adxBannerAdunitID = taskPreferenceClass.getAdsId("AdxBannerUnitID");
        if (adxBannerAdunitID == null || adxBannerAdunitID.trim().isEmpty()) {
            adxBannerAdunitID = taskPreferenceClass.getAdsId("AdxBannerAdunitID");
        }
        if (adxBannerAdunitID == null || adxBannerAdunitID.trim().isEmpty()) {
            Task_AnalyticsManager.getInstance(activity).trackAdMissingConfig(
                    Task_AnalyticsManager.FORMAT_BANNER, placement, screenName, "AdXBanner ID empty");
            Log.e(TAG, "🔴 [BANNER_AD] All Banner sources exhausted -> Keeping Shimmer loader.");
            return;
        }

        final String finalAdUnitId = adxBannerAdunitID;
        final AdView adView = new AdView(activity);
        AdSize adSize = getAdSize(activity);
        adView.setAdSize(adSize);
        adView.setAdUnitId(finalAdUnitId);

        final RelativeLayout.LayoutParams bannerParameters =
                new RelativeLayout.LayoutParams(
                        RelativeLayout.LayoutParams.WRAP_CONTENT,
                        RelativeLayout.LayoutParams.WRAP_CONTENT);
        bannerParameters.addRule(RelativeLayout.CENTER_IN_PARENT);

        final Task_AnalyticsManager.AdRequestTracker tracker = Task_AnalyticsManager.getInstance(activity)
                .trackAdRequest(Task_AnalyticsManager.FORMAT_BANNER, finalAdUnitId, placement, screenName);

        adView.setOnPaidEventListener(adValue -> {
            Task_AnalyticsManager.getInstance(activity).trackAdRevenue(
                    Task_AnalyticsManager.FORMAT_BANNER,
                    finalAdUnitId,
                    placement,
                    screenName,
                    adValue,
                    "AdX"
            );
        });

        adView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                Task_AnalyticsManager.getInstance(activity).trackAdLoadFailed(
                        tracker, loadAdError.getCode(), loadAdError.getMessage());
                Log.e(TAG, "❌ [BANNER_AD] AdX Banner Failed (Code " + loadAdError.getCode() + "): " + loadAdError.getMessage() + " -> Keeping Shimmer loader.");
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                Task_AnalyticsManager.getInstance(activity).trackAdLoaded(tracker, false);
                Task_AnalyticsManager.getInstance(activity).trackAdShowAttempt(
                        Task_AnalyticsManager.FORMAT_BANNER, finalAdUnitId, placement, screenName, false);
                Log.d(TAG, "🎉 [BANNER_AD] AdX Banner Loaded Successfully!");
                if (activity.isFinishing() || activity.isDestroyed()) {
                    adView.destroy();
                    return;
                }

                // Dynamically ensure container wraps content so fixed 55dp in XML layouts never clips the adaptive banner
                if (mainLayout.getLayoutParams() != null) {
                    mainLayout.getLayoutParams().height = RelativeLayout.LayoutParams.WRAP_CONTENT;
                }
                if (mainLayout.getParent() instanceof ViewGroup) {
                    ViewGroup parent = (ViewGroup) mainLayout.getParent();
                    if (parent.getLayoutParams() != null && parent.getLayoutParams().height > 0) {
                        parent.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    }
                }

                // Clean safe padding (4dp) to avoid clipping and satisfy AdMob viewability
                float density = activity.getResources().getDisplayMetrics().density;
                int paddingPx = (int)(4 * density);
                mainLayout.setPadding(0, paddingPx, 0, paddingPx);

                mainLayout.removeAllViews();
                mainLayout.addView(adView, bannerParameters);
                mainLayout.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAdImpression() {
                super.onAdImpression();
                Task_AnalyticsManager.getInstance(activity).trackAdImpression(
                        Task_AnalyticsManager.FORMAT_BANNER, finalAdUnitId, placement, screenName);
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                Task_AppOpenManager.onUserClickedAd();
                Task_AnalyticsManager.getInstance(activity).trackAdClicked(
                        Task_AnalyticsManager.FORMAT_BANNER, finalAdUnitId, placement, screenName);
            }
        });

        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);
    }

    private static View getBannerLoadingView(Activity activity, ViewGroup parent) {
        View adView = LayoutInflater.from(activity).inflate(R.layout.task_banner_ad_layout_loading, parent, false);
        ShimmerFrameLayout shimmerLayout = adView.findViewById(R.id.shimmerLayout);
        if (shimmerLayout != null) {
            shimmerLayout.startShimmer();
        }
        return adView;
    }

    private static AdSize getAdSize(Activity activity) {
        Display display = activity.getWindowManager().getDefaultDisplay();
        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);

        float widthPixels = outMetrics.widthPixels;
        float density = outMetrics.density;

        int adWidth = (int) (widthPixels / density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth);
    }

    public static void loadCollapsibleBanner(final Activity activity, final RelativeLayout rl_ad) {
        loadCollapsibleBanner(activity, "bottom", rl_ad);
    }

    public static void loadCollapsibleBanner(final Activity activity, String position, final RelativeLayout mainLayout) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || mainLayout == null) return;
        final String screenName = activity.getClass().getSimpleName();
        final String placement = "collapsible_banner_" + screenName;

        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isBannerAdEnabled(activity) || !Task_NetworkUtils.isNetworkAvailable(activity)) {
            Log.d(TAG, "🔴 [COLLAPSIBLE_BANNER] Banner Ads disabled via Remote Config or offline for " + screenName);
            mainLayout.removeAllViews();
            mainLayout.setVisibility(View.GONE);
            return;
        }

        Task_PreferenceClass taskPreferenceClass = new Task_PreferenceClass(activity);
        String collapsibleBannerID = taskPreferenceClass.getAdsId("CollapsibleBannerID");
        if (collapsibleBannerID == null || collapsibleBannerID.trim().isEmpty()) {
            collapsibleBannerID = taskPreferenceClass.getAdsId("GoogleBannerAd");
        }
        if (collapsibleBannerID == null || collapsibleBannerID.trim().isEmpty()) {
            collapsibleBannerID = taskPreferenceClass.getAdsId("AdxBannerUnitID");
        }
        if (collapsibleBannerID == null || collapsibleBannerID.trim().isEmpty()) {
            collapsibleBannerID = taskPreferenceClass.getAdsId("AdxBannerAdunitID");
        }
        if (collapsibleBannerID == null || collapsibleBannerID.trim().isEmpty()) {
            Task_AnalyticsManager.getInstance(activity).trackAdMissingConfig(
                    Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER, placement, screenName, "CollapsibleBanner ID empty");
            Log.e(TAG, "🔴 [COLLAPSIBLE_BANNER] All sources exhausted -> Hiding container on " + screenName);
            mainLayout.setVisibility(View.GONE);
            return;
        }

        final String finalCollapsibleId = collapsibleBannerID;
        final String finalPosition = (position != null) ? position : "bottom";

        mainLayout.setVisibility(View.VISIBLE);
        destroyExistingAdViews(mainLayout);
        mainLayout.removeAllViews();
        final View loadingView = getBannerLoadingView(activity, mainLayout);
        mainLayout.addView(loadingView);

        Runnable previousRunnable = pendingCollapsibleRunnables.remove(mainLayout);
        if (previousRunnable != null) {
            mainLayout.removeCallbacks(previousRunnable);
        }

        // 350ms settle debounce: prevents wasted matched ads if the user immediately navigates away
        Runnable loadRunnable = new Runnable() {
            @Override
            public void run() {
                pendingCollapsibleRunnables.remove(mainLayout);
                if (activity.isFinishing() || activity.isDestroyed()) return;

                final AdView adView = new AdView(activity);
                AdSize adSize = getAdSize(activity);
                adView.setAdSize(adSize);
                adView.setAdUnitId(finalCollapsibleId);
                attachAdViewLifecycle(activity, adView);

                final RelativeLayout.LayoutParams bannerParameters =
                        new RelativeLayout.LayoutParams(
                                RelativeLayout.LayoutParams.WRAP_CONTENT,
                                RelativeLayout.LayoutParams.WRAP_CONTENT);
                bannerParameters.addRule(RelativeLayout.CENTER_IN_PARENT);

                Bundle extras = new Bundle();
                extras.putString("collapsible", finalPosition);
                extras.putString("collapsible_request_id", UUID.randomUUID().toString());
                AdRequest adRequest = new AdRequest.Builder().addNetworkExtrasBundle(AdMobAdapter.class, extras).build();

                final Task_AnalyticsManager.AdRequestTracker tracker = Task_AnalyticsManager.getInstance(activity)
                        .trackAdRequest(Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER, finalCollapsibleId, placement, screenName);

                adView.setOnPaidEventListener(adValue -> {
                    Task_AnalyticsManager.getInstance(activity).trackAdRevenue(
                            Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER,
                            finalCollapsibleId,
                            placement,
                            screenName,
                            adValue,
                            "AdMob"
                    );
                });

                adView.setAdListener(new AdListener() {
                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        super.onAdFailedToLoad(loadAdError);
                        Task_AnalyticsManager.getInstance(activity).trackAdLoadFailed(
                                tracker, loadAdError.getCode(), loadAdError.getMessage());
                        mainLayout.removeAllViews();
                        mainLayout.setVisibility(View.GONE);
                        Log.e(TAG, "❌ [COLLAPSIBLE_BANNER] Failed to load on " + screenName + ": " + loadAdError.getMessage());
                    }

                    @Override
                    public void onAdLoaded() {
                        super.onAdLoaded();
                        Task_AnalyticsManager.getInstance(activity).trackAdLoaded(tracker, false);
                        Task_AnalyticsManager.getInstance(activity).trackAdShowAttempt(
                                Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER, finalCollapsibleId, placement, screenName, false);
                        if (activity.isFinishing() || activity.isDestroyed()) {
                            adView.destroy();
                            return;
                        }
                        mainLayout.removeAllViews();
                        mainLayout.addView(adView, bannerParameters);
                        mainLayout.setVisibility(View.VISIBLE);
                        Log.d(TAG, "🎉 [COLLAPSIBLE_BANNER] Collapsible Banner Loaded Successfully on " + screenName);
                    }

                    @Override
                    public void onAdImpression() {
                        super.onAdImpression();
                        Task_AnalyticsManager.getInstance(activity).trackAdImpression(
                                Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER, finalCollapsibleId, placement, screenName);
                    }

                    @Override
                    public void onAdClicked() {
                        super.onAdClicked();
                        Task_AnalyticsManager.getInstance(activity).trackAdClicked(
                                Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER, finalCollapsibleId, placement, screenName);
                    }
                });

                adView.loadAd(adRequest);
            }
        };
        pendingCollapsibleRunnables.put(mainLayout, loadRunnable);
        mainLayout.postDelayed(loadRunnable, 350);
    }

    public static void loadCollapsibleBanner(final Activity activity, String str, final FrameLayout mainLayout, final RelativeLayout relativeLayout, final ShimmerFrameLayout shimmer_view_container) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || mainLayout == null) return;
        final String screenName = activity.getClass().getSimpleName();
        final String placement = "collapsible_banner_" + screenName;

        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isBannerAdEnabled(activity) || !Task_NetworkUtils.isNetworkAvailable(activity)) {
            Log.d(TAG, "🔴 [COLLAPSIBLE_BANNER] Banner Ads disabled via Remote Config or offline for " + screenName);
            if (shimmer_view_container != null) {
                shimmer_view_container.stopShimmer();
                shimmer_view_container.setVisibility(View.GONE);
            }
            if (relativeLayout != null) relativeLayout.setVisibility(View.GONE);
            mainLayout.removeAllViews();
            mainLayout.setVisibility(View.GONE);
            return;
        }

        Task_PreferenceClass taskPreferenceClass = new Task_PreferenceClass(activity);
        String collapsibleBannerID = taskPreferenceClass.getAdsId("CollapsibleBannerID");
        if (collapsibleBannerID == null || collapsibleBannerID.trim().isEmpty()) {
            collapsibleBannerID = taskPreferenceClass.getAdsId("GoogleBannerAd");
        }
        if (collapsibleBannerID == null || collapsibleBannerID.trim().isEmpty()) {
            collapsibleBannerID = taskPreferenceClass.getAdsId("AdxBannerUnitID");
        }
        if (collapsibleBannerID == null || collapsibleBannerID.trim().isEmpty()) {
            collapsibleBannerID = taskPreferenceClass.getAdsId("AdxBannerAdunitID");
        }
        if (collapsibleBannerID == null || collapsibleBannerID.trim().isEmpty()) {
            Task_AnalyticsManager.getInstance(activity).trackAdMissingConfig(
                    Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER, placement, screenName, "CollapsibleBanner ID empty");
            Log.e(TAG, "🔴 [COLLAPSIBLE_BANNER] All sources exhausted -> Keeping Shimmer loader.");
            return;
        }

        if (shimmer_view_container != null) {
            shimmer_view_container.setVisibility(View.VISIBLE);
            shimmer_view_container.startShimmer();
        }
        if (relativeLayout != null) relativeLayout.setVisibility(View.VISIBLE);
        mainLayout.setVisibility(View.VISIBLE);

        // Smart Touch Gating: pauses touches on screen until collapsible banner loads or timeout expires
        if (rcManager.isBannerGateEnabled() && !activeGateTimeouts.containsKey(activity)) {
            int timeoutSec = rcManager.getBannerGateTimeoutSeconds();
            long timeoutMs = timeoutSec * 1000L;
            lockScreenTouches(activity);
            recordLog("🔒 [GATE_LOCKED] Screen touches paused on '" + screenName + "' until collapsible banner loads (max " + timeoutSec + "s)");

            Runnable timeoutRunnable = () -> {
                activeGateTimeouts.remove(activity);
                unlockScreenTouches(activity);
                recordLog("⏱️ [GATE_TIMEOUT] Screen unlocked after " + timeoutMs + "ms timeout on '" + screenName + "'");
            };
            activeGateTimeouts.put(activity, timeoutRunnable);
            gateHandler.postDelayed(timeoutRunnable, timeoutMs);

            if (activity instanceof LifecycleOwner) {
                ((LifecycleOwner) activity).getLifecycle().addObserver(new DefaultLifecycleObserver() {
                    @Override
                    public void onPause(@NonNull LifecycleOwner owner) {
                        unlockScreenTouches(activity);
                    }

                    @Override
                    public void onDestroy(@NonNull LifecycleOwner owner) {
                        unlockScreenTouches(activity);
                    }
                });
            }
        }

        final String finalCollapsibleId = collapsibleBannerID;
        destroyExistingAdViews(mainLayout);
        final AdView adView = new AdView(activity);
        AdSize adSize = getAdSize(activity, mainLayout);
        adView.setAdSize(adSize);
        adView.setAdUnitId(finalCollapsibleId);
        attachAdViewLifecycle(activity, adView);

        Bundle extras = new Bundle();
        extras.putString("collapsible", str != null ? str : "top");
        extras.putString("collapsible_request_id", UUID.randomUUID().toString());
        AdRequest adRequest = new AdRequest.Builder().addNetworkExtrasBundle(AdMobAdapter.class, extras).build();

        final Task_AnalyticsManager.AdRequestTracker tracker = Task_AnalyticsManager.getInstance(activity)
                .trackAdRequest(Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER, finalCollapsibleId, placement, screenName);

        adView.setOnPaidEventListener(adValue -> {
            Task_AnalyticsManager.getInstance(activity).trackAdRevenue(
                    Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER,
                    finalCollapsibleId,
                    placement,
                    screenName,
                    adValue,
                    "AdMob"
            );
        });

        adView.setAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                Task_AnalyticsManager.getInstance(activity).trackAdLoadFailed(
                        tracker, loadAdError.getCode(), loadAdError.getMessage());
                unlockScreenTouches(activity);
                recordLog("🔓 [GATE_UNLOCKED] Collapsible banner failed -> Touches enabled immediately on '" + screenName + "'");
                Log.e(TAG, "❌ [COLLAPSIBLE_BANNER] Failed to load: " + loadAdError.getMessage() + " -> Collapsing container.");
                if (shimmer_view_container != null) {
                    shimmer_view_container.stopShimmer();
                    shimmer_view_container.setVisibility(View.GONE);
                }
                if (relativeLayout != null) {
                    relativeLayout.setVisibility(View.GONE);
                }
                mainLayout.removeAllViews();
                mainLayout.setVisibility(View.GONE);
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                Task_AnalyticsManager.getInstance(activity).trackAdLoaded(tracker, false);
                Task_AnalyticsManager.getInstance(activity).trackAdShowAttempt(
                        Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER, finalCollapsibleId, placement, screenName, false);
                unlockScreenTouches(activity);
                recordLog("🔓 [GATE_UNLOCKED] Collapsible banner loaded -> Touches enabled immediately on '" + screenName + "'");
                Log.d(TAG, "🎉 [COLLAPSIBLE_BANNER] Collapsible Banner Loaded Successfully!");
                if (activity.isFinishing() || activity.isDestroyed()) {
                    adView.destroy();
                    return;
                }
                if (shimmer_view_container != null) {
                    shimmer_view_container.stopShimmer();
                    shimmer_view_container.setVisibility(View.GONE);
                }
                mainLayout.removeAllViews();
                mainLayout.addView(adView);
                mainLayout.setVisibility(View.VISIBLE);
            }

            @Override
            public void onAdImpression() {
                super.onAdImpression();
                Task_AnalyticsManager.getInstance(activity).trackAdImpression(
                        Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER, finalCollapsibleId, placement, screenName);
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                Task_AppOpenManager.onUserClickedAd();
                Task_AnalyticsManager.getInstance(activity).trackAdClicked(
                        Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER, finalCollapsibleId, placement, screenName);
            }
        });

        adView.loadAd(adRequest);
    }

    private static AdSize getAdSize(Activity activity, FrameLayout mainLayout) {
        Display display = activity.getWindowManager().getDefaultDisplay();
        DisplayMetrics outMetrics = new DisplayMetrics();
        display.getMetrics(outMetrics);

        float density = outMetrics.density;
        float adWidthPixels = mainLayout.getWidth();
        if (adWidthPixels == 0) {
            adWidthPixels = outMetrics.widthPixels;
        }

        int adWidth = (int) (adWidthPixels / density);
        return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, adWidth);
    }
}
