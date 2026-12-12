package com.vehicle.information.trending.rtoexam.rto;

import com.google.firebase.messaging.FirebaseMessaging;
import com.vehicle.information.trending.rtoexam.rto.Task_service.Task_FcmMessagingService;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FcmBackendManager;

import android.app.Activity;
import android.util.Log;

import androidx.annotation.NonNull;

import com.facebook.ads.AudienceNetworkAds;
import com.google.android.gms.ads.MobileAds;
import com.onesignal.OneSignal;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_AppOpenManager;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_InterstitialAdManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.GlobalContext;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_InstallAttributionManager;

public class MyApplication extends android.app.Application {

    public static boolean isShowingAppOpen = true, isAdsSplash = true;
    public Task_AppOpenManager taskAppOpenManager;
    private Task_InterstitialAdManager taskInterstitialAdManager;
    public static MyApplication mInstance;

    private static long lastGlobalClickTimestamp = 0;
    private volatile boolean uiStarted = false;
    private volatile boolean adsInitialized = false;

    public boolean hasUiStarted() {
        return uiStarted;
    }

    public void markUiStarted() {
        uiStarted = true;
    }

    /**
     * Initializes AdMob and Meta Audience Network SDKs lazily on the first UI (Activity) launch.
     * Prevents background alarms, JobServices, or broadcast receivers from initializing ad SDKs
     * or triggering network calls when no user-facing Activity is open.
     */
    public synchronized void ensureAdsInitialized() {
        uiStarted = true;
        if (adsInitialized) {
            return;
        }
        adsInitialized = true;
        Task_AdLogRecorder.incrementCounter(this, "ad_sdk_inits");
        Task_AdLogRecorder.log("AD_SDK", "AdMob + Meta AudienceNetwork SDK initialized (UI active)");
        AudienceNetworkAds.initialize(this);
        if (BuildConfig.DEBUG) {
            com.facebook.ads.AdSettings.setTestMode(true);
            com.google.android.gms.ads.RequestConfiguration configuration =
                    new com.google.android.gms.ads.RequestConfiguration.Builder()
                            .setTestDeviceIds(java.util.Arrays.asList(com.google.android.gms.ads.AdRequest.DEVICE_ID_EMULATOR, "012A7B0296D761BF65FF2E7E14112689", "9EB1C89D5458256B2C93F844BAAC93F5"))
                            .build();
            MobileAds.setRequestConfiguration(configuration);
        }
        MobileAds.initialize(this, initializationStatus -> Log.d(" AD", " RTO open ad"));
    }

    public static synchronized boolean isFastDoubleClick() {
        return isFastDoubleClick(800);
    }

    public static synchronized boolean isFastDoubleClick(long throttleMs) {
        long current = android.os.SystemClock.elapsedRealtime();
        long diff = current - lastGlobalClickTimestamp;
        if (0 < diff && diff < throttleMs) {
            return true;
        }
        lastGlobalClickTimestamp = current;
        return false;
    }


    public static void showInterstitialAd(Activity activity, Task_InterstitialAdManager.OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        ((MyApplication) activity.getApplication()).getInterstitialAdManager().showAdIfAvailable(activity, onAdLoadInterface);
    }

    public static void showSearchInterstitialAd(Activity activity, Task_InterstitialAdManager.OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        ((MyApplication) activity.getApplication()).getInterstitialAdManager().showSearchAdIfAvailable(activity, onAdLoadInterface);
    }

    public static void showInterstitialAdWithOutCount(Activity activity, Task_InterstitialAdManager.OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        ((MyApplication) activity.getApplication()).getInterstitialAdManager().showInterstitialAdWithOutCount(activity, onAdLoadInterface);
    }

    public static void forceShowInterstitialAd(Activity activity, Task_InterstitialAdManager.OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        ((MyApplication) activity.getApplication()).getInterstitialAdManager().forceShowInterstitialAd(activity, onAdLoadInterface);
    }

    public static void showInterstitialAdWithLoader(Activity activity, Task_InterstitialAdManager.OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        ((MyApplication) activity.getApplication()).getInterstitialAdManager().showInterstitialAdWithLoader(activity, onAdLoadInterface);
    }

    public static void showOnboardingInterstitialAd(Activity activity, Task_InterstitialAdManager.OnAdLoadInterface onAdLoadInterface) {
        showOnboardingInterstitialAd(activity, 1, onAdLoadInterface);
    }

    public static void showOnboardingInterstitialAd(Activity activity, int stepNumber, Task_InterstitialAdManager.OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        ((MyApplication) activity.getApplication()).getInterstitialAdManager().showOnboardingInterstitialAd(activity, stepNumber, onAdLoadInterface);
    }

