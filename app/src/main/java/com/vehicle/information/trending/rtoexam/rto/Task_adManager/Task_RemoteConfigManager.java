package com.vehicle.information.trending.rtoexam.rto.Task_adManager;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.vehicle.information.trending.rtoexam.rto.BuildConfig;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Central manager for Firebase Realtime Database controlling:
 * 1. Global Ads switch (ads_enabled)
 * 2. Ad click toggle (ad_click_enabled) & Ad click counter interval (+ / -)
 * 3. Screen-by-screen ad configuration via Realtime DB (banner, native, interstitial per screen)
 * 4. Ad Unit IDs and App Update metadata
 *
 * Powered by Firebase Realtime Database for near-instant (0-200ms) sync & offline persistence.
 */
public class Task_RemoteConfigManager {

    private static final String TAG = "RealtimeDbAdManager";
    public static final String DATABASE_NODE = "Ads_data";
    public static final String REMOTE_CONFIG_KEY = "app_ad_config";
    public static final String ALT_REMOTE_CONFIG_KEY = "ads_config";
    private static final String PREF_CACHED_JSON = "cached_remote_config_json";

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
    private boolean adBlockDetectionEnabled = true;

    private int splashScreenAdsManage = 1;
    private int foregroundAppOpenAd = 1;
    private int appOpenFallbackInterstitial = 1;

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

    public static class ScreenAdConfig {
        public boolean bannerAd = true;
        public boolean nativeAd = true;
        public boolean interstitialAd = true;
        public int interstitialClickCount = 0; // 0 means inherit global

        public ScreenAdConfig(boolean banner, boolean nativeAd, boolean interstitial, int clickCount) {
            this.bannerAd = banner;
            this.nativeAd = nativeAd;
            this.interstitialAd = interstitial;
            this.interstitialClickCount = clickCount;
        }
    }

    public interface OnConfigFetchListener {
        void onComplete(boolean success);
    }

    private Task_RemoteConfigManager(Context context) {
        this.context = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        this.prefs = PreferenceManager.getDefaultSharedPreferences(this.context);

        // 1. Load cached config immediately so app is always functional offline (0ms latency)
        String cachedJson = prefs.getString(PREF_CACHED_JSON, "");
        if (cachedJson == null || cachedJson.trim().isEmpty()) {
            cachedJson = getDefaultJson();
        }
        parseAndApplyJson(cachedJson);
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
     * Initialize Firebase Realtime Database live sync listener and keepSynced.
     */
    public void init() {
        try {
            DatabaseReference adsRef = FirebaseDatabase.getInstance().getReference(DATABASE_NODE);
            try {
                adsRef.keepSynced(true);
            } catch (Exception ignored) {}

            adsRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        Log.d(TAG, "⚡ [REALTIME_DB] Live config update received from '" + DATABASE_NODE + "'!");
                        parseAndApplySnapshot(snapshot);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.w(TAG, "Realtime Database listener cancelled: " + error.getMessage());
                }
            });

