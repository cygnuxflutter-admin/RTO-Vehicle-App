package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class Task_BootReceiver extends BroadcastReceiver {

    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null) return;

        String action = intent.getAction();
        Log.d(TAG, "System broadcast received: " + action);

        if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                || "android.intent.action.QUICKBOOT_POWERON".equals(action)
                || "com.htc.intent.action.QUICKBOOT_POWERON".equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {

            // Ensure any legacy alarms remain cancelled
            Task_AdLogRecorder.init(context);
            Task_AdLogRecorder.incrementCounter(context, "bg_process_starts");
            Task_AdLogRecorder.log("BOOT_RECEIVER", "Boot/Package broadcast received: " + action);
            Task_LocalNotificationScheduler.cancelAll(context);
            Task_FestivalIconManager.applyConfigImmediateIfBackground(context);
            Task_FestivalIconManager.scheduleNextMidnightCheck(context);
        }
    }
}
