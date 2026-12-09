package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.ads.AdValue;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.vehicle.information.trending.rtoexam.rto.BuildConfig;

/**
 * Enterprise-grade Firebase Analytics Manager for RTO Vehicle Information App.
 * Provides end-to-end tracking for:
 * 1. Screen views with intelligent lifecycle deduplication
 * 2. Every Ad format (Banner, Collapsible Banner, Native, Rewarded, Interstitial, App Open)
 * 3. Complete Ad lifecycle (request, loaded, failed, show attempt, show failed, impression, click, dismissal, reward)
 * 4. Ad cache hits & misses
 * 5. AdMob impression-level ad revenue (ILR) via OnPaidEventListener
 * 6. Key user actions and conversion funnels
 * 7. Debug-only structured Logcat diagnostics for Firebase DebugView verification
 */
public class Task_AnalyticsManager {

    private static final String TAG = "FIREBASE_ANALYTICS";
    private static final String REVENUE_TAG = "REVENUE_TRACKER";

    // Ad Format Constants
    public static final String FORMAT_BANNER = "banner";
    public static final String FORMAT_COLLAPSIBLE_BANNER = "collapsible_banner";
    public static final String FORMAT_NATIVE = "native";
    public static final String FORMAT_NATIVE_LIST = "native_list";
    public static final String FORMAT_INTERSTITIAL = "interstitial";
    public static final String FORMAT_REWARDED = "rewarded";
    public static final String FORMAT_REWARDED_INTERSTITIAL = "rewarded_interstitial";
    public static final String FORMAT_APP_OPEN = "app_open";

    // Ad Lifecycle Event Names
    public static final String EVENT_AD_REQUEST = "ad_request";
    public static final String EVENT_AD_LOADED = "ad_loaded";
    public static final String EVENT_AD_LOAD_FAILED = "ad_load_failed";
    public static final String EVENT_AD_SHOW_ATTEMPT = "ad_show_attempt";
    public static final String EVENT_AD_SHOW_FAILED = "ad_show_failed";
    public static final String EVENT_AD_SHOWN = "ad_shown";
    public static final String EVENT_AD_IMPRESSION = "ad_impression";
    public static final String EVENT_AD_CLICKED = "ad_clicked";
    public static final String EVENT_AD_DISMISSED = "ad_dismissed";
    public static final String EVENT_AD_REWARD_EARNED = "ad_reward_earned";
    public static final String EVENT_AD_CACHE_HIT = "ad_cache_hit";
    public static final String EVENT_AD_CACHE_MISS = "ad_cache_miss";
    public static final String EVENT_AD_PAID_REVENUE = "ad_paid_revenue";
    public static final String EVENT_AD_MISSING_CONFIG = "ad_missing_config";

    // Parameter Names
    public static final String PARAM_AD_FORMAT = "ad_format";
    public static final String PARAM_AD_UNIT_ID = "ad_unit_id";
    public static final String PARAM_AD_PLACEMENT = "ad_placement";
    public static final String PARAM_SCREEN_NAME = "screen_name";
    public static final String PARAM_LOAD_DURATION_MS = "load_duration_ms";
    public static final String PARAM_ERROR_CODE = "error_code";
    public static final String PARAM_ERROR_MESSAGE = "error_message";
    public static final String PARAM_RETRY_COUNT = "retry_count";
    public static final String PARAM_IS_CACHED = "is_cached";
    public static final String PARAM_REWARD_TYPE = "reward_type";
    public static final String PARAM_REWARD_AMOUNT = "reward_amount";
    public static final String PARAM_PRECISION_TYPE = "precision_type";
    public static final String PARAM_AD_NETWORK = "ad_network";
    public static final String PARAM_VALUE_MICROS = "value_micros";

    // User Action Event Names
    public static final String EVENT_ONBOARDING_STARTED = "onboarding_started";
    public static final String EVENT_ONBOARDING_PAGE_VIEWED = "onboarding_page_viewed";
    public static final String EVENT_ONBOARDING_COMPLETED = "onboarding_completed";
    public static final String EVENT_VEHICLE_SEARCH_INITIATED = "vehicle_search_initiated";
    public static final String EVENT_VEHICLE_SEARCH_COMPLETED = "vehicle_search_completed";
    public static final String EVENT_CHALLAN_SEARCH_INITIATED = "challan_search_initiated";
    public static final String EVENT_DL_SEARCH_INITIATED = "dl_search_initiated";
    public static final String EVENT_EXAM_CATEGORY_SELECTED = "exam_category_selected";
    public static final String EVENT_QUIZ_STARTED = "quiz_started";
    public static final String EVENT_QUIZ_OPTION_SELECTED = "quiz_option_selected";
    public static final String EVENT_QUIZ_COMPLETED = "quiz_completed";
    public static final String EVENT_REWARD_POPUP_SHOWN = "reward_popup_shown";
    public static final String EVENT_REWARD_POPUP_ACCEPTED = "reward_popup_accepted";
    public static final String EVENT_REWARD_POPUP_DISMISSED = "reward_popup_dismissed";
    public static final String EVENT_LANGUAGE_SELECTED = "language_selected";
    public static final String EVENT_FUEL_CITY_SELECTED = "fuel_city_selected";
    public static final String EVENT_RTO_OFFICE_SELECTED = "rto_office_selected";
    public static final String EVENT_CALCULATOR_USED = "calculator_used";
    public static final String EVENT_TRAFFIC_SIGNS_OPENED = "traffic_signs_opened";
    public static final String EVENT_TRAFFIC_RULES_OPENED = "traffic_rules_opened";
    public static final String EVENT_NOTIFICATION_OPENED = "notification_opened";

