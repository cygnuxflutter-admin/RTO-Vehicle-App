package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.Application;
import android.app.PendingIntent;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Manages automatic festival-based Android launcher icon switching via activity-alias
 * components driven by the Firebase Remote Config parameter {@code app_festival_config}.
 *
 * <p>When the app is open in the foreground, alias changes are deferred until {@link Lifecycle.Event#ON_STOP}
 * so disabling the active launcher alias never kills or closes the foreground UI. When triggered from a
 * background broadcast (date change, time change, midnight alarm, or reboot) while the app is closed,
 * the icon switches immediately in the background.</p>
 */
public final class Task_FestivalIconManager {

    private static final String TAG = "FESTIVAL_ICON";
    private static final String PREF_CACHED_FESTIVAL_JSON = "cached_festival_config_json";
    private static final int MIDNIGHT_ALARM_REQUEST_CODE = 74021;
    private static final int JOB_ID_MIDNIGHT_WINDOW = 74022;
    private static final int JOB_ID_PERIODIC_CHECK = 74023;
    private static final long PERIODIC_CHECK_INTERVAL_MS = TimeUnit.MINUTES.toMillis(30);
    private static final long MIDNIGHT_JOB_FLEX_MS = TimeUnit.MINUTES.toMillis(15);

    public static final String ACTION_CHECK_FESTIVAL_ICON =
            "com.vehicle.information.trending.rtoexam.rto.ACTION_CHECK_FESTIVAL_ICON";

    public static final String FESTIVAL_DEFAULT = "default";
    public static final String FESTIVAL_CHRISTMAS = "christmas";
    public static final String FESTIVAL_NEWYEAR = "newyear";
    public static final String FESTIVAL_UTTARAYAN = "uttarayan";
    public static final String FESTIVAL_HOLI = "holi";
    public static final String FESTIVAL_REPUBLIC_DAY = "republic_day";
    public static final String FESTIVAL_INDEPENDENCE_DAY = "independence_day";
    public static final String FESTIVAL_MAHA_SHIVARATRI = "maha_shivaratri";
    public static final String FESTIVAL_RAKSHA_BANDHAN = "raksha_bandhan";
    public static final String FESTIVAL_KRISHNA_JANMASHTAMI = "krishna_janmashtami";
    public static final String FESTIVAL_NAVRATRI = "navratri";
    public static final String FESTIVAL_DUSSEHRA = "dussehra";
    public static final String FESTIVAL_DHANTERAS = "dhanteras";
    public static final String FESTIVAL_KALI_CHAUDAS = "kali_chaudas";
    public static final String FESTIVAL_DIWALI = "diwali";

    public static final String DEFAULT_CONFIG_JSON =
            "{\"enabled\":true,\"festivals\":["
                    + "{\"festival\":\"christmas\",\"start_date\":\"2026-12-22\",\"end_date\":\"2026-12-27\"},"
                    + "{\"festival\":\"newyear\",\"start_date\":\"2026-12-30\",\"end_date\":\"2027-01-03\"},"
                    + "{\"festival\":\"uttarayan\",\"start_date\":\"2027-01-12\",\"end_date\":\"2027-01-16\"},"
                    + "{\"festival\":\"republic_day\",\"start_date\":\"2027-01-24\",\"end_date\":\"2027-01-27\"},"
                    + "{\"festival\":\"maha_shivaratri\",\"start_date\":\"2027-03-04\",\"end_date\":\"2027-03-07\"},"
                    + "{\"festival\":\"holi\",\"start_date\":\"2027-03-20\",\"end_date\":\"2027-03-24\"},"
                    + "{\"festival\":\"independence_day\",\"start_date\":\"2027-08-13\",\"end_date\":\"2027-08-15\"},"
                    + "{\"festival\":\"raksha_bandhan\",\"start_date\":\"2027-08-16\",\"end_date\":\"2027-08-18\"},"
                    + "{\"festival\":\"krishna_janmashtami\",\"start_date\":\"2027-08-23\",\"end_date\":\"2027-08-26\"},"
                    + "{\"festival\":\"navratri\",\"start_date\":\"2027-09-30\",\"end_date\":\"2027-10-07\"},"
                    + "{\"festival\":\"dussehra\",\"start_date\":\"2027-10-08\",\"end_date\":\"2027-10-10\"},"
                    + "{\"festival\":\"dhanteras\",\"start_date\":\"2027-10-26\",\"end_date\":\"2027-10-27\"},"
                    + "{\"festival\":\"kali_chaudas\",\"start_date\":\"2027-10-28\",\"end_date\":\"2027-10-28\"},"
                    + "{\"festival\":\"diwali\",\"start_date\":\"2027-10-29\",\"end_date\":\"2027-11-02\"},"
                    + "{\"festival\":\"christmas\",\"start_date\":\"2027-12-22\",\"end_date\":\"2027-12-27\"}"
                    + "]}";

    private static final String ALIAS_PREFIX = "com.vehicle.information.trending.rtoexam.rto.";
    static final String ALIAS_DEFAULT = ALIAS_PREFIX + "LauncherDefault";

    private static final Map<String, String> FESTIVAL_ALIAS_MAP;

    private static Context appContext;
    private static boolean observerRegistered = false;
    private static boolean activityTrackerRegistered = false;
    private static int startedActivityCount = 0;
    private static String pendingFestivalId = null;

    static {
        Map<String, String> map = new LinkedHashMap<>();
        map.put(FESTIVAL_DEFAULT, ALIAS_DEFAULT);
        map.put(FESTIVAL_CHRISTMAS, ALIAS_PREFIX + "LauncherChristmas");
        map.put(FESTIVAL_NEWYEAR, ALIAS_PREFIX + "LauncherNewYear");
        map.put(FESTIVAL_UTTARAYAN, ALIAS_PREFIX + "LauncherUttarayan");
        map.put(FESTIVAL_HOLI, ALIAS_PREFIX + "LauncherHoli");
        map.put(FESTIVAL_REPUBLIC_DAY, ALIAS_PREFIX + "LauncherRepublicDay");
        map.put(FESTIVAL_INDEPENDENCE_DAY, ALIAS_PREFIX + "LauncherIndependenceDay");
        map.put(FESTIVAL_MAHA_SHIVARATRI, ALIAS_PREFIX + "LauncherMahaShivaratri");
        map.put(FESTIVAL_RAKSHA_BANDHAN, ALIAS_PREFIX + "LauncherRakshaBandhan");
        map.put(FESTIVAL_KRISHNA_JANMASHTAMI, ALIAS_PREFIX + "LauncherKrishnaJanmashtami");
        map.put(FESTIVAL_NAVRATRI, ALIAS_PREFIX + "LauncherNavratri");
        map.put(FESTIVAL_DUSSEHRA, ALIAS_PREFIX + "LauncherDussehra");
        map.put(FESTIVAL_DHANTERAS, ALIAS_PREFIX + "LauncherDhanteras");
        map.put(FESTIVAL_KALI_CHAUDAS, ALIAS_PREFIX + "LauncherKaliChaudas");
        map.put(FESTIVAL_DIWALI, ALIAS_PREFIX + "LauncherDiwali");
        FESTIVAL_ALIAS_MAP = Collections.unmodifiableMap(map);
    }

    interface ComponentController {
        boolean isAliasEnabled(String aliasName);
        void setAliasEnabled(String aliasName, boolean enabled);
    }

    private Task_FestivalIconManager() {
    }

    /**
     * Parses {@code app_festival_config} JSON using today's local date and schedules
     * the launcher icon switch to run safely when the app moves to background ({@code ON_STOP}).
     */
    public static synchronized void applyConfig(Context context, String configJson) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        appContext = appCtx;
        ensureActivityTracker(appCtx);
        ensureLifecycleObserver();
        scheduleNextMidnightCheck(appCtx);

        String todayStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String resolvedFestival = resolveActiveFestival(configJson, todayStr);
        PackageManager pm = appCtx.getPackageManager();
        if (pm == null) return;
        boolean scheduled = scheduleSwitchIfNeeded(resolvedFestival, new AndroidComponentController(pm, appCtx.getPackageName()));
        Task_AdLogRecorder.log(TAG, "applyConfig date=" + todayStr + " resolved=" + resolvedFestival + " switchNeeded=" + scheduled);
    }

    /**
     * Evaluates the cached festival configuration when woken by a system date/time/boot broadcast
     * or daily midnight alarm. If the app UI is closed ({@code startedActivityCount == 0}),
     * switches the launcher icon immediately; otherwise defers until {@code ON_STOP}.
     */
    public static synchronized void applyConfigImmediateIfBackground(Context context) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        appContext = appCtx;
        ensureActivityTracker(appCtx);
        ensureLifecycleObserver();

        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(appCtx);
        String configJson = prefs.getString(PREF_CACHED_FESTIVAL_JSON, DEFAULT_CONFIG_JSON);
        String todayStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String resolvedFestival = resolveActiveFestival(configJson, todayStr);

        PackageManager pm = appCtx.getPackageManager();
        if (pm == null) return;
        boolean inFg = startedActivityCount > 0;
        boolean changed = applyOrDeferSwitch(resolvedFestival, inFg, new AndroidComponentController(pm, appCtx.getPackageName()));
        Task_AdLogRecorder.incrementCounter(appCtx, "icon_bg_checks");
        Task_AdLogRecorder.log(TAG, "BG check date=" + todayStr + " resolved=" + resolvedFestival + " inForeground=" + inFg + " switchedOrDeferred=" + changed);
    }

    static synchronized boolean applyOrDeferSwitch(String festivalId,
                                                   boolean isAppInForeground,
                                                   ComponentController controller) {
        if (controller == null) return false;
        if (isAppInForeground) {
            return scheduleSwitchIfNeeded(festivalId, controller);
        }
        pendingFestivalId = null;
        return switchToFestival(festivalId, controller);
    }

    /**
     * Schedules a daily wakeup slightly after local midnight (00:01) via {@link AlarmManager}
     * (using exact alarms when permitted) plus persisted {@link JobScheduler} jobs so expired or
     * newly active festivals switch even if the app stays closed or OEMs throttle broadcasts.
     */
    public static void scheduleNextMidnightCheck(Context context) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        long now = System.currentTimeMillis();
        long triggerAt = computeNextMidnightTriggerMillis(now);

        try {
            AlarmManager am = (AlarmManager) appCtx.getSystemService(Context.ALARM_SERVICE);
            if (am != null) {
                Intent intent = new Intent(appCtx, Task_FestivalIconReceiver.class);
                intent.setAction(ACTION_CHECK_FESTIVAL_ICON);
                int flags = PendingIntent.FLAG_UPDATE_CURRENT;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    flags |= PendingIntent.FLAG_IMMUTABLE;
                }
                PendingIntent pi = PendingIntent.getBroadcast(appCtx, MIDNIGHT_ALARM_REQUEST_CODE, intent, flags);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (am.canScheduleExactAlarms()) {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
                    } else {
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
                } else {
                    am.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pi);
                }
            }
        } catch (SecurityException se) {
            try {
                AlarmManager am = (AlarmManager) appCtx.getSystemService(Context.ALARM_SERVICE);
                if (am != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    Intent intent = new Intent(appCtx, Task_FestivalIconReceiver.class);
                    intent.setAction(ACTION_CHECK_FESTIVAL_ICON);
                    int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
                    PendingIntent pi = PendingIntent.getBroadcast(appCtx, MIDNIGHT_ALARM_REQUEST_CODE, intent, flags);
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
                }
            } catch (Exception ignored) {
            }
        } catch (Exception e) {
            try {
                Log.w(TAG, "Failed scheduling midnight festival check: " + e.getMessage());
            } catch (Throwable ignored) {
            }
        }

        scheduleMidnightJob(appCtx, Math.max(0L, triggerAt - now));
        ensurePeriodicJobScheduled(appCtx);
    }

    static long computeNextMidnightTriggerMillis(long nowMillis) {
        Calendar nextMidnight = Calendar.getInstance();
        nextMidnight.setTimeInMillis(nowMillis);
        nextMidnight.add(Calendar.DAY_OF_YEAR, 1);
        nextMidnight.set(Calendar.HOUR_OF_DAY, 0);
        nextMidnight.set(Calendar.MINUTE, 1);
        nextMidnight.set(Calendar.SECOND, 0);
        nextMidnight.set(Calendar.MILLISECOND, 0);
        return nextMidnight.getTimeInMillis();
    }

    private static void scheduleMidnightJob(Context appCtx, long delayMillis) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) return;
        try {
            JobScheduler scheduler = (JobScheduler) appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (scheduler == null) return;
            ComponentName service = new ComponentName(appCtx, Task_FestivalIconJobService.class);
            JobInfo job = new JobInfo.Builder(JOB_ID_MIDNIGHT_WINDOW, service)
                    .setMinimumLatency(delayMillis)
                    .setOverrideDeadline(delayMillis + MIDNIGHT_JOB_FLEX_MS)
                    .setPersisted(true)
                    .build();
            scheduler.schedule(job);
        } catch (Exception e) {
            try {
                Log.w(TAG, "Failed scheduling midnight JobService: " + e.getMessage());
            } catch (Throwable ignored) {
            }
        }
    }

    private static void ensurePeriodicJobScheduled(Context appCtx) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) return;
        try {
            JobScheduler scheduler = (JobScheduler) appCtx.getSystemService(Context.JOB_SCHEDULER_SERVICE);
            if (scheduler == null || isJobScheduled(scheduler, JOB_ID_PERIODIC_CHECK)) {
                return;
            }
            ComponentName service = new ComponentName(appCtx, Task_FestivalIconJobService.class);
            JobInfo.Builder builder = new JobInfo.Builder(JOB_ID_PERIODIC_CHECK, service)
                    .setPersisted(true);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                builder.setPeriodic(PERIODIC_CHECK_INTERVAL_MS, TimeUnit.MINUTES.toMillis(10));
            } else {
                builder.setPeriodic(PERIODIC_CHECK_INTERVAL_MS);
            }
            scheduler.schedule(builder.build());
        } catch (Exception e) {
            try {
                Log.w(TAG, "Failed scheduling periodic JobService: " + e.getMessage());
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean isJobScheduled(JobScheduler scheduler, int jobId) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return scheduler.getPendingJob(jobId) != null;
        }
        List<JobInfo> pending = scheduler.getAllPendingJobs();
        if (pending == null) return false;
        for (JobInfo info : pending) {
            if (info != null && info.getId() == jobId) {
                return true;
            }
        }
        return false;
    }

    static synchronized boolean scheduleSwitchIfNeeded(String festivalId, ComponentController controller) {
        if (controller == null) return false;
        if (isSwitchNeeded(festivalId, controller)) {
            pendingFestivalId = festivalId;
            try {
                Log.d(TAG, "Scheduled launcher icon switch to festival='" + festivalId + "' on background (ON_STOP)");
                Task_AdLogRecorder.log(TAG, "Deferred icon switch to '" + festivalId + "' until ON_STOP");
            } catch (Throwable ignored) {
            }
            return true;
        }
        pendingFestivalId = null;
        return false;
    }

    static synchronized boolean applyPendingSwitch(ComponentController controller) {
        if (pendingFestivalId == null || controller == null) {
            return false;
        }
        String target = pendingFestivalId;
        pendingFestivalId = null;
        return switchToFestival(target, controller);
    }

    static synchronized String getPendingFestivalIdForTests() {
        return pendingFestivalId;
    }

    static synchronized void clearPendingForTests() {
        pendingFestivalId = null;
    }

    private static void ensureActivityTracker(Context appCtx) {
        if (activityTrackerRegistered) return;
        if (appCtx instanceof Application) {
            activityTrackerRegistered = true;
            ((Application) appCtx).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}
                @Override public void onActivityStarted(@NonNull Activity activity) {
                    synchronized (Task_FestivalIconManager.class) {
                        startedActivityCount++;
                    }
                }
                @Override public void onActivityResumed(@NonNull Activity activity) {}
                @Override public void onActivityPaused(@NonNull Activity activity) {}
                @Override public void onActivityStopped(@NonNull Activity activity) {
                    synchronized (Task_FestivalIconManager.class) {
                        if (startedActivityCount > 0) {
                            startedActivityCount--;
                        }
                    }
                }
                @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}
                @Override public void onActivityDestroyed(@NonNull Activity activity) {}
            });
        }
    }

    private static void ensureLifecycleObserver() {
        if (observerRegistered) return;
        observerRegistered = true;
        Runnable registerTask = () -> {
            try {
                ProcessLifecycleOwner.get().getLifecycle().addObserver(new LifecycleEventObserver() {
                    @Override
                    public void onStateChanged(@NonNull LifecycleOwner source, @NonNull Lifecycle.Event event) {
                        if (event == Lifecycle.Event.ON_START) {
                            recheckCachedConfigOnForeground();
                        } else if (event == Lifecycle.Event.ON_STOP) {
                            onAppBackgrounded();
                        }
                    }
                });
            } catch (Throwable t) {
                observerRegistered = false;
                try {
                    Log.w(TAG, "Could not attach ProcessLifecycleOwner observer: " + t.getMessage());
                } catch (Throwable ignored) {
                }
            }
        };
        Looper mainLooper = Looper.getMainLooper();
        if (mainLooper != null && Looper.myLooper() != mainLooper) {
            new Handler(mainLooper).post(registerTask);
        } else {
            registerTask.run();
        }
    }

    private static synchronized void recheckCachedConfigOnForeground() {
        if (appContext == null) return;
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(appContext);
        String configJson = prefs.getString(PREF_CACHED_FESTIVAL_JSON, DEFAULT_CONFIG_JSON);
        String todayStr = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        String resolvedFestival = resolveActiveFestival(configJson, todayStr);
        PackageManager pm = appContext.getPackageManager();
        if (pm == null) return;
        scheduleSwitchIfNeeded(resolvedFestival, new AndroidComponentController(pm, appContext.getPackageName()));
        scheduleNextMidnightCheck(appContext);
    }

    private static synchronized void onAppBackgrounded() {
        if (appContext == null || pendingFestivalId == null) return;
        PackageManager pm = appContext.getPackageManager();
        if (pm == null) return;
        applyPendingSwitch(new AndroidComponentController(pm, appContext.getPackageName()));
    }

    private static boolean isSwitchNeeded(String festivalId, ComponentController controller) {
        String targetAlias = getAliasForFestival(festivalId);
        if (!controller.isAliasEnabled(targetAlias)) {
            return true;
        }
        for (String alias : FESTIVAL_ALIAS_MAP.values()) {
            if (!alias.equals(targetAlias) && controller.isAliasEnabled(alias)) {
                return true;
            }
        }
        return false;
    }

    static boolean switchToFestival(String festivalId, ComponentController controller) {
        if (controller == null) return false;
        String targetAlias = getAliasForFestival(festivalId);

        boolean targetAlreadyEnabled = controller.isAliasEnabled(targetAlias);
        boolean othersAllDisabled = true;
        for (String alias : FESTIVAL_ALIAS_MAP.values()) {
            if (!alias.equals(targetAlias) && controller.isAliasEnabled(alias)) {
                othersAllDisabled = false;
                break;
            }
        }

        if (targetAlreadyEnabled && othersAllDisabled) {
            return false;
        }

        // Enable target alias first so there is never a moment without a launcher icon
        if (!targetAlreadyEnabled) {
            controller.setAliasEnabled(targetAlias, true);
        }

        // Disable every other enabled alias so duplicate launcher icons never appear
        for (String alias : FESTIVAL_ALIAS_MAP.values()) {
            if (!alias.equals(targetAlias) && controller.isAliasEnabled(alias)) {
                controller.setAliasEnabled(alias, false);
            }
        }

        try {
            Log.d(TAG, "Switched launcher icon to festival='" + festivalId + "' (" + targetAlias + ")");
            if (appContext != null) {
                Task_AdLogRecorder.incrementCounter(appContext, "icon_switches");
            }
            Task_AdLogRecorder.log(TAG, "SWITCHED launcher icon -> festival='" + festivalId + "' (" + targetAlias + ")");
        } catch (Throwable ignored) {
        }
        return true;
    }

    /**
     * Resolves which festival identifier should be active for {@code todayYyyyMmDd}.
     * Falls back to {@link #FESTIVAL_DEFAULT} if disabled, invalid, unknown, or outside date bounds.
     */
    public static String resolveActiveFestival(String configJson, String todayYyyyMmDd) {
        if (configJson == null || configJson.trim().isEmpty() || !isValidYyyyMmDd(todayYyyyMmDd)) {
            return FESTIVAL_DEFAULT;
        }
        try {
            JsonElement parsed = JsonParser.parseString(configJson.trim());
            if (parsed == null || !parsed.isJsonObject()) {
                return FESTIVAL_DEFAULT;
            }
            JsonObject obj = parsed.getAsJsonObject();

            JsonElement enabledEl = obj.get("enabled");
            if (enabledEl == null || !enabledEl.isJsonPrimitive() || !enabledEl.getAsJsonPrimitive().isBoolean()
                    || !enabledEl.getAsBoolean()) {
                return FESTIVAL_DEFAULT;
            }

            // 1. Multi-festival schedule format: {"enabled":true,"festivals":[...]}
            JsonElement listEl = obj.get("festivals");
            if (listEl != null && listEl.isJsonArray()) {
                JsonArray arr = listEl.getAsJsonArray();
                for (int i = 0; i < arr.size(); i++) {
                    JsonElement itemEl = arr.get(i);
                    if (itemEl == null || !itemEl.isJsonObject()) continue;
                    JsonObject item = itemEl.getAsJsonObject();
                    JsonElement itemEnabled = item.get("enabled");
                    if (itemEnabled != null && itemEnabled.isJsonPrimitive()
                            && itemEnabled.getAsJsonPrimitive().isBoolean()
                            && !itemEnabled.getAsBoolean()) {
                        continue;
                    }
                    String matched = matchSingleFestivalObject(item, todayYyyyMmDd);
                    if (!FESTIVAL_DEFAULT.equals(matched)) {
                        return matched;
                    }
                }
                return FESTIVAL_DEFAULT;
            }

            // 2. Single-festival format: {"enabled":true,"festival":"diwali","start_date":"...","end_date":"..."}
            return matchSingleFestivalObject(obj, todayYyyyMmDd);
        } catch (Exception e) {
            try {
                Log.w(TAG, "Invalid festival config JSON, falling back to default: " + e.getMessage());
            } catch (Throwable ignored) {
            }
            return FESTIVAL_DEFAULT;
        }
    }

    private static String matchSingleFestivalObject(JsonObject obj, String todayYyyyMmDd) {
        if (obj == null) return FESTIVAL_DEFAULT;
        JsonElement festEl = obj.get("festival");
        if (festEl == null || !festEl.isJsonPrimitive()) {
            return FESTIVAL_DEFAULT;
        }
        String festival = festEl.getAsString();
        if (festival == null) {
            return FESTIVAL_DEFAULT;
        }
        festival = festival.trim().toLowerCase(Locale.US);
        if (FESTIVAL_DEFAULT.equals(festival) || !FESTIVAL_ALIAS_MAP.containsKey(festival)) {
            return FESTIVAL_DEFAULT;
        }

        String startDate = getOptionalTrimmedString(obj, "start_date");
        String endDate = getOptionalTrimmedString(obj, "end_date");
        if (!isValidYyyyMmDd(startDate) || !isValidYyyyMmDd(endDate)) {
            return FESTIVAL_DEFAULT;
        }
        if (startDate.compareTo(endDate) > 0) {
            return FESTIVAL_DEFAULT;
        }

        if (todayYyyyMmDd.compareTo(startDate) >= 0 && todayYyyyMmDd.compareTo(endDate) <= 0) {
            return festival;
        }
        return FESTIVAL_DEFAULT;
    }

    private static String getOptionalTrimmedString(JsonObject obj, String key) {
        JsonElement el = obj.get(key);
        if (el == null || !el.isJsonPrimitive()) return "";
        String val = el.getAsString();
        return val != null ? val.trim() : "";
    }

    /**
     * Returns the manifest {@code activity-alias} class name for a festival ID,
     * falling back to {@link #ALIAS_DEFAULT} if unrecognized.
     */
    public static String getAliasForFestival(String festivalId) {
        if (festivalId == null) return ALIAS_DEFAULT;
        String normalized = festivalId.trim().toLowerCase(Locale.US);
        String alias = FESTIVAL_ALIAS_MAP.get(normalized);
        return alias != null ? alias : ALIAS_DEFAULT;
    }

    public static Map<String, String> getSupportedFestivalAliases() {
        return FESTIVAL_ALIAS_MAP;
    }

    public static String getCurrentEnabledAliasShort(Context context) {
        if (context == null) return "unknown";
        try {
            PackageManager pm = context.getPackageManager();
            if (pm == null) return "unknown";
            AndroidComponentController controller = new AndroidComponentController(pm, context.getPackageName());
            for (Map.Entry<String, String> entry : FESTIVAL_ALIAS_MAP.entrySet()) {
                if (controller.isAliasEnabled(entry.getValue())) {
                    return entry.getKey() + " (" + entry.getValue().replace(ALIAS_PREFIX, "") + ")";
                }
            }
        } catch (Throwable ignored) {
        }
        return "none";
    }

    static boolean isValidYyyyMmDd(String dateStr) {
        if (dateStr == null) return false;
        String trimmed = dateStr.trim();
        if (trimmed.length() != 10) return false;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdf.setLenient(false);
        try {
            Date parsed = sdf.parse(trimmed);
            return parsed != null && trimmed.equals(sdf.format(parsed));
        } catch (ParseException e) {
            return false;
        }
    }

    private static final class AndroidComponentController implements ComponentController {
        private final PackageManager pm;
        private final String packageName;

        AndroidComponentController(PackageManager pm, String packageName) {
            this.pm = pm;
            this.packageName = packageName;
        }

        @Override
        public boolean isAliasEnabled(String aliasName) {
            try {
                int state = pm.getComponentEnabledSetting(new ComponentName(packageName, aliasName));
                if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                    return true;
                }
                if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                        || state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
                        || state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED) {
                    return false;
                }
                return ALIAS_DEFAULT.equals(aliasName);
            } catch (Exception e) {
                Log.w(TAG, "Failed reading component state for " + aliasName + ": " + e.getMessage());
                return ALIAS_DEFAULT.equals(aliasName);
            }
        }

        @Override
        public void setAliasEnabled(String aliasName, boolean enabled) {
            try {
                pm.setComponentEnabledSetting(
                        new ComponentName(packageName, aliasName),
                        enabled ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                );
            } catch (Exception e) {
                Log.e(TAG, "Failed updating component state for " + aliasName + ": " + e.getMessage(), e);
            }
        }
    }
}
