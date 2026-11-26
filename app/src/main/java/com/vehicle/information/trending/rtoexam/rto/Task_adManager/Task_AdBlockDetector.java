package com.vehicle.information.trending.rtoexam.rto.Task_adManager;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Intelligent detector for active Ad Blockers on Android:
 * 1. Private DNS ad-blockers (AdGuard, NextDNS, Pi-hole, Mullvad, ControlD, etc.)
 * 2. Ad-filtering VPN services (Blokada, AdGuard VPN, DNS66, RethinkDNS, etc.)
 * 3. DNS sinkholes (0.0.0.0, 127.0.0.1, NXDOMAIN for Google/AdMob ad hosts)
 * 4. Root /etc/hosts ad blocks (AdAway)
 * 5. Direct HTTP ad script reachability tests
 */
public class Task_AdBlockDetector {

    private static final String TAG = "Task_AdBlockDetector";

    private static final String[] KNOWN_ADBLOCK_KEYWORDS = {
            "adguard",
            "nextdns",
            "adblock",
            "pi-hole",
            "pihole",
            "controld",
            "mullvad",
            "ahadns",
            "dnsforge",
            "cleanbrowsing",
            "adaway",
            "anti-ad",
            "blocker"
    };

    private static final String[] KNOWN_ADBLOCK_PACKAGES = {
            "com.adguard.android",
            "com.adguard.android.contentblocker",
            "org.blokada.alarm.dns.vpn",
            "org.blokada.origin.alarm",
            "org.blokada.fem.fdroid",
            "org.jak_linux.dns66",
            "com.celzero.bravedns",
            "org.adaway",
            "de.hu.personaldnsfilter",
            "eu.faircode.netguard"
    };

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static Boolean sCachedResult = null;
    private static long sLastCheckTime = 0;
    private static final long CACHE_DURATION_MS = 10000; // 10 seconds cache

    public interface AdBlockCheckListener {
        void onCheckResult(boolean isBlocked);
    }

    /**
     * Clear cached ad blocker detection result
     */
    public static void clearCache() {
        sCachedResult = null;
        sLastCheckTime = 0;
    }

    /**
     * Check if ad blocker is active (asynchronously)
     */
    public static void checkAdBlocker(Context context, boolean forceCheck, AdBlockCheckListener listener) {
        if (context == null) {
            if (listener != null) listener.onCheckResult(false);
            return;
        }

        // 1. Check if Ads or AdBlock detection are disabled via Remote Config
        try {
            Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(context);
            if (!rc.isAdsGloballyEnabled() || !rc.isAdBlockDetectionEnabled()) {
                if (listener != null) listener.onCheckResult(false);
                return;
            }
        } catch (Exception ignored) {
        }

        // 2. Check if internet is available
        if (!isNetworkConnected(context)) {
            // General connection loss is handled by No-Internet dialog
            if (listener != null) listener.onCheckResult(false);
            return;
        }

        // 3. Return cached result if valid and not forced
        long now = System.currentTimeMillis();
        if (!forceCheck && sCachedResult != null && (now - sLastCheckTime < CACHE_DURATION_MS)) {
            if (listener != null) listener.onCheckResult(sCachedResult);
            return;
        }

        // 4. Fast synchronous checks (0ms latency)
        if (isPrivateDnsAdBlocking(context)) {
            sCachedResult = true;
            sLastCheckTime = now;
            if (listener != null) listener.onCheckResult(true);
            return;
        }

        if (isVpnAdBlockerActive(context)) {
            sCachedResult = true;
            sLastCheckTime = now;
            if (listener != null) listener.onCheckResult(true);
            return;
        }

        if (isHostsFileBlocking()) {
            sCachedResult = true;
            sLastCheckTime = now;
            if (listener != null) listener.onCheckResult(true);
            return;
        }

        // 5. Deep network check (DNS sinkhole & HTTP reachability) on background thread
        EXECUTOR.execute(() -> {
            boolean blocked = checkDeepNetworkBlock();
            sCachedResult = blocked;
            sLastCheckTime = System.currentTimeMillis();
            MAIN_HANDLER.post(() -> {
                if (listener != null) {
                    listener.onCheckResult(blocked);
                }
            });
        });
    }

