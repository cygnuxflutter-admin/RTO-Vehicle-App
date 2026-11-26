package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.vehicle.information.trending.rtoexam.rto.BuildConfig;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;

public class Task_PreferenceClass {

    private final String IS_FIRST_TIME_LAUNCH = "IsFirstTimeLaunch";
    private final SharedPreferences prefs;
    private final Context context;

    public Task_PreferenceClass(Context context) {
        this.context = context;
        Context appContext = (context != null && context.getApplicationContext() != null)
                ? context.getApplicationContext()
                : context;
        prefs = PreferenceManager.getDefaultSharedPreferences(appContext);
    }

    public static boolean isValidAdmobId(String id) {
        return id != null && !id.trim().isEmpty() && id.trim().startsWith("ca-app-pub-");
    }

    public boolean isFirstTimeLaunch() {
        if (prefs == null) return false;
        return prefs.getBoolean(IS_FIRST_TIME_LAUNCH, true);
    }

    public void setFirstTimeLaunch(boolean isFirstTime) {
        if (prefs != null) {
            prefs.edit().putBoolean(IS_FIRST_TIME_LAUNCH, isFirstTime).commit();
        }
    }

    private static final String PREF_USER_APP_OPEN_COUNT = "user_app_open_count";

    public int getUserAppOpenCount() {
        if (prefs == null) return 1;
        return prefs.getInt(PREF_USER_APP_OPEN_COUNT, 1);
    }

    public int incrementUserAppOpenCount() {
        if (prefs == null) return 1;
        int current = prefs.getInt(PREF_USER_APP_OPEN_COUNT, 0);
        int updated = current + 1;
        prefs.edit().putInt(PREF_USER_APP_OPEN_COUNT, updated).commit();
        return updated;
    }

    public int getUserVisitTier() {
        int count = getUserAppOpenCount();
        if (count <= 1) return 1;
        if (count == 2) return 2;
        return 3;
    }

    public void setDataType(String type, String value) {
        prefs.edit().putString(type, value).apply();
    }

    public String getDataType(String type) {
        return prefs.getString(type, "");
    }

    public String getDataType(String type, String defaultValue) {
        return prefs.getString(type, defaultValue);
    }

    public void setAdsId(String type, String value) {
        prefs.edit().putString(type, value).apply();
    }

    public String getAdsId(String type) {
        // Priority 1: In DEBUG mode, always return Google official test ad units to prevent invalid traffic
        if (BuildConfig.DEBUG) {
            if (type != null) {
                switch (type) {
                    case "GoogleBannerAd":
                    case "CollapsibleBannerID":
                    case "AdxBannerAdunitID":
                    case "AdxBannerUnitID":
                        return "ca-app-pub-3940256099942544/6300978111";
                    case "app_open_ad":
                    case "GoogleAppopenAd":
                    case "AdxAppOpenID":
                        return "ca-app-pub-3940256099942544/9257395921";
                    case "interstitial_ad":
                    case "GoogleInterstitialAd":
                    case "GoogleInterstialRewardAd":
                    case "AdxInterstitalAdunitID":
                    case "AdxInterstialUnitID":
                        return "ca-app-pub-3940256099942544/1033173712";
                    case "GoogleRewardedAd":
                    case "AdxRewardVideoUnitID":
                    case "AdxRewardUnitID":
                        return "ca-app-pub-3940256099942544/5224354917";
                    case "GoogleNativeAd":
                    case "AdxNativeUnitID":
                    case "AdxNativeAdunitID":
                        return "ca-app-pub-3940256099942544/2247696110";
                    case "FbNativeAd":
                    case "FbInterstitialAd":
                    case "FbBannerAd":
                        return "";
                }
            }
        }

        // Priority 2: In RELEASE mode, check Remote Config with safety validation
        if (context != null) {
            Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(context);
            if (!rc.isAdsGloballyEnabled()) {
                return ""; // Master kill switch: NEVER return an ad ID when ads are disabled
            }
            if (type != null) {
                String rcId = rc.getAdUnitId(type);
                if (isValidAdmobId(rcId)) {
                    return rcId.trim();
                }
            }
        }

        // Priority 3: Persistent SharedPreferences fallback
        if (prefs != null) {
            String val = prefs.getString(type, "");
            if (isValidAdmobId(val)) {
                return val.trim();
            }
        }
        return "";
    }

    public void setRateSubmited(String type, Boolean value) {
        prefs.edit().putBoolean(type, value).apply();
    }

