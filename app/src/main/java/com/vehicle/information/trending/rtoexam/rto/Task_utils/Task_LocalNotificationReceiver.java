package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class Task_LocalNotificationReceiver extends BroadcastReceiver {

    private static final String TAG = "LocalNotifReceiver";
    public static final String CHANNEL_ID = "rto_daily_tips_channel";
    public static final String EXTRA_TARGET_TYPE = "EXTRA_TARGET_TYPE";
    public static final String EXTRA_FROM_NOTIFICATION = "EXTRA_FROM_NOTIFICATION";

    @Override
    public void onReceive(Context context, Intent intent) {
        // Daily recurring offline notifications have been decommissioned.
        // Cleanly cancel any old scheduled alarms and exit without posting notifications or scheduling next.
        try {
            Log.d(TAG, "Cancelling legacy alarm and exiting.");
            Task_LocalNotificationScheduler.cancelAll(context);
        } catch (Exception ignored) {}
    }
}
