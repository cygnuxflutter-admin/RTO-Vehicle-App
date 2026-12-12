package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * Background receiver that re-evaluates the festival launcher icon whenever the device
 * date changes, time is adjusted, timezone changes, device reboots, or the daily midnight
 * alarm fires — even when the app is closed.
 */
public class Task_FestivalIconReceiver extends BroadcastReceiver {

    private static final String TAG = "FESTIVAL_ICON";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        String action = intent.getAction();
        if (Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_BOOT_COMPLETED.equals(action)
                || "android.intent.action.QUICKBOOT_POWERON".equals(action)
                || "com.htc.intent.action.QUICKBOOT_POWERON".equals(action)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
                || Task_FestivalIconManager.ACTION_CHECK_FESTIVAL_ICON.equals(action)) {
            Log.d(TAG, "Background trigger received: " + action);
            Task_AdLogRecorder.init(context);
            Task_AdLogRecorder.incrementCounter(context, "bg_process_starts");
            Task_AdLogRecorder.log(TAG, "Receiver trigger: " + action);
            Task_FestivalIconManager.applyConfigImmediateIfBackground(context);
            Task_FestivalIconManager.scheduleNextMidnightCheck(context);
        }
    }
}
