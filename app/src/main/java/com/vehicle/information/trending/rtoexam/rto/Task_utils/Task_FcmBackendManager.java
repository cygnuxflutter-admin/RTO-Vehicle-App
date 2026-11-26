package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.provider.Settings;
import android.util.Log;

import com.vehicle.information.trending.rtoexam.rto.BuildConfig;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Task_FcmBackendManager {

    private static final String TAG = "FCM_BACKEND";
    public static final String BASE_URL = "https://cygnux.in/postermaker/";
    public static final String REGISTER_ENDPOINT = BASE_URL + "API/V1/RtoDeviceToken/register";
    public static final String TELEMETRY_ENDPOINT = BASE_URL + "API/V1/RtoDeviceToken/track_notification";

    private static final String PREF_NAME = "rto_fcm_backend_prefs";
    private static final String KEY_DEVICE_ID = "fcm_device_id";
    private static final String KEY_LAST_TOKEN = "last_registered_fcm_token";

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);

    /**
     * Obtains a persistent, unique device identifier.
     */
    public static synchronized String getDeviceId(Context context) {
        if (context == null) return UUID.randomUUID().toString();
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String cachedId = sp.getString(KEY_DEVICE_ID, null);
        if (cachedId != null && !cachedId.trim().isEmpty()) {
            return cachedId;
        }

        String androidId = null;
        try {
            androidId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        } catch (Exception ignored) {}

        // Fallback if ANDROID_ID is null or standard emulator bug string
        if (androidId == null || androidId.trim().isEmpty() || "9774d56d682e549c".equals(androidId)) {
            androidId = UUID.randomUUID().toString();
        }

        sp.edit().putString(KEY_DEVICE_ID, androidId).apply();
        return androidId;
    }

    /**
     * Resolves app version string (e.g., "4.6").
     */
    public static String getAppVersion(Context context) {
        try {
            PackageInfo pInfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return pInfo.versionName != null ? pInfo.versionName : BuildConfig.VERSION_NAME;
        } catch (Exception e) {
            return BuildConfig.VERSION_NAME;
        }
    }

    /**
     * Resolves the user's selected language or system default.
     */
    public static String getLanguage(Context context) {
        try {
            Task_PreferenceClass pref = new Task_PreferenceClass(context);
            String lang = pref.getDataType("language", "");
            if (lang != null && !lang.trim().isEmpty()) {
                return lang.trim();
            }
        } catch (Exception ignored) {}
        return Locale.getDefault().getLanguage();
    }

    /**
     * Asynchronously registers the device FCM token with the custom PHP backend.
     */
    public static void registerToken(final Context context, final String fcmToken) {
        if (context == null || fcmToken == null || fcmToken.trim().isEmpty()) {
            Log.w(TAG, "registerToken skipped: invalid context or empty token");
            return;
        }

        final Context appContext = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            try {
                String deviceId = getDeviceId(appContext);
                String appVersion = getAppVersion(appContext);
                String language = getLanguage(appContext);
                int isTestDevice = BuildConfig.DEBUG ? 1 : 0;

                Map<String, String> params = new HashMap<>();
                params.put("device_id", deviceId);
                params.put("fcm_token", fcmToken.trim());
                params.put("app_version", appVersion);
                params.put("language", language);
                params.put("is_test_device", String.valueOf(isTestDevice));

                Log.d(TAG, "📡 Registering FCM token to backend: " + REGISTER_ENDPOINT + " | device_id=" + deviceId);
                String response = executePost(REGISTER_ENDPOINT, params);
                Log.d(TAG, "✅ FCM token registered successfully. Response: " + response);

                SharedPreferences sp = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                sp.edit().putString(KEY_LAST_TOKEN, fcmToken.trim()).apply();
            } catch (Exception e) {
                Log.e(TAG, "❌ Failed to register FCM token: " + e.getMessage());
            }
        });
    }

    /**
     * Asynchronously sends a delivery receipt or click event to the telemetry endpoint.
     *
     * @param eventType "DISPLAYED" or "OPENED"
     */
    public static void trackNotification(final Context context, final String campaignId, final String eventType) {
        if (context == null || campaignId == null || campaignId.trim().isEmpty()) {
            return;
        }

        final Context appContext = context.getApplicationContext();
        EXECUTOR.execute(() -> {
            try {
                String deviceId = getDeviceId(appContext);

                Map<String, String> params = new HashMap<>();
                params.put("campaign_id", campaignId.trim());
                params.put("device_id", deviceId);
                params.put("event_type", eventType != null ? eventType : "DISPLAYED");

                Log.d(TAG, "📊 Tracking notification telemetry: " + TELEMETRY_ENDPOINT + " | campaign_id=" + campaignId + ", event_type=" + eventType);
                String response = executePost(TELEMETRY_ENDPOINT, params);
                Log.d(TAG, "✅ Telemetry recorded (" + eventType + "). Response: " + response);
            } catch (Exception e) {
                Log.e(TAG, "❌ Failed to track notification telemetry: " + e.getMessage());
            }
        });
    }

    /**
     * Executes an HTTP POST with application/x-www-form-urlencoded data payload.
     */
    private static String executePost(String urlString, Map<String, String> params) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);
        conn.setDoInput(true);
        conn.setDoOutput(true);
        conn.setUseCaches(false);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        conn.setRequestProperty("Accept", "application/json, text/plain, */*");
        conn.setRequestProperty("User-Agent", "RTO-Vehicle-App/" + BuildConfig.VERSION_NAME + " (Android)");

        StringBuilder postData = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (postData.length() != 0) postData.append('&');
            postData.append(URLEncoder.encode(entry.getKey(), "UTF-8"));
            postData.append('=');
            postData.append(URLEncoder.encode(entry.getValue() != null ? entry.getValue() : "", "UTF-8"));
        }

        byte[] postDataBytes = postData.toString().getBytes(StandardCharsets.UTF_8);
        conn.setRequestProperty("Content-Length", String.valueOf(postDataBytes.length));

        try (OutputStream os = conn.getOutputStream()) {
            os.write(postDataBytes);
            os.flush();
        }

        int responseCode = conn.getResponseCode();
        InputStream is = (responseCode >= 200 && responseCode < 400) ? conn.getInputStream() : conn.getErrorStream();

        StringBuilder sb = new StringBuilder();
        if (is != null) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
        }

        conn.disconnect();

        if (responseCode >= 200 && responseCode < 300) {
            return sb.toString();
        } else {
            throw new Exception("HTTP " + responseCode + ": " + sb.toString());
        }
    }
}