    public static void showFaceBookInterstitial(Activity activity, Task_InterstitialAdManager.OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        ((MyApplication) activity.getApplication()).getInterstitialAdManager().showFaceBookInterstitial(activity, onAdLoadInterface);
    }

    public static void showEditInterstitialAd(Activity activity, Task_InterstitialAdManager.OnAdLoadInterface onAdLoadInterface) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        ((MyApplication) activity.getApplication()).getInterstitialAdManager().showEDitAdIfAvailable(activity, onAdLoadInterface);
    }

    public Task_InterstitialAdManager getInterstitialAdManager() {
        if (taskInterstitialAdManager == null) {
            taskInterstitialAdManager = new Task_InterstitialAdManager(this);
        }
        return taskInterstitialAdManager;
    }

    public Activity getCurrentActivity() {
        return (taskAppOpenManager != null) ? taskAppOpenManager.getCurrentActivity() : null;
    }

    public void loadInterstitialAd() {
        loadInterstitialAd("Background");
    }

    public void loadInterstitialAd(String screenName) {
        if (taskInterstitialAdManager == null) {
            taskInterstitialAdManager = new Task_InterstitialAdManager(MyApplication.this);
        }
        taskInterstitialAdManager.fetchAdMobAd(screenName);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mInstance = this;

        Task_AdLogRecorder.init(this);
        Task_AdLogRecorder.incrementCounter(this, "process_starts");
        Task_AdLogRecorder.log("LIFECYCLE", "MyApplication.onCreate() started (adsInitialized=false)");

        // Enable verbose OneSignal logging to debug issues if needed.
        OneSignal.setLogLevel(OneSignal.LOG_LEVEL.NONE, OneSignal.LOG_LEVEL.NONE);

        // OneSignal Initialization
        OneSignal.initWithContext(this);
        OneSignal.setAppId("954e122b-0001-46ac-beea-23b466f4f83c");
        // OneSignal.promptForPushNotifications(); // Moved to Activities to prevent popup from disrupting splash/loading flow

        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(this).init();
        taskAppOpenManager = new Task_AppOpenManager(this);
        // Note: Do not initialize Ad SDKs or fetch ads in Application.onCreate() so background
        // alarms, JobServices, and receivers never wake ad networks. Ads init lazily on first Activity.
        GlobalContext.initialize(this);
        Task_InstallAttributionManager.init(this);

        // Preload anticipation Lottie animations & live fuel rates as soon as the app launches
        com.airbnb.lottie.LottieCompositionFactory.fromRawRes(this, R.raw.task_anim_speedometer);
        com.airbnb.lottie.LottieCompositionFactory.fromRawRes(this, R.raw.ivv_car_detail_loading);
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FuelRateHelper.prefetchPinnedCities(this);

        // Cancel any pending legacy local notifications from previous versions
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LocalNotificationScheduler.cancelAll(this);

        // Initialize FCM Notification Channel
        Task_FcmMessagingService.createNotificationChannel(this);

        // 1. Subscribe device to global broadcast topic: "all_rto_users"
        FirebaseMessaging.getInstance().subscribeToTopic("all_rto_users")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FCM", "✅ Subscribed to topic: all_rto_users");
                    } else {
                        Log.w("FCM", "❌ Failed to subscribe to topic: all_rto_users", task.getException());
                    }
                });

        // 2. Fetch current FCM registration token asynchronously and register with backend
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        String token = task.getResult();
                        Log.d("FCM", "🔑 Current FCM Token: " + token);
                        Task_FcmBackendManager.registerToken(this, token);
                    } else {
                        Log.w("FCM", "❌ Failed to retrieve FCM token", task.getException());
                    }
                });
    }

    public static synchronized MyApplication getInstance() {
        MyApplication myApp;
        synchronized (MyApplication.class) {
            myApp = mInstance;
        }
        return myApp;
    }

    public interface OnShowAdCompleteListener {
        void onShowAdComplete();
    }

    public void showAdIfAvailable(@NonNull Activity activity, @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
        taskAppOpenManager.showAdIfSplashAvailable(activity, onShowAdCompleteListener);
    }

    public void showAdIfHomeAvailable(@NonNull Activity activity, @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
        taskAppOpenManager.showAdIfAvailable(activity, onShowAdCompleteListener);
    }

    public void sendRequest() {
        taskAppOpenManager.sendRequest();
    }

    public boolean isAdAvailable() {
        return taskAppOpenManager.isAdAvailable();
    }
}