    // Rating & In-App Review Events
    public static final String EVENT_RATE_DIALOG_SHOWN = "rate_dialog_shown";
    public static final String EVENT_RATE_STAR_SELECTED = "rate_star_selected";
    public static final String EVENT_RATE_PLAYSTORE_REDIRECT = "rate_playstore_redirect";
    public static final String EVENT_RATE_INTERNAL_THANKS = "rate_internal_thanks";
    public static final String EVENT_RATE_DIALOG_DISMISSED = "rate_dialog_dismissed";

    private static volatile Task_AnalyticsManager sInstance;
    private final FirebaseAnalytics mFirebaseAnalytics;
    private final Context mAppContext;

    // Deduplication state for Screen Views
    private String mLastTrackedScreen = null;
    private long mLastScreenTime = 0;
    private static final long SCREEN_DEDUPLICATION_WINDOW_MS = 600;
    private volatile String mCachedTrafficType = "";

    private Task_AnalyticsManager(@NonNull Context context) {
        this.mAppContext = context.getApplicationContext();
        FirebaseAnalytics fa = null;
        try {
            fa = FirebaseAnalytics.getInstance(this.mAppContext);
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize FirebaseAnalytics: " + e.getMessage());
        }
        this.mFirebaseAnalytics = fa;
    }

    public static Task_AnalyticsManager getInstance(@Nullable Context context) {
        if (sInstance == null) {
            synchronized (Task_AnalyticsManager.class) {
                if (sInstance == null && context != null) {
                    sInstance = new Task_AnalyticsManager(context);
                }
            }
        }
        return sInstance;
    }

    // =========================================================================
    // 1. SCREEN VIEW TRACKING (With Deduplication)
    // =========================================================================

