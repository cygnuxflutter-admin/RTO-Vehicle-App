package com.vehicle.information.trending.rtoexam.rto.Task_adManager;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.remoteconfig.ConfigUpdate;
import com.google.firebase.remoteconfig.ConfigUpdateListener;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.vehicle.information.trending.rtoexam.rto.BuildConfig;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FestivalIconManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Central manager for Firebase Remote Config controlling:
 * 1. Global Ads switch (ads_enabled)
 * 2. Ad click toggle (ad_click_enabled) & Ad click counter interval (+ / -)
 * 3. Screen-by-screen ad configuration via Remote Config (banner, native, interstitial per screen)
 * 4. Ad Unit IDs and App Update metadata
 *
 * Powered by Firebase Remote Config with real-time updates listener & offline cache fallback.
 */
public class Task_RemoteConfigManager {

    private static final String TAG = "FIREBASE_ADS";
    public static final String REMOTE_CONFIG_KEY = "app_ad_config";
    public static final String REMOTE_CONFIG_KEY_1ST = "app_ad_config_1st";
    public static final String REMOTE_CONFIG_KEY_2ND = "app_ad_config_2nd";
    public static final String REMOTE_CONFIG_KEY_3RD = "app_ad_config_3rd";
    public static final String REMOTE_CONFIG_FESTIVAL_KEY = "app_festival_config";

    private static final String PREF_CACHED_JSON = "cached_remote_config_json";
    private static final String PREF_CACHED_JSON_TIER_1 = "cached_remote_config_json_1";
    private static final String PREF_CACHED_JSON_TIER_2 = "cached_remote_config_json_2";
    private static final String PREF_CACHED_JSON_TIER_3 = "cached_remote_config_json_3";
    private static final String PREF_CACHED_FESTIVAL_JSON = "cached_festival_config_json";

    private static volatile Task_RemoteConfigManager instance;
    private final Context context;
    private final SharedPreferences prefs;

    // In-memory parsed settings for ultra-fast, zero-latency synchronous access
    private boolean adsEnabled = true;
    private boolean adClickEnabled = true;
    private int interstitialClickCount = 3;
    private boolean bannerAdShow = true;
    private boolean nativeAdShow = true;
    private boolean appOpenAdShow = true;
    private boolean rewardAdShow = true;
    private String examGateMode = "daily_limit";
    private boolean adBlockDetectionEnabled = true;

    private boolean bannerGateEnabled = true;
    private int bannerGateTimeoutSeconds = 3;
    private boolean nativeAdLoaderEnabled = true;
    private int nativeAdLoaderSeconds = 2;
    private boolean rateDialogEnabled = true;
    private int rateDialogExamTrigger = 3;
    private int rateDialogMinVisitCount = 3;

    private int splashScreenAdsManage = 0;
    private int splashTimeoutSeconds = 5;
    private int splashDurationSeconds = 3;
    private int foregroundAppOpenAd = 1;
    private int appOpenFallbackInterstitial = 0;
    private int interstitialHourlyLimit = 0;
    private int interstitialDailyLimit = 0;

    // Structured Foreground App Open Config
    public static class ForegroundAppOpenConfig {
        public boolean enabled = true;
        public String adId = "";
        public int cooldownSeconds = 5;
        public boolean suppressOnAdClick = false;
        public boolean suppressOnIntent = false;

        public ForegroundAppOpenConfig() {}

        public ForegroundAppOpenConfig(boolean enabled, String adId, int cooldownSeconds, boolean suppressOnAdClick, boolean suppressOnIntent) {
            this.enabled = enabled;
            this.adId = adId;
            this.cooldownSeconds = cooldownSeconds;
            this.suppressOnAdClick = suppressOnAdClick;
            this.suppressOnIntent = suppressOnIntent;
        }
    }
    private ForegroundAppOpenConfig foregroundAppOpenConfig = new ForegroundAppOpenConfig();

    // App Update fields
    private int updateAvailable = 0;
    private int updateVersionCode = BuildConfig.VERSION_CODE;
    private String updateVersionName = BuildConfig.VERSION_NAME;
    private int forceUpdate = 0;
    private String updateMessage = "";

    // Ad Unit IDs
    private final Map<String, String> adUnitIds = new HashMap<>();

    // Screen-by-Screen configurations: screenName -> ScreenAdConfig
    private final Map<String, ScreenAdConfig> screenConfigs = new HashMap<>();

    // Module-by-Module Reward Ad configurations: moduleName -> Boolean
    private final Map<String, Boolean> rewardModules = new HashMap<>();

    public static class ScreenAdConfig {
        public boolean bannerAd = true;
        public boolean nativeAd = true;
        public boolean interstitialAd = true;
        public int interstitialClickCount = 0; // 0 means inherit global
        public boolean collapsibleBanner = false;

        public ScreenAdConfig(boolean banner, boolean nativeAd, boolean interstitial, int clickCount) {
            this(banner, nativeAd, interstitial, clickCount, false);
        }

        public ScreenAdConfig(boolean banner, boolean nativeAd, boolean interstitial, int clickCount, boolean collapsible) {
            this.bannerAd = banner;
            this.nativeAd = nativeAd;
            this.interstitialAd = interstitial;
            this.interstitialClickCount = clickCount;
            this.collapsibleBanner = collapsible;
        }
    }

    public interface OnConfigFetchListener {
        void onComplete(boolean success);
    }

        public static boolean isValidJson(String jsonStr) {
        if (jsonStr == null) return false;
        String trimmed = jsonStr.trim();
        if (trimmed.isEmpty()) return false;
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return false;
        try {
            new JSONObject(trimmed);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public synchronized void reloadTierConfig() {
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        int tier = pref.getUserVisitTier();

        String cachedJson = "";
        if (tier == 2) {
            cachedJson = prefs.getString(PREF_CACHED_JSON_TIER_2, "");
        } else if (tier >= 3) {
            cachedJson = prefs.getString(PREF_CACHED_JSON_TIER_3, "");
        }
        if (cachedJson == null || cachedJson.trim().isEmpty()) {
            cachedJson = prefs.getString(PREF_CACHED_JSON_TIER_1, prefs.getString(PREF_CACHED_JSON, ""));
        }

        if (isValidJson(cachedJson)) {
            parseAndApplyJson(cachedJson, "LOCAL_CACHE (TIER " + tier + ")");
        } else if (tier == 1 && (cachedJson == null || cachedJson.trim().isEmpty())) {
            parseAndApplyJson(getDefaultJson(), "APP_DEFAULTS (TIER 1)");
        }

        // Re-evaluate cached festival icon config on startup (auto-restores default when expired)
        String cachedFestivalJson = prefs.getString(PREF_CACHED_FESTIVAL_JSON, Task_FestivalIconManager.DEFAULT_CONFIG_JSON);
        Task_FestivalIconManager.applyConfig(context, cachedFestivalJson);
    }

    private Task_RemoteConfigManager(Context context) {
        instance = this;
        this.context = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        this.prefs = PreferenceManager.getDefaultSharedPreferences(this.context);

        // Load cached config for current user tier immediately (0ms offline latency)
        reloadTierConfig();
    }

    public static Task_RemoteConfigManager getInstance(Context context) {
        if (instance == null) {
            synchronized (Task_RemoteConfigManager.class) {
                if (instance == null) {
                    instance = new Task_RemoteConfigManager(context);
                }
            }
        }
        return instance;
    }

    /**
     * Initialize Firebase Remote Config with Real-Time Updates listener and fallback Realtime DB.
     */
    private boolean isInitialized = false;

    public synchronized void init() {
        if (isInitialized) return;
        isInitialized = true;
        try {
            FirebaseRemoteConfig remoteConfig = FirebaseRemoteConfig.getInstance();
            FirebaseRemoteConfigSettings settings = new FirebaseRemoteConfigSettings.Builder()
                    .setMinimumFetchIntervalInSeconds(BuildConfig.DEBUG ? 0 : 300)
                    .build();
            remoteConfig.setConfigSettingsAsync(settings);

            Map<String, Object> defaults = new HashMap<>();
            defaults.put(REMOTE_CONFIG_KEY, getDefaultJson());
            defaults.put(REMOTE_CONFIG_KEY_2ND, "");
            defaults.put(REMOTE_CONFIG_KEY_3RD, "");
            defaults.put(REMOTE_CONFIG_FESTIVAL_KEY, Task_FestivalIconManager.DEFAULT_CONFIG_JSON);
            remoteConfig.setDefaultsAsync(defaults);

            // Register Real-Time Remote Config Listener
            remoteConfig.addOnConfigUpdateListener(new ConfigUpdateListener() {
                @Override
                public void onUpdate(@NonNull ConfigUpdate configUpdate) {
                    Log.d(TAG, "⚡ [REMOTE_CONFIG] Realtime update detected: " + configUpdate.getUpdatedKeys());
                    remoteConfig.activate().addOnCompleteListener(new OnCompleteListener<Boolean>() {
                        @Override
                        public void onComplete(@NonNull Task<Boolean> task) {
                            Log.d(TAG, "✅ [REMOTE_CONFIG] Live config received from Firebase Remote Config!");
                            applyRemoteConfigByTier(remoteConfig, "FIREBASE_REMOTE_CONFIG (REALTIME_UPDATE)");
                        }
                    });
                }

                @Override
                public void onError(@NonNull FirebaseRemoteConfigException error) {
                    Log.w(TAG, "Remote Config update listener error: " + error.getMessage());
                }
            });

            Log.d(TAG, "Firebase Remote Config initialized with default and live listener.");
            // 4. Apply automatic festival launcher icon configuration (app_festival_config)
            applyFestivalConfigFromRemoteConfig(remoteConfig);
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase Remote Config: " + e.getMessage());
        }
    }

    /**
     * Fetch latest Firebase Remote Config with smart 2.5s fallback buffer.
     */
    public void fetchRemoteConfig(final OnConfigFetchListener listener) {
        init();
        final boolean[] isCompleted = new boolean[]{false};
        final Handler timeoutHandler = new Handler(Looper.getMainLooper());
        final Runnable timeoutRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isCompleted[0]) {
                    isCompleted[0] = true;
                    Log.w(TAG, "⏱️ [REMOTE_CONFIG] Fetch timed out (2.5s) -> proceeding safely with cached data");
                    if (listener != null) {
                        listener.onComplete(false);
                    }
                }
            }
        };
        timeoutHandler.postDelayed(timeoutRunnable, 2500);