    public Boolean getRateSubmited(String type) {
        if (prefs != null) {
            return prefs.getBoolean(type, false);
        }
        return false;
    }

    public void setBoolean(String type, boolean value) {
        if (prefs != null) {
            prefs.edit().putBoolean(type, value).apply();
        }
    }

    public boolean getBoolean(String type, boolean def) {
        if (prefs != null) {
            return prefs.getBoolean(type, def);
        }
        return def;
    }

    public void setAdsStatus(String type, int value) {
        prefs.edit().putInt(type, value).apply();
    }

    public int getAdsStatus(String type) {
        if ("NativeAdIntervalCount".equals(type)) {
            return prefs != null ? prefs.getInt(type, 4) : 4;
        }
        if ("FreeQuestionsCount".equals(type)) {
            return prefs != null ? prefs.getInt(type, 20) : 20;
        }
        if ("FreeSignsCount".equals(type)) {
            return prefs != null ? prefs.getInt(type, 8) : 8;
        }
        if ("RewardUnlockEnabled".equals(type)) {
            return prefs != null ? prefs.getInt(type, 1) : 1;
        }
        if ("search_interstitial_count".equals(type)) {
            return prefs != null ? prefs.getInt(type, 3) : 3;
        }
        if ("native_show_shimmer_on_fail".equals(type)) {
            return prefs != null ? prefs.getInt(type, 0) : 0;
        }
        if (context != null && ("InerstialClickCount".equals(type) || "interstitial_count".equals(type) || "EditScreenAdCount".equals(type))) {
            Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(context);
            if (rc != null) {
                if (!rc.isAdsGloballyEnabled()) {
                    return 0; // Master kill switch: 0 clicks disables all interstitial ads
                }
                if (context instanceof Activity) {
                    return rc.isInterstitialAdEnabled((Activity) context) ? rc.getInterstitialClickCount((Activity) context) : 0;
                }
                return rc.getGlobalInterstitialClickCount();
            }
        }
        if ("InerstialClickCount".equals(type) || "interstitial_count".equals(type) || "EditScreenAdCount".equals(type)) {
            return prefs != null ? prefs.getInt("interstitial_count", prefs.getInt("InerstialClickCount", 4)) : 4;
        }
        return prefs != null ? prefs.getInt(type, 1) : 1;
    }

    public void setInt(String type, int value) {
        prefs.edit().putInt(type, value).apply();
    }

    public int getInt(String type) {
        return getInt(type, 0);
    }

    public int getInt(String type, int def) {
        if ("NativeAdIntervalCount".equals(type) || "QuestionsNativeInterval".equals(type) ||
            "SymbolsNativeInterval".equals(type) || "FuelNativeInterval".equals(type)) {
            return prefs != null ? prefs.getInt(type, def) : def;
        }
        if (context != null) {
            Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(context);
            if (!rc.isAdsGloballyEnabled()) {
                if ("BannerAdShow".equals(type) || "NativeAdShow".equals(type) ||
                    "MainScreenAd".equals(type) || "StartScreen_AD".equals(type)) {
                    return 0; // Master kill switch: return 0 for all ad display flags
                }
            }
            if ("BannerAdShow".equals(type)) {
                if (context instanceof Activity) {
                    return rc.isBannerAdEnabled((Activity) context) ? 1 : 0;
                }
                return rc.isBannerAdGloballyEnabled() ? 1 : 0;
            }
            if ("NativeAdShow".equals(type)) {
                if (context instanceof Activity) {
                    return rc.isNativeAdEnabled((Activity) context) ? 1 : 0;
                }
                return rc.isNativeAdGloballyEnabled() ? 1 : 0;
            }
        }
        if ("interstitial_count".equals(type)) {
            return prefs != null ? prefs.getInt("interstitial_count", prefs.getInt("InerstialClickCount", def)) : def;
        }
        return prefs != null ? prefs.getInt(type, def) : def;
    }

    public void setFirstDate(String firstDate) {
        prefs.edit().putString("firstDate", firstDate).apply();
    }

    public String getFirstDate() {
        return prefs.getString("firstDate", null);
    }

    public void setDecryptionType(int type) {
        prefs.edit().putInt("decryptionType", type).apply();
    }

    public int getDecryptionType() {
        return prefs.getInt("decryptionType", 0);
    }

    public void setLong(String type, long value) {
        prefs.edit().putLong(type, value).apply();
    }

    public long getLong(String type) {
        return prefs.getLong(type, 0);
    }
}
