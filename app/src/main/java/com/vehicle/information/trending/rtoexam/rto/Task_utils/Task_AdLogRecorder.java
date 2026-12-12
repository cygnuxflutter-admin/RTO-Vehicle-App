package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.MediaStore;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.vehicle.information.trending.rtoexam.rto.MyApplication;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Deque;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Persistent diagnostics & ad/festival-icon log recorder for overnight verification.
 *
 * <p>Flip {@link #ENABLE_DIAGNOSTIC_LOGS} to {@code false} before going live to completely disable
 * file logging, counters, and the in-app log viewer/export UI.</p>
 */
public class Task_AdLogRecorder {

    /** Set to false before final Play Store release build. */
    public static final boolean ENABLE_DIAGNOSTIC_LOGS = true;

    private static final String TAG = "RTO_DIAG_LOG";
    private static final String LOG_FILE_NAME = "rto_diagnostic_logs.txt";
    private static final String PREF_COUNTERS = "rto_diag_counters";
    private static final long MAX_LOG_FILE_BYTES = 1536L * 1024L; // 1.5 MB cap
    private static final long TRIM_TARGET_BYTES = 768L * 1024L;   // Keep latest ~768 KB

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Object FILE_LOCK = new Object();
    private static volatile Context appContext;

    public static void init(Context context) {
        if (!ENABLE_DIAGNOSTIC_LOGS || context == null) return;
        Context ctx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        appContext = ctx;
        int pid = -1;
        try {
            pid = Process.myPid();
        } catch (Throwable ignored) {
        }
        log("LIFECYCLE", "Logger initialized (PID=" + pid + ")");
    }

    public static void incrementCounter(Context context, String key) {
        if (!ENABLE_DIAGNOSTIC_LOGS) return;
        Context ctx = resolveContext(context);
        if (ctx == null || key == null) return;
        IO_EXECUTOR.execute(() -> {
            try {
                SharedPreferences prefs = ctx.getSharedPreferences(PREF_COUNTERS, Context.MODE_PRIVATE);
                int current = prefs.getInt(key, 0);
                prefs.edit().putInt(key, current + 1).apply();
            } catch (Throwable t) {
                Log.w(TAG, "Counter update failed: " + t.getMessage());
            }
        });
    }

    public static void log(String tag, String message) {
        if (!ENABLE_DIAGNOSTIC_LOGS) return;
        final Context ctx = resolveContext(null);
        final String safeTag = (tag != null && !tag.trim().isEmpty()) ? tag.trim() : "APP";
        final String safeMsg = (message != null) ? message : "";
        final String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(new Date());
        int pid = -1;
        try {
            pid = Process.myPid();
        } catch (Throwable ignored) {
        }
        String uiState = "BG";
        try {
            MyApplication app = MyApplication.getInstance();
            if (app != null && app.hasUiStarted()) {
                uiState = "UI";
            }
        } catch (Throwable ignored) {
        }
        final String line = ts + " [" + uiState + "|pid=" + pid + "] [" + safeTag + "] " + safeMsg;

        try {
            Log.d(safeTag, safeMsg);
        } catch (Throwable ignored) {
        }

        if (ctx == null) return;

        IO_EXECUTOR.execute(() -> writeLineLocked(ctx, line));
    }

    private static Context resolveContext(Context candidate) {
        if (candidate != null) {
            Context c = candidate.getApplicationContext() != null ? candidate.getApplicationContext() : candidate;
            appContext = c;
            return c;
        }
        if (appContext != null) return appContext;
        try {
            MyApplication instance = MyApplication.getInstance();
            if (instance != null) {
                appContext = instance.getApplicationContext();
                return appContext;
            }
            GlobalContext gc = GlobalContext.getInstance();
            if (gc != null && gc.getContext() != null) {
                appContext = gc.getContext().getApplicationContext();
                return appContext;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void writeLineLocked(Context ctx, String line) {
        synchronized (FILE_LOCK) {
            try {
                File file = new File(ctx.getFilesDir(), LOG_FILE_NAME);
                trimIfTooLarge(file);
                try (FileOutputStream fos = new FileOutputStream(file, true)) {
                    fos.write((line + "\n").getBytes(StandardCharsets.UTF_8));
                    fos.flush();
                }
            } catch (Throwable t) {
                try {
                    Log.e(TAG, "Failed writing diagnostic log: " + t.getMessage());
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void trimIfTooLarge(File file) {
        if (file == null || !file.exists() || file.length() <= MAX_LOG_FILE_BYTES) return;
        try {
            long skipBytes = Math.max(0L, file.length() - TRIM_TARGET_BYTES);
            byte[] tail;
            try (FileInputStream fis = new FileInputStream(file)) {
                long skipped = fis.skip(skipBytes);
                int remaining = (int) Math.max(0L, file.length() - skipped);
                tail = new byte[remaining];
                int readTotal = 0;
                while (readTotal < remaining) {
                    int r = fis.read(tail, readTotal, remaining - readTotal);
                    if (r < 0) break;
                    readTotal += r;
                }
            }
            String text = new String(tail, StandardCharsets.UTF_8);
            int firstNewline = text.indexOf('\n');
            if (firstNewline >= 0 && firstNewline + 1 < text.length()) {
                text = text.substring(firstNewline + 1);
            }
            String header = "--- LOG TRIMMED AT "
                    + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date())
                    + " ---\n";
            try (FileOutputStream fos = new FileOutputStream(file, false)) {
                fos.write((header + text).getBytes(StandardCharsets.UTF_8));
                fos.flush();
            }
        } catch (Throwable ignored) {
        }
    }

    public static File getLogFile(Context context) {
        if (!ENABLE_DIAGNOSTIC_LOGS || context == null) return null;
        Context ctx = resolveContext(context);
        return ctx != null ? new File(ctx.getFilesDir(), LOG_FILE_NAME) : null;
    }

    public static String getRecentLogs(Context context, int maxLines) {
        if (!ENABLE_DIAGNOSTIC_LOGS || context == null) return "";
        File file = getLogFile(context);
        if (file == null || !file.exists()) return "No logs recorded yet.";
        synchronized (FILE_LOCK) {
            Deque<String> lines = new ArrayDeque<>();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (maxLines > 0 && lines.size() >= maxLines) {
                        lines.removeFirst();
                    }
                    lines.addLast(line);
                }
            } catch (Throwable t) {
                return "Error reading logs: " + t.getMessage();
            }
            if (lines.isEmpty()) return "Log file is empty.";
            StringBuilder sb = new StringBuilder();
            for (String l : lines) {
                sb.append(l).append('\n');
            }
            return sb.toString();
        }
    }

    public static String buildSummaryText(Context context) {
        if (!ENABLE_DIAGNOSTIC_LOGS || context == null) return "";
        Context ctx = resolveContext(context);
        SharedPreferences prefs = ctx.getSharedPreferences(PREF_COUNTERS, Context.MODE_PRIVATE);
        int procStarts = prefs.getInt("process_starts", 0);
        int bgStarts = prefs.getInt("bg_process_starts", 0);
        int sdkInits = prefs.getInt("ad_sdk_inits", 0);
        int bgBlocked = prefs.getInt("ad_bg_blocked", 0);
        int adRequests = prefs.getInt("ad_requests_ui", 0);
        int iconSwitches = prefs.getInt("icon_switches", 0);
        int bgChecks = prefs.getInt("icon_bg_checks", 0);

        String activeAlias = Task_FestivalIconManager.getCurrentEnabledAliasShort(ctx);
        File file = getLogFile(ctx);
        long kb = (file != null && file.exists()) ? Math.max(1L, file.length() / 1024L) : 0L;

        return "Process Starts: " + procStarts + " (BG-only wakes: " + bgStarts + ")\n"
                + "Ad SDK Inits (UI): " + sdkInits + " | Ad Requests (UI): " + adRequests + "\n"
                + "Ad Requests Blocked in BG: " + bgBlocked + "\n"
                + "Icon Checks (BG): " + bgChecks + " | Icon Switches: " + iconSwitches + "\n"
                + "Active Launcher Alias: " + activeAlias + "\n"
                + "Log File Size: " + kb + " KB";
    }

    public static void clearLogs(final Context context) {
        if (!ENABLE_DIAGNOSTIC_LOGS || context == null) return;
        final Context ctx = resolveContext(context);
        IO_EXECUTOR.execute(() -> {
            synchronized (FILE_LOCK) {
                try {
                    File file = new File(ctx.getFilesDir(), LOG_FILE_NAME);
                    if (file.exists()) {
                        //noinspection ResultOfMethodCallIgnored
                        file.delete();
                    }
                    ctx.getSharedPreferences(PREF_COUNTERS, Context.MODE_PRIVATE).edit().clear().apply();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void exportLogFile(final Activity activity) {
        if (!ENABLE_DIAGNOSTIC_LOGS || activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        IO_EXECUTOR.execute(() -> {
            File snapshot = createExportSnapshot(activity);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (snapshot == null || !snapshot.exists()) {
                    Toast.makeText(activity, "No logs available to export yet.", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    Uri uri = FileProvider.getUriForFile(
                            activity,
                            activity.getPackageName() + ".provider",
                            snapshot
                    );
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "RTO App Overnight Diagnostic Logs");
                    shareIntent.putExtra(Intent.EXTRA_TEXT, buildSummaryText(activity));
                    shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    activity.startActivity(Intent.createChooser(shareIntent, "Export RTO Logs"));
                } catch (Throwable t) {
                    Toast.makeText(activity, "Export failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private static File createExportSnapshot(Context context) {
        File source = getLogFile(context);
        if (source == null || !source.exists()) return null;
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File exportFile = new File(context.getCacheDir(), "RTO_Logs_" + stamp + ".txt");
        synchronized (FILE_LOCK) {
            try (FileInputStream fis = new FileInputStream(source);
                 FileOutputStream fos = new FileOutputStream(exportFile, false)) {
                String header = "=== RTO VEHICLE APP DIAGNOSTIC LOGS ===\n"
                        + "Exported: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()) + "\n"
                        + "Device: " + Build.MANUFACTURER + " " + Build.MODEL + " (Android " + Build.VERSION.RELEASE + ", SDK " + Build.VERSION.SDK_INT + ")\n"
                        + buildSummaryText(context) + "\n"
                        + "=======================================\n\n";
                fos.write(header.getBytes(StandardCharsets.UTF_8));
                byte[] buf = new byte[8192];
                int len;
                while ((len = fis.read(buf)) > 0) {
                    fos.write(buf, 0, len);
                }
                fos.flush();
                return exportFile;
            } catch (Throwable t) {
                Log.e(TAG, "Failed creating export snapshot: " + t.getMessage());
                return null;
            }
        }
    }

    private static void saveToDownloads(final Activity activity) {
        if (activity == null) return;
        IO_EXECUTOR.execute(() -> {
            File snapshot = createExportSnapshot(activity);
            String resultMsg;
            if (snapshot == null || !snapshot.exists()) {
                resultMsg = "No logs available to save.";
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                String fileName = snapshot.getName();
                try {
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                    values.put(MediaStore.Downloads.MIME_TYPE, "text/plain");
                    values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    ContentResolver resolver = activity.getContentResolver();
                    Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                    if (uri != null) {
                        try (OutputStream os = resolver.openOutputStream(uri);
                             FileInputStream fis = new FileInputStream(snapshot)) {
                            if (os != null) {
                                byte[] buf = new byte[8192];
                                int len;
                                while ((len = fis.read(buf)) > 0) {
                                    os.write(buf, 0, len);
                                }
                            }
                        }
                        resultMsg = "Saved to Downloads/" + fileName;
                    } else {
                        resultMsg = "Could not create file in Downloads.";
                    }
                } catch (Throwable t) {
                    resultMsg = "Save failed: " + t.getMessage();
                }
            } else {
                resultMsg = "Use Share/Export button on Android 9 or below.";
            }
            final String toastMsg = resultMsg;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    Toast.makeText(activity, toastMsg, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    public static void showDiagnosticsDialog(final Activity activity) {
        if (!ENABLE_DIAGNOSTIC_LOGS || activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        IO_EXECUTOR.execute(() -> {
            final String summary = buildSummaryText(activity);
            final String recent = getRecentLogs(activity, 250);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;

                int pad = Math.round(14 * activity.getResources().getDisplayMetrics().density);
                LinearLayout container = new LinearLayout(activity);
                container.setOrientation(LinearLayout.VERTICAL);
                container.setPadding(pad, pad, pad, pad / 2);

                TextView tvSummary = new TextView(activity);
                tvSummary.setText(summary);
                tvSummary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                tvSummary.setTextColor(Color.parseColor("#0F172A"));
                tvSummary.setBackgroundColor(Color.parseColor("#EFF6FF"));
                tvSummary.setPadding(pad / 2, pad / 2, pad / 2, pad / 2);
                container.addView(tvSummary);

                ScrollView scrollView = new ScrollView(activity);
                LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Math.round(320 * activity.getResources().getDisplayMetrics().density)
                );
                scrollLp.topMargin = pad / 2;
                scrollView.setLayoutParams(scrollLp);
                scrollView.setBackgroundColor(Color.parseColor("#0F172A"));

                TextView tvLogs = new TextView(activity);
                tvLogs.setText(recent);
                tvLogs.setTypeface(Typeface.MONOSPACE);
                tvLogs.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
                tvLogs.setTextColor(Color.parseColor("#E2E8F0"));
                tvLogs.setPadding(pad / 2, pad / 2, pad / 2, pad / 2);
                tvLogs.setTextIsSelectable(true);
                scrollView.addView(tvLogs);
                scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
                container.addView(scrollView);

                LinearLayout extraActions = new LinearLayout(activity);
                extraActions.setOrientation(LinearLayout.HORIZONTAL);
                extraActions.setGravity(Gravity.END);
                LinearLayout.LayoutParams extraLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                extraLp.topMargin = pad / 2;
                extraActions.setLayoutParams(extraLp);

                TextView btnCopy = new TextView(activity);
                btnCopy.setText("📋 Copy Logs");
                btnCopy.setTextColor(Color.parseColor("#1D4ED8"));
                btnCopy.setTypeface(null, Typeface.BOLD);
                btnCopy.setPadding(pad / 2, pad / 3, pad / 2, pad / 3);
                btnCopy.setOnClickListener(v -> {
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("RTO Logs", summary + "\n\n" + recent));
                        Toast.makeText(activity, "Logs copied to clipboard", Toast.LENGTH_SHORT).show();
                    }
                });
                extraActions.addView(btnCopy);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    TextView btnSave = new TextView(activity);
                    btnSave.setText("💾 Save to Downloads");
                    btnSave.setTextColor(Color.parseColor("#15803D"));
                    btnSave.setTypeface(null, Typeface.BOLD);
                    btnSave.setPadding(pad / 2, pad / 3, pad / 2, pad / 3);
                    btnSave.setOnClickListener(v -> saveToDownloads(activity));
                    extraActions.addView(btnSave);
                }

                container.addView(extraActions);

                new AlertDialog.Builder(activity)
                        .setTitle("Overnight Logs (Ads & Icon)")
                        .setView(container)
                        .setPositiveButton("Export / Share .txt", (d, w) -> exportLogFile(activity))
                        .setNeutralButton("Clear Logs", (d, w) -> {
                            clearLogs(activity);
                            Toast.makeText(activity, "Diagnostic logs cleared", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Close", null)
                        .show();
            });
        });
    }
}
