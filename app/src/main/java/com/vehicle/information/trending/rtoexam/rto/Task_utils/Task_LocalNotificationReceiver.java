package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_Activity.Task_MainActivity;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_NotificationModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Task_LocalNotificationReceiver extends BroadcastReceiver {

    private static final String TAG = "LocalNotifReceiver";
    public static final String CHANNEL_ID = "rto_daily_tips_channel";
    public static final String EXTRA_TARGET_TYPE = "EXTRA_TARGET_TYPE";
    public static final String EXTRA_FROM_NOTIFICATION = "EXTRA_FROM_NOTIFICATION";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "🔔 Local Notification Broadcast Received! App can be OFF or killed.");

        boolean isTest = intent != null && intent.getBooleanExtra("IS_TEST", false);

        // Fetch the next template from the 1,000 static templates pool
        Task_NotificationTemplateManager.Template template;
        if (isTest) {
            template = Task_NotificationTemplateManager.getRandomTemplate(context);
        } else {
            template = Task_NotificationTemplateManager.getNextTemplate(context);
        }

        if (template == null) {
            template = new Task_NotificationTemplateManager.Template(
                    1,
                    "🚗 RTO Exam & Vehicle Tip",
                    "Keep your vehicle documents up-to-date and practice daily RTO exam questions!",
                    "GENERAL",
                    "EXAM"
            );
        }

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Create high-importance Notification Channel for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Daily RTO & Vehicle Updates",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Daily RTO exam questions, traffic rules & vehicle maintenance hacks");
            channel.enableLights(true);
            channel.setLightColor(Color.parseColor("#1E40AF"));
            channel.enableVibration(true);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        // Deep linking intent: Clicking notification opens Task_MainActivity directly to the relevant feature
        Intent openIntent = new Intent(context, Task_MainActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        openIntent.putExtra(EXTRA_TARGET_TYPE, template.getTarget());
        openIntent.putExtra(EXTRA_FROM_NOTIFICATION, true);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        int notifId = (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, notifId, openIntent, flags);

        Uri defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher1)
                .setLargeIcon(BitmapFactory.decodeResource(context.getResources(), R.mipmap.ic_launcher1))
                .setContentTitle(template.getTitle())
                .setContentText(template.getMessage())
                .setStyle(new NotificationCompat.BigTextStyle().bigText(template.getMessage()))
                .setColor(Color.parseColor("#1E40AF"))
                .setAutoCancel(true)
                .setSound(defaultSound)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(pendingIntent);

        if (notificationManager != null) {
            notificationManager.notify(notifId, builder.build());
            Log.d(TAG, "✅ Notification posted to system tray: " + template.getTitle());
        }

        // Store notification inside in-app Notification Center (Task_NotificationStorage)
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
            String dateStr = sdf.format(new Date());
            String storageId = "offline_" + System.currentTimeMillis();
            Task_NotificationModel model = new Task_NotificationModel(
                    storageId,
                    template.getTitle(),
                    template.getMessage(),
                    dateStr,
                    template.getType(),
                    false
            );
            model.setActionData(template.getTarget());
            Task_NotificationStorage.addNotification(context, model);
            Log.d(TAG, "📥 Saved notification to in-app inbox.");
        } catch (Exception e) {
            Log.e(TAG, "Error saving to in-app notification inbox: " + e.getMessage());
        }

        // CRITICAL: Schedule the NEXT recurring notification slot so the chain is NEVER broken!
        if (!isTest) {
            Task_LocalNotificationScheduler.scheduleNextNotification(context);
        }
    }
}
