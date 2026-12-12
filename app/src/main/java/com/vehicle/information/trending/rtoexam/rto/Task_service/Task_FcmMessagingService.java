package com.vehicle.information.trending.rtoexam.rto.Task_service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_Activity.Task_MainActivity;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_NotificationModel;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FcmBackendManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FestivalIconManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NotificationStorage;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class Task_FcmMessagingService extends FirebaseMessagingService {

    private static final String TAG = "FCM_SERVICE";
    public static final String CHANNEL_ID = "rto_general";
    public static final String CHANNEL_NAME = "RTO General Updates";

    public static final String EXTRA_TARGET_TYPE = "EXTRA_TARGET_TYPE";
    public static final String EXTRA_FROM_NOTIFICATION = "EXTRA_FROM_NOTIFICATION";
    public static final String EXTRA_CAMPAIGN_ID = "EXTRA_CAMPAIGN_ID";

    /**
     * Creates and registers the default notification channel for Android 8.0+ (Oreo).
     */
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && context != null) {
            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID,
                        CHANNEL_NAME,
                        NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription("Official RTO exam updates, driving license tips & vehicle alerts");
                channel.enableLights(true);
                channel.setLightColor(Color.parseColor("#1E40AF"));
                channel.enableVibration(true);
                channel.setShowBadge(true);
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "🔑 FCM onNewToken received: " + token);
        Task_FcmBackendManager.registerToken(this, token);
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Log.d(TAG, "📩 FCM Message received from: " + remoteMessage.getFrom());

        try {
            com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder.init(this);
            com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder.incrementCounter(this, "bg_process_starts");
            com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder.log("FCM_SERVICE", "FCM message received");
            Task_FestivalIconManager.applyConfigImmediateIfBackground(this);
            Task_FestivalIconManager.scheduleNextMidnightCheck(this);
        } catch (Throwable ignored) {
        }

        // 1. Parse incoming payload from data or notification block
        Map<String, String> data = remoteMessage.getData();
        String title = null;
        String body = null;
        String imageUrl = null;
        String targetScreen = null;
        String campaignId = null;

        if (data != null && !data.isEmpty()) {
            title = data.get("title");
            body = data.get("body");
            imageUrl = data.get("image_url");
            if (imageUrl == null || imageUrl.trim().isEmpty()) {
                imageUrl = data.get("big_picture");
            }
            targetScreen = data.get("target_screen");
            if (targetScreen == null) {
                targetScreen = data.get("target");
            }
            campaignId = data.get("campaign_id");
        }

        // Fallback to standard notification payload if data fields are not present
        if (remoteMessage.getNotification() != null) {
            if (title == null || title.trim().isEmpty()) {
                title = remoteMessage.getNotification().getTitle();
            }
            if (body == null || body.trim().isEmpty()) {
                body = remoteMessage.getNotification().getBody();
            }
            if ((imageUrl == null || imageUrl.trim().isEmpty()) && remoteMessage.getNotification().getImageUrl() != null) {
                imageUrl = remoteMessage.getNotification().getImageUrl().toString();
            }
        }

        if (title == null || title.trim().isEmpty()) {
            title = "🚗 RTO Vehicle App Update";
        }
        if (body == null) {
            body = "";
        }
        if (targetScreen == null || targetScreen.trim().isEmpty()) {
            targetScreen = "GENERAL";
        }

        // 2. Save notification into local In-App Notification Center
        try {
            String dateStr = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(new Date());
            String storageId = (campaignId != null && !campaignId.trim().isEmpty())
                    ? "fcm_" + campaignId + "_" + System.currentTimeMillis()
                    : "fcm_" + System.currentTimeMillis();

            Task_NotificationModel model = new Task_NotificationModel(
                    storageId,
                    title,
                    body,
                    dateStr,
                    targetScreen,
                    false
            );
            model.setActionData(targetScreen);
            Task_NotificationStorage.addNotification(this, model);
            Log.d(TAG, "📥 Notification saved to local In-App Notification Center.");
        } catch (Exception e) {
            Log.e(TAG, "Error saving notification to local storage: " + e.getMessage());
        }

        // 3. Build and display high-priority system tray notification on channel "rto_general"
        createNotificationChannel(this);

        Intent intent = new Intent(this, Task_MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(EXTRA_TARGET_TYPE, targetScreen);
        intent.putExtra(EXTRA_FROM_NOTIFICATION, true);
        if (campaignId != null && !campaignId.trim().isEmpty()) {
            intent.putExtra(EXTRA_CAMPAIGN_ID, campaignId.trim());
        }

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        int requestCode = (campaignId != null) ? Math.abs(campaignId.hashCode()) : (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, requestCode, intent, flags);

        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher1)
                .setLargeIcon(BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher1))
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setColor(Color.parseColor("#1E40AF"))
                .setContentIntent(pendingIntent);

        // 4. Download background image if URL is present and apply BigPictureStyle
        Bitmap bitmap = null;
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            bitmap = downloadImage(imageUrl.trim());
        }

        if (bitmap != null) {
            notificationBuilder.setStyle(new NotificationCompat.BigPictureStyle()
                    .bigPicture(bitmap)
                    .setSummaryText(body));
            notificationBuilder.setLargeIcon(bitmap);
        } else {
            notificationBuilder.setStyle(new NotificationCompat.BigTextStyle().bigText(body));
        }

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            int notifId = (campaignId != null) ? Math.abs(campaignId.hashCode()) : (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
            notificationManager.notify(notifId, notificationBuilder.build());
            Log.d(TAG, "🔔 FCM Notification posted to system tray (notifId=" + notifId + ")");
        }

        // 5. Asynchronously send delivery receipt (DISPLAYED event) if campaign_id is present
        if (campaignId != null && !campaignId.trim().isEmpty()) {
            Task_FcmBackendManager.trackNotification(this, campaignId, "DISPLAYED");
        }
    }

    /**
     * Downloads an image from the web on a background thread for BigPictureStyle notification.
     */
    private Bitmap downloadImage(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(12000);
            connection.connect();
            InputStream input = connection.getInputStream();
            return BitmapFactory.decodeStream(input);
        } catch (Exception e) {
            Log.w(TAG, "Could not download notification image: " + e.getMessage());
            return null;
        }
    }
}
