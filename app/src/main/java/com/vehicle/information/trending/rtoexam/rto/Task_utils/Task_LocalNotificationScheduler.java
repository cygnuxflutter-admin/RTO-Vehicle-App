package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class Task_LocalNotificationScheduler {

    private static final String TAG = "LocalNotifScheduler";
    public static final String ACTION_LOCAL_NOTIFICATION = "com.vehicle.information.trending.rtoexam.rto.ACTION_LOCAL_NOTIFICATION";
    public static final int REQUEST_CODE = 9901;
    public static final int TEST_REQUEST_CODE = 9902;

    private static final String PREF_NAME = "rto_local_notification_prefs";
    private static final String KEY_NEXT_SCHEDULED_MILLIS = "next_scheduled_millis";

    // Daily notification schedule slots (24-hour format: 9:00 AM, 2:00 PM, 7:30 PM)
    private static final int[][] DAILY_SLOTS = {
            {9, 0},   // 09:00 AM Morning Exam Question / Tip
            {14, 0},  // 02:00 PM Afternoon Fuel Saving / Vehicle Health
            {19, 30}  // 07:30 PM Evening Traffic Rule & Penalty Alert
    };

    /**
     * Schedules the next local notification using AlarmManager (RTC_WAKEUP).
     * Works even if the app process is completely closed/killed!
     */
    public static void scheduleNextNotification(Context context) {
        if (context == null) return;

        long nextTriggerMillis = calculateNextTriggerMillis();
        scheduleAlarm(context, nextTriggerMillis, REQUEST_CODE, false);

        // Record timestamp for tracking
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putLong(KEY_NEXT_SCHEDULED_MILLIS, nextTriggerMillis).apply();

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.getDefault());
        Log.d(TAG, "⏰ Next offline notification scheduled for: " + sdf.format(new Date(nextTriggerMillis)));
    }

    /**
     * Calculates the millisecond timestamp of the next upcoming time slot today or tomorrow.
     */
    private static long calculateNextTriggerMillis() {
        Calendar now = Calendar.getInstance();
        Calendar target = null;

        for (int[] slot : DAILY_SLOTS) {
            Calendar candidate = Calendar.getInstance();
            candidate.set(Calendar.HOUR_OF_DAY, slot[0]);
            candidate.set(Calendar.MINUTE, slot[1]);
            candidate.set(Calendar.SECOND, 0);
            candidate.set(Calendar.MILLISECOND, 0);

            // Add a small buffer (30 seconds) to avoid immediate re-triggers if firing close to the minute
            if (candidate.getTimeInMillis() > now.getTimeInMillis() + 30000) {
                target = candidate;
                break;
            }
        }

        if (target == null) {
            // All slots for today have passed -> Schedule for tomorrow's first slot (09:00 AM)
            target = Calendar.getInstance();
            target.add(Calendar.DAY_OF_YEAR, 1);
            target.set(Calendar.HOUR_OF_DAY, DAILY_SLOTS[0][0]);
            target.set(Calendar.MINUTE, DAILY_SLOTS[0][1]);
            target.set(Calendar.SECOND, 0);
            target.set(Calendar.MILLISECOND, 0);
        }

        return target.getTimeInMillis();
    }

    private static void scheduleAlarm(Context context, long triggerAtMillis, int requestCode, boolean isTest) {
        try {
            Intent intent = new Intent(context, Task_LocalNotificationReceiver.class);
            intent.setAction(ACTION_LOCAL_NOTIFICATION);
            if (isTest) {
                intent.putExtra("IS_TEST", true);
            }

            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                flags |= PendingIntent.FLAG_IMMUTABLE;
            }

            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, flags);
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

            if (alarmManager != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
                    } else {
                        // Safe fallback on Android 12+ if exact alarms are restricted
                        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error scheduling alarm: " + e.getMessage(), e);
        }
    }

    /**
     * Checks if the scheduled notification alarm is currently active.
     */
    public static boolean isAlarmScheduled(Context context) {
        if (context == null) return false;
        Intent intent = new Intent(context, Task_LocalNotificationReceiver.class);
        intent.setAction(ACTION_LOCAL_NOTIFICATION);

        int flags = PendingIntent.FLAG_NO_CREATE;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        boolean exists = PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags) != null;

        // Also check if scheduled time has passed
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        long nextTime = prefs.getLong(KEY_NEXT_SCHEDULED_MILLIS, 0);
        if (exists && nextTime > 0 && nextTime < System.currentTimeMillis()) {
            // Alarm time already passed without triggering (e.g. device was off)
            return false;
        }

        return exists;
    }

    /**
     * Verifies that the scheduled alarm is alive; if not scheduled, schedules it immediately.
     */
    public static void ensureScheduled(Context context) {
        if (!isAlarmScheduled(context)) {
            Log.d(TAG, "Alarm not active -> Scheduling next recurring local notification.");
            scheduleNextNotification(context);
        } else {
            Log.d(TAG, "Local notification alarm is already active and waiting for next slot.");
        }
    }

    /**
     * Quick test trigger: Fires a local notification after delaySeconds (e.g. 5 seconds)
     * even if the app is killed.
     */
    public static void scheduleTestNotification(Context context, int delaySeconds) {
        if (context == null) return;
        long triggerAtMillis = System.currentTimeMillis() + (delaySeconds * 1000L);
        scheduleAlarm(context, triggerAtMillis, TEST_REQUEST_CODE, true);
        Log.d(TAG, "🧪 Test notification scheduled to pop up in " + delaySeconds + " seconds!");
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
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
