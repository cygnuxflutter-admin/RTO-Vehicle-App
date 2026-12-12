package com.vehicle.information.trending.rtoexam.rto.Task_adManager;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdLoader;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MediaContent;
import com.google.android.gms.ads.VideoOptions;
import com.google.android.gms.ads.nativead.MediaView;
import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdOptions;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.vehicle.information.trending.rtoexam.rto.BuildConfig;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Task_NativeAdUtil {

    public static final String TAG = "RTO_ADS";
    private static final String LOG_PREFIX = "[NATIVE] ";
    private static final String TEST_AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110";

    public enum LayoutType {
        STANDARD, MEDIUM, COMPACT, DIALOG
    }

    // RecyclerView Position Caching & Fast-scroll Guards (Scoped per Activity instance)
    private static final Map<String, NativeAd> nativeAdCache = new ConcurrentHashMap<>();
    private static final Map<String, NativeAdView> nativeAdViewCache = new ConcurrentHashMap<>();
    private static final Set<String> loadingPositions = ConcurrentHashMap.newKeySet();
    private static final Set<String> failedPositions = ConcurrentHashMap.newKeySet();
    private static final Set<String> observedActivityPrefixes = ConcurrentHashMap.newKeySet();

    // Circuit Breaker & Throttling
    private static long lastGlobalNativeRequestTime = 0;
    private static long lastAdMobNativeFailureTime = 0;
    private static final long NATIVE_REQUEST_THROTTLE_MS = 1200;
    private static final long NATIVE_FAILURE_COOLDOWN_MS = 8000;

    private final Context context;
    private final Task_PreferenceClass taskPreferenceClass;
    private NativeAd nativeAd;

    private static void recordLog(String message) {
        Task_AdLogRecorder.log(TAG, LOG_PREFIX + message);
    }

    public Task_NativeAdUtil(Context context, int width, int height) {
        this.context = context;
        this.taskPreferenceClass = new Task_PreferenceClass(context);
    }

    public Task_NativeAdUtil(Context context) {
        this.context = context;
        this.taskPreferenceClass = new Task_PreferenceClass(context);
    }

    private static String getFormattedTime() {
        return new SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(new Date());
    }

    public static String getAdMobErrorReason(int code) {
        switch (code) {
            case 0:
                return "Code 0 (INTERNAL_ERROR - Google AdMob server issue)";
            case 1:
                return "Code 1 (INVALID_REQUEST - Invalid Ad Unit ID or parameters)";
            case 2:
                return "Code 2 (NETWORK_ERROR - Device offline or slow connection)";
            case 3:
                return "Code 3 (NO_FILL - AdMob inventory unavailable for this request)";
            default:
                return "Code " + code + " (UNKNOWN_ERROR)";
        }
    }

    public static String getNativeAdUnitId(Context context) {
        if (BuildConfig.DEBUG) {
            return TEST_AD_UNIT_ID;
        }
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        String id = pref.getAdsId("GoogleNativeAd");
        if (id == null || id.trim().isEmpty() || !id.trim().startsWith("ca-app-pub-")) {
            id = pref.getAdsId("AdxNativeUnitID");
            if (id == null || id.trim().isEmpty() || !id.trim().startsWith("ca-app-pub-")) {
                id = pref.getAdsId("AdxNativeAdunitID");
            }
        }
        return (id != null) ? id.trim() : "";
    }

    public static boolean hasLoadedNativeAdView(ViewGroup container) {
        if (container == null || container.getChildCount() == 0) return false;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof NativeAdView && child.getVisibility() == View.VISIBLE) {
                return true;
            }
        }
        return false;
    }

    public static void loadNativeAd(final RelativeLayout nativeAdContainer, final Activity activity) {
        loadNativeAd(nativeAdContainer, activity, LayoutType.STANDARD);
    }

    public static void loadNativeAd(final RelativeLayout nativeAdContainer, final Activity activity, final LayoutType layoutType) {
        if (nativeAdContainer == null || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        final String screenName = activity.getClass().getSimpleName();
        final String effectiveLayout = (layoutType != null) ? layoutType.name() : "STANDARD";

        if (hasLoadedNativeAdView(nativeAdContainer)) {
            recordLog("🛡️ [" + getFormattedTime() + "] [ANTI_FLICKER] Screen: '" + screenName + "' -> NativeAdView already present in container. Skipping duplicate load.");
            return;
        }

        // Circuit Breaker: If recently failed, protect AdMob account from rate-limiting
        long now = System.currentTimeMillis();
        if (now - lastAdMobNativeFailureTime < NATIVE_FAILURE_COOLDOWN_MS) {
            recordLog("🛡️ [" + getFormattedTime() + "] [CIRCUIT_BREAKER] Screen: '" + screenName + "' -> Cooldown active after recent AdMob failure (" + (NATIVE_FAILURE_COOLDOWN_MS - (now - lastAdMobNativeFailureTime)) + "ms remaining). Skipping request.");
            collapseContainer(nativeAdContainer);
            return;
        }

        final String placement = "native_" + screenName;

        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isNativeAdEnabled(activity) || !Task_NetworkUtils.isNetworkAvailable(activity)) {
            recordLog("🔴 [" + getFormattedTime() + "] [DISABLED] Native ads disabled via Remote Config / Network for Screen: '" + screenName + "'");
            collapseContainer(nativeAdContainer);
            return;
        }

        final String adUnitId = getNativeAdUnitId(activity);
        if (adUnitId.isEmpty()) {
            recordLog("🔴 [" + getFormattedTime() + "] [CONFIG_MISSING] Valid Native AdUnitId not found for Screen: '" + screenName + "'");
            collapseContainer(nativeAdContainer);
            return;
        }

        recordLog("⏳ [" + getFormattedTime() + "] [SHIMMER_START] Starting Shimmer skeleton on Screen: '" + screenName + "' | Layout: " + effectiveLayout);
        showLoadingShimmer(nativeAdContainer, activity, layoutType);

        final long requestStartTime = System.currentTimeMillis();
        recordLog("🔄 [" + getFormattedTime() + "] [AD_REQUEST] Requesting Native Ad on Screen: '" + screenName + "' | Layout: " + effectiveLayout + " | ID: " + adUnitId);

        final Task_AnalyticsManager.AdRequestTracker tracker = Task_AnalyticsManager.getInstance(activity)
                .trackAdRequest(Task_AnalyticsManager.FORMAT_NATIVE, adUnitId, placement, screenName);

        AdLoader.Builder builder = new AdLoader.Builder(activity, adUnitId);
        builder.forNativeAd(nativeAd -> {
            lastAdMobNativeFailureTime = 0; // Reset circuit breaker
            final long loadDuration = System.currentTimeMillis() - requestStartTime;
            if (activity.isFinishing() || activity.isDestroyed()) {
                nativeAd.destroy();
                return;
            }

            recordLog("✅ [" + getFormattedTime() + "] [AD_LOADED] Screen: '" + screenName + "' | Loaded in " + loadDuration + "ms! (Layout: " + effectiveLayout + ")");
            Task_AnalyticsManager.getInstance(activity).trackAdLoaded(tracker, false);

            nativeAd.setOnPaidEventListener(adValue -> {
                recordLog("💰 [" + getFormattedTime() + "] [REVENUE_ILRD] Screen: '" + screenName + "' | Value: " + adValue.getValueMicros() + " micros (" + adValue.getCurrencyCode() + ")");
                Task_AnalyticsManager.getInstance(activity).trackAdRevenue(
                        Task_AnalyticsManager.FORMAT_NATIVE, adUnitId, placement, screenName, adValue, "AdMob");
            });

            Task_AnalyticsManager.getInstance(activity).trackAdShowAttempt(
                    Task_AnalyticsManager.FORMAT_NATIVE, adUnitId, placement, screenName, false);

            showNativeAdInContainer(nativeAd, nativeAdContainer, activity, layoutType);
        });

        VideoOptions videoOptions = new VideoOptions.Builder().setStartMuted(true).build();
        NativeAdOptions adOptions = new NativeAdOptions.Builder().setVideoOptions(videoOptions).build();
        builder.withNativeAdOptions(adOptions);

        builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                super.onAdFailedToLoad(loadAdError);
                lastAdMobNativeFailureTime = System.currentTimeMillis(); // Activate circuit breaker
                final long loadDuration = System.currentTimeMillis() - requestStartTime;
                Task_AnalyticsManager.getInstance(activity).trackAdLoadFailed(
                        tracker, loadAdError.getCode(), loadAdError.getMessage());

                Task_PreferenceClass pref = new Task_PreferenceClass(activity);
                boolean showShimmerOnFail = pref.getInt("native_show_shimmer_on_fail", 0) == 1;

                recordLog("❌ [" + getFormattedTime() + "] [LOAD_FAILED] Screen: '" + screenName + "' after " + loadDuration + "ms"
                        + " | Reason: " + getAdMobErrorReason(loadAdError.getCode()) + " | Message: " + loadAdError.getMessage()
                        + (showShimmerOnFail ? " -> [Shimmer retained]" : " -> [Container COLLAPSED to View.GONE]"));

                if (!showShimmerOnFail) {
                    collapseContainer(nativeAdContainer);
                }
            }

            @Override
            public void onAdImpression() {
                super.onAdImpression();
                recordLog("👀 [" + getFormattedTime() + "] [IMPRESSION] Registered impression on Screen: '" + screenName + "'");
                Task_AnalyticsManager.getInstance(activity).trackAdImpression(
                        Task_AnalyticsManager.FORMAT_NATIVE, adUnitId, placement, screenName);
            }

            @Override
            public void onAdClicked() {
                super.onAdClicked();
                recordLog("👆 [" + getFormattedTime() + "] [CLICKED] User clicked Native Ad on Screen: '" + screenName + "'");
                Task_AppOpenManager.onUserClickedAd();
                Task_AnalyticsManager.getInstance(activity).trackAdClicked(
                        Task_AnalyticsManager.FORMAT_NATIVE, adUnitId, placement, screenName);
            }
        });

        Task_AdLogRecorder.incrementCounter(activity, "ad_requests_ui");
        builder.build().loadAd(new AdRequest.Builder().build());
    }

    public interface NativeAdPositionCallback {
        void onAdLoaded(int position);
        void onAdFailed(int position);
    }

    private static String getActivityCachePrefix(Activity activity) {
        return activity.getClass().getSimpleName() + "_" + System.identityHashCode(activity) + "_";
    }

    private static String getListCacheKey(Activity activity, int position) {
        return getActivityCachePrefix(activity) + position;
    }

    private static void registerListCleanupObserver(Activity activity) {
        if (!(activity instanceof androidx.lifecycle.LifecycleOwner)) return;
        final String prefix = getActivityCachePrefix(activity);
        if (!observedActivityPrefixes.add(prefix)) return;
        ((androidx.lifecycle.LifecycleOwner) activity).getLifecycle().addObserver(new androidx.lifecycle.DefaultLifecycleObserver() {
            @Override
            public void onDestroy(@NonNull androidx.lifecycle.LifecycleOwner owner) {
                observedActivityPrefixes.remove(prefix);
                clearActivityCache(prefix);
                owner.getLifecycle().removeObserver(this);
            }
        });
    }

    private static void clearActivityCache(String prefix) {
        if (prefix == null) return;
        for (String key : new java.util.ArrayList<>(nativeAdCache.keySet())) {
            if (key.startsWith(prefix)) {
                NativeAd ad = nativeAdCache.remove(key);
                if (ad != null) {
                    try { ad.destroy(); } catch (Exception ignored) {}
                }
            }
        }
        for (String key : new java.util.ArrayList<>(nativeAdViewCache.keySet())) {
            if (key.startsWith(prefix)) {
                nativeAdViewCache.remove(key);
            }
        }
        for (String key : new java.util.ArrayList<>(loadingPositions)) {
            if (key.startsWith(prefix)) loadingPositions.remove(key);
        }
        for (String key : new java.util.ArrayList<>(failedPositions)) {
            if (key.startsWith(prefix)) failedPositions.remove(key);
        }
    }

    public static boolean isAdCachedForPosition(int position) {
        String suffix = "_" + position;
        for (String key : nativeAdViewCache.keySet()) {
            if (key.endsWith(suffix)) return true;
        }
        for (String key : nativeAdCache.keySet()) {
            if (key.endsWith(suffix)) return true;
        }
        return false;
    }

    public static boolean isAdCachedForPosition(Activity activity, int position) {
        if (activity == null) return false;
        String key = getListCacheKey(activity, position);
        return nativeAdViewCache.containsKey(key) || nativeAdCache.containsKey(key);
    }

    public static void loadNativeAdForPosition(final RelativeLayout container, final Activity activity, final int position, final LayoutType layoutType) {
        loadNativeAdForPosition(container, activity, position, layoutType, null);
    }

    public static void loadNativeAdForPosition(final RelativeLayout container, final Activity activity, final int position, final LayoutType layoutType, final NativeAdPositionCallback callback) {
        if (container == null || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (callback != null) callback.onAdFailed(position);
            return;
        }

        final String screenName = activity.getClass().getSimpleName();
        final String cacheKey = getListCacheKey(activity, position);
        registerListCleanupObserver(activity);

        Task_RemoteConfigManager rcManager = Task_RemoteConfigManager.getInstance(activity);
        if (!rcManager.isNativeAdEnabled(activity) || !Task_NetworkUtils.isNetworkAvailable(activity)) {
            collapseContainer(container);
            if (callback != null) callback.onAdFailed(position);
            return;
        }

        // 1. If this position has already failed on this screen session, DO NOT retry!
        if (failedPositions.contains(cacheKey)) {
            collapseContainer(container);
            if (callback != null) callback.onAdFailed(position);
            return;
        }

        if (nativeAdViewCache.containsKey(cacheKey)) {
            NativeAdView cachedView = nativeAdViewCache.get(cacheKey);
            if (cachedView != null && cachedView.getParent() == null) {
                final String cachedPlacement = "native_list_pos_" + position;
                recordLog("🚀 [" + getFormattedTime() + "] [CACHE_VIEW_HIT] Screen: '" + screenName + "' | Position: " + position + " -> Instant View re-attachment (0ms)");
                Task_AnalyticsManager.getInstance(activity).trackAdCacheHit(
                        Task_AnalyticsManager.FORMAT_NATIVE_LIST, cachedPlacement, screenName);
                Task_AnalyticsManager.getInstance(activity).trackAdShowAttempt(
                        Task_AnalyticsManager.FORMAT_NATIVE_LIST, getNativeAdUnitId(activity), cachedPlacement, screenName, true);
                container.removeAllViews();
                container.addView(cachedView);
                container.setVisibility(View.VISIBLE);
                if (callback != null) callback.onAdLoaded(position);
                return;
            }
        }

        if (nativeAdCache.containsKey(cacheKey)) {
            NativeAd cachedAd = nativeAdCache.get(cacheKey);
            if (cachedAd != null) {
                final String cachedPlacement = "native_list_pos_" + position;
                recordLog("🚀 [" + getFormattedTime() + "] [CACHE_AD_HIT] Screen: '" + screenName + "' | Position: " + position + " -> Instant inflate from cached Ad (0ms)");
                Task_AnalyticsManager.getInstance(activity).trackAdCacheHit(
                        Task_AnalyticsManager.FORMAT_NATIVE_LIST, cachedPlacement, screenName);
                Task_AnalyticsManager.getInstance(activity).trackAdShowAttempt(
                        Task_AnalyticsManager.FORMAT_NATIVE_LIST, getNativeAdUnitId(activity), cachedPlacement, screenName, true);
                showNativeAdInContainer(cachedAd, container, activity, layoutType);
                if (callback != null) callback.onAdLoaded(position);
                return;
            }
        }

        if (loadingPositions.contains(cacheKey)) {
            recordLog("⏳ [" + getFormattedTime() + "] [FAST_SCROLL_GUARD] Position " + position + " request already in flight. Skipping duplicate.");
            return;
        }

        // Circuit Breaker: If recently failed, protect AdMob account and don't spam
        long now = System.currentTimeMillis();
        if (now - lastAdMobNativeFailureTime < NATIVE_FAILURE_COOLDOWN_MS) {
            recordLog("🛡️ [" + getFormattedTime() + "] [CIRCUIT_BREAKER] Screen: '" + screenName + "' | Position: " + position + " -> Cooldown active after recent AdMob failure (" + (NATIVE_FAILURE_COOLDOWN_MS - (now - lastAdMobNativeFailureTime)) + "ms remaining). Skipping request.");
            collapseContainer(container);
            if (callback != null) callback.onAdFailed(position);
            return;
        }

        // Request Throttling: If another native request was just made (< 1200ms), delay slightly
        long timeSinceLastReq = now - lastGlobalNativeRequestTime;
        if (timeSinceLastReq < NATIVE_REQUEST_THROTTLE_MS) {
            long delay = NATIVE_REQUEST_THROTTLE_MS - timeSinceLastReq;
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    loadNativeAdForPosition(container, activity, position, layoutType, callback);
                } else if (callback != null) {
                    callback.onAdFailed(position);
                }
            }, delay);
            return;
        }

        loadingPositions.add(cacheKey);

        final String placement = "native_list_pos_" + position;
        final String adUnitId = getNativeAdUnitId(activity);
        if (adUnitId.isEmpty()) {
            loadingPositions.remove(cacheKey);
            Task_AnalyticsManager.getInstance(activity).trackAdMissingConfig(
                    Task_AnalyticsManager.FORMAT_NATIVE_LIST, placement, screenName, "GoogleNativeAd ID empty");
            collapseContainer(container);
            if (callback != null) callback.onAdFailed(position);
            return;
        }

        showLoadingShimmer(container, activity, layoutType);

        final long positionStartTime = System.currentTimeMillis();
        lastGlobalNativeRequestTime = positionStartTime;
        recordLog("📡 [" + getFormattedTime() + "] [LIST_AD_REQUEST] Screen: '" + screenName + "' | Position: " + position + " | ID: " + adUnitId);
        final Task_AnalyticsManager.AdRequestTracker tracker = Task_AnalyticsManager.getInstance(activity)
                .trackAdRequest(Task_AnalyticsManager.FORMAT_NATIVE_LIST, adUnitId, placement, screenName);

        AdLoader.Builder builder = new AdLoader.Builder(activity, adUnitId);
        builder.forNativeAd(nativeAd -> {
            lastAdMobNativeFailureTime = 0; // Reset circuit breaker
            final long duration = System.currentTimeMillis() - positionStartTime;
            loadingPositions.remove(cacheKey);
            failedPositions.remove(cacheKey);

            if (activity.isFinishing() || activity.isDestroyed()) {
                nativeAd.destroy();
                return;
            }

            NativeAd oldCached = nativeAdCache.put(cacheKey, nativeAd);
            if (oldCached != null && oldCached != nativeAd) {
                try { oldCached.destroy(); } catch (Exception ignored) {}
            }

            recordLog("✅ [" + getFormattedTime() + "] [LIST_AD_LOADED] Screen: '" + screenName + "' | Position: " + position + " in " + duration + "ms! (Cached in memory)");
            Task_AnalyticsManager.getInstance(activity).trackAdLoaded(tracker, false);

            nativeAd.setOnPaidEventListener(adValue -> {
                recordLog("💰 [" + getFormattedTime() + "] [REVENUE_ILRD] List Position " + position + " | Value: " + adValue.getValueMicros() + " micros");
                Task_AnalyticsManager.getInstance(activity).trackAdRevenue(
                        Task_AnalyticsManager.FORMAT_NATIVE_LIST, adUnitId, placement, screenName, adValue, "AdMob");
            });

            Task_AnalyticsManager.getInstance(activity).trackAdShowAttempt(
                    Task_AnalyticsManager.FORMAT_NATIVE_LIST, adUnitId, placement, screenName, false);
            showNativeAdInContainer(nativeAd, container, activity, layoutType);
            if (callback != null) callback.onAdLoaded(position);
        });

        builder.withAdListener(new AdListener() {
            @Override
            public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                final long duration = System.currentTimeMillis() - positionStartTime;
                loadingPositions.remove(cacheKey);
                failedPositions.add(cacheKey); // Permanently blacklist this position for this screen session
                lastAdMobNativeFailureTime = System.currentTimeMillis(); // Activate circuit breaker
                recordLog("❌ [" + getFormattedTime() + "] [LIST_AD_FAILED] Position " + position + " after " + duration + "ms | Reason: " + loadAdError.getMessage() + " -> [Blacklisted for session]");
                Task_AnalyticsManager.getInstance(activity).trackAdLoadFailed(
                        tracker, loadAdError.getCode(), loadAdError.getMessage());
                collapseContainer(container);
                if (callback != null) callback.onAdFailed(position);
            }

            @Override
            public void onAdImpression() {
                recordLog("👀 [" + getFormattedTime() + "] [LIST_AD_IMPRESSION] Screen: '" + screenName + "' | Position: " + position);
                Task_AnalyticsManager.getInstance(activity).trackAdImpression(
                        Task_AnalyticsManager.FORMAT_NATIVE_LIST, adUnitId, placement, screenName);
            }

            @Override
            public void onAdClicked() {
                recordLog("👆 [" + getFormattedTime() + "] [LIST_AD_CLICKED] Screen: '" + screenName + "' | Position: " + position);
                Task_AppOpenManager.onUserClickedAd();
                Task_AnalyticsManager.getInstance(activity).trackAdClicked(
                        Task_AnalyticsManager.FORMAT_NATIVE_LIST, adUnitId, placement, screenName);
            }
        });

        Task_AdLogRecorder.incrementCounter(activity, "ad_requests_ui");
        builder.build().loadAd(new AdRequest.Builder().build());
    }

    private static void showNativeAdInContainer(NativeAd nativeAd, RelativeLayout container, Activity activity, LayoutType layoutType) {
        if (container == null || activity == null || nativeAd == null) return;

        final String screenName = activity.getClass().getSimpleName();
        final String layoutName = (layoutType != null) ? layoutType.name() : "STANDARD";

        int layoutRes = getLayoutResId(layoutType);
        NativeAdView adView = (NativeAdView) LayoutInflater.from(activity).inflate(layoutRes, container, false);
        populateNativeAdView(nativeAd, adView);

        container.removeAllViews();

        float density = activity.getResources().getDisplayMetrics().density;
        int paddingPx = (int) (4 * density);
        container.setPadding(0, paddingPx, 0, paddingPx);

        container.addView(adView);
        container.setVisibility(View.VISIBLE);
        container.setBackgroundColor(Color.TRANSPARENT);

        String headline = (nativeAd.getHeadline() != null) ? nativeAd.getHeadline() : "N/A";
        String cta = (nativeAd.getCallToAction() != null) ? nativeAd.getCallToAction() : "OPEN";
        String stars = (nativeAd.getStarRating() != null) ? String.valueOf(nativeAd.getStarRating()) : "None";
        boolean hasIcon = (nativeAd.getIcon() != null);
        boolean hasMedia = (nativeAd.getMediaContent() != null && nativeAd.getMediaContent().getAspectRatio() > 0);

        recordLog("🎬 [" + getFormattedTime() + "] [DISPLAYED] Screen: '" + screenName + "' | Layout: " + layoutName
                + " | Assets: [Headline: \"" + headline + "\", CTA: \"" + cta + "\", Stars: " + stars
                + ", Icon: " + (hasIcon ? "YES" : "NO") + ", Media: " + (hasMedia ? "YES" : "NO") + "]");
    }

    private static void showLoadingShimmer(RelativeLayout container, Context context, LayoutType layoutType) {
        if (container == null || context == null) return;
        container.removeAllViews();
        int shimmerRes = (layoutType == LayoutType.COMPACT)
                ? R.layout.task_native_compact_loading
                : R.layout.task_native_ad_layout_loading;
        View shimmerView = LayoutInflater.from(context).inflate(shimmerRes, container, false);
        ShimmerFrameLayout shimmerLayout = shimmerView.findViewById(R.id.shimmerLayout);
        if (shimmerLayout != null) {
            shimmerLayout.startShimmer();
            shimmerLayout.setVisibility(View.VISIBLE);
        }
        container.addView(shimmerView);
        container.setVisibility(View.VISIBLE);
    }

    private static void showLoadingShimmer(RelativeLayout container, Context context) {
        showLoadingShimmer(container, context, LayoutType.STANDARD);
    }

    public static void collapseContainer(View container) {
        if (container == null) return;
        container.setVisibility(View.GONE);
        if (container instanceof ViewGroup) {
            ((ViewGroup) container).removeAllViews();
        }

        // Only collapse immediate wrapper card or ad-specific frame (e.g., R.id.ads, R.id.card_native_ad)
        // CRITICAL SAFETY: NEVER collapse android.R.id.content, action_bar_root, or root layouts!
        if (container.getParent() instanceof View) {
            View parent = (View) container.getParent();
            int parentId = parent.getId();
            if (parentId == android.R.id.content || parentId == androidx.appcompat.R.id.action_bar_root) {
                return;
            }
            if (parentId == R.id.ads || parentId == R.id.card_native_ad) {
                parent.setVisibility(View.GONE);
            } else if (parent.getClass().getSimpleName().contains("CardView")) {
                parent.setVisibility(View.GONE);
            }
        }
    }

    @LayoutRes
    private static int getLayoutResId(LayoutType layoutType) {
        if (layoutType == null) return R.layout.layout_native_standard;
        switch (layoutType) {
            case MEDIUM:
                return R.layout.layout_native_medium;
            case COMPACT:
                return R.layout.layout_native_compact;
            case DIALOG:
                return R.layout.layout_native_dialog;
            case STANDARD:
            default:
                return R.layout.layout_native_standard;
        }
    }

    public static void populateNativeAdView(NativeAd nativeAd, NativeAdView adView) {
        if (nativeAd == null || adView == null) return;

        // Headline
        TextView headlineView = adView.findViewById(R.id.ad_headline);
        if (headlineView != null) {
            adView.setHeadlineView(headlineView);
            headlineView.setText(nativeAd.getHeadline());
        }

        // Body text
        TextView bodyView = adView.findViewById(R.id.ad_body);
        if (bodyView != null) {
            adView.setBodyView(bodyView);
            if (nativeAd.getBody() == null || nativeAd.getBody().trim().isEmpty()) {
                bodyView.setVisibility(View.GONE);
            } else {
                bodyView.setVisibility(View.VISIBLE);
                bodyView.setText(nativeAd.getBody());
            }
        }

        // Call To Action button
        Button callToActionView = adView.findViewById(R.id.ad_call_to_action);
        if (callToActionView != null) {
            adView.setCallToActionView(callToActionView);
            String cta = nativeAd.getCallToAction();
            if (cta != null && !cta.trim().isEmpty()) {
                callToActionView.setText(cta);
            } else {
                callToActionView.setText("OPEN");
            }
            callToActionView.setVisibility(View.VISIBLE);
        }

        // App Icon
        ImageView iconView = adView.findViewById(R.id.ad_app_icon);
        if (iconView != null) {
            adView.setIconView(iconView);
            if (nativeAd.getIcon() == null || nativeAd.getIcon().getDrawable() == null) {
                iconView.setVisibility(View.GONE);
            } else {
                iconView.setVisibility(View.VISIBLE);
                iconView.setImageDrawable(nativeAd.getIcon().getDrawable());
            }
        }

        // Star Rating
        RatingBar ratingBar = adView.findViewById(R.id.ad_stars);
        if (ratingBar != null) {
            adView.setStarRatingView(ratingBar);
            if (nativeAd.getStarRating() != null && nativeAd.getStarRating() > 0) {
                ratingBar.setRating(nativeAd.getStarRating().floatValue());
                ratingBar.setVisibility(View.VISIBLE);
            } else {
                ratingBar.setVisibility(View.GONE);
            }
        }

        // MediaView
        MediaView mediaView = adView.findViewById(R.id.ad_media);
        if (mediaView != null) {
            adView.setMediaView(mediaView);
            MediaContent mediaContent = nativeAd.getMediaContent();
            if (mediaContent != null && (mediaContent.hasVideoContent() || mediaContent.getAspectRatio() > 0)) {
                mediaView.setMediaContent(mediaContent);
                mediaView.setVisibility(View.VISIBLE);
            } else {
                mediaView.setVisibility(View.GONE);
            }
        }

        adView.setNativeAd(nativeAd);
    }

    public static void populateUnifiedNativeAdView(NativeAd unifiedNativeAd, NativeAdView unifiedNativeAdView) {
        populateNativeAdView(unifiedNativeAd, unifiedNativeAdView);
    }

    public void fillAdmobNativeAd(final RelativeLayout nativeAdContainer) {
        if (context instanceof Activity) {
            loadNativeAd(nativeAdContainer, (Activity) context, LayoutType.STANDARD);
        }
    }

    public static void destroyAll() {
        int count = nativeAdCache.size();
        for (NativeAd ad : nativeAdCache.values()) {
            if (ad != null) {
                try {
                    ad.destroy();
                } catch (Exception ignored) {}
            }
        }
        nativeAdCache.clear();
        nativeAdViewCache.clear();
        loadingPositions.clear();
        failedPositions.clear();
        observedActivityPrefixes.clear();
        recordLog("🧹 [" + getFormattedTime() + "] [CLEANUP] Cleared " + count + " cached native ads from memory.");
    }
}