    /**
     * Records a screen view event with automatic deduplication.
     */
    public void trackScreenView(@Nullable Activity activity, @Nullable String screenName) {
        if (activity == null || screenName == null || screenName.trim().isEmpty()) {
            return;
        }

        long now = SystemClock.elapsedRealtime();
        if (screenName.equals(mLastTrackedScreen) && (now - mLastScreenTime) < SCREEN_DEDUPLICATION_WINDOW_MS) {
            // Duplicate screen view within short debounce window (e.g., config changes or rapid onResume)
            return;
        }

        mLastTrackedScreen = screenName;
        mLastScreenTime = now;

        try {
            Bundle bundle = new Bundle();
            bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
            bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());

            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle);
            }
            logDebug("📱 [SCREEN_VIEW] name=" + screenName + " class=" + activity.getClass().getSimpleName());
        } catch (Exception e) {
            Log.e(TAG, "Error in trackScreenView: " + e.getMessage());
        }
    }

    /**
     * Manual screen tracking for fragments, tabs, or non-activity view flows.
     */
    public void trackScreenViewManual(@Nullable String screenName, @Nullable String screenClass) {
        if (screenName == null || screenName.trim().isEmpty()) return;

        long now = SystemClock.elapsedRealtime();
        if (screenName.equals(mLastTrackedScreen) && (now - mLastScreenTime) < SCREEN_DEDUPLICATION_WINDOW_MS) {
            return;
        }

        mLastTrackedScreen = screenName;
        mLastScreenTime = now;

        try {
            Bundle bundle = new Bundle();
            bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
            bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass != null ? screenClass : "ManualScreen");

            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle);
            }
            logDebug("📱 [SCREEN_VIEW_MANUAL] name=" + screenName + " class=" + screenClass);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackScreenViewManual: " + e.getMessage());
        }
    }

    // =========================================================================
    // 2. AD TRACKING HELPERS (Ticket & Duration)
    // =========================================================================

    /**
     * Encapsulates an active ad request to measure load duration accurately.
     */
    public static class AdRequestTracker {
        public final String adFormat;
        public final String adUnitId;
        public final String placement;
        public final String screenName;
        public final long requestStartTimeMs;
        public int retryCount = 0;

        public AdRequestTracker(String adFormat, String adUnitId, String placement, String screenName) {
            this.adFormat = adFormat;
            this.adUnitId = adUnitId != null ? adUnitId : "";
            this.placement = placement != null ? placement : "unknown_placement";
            this.screenName = screenName != null ? screenName : "unknown_screen";
            this.requestStartTimeMs = SystemClock.elapsedRealtime();
        }

        public long getDurationMs() {
            return SystemClock.elapsedRealtime() - requestStartTimeMs;
        }
    }

    /**
     * Starts tracking an ad request and logs ad_request event.
     */
    public AdRequestTracker trackAdRequest(String adFormat, String adUnitId, String placement, String screenName) {
        AdRequestTracker tracker = new AdRequestTracker(adFormat, adUnitId, placement, screenName);
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_UNIT_ID, sanitizeAdUnit(adUnitId));
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);

            logEventInternal(EVENT_AD_REQUEST, bundle);
            logDebug("📡 [AD_REQUEST] format=" + adFormat + " placement=" + placement + " screen=" + screenName);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdRequest: " + e.getMessage());
        }
        return tracker;
    }

    /**
     * Logs successful ad load with elapsed duration.
     */
    public void trackAdLoaded(@Nullable AdRequestTracker tracker, boolean isCached) {
        if (tracker == null) return;
        trackAdLoaded(tracker.adFormat, tracker.adUnitId, tracker.placement, tracker.screenName, tracker.getDurationMs(), isCached);
    }

    public void trackAdLoaded(String adFormat, String adUnitId, String placement, String screenName, long loadDurationMs, boolean isCached) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_UNIT_ID, sanitizeAdUnit(adUnitId));
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);
            bundle.putLong(PARAM_LOAD_DURATION_MS, Math.max(0, loadDurationMs));
            bundle.putInt(PARAM_IS_CACHED, isCached ? 1 : 0);

            logEventInternal(EVENT_AD_LOADED, bundle);
            logDebug("🎉 [AD_LOADED] format=" + adFormat + " placement=" + placement + " duration=" + loadDurationMs + "ms cached=" + isCached);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdLoaded: " + e.getMessage());
        }
    }

    /**
     * Logs ad load failure with SDK error code and description.
     */
    public void trackAdLoadFailed(@Nullable AdRequestTracker tracker, int errorCode, @Nullable String errorMessage) {
        if (tracker == null) return;
        trackAdLoadFailed(tracker.adFormat, tracker.adUnitId, tracker.placement, tracker.screenName, tracker.getDurationMs(), errorCode, errorMessage, tracker.retryCount);
    }

    public void trackAdLoadFailed(String adFormat, String adUnitId, String placement, String screenName, long loadDurationMs, int errorCode, @Nullable String errorMessage, int retryCount) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_UNIT_ID, sanitizeAdUnit(adUnitId));
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);
            bundle.putLong(PARAM_LOAD_DURATION_MS, Math.max(0, loadDurationMs));
            bundle.putInt(PARAM_ERROR_CODE, errorCode);
            bundle.putString(PARAM_ERROR_MESSAGE, sanitizeErrorMessage(errorMessage));
            bundle.putInt(PARAM_RETRY_COUNT, retryCount);

            logEventInternal(EVENT_AD_LOAD_FAILED, bundle);
            logDebug("❌ [AD_LOAD_FAILED] format=" + adFormat + " placement=" + placement + " code=" + errorCode + " error=" + errorMessage + " duration=" + loadDurationMs + "ms");
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdLoadFailed: " + e.getMessage());
        }
    }

    /**
     * Logs an attempt to display an ad.
     */
    public void trackAdShowAttempt(String adFormat, String adUnitId, String placement, String screenName, boolean isCached) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_UNIT_ID, sanitizeAdUnit(adUnitId));
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);
            bundle.putInt(PARAM_IS_CACHED, isCached ? 1 : 0);

            logEventInternal(EVENT_AD_SHOW_ATTEMPT, bundle);
            logDebug("🎬 [AD_SHOW_ATTEMPT] format=" + adFormat + " placement=" + placement + " cached=" + isCached);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdShowAttempt: " + e.getMessage());
        }
    }

    /**
     * Logs when the SDK reports an ad display failure.
     */
    public void trackAdShowFailed(String adFormat, String adUnitId, String placement, String screenName, int errorCode, @Nullable String errorMessage) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_UNIT_ID, sanitizeAdUnit(adUnitId));
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);
            bundle.putInt(PARAM_ERROR_CODE, errorCode);
            bundle.putString(PARAM_ERROR_MESSAGE, sanitizeErrorMessage(errorMessage));

            logEventInternal(EVENT_AD_SHOW_FAILED, bundle);
            logDebug("⚠️ [AD_SHOW_FAILED] format=" + adFormat + " placement=" + placement + " code=" + errorCode + " error=" + errorMessage);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdShowFailed: " + e.getMessage());
        }
    }

    /**
     * Logs when an ad becomes visible on screen (separated from paid ad_impression revenue event).
     */
    public void trackAdImpression(String adFormat, String adUnitId, String placement, String screenName) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_UNIT_ID, sanitizeAdUnit(adUnitId));
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);

            logEventInternal(EVENT_AD_SHOWN, bundle);
            Log.i(REVENUE_TAG, "👀 [AD_SHOWN] format=" + (adFormat != null ? adFormat.toUpperCase(java.util.Locale.US) : "UNKNOWN")
                    + " | screen=" + screenName + " | placement=" + placement
                    + " | unit=" + sanitizeAdUnit(adUnitId)
                    + " | firebase=" + (mFirebaseAnalytics != null ? "SENT" : "NULL"));
            logDebug("👀 [AD_SHOWN] format=" + adFormat + " placement=" + placement + " screen=" + screenName);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdImpression: " + e.getMessage());
        }
    }

    /**
     * Logs an ad click callback.
     */
    public void trackAdClicked(String adFormat, String adUnitId, String placement, String screenName) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_UNIT_ID, sanitizeAdUnit(adUnitId));
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);

            logEventInternal(EVENT_AD_CLICKED, bundle);
            logDebug("👆 [AD_CLICKED] format=" + adFormat + " placement=" + placement);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdClicked: " + e.getMessage());
        }
    }

    /**
     * Logs when a full-screen ad (Interstitial, Rewarded, App Open) is dismissed.
     */
    public void trackAdDismissed(String adFormat, String adUnitId, String placement, String screenName) {
        trackAdDismissed(adFormat, adUnitId, placement, screenName, 0, false);
    }

    /**
     * Logs when a full-screen ad is dismissed with detailed watch duration, half-watched detection, and user tier.
     */
    public void trackAdDismissed(String adFormat, String adUnitId, String placement, String screenName, long durationMs, boolean isHalfWatched) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_UNIT_ID, sanitizeAdUnit(adUnitId));
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);
            long seconds = Math.max(0, durationMs / 1000);
            bundle.putLong("duration_seconds", seconds);
            bundle.putLong("watch_duration_ms", durationMs);
            bundle.putBoolean("is_half_watched", isHalfWatched);
            bundle.putString("dismiss_type", isHalfWatched ? "half_watched_or_skipped" : "full_watched");

            int userTier = new Task_PreferenceClass(mAppContext).getUserVisitTier();
            bundle.putInt("user_tier", userTier);

            logEventInternal(EVENT_AD_DISMISSED, bundle);
            logDebug("👋 [AD_DISMISSED] format=" + adFormat + " placement=" + placement + " screen=" + screenName
                    + " duration=" + seconds + "s isHalfWatched=" + isHalfWatched + " userTier=" + userTier);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdDismissed: " + e.getMessage());
        }
    }

    /**
     * Logs when an interstitial ad request / show is blocked because hourly or daily capping limit was reached.
     */
    public void trackInterstitialLimitReached(String screenName, String limitReason, int hourlyCount, int dailyCount, int hourlyLimit, int dailyLimit) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_SCREEN_NAME, screenName);
            bundle.putString("limit_reason", limitReason);
            bundle.putInt("hourly_count", hourlyCount);
            bundle.putInt("daily_count", dailyCount);
            bundle.putInt("hourly_limit", hourlyLimit);
            bundle.putInt("daily_limit", dailyLimit);
            bundle.putInt("user_tier", new Task_PreferenceClass(mAppContext).getUserVisitTier());
            logEventInternal("interstitial_limit_reached", bundle);
            logDebug("🛑 [LIMIT_REACHED] screen=" + screenName + " reason=" + limitReason + " hourly=" + hourlyCount + "/" + hourlyLimit + " daily=" + dailyCount + "/" + dailyLimit);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackInterstitialLimitReached: " + e.getMessage());
        }
    }

    /**
     * Logs when user earns a reward from a rewarded ad.
     */
    public void trackAdRewardEarned(String adFormat, String adUnitId, String placement, String screenName, @Nullable String rewardType, int rewardAmount) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_UNIT_ID, sanitizeAdUnit(adUnitId));
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);
            bundle.putString(PARAM_REWARD_TYPE, rewardType != null ? rewardType : "general_reward");
            bundle.putInt(PARAM_REWARD_AMOUNT, rewardAmount);

            logEventInternal(EVENT_AD_REWARD_EARNED, bundle);
            logDebug("🏆 [AD_REWARD_EARNED] format=" + adFormat + " type=" + rewardType + " amount=" + rewardAmount);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdRewardEarned: " + e.getMessage());
        }
    }

    /**
     * Logs when a cached ad was successfully reused.
     */
    public void trackAdCacheHit(String adFormat, String placement, String screenName) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);

            logEventInternal(EVENT_AD_CACHE_HIT, bundle);
            logDebug("⚡ [AD_CACHE_HIT] format=" + adFormat + " placement=" + placement);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdCacheHit: " + e.getMessage());
        }
    }

    /**
     * Logs when no cached ad was available.
     */
    public void trackAdCacheMiss(String adFormat, String placement, String screenName) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);

            logEventInternal(EVENT_AD_CACHE_MISS, bundle);
            logDebug("💨 [AD_CACHE_MISS] format=" + adFormat + " placement=" + placement);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdCacheMiss: " + e.getMessage());
        }
    }

    /**
     * Logs missing or empty ad unit configuration.
     */
    public void trackAdMissingConfig(String adFormat, String placement, String screenName, String reason) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString(PARAM_AD_FORMAT, adFormat);
            bundle.putString(PARAM_AD_PLACEMENT, placement);
            bundle.putString(PARAM_SCREEN_NAME, screenName);
            bundle.putString("reason", reason != null ? reason : "AdUnitId empty");

            logEventInternal(EVENT_AD_MISSING_CONFIG, bundle);
            logDebug("⚠️ [AD_MISSING_CONFIG] format=" + adFormat + " reason=" + reason);
        } catch (Exception e) {
            Log.e(TAG, "Error in trackAdMissingConfig: " + e.getMessage());
        }
    }

    // =========================================================================
    // 3. AD REVENUE TRACKING (OnPaidEventListener)
    // =========================================================================

    /**
     * Records impression-level ad revenue using Google Mobile Ads SDK AdValue.
     * Logs both Firebase standard ad_impression event with value/currency and custom ad_paid_revenue event.
     */
    public void trackAdRevenue(@NonNull String adFormat,
                               @Nullable String adUnitId,
                               @NonNull String placement,
                               @NonNull String screenName,
                               @NonNull AdValue adValue,
                               @Nullable String network) {
        try {
            long valueMicros = adValue.getValueMicros();
            double valueNormalized = valueMicros / 1000000.0;
            String rawCurrency = adValue.getCurrencyCode();
            String currency = (rawCurrency != null && !rawCurrency.trim().isEmpty()) ? rawCurrency.trim() : "USD";
            int precisionType = adValue.getPrecisionType();

            // 1. Firebase Standard Ad Revenue Event (AD_IMPRESSION)
            Bundle standardBundle = new Bundle();
            standardBundle.putDouble(FirebaseAnalytics.Param.VALUE, valueNormalized);
            standardBundle.putString(FirebaseAnalytics.Param.CURRENCY, currency);
            standardBundle.putString(FirebaseAnalytics.Param.AD_PLATFORM, "AdMob");
            standardBundle.putString(FirebaseAnalytics.Param.AD_FORMAT, adFormat);
            standardBundle.putString(FirebaseAnalytics.Param.AD_UNIT_NAME, sanitizeAdUnit(adUnitId));
            standardBundle.putString("ad_unit_id", sanitizeAdUnit(adUnitId));
            standardBundle.putInt("precision", precisionType);
            standardBundle.putString("formatted_revenue", String.format(java.util.Locale.US, "%.6f", valueNormalized));
            standardBundle.putString(PARAM_SCREEN_NAME, screenName);
            standardBundle.putString(PARAM_AD_PLACEMENT, placement);
            if (mCachedTrafficType != null && !mCachedTrafficType.isEmpty()) {
                standardBundle.putString("traffic_type", mCachedTrafficType);
            }
            if (network != null && !network.isEmpty()) {
                standardBundle.putString(FirebaseAnalytics.Param.AD_SOURCE, network);
            }

            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.AD_IMPRESSION, standardBundle);
            }

            // 2. Custom Detailed Paid Revenue Event for placement-wise segmentation
            Bundle customBundle = new Bundle();
            customBundle.putString(PARAM_AD_FORMAT, adFormat);
            customBundle.putString(PARAM_AD_UNIT_ID, sanitizeAdUnit(adUnitId));
            customBundle.putString(PARAM_AD_PLACEMENT, placement);
            customBundle.putString(PARAM_SCREEN_NAME, screenName);
            customBundle.putLong(PARAM_VALUE_MICROS, valueMicros);
            customBundle.putString(FirebaseAnalytics.Param.CURRENCY, currency);
            customBundle.putInt(PARAM_PRECISION_TYPE, precisionType);
            customBundle.putString(PARAM_AD_NETWORK, network != null ? network : "AdMob");

            logEventInternal(EVENT_AD_PAID_REVENUE, customBundle);

            String formattedRev = String.format(java.util.Locale.US, "%.6f", valueNormalized);
            String cleanAdUnit = sanitizeAdUnit(adUnitId);
            String statusMsg = (mFirebaseAnalytics != null)
                    ? "SUCCESSFULLY SENT TO FIREBASE (ad_impression + ad_paid_revenue)"
                    : "SKIPPED (mFirebaseAnalytics is null)";

            Log.e(REVENUE_TAG, "=================================================");
            Log.e(REVENUE_TAG, "💰💰💰 [AD REVENUE RECEIVED AND LOGGED TO FIREBASE] 💰💰💰");
            Log.e(REVENUE_TAG, ">>> AD FORMAT    : " + (adFormat != null ? adFormat.toUpperCase(java.util.Locale.US) : "UNKNOWN"));
            Log.e(REVENUE_TAG, ">>> SCREEN NAME  : " + screenName);
            Log.e(REVENUE_TAG, ">>> PLACEMENT    : " + placement);
            Log.e(REVENUE_TAG, ">>> REVENUE VALUE: $" + formattedRev + " " + currency);
            Log.e(REVENUE_TAG, ">>> VALUE MICROS : " + valueMicros);
            Log.e(REVENUE_TAG, ">>> PRECISION    : " + precisionType);
            Log.e(REVENUE_TAG, ">>> AD UNIT ID   : " + cleanAdUnit);
            Log.e(REVENUE_TAG, ">>> STATUS       : " + statusMsg);
            Log.e(REVENUE_TAG, "=================================================");

            logDebug("💰 [AD_REVENUE] format=" + adFormat + " placement=" + placement + " revenue=" + valueNormalized + " " + currency + " (micros=" + valueMicros + ")");
        } catch (Exception e) {
            Log.e(REVENUE_TAG, "Error in trackAdRevenue: " + e.getMessage());
            Log.e(TAG, "Error in trackAdRevenue: " + e.getMessage());
        }
    }

    // =========================================================================
    // 4. USER ACTION TRACKING
    // =========================================================================

    public void trackOnboardingStarted() {
        logEventInternal(EVENT_ONBOARDING_STARTED, new Bundle());
        logDebug("🚀 [ACTION] Onboarding started");
    }

    public void trackOnboardingPageViewed(int stepIndex, @Nullable String title) {
        Bundle bundle = new Bundle();
        bundle.putInt("step_index", stepIndex);
        if (title != null) bundle.putString("step_title", title);
        logEventInternal(EVENT_ONBOARDING_PAGE_VIEWED, bundle);
        logDebug("🚀 [ACTION] Onboarding page viewed: " + stepIndex + " (" + title + ")");
    }

    public void trackOnboardingCompleted() {
        logEventInternal(EVENT_ONBOARDING_COMPLETED, new Bundle());
        logDebug("🚀 [ACTION] Onboarding completed");
    }

    public void trackVehicleSearchInitiated(@NonNull String searchType) {
        Bundle bundle = new Bundle();
        bundle.putString("search_type", searchType);
        logEventInternal(EVENT_VEHICLE_SEARCH_INITIATED, bundle);
        logDebug("🔍 [ACTION] Vehicle search initiated: type=" + searchType);
    }

    public void trackVehicleSearchCompleted(@NonNull String searchType, @NonNull String status) {
        Bundle bundle = new Bundle();
        bundle.putString("search_type", searchType);
        bundle.putString("status", status); // success / not_found / error
        logEventInternal(EVENT_VEHICLE_SEARCH_COMPLETED, bundle);
        logDebug("🔍 [ACTION] Vehicle search completed: type=" + searchType + " status=" + status);
    }

    public void trackChallanSearchInitiated() {
        logEventInternal(EVENT_CHALLAN_SEARCH_INITIATED, new Bundle());
        logDebug("📋 [ACTION] Challan search initiated");
    }

    public void trackDLSearchInitiated() {
        logEventInternal(EVENT_DL_SEARCH_INITIATED, new Bundle());
        logDebug("🪪 [ACTION] DL search initiated");
    }

    public void trackExamCategorySelected(@NonNull String categoryName, @Nullable String language) {
        Bundle bundle = new Bundle();
        bundle.putString("category_name", categoryName);
        if (language != null) bundle.putString("language", language);
        logEventInternal(EVENT_EXAM_CATEGORY_SELECTED, bundle);
        logDebug("📚 [ACTION] Exam category selected: " + categoryName + " (" + language + ")");
    }

    public void trackQuizStarted(int totalQuestions, @Nullable String language) {
        Bundle bundle = new Bundle();
        bundle.putInt("total_questions", totalQuestions);
        if (language != null) bundle.putString("language", language);
        logEventInternal(EVENT_QUIZ_STARTED, bundle);
        logDebug("📝 [ACTION] Quiz started: " + totalQuestions + " questions (" + language + ")");
    }

    public void trackQuizOptionSelected(int questionIndex, boolean isCorrect) {
        Bundle bundle = new Bundle();
        bundle.putInt("question_index", questionIndex);
        bundle.putInt("is_correct", isCorrect ? 1 : 0);
        logEventInternal(EVENT_QUIZ_OPTION_SELECTED, bundle);
    }

    public void trackQuizCompleted(int score, int totalQuestions, double percentage, boolean isPassed) {
        Bundle bundle = new Bundle();
        bundle.putInt("score", score);
        bundle.putInt("total_questions", totalQuestions);
        bundle.putDouble("percentage", percentage);
        bundle.putInt("is_passed", isPassed ? 1 : 0);
        logEventInternal(EVENT_QUIZ_COMPLETED, bundle);
        logDebug("🏁 [ACTION] Quiz completed: score=" + score + "/" + totalQuestions + " passed=" + isPassed);
    }

    public void trackRewardPopupShown(@NonNull String rewardType, @NonNull String placement) {
        Bundle bundle = new Bundle();
        bundle.putString(PARAM_REWARD_TYPE, rewardType);
        bundle.putString(PARAM_AD_PLACEMENT, placement);
        logEventInternal(EVENT_REWARD_POPUP_SHOWN, bundle);
        logDebug("🎁 [POPUP_SHOWN] rewardType=" + rewardType + " placement=" + placement);
    }

    public void trackRewardPopupAccepted(@NonNull String rewardType, @NonNull String placement) {
        Bundle bundle = new Bundle();
        bundle.putString(PARAM_REWARD_TYPE, rewardType);
        bundle.putString(PARAM_AD_PLACEMENT, placement);
        logEventInternal(EVENT_REWARD_POPUP_ACCEPTED, bundle);
        logDebug("🎁 [POPUP_ACCEPTED] rewardType=" + rewardType + " placement=" + placement);
    }

    public void trackRewardPopupDismissed(@NonNull String rewardType, @NonNull String placement) {
        Bundle bundle = new Bundle();
        bundle.putString(PARAM_REWARD_TYPE, rewardType);
        bundle.putString(PARAM_AD_PLACEMENT, placement);
        logEventInternal(EVENT_REWARD_POPUP_DISMISSED, bundle);
        logDebug("🎁 [POPUP_DISMISSED] rewardType=" + rewardType + " placement=" + placement);
    }

    public void trackLanguageSelected(@NonNull String language) {
        Bundle bundle = new Bundle();
        bundle.putString("selected_language", language);
        logEventInternal(EVENT_LANGUAGE_SELECTED, bundle);
        logDebug("🌐 [ACTION] Language selected: " + language);
    }

    public void trackFuelCitySelected(@NonNull String city, @Nullable String state) {
        Bundle bundle = new Bundle();
        bundle.putString("city", city);
        if (state != null) bundle.putString("state", state);
        logEventInternal(EVENT_FUEL_CITY_SELECTED, bundle);
        logDebug("⛽ [ACTION] Fuel city selected: " + city + ", " + state);
    }

    public void trackRTOOfficeSelected(@NonNull String officeName, @Nullable String state) {
        Bundle bundle = new Bundle();
        bundle.putString("office_name", officeName);
        if (state != null) bundle.putString("state", state);
        logEventInternal(EVENT_RTO_OFFICE_SELECTED, bundle);
        logDebug("🏛️ [ACTION] RTO office selected: " + officeName + ", " + state);
    }

    public void trackCalculatorUsed(@NonNull String calculatorType) {
        Bundle bundle = new Bundle();
        bundle.putString("calculator_type", calculatorType); // emi / mileage / resale
        logEventInternal(EVENT_CALCULATOR_USED, bundle);
        logDebug("🧮 [ACTION] Calculator used: " + calculatorType);
    }

    public void trackTrafficSignsOpened(@Nullable String language) {
        Bundle bundle = new Bundle();
        if (language != null) bundle.putString("language", language);
        logEventInternal(EVENT_TRAFFIC_SIGNS_OPENED, bundle);
        logDebug("🚦 [ACTION] Traffic signs opened");
    }

    public void trackTrafficRulesOpened() {
        logEventInternal(EVENT_TRAFFIC_RULES_OPENED, new Bundle());
        logDebug("📜 [ACTION] Traffic rules opened");
    }

    public void trackNotificationOpened(@Nullable String templateId, @Nullable String notificationType) {
        Bundle bundle = new Bundle();
        if (templateId != null) bundle.putString("template_id", templateId);
        if (notificationType != null) bundle.putString("notification_type", notificationType);
        logEventInternal(EVENT_NOTIFICATION_OPENED, bundle);
        logDebug("🔔 [ACTION] Notification opened: " + templateId);
    }

    /**
     * Tracks First-time vs Repeat user app launches and sets User Properties in Firebase Analytics.
     * User Properties:
     * - user_type: "first_time" or "repeat_user"
     * - user_tier: "tier_1", "tier_2", or "tier_3_plus"
     * - app_open_count: open count number
     * Events:
     * - app_launch_first_time (when openCount <= 1)
     * - app_launch_repeat (when openCount > 1)
     */
    public void trackUserLaunch(int openCount, int userTier) {
        try {
            String userType = (openCount <= 1) ? "first_time" : "repeat_user";
            String tierStr = (userTier == 1) ? "tier_1" : (userTier == 2 ? "tier_2" : "tier_3_plus");

            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.setUserProperty("user_type", userType);
                mFirebaseAnalytics.setUserProperty("user_tier", tierStr);
                mFirebaseAnalytics.setUserProperty("app_open_count", String.valueOf(openCount));
            }

            Bundle bundle = new Bundle();
            bundle.putInt("open_count", openCount);
            bundle.putInt("user_tier", userTier);
            bundle.putString("user_type", userType);

            if (openCount <= 1) {
                logEventInternal("app_launch_first_time", bundle);
                logDebug("[ANALYTICS] First-Time User Launch logged (Tier: " + tierStr + ")");
            } else {
                logEventInternal("app_launch_repeat", bundle);
                logDebug("[ANALYTICS] Repeat User Launch logged (Open Count: " + openCount + ", Tier: " + tierStr + ")");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error tracking user launch: " + e.getMessage());
        }
    }

    public void applySavedTrafficProperties(@Nullable String trafficType, @Nullable String installSource, @Nullable String installMedium) {
        try {
            String safeTraffic = sanitizeUserProp(trafficType, "organic");
            String safeSource = sanitizeUserProp(installSource, "direct_or_unknown");
            String safeMedium = sanitizeUserProp(installMedium, "none");
            mCachedTrafficType = safeTraffic;
            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.setUserProperty("traffic_type", safeTraffic);
                mFirebaseAnalytics.setUserProperty("install_source", safeSource);
                mFirebaseAnalytics.setUserProperty("install_medium", safeMedium);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error applying saved traffic properties: " + e.getMessage());
        }
    }

    public void trackInstallAttribution(@NonNull String trafficType,
                                        boolean isPaid,
                                        @Nullable String utmSource,
                                        @Nullable String utmMedium,
                                        @Nullable String utmCampaign,
                                        boolean hasGclid,
                                        long clickTimestampSec,
                                        long installTimestampSec) {
        try {
            String safeTraffic = sanitizeUserProp(trafficType, "organic");
            String safeSource = sanitizeUserProp(utmSource, "direct_or_unknown");
            String safeMedium = sanitizeUserProp(utmMedium, "none");
            String safeCampaign = sanitizeErrorMessage(utmCampaign != null ? utmCampaign : "none");
            mCachedTrafficType = safeTraffic;

            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.setUserProperty("traffic_type", safeTraffic);
                mFirebaseAnalytics.setUserProperty("install_source", safeSource);
                mFirebaseAnalytics.setUserProperty("install_medium", safeMedium);
            }

            Bundle bundle = new Bundle();
            bundle.putString("traffic_type", safeTraffic);
            bundle.putInt("is_paid", isPaid ? 1 : 0);
            bundle.putString("utm_source", safeSource);
            bundle.putString("utm_medium", safeMedium);
            bundle.putString("utm_campaign", safeCampaign);
            bundle.putInt("has_gclid", hasGclid ? 1 : 0);
            bundle.putLong("click_timestamp", Math.max(0L, clickTimestampSec));
            bundle.putLong("install_timestamp", Math.max(0L, installTimestampSec));

            logEventInternal("install_attribution", bundle);
            logDebug("🎯 [ATTRIBUTION] traffic_type=" + safeTraffic + ", source=" + safeSource + ", medium=" + safeMedium + ", paid=" + isPaid);
        } catch (Exception e) {
            Log.e(TAG, "Error tracking install attribution: " + e.getMessage());
        }
    }

    private String sanitizeUserProp(@Nullable String val, @NonNull String fallback) {
        if (val == null || val.trim().isEmpty()) return fallback;
        String trimmed = val.trim();
        return trimmed.length() > 36 ? trimmed.substring(0, 36) : trimmed;
    }

    public void trackCustomEvent(@NonNull String eventName, @Nullable Bundle bundle) {
        logEventInternal(eventName, bundle != null ? bundle : new Bundle());
    }

    // =========================================================================
    // INTERNAL UTILITIES
    // =========================================================================

    private void logEventInternal(@NonNull String eventName, @NonNull Bundle bundle) {
        try {
            if (mCachedTrafficType != null && !mCachedTrafficType.isEmpty() && !bundle.containsKey("traffic_type")) {
                bundle.putString("traffic_type", mCachedTrafficType);
            }
            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.logEvent(eventName, bundle);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error logging event '" + eventName + "': " + e.getMessage());
        }
    }

    private String sanitizeAdUnit(@Nullable String adUnitId) {
        if (adUnitId == null || adUnitId.trim().isEmpty()) {
            return "empty_or_null";
        }
        return adUnitId.trim();
    }

    private String sanitizeErrorMessage(@Nullable String message) {
        if (message == null || message.trim().isEmpty()) {
            return "unknown_error";
        }
        // Limit error message length to avoid Firebase Analytics string size truncation
        if (message.length() > 96) {
            return message.substring(0, 96);
        }
        return message;
    }

    public void trackRateDialogShown(int examCount, @Nullable String screen) {
        Bundle bundle = new Bundle();
        bundle.putInt("exam_count", examCount);
        if (screen != null) bundle.putString("screen", screen);
        logEventInternal(EVENT_RATE_DIALOG_SHOWN, bundle);
        logDebug("⭐ [RATING] Dialog shown on exam #" + examCount + " (Screen: " + screen + ")");
    }

    public void trackRateStarSelected(int stars, @NonNull String sentiment) {
        Bundle bundle = new Bundle();
        bundle.putInt("stars", stars);
        bundle.putString("sentiment", sentiment);
        logEventInternal(EVENT_RATE_STAR_SELECTED, bundle);
        logDebug("⭐ [RATING] Star selected: " + stars + " (" + sentiment + ")");
    }

    public void trackRatePlayStoreRedirect(int stars) {
        Bundle bundle = new Bundle();
        bundle.putInt("stars", stars);
        bundle.putString("destination", "GooglePlayStore");
        logEventInternal(EVENT_RATE_PLAYSTORE_REDIRECT, bundle);
        logDebug("🚀 [RATING] User redirected to Play Store with " + stars + " stars!");
    }

    public void trackRateInternalThanks(int stars, @Nullable String feedback) {
        Bundle bundle = new Bundle();
        bundle.putInt("stars", stars);
        bundle.putString("has_feedback", (feedback != null && !feedback.trim().isEmpty()) ? "true" : "false");
        logEventInternal(EVENT_RATE_INTERNAL_THANKS, bundle);
        logDebug("🙏 [RATING] Internal thanks recorded for " + stars + " stars");
    }

    public void trackRateDialogDismissed(@NonNull String action, int examCount) {
        Bundle bundle = new Bundle();
        bundle.putString("action", action);
        bundle.putInt("exam_count", examCount);
        logEventInternal(EVENT_RATE_DIALOG_DISMISSED, bundle);
        logDebug("👋 [RATING] Dialog dismissed: " + action + " (Exam #" + examCount + ")");
    }

    private void logDebug(String message) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, message);
        }
    }
}