    /**
     * Synchronous check for immediate indicators (Private DNS, VPN app, Hosts)
     */
    public static boolean isAdBlockerActiveQuick(Context context) {
        if (context == null || !isNetworkConnected(context)) return false;
        try {
            Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(context);
            if (!rc.isAdsGloballyEnabled() || !rc.isAdBlockDetectionEnabled()) {
                return false;
            }
        } catch (Exception ignored) {
        }

        return isPrivateDnsAdBlocking(context) || isVpnAdBlockerActive(context) || isHostsFileBlocking();
    }

    /**
     * Check if Android 9+ Private DNS is set to a known ad-blocking provider
     */
    public static boolean isPrivateDnsAdBlocking(Context context) {
        if (context == null) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
                if (cm != null) {
                    Network activeNetwork = cm.getActiveNetwork();
                    if (activeNetwork != null) {
                        LinkProperties lp = cm.getLinkProperties(activeNetwork);
                        if (lp != null) {
                            String dns = lp.getPrivateDnsServerName();
                            if (dns != null && !dns.trim().isEmpty()) {
                                String lower = dns.toLowerCase(Locale.ROOT);
                                for (String keyword : KNOWN_ADBLOCK_KEYWORDS) {
                                    if (lower.contains(keyword)) {
                                        Log.w(TAG, "AdBlocker detected via Private DNS hostname: " + dns);
                                        return true;
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Private DNS check error: " + e.getMessage());
            }
        }
        return false;
    }

    /**
     * Check if an active VPN is running alongside an installed AdBlock app
     */
    public static boolean isVpnAdBlockerActive(Context context) {
        if (context == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;

            boolean isVpn = false;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network activeNetwork = cm.getActiveNetwork();
                if (activeNetwork != null) {
                    NetworkCapabilities caps = cm.getNetworkCapabilities(activeNetwork);
                    if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) {
                        isVpn = true;
                    }
                }
            }

            if (!isVpn) return false;

            PackageManager pm = context.getPackageManager();
            for (String pkg : KNOWN_ADBLOCK_PACKAGES) {
                try {
                    pm.getPackageInfo(pkg, 0);
                    Log.w(TAG, "AdBlocker detected: active VPN + installed package: " + pkg);
                    return true;
                } catch (PackageManager.NameNotFoundException ignored) {
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "VPN Adblock check error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Check if system hosts file has entries sinkholing ad domains
     */
    public static boolean isHostsFileBlocking() {
        String[] hostsPaths = {"/system/etc/hosts", "/etc/hosts"};
        for (String path : hostsPaths) {
            File file = new File(path);
            if (file.exists() && file.canRead()) {
                BufferedReader reader = null;
                try {
                    reader = new BufferedReader(new FileReader(file));
                    String line;
                    int count = 0;
                    while ((line = reader.readLine()) != null && count < 500) {
                        line = line.trim().toLowerCase(Locale.ROOT);
                        if (line.startsWith("#")) continue;
                        count++;
                        if ((line.contains("127.0.0.1") || line.contains("0.0.0.0")) &&
                                (line.contains("googleads") || line.contains("doubleclick") ||
                                        line.contains("pagead2") || line.contains("applovin"))) {
                            Log.w(TAG, "AdBlocker detected via hosts file rule: " + line);
                            return true;
                        }
                    }
                } catch (Exception ignored) {
                } finally {
                    if (reader != null) {
                        try {
                            reader.close();
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Deep DNS resolution & HTTP reachability check (executed off UI thread)
     */
    private static boolean checkDeepNetworkBlock() {
        try {
            // Step 1: Verify benign control host resolves
            InetAddress control;
            try {
                control = InetAddress.getByName("clients3.google.com");
            } catch (UnknownHostException e) {
                try {
                    control = InetAddress.getByName("www.google.com");
                } catch (UnknownHostException e2) {
                    return false; // General connection/DNS issue, not an adblocker
                }
            }

            if (control == null || control.isLoopbackAddress() || control.isAnyLocalAddress()) {
                return false;
            }

            // Step 2: Check Google / AdMob ad domains
            String[] adDomains = {
                    "pagead2.googlesyndication.com",
                    "googleads.g.doubleclick.net",
                    "adservice.google.com"
            };

            int sinkholedCount = 0;
            for (String domain : adDomains) {
                try {
                    InetAddress addr = InetAddress.getByName(domain);
                    if (addr == null || addr.isLoopbackAddress() || addr.isAnyLocalAddress()) {
                        sinkholedCount++;
                    } else {
                        String ip = addr.getHostAddress();
                        if ("0.0.0.0".equals(ip) || "127.0.0.1".equals(ip) || "::1".equals(ip) || "::".equals(ip)) {
                            sinkholedCount++;
                        }
                    }
                } catch (UnknownHostException e) {
                    // DNS explicitly blocked/NXDOMAIN/REFUSED
                    sinkholedCount++;
                } catch (Exception e) {
                    sinkholedCount++;
                }
            }

            if (sinkholedCount >= 2) {
                Log.w(TAG, "AdBlocker detected: " + sinkholedCount + "/3 ad domains sinkholed/blocked.");
                return true;
            }

            // Step 3: Fast HTTP reachability check for ad script
            return isAdScriptEndpointBlocked();

        } catch (Exception e) {
            Log.e(TAG, "Deep network block check error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Test HTTP request to Google Ad script
     */
    private static boolean isAdScriptEndpointBlocked() {
        try {
            // Verify control URL
            URL controlUrl = new URL("https://clients3.google.com/generate_204");
            HttpURLConnection controlConn = (HttpURLConnection) controlUrl.openConnection();
            controlConn.setConnectTimeout(2500);
            controlConn.setReadTimeout(2500);
            controlConn.setRequestMethod("GET");
            int controlCode = controlConn.getResponseCode();
            controlConn.disconnect();

            if (controlCode != 204 && controlCode != 200) {
                return false;
            }

            // Control URL succeeded. Now test ad script endpoint
            URL adUrl = new URL("https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js");
            HttpURLConnection adConn = (HttpURLConnection) adUrl.openConnection();
            adConn.setConnectTimeout(2500);
            adConn.setReadTimeout(2500);
            adConn.setRequestMethod("HEAD");
            try {
                int adCode = adConn.getResponseCode();
                adConn.disconnect();
                if (adCode == 200 || adCode == 301 || adCode == 302) {
                    return false;
                }
            } catch (IOException ioException) {
                Log.w(TAG, "AdBlocker detected: HTTP connection to ad endpoint was refused/blocked.");
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    /**
     * Open system Network / Private DNS Settings
     */
    public static void openDnsSettings(Context context) {
        if (context == null) return;
        java.util.List<String> actions = new java.util.ArrayList<>();
        if (isVpnAdBlockerActive(context)) {
            actions.add("android.settings.VPN_SETTINGS");
        }
        actions.add(Settings.ACTION_WIRELESS_SETTINGS);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            actions.add("android.settings.NETWORK_PROVIDER_SETTINGS");
        }
        actions.add(Settings.ACTION_WIFI_SETTINGS);
        actions.add(Settings.ACTION_SETTINGS);

        boolean isActivityContext = context instanceof android.app.Activity;
        for (String action : actions) {
            try {
                Intent intent = new Intent(action);
                if (!isActivityContext) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                context.startActivity(intent);
                return;
            } catch (Exception e) {
                Log.w(TAG, "Failed to open settings action " + action + ": " + e.getMessage());
            }
        }

        // Last resort with NEW_TASK flag in case Activity context rejected direct launch
        try {
            Intent fallback = new Intent(Settings.ACTION_SETTINGS);
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(fallback);
        } catch (Exception e) {
            Log.e(TAG, "Failed to open fallback system settings: " + e.getMessage());
        }
    }

    private static boolean isNetworkConnected(Context context) {
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            NetworkInfo active = cm.getActiveNetworkInfo();
            return active != null && active.isConnected();
        } catch (Exception e) {
            return true;
        }
    }
}
