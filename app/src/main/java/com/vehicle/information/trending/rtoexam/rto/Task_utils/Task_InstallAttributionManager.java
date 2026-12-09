package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;

import com.android.installreferrer.api.InstallReferrerClient;
import com.android.installreferrer.api.InstallReferrerStateListener;
import com.android.installreferrer.api.ReferrerDetails;

import java.util.Locale;

/**
 * Resolves Play Store install attribution (Paid Google Ads vs Organic) using
 * Google Play Install Referrer API once per install, caches the result locally,
 * and reports User Properties + attribution event to Firebase Analytics.
 */
public class Task_InstallAttributionManager {

    private static final String TAG = "INSTALL_ATTRIBUTION";
    private static final String PREF_NAME = "rto_install_attribution_prefs";
    private static final String KEY_RESOLVED = "attr_resolved";
    private static final String KEY_TRAFFIC_TYPE = "attr_traffic_type";
    private static final String KEY_UTM_SOURCE = "attr_utm_source";
    private static final String KEY_UTM_MEDIUM = "attr_utm_medium";
    private static final String KEY_UTM_CAMPAIGN = "attr_utm_campaign";
    private static final String KEY_RAW_REFERRER = "attr_raw_referrer";
    private static final String KEY_ATTEMPTS = "attr_attempts";
    private static final int MAX_TRANSIENT_ATTEMPTS = 3;

    public static final String TRAFFIC_PAID_GOOGLE_ADS = "paid_google_ads";
    public static final String TRAFFIC_PAID_OTHER = "paid_other";
    public static final String TRAFFIC_ORGANIC = "organic";

    private static volatile boolean isConnecting = false;

    public static void init(@NonNull Context context) {
        final Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final SharedPreferences prefs = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        if (prefs.getBoolean(KEY_RESOLVED, false)) {
            String trafficType = prefs.getString(KEY_TRAFFIC_TYPE, TRAFFIC_ORGANIC);
            String source = prefs.getString(KEY_UTM_SOURCE, "direct_or_unknown");
            String medium = prefs.getString(KEY_UTM_MEDIUM, "none");
            Task_AnalyticsManager.getInstance(appContext).applySavedTrafficProperties(trafficType, source, medium);
            return;
        }

        int attempts = prefs.getInt(KEY_ATTEMPTS, 0);
        if (attempts >= MAX_TRANSIENT_ATTEMPTS) {
            saveFallbackOrganic(appContext, prefs, "max_attempts_reached");
            return;
        }

        if (isConnecting) return;
        isConnecting = true;
        prefs.edit().putInt(KEY_ATTEMPTS, attempts + 1).apply();

        // Defer slightly off Application.onCreate critical path so cold startup remains fast
        new Handler(Looper.getMainLooper()).postDelayed(() -> fetchInstallReferrer(appContext, prefs), 400);
    }

