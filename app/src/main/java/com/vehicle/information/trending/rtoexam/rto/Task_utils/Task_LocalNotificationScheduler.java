package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class Task_LocalNotificationScheduler {

    private static final String TAG = "LocalNotifScheduler";
    public static final String ACTION_LOCAL_NOTIFICATION = "com.vehicle.information.trending.rtoexam.rto.ACTION_LOCAL_NOTIFICATION";
    public static final int REQUEST_CODE = 9901;
    public static final int TEST_REQUEST_CODE = 9902;

    /**
     * Decommissioned: Alarms are permanently disabled.
     */
    public static void scheduleNextNotification(Context context) {
        cancelAll(context);
    }

    /**
     * Checks if any alarm is scheduled.
     */
    public static boolean isAlarmScheduled(Context context) {
        if (context == null) return false;
        try {
            Intent intent = new Intent(context, Task_LocalNotificationReceiver.class);
            intent.setAction(ACTION_LOCAL_NOTIFICATION);

            int flags = PendingIntent.FLAG_NO_CREATE;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }

            return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags) != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Decommissioned: Ensures no alarms are active by cancelling any legacy alarms.
     */
    public static void ensureScheduled(Context context) {
        cancelAll(context);
    }

    /**
     * Cancels any scheduled local notifications.
     */
    public static void cancelAll(Context context) {
        if (context == null) return;
        try {
            Intent intent = new Intent(context, Task_LocalNotificationReceiver.class);
            intent.setAction(ACTION_LOCAL_NOTIFICATION);
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }
            PendingIntent pi = PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags);
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null && pi != null) {
                alarmManager.cancel(pi);
                pi.cancel();
                Log.d(TAG, "Legacy local notification alarm successfully cancelled.");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error cancelling legacy alarms: " + e.getMessage());
        }
    }
}
