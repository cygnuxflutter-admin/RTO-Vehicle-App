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
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;

import java.util.UUID;

public class Task_LoadAds {

    private static final String TAG = "RTO_ADS";
    private static final String LOG_PREFIX = "[BANNER] ";

    private static void recordLog(String message) {
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder.log(TAG, LOG_PREFIX + message);
    }

    public static void loadAdmobBannerAd(final Activity activity, final RelativeLayout mainLayout) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || mainLayout == null) return;
        final String screenName = activity.getClass().getSimpleName();
        final String placement = "banner_" + screenName;

        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isBannerAdEnabled(activity)) {
            Log.d(TAG, "🔴 [BANNER_AD] Banner Ads disabled via Remote Config for " + screenName);
            mainLayout.removeAllViews();
            mainLayout.setVisibility(View.GONE);
            return;
        }

        Task_PreferenceClass taskPreferenceClass = new Task_PreferenceClass(activity);
        final String bannerAdunitID = taskPreferenceClass.getAdsId("GoogleBannerAd");
        if (bannerAdunitID == null || bannerAdunitID.trim().isEmpty()) {
            Task_AnalyticsManager.getInstance(activity).trackAdMissingConfig(
                    Task_AnalyticsManager.FORMAT_BANNER, placement, screenName, "GoogleBannerAd ID empty");
            // loadADXBannerAd(activity, mainLayout);
            return;
        }

        mainLayout.setVisibility(View.VISIBLE);
        mainLayout.removeAllViews();
        final View loadingView = getBannerLoadingView(activity, mainLayout);
        mainLayout.addView(loadingView);

        final AdView adView = new AdView(activity);
        AdSize adSize = getAdSize(activity);
        adView.setAdSize(adSize);
        adView.setAdUnitId(bannerAdunitID);

        final RelativeLayout.LayoutParams bannerParameters =
                new RelativeLayout.LayoutParams(
                        RelativeLayout.LayoutParams.WRAP_CONTENT,
                        RelativeLayout.LayoutParams.WRAP_CONTENT);
        bannerParameters.addRule(RelativeLayout.CENTER_IN_PARENT);

        final long[] bannerStartTime = {System.currentTimeMillis()};
        recordLog("🔄 [REQUEST] Screen: '" + screenName + "' | AdUnitID: " + bannerAdunitID);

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
                recordLog("✅ [LOADED] Screen: '" + screenName + "' in " + duration + "ms!");
                if (activity.isFinishing() || activity.isDestroyed()) {
                    adView.destroy();
                    return;
                }

                // ADD PADDING TO PREVENT ACCIDENTAL CLICKS (AdMob Policy)
                float density = activity.getResources().getDisplayMetrics().density;
                int paddingPx = (int)(8 * density);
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

                // ADD PADDING TO PREVENT ACCIDENTAL CLICKS (AdMob Policy)
                float density = activity.getResources().getDisplayMetrics().density;
                int paddingPx = (int)(8 * density);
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

    public static void loadCollapsibleBanner(final Activity activity, String str, final FrameLayout mainLayout, final RelativeLayout relativeLayout, final ShimmerFrameLayout shimmer_view_container) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || mainLayout == null) return;
        final String screenName = activity.getClass().getSimpleName();
        final String placement = "collapsible_banner_" + screenName;

        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isBannerAdEnabled(activity)) {
            Log.d(TAG, "🔴 [COLLAPSIBLE_BANNER] Banner Ads disabled via Remote Config for " + screenName);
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

        final String finalCollapsibleId = collapsibleBannerID;
        final AdView adView = new AdView(activity);
        AdSize adSize = getAdSize(activity, mainLayout);
        adView.setAdSize(adSize);
        adView.setAdUnitId(finalCollapsibleId);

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
                Log.e(TAG, "❌ [COLLAPSIBLE_BANNER] Failed to load: " + loadAdError.getMessage() + " -> Keeping Shimmer loader.");
            }

            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                Task_AnalyticsManager.getInstance(activity).trackAdLoaded(tracker, false);
                Task_AnalyticsManager.getInstance(activity).trackAdShowAttempt(
                        Task_AnalyticsManager.FORMAT_COLLAPSIBLE_BANNER, finalCollapsibleId, placement, screenName, false);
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