        try {
            final FirebaseRemoteConfig remoteConfig = FirebaseRemoteConfig.getInstance();
            remoteConfig.fetchAndActivate()
                    .addOnCompleteListener(new OnCompleteListener<Boolean>() {
                        @Override
                        public void onComplete(@NonNull Task<Boolean> task) {
                            if (!isCompleted[0]) {
                                isCompleted[0] = true;
                                timeoutHandler.removeCallbacks(timeoutRunnable);
                                if (task.isSuccessful()) {
                                    Log.d(TAG, "✅ [REMOTE_CONFIG] Successfully fetched fresh config from Firebase Remote Config!");
                                    applyRemoteConfigByTier(remoteConfig, "FIREBASE_REMOTE_CONFIG (NETWORK_FETCH)");
                                    if (listener != null) {
                                        listener.onComplete(true);
                                    }
                                } else {
                                    Log.w(TAG, "⚠️ [REMOTE_CONFIG] Fetch unsuccessful -> using cache: " + task.getException());
                                    if (listener != null) {
                                        listener.onComplete(false);
                                    }
                                }
                            }
                        }
                    });
            // 4. Apply automatic festival launcher icon configuration (app_festival_config)
            applyFestivalConfigFromRemoteConfig(remoteConfig);
        } catch (Exception e) {
            Log.e(TAG, "❌ [REMOTE_CONFIG] Exception: " + e.getMessage());
            if (!isCompleted[0]) {
                isCompleted[0] = true;
                timeoutHandler.removeCallbacks(timeoutRunnable);
                if (listener != null) {
                    listener.onComplete(false);
                }
            }
        }
    }

    /**
     * Legacy alias: Calls fetchRemoteConfig so existing callers seamlessly use Remote Config.
     */
    public void fetchRealtimeDbConfig(final OnConfigFetchListener listener) {
        fetchRemoteConfig(listener);
    }

    /**
     * Parses the central JSON string and updates in-memory flags and Task_PreferenceClass.
     */
        public synchronized void applyRemoteConfigByTier(FirebaseRemoteConfig remoteConfig, String source) {
        if (remoteConfig == null) return;
        try {
            // 1. Tier 1 config (primary app_ad_config or fallback app_ad_config_1st)
            String json1 = remoteConfig.getString(REMOTE_CONFIG_KEY);
            if (!isValidJson(json1)) {
                json1 = remoteConfig.getString(REMOTE_CONFIG_KEY_1ST);
            }

            // 2. Tier 2 config (supports app_ad_config_2nd, app_ad_config_2, app_ad_config_second)
            String json2 = remoteConfig.getString(REMOTE_CONFIG_KEY_2ND);
            if (!isValidJson(json2)) {
                json2 = remoteConfig.getString("app_ad_config_2");
            }
            if (!isValidJson(json2)) {
                json2 = remoteConfig.getString("app_ad_config_second");
            }

            // 3. Tier 3 config (supports app_ad_config_3rd, app_ad_config_3, app_ad_config_third)
            String json3 = remoteConfig.getString(REMOTE_CONFIG_KEY_3RD);
            if (!isValidJson(json3)) {
                json3 = remoteConfig.getString("app_ad_config_3");
            }
            if (!isValidJson(json3)) {
                json3 = remoteConfig.getString("app_ad_config_third");
            }

            // Cache available tier JSONs to SharedPreferences for offline persistence
            SharedPreferences.Editor editor = prefs.edit();
            if (isValidJson(json1)) {
                editor.putString(PREF_CACHED_JSON_TIER_1, json1);
                editor.putString(PREF_CACHED_JSON, json1);
            }
            if (isValidJson(json2)) {
                editor.putString(PREF_CACHED_JSON_TIER_2, json2);
            }
            if (isValidJson(json3)) {
                editor.putString(PREF_CACHED_JSON_TIER_3, json3);
            }
            editor.apply();

            // Determine active user tier (1 = 1st visit, 2 = 2nd visit, 3 = 3rd+ visit)
            Task_PreferenceClass pref = new Task_PreferenceClass(context);
            int tier = pref.getUserVisitTier();
            String targetJson = null;
            String selectedKey = null;

            if (tier == 1) {
                if (isValidJson(json1)) {
                    targetJson = json1;
                    selectedKey = REMOTE_CONFIG_KEY + " [Tier 1: 1st User]";
                }
            } else if (tier == 2) {
                if (isValidJson(json2)) {
                    targetJson = json2;
                    selectedKey = REMOTE_CONFIG_KEY_2ND + " [Tier 2: 2nd User]";
                } else if (isValidJson(json1)) {
                    targetJson = json1;
                    selectedKey = REMOTE_CONFIG_KEY + " [Fallback for Tier 2]";
                }
            } else {
                if (isValidJson(json3)) {
                    targetJson = json3;
                    selectedKey = REMOTE_CONFIG_KEY_3RD + " [Tier 3: 3rd+ User]";
                } else if (isValidJson(json1)) {
                    targetJson = json1;
                    selectedKey = REMOTE_CONFIG_KEY + " [Fallback for Tier 3]";
                }
            }

            if (targetJson != null && !targetJson.trim().isEmpty()) {
                parseAndApplyJson(targetJson, source + " -> " + selectedKey);
                Log.d("FIREBASE_ADS", "╔═══════════════════════════════════════════════════════════════");
                Log.d("FIREBASE_ADS", "║ 🎯 [TIER_DISPATCH] ACTIVE REMOTE CONFIG LOADED FROM FIREBASE");
                Log.d("FIREBASE_ADS", "║ 👤 User Tier       : Tier " + tier + (tier == 1 ? " (1st Time User)" : (tier == 2 ? " (2nd Time User)" : " (3rd+ Time User)")));
                Log.d("FIREBASE_ADS", "║ 📱 Total App Opens : #" + pref.getUserAppOpenCount());
                Log.d("FIREBASE_ADS", "║ 🔑 JSON Parameter  : " + selectedKey);
                Log.d("FIREBASE_ADS", "║ 📊 Interstitial Clks: " + interstitialClickCount + " clicks");
                Log.d("FIREBASE_ADS", "║ 🖼️ Native Ad Show  : " + nativeAdShow);
                Log.d("FIREBASE_ADS", "║ 📌 Banner Ad Show  : " + bannerAdShow);
                Log.d("FIREBASE_ADS", "╚═══════════════════════════════════════════════════════════════");
            } else {
                Log.w(TAG, "⚠️ [TIER_DISPATCH] No valid JSON found for Tier " + tier + ", retaining current config.");
            }
            // 4. Apply automatic festival launcher icon configuration (app_festival_config)
            applyFestivalConfigFromRemoteConfig(remoteConfig);
        } catch (Exception e) {
            Log.e(TAG, "❌ [TIER_DISPATCH] Error applying tier config: " + e.getMessage(), e);
        }
    }

    private void applyFestivalConfigFromRemoteConfig(FirebaseRemoteConfig remoteConfig) {
        if (remoteConfig == null) return;
        String festivalJson = remoteConfig.getString(REMOTE_CONFIG_FESTIVAL_KEY);
        String resolvedFestivalJson;
        if (isValidJson(festivalJson)) {
            resolvedFestivalJson = festivalJson;
            prefs.edit().putString(PREF_CACHED_FESTIVAL_JSON, resolvedFestivalJson).apply();
        } else {
            String existingCached = prefs.getString(PREF_CACHED_FESTIVAL_JSON, "");
            resolvedFestivalJson = isValidJson(existingCached)
                    ? existingCached
                    : Task_FestivalIconManager.DEFAULT_CONFIG_JSON;
        }
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder.log("REMOTE_CONFIG",
                "Festival config resolved (fromRC=" + isValidJson(festivalJson) + "): " + resolvedFestivalJson);
        Task_FestivalIconManager.applyConfig(context, resolvedFestivalJson);
    }