    public static String getTrafficType(@NonNull Context context) {
        Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        SharedPreferences prefs = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_TRAFFIC_TYPE, TRAFFIC_ORGANIC);
    }

    public static boolean isPaidUser(@NonNull Context context) {
        String type = getTrafficType(context);
        return TRAFFIC_PAID_GOOGLE_ADS.equals(type) || TRAFFIC_PAID_OTHER.equals(type);
    }

    private static void fetchInstallReferrer(final Context appContext, final SharedPreferences prefs) {
        try {
            final InstallReferrerClient referrerClient = InstallReferrerClient.newBuilder(appContext).build();
            referrerClient.startConnection(new InstallReferrerStateListener() {
                @Override
                public void onInstallReferrerSetupFinished(int responseCode) {
                    isConnecting = false;
                    try {
                        if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                            ReferrerDetails response = referrerClient.getInstallReferrer();
                            if (response != null) {
                                processReferrerDetails(appContext, prefs, response);
                            } else {
                                saveFallbackOrganic(appContext, prefs, "empty_response");
                            }
                        } else if (responseCode == InstallReferrerClient.InstallReferrerResponse.FEATURE_NOT_SUPPORTED
                                || responseCode == InstallReferrerClient.InstallReferrerResponse.DEVELOPER_ERROR) {
                            Log.w(TAG, "InstallReferrer not supported/error code=" + responseCode + ", defaulting to organic");
                            saveFallbackOrganic(appContext, prefs, "code_" + responseCode);
                        } else {
                            // SERVICE_UNAVAILABLE / SERVICE_DISCONNECTED: allow retry on next app launch
                            Log.w(TAG, "InstallReferrer transient responseCode=" + responseCode);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error handling InstallReferrer response: " + e.getMessage());
                    } finally {
                        endClientSafely(referrerClient);
                    }
                }

                @Override
                public void onInstallReferrerServiceDisconnected() {
                    isConnecting = false;
                    endClientSafely(referrerClient);
                }
            });
        } catch (Exception e) {
            isConnecting = false;
            Log.e(TAG, "Failed to start InstallReferrerClient: " + e.getMessage());
        }
    }

    private static void processReferrerDetails(Context appContext, SharedPreferences prefs, ReferrerDetails details) {
        String rawReferrer = details.getInstallReferrer() != null ? details.getInstallReferrer().trim() : "";
        long clickTs = details.getReferrerClickTimestampSeconds();
        long installTs = details.getInstallBeginTimestampSeconds();

        String utmSource = "";
        String utmMedium = "";
        String utmCampaign = "";
        String gclid = "";
        String gbraid = "";
        String wbraid = "";

        if (!rawReferrer.isEmpty()) {
            try {
                // Parse referrer query string cleanly via dummy URI
                Uri uri = Uri.parse("https://play.local/?" + rawReferrer);
                utmSource = safeParam(uri, "utm_source");
                utmMedium = safeParam(uri, "utm_medium");
                utmCampaign = safeParam(uri, "utm_campaign");
                gclid = safeParam(uri, "gclid");
                gbraid = safeParam(uri, "gbraid");
                wbraid = safeParam(uri, "wbraid");
            } catch (Exception e) {
                Log.w(TAG, "Error parsing referrer params: " + e.getMessage());
            }
        }

        boolean hasGclid = !gclid.isEmpty() || !gbraid.isEmpty() || !wbraid.isEmpty();
        String lowerSource = utmSource.toLowerCase(Locale.ROOT);
        String lowerMedium = utmMedium.toLowerCase(Locale.ROOT);

        boolean isPaidMedium = lowerMedium.equals("cpc")
                || lowerMedium.equals("ppc")
                || lowerMedium.equals("paid")
                || lowerMedium.equals("cpm")
                || lowerMedium.equals("display")
                || lowerMedium.equals("uac")
                || lowerMedium.equals("video")
                || lowerMedium.equals("paidsocial")
                || lowerMedium.equals("paid_social")
                || lowerMedium.contains("cpc")
                || lowerMedium.contains("paid");

        String trafficType;
        boolean isPaid;
        if (hasGclid) {
            isPaid = true;
            trafficType = TRAFFIC_PAID_GOOGLE_ADS;
            if (utmSource.isEmpty()) utmSource = "google";
            if (utmMedium.isEmpty()) utmMedium = "cpc";
        } else if (isPaidMedium) {
            isPaid = true;
            if (lowerSource.isEmpty() || lowerSource.contains("google") || lowerSource.contains("adwords") || lowerSource.contains("youtube")) {
                trafficType = TRAFFIC_PAID_GOOGLE_ADS;
            } else {
                trafficType = TRAFFIC_PAID_OTHER;
            }
        } else {
            isPaid = false;
            trafficType = TRAFFIC_ORGANIC;
        }

        if (utmSource.isEmpty()) utmSource = "direct_or_unknown";
        if (utmMedium.isEmpty()) utmMedium = "none";
        if (utmCampaign.isEmpty()) utmCampaign = "none";

        prefs.edit()
                .putBoolean(KEY_RESOLVED, true)
                .putString(KEY_TRAFFIC_TYPE, trafficType)
                .putString(KEY_UTM_SOURCE, utmSource)
                .putString(KEY_UTM_MEDIUM, utmMedium)
                .putString(KEY_UTM_CAMPAIGN, utmCampaign)
                .putString(KEY_RAW_REFERRER, rawReferrer)
                .apply();

        Log.d(TAG, "✅ Install Attribution resolved: traffic_type=" + trafficType
                + ", source=" + utmSource + ", medium=" + utmMedium + ", hasGclid=" + hasGclid);

        Task_AnalyticsManager.getInstance(appContext).trackInstallAttribution(
                trafficType, isPaid, utmSource, utmMedium, utmCampaign, hasGclid, clickTs, installTs);
    }

    private static void saveFallbackOrganic(Context appContext, SharedPreferences prefs, String reason) {
        prefs.edit()
                .putBoolean(KEY_RESOLVED, true)
                .putString(KEY_TRAFFIC_TYPE, TRAFFIC_ORGANIC)
                .putString(KEY_UTM_SOURCE, "direct_or_unknown")
                .putString(KEY_UTM_MEDIUM, reason)
                .putString(KEY_UTM_CAMPAIGN, "none")
                .apply();

        Task_AnalyticsManager.getInstance(appContext).trackInstallAttribution(
                TRAFFIC_ORGANIC, false, "direct_or_unknown", reason, "none", false, 0L, 0L);
    }

    private static String safeParam(Uri uri, String key) {
        String val = uri.getQueryParameter(key);
        return val != null ? val.trim() : "";
    }

    private static void endClientSafely(InstallReferrerClient client) {
        if (client == null) return;
        try {
            if (client.isReady()) {
                client.endConnection();
            }
        } catch (Exception ignored) {}
    }
}
