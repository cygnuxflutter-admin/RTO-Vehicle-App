package com.vehicle.information.trending.rtoexam.rto;

import android.app.Activity;
import android.util.Log;

import androidx.annotation.NonNull;

import com.facebook.ads.AudienceNetworkAds;
import com.google.android.gms.ads.MobileAds;
import com.google.firebase.database.FirebaseDatabase;
import com.onesignal.OneSignal;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_AppOpenManager;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_InterstitialAdManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.GlobalContext;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder;

public class MyApplication extends android.app.Application {

    public static boolean isShowingAppOpen = true, isAdsSplash = true;
    public Task_AppOpenManager taskAppOpenManager;
    private Task_InterstitialAdManager taskInterstitialAdManager;
    public static MyApplication mInstance;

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
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onAdLoadInterface != null) onAdLoadInterface.onAdClose();
            return;
        }
        ((MyApplication) activity.getApplication()).getInterstitialAdManager().showOnboardingInterstitialAd(activity, onAdLoadInterface);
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

    public void loadInterstitialAd() {
        if (taskInterstitialAdManager == null) {
            taskInterstitialAdManager = new Task_InterstitialAdManager(MyApplication.this);
        }
        taskInterstitialAdManager.fetchAdMobAd();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mInstance = this;

        // Enable Firebase Realtime Database disk persistence immediately for 0ms cold-start access
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true);
        } catch (Exception e) {
            Log.w("MyApplication", "FirebaseDatabase persistence already configured or error: " + e.getMessage());
        }

        // Task_AdLogRecorder disabled for release

        // Enable verbose OneSignal logging to debug issues if needed.
        OneSignal.setLogLevel(OneSignal.LOG_LEVEL.NONE, OneSignal.LOG_LEVEL.NONE);

        // OneSignal Initialization
        OneSignal.initWithContext(this);
        OneSignal.setAppId("954e122b-0001-46ac-beea-23b466f4f83c");
        OneSignal.promptForPushNotifications();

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
        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(this).init();
        taskAppOpenManager = new Task_AppOpenManager(this);
        taskAppOpenManager.fetchAd();
        loadInterstitialAd();
        GlobalContext.initialize(this);

        // Preload anticipation crash & tow animation in cache for instant display
        com.airbnb.lottie.LottieCompositionFactory.fromRawRes(this, R.raw.task_anim_funny_crash);

        // Ensure offline scheduled local notifications (1000 templates cycle) are active
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LocalNotificationScheduler.ensureScheduled(this);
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