public synchronized void parseAndApplyJson(String jsonStr) {
        parseAndApplyJson(jsonStr, "REMOTE_CONFIG");
    }

    public synchronized void parseAndApplyJson(String jsonStr, String source) {
        if (jsonStr == null || jsonStr.trim().isEmpty()) return;
        try {
            JSONObject root = new JSONObject(jsonStr);

            // Handle legacy Ads_data wrapper seamlessly if present
            if (root.has("Ads_data")) {
                JSONObject inner = root.optJSONObject("Ads_data");
                if (inner != null) {
                    root = inner;
                }
            }

            // 1. Global Toggles (supports both snake_case and PascalCase from legacy Realtime DB)
            if (root.has("ads_enabled")) adsEnabled = root.optBoolean("ads_enabled", true);
            else if (root.has("Ads_enabled")) adsEnabled = root.optBoolean("Ads_enabled", true);

            if (root.has("ad_click_enabled")) adClickEnabled = root.optBoolean("ad_click_enabled", true);
            else if (root.has("Ad_click_enabled")) adClickEnabled = root.optBoolean("Ad_click_enabled", true);

            if (root.has("interstitial_click_count")) interstitialClickCount = root.optInt("interstitial_click_count", 3);
            if (root.has("interstitial_hourly_limit")) {
                interstitialHourlyLimit = root.optInt("interstitial_hourly_limit", 0);
            } else if (root.has("InterstitialHourlyLimit")) {
                interstitialHourlyLimit = root.optInt("InterstitialHourlyLimit", 0);
            }
            if (root.has("interstitial_daily_limit")) {
                interstitialDailyLimit = root.optInt("interstitial_daily_limit", 0);
            } else if (root.has("InterstitialDailyLimit")) {
                interstitialDailyLimit = root.optInt("InterstitialDailyLimit", 0);
            }
            if (root.has("interstitial_limits")) {
                org.json.JSONObject lim = root.optJSONObject("interstitial_limits");
                if (lim != null) {
                    if (lim.has("hourly_limit")) interstitialHourlyLimit = lim.optInt("hourly_limit", interstitialHourlyLimit);
                    if (lim.has("daily_limit")) interstitialDailyLimit = lim.optInt("daily_limit", interstitialDailyLimit);
                }
            }
            else if (root.has("InerstialClickCount")) interstitialClickCount = root.optInt("InerstialClickCount", 3);
            else if (root.has("InterstitialClickCount")) interstitialClickCount = root.optInt("InterstitialClickCount", 3);



            if (root.has("banner_ad_show")) bannerAdShow = root.optBoolean("banner_ad_show", true);
            else if (root.has("BannerAdShow")) bannerAdShow = (root.optInt("BannerAdShow", 1) == 1);

            if (root.has("native_ad_show")) nativeAdShow = root.optBoolean("native_ad_show", true);
            else if (root.has("NativeAdShow")) nativeAdShow = (root.optInt("NativeAdShow", 1) == 1);

            if (root.has("app_open_ad_show")) appOpenAdShow = root.optBoolean("app_open_ad_show", true);
            else if (root.has("AppOpenAdShow")) appOpenAdShow = (root.optInt("AppOpenAdShow", 1) == 1);

            if (root.has("reward_ad_show")) rewardAdShow = root.optBoolean("reward_ad_show", true);
            else if (root.has("RewardAdShow")) rewardAdShow = (root.optInt("RewardAdShow", 1) == 1);

            if (root.has("adblock_detection_enabled")) {
                adBlockDetectionEnabled = root.optBoolean("adblock_detection_enabled", root.optInt("adblock_detection_enabled", 1) == 1);
            } else if (root.has("AdBlockDetectionEnabled")) {
                adBlockDetectionEnabled = root.optBoolean("AdBlockDetectionEnabled", root.optInt("AdBlockDetectionEnabled", 1) == 1);
            } else if (root.has("adblock_enabled")) {
                adBlockDetectionEnabled = root.optBoolean("adblock_enabled", root.optInt("adblock_enabled", 1) == 1);
            } else if (root.has("ad_block_dialog")) {
                adBlockDetectionEnabled = root.optBoolean("ad_block_dialog", root.optInt("ad_block_dialog", 1) == 1);
            }

            if (root.has("banner_gate_enabled")) {
                bannerGateEnabled = root.optBoolean("banner_gate_enabled", root.optInt("banner_gate_enabled", 1) == 1);
            } else if (root.has("BannerGateEnabled")) {
                bannerGateEnabled = root.optBoolean("BannerGateEnabled", root.optInt("BannerGateEnabled", 1) == 1);
            }

            if (root.has("banner_gate_timeout_seconds")) {
                bannerGateTimeoutSeconds = root.optInt("banner_gate_timeout_seconds", 3);
            } else if (root.has("BannerGateTimeoutSeconds")) {
                bannerGateTimeoutSeconds = root.optInt("BannerGateTimeoutSeconds", 3);
            }

            if (root.has("native_ad_loader_enabled")) {
                nativeAdLoaderEnabled = root.optBoolean("native_ad_loader_enabled", root.optInt("native_ad_loader_enabled", 1) == 1);
            } else if (root.has("NativeAdLoaderEnabled")) {
                nativeAdLoaderEnabled = root.optBoolean("NativeAdLoaderEnabled", root.optInt("NativeAdLoaderEnabled", 1) == 1);
            }

            if (root.has("native_ad_loader_seconds")) {
                nativeAdLoaderSeconds = root.optInt("native_ad_loader_seconds", 2);
            } else if (root.has("NativeAdLoaderSeconds")) {
                nativeAdLoaderSeconds = root.optInt("NativeAdLoaderSeconds", 2);
            }

            if (root.has("rate_dialog_enabled")) {
                rateDialogEnabled = root.optBoolean("rate_dialog_enabled", true);
            } else if (root.has("rating_dialog_enabled")) {
                rateDialogEnabled = root.optBoolean("rating_dialog_enabled", true);
            } else if (root.has("review_box_enabled")) {
                rateDialogEnabled = root.optBoolean("review_box_enabled", true);
            }

            if (root.has("rate_dialog_exam_trigger")) {
                rateDialogExamTrigger = root.optInt("rate_dialog_exam_trigger", 3);
                rateDialogMinVisitCount = rateDialogExamTrigger;
            } else if (root.has("review_box_exam_count")) {
                rateDialogExamTrigger = root.optInt("review_box_exam_count", 3);
                rateDialogMinVisitCount = rateDialogExamTrigger;
            }

            if (root.has("rate_dialog_min_visit_count")) {
                rateDialogMinVisitCount = root.optInt("rate_dialog_min_visit_count", 3);
            } else if (root.has("rate_dialog_min_app_open")) {
                rateDialogMinVisitCount = root.optInt("rate_dialog_min_app_open", 3);
            }

            if (root.has("splash_screen_ads_manage")) splashScreenAdsManage = root.optInt("splash_screen_ads_manage", 0);
            else if (root.has("SplashScreenAdsManage")) splashScreenAdsManage = root.optInt("SplashScreenAdsManage", 0);

            if (root.has("splash_duration_seconds")) splashDurationSeconds = root.optInt("splash_duration_seconds", 3);
            else if (root.has("splash_time")) splashDurationSeconds = root.optInt("splash_time", 3);

            if (root.has("splash_timeout_seconds")) splashTimeoutSeconds = root.optInt("splash_timeout_seconds", 5);
            else if (root.has("SplashTimeoutSeconds")) splashTimeoutSeconds = root.optInt("SplashTimeoutSeconds", 5);

            if (root.has("foreground_app_open")) {
                JSONObject fObj = root.optJSONObject("foreground_app_open");
                if (fObj != null) {
                    foregroundAppOpenConfig.enabled = fObj.optBoolean("enabled", true);
                    foregroundAppOpenConfig.adId = fObj.optString("app_open_ad", "").trim();
                    foregroundAppOpenConfig.cooldownSeconds = fObj.optInt("cooldown_seconds", 5);
                    foregroundAppOpenConfig.suppressOnAdClick = fObj.optBoolean("suppress_on_ad_click", false);
                    foregroundAppOpenConfig.suppressOnIntent = fObj.optBoolean("suppress_on_intent", false);

                    foregroundAppOpenAd = foregroundAppOpenConfig.enabled ? 1 : 0;
                    if (!foregroundAppOpenConfig.adId.isEmpty()) {
                        adUnitIds.put("app_open_ad", foregroundAppOpenConfig.adId);
                    }
                }
            } else if (root.has("foreground_app_open_ad")) {
                foregroundAppOpenAd = root.optInt("foreground_app_open_ad", 1);
                foregroundAppOpenConfig.enabled = (foregroundAppOpenAd == 1);
            } else if (root.has("ForegroundAppOpenAd")) {
                foregroundAppOpenAd = root.optInt("ForegroundAppOpenAd", 1);
                foregroundAppOpenConfig.enabled = (foregroundAppOpenAd == 1);
            }

            if (root.has("app_open_fallback_interstitial")) appOpenFallbackInterstitial = root.optInt("app_open_fallback_interstitial", 0);
            else if (root.has("AppOpenFallbackInterstitial")) appOpenFallbackInterstitial = root.optInt("AppOpenFallbackInterstitial", 0);

            // 2. Ad Unit IDs (supports both nested ad_units object and flat root IDs)
            adUnitIds.clear();
            if (root.has("ad_units")) {
                JSONObject units = root.getJSONObject("ad_units");
                Iterator<String> keys = units.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    String val = units.optString(k, "");
                    adUnitIds.put(k, val);
                    if ("app_open_ad".equals(k)) {
                        foregroundAppOpenConfig.adId = val;
                    }
                }
            }

            String[] flatUnitKeys = new String[]{
                    "interstitial_ad", "app_open_ad",
                    "GoogleBannerAd", "GoogleInterstitialAd", "GoogleNativeAd",
                    "GoogleAppopenAd", "GoogleRewardedAd", "GoogleInterstialRewardAd",
                    "CollapsibleBannerID", "FbBannerAd", "FbInterstitialAd", "FbNativeAd",
                    "AdxBannerUnitID", "AdxInterstialUnitID", "AdxNativeUnitID",
                    "AdxRewardVideoUnitID", "AdxAppOpenID"
            };
            for (String uk : flatUnitKeys) {
                if (root.has(uk)) {
                    String val = root.optString(uk, "");
                    if (!val.trim().isEmpty()) {
                        adUnitIds.put(uk, val.trim());
                        if ("app_open_ad".equals(uk)) {
                            foregroundAppOpenConfig.adId = val.trim();
                        }
                    }
                }
            }

            Log.d("FIREBASE_ADS", "=================================================");
            Log.d("FIREBASE_ADS", "🔑 [REMOTE_CONFIG_KEYS] JSON Ad Keys verification:");
            Log.d("FIREBASE_ADS", "👉 'interstitial_ad' ID = " + adUnitIds.get("interstitial_ad"));
            Log.d("FIREBASE_ADS", "👉 'app_open_ad' ID     = " + adUnitIds.get("app_open_ad"));
            Log.d("FIREBASE_ADS", "👉 Foreground App Open ID = " + foregroundAppOpenConfig.adId);
            Log.d("FIREBASE_ADS", "=================================================");

            // 3. App Update (supports both nested app_update and flat fields)
            if (root.has("app_update")) {
                JSONObject update = root.getJSONObject("app_update");
                updateAvailable = update.optInt("UpdateAvailable", 0);
                updateVersionCode = update.optInt("UpdateVersionCode", BuildConfig.VERSION_CODE);
                updateVersionName = update.optString("UpdateVersionName", BuildConfig.VERSION_NAME);
                forceUpdate = update.optInt("ForceUpdate", 0);
                updateMessage = update.optString("UpdateMessage", "");
            } else {
                if (root.has("UpdateAvailable")) updateAvailable = root.optInt("UpdateAvailable", 0);
                if (root.has("UpdateVersionCode")) updateVersionCode = root.optInt("UpdateVersionCode", BuildConfig.VERSION_CODE);
                if (root.has("UpdateVersionName")) updateVersionName = root.optString("UpdateVersionName", BuildConfig.VERSION_NAME);
                if (root.has("ForceUpdate")) forceUpdate = root.optInt("ForceUpdate", 0);
                if (root.has("UpdateMessage")) updateMessage = root.optString("UpdateMessage", "");
            }

            // 4. Screen-by-Screen configurations
            if (root.has("screens")) {
                JSONObject screens = root.getJSONObject("screens");
                Iterator<String> screenKeys = screens.keys();
                screenConfigs.clear();
                while (screenKeys.hasNext()) {
                    String screenName = screenKeys.next();
                    JSONObject sObj = screens.optJSONObject(screenName);
                    if (sObj != null) {
                        boolean banner = sObj.optBoolean("banner_ad", true);
                        boolean nativeAd = sObj.optBoolean("native_ad", true);
                        boolean interstitial = sObj.optBoolean("interstitial_ad", true);
                        int clickCount = sObj.optInt("interstitial_click_count", 0);
                        boolean collapsible = sObj.optBoolean("collapsible_banner", false) || sObj.optBoolean("collapsible", false) || "collapsible".equalsIgnoreCase(sObj.optString("banner_type", ""));
                        ScreenAdConfig config = new ScreenAdConfig(banner, nativeAd, interstitial, clickCount, collapsible);
                        screenConfigs.put(normalizeKey(screenName), config);
                    }
                }
            }

            // Also accept screen configs declared directly at root level
            Iterator<String> rootScreenIter = root.keys();
            while (rootScreenIter.hasNext()) {
                String rk = rootScreenIter.next();
                if (rk.toLowerCase().contains("activity") || rk.toLowerCase().startsWith("onboarding") || rk.toLowerCase().contains("quiz") || rk.toLowerCase().contains("hub")) {
                    JSONObject sObj = root.optJSONObject(rk);
                    if (sObj != null && (sObj.has("banner_ad") || sObj.has("native_ad") || sObj.has("interstitial_ad") || sObj.has("interstitial_click_count"))) {
                        boolean banner = sObj.optBoolean("banner_ad", true);
                        boolean nativeAd = sObj.optBoolean("native_ad", true);
                        boolean interstitial = sObj.optBoolean("interstitial_ad", true);
                        int clickCount = sObj.optInt("interstitial_click_count", 0);
                        boolean collapsible = sObj.optBoolean("collapsible_banner", false) || sObj.optBoolean("collapsible", false) || "collapsible".equalsIgnoreCase(sObj.optString("banner_type", ""));
                        ScreenAdConfig config = new ScreenAdConfig(banner, nativeAd, interstitial, clickCount, collapsible);
                        screenConfigs.put(normalizeKey(rk), config);
                    }
                }
            }

            // 5. Module-by-Module Reward Ad configurations
            if (root.has("reward_modules")) {
                JSONObject rObj = root.optJSONObject("reward_modules");
                if (rObj != null) {
                    rewardModules.clear();
                    Iterator<String> rKeys = rObj.keys();
                    while (rKeys.hasNext()) {
                        String rk = rKeys.next();
                        rewardModules.put(normalizeKey(rk), rObj.optBoolean(rk, true));
                    }
                }
            }

            // 6. Additional legacy & Quiz/Exam controls synced directly to Task_PreferenceClass
            Task_PreferenceClass pref = new Task_PreferenceClass(context);
            if (root.has("StartScreen_AD")) pref.setInt("StartScreen_AD", root.optInt("StartScreen_AD", 2));
            else if (root.has("start_screen_ad")) pref.setInt("StartScreen_AD", root.optInt("start_screen_ad", 2));

            if (root.has("StartScreen_NativeLayout")) pref.setDataType("StartScreen_NativeLayout", root.optString("StartScreen_NativeLayout", "compact"));
            else if (root.has("start_screen_native_layout")) pref.setDataType("StartScreen_NativeLayout", root.optString("start_screen_native_layout", "compact"));

            if (root.has("QuizScreen_AD")) pref.setInt("QuizScreen_AD", root.optInt("QuizScreen_AD", 0));
            else if (root.has("quiz_screen_ad")) pref.setInt("QuizScreen_AD", root.optInt("quiz_screen_ad", 0));
            else pref.setInt("QuizScreen_AD", 0);

            if (root.has("quiz_banner_type")) pref.setDataType("quiz_banner_type", root.optString("quiz_banner_type", ""));
            else if (root.has("QuizBannerType")) pref.setDataType("quiz_banner_type", root.optString("QuizBannerType", ""));
            else pref.setDataType("quiz_banner_type", "");

            if (root.has("MainScreenAd")) pref.setInt("MainScreenAd", root.optInt("MainScreenAd", 1));
            else if (root.has("main_screen_ad")) pref.setInt("MainScreenAd", root.optInt("main_screen_ad", 1));

            int fallbackInterval = 4;
            if (root.has("NativeAdIntervalCount")) {
                fallbackInterval = root.optInt("NativeAdIntervalCount", 4);
                pref.setInt("NativeAdIntervalCount", fallbackInterval);
                pref.setAdsStatus("NativeAdIntervalCount", fallbackInterval);
                pref.setInt("QuestionsNativeInterval", fallbackInterval);
                pref.setInt("SymbolsNativeInterval", fallbackInterval);
                pref.setInt("FuelNativeInterval", fallbackInterval);
            } else if (root.has("native_ad_interval_count")) {
                fallbackInterval = root.optInt("native_ad_interval_count", 4);
                pref.setInt("NativeAdIntervalCount", fallbackInterval);
                pref.setAdsStatus("NativeAdIntervalCount", fallbackInterval);
                pref.setInt("QuestionsNativeInterval", fallbackInterval);
                pref.setInt("SymbolsNativeInterval", fallbackInterval);
                pref.setInt("FuelNativeInterval", fallbackInterval);
            }

            if (root.has("questions_native_interval")) pref.setInt("QuestionsNativeInterval", root.optInt("questions_native_interval", fallbackInterval));
            if (root.has("symbols_native_interval")) pref.setInt("SymbolsNativeInterval", root.optInt("symbols_native_interval", fallbackInterval));
            if (root.has("fuel_native_interval")) pref.setInt("FuelNativeInterval", root.optInt("fuel_native_interval", fallbackInterval));

                        // Preparation Hub Native Ad Remote Config controls
            if (root.has("preparation_hub_native_layout")) {
                pref.setDataType("PreparationHubNativeLayout", root.optString("preparation_hub_native_layout", "standard"));
            } else if (root.has("PreparationHubNativeLayout")) {
                pref.setDataType("PreparationHubNativeLayout", root.optString("PreparationHubNativeLayout", "standard"));
            }

            if (root.has("preparation_hub_native_ad")) {
                pref.setInt("PreparationHubNativeAdShow", root.optBoolean("preparation_hub_native_ad", true) ? 1 : 0);
            } else if (root.has("PreparationHubNativeAdShow")) {
                pref.setInt("PreparationHubNativeAdShow", root.optInt("PreparationHubNativeAdShow", 1));
            }

            // Practice Quiz Remote Config controls
            if (root.has("practice_native_ad_enabled")) {
                pref.setInt("PracticeNativeAdShow", root.optBoolean("practice_native_ad_enabled", true) ? 1 : 0);
            } else if (root.has("PracticeNativeAdShow")) {
                pref.setInt("PracticeNativeAdShow", root.optInt("PracticeNativeAdShow", 1));
            }

            if (root.has("practice_native_ad_interval")) {
                pref.setInt("PracticeNativeAdInterval", root.optInt("practice_native_ad_interval", 4));
            } else if (root.has("PracticeNativeAdInterval")) {
                pref.setInt("PracticeNativeAdInterval", root.optInt("PracticeNativeAdInterval", 4));
            }

            if (root.has("practice_interstitial_enabled")) {
                pref.setInt("PracticeInterstitialAdShow", root.optBoolean("practice_interstitial_enabled", true) ? 1 : 0);
            } else if (root.has("PracticeInterstitialAdShow")) {
                pref.setInt("PracticeInterstitialAdShow", root.optInt("PracticeInterstitialAdShow", 1));
            }

            if (root.has("practice_interstitial_interval")) {
                pref.setInt("PracticeInterstitialInterval", root.optInt("practice_interstitial_interval", 5));
            } else if (root.has("PracticeInterstitialInterval")) {
                pref.setInt("PracticeInterstitialInterval", root.optInt("PracticeInterstitialInterval", 5));
            }

            if (root.has("practice_native_layout")) {
                pref.setDataType("PracticeNativeLayout", root.optString("practice_native_layout", "compact"));
            } else if (root.has("PracticeNativeLayout")) {
                pref.setDataType("PracticeNativeLayout", root.optString("PracticeNativeLayout", "compact"));
            }

            if (root.has("practice_native_height")) {
                pref.setInt("PracticeNativeHeight", root.optInt("practice_native_height", 0));
            } else if (root.has("PracticeNativeHeight")) {
                pref.setInt("PracticeNativeHeight", root.optInt("PracticeNativeHeight", 0));
            }

            if (root.has("FreeQuestionsCount")) pref.setInt("FreeQuestionsCount", root.optInt("FreeQuestionsCount", 10));
            else if (root.has("free_questions_count")) pref.setInt("FreeQuestionsCount", root.optInt("free_questions_count", 10));

            if (root.has("FreeSignsCount")) pref.setInt("FreeSignsCount", root.optInt("FreeSignsCount", 8));
            else if (root.has("free_signs_count")) pref.setInt("FreeSignsCount", root.optInt("free_signs_count", 8));

            if (root.has("ForceExamStartAd")) pref.setInt("ForceExamStartAd", root.optInt("ForceExamStartAd", 1));
            else if (root.has("force_exam_start_ad")) pref.setInt("ForceExamStartAd", root.optInt("force_exam_start_ad", 1));

            if (root.has("RetryQuizRewardAd")) {
                Object v = root.opt("RetryQuizRewardAd");
                int iv = (v instanceof Boolean) ? ((Boolean) v ? 1 : 0) : root.optInt("RetryQuizRewardAd", 0);
                pref.setInt("RetryQuizRewardAd", iv);
            } else if (root.has("retry_quiz_reward_ad")) {
                Object v = root.opt("retry_quiz_reward_ad");
                int iv = (v instanceof Boolean) ? ((Boolean) v ? 1 : 0) : root.optInt("retry_quiz_reward_ad", 0);
                pref.setInt("RetryQuizRewardAd", iv);
            }

            if (root.has("RetryExamRewardAd")) pref.setInt("RetryExamRewardAd", root.optInt("RetryExamRewardAd", 1));
            else if (root.has("retry_exam_reward_ad")) pref.setInt("RetryExamRewardAd", root.optInt("retry_exam_reward_ad", 1));

            if (root.has("ViewAnswersRewardAd")) pref.setInt("ViewAnswersRewardAd", root.optInt("ViewAnswersRewardAd", 1));
            else if (root.has("view_answers_reward_ad")) pref.setInt("ViewAnswersRewardAd", root.optInt("view_answers_reward_ad", 1));

            if (root.has("RewardUnlockEnabled")) pref.setInt("RewardUnlockEnabled", root.optInt("RewardUnlockEnabled", 1));
            else if (root.has("reward_unlock_enabled")) pref.setInt("RewardUnlockEnabled", root.optBoolean("reward_unlock_enabled", true) ? 1 : 0);

            // Exam Gate Mode: "pass_24h" (upfront video for 24h unlimited pass) vs "daily_limit" (1 free per 24h, ad on repeat) vs "free"
            if (root.has("exam_gate_mode")) {
                examGateMode = root.optString("exam_gate_mode", "daily_limit");
                pref.setDataType("exam_gate_mode", examGateMode);
            } else if (root.has("ExamGateMode")) {
                examGateMode = root.optString("ExamGateMode", "daily_limit");
                pref.setDataType("exam_gate_mode", examGateMode);
            } else {
                examGateMode = pref.getDataType("exam_gate_mode", "daily_limit");
            }

            // Sync with Task_PreferenceClass for legacy callers
            syncWithPreferences();

            if (prefs != null) {
                prefs.edit().putString(PREF_CACHED_JSON, jsonStr).apply();
            }

            // Clean single-line status log for developers
            Log.d(TAG, "✅ [REMOTE_CONFIG] Config applied (" + source + "): ads=" + adsEnabled +
                    ", splashManage=" + splashScreenAdsManage +
                    ", fallback=" + appOpenFallbackInterstitial +
                    ", timeout=" + splashTimeoutSeconds + "s" +
                    ", bannerGate=" + bannerGateEnabled + " (" + bannerGateTimeoutSeconds + "s)" + ", version=" + updateVersionName + " (code " + updateVersionCode + ")");
        } catch (Exception e) {
            Log.e(TAG, "❌ [REMOTE_CONFIG] Error parsing JSON: " + e.getMessage(), e);
        }
    }

    private void syncWithPreferences() {
        try {
            Task_PreferenceClass pref = new Task_PreferenceClass(context);
            pref.setInt("BannerAdShow", (adsEnabled && bannerAdShow) ? 1 : 0);
            pref.setInt("banner_gate_enabled", (adsEnabled && bannerAdShow && bannerGateEnabled) ? 1 : 0);
            pref.setInt("banner_gate_timeout_seconds", bannerGateTimeoutSeconds);
            pref.setInt("NativeAdShow", (adsEnabled && nativeAdShow) ? 1 : 0);
            pref.setBoolean("NativeAdLoaderEnabled", nativeAdLoaderEnabled);
            pref.setInt("NativeAdLoaderSeconds", nativeAdLoaderSeconds);
            Task_AppOpenManager.AppOpenAdShow = (adsEnabled && appOpenAdShow) ? 1 : 0;
            pref.setInt("InerstialClickCount", (adsEnabled && adClickEnabled) ? interstitialClickCount : 0);
            pref.setInt("splashscreen", splashScreenAdsManage);
            pref.setInt("ForegroundAppOpenAd", foregroundAppOpenAd);
            pref.setInt("AppOpenFallbackInterstitial", appOpenFallbackInterstitial);

            pref.setInt("UpdateAvailable", updateAvailable);
            pref.setInt("UpdateVersionCode", updateVersionCode);
            pref.setDataType("UpdateVersionName", updateVersionName);
            pref.setInt("ForceUpdate", forceUpdate);
            pref.setDataType("UpdateMessage", updateMessage);

            // Overwrite specific keys so removed keys in Remote Config do not linger in SharedPreferences
            pref.setDataType("interstitial_ad", adUnitIds.containsKey("interstitial_ad") ? adUnitIds.get("interstitial_ad") : "");
            pref.setDataType("app_open_ad", adUnitIds.containsKey("app_open_ad") ? adUnitIds.get("app_open_ad") : "");

            for (Map.Entry<String, String> entry : adUnitIds.entrySet()) {
                if (entry.getValue() != null && !entry.getValue().trim().isEmpty()) {
                    pref.setDataType(entry.getKey(), entry.getValue().trim());
                }
            }
        } catch (Exception ignored) {}
    }

    // =========================================================================
    // SCREEN-BY-SCREEN RESOLUTION LOGIC
    // =========================================================================

    public static String normalizeKey(String screenName) {
        if (screenName == null) return "";
        String s = screenName.trim().toLowerCase();
        if (s.startsWith("search_")) {
            s = s.substring(7);
        }
        if (s.startsWith("high_intent_")) {
            s = s.substring(12);
        }
        if (s.startsWith("task_")) {
            s = s.substring(5);
        }
        if (s.equals("vehicledetailsactivity") || s.equals("vehicledetailactivity")
                || s.equals("vehiclesdetailsactivity") || s.equals("vehiclesdetailactivity")) {
            s = "vehicledetailsactivity";
        }
        return s;
    }

    public static String getScreenName(Context ctx) {
        if (ctx == null) return "";
        String name = ctx.getClass().getSimpleName();
        return normalizeKey(name);
    }

    private ScreenAdConfig getScreenConfigInternal(String screenName) {
        if (screenName == null || screenName.trim().isEmpty()) return null;
        String normalized = normalizeKey(screenName);
        ScreenAdConfig cfg = screenConfigs.get(normalized);
        if (cfg == null && normalized.startsWith("onboarding")) {
            cfg = screenConfigs.get("onboardingactivity");
        }
        return cfg;
    }

    /**
     * Check if Banner Ad is enabled for a specific Activity/screen.
     */
    public boolean isBannerAdEnabled(Activity activity) {
        if (activity == null) return isBannerAdGloballyEnabled();
        return isBannerAdEnabled(activity.getClass().getSimpleName());
    }

    public boolean isBannerAdEnabled(String screenName) {
        if (!adsEnabled || !bannerAdShow) return false;
        ScreenAdConfig screen = getScreenConfigInternal(screenName);
        return screen == null || screen.bannerAd;
    }

    /**
     * Check if Collapsible Banner is requested for a specific Activity/screen.
     * Supports both screen-level ("collapsible_banner": true) and top-level QuizScreen_AD/quiz_banner_type.
     */
    public boolean isCollapsibleBannerEnabled(Activity activity) {
        if (activity == null) return false;
        return isCollapsibleBannerEnabled(activity.getClass().getSimpleName());
    }

    public boolean isCollapsibleBannerEnabled(String screenName) {
        if (!adsEnabled || !bannerAdShow) return false;
        String normalized = normalizeKey(screenName);

        // Special handling for QuizActivity: check top-level overrides first
        if (normalized.contains("quiz")) {
            Task_PreferenceClass pref = new Task_PreferenceClass(context);
            int quizScreenAd = pref.getInt("QuizScreen_AD", 0);
            if (quizScreenAd == 1) return true;  // 1 = Collapsible Banner
            if (quizScreenAd == 2) return false; // 2 = Standard Banner
            String bType = pref.getDataType("quiz_banner_type", "");
            if ("collapsible".equalsIgnoreCase(bType)) return true;
            if ("standard".equalsIgnoreCase(bType) || "banner".equalsIgnoreCase(bType)) return false;
        }

        ScreenAdConfig screen = getScreenConfigInternal(screenName);
        if (screen != null && screen.collapsibleBanner) {
            return true;
        }
        return false;
    }

    /**
     * Check if Native Ad is enabled for a specific Activity/screen.
     */
    public boolean isNativeAdEnabled(Activity activity) {
        if (activity == null) return isNativeAdGloballyEnabled();
        return isNativeAdEnabled(activity.getClass().getSimpleName());
    }

    public boolean isNativeAdEnabled(Context context) {
        if (context instanceof Activity) {
            return isNativeAdEnabled((Activity) context);
        }
        return isNativeAdGloballyEnabled();
    }

    public boolean isNativeAdEnabled(String screenName) {
        if (!adsEnabled || !nativeAdShow) return false;
        ScreenAdConfig screen = getScreenConfigInternal(screenName);
        return screen == null || screen.nativeAd;
    }

    /**
     * Check if Interstitial Ad (clicks) is enabled for a specific Activity/screen.
     */
    public boolean isInterstitialAdEnabled(Activity activity) {
        if (activity == null) return isAdClickGloballyEnabled();
        return isInterstitialAdEnabled(activity.getClass().getSimpleName());
    }

    public boolean isInterstitialAdEnabled(String screenName) {
        if (!adsEnabled || !adClickEnabled) return false;
        ScreenAdConfig screen = getScreenConfigInternal(screenName);
        return screen == null || screen.interstitialAd;
    }

    /**
     * Get Interstitial Click Count (+ -) for a specific Activity/screen.
     * Returns screen-specific click count if configured > 0, otherwise global count.
     */
    public int getInterstitialClickCount(Activity activity) {
        if (activity == null) return getGlobalInterstitialClickCount();
        return getInterstitialClickCount(activity.getClass().getSimpleName());
    }

    public int getInterstitialClickCount(String screenName) {
        if (!adsEnabled || !adClickEnabled) return 0;
        ScreenAdConfig screen = getScreenConfigInternal(screenName);
        if (screen != null && screen.interstitialClickCount > 0) {
            return screen.interstitialClickCount;
        }
        return Math.max(1, interstitialClickCount);
    }

    // =========================================================================
    // GLOBAL GETTERS
    // =========================================================================

    public boolean isAdsGloballyEnabled() {
        return adsEnabled;
    }

    public boolean isAdClickGloballyEnabled() {
        return adsEnabled && adClickEnabled;
    }

    public boolean isInterstitialAdGloballyEnabled() {
        return isAdClickGloballyEnabled();
    }

    public int getInterstitialHourlyLimit() {
        return Math.max(0, interstitialHourlyLimit);
    }

    public int getInterstitialDailyLimit() {
        return Math.max(0, interstitialDailyLimit);
    }

    public int getGlobalInterstitialClickCount() {
        return (adsEnabled && adClickEnabled) ? Math.max(1, interstitialClickCount) : 0;
    }

    public boolean isBannerGateEnabled() {
        return adsEnabled && bannerAdShow && bannerGateEnabled;
    }

    public int getBannerGateTimeoutSeconds() {
        return Math.max(1, Math.min(bannerGateTimeoutSeconds, 5));
    }

    public boolean isBannerAdGloballyEnabled() {
        return adsEnabled && bannerAdShow;
    }

    public boolean isNativeAdGloballyEnabled() {
        return adsEnabled && nativeAdShow;
    }

    public ForegroundAppOpenConfig getForegroundAppOpenConfig() {
        if (foregroundAppOpenConfig == null) {
            foregroundAppOpenConfig = new ForegroundAppOpenConfig();
        }
        return foregroundAppOpenConfig;
    }

    public boolean isAppOpenAdGloballyEnabled() {
        return adsEnabled && appOpenAdShow;
    }

    public boolean isRewardAdGloballyEnabled() {
        return adsEnabled && rewardAdShow;
    }

    /**
     * Check if a specific module requires Rewarded Video Ad unlock gate.
     * Returns true if locked behind Rewarded Ad, false if unlocked directly.
     */
    public boolean isRewardModuleEnabled(String moduleKey) {
        if (!adsEnabled || !rewardAdShow) return false;
        if (moduleKey == null || moduleKey.trim().isEmpty()) return true;
        String normalized = normalizeKey(moduleKey);

        // Normalize known aliases for flexible Remote Config JSON authoring
        if (normalized.contains("signs") || normalized.contains("symbol")) normalized = "traffic_signs";
        else if (normalized.contains("loan") || normalized.contains("emi")) normalized = "loan_emi";
        else if (normalized.contains("mileage")) normalized = "mileage_calculator";
        else if (normalized.contains("resale")) normalized = "resale_estimator";
        else if (normalized.contains("form")) normalized = "forms_hub";
        else if (normalized.contains("expiry") || normalized.contains("vault") || normalized.contains("document")) normalized = "document_vault";
        else if (normalized.contains("retry_exam") || normalized.contains("retake")) normalized = "retry_exam_limit";
        else if (normalized.contains("mock") || normalized.contains("exam")) normalized = "mock_test_limit";
        else if (normalized.contains("answer")) normalized = "view_answers";

        if (rewardModules.containsKey(normalized)) {
            Boolean val = rewardModules.get(normalized);
            return val != null && val;
        }
        return true; // Default to true if not specifically disabled
    }

    public boolean isRetryQuizRewardAdEnabled() {
        if (!adsEnabled || !rewardAdShow) return false;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        int topLevelPref = pref.getInt("RetryQuizRewardAd", 0);
        if (topLevelPref == 0) return false;
        return isRewardModuleEnabled("retry_quiz");
    }

    public boolean isRetryExamRewardAdEnabled() {
        if (!adsEnabled || !rewardAdShow) return false;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        int topLevelPref = pref.getInt("RetryExamRewardAd", 1);
        if (topLevelPref == 0) return false;
        return isRewardModuleEnabled("retry_exam_limit");
    }

    public String getExamGateMode() {
        if (examGateMode != null && !examGateMode.trim().isEmpty()) {
            return examGateMode.toLowerCase().trim();
        }
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        String mode = pref.getDataType("exam_gate_mode", "daily_limit");
        if (mode == null || mode.trim().isEmpty()) mode = "daily_limit";
        return mode.toLowerCase().trim();
    }

    public boolean isPass24hMode() {
        String mode = getExamGateMode();
        return "pass_24h".equalsIgnoreCase(mode) || "24h_pass".equalsIgnoreCase(mode) || "pass24h".equalsIgnoreCase(mode);
    }

    public boolean isAdBlockDetectionEnabled() {
        return adBlockDetectionEnabled;
    }

    public String getAdUnitId(String key) {
        if (key == null) return "";
        String val = adUnitIds.get(key);
        if (val != null && !val.trim().isEmpty()) {
            return val.trim();
        }
        return "";
    }

    public int getUpdateAvailable() { return updateAvailable; }
    public int getUpdateVersionCode() { return updateVersionCode; }
    public String getUpdateVersionName() { return updateVersionName; }
    public int getForceUpdate() { return forceUpdate; }
    public String getUpdateMessage() { return updateMessage; }
    public int getSplashScreenAdsManage() { return splashScreenAdsManage; }
    public int getSplashDurationSeconds() { return splashDurationSeconds; }
    public long getSplashDurationMs() { return Math.max(2000L, splashDurationSeconds * 1000L); }
    public int getSplashTimeoutSeconds() { return splashTimeoutSeconds; }
    public long getSplashTimeoutMs() { return Math.max(1500L, splashTimeoutSeconds * 1000L); }
    public int getAppOpenFallbackInterstitial() { return appOpenFallbackInterstitial; }
    public boolean isAppOpenFallbackInterstitialEnabled() { return appOpenFallbackInterstitial == 1; }

    // =========================================================================
    // DEFAULT CONFIGURATION JSON
    // =========================================================================

    public static String getDefaultJson() {
        return "{\n" +
                "  \"ads_enabled\": true,\n" +
                "  \"ad_click_enabled\": true,\n" +
                "  \"interstitial_click_count\": 5,\n" +
                "  \"banner_ad_show\": true,\n" +
                "  \"banner_gate_enabled\": true,\n" +
                "  \"banner_gate_timeout_seconds\": 3,\n" +
                "  \"native_ad_show\": true,\n" +
            "  \"native_ad_loader_enabled\": true,\n" +
            "  \"native_ad_loader_seconds\": 2,\n" +
            "  \"rate_dialog_enabled\": true,\n" +
            "  \"rate_dialog_exam_trigger\": 3,\n" +
            "  \"rate_dialog_min_visit_count\": 3,\n" +
                "  \"app_open_ad_show\": true,\n" +
                "  \"reward_ad_show\": true,\n" +
                "  \"splash_screen_ads_manage\": 0,\n" +
                "  \"splash_duration_seconds\": 3,\n" +
                "  \"splash_timeout_seconds\": 5,\n" +
                "  \"foreground_app_open_ad\": 1,\n" +
                "  \"foreground_app_open\": {\n" +
                "    \"enabled\": true,\n" +
                "    \"app_open_ad\": \"ca-app-pub-7915560734124811/1331997532\",\n" +
                "    \"cooldown_seconds\": 1,\n" +
                "    \"suppress_on_ad_click\": false,\n" +
                "    \"suppress_on_intent\": false\n" +
                "  },\n" +
                "  \"app_open_fallback_interstitial\": 0,\n" +
                "  \"adblock_detection_enabled\": true,\n" +
                "  \"NativeAdIntervalCount\": 4,\n" +
                "  \"questions_native_interval\": 6,\n" +
                "  \"symbols_native_interval\": 6,\n" +
                "  \"fuel_native_interval\": 5,\n" +
                "  \"ad_units\": {\n" +
                "    \"interstitial_ad\": \"ca-app-pub-7915560734124811/2028247514\",\n" +
                "    \"app_open_ad\": \"ca-app-pub-7915560734124811/1331997532\",\n" +
                "    \"GoogleBannerAd\": \"ca-app-pub-7915560734124811/4215475667\",\n" +
                "    \"GoogleInterstitialAd\": \"ca-app-pub-7915560734124811/2028247514\",\n" +
                "    \"GoogleNativeAd\": \"ca-app-pub-7915560734124811/6949450218\",\n" +
                "    \"GoogleAppopenAd\": \"ca-app-pub-7915560734124811/1331997532\",\n" +
                "    \"GoogleRewardedAd\": \"ca-app-pub-7915560734124811/1984179783\",\n" +
                "    \"GoogleInterstialRewardAd\": \"ca-app-pub-3940256099942544/5354046379\",\n" +
                "    \"CollapsibleBannerID\": \"ca-app-pub-3940256099942544/2014213617\",\n" +
                "    \"FbBannerAd\": \"\",\n" +
                "    \"FbInterstitialAd\": \"\",\n" +
                "    \"FbNativeAd\": \"\",\n" +
                "    \"AdxBannerUnitID\": \"ca-app-pub-7915560734124811/4215475667\",\n" +
                "    \"AdxInterstialUnitID\": \"ca-app-pub-7915560734124811/2028247514\",\n" +
                "    \"AdxNativeUnitID\": \"ca-app-pub-7915560734124811/6949450218\",\n" +
                "    \"AdxRewardUnitID\": \"ca-app-pub-7915560734124811/1984179783\",\n" +
                "    \"AdxAppOpenID\": \"ca-app-pub-7915560734124811/1331997532\"\n" +
                "  },\n" +
                "  \"app_update\": {\n" +
                "    \"UpdateAvailable\": 1,\n" +
                "    \"UpdateVersionCode\": 27,\n" +
                "    \"UpdateVersionName\": \"4.5\",\n" +
                "    \"ForceUpdate\": 1,\n" +
                "    \"UpdateMessage\": \"A newer version (v4.5) of RTO Vehicle App is ready with major updates. Please update to continue using the app.\"\n" +
                "  },\n" +
                "  \"RetryQuizRewardAd\": 0,\n" +
                "  \"RetryExamRewardAd\": 1,\n" +
                "  \"exam_gate_mode\": \"daily_limit\",\n" +
                "  \"reward_modules\": {\n" +
                "    \"retry_quiz\": false,\n" +
                "    \"traffic_signs\": true,\n" +
                "    \"loan_emi\": true,\n" +
                "    \"mileage_calculator\": true,\n" +
                "    \"resale_estimator\": true,\n" +
                "    \"forms_hub\": true,\n" +
                "    \"document_vault\": true,\n" +
                "    \"mock_test_limit\": true,\n" +
                "    \"retry_exam_limit\": true,\n" +
                "    \"view_answers\": true\n" +
                "  },\n" +
                "  \"screens\": {\n" +
                "    \"MainActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"SearchVehicleActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"VehicleDetailsActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"ChallanSearchActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"ChallanDetailsActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"DLActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"DLDetailsActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"DLErrorActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"FinanceDetailsActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"InsuranceDetailsActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"SearchResultLoaderActivity\": { \"banner_ad\": true, \"native_ad\": false, \"interstitial_ad\": false, \"interstitial_click_count\": 0 },\n" +
                "    \"SearchVehicleDetailsLoaderActivity\": { \"banner_ad\": true, \"native_ad\": false, \"interstitial_ad\": false, \"interstitial_click_count\": 0 },\n" +
                "    \"SearchVehicleDetailActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"VehiclesDetailActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"EnterInformationActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"ExpiryReminderActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"FuelCityActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"CityActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"CelebrityListActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"TrendPersonVehiclesActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"LoanEmiActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"MileageCalculatorActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"ResaleEstimatorActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"FormsHubActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"DocumentVaultActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"ExamsActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"SelectExamsPrepareActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"PrepareQuestionActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"ExamRulesActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"ExamQuestionActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"ExamScoreActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"QuizActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"Task_PracticeQuizActivity\": { \"banner_ad\": false, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 1 },\n" +
                "    \"practicequizactivity\": { \"banner_ad\": false, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 1 },\n" +
                "    \"ResultActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"ResultCardsActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"SymbolActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"SymbolDetailActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"RulesActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"DetailActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"OficeActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"OfficeDetailsActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"LanguageSelectActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"Task_PreparationHubActivity\": { \"banner_ad\": false, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"OnboardingActivity\": { \"native_ad\": true, \"interstitial_ad\": true },\n" +
                "    \"onboarding_1\": { \"native_ad\": true, \"interstitial_ad\": true },\n" +
                "    \"onboarding_2\": { \"native_ad\": true, \"interstitial_ad\": false },\n" +
                "    \"onboarding_3\": { \"native_ad\": true, \"interstitial_ad\": true },\n" +
                "    \"StartActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": false, \"interstitial_click_count\": 0 },\n" +
                "    \"startactivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": false, \"interstitial_click_count\": 0 },\n" +
                "    \"SettingActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"PrivacyPolicyActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"AnticipationActivity\": { \"banner_ad\": false, \"native_ad\": true, \"interstitial_ad\": false },\n" +
                "    \"anticipationactivity\": { \"banner_ad\": false, \"native_ad\": true, \"interstitial_ad\": false },\n" +
                "    \"NotificationActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"SplashScreenActivity\": { \"banner_ad\": false, \"native_ad\": false, \"interstitial_ad\": false, \"interstitial_click_count\": 0 }\n" +
                "  }\n" +
                "}";
    }

    public boolean isPracticeNativeAdEnabled() {
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        return isNativeAdEnabled("Task_PracticeQuizActivity") && pref.getInt("PracticeNativeAdShow", 1) == 1;
    }

    public int getPracticeNativeAdInterval() {
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        int interval = pref.getInt("PracticeNativeAdInterval", 4);
        return interval > 0 ? interval : 4;
    }

    public boolean isPracticeInterstitialAdEnabled() {
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        return isAdsGloballyEnabled() && isAdClickGloballyEnabled()
                && isInterstitialAdEnabled("Task_PracticeQuizActivity")
                && pref.getInt("PracticeInterstitialAdShow", 1) == 1;
    }

    public int getPracticeInterstitialInterval() {
        int screenClickCount = getInterstitialClickCount("Task_PracticeQuizActivity");
        if (screenClickCount > 0) {
            Log.d("FIREBASE_ADS", "📊 [PRACTICE_QUIZ] Interval resolved from screenConfig: " + screenClickCount);
            return screenClickCount;
        }
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        int interval = pref.getInt("PracticeInterstitialInterval", 0);
        if (interval > 0) {
            Log.d("FIREBASE_ADS", "📊 [PRACTICE_QUIZ] Interval resolved from PracticeInterstitialInterval: " + interval);
            return interval;
        }
        int global = Math.max(1, interstitialClickCount);
        Log.d("FIREBASE_ADS", "📊 [PRACTICE_QUIZ] Interval resolved from global fallback: " + global);
        return global;
    }

    public Task_NativeAdUtil.LayoutType getPreparationHubNativeLayoutType() {
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        String layoutStr = pref.getDataType("PreparationHubNativeLayout", "standard").trim().toLowerCase();
        if ("compact".equals(layoutStr) || "small".equals(layoutStr)) {
            return Task_NativeAdUtil.LayoutType.COMPACT;
        } else if ("medium".equals(layoutStr)) {
            return Task_NativeAdUtil.LayoutType.MEDIUM;
        } else {
            return Task_NativeAdUtil.LayoutType.STANDARD;
        }
    }

    public Task_NativeAdUtil.LayoutType getPracticeNativeLayoutType() {
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        String layoutStr = pref.getDataType("PracticeNativeLayout", "compact").trim().toLowerCase();
        if ("standard".equals(layoutStr) || "large".equals(layoutStr)) {
            return Task_NativeAdUtil.LayoutType.STANDARD;
        } else if ("medium".equals(layoutStr)) {
            return Task_NativeAdUtil.LayoutType.MEDIUM;
        } else {
            return Task_NativeAdUtil.LayoutType.COMPACT;
        }
    }

    public int getPracticeNativeHeightDp() {
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        return pref.getInt("PracticeNativeHeight", 0);
    }

    public static int getNativeAdIntervalCount(Context context) {
        if (context == null) return 6;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        int val = pref.getAdsStatus("NativeAdIntervalCount");
        return val > 0 ? val : 6;
    }

    public static int getQuestionsNativeInterval(Context context) {
        if (context == null) return 6;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        int q = pref.getInt("QuestionsNativeInterval", 0);
        return q > 0 ? q : getNativeAdIntervalCount(context);
    }

    public static int getSymbolsNativeInterval(Context context) {
        if (context == null) return 6;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        int s = pref.getInt("SymbolsNativeInterval", 0);
        return s > 0 ? s : getNativeAdIntervalCount(context);
    }

    public static int getFuelNativeInterval(Context context) {
        if (context == null) return 5;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        int f = pref.getInt("FuelNativeInterval", 0);
        return f > 0 ? f : getNativeAdIntervalCount(context);
    }

    public boolean isNativeAdLoaderEnabled() {
        return nativeAdLoaderEnabled;
    }

    public int getNativeAdLoaderSeconds() {
        return nativeAdLoaderSeconds;
    }

    public long getNativeAdLoaderSpinMs() {
        return Math.max(0, nativeAdLoaderSeconds) * 1000L;
    }

    public static boolean isNativeAdLoaderEnabled(Context context) {
        if (context == null) return true;
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(context);
        return rc.isNativeAdLoaderEnabled();
    }

    public static long getNativeAdLoaderDurationMs(Context context) {
        if (context == null) return 2000L;
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(context);
        return rc.getNativeAdLoaderSpinMs();
    }

    public boolean isRateDialogEnabled() {
        return rateDialogEnabled;
    }

    public int getRateDialogExamTrigger() {
        return rateDialogExamTrigger;
    }

    public static boolean isRateDialogEnabled(Context context) {
        if (context == null) return true;
        return Task_RemoteConfigManager.getInstance(context).isRateDialogEnabled();
    }

    public static int getRateDialogExamTrigger(Context context) {
        if (context == null) return 3;
        return Task_RemoteConfigManager.getInstance(context).getRateDialogExamTrigger();
    }

    public int getRateDialogMinVisitCount() {
        return rateDialogMinVisitCount;
    }

    public static int getRateDialogMinVisitCount(Context context) {
        if (context == null) return 3;
        return Task_RemoteConfigManager.getInstance(context).getRateDialogMinVisitCount();
    }
}