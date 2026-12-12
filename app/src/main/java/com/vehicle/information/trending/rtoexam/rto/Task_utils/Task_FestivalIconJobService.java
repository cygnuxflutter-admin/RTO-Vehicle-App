package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.job.JobParameters;
import android.app.job.JobService;
import android.util.Log;

/**
 * Persisted {@link JobService} that periodically evaluates the cached festival icon config
 * in the background so launcher icon switches still happen reliably even when the app stays closed
 * and OEM battery managers restrict alarms or implicit date-change broadcasts.
 */
public class Task_FestivalIconJobService extends JobService {

    private static final String TAG = "FESTIVAL_ICON";

    @Override
    public boolean onStartJob(JobParameters params) {
        try {
            int jobId = (params != null ? params.getJobId() : -1);
            Log.d(TAG, "JobService triggered (jobId=" + jobId + ")");
            Task_AdLogRecorder.init(getApplicationContext());
            Task_AdLogRecorder.incrementCounter(getApplicationContext(), "bg_process_starts");
            Task_AdLogRecorder.log(TAG, "JobService triggered (jobId=" + jobId + ")");
            Task_FestivalIconManager.applyConfigImmediateIfBackground(getApplicationContext());
            Task_FestivalIconManager.scheduleNextMidnightCheck(getApplicationContext());
        } catch (Throwable t) {
            Log.w(TAG, "Error in Task_FestivalIconJobService: " + t.getMessage());
        }
        return false;
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return false;
    }
}