            Log.d(TAG, "Firebase Realtime Database listener registered on '" + DATABASE_NODE + "'.");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Realtime Database: " + e.getMessage());
        }
    }

    /**
     * Fetch latest Realtime Database values with smart 2.5s fallback buffer.
     */
    public void fetchRealtimeDbConfig(final OnConfigFetchListener listener) {
        init();
        try {
            DatabaseReference adsRef = FirebaseDatabase.getInstance().getReference(DATABASE_NODE);
            final boolean[] isCompleted = new boolean[]{false};
            final Handler timeoutHandler = new Handler(Looper.getMainLooper());
            final Runnable timeoutRunnable = new Runnable() {
                @Override
                public void run() {
                    if (!isCompleted[0]) {
                        isCompleted[0] = true;
                        Log.w(TAG, "⏱️ [REALTIME_DB] Fetch timed out (2.5s) -> proceeding safely with cached data");
                        if (listener != null) {
                            listener.onComplete(false);
                        }
                    }
                }
            };
            timeoutHandler.postDelayed(timeoutRunnable, 2500);

            adsRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!isCompleted[0]) {
                        isCompleted[0] = true;
                        timeoutHandler.removeCallbacks(timeoutRunnable);
                        if (snapshot.exists()) {
                            Log.d(TAG, "✅ [REALTIME_DB] Data received successfully!");
                            parseAndApplySnapshot(snapshot);
                            if (listener != null) {
                                listener.onComplete(true);
                            }
                        } else {
                            Log.w(TAG, "⚠️ [REALTIME_DB] Snapshot does not exist at node '" + DATABASE_NODE + "'.");
                            if (listener != null) {
                                listener.onComplete(false);
                            }
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    if (!isCompleted[0]) {
                        isCompleted[0] = true;
                        timeoutHandler.removeCallbacks(timeoutRunnable);
                        Log.e(TAG, "❌ [REALTIME_DB] Fetch cancelled/error: " + error.getMessage());
                        if (listener != null) {
                            listener.onComplete(false);
                        }
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "❌ [REALTIME_DB] Exception fetching Realtime DB: " + e.getMessage());
            if (listener != null) {
                listener.onComplete(false);
            }
        }
    }

    /**
     * Legacy alias: Calls fetchRealtimeDbConfig so existing callers seamlessly use Realtime DB.
     */
    public void fetchRemoteConfig(final OnConfigFetchListener listener) {
        fetchRealtimeDbConfig(listener);
    }

    /**
     * Parses Firebase Realtime Database DataSnapshot and updates all in-memory flags,
     * preferences, and offline cache.
     */
    public synchronized void parseAndApplySnapshot(DataSnapshot snapshot) {
        if (snapshot == null || !snapshot.exists()) return;
        try {
            // 1. If child "app_ad_config" or "ads_config" exists as JSON string, parse it
            if (snapshot.hasChild(REMOTE_CONFIG_KEY)) {
                Object cfgVal = snapshot.child(REMOTE_CONFIG_KEY).getValue();
                if (cfgVal instanceof String) {
                    parseAndApplyJson((String) cfgVal);
                }
            } else if (snapshot.hasChild(ALT_REMOTE_CONFIG_KEY)) {
                Object cfgVal = snapshot.child(ALT_REMOTE_CONFIG_KEY).getValue();
                if (cfgVal instanceof String) {
                    parseAndApplyJson((String) cfgVal);
                }
            }

            // 2. Global Toggles (supports snake_case and PascalCase / camelCase)
            if (hasChildAny(snapshot, "ads_enabled", "Ads_enabled", "adsEnabled", "AdsEnabled")) {
                adsEnabled = getBoolAny(snapshot, true, "ads_enabled", "Ads_enabled", "adsEnabled", "AdsEnabled");
            }
            if (hasChildAny(snapshot, "ad_click_enabled", "Ad_click_enabled", "adClickEnabled")) {
                adClickEnabled = getBoolAny(snapshot, true, "ad_click_enabled", "Ad_click_enabled", "adClickEnabled");
            }
            if (hasChildAny(snapshot, "interstitial_click_count", "InerstialClickCount", "InterstitialClickCount")) {
                interstitialClickCount = getIntAny(snapshot, 3, "interstitial_click_count", "InerstialClickCount", "InterstitialClickCount");
            }
            if (hasChildAny(snapshot, "banner_ad_show", "BannerAdShow")) {
                bannerAdShow = getBoolAny(snapshot, true, "banner_ad_show", "BannerAdShow");
            }
            if (hasChildAny(snapshot, "native_ad_show", "NativeAdShow")) {
                nativeAdShow = getBoolAny(snapshot, true, "native_ad_show", "NativeAdShow");
            }
            if (hasChildAny(snapshot, "app_open_ad_show", "AppOpenAdShow")) {
                appOpenAdShow = getBoolAny(snapshot, true, "app_open_ad_show", "AppOpenAdShow");
            }
            if (hasChildAny(snapshot, "reward_ad_show", "RewardAdShow")) {
                rewardAdShow = getBoolAny(snapshot, true, "reward_ad_show", "RewardAdShow");
            }
            if (hasChildAny(snapshot, "adblock_detection_enabled", "AdBlockDetectionEnabled")) {
                adBlockDetectionEnabled = getBoolAny(snapshot, true, "adblock_detection_enabled", "AdBlockDetectionEnabled");
            }

            if (hasChildAny(snapshot, "splash_screen_ads_manage", "SplashScreenAdsManage")) {
                splashScreenAdsManage = getIntAny(snapshot, 1, "splash_screen_ads_manage", "SplashScreenAdsManage");
            }
            if (hasChildAny(snapshot, "foreground_app_open_ad", "ForegroundAppOpenAd")) {
                foregroundAppOpenAd = getIntAny(snapshot, 1, "foreground_app_open_ad", "ForegroundAppOpenAd");
                foregroundAppOpenConfig.enabled = (foregroundAppOpenAd == 1);
            }
            if (hasChildAny(snapshot, "app_open_fallback_interstitial", "AppOpenFallbackInterstitial")) {
                appOpenFallbackInterstitial = getIntAny(snapshot, 1, "app_open_fallback_interstitial", "AppOpenFallbackInterstitial");
            }

            // Foreground App Open sub-node or values
            if (snapshot.hasChild("foreground_app_open")) {
                DataSnapshot fSnap = snapshot.child("foreground_app_open");
                foregroundAppOpenConfig.enabled = getBoolAny(fSnap, true, "enabled");
                foregroundAppOpenConfig.adId = getStringAny(fSnap, "", "ad_id");
                foregroundAppOpenConfig.cooldownSeconds = getIntAny(fSnap, 5, "cooldown_seconds");
                foregroundAppOpenConfig.suppressOnAdClick = getBoolAny(fSnap, false, "suppress_on_ad_click");
                foregroundAppOpenConfig.suppressOnIntent = getBoolAny(fSnap, false, "suppress_on_intent");
                foregroundAppOpenAd = foregroundAppOpenConfig.enabled ? 1 : 0;
                if (!foregroundAppOpenConfig.adId.trim().isEmpty()) {
                    adUnitIds.put("GoogleAppopenAd", foregroundAppOpenConfig.adId.trim());
                }
            }

            // 3. Ad Unit IDs
            String[] adUnitKeys = new String[]{
                    "GoogleBannerAd", "GoogleInterstitialAd", "GoogleNativeAd",
                    "GoogleAppopenAd", "GoogleRewardedAd", "GoogleInterstialRewardAd",
                    "CollapsibleBannerID", "FbBannerAd", "FbInterstitialAd", "FbNativeAd",
                    "AdxBannerUnitID", "AdxBannerAdunitID", "AdxInterstialUnitID", "AdxInterstitalAdunitID",
                    "AdxNativeUnitID", "AdxNativeAdunitID", "AdxRewardUnitID", "AdxRewardVideoUnitID", "AdxAppOpenID"
            };
            for (String key : adUnitKeys) {
                if (snapshot.hasChild(key)) {
                    String val = getStringAny(snapshot, "", key);
                    if (!val.trim().isEmpty()) {
                        adUnitIds.put(key, val.trim());
                        if ("GoogleAppopenAd".equals(key)) {
                            foregroundAppOpenConfig.adId = val.trim();
                        }
                    }
                }
            }
            if (snapshot.hasChild("ad_units")) {
                DataSnapshot unitsSnap = snapshot.child("ad_units");
                for (DataSnapshot child : unitsSnap.getChildren()) {
                    String val = child.getValue() != null ? child.getValue().toString().trim() : "";
                    if (!val.isEmpty()) {
                        adUnitIds.put(child.getKey(), val);
                        if ("GoogleAppopenAd".equals(child.getKey())) {
                            foregroundAppOpenConfig.adId = val;
                        }
                    }
                }
            }

            // 4. App Update
            if (snapshot.hasChild("app_update")) {
                DataSnapshot uSnap = snapshot.child("app_update");
                updateAvailable = getIntAny(uSnap, 0, "UpdateAvailable", "update_available");
                updateVersionCode = getIntAny(uSnap, BuildConfig.VERSION_CODE, "UpdateVersionCode", "update_version_code");
                updateVersionName = getStringAny(uSnap, BuildConfig.VERSION_NAME, "UpdateVersionName", "update_version_name");
                forceUpdate = getIntAny(uSnap, 0, "ForceUpdate", "force_update");
                updateMessage = getStringAny(uSnap, "", "UpdateMessage", "update_message");
            } else {
                if (hasChildAny(snapshot, "UpdateAvailable", "update_available")) {
                    updateAvailable = getIntAny(snapshot, 0, "UpdateAvailable", "update_available");
                }
                if (hasChildAny(snapshot, "UpdateVersionCode", "update_version_code")) {
                    updateVersionCode = getIntAny(snapshot, BuildConfig.VERSION_CODE, "UpdateVersionCode", "update_version_code");
                }
                if (hasChildAny(snapshot, "UpdateVersionName", "update_version_name")) {
                    updateVersionName = getStringAny(snapshot, BuildConfig.VERSION_NAME, "UpdateVersionName", "update_version_name");
                }
                if (hasChildAny(snapshot, "ForceUpdate", "force_update")) {
                    forceUpdate = getIntAny(snapshot, 0, "ForceUpdate", "force_update");
                }
                if (hasChildAny(snapshot, "UpdateMessage", "update_message")) {
                    updateMessage = getStringAny(snapshot, "", "UpdateMessage", "update_message");
                }
            }

            // 5. Screen-by-Screen configurations
            if (snapshot.hasChild("screens")) {
                DataSnapshot screensSnap = snapshot.child("screens");
                screenConfigs.clear();
                for (DataSnapshot sChild : screensSnap.getChildren()) {
                    String screenName = sChild.getKey();
                    boolean banner = getBoolAny(sChild, true, "banner_ad", "bannerAd");
                    boolean nativeAd = getBoolAny(sChild, true, "native_ad", "nativeAd");
                    boolean interstitial = getBoolAny(sChild, true, "interstitial_ad", "interstitialAd");
                    int clickCount = getIntAny(sChild, 0, "interstitial_click_count", "interstitialClickCount");
                    screenConfigs.put(normalizeKey(screenName), new ScreenAdConfig(banner, nativeAd, interstitial, clickCount));
                }
            }

            // Sync with Task_PreferenceClass
            syncWithPreferences();

            // Additional legacy / quiz keys to sync
            Task_PreferenceClass pref = new Task_PreferenceClass(context);
            if (snapshot.hasChild("MainScreenAd")) pref.setInt("MainScreenAd", getIntAny(snapshot, 1, "MainScreenAd"));
            if (snapshot.hasChild("StartScreen_AD")) pref.setInt("StartScreen_AD", getIntAny(snapshot, 1, "StartScreen_AD"));
            if (snapshot.hasChild("NativeAdIntervalCount")) pref.setInt("NativeAdIntervalCount", getIntAny(snapshot, 0, "NativeAdIntervalCount"));
            if (snapshot.hasChild("RewardUnlockEnabled")) pref.setInt("RewardUnlockEnabled", getIntAny(snapshot, 1, "RewardUnlockEnabled"));
            if (snapshot.hasChild("FreeQuestionsCount")) pref.setInt("FreeQuestionsCount", getIntAny(snapshot, 20, "FreeQuestionsCount"));
            if (snapshot.hasChild("FreeSignsCount")) pref.setInt("FreeSignsCount", getIntAny(snapshot, 8, "FreeSignsCount"));
            if (snapshot.hasChild("MockTestResultRewardAd")) pref.setInt("MockTestResultRewardAd", getIntAny(snapshot, 0, "MockTestResultRewardAd"));
            if (snapshot.hasChild("ForceExamStartAd")) pref.setInt("ForceExamStartAd", getIntAny(snapshot, 0, "ForceExamStartAd"));
            if (snapshot.hasChild("RetryQuizRewardAd")) pref.setInt("RetryQuizRewardAd", getIntAny(snapshot, 0, "RetryQuizRewardAd"));
            if (snapshot.hasChild("ViewAnswersRewardAd")) pref.setInt("ViewAnswersRewardAd", getIntAny(snapshot, 0, "ViewAnswersRewardAd"));

            // 6. Cache updated JSON representation to SharedPreferences for instant cold-launch next time
            saveCurrentConfigToCache();

            Log.d(TAG, "✅ [REALTIME_DB] Parsed snapshot successfully! adsEnabled=" + adsEnabled +
                    " | interstitialClickCount=" + interstitialClickCount +
                    " | splashScreenAdsManage=" + splashScreenAdsManage);

        } catch (Exception e) {
            Log.e(TAG, "❌ [REALTIME_DB] Error parsing DataSnapshot: " + e.getMessage(), e);
        }
    }

    private static boolean hasChildAny(DataSnapshot snapshot, String... keys) {
        if (snapshot == null) return false;
        for (String k : keys) {
            if (snapshot.hasChild(k)) return true;
        }
        return false;
    }

    private static boolean getBoolAny(DataSnapshot snapshot, boolean def, String... keys) {
        if (snapshot == null) return def;
        for (String k : keys) {
            if (snapshot.hasChild(k)) {
                Object val = snapshot.child(k).getValue();
                if (val instanceof Boolean) return (Boolean) val;
                if (val instanceof Number) return ((Number) val).intValue() != 0;
                if (val != null) {
                    String s = val.toString().trim();
                    if ("true".equalsIgnoreCase(s) || "1".equals(s)) return true;
                    if ("false".equalsIgnoreCase(s) || "0".equals(s)) return false;
                }
            }
        }
        return def;
    }

    private static int getIntAny(DataSnapshot snapshot, int def, String... keys) {
        if (snapshot == null) return def;
        for (String k : keys) {
            if (snapshot.hasChild(k)) {
                Object val = snapshot.child(k).getValue();
                if (val instanceof Number) return ((Number) val).intValue();
                if (val != null) {
                    try {
                        return Integer.parseInt(val.toString().trim());
                    } catch (Exception ignored) {}
                }
            }
        }
        return def;
    }

    private static String getStringAny(DataSnapshot snapshot, String def, String... keys) {
        if (snapshot == null) return def;
        for (String k : keys) {
            if (snapshot.hasChild(k)) {
                Object val = snapshot.child(k).getValue();
                if (val != null) {
                    String s = val.toString().trim();
                    if (!s.isEmpty()) return s;
                }
            }
        }
        return def;
    }

    private void saveCurrentConfigToCache() {
        try {
            JSONObject root = new JSONObject();
            root.put("ads_enabled", adsEnabled);
            root.put("ad_click_enabled", adClickEnabled);
            root.put("interstitial_click_count", interstitialClickCount);
            root.put("banner_ad_show", bannerAdShow);
            root.put("native_ad_show", nativeAdShow);
            root.put("app_open_ad_show", appOpenAdShow);
            root.put("reward_ad_show", rewardAdShow);
            root.put("adblock_detection_enabled", adBlockDetectionEnabled);
            root.put("splash_screen_ads_manage", splashScreenAdsManage);
            root.put("foreground_app_open_ad", foregroundAppOpenAd);
            root.put("app_open_fallback_interstitial", appOpenFallbackInterstitial);

            JSONObject fgObj = new JSONObject();
            fgObj.put("enabled", foregroundAppOpenConfig.enabled);
            fgObj.put("ad_id", foregroundAppOpenConfig.adId);
            fgObj.put("cooldown_seconds", foregroundAppOpenConfig.cooldownSeconds);
            fgObj.put("suppress_on_ad_click", foregroundAppOpenConfig.suppressOnAdClick);
            fgObj.put("suppress_on_intent", foregroundAppOpenConfig.suppressOnIntent);
            root.put("foreground_app_open", fgObj);

            JSONObject units = new JSONObject();
            for (Map.Entry<String, String> e : adUnitIds.entrySet()) {
                units.put(e.getKey(), e.getValue());
            }
            root.put("ad_units", units);

            JSONObject update = new JSONObject();
            update.put("UpdateAvailable", updateAvailable);
            update.put("UpdateVersionCode", updateVersionCode);
            update.put("UpdateVersionName", updateVersionName);
            update.put("ForceUpdate", forceUpdate);
            update.put("UpdateMessage", updateMessage);
            root.put("app_update", update);

            prefs.edit().putString(PREF_CACHED_JSON, root.toString()).apply();
        } catch (Exception ignored) {}
    }

    /**
     * Parses the central JSON string and updates in-memory flags and Task_PreferenceClass.
     */
    public synchronized void parseAndApplyJson(String jsonStr) {
        if (jsonStr == null || jsonStr.trim().isEmpty()) return;
        try {
            JSONObject root = new JSONObject(jsonStr);

            // 1. Global Toggles
            if (root.has("ads_enabled")) adsEnabled = root.optBoolean("ads_enabled", true);
            if (root.has("ad_click_enabled")) adClickEnabled = root.optBoolean("ad_click_enabled", true);
            if (root.has("interstitial_click_count")) interstitialClickCount = root.optInt("interstitial_click_count", 3);
            if (root.has("banner_ad_show")) bannerAdShow = root.optBoolean("banner_ad_show", true);
            if (root.has("native_ad_show")) nativeAdShow = root.optBoolean("native_ad_show", true);
            if (root.has("app_open_ad_show")) appOpenAdShow = root.optBoolean("app_open_ad_show", true);
            if (root.has("reward_ad_show")) rewardAdShow = root.optBoolean("reward_ad_show", true);
            if (root.has("adblock_detection_enabled")) adBlockDetectionEnabled = root.optBoolean("adblock_detection_enabled", true);

            if (root.has("splash_screen_ads_manage")) splashScreenAdsManage = root.optInt("splash_screen_ads_manage", 1);
            if (root.has("foreground_app_open")) {
                JSONObject fObj = root.optJSONObject("foreground_app_open");
                if (fObj != null) {
                    foregroundAppOpenConfig.enabled = fObj.optBoolean("enabled", true);
                    foregroundAppOpenConfig.adId = fObj.optString("ad_id", "");
                    foregroundAppOpenConfig.cooldownSeconds = fObj.optInt("cooldown_seconds", 5);
                    foregroundAppOpenConfig.suppressOnAdClick = fObj.optBoolean("suppress_on_ad_click", false);
                    foregroundAppOpenConfig.suppressOnIntent = fObj.optBoolean("suppress_on_intent", false);

                    foregroundAppOpenAd = foregroundAppOpenConfig.enabled ? 1 : 0;
                    if (foregroundAppOpenConfig.adId != null && !foregroundAppOpenConfig.adId.trim().isEmpty()) {
                        adUnitIds.put("GoogleAppopenAd", foregroundAppOpenConfig.adId.trim());
                    }
                }
            } else if (root.has("foreground_app_open_ad")) {
                foregroundAppOpenAd = root.optInt("foreground_app_open_ad", 1);
                foregroundAppOpenConfig.enabled = (foregroundAppOpenAd == 1);
            }
            if (root.has("app_open_fallback_interstitial")) appOpenFallbackInterstitial = root.optInt("app_open_fallback_interstitial", 1);

            // 2. Ad Unit IDs
            if (root.has("ad_units")) {
                JSONObject units = root.getJSONObject("ad_units");
                Iterator<String> keys = units.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    String val = units.optString(k, "");
                    adUnitIds.put(k, val);
                    if ("GoogleAppopenAd".equals(k)) {
                        foregroundAppOpenConfig.adId = val;
                    }
                }
            }

            // 3. App Update
            if (root.has("app_update")) {
                JSONObject update = root.getJSONObject("app_update");
                updateAvailable = update.optInt("UpdateAvailable", 0);
                updateVersionCode = update.optInt("UpdateVersionCode", BuildConfig.VERSION_CODE);
                updateVersionName = update.optString("UpdateVersionName", BuildConfig.VERSION_NAME);
                forceUpdate = update.optInt("ForceUpdate", 0);
                updateMessage = update.optString("UpdateMessage", "");
            } else if (root.has("ForceUpdate") || root.has("UpdateAvailable") || root.has("UpdateVersionCode")) {
                updateAvailable = root.optInt("UpdateAvailable", 0);
                updateVersionCode = root.optInt("UpdateVersionCode", BuildConfig.VERSION_CODE);
                updateVersionName = root.optString("UpdateVersionName", BuildConfig.VERSION_NAME);
                forceUpdate = root.optInt("ForceUpdate", 0);
                updateMessage = root.optString("UpdateMessage", "");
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
                        ScreenAdConfig config = new ScreenAdConfig(banner, nativeAd, interstitial, clickCount);
                        screenConfigs.put(normalizeKey(screenName), config);
                    }
                }
            }

            // Sync with Task_PreferenceClass for legacy callers
            syncWithPreferences();

        } catch (Exception e) {
            Log.e(TAG, "❌ [REALTIME_DB] Error parsing JSON: " + e.getMessage());
        }
    }

    private void syncWithPreferences() {
        try {
            Task_PreferenceClass pref = new Task_PreferenceClass(context);
            pref.setInt("BannerAdShow", (adsEnabled && bannerAdShow) ? 1 : 0);
            pref.setInt("NativeAdShow", (adsEnabled && nativeAdShow) ? 1 : 0);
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
        String s = screenName.trim();
        if (s.startsWith("Task_")) {
            s = s.substring(5);
        }
        return s.toLowerCase();
    }

    public static String getScreenName(Context ctx) {
        if (ctx == null) return "";
        String name = ctx.getClass().getSimpleName();
        return normalizeKey(name);
    }

    private ScreenAdConfig getScreenConfigInternal(String screenName) {
        if (screenName == null || screenName.trim().isEmpty()) return null;
        String normalized = normalizeKey(screenName);
        return screenConfigs.get(normalized);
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

    public int getGlobalInterstitialClickCount() {
        return (adsEnabled && adClickEnabled) ? Math.max(1, interstitialClickCount) : 0;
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

    // =========================================================================
    // DEFAULT CONFIGURATION JSON
    // =========================================================================

    public static String getDefaultJson() {
        return "{\n" +
                "  \"ads_enabled\": true,\n" +
                "  \"ad_click_enabled\": true,\n" +
                "  \"interstitial_click_count\": 3,\n" +
                "  \"banner_ad_show\": true,\n" +
                "  \"native_ad_show\": true,\n" +
                "  \"app_open_ad_show\": true,\n" +
                "  \"reward_ad_show\": true,\n" +
                "  \"splash_screen_ads_manage\": 1,\n" +
                "  \"foreground_app_open_ad\": 1,\n" +
                "  \"foreground_app_open\": {\n" +
                "    \"enabled\": true,\n" +
                "    \"ad_id\": \"ca-app-pub-7915560734124811/6239003778\",\n" +
                "    \"cooldown_seconds\": 5,\n" +
                "    \"suppress_on_ad_click\": false,\n" +
                "    \"suppress_on_intent\": false\n" +
                "  },\n" +
                "  \"app_open_fallback_interstitial\": 1,\n" +
                "  \"adblock_detection_enabled\": true,\n" +
                "  \"ad_units\": {\n" +
                "    \"GoogleBannerAd\": \"ca-app-pub-7915560734124811/4215475667\",\n" +
                "    \"GoogleInterstitialAd\": \"ca-app-pub-7915560734124811/1888695223\",\n" +
                "    \"GoogleNativeAd\": \"ca-app-pub-7915560734124811/6949450218\",\n" +
                "    \"GoogleAppopenAd\": \"ca-app-pub-7915560734124811/6239003778\",\n" +
                "    \"GoogleRewardedAd\": \"ca-app-pub-3940256099942544/5224354917\",\n" +
                "    \"GoogleInterstialRewardAd\": \"ca-app-pub-3940256099942544/5224354917\",\n" +
                "    \"CollapsibleBannerID\": \"ca-app-pub-7915560734124811/4215475667\",\n" +
                "    \"FbBannerAd\": \"\",\n" +
                "    \"FbInterstitialAd\": \"\",\n" +
                "    \"FbNativeAd\": \"\",\n" +
                "    \"AdxBannerUnitID\": \"ca-app-pub-7915560734124811/4215475667\",\n" +
                "    \"AdxInterstialUnitID\": \"ca-app-pub-7915560734124811/1888695223\",\n" +
                "    \"AdxNativeUnitID\": \"ca-app-pub-7915560734124811/6949450218\",\n" +
                "    \"AdxRewardUnitID\": \"ca-app-pub-3940256099942544/5224354917\",\n" +
                "    \"AdxAppOpenID\": \"ca-app-pub-7915560734124811/6239003778\"\n" +
                "  },\n" +
                "  \"app_update\": {\n" +
                "    \"UpdateAvailable\": 0,\n" +
                "    \"UpdateVersionCode\": 22,\n" +
                "    \"UpdateVersionName\": \"4.0\",\n" +
                "    \"ForceUpdate\": 0,\n" +
                "    \"UpdateMessage\": \"\"\n" +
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
                "    \"ResultActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"ResultCardsActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"SymbolActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"SymbolDetailActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"RulesActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"DetailActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"OficeActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"OfficeDetailsActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"LanguageSelectActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"OnboardingActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"StartActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"SettingActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"PrivacyPolicyActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"AnticipationActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"NotificationActivity\": { \"banner_ad\": true, \"native_ad\": true, \"interstitial_ad\": true, \"interstitial_click_count\": 3 },\n" +
                "    \"SplashScreenActivity\": { \"banner_ad\": false, \"native_ad\": false, \"interstitial_ad\": false, \"interstitial_click_count\": 0 }\n" +
                "  }\n" +
                "}";
    }
}
