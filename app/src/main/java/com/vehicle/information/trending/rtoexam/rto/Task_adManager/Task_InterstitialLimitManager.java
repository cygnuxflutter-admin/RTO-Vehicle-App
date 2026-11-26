package com.vehicle.information.trending.rtoexam.rto.Task_adManager;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Intelligent Capping Manager for Interstitial Ads.
 * Enforces Tier-wise Hourly and Daily limits configured via Remote Config JSON.
 * Completely prevents unnecessary ad requests to AdMob when limits are reached.
 */
public class Task_InterstitialLimitManager {

    private static final String TAG = "INTERSTITIAL_LIMIT";

    private static final String PREF_KEY_DAILY_DATE = "interstitial_limit_daily_date";
    private static final String PREF_KEY_DAILY_COUNT = "interstitial_limit_daily_count";
    private static final String PREF_KEY_HOURLY_TIMESTAMPS = "interstitial_limit_hourly_timestamps";

    private static final long ONE_HOUR_MILLIS = 3600_000L; // 60 minutes sliding window

    private static volatile Task_InterstitialLimitManager instance;
    private final Context context;
    private final SharedPreferences prefs;

    private Task_InterstitialLimitManager(Context context) {
        this.context = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        this.prefs = PreferenceManager.getDefaultSharedPreferences(this.context);
    }

    public static Task_InterstitialLimitManager getInstance(Context context) {
        if (instance == null) {
            synchronized (Task_InterstitialLimitManager.class) {
                if (instance == null) {
                    instance = new Task_InterstitialLimitManager(context);
                }
            }
        }
        return instance;
    }

    private String getTodayDateString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.US);
        return sdf.format(new Date());
    }

    /**
     * Returns count of interstitial impressions shown today (resets at midnight).
     */
    public synchronized int getTodayCount() {
        String today = getTodayDateString();
        String savedDate = prefs.getString(PREF_KEY_DAILY_DATE, "");
        if (!today.equals(savedDate)) {
            // New day: reset count
            prefs.edit().putString(PREF_KEY_DAILY_DATE, today).putInt(PREF_KEY_DAILY_COUNT, 0).apply();
            return 0;
        }
        return prefs.getInt(PREF_KEY_DAILY_COUNT, 0);
    }

    /**
     * Returns count of interstitial impressions shown in the rolling last 60 minutes.
     */
    public synchronized int getHourlyCount() {
        List<Long> timestamps = getCleanHourlyTimestamps();
        return timestamps.size();
    }

    private List<Long> getCleanHourlyTimestamps() {
        String raw = prefs.getString(PREF_KEY_HOURLY_TIMESTAMPS, "");
        List<Long> valid = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return valid;
        }

        long now = System.currentTimeMillis();
        long cutoff = now - ONE_HOUR_MILLIS;
        boolean needsUpdate = false;

        String[] parts = raw.split(",");
        for (String p : parts) {
            try {
                long t = Long.parseLong(p.trim());
                if (t >= cutoff && t <= now) {
                    valid.add(t);
                } else {
                    needsUpdate = true; // pruned old timestamp
                }
            } catch (Exception ignored) {
                needsUpdate = true;
            }
        }

        if (needsUpdate) {
            saveTimestamps(valid);
        }
        return valid;
    }

    private void saveTimestamps(List<Long> timestamps) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < timestamps.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(timestamps.get(i));
        }
        prefs.edit().putString(PREF_KEY_HOURLY_TIMESTAMPS, sb.toString()).apply();
    }

    /**
     * Checks if either the Hourly limit or Daily limit for the current tier has been reached.
     */
    public synchronized boolean isLimitReached() {
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(context);
        int dailyLimit = rc.getInterstitialDailyLimit();
        if (dailyLimit > 0 && getTodayCount() >= dailyLimit) {
            Log.d(TAG, "🛑 Daily Interstitial Limit reached: " + getTodayCount() + "/" + dailyLimit);
            return true;
        }

        int hourlyLimit = rc.getInterstitialHourlyLimit();
        if (hourlyLimit > 0 && getHourlyCount() >= hourlyLimit) {
            Log.d(TAG, "🛑 Hourly Interstitial Limit reached: " + getHourlyCount() + "/" + hourlyLimit);
            return true;
        }

        return false;
    }

    /**
     * Returns reason for limit: "daily", "hourly", or "" if limit not reached.
     */
    public synchronized String getLimitReason() {
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(context);
        int dailyLimit = rc.getInterstitialDailyLimit();
        if (dailyLimit > 0 && getTodayCount() >= dailyLimit) {
            return "daily";
        }
        int hourlyLimit = rc.getInterstitialHourlyLimit();
        if (hourlyLimit > 0 && getHourlyCount() >= hourlyLimit) {
            return "hourly";
        }
        return "";
    }

    /**
     * Records an impression. Increments today's count and appends to hourly window.
     */
    public synchronized void recordImpression() {
        // 1. Daily count update
        String today = getTodayDateString();
        String savedDate = prefs.getString(PREF_KEY_DAILY_DATE, "");
        int updatedDaily = 1;
        if (today.equals(savedDate)) {
            updatedDaily = prefs.getInt(PREF_KEY_DAILY_COUNT, 0) + 1;
        }
        prefs.edit().putString(PREF_KEY_DAILY_DATE, today).putInt(PREF_KEY_DAILY_COUNT, updatedDaily).apply();

        // 2. Hourly timestamps update
        List<Long> timestamps = getCleanHourlyTimestamps();
        timestamps.add(System.currentTimeMillis());
        saveTimestamps(timestamps);

        Log.d(TAG, "📊 [INTERSTITIAL_IMPRESSION_LOGGED] Hourly Count: " + timestamps.size() + " | Daily Count: " + updatedDaily);
    }
}
