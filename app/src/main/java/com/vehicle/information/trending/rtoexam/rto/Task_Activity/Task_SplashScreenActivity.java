package com.vehicle.information.trending.rtoexam.rto.Task_Activity;



import android.annotation.SuppressLint;

import android.app.Application;

import android.app.Dialog;

import android.content.ActivityNotFoundException;

import android.content.Intent;

import android.net.Uri;

import android.os.Bundle;

import android.os.Handler;

import android.util.Log;

import android.view.View;

import android.widget.TextView;

import android.widget.LinearLayout;

import android.widget.Toast;

import android.widget.LinearLayout;



import androidx.annotation.NonNull;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;

import android.graphics.drawable.ColorDrawable;

import android.view.ViewGroup;

import android.view.Window;

import android.view.KeyEvent;

import android.view.Gravity;

import android.view.WindowManager;



import com.facebook.ads.Ad;

import com.facebook.ads.InterstitialAdListener;

import com.google.android.gms.ads.AdError;

import com.google.android.gms.ads.AdRequest;

import com.google.android.gms.ads.FullScreenContentCallback;

import com.google.android.gms.ads.LoadAdError;

import com.google.android.gms.ads.interstitial.InterstitialAd;

import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

import com.vehicle.information.trending.rtoexam.rto.BuildConfig;

import com.vehicle.information.trending.rtoexam.rto.MyApplication;

import com.vehicle.information.trending.rtoexam.rto.R;

import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_AppOpenManager;

import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_InterstitialAdManager;

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;

import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_MaterialDialogUtils;

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import android.animation.ObjectAnimator;

import android.animation.ValueAnimator;

import android.os.Looper;

import android.view.animation.AccelerateDecelerateInterpolator;

import android.widget.ImageView;

import android.widget.LinearLayout;

import java.util.Objects;

import androidx.core.splashscreen.SplashScreen;





public class Task_SplashScreenActivity extends AllBaseActivity {

    private Task_PreferenceClass taskPreferenceClass;

    private InterstitialAd interstitial = null;

    public com.facebook.ads.InterstitialAd interstitialFB;





    private long startTime = 0;

    private boolean hasRequestedSplashAppOpen = false;

    private boolean hasRequestedSplashInterstitial = false;



    @Override

    public void onCreate(Bundle bundle) {

        SplashScreen.installSplashScreen(this);

        super.onCreate(bundle);

        startTime = System.currentTimeMillis();

        requestWindowFeature(1);

        getWindow().setFlags(1024, 1024);

        setContentView(R.layout.task_activity_splash_screen);



        // Preload anticipation animations & live fuel rates while splash displays
        com.airbnb.lottie.LottieCompositionFactory.fromRawRes(this, R.raw.task_anim_speedometer);
        com.airbnb.lottie.LottieCompositionFactory.fromRawRes(this, R.raw.ivv_car_detail_loading);
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FuelRateHelper.prefetchPinnedCities(this);



        View ivSplashLogo = findViewById(R.id.iv_splash_logo);

        if (ivSplashLogo != null) {

            ivSplashLogo.setScaleX(0.75f);

            ivSplashLogo.setScaleY(0.75f);

            ivSplashLogo.setAlpha(0f);

            ivSplashLogo.animate()

                    .scaleX(1.0f)

                    .scaleY(1.0f)

                    .alpha(1.0f)

                    .setDuration(750)

                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.2f))

                    .withEndAction(() -> {

                        ObjectAnimator floatAnim = ObjectAnimator.ofFloat(ivSplashLogo, "translationY", 0f, -8f, 0f);

                        floatAnim.setDuration(2200);

                        floatAnim.setRepeatCount(ValueAnimator.INFINITE);

                        floatAnim.setRepeatMode(ValueAnimator.RESTART);

                        floatAnim.setInterpolator(new AccelerateDecelerateInterpolator());

                        floatAnim.start();

                    })

                    .start();

        }



        View brandContainer = findViewById(R.id.brand_container);

        if (brandContainer != null) {

            brandContainer.setAlpha(0f);

            brandContainer.animate().alpha(1.0f).setDuration(500).start();

        }



        TextView tvStatus = findViewById(R.id.tv_splash_status);

        String[] statusMessages = new String[]{"Loading RTO exam questions...", "Preparing traffic signs guide...", "Checking vehicle utilities...", "Welcome!"};

        Handler statusHandler = new Handler(Looper.getMainLooper());

        for (int i = 0; i < statusMessages.length; i++) {

            final String msg = statusMessages[i];

            statusHandler.postDelayed(() -> {

                if (tvStatus != null && !isFinishing()) {

                    tvStatus.setText(msg);

                }

            }, (long) i * 750);

        }



        taskPreferenceClass = new Task_PreferenceClass(this);

        int currentVisit = taskPreferenceClass.incrementUserAppOpenCount();

        int userTier = taskPreferenceClass.getUserVisitTier();

        Log.d("USER_TIER", "════════════════════════════════════════════════════════════════");

        Log.d("USER_TIER", "🚀 [USER_LAUNCH] App Open #" + currentVisit + " | User Tier: " + userTier + " (" + (userTier == 1 ? "1st User" : (userTier == 2 ? "2nd User" : "3rd+ User")) + ")");

        Log.d("USER_TIER", "════════════════════════════════════════════════════════════════");

        Task_AnalyticsManager.getInstance(this).trackUserLaunch(currentVisit, userTier);

        Task_RemoteConfigManager.getInstance(this).reloadTierConfig();

        MyApplication.isAdsSplash = true;

        try {

            Task_RemoteConfigManager rcInit = Task_RemoteConfigManager.getInstance(this);

            int splashPref = (taskPreferenceClass != null) ? taskPreferenceClass.getInt("splashscreen", rcInit.getSplashScreenAdsManage()) : rcInit.getSplashScreenAdsManage();

            if (rcInit.isAdsGloballyEnabled() && splashPref != 0) {

                if (splashPref == 1 && rcInit.isAppOpenAdGloballyEnabled() && ((MyApplication) getApplication()).taskAppOpenManager != null) {

                    hasRequestedSplashAppOpen = true;

                    ((MyApplication) getApplication()).taskAppOpenManager.fetchAd();

                } else if (splashPref == 3 && rcInit.isInterstitialAdGloballyEnabled()) {

                    hasRequestedSplashInterstitial = true;

                    ((MyApplication) getApplication()).loadInterstitialAd();

                }

            }

        } catch (Exception ignored) {}

        watchdogHandler = new Handler(Looper.getMainLooper());

        watchdogRunnable = new Runnable() {

            @Override

            public void run() {

                if (!isFinishing() && !isDestroyed() && !hasStarted && !isUpdateDialogShowing && !Task_AppOpenManager.isShowingAd()) {

                    Log.w("FIREBASE_ADS", "Firebase fetch timed out -> Proceeding safely to Next Screen");

                    startToMainActivity();

                }

            }

        };

        long watchdogDelay = 10000L;

        try {

            watchdogDelay = Math.max(10000L, (Task_RemoteConfigManager.getInstance(this).getSplashTimeoutSeconds() + 5) * 1000L);

        } catch (Exception ignored) {}

        watchdogHandler.postDelayed(watchdogRunnable, watchdogDelay);



        if (Task_NetworkUtils.isNetworkAvailable(this)) {

            getData();

        } else {

            next();

        }

    }



    private Handler watchdogHandler;

    private Runnable watchdogRunnable;

    private Handler nextHandler;

    private Runnable nextRunnable;

    private boolean hasStarted = false;

    private boolean isUpdateDialogShowing = false;



    public synchronized void startToMainActivity() {

        if (hasStarted) return;

        if (isUpdateDialogShowing || (materialDialog != null && materialDialog.isShowing())) {

            Log.d("SPLASH_ADS", "⛔ Navigation blocked: App update dialog is showing.");

            return;

        }

        if (isAdBlockDialogShowing()) {

            return;

        }

        hasStarted = true;

        if (watchdogHandler != null && watchdogRunnable != null) {

            watchdogHandler.removeCallbacks(watchdogRunnable);

        }

        if (nextHandler != null && nextRunnable != null) {

            nextHandler.removeCallbacks(nextRunnable);

        }

        startIntent();

    }



    @Override

    public void dismissAdBlockDialog() {

        boolean wasDialogShowing = isAdBlockDialogShowing();

        super.dismissAdBlockDialog();

        // ONLY navigate forward if the ad block dialog was ACTUALLY showing to the user

        // and the user successfully resolved it. During normal cold start when no ad blocker

        // is present, the regular Remote Config -> Update Check -> Ad flow handles navigation!

        if (wasDialogShowing && !hasStarted && !isFinishing() && !isDestroyed()) {

            if (!isUpdateDialogShowing && (materialDialog == null || !materialDialog.isShowing())) {

                startToMainActivity();

            }

        }

    }



    public void next() {

        if (isUpdateDialogShowing || (materialDialog != null && materialDialog.isShowing())) {

            Log.d("SPLASH_ADS", "⛔ Navigation blocked: App update dialog is showing.");

            return;

        }

        long minDuration = 2800L;

        try {

            minDuration = Task_RemoteConfigManager.getInstance(this).getSplashDurationMs();

        } catch (Exception ignored) {}

        long elapsed = System.currentTimeMillis() - startTime;

        long remaining = Math.max(300, minDuration - elapsed);

        if (nextHandler == null) {

            nextHandler = new Handler(Looper.getMainLooper());

        }

        if (nextRunnable != null) {

            nextHandler.removeCallbacks(nextRunnable);

        }

        nextRunnable = new Runnable() {

            @Override

            public void run() {

                if (isUpdateDialogShowing || (materialDialog != null && materialDialog.isShowing())) {

                    Log.d("SPLASH_ADS", "⛔ Navigation blocked: App update dialog is showing.");

                    return;

                }

                startToMainActivity();

            }

        };

        nextHandler.postDelayed(nextRunnable, remaining);

    }





    private void getData() {

        if (Task_NetworkUtils.isNetworkAvailable(this)) {

            Log.d("FIREBASE_ADS", "Fetching config via Firebase Remote Config ('app_ad_config')...");

            Task_RemoteConfigManager.getInstance(this).fetchRemoteConfig(new Task_RemoteConfigManager.OnConfigFetchListener() {

                @Override

                public void onComplete(boolean success) {

                    if (isFinishing() || isDestroyed()) return;

                    Log.d("FIREBASE_ADS", "Firebase Remote Config received (success=" + success + ")");

                    try {

                        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(Task_SplashScreenActivity.this);

                        int splashPref = (taskPreferenceClass != null) ? taskPreferenceClass.getInt("splashscreen", rc.getSplashScreenAdsManage()) : rc.getSplashScreenAdsManage();



                        if (rc.isAdsGloballyEnabled()) {

                            // Only request App Open Ad if splash is configured for App Open (option 1)

                            if (splashPref == 1 && rc.isAppOpenAdGloballyEnabled() && !hasRequestedSplashAppOpen) {

                                if (((MyApplication) getApplication()).taskAppOpenManager != null) {

                                    hasRequestedSplashAppOpen = true;

                                    ((MyApplication) getApplication()).taskAppOpenManager.fetchAd();

                                }

                            }

                            // Preload Interstitial only if splash is configured for Interstitial mode (option 3)

                            if (splashPref == 3 && rc.isInterstitialAdGloballyEnabled() && !hasRequestedSplashInterstitial) {

                                hasRequestedSplashInterstitial = true;

                                ((MyApplication) getApplication()).loadInterstitialAd();

                            }

                        }

                    } catch (Exception ignored) {}

                    checkAppUpdateAndProceed();

                }

            });

        } else {

            next();

        }

    }

    private void checkAppUpdateAndProceed() {

        try {

            Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);

            int updateAvailable = rc.getUpdateAvailable();

            int targetVersionCode = rc.getUpdateVersionCode();

            String targetVersionName = rc.getUpdateVersionName();

            int isForceUpdate = rc.getForceUpdate();

            String updateMessage = rc.getUpdateMessage();



            if (targetVersionCode <= BuildConfig.VERSION_CODE && taskPreferenceClass != null) {

                int dbVersionCode = taskPreferenceClass.getInt("UpdateVersionCode", 0);

                if (dbVersionCode > BuildConfig.VERSION_CODE) {

                    targetVersionCode = dbVersionCode;

                    targetVersionName = taskPreferenceClass.getDataType("UpdateVersionName", BuildConfig.VERSION_NAME);

                    updateAvailable = taskPreferenceClass.getInt("UpdateAvailable", 0);

                    isForceUpdate = taskPreferenceClass.getInt("ForceUpdate", 0);

                    updateMessage = taskPreferenceClass.getDataType("UpdateMessage", "");

                }

            }



            boolean isNewerVersion = (targetVersionCode > BuildConfig.VERSION_CODE);

            boolean shouldShowUpdate = (updateAvailable == 1 || isForceUpdate == 1) && isNewerVersion;



            if (shouldShowUpdate) {

                isUpdateDialogShowing = true;

                if (watchdogHandler != null && watchdogRunnable != null) {

                    watchdogHandler.removeCallbacks(watchdogRunnable);

                }

                if (nextHandler != null && nextRunnable != null) {

                    nextHandler.removeCallbacks(nextRunnable);

                }

                Log.e("FIREBASE_ADS", "🔔 TRIGGERING UPDATE DIALOG -> Version: " + targetVersionName + " (Force: " + isForceUpdate + ")");

                showUpdateDialog(targetVersionName, isForceUpdate == 1, updateMessage);

            } else {

                Log.e("FIREBASE_ADS", "✅ No update required. Proceeding to splash flow.");

                next();

            }

        } catch (Exception e) {

            Log.e("SPLASH_ADS", "checkAppUpdateAndProceed error: " + e.getMessage());

            if (!isUpdateDialogShowing) {

                next();

            }

        }

    }



    private Dialog materialDialog = null;



    private void showUpdateDialog(String versionName, boolean isForceUpdate, String customMsg) {

        runOnUiThread(() -> {

            if (isFinishing() || isDestroyed()) return;

            if (materialDialog != null && materialDialog.isShowing()) return;



            isUpdateDialogShowing = true;

            if (watchdogHandler != null && watchdogRunnable != null) {

                watchdogHandler.removeCallbacks(watchdogRunnable);

            }

            if (nextHandler != null && nextRunnable != null) {

                nextHandler.removeCallbacks(nextRunnable);

            }



            materialDialog = new Dialog(Task_SplashScreenActivity.this);

            materialDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

            materialDialog.setContentView(R.layout.task_reward_dialog);

            materialDialog.setCancelable(!isForceUpdate);

            materialDialog.setCanceledOnTouchOutside(!isForceUpdate);



            if (materialDialog.getWindow() != null) {

                Window window = materialDialog.getWindow();

                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

                int screenWidth = getResources().getDisplayMetrics().widthPixels;

                int margin = (int) (28 * getResources().getDisplayMetrics().density);

                int dialogWidth = screenWidth - (2 * margin);

                window.setLayout(dialogWidth, ViewGroup.LayoutParams.WRAP_CONTENT);

                window.setGravity(Gravity.CENTER);

                window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

                window.setDimAmount(0.65f);

            }



            TextView tv_title = materialDialog.findViewById(R.id.title);

            TextView tv_description = materialDialog.findViewById(R.id.description);

            TextView button1 = materialDialog.findViewById(R.id.button1);

            TextView button2 = materialDialog.findViewById(R.id.button2);



            if (tv_title != null) {

                tv_title.setText(isForceUpdate ? "Important App Update" : "New Update Available");

            }



            if (tv_description != null) {

                if (customMsg != null && !customMsg.trim().isEmpty()) {

                    tv_description.setText(customMsg);

                } else {

                    String vText = (versionName != null && !versionName.trim().isEmpty()) ? " (v" + versionName.trim() + ")" : "";

                    tv_description.setText("A newer version" + vText + " of RTO Vehicle App is ready with updated 2026 questions, live fuel rates, and improvements.");

                }

            }



            if (button2 != null) {

                button2.setText("Update Now");

                button2.setOnClickListener(v -> {

                    try {

                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName())));

                    } catch (ActivityNotFoundException unused) {

                        try {

                            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));

                        } catch (Exception e) {

                            Toast.makeText(Task_SplashScreenActivity.this, "Unable to find Google Play Store", Toast.LENGTH_LONG).show();

                        }

                    }

                });

            }



            if (isForceUpdate) {

                if (button1 != null) {

                    button1.setVisibility(View.GONE);

                }

                if (button2 != null) {

                    int dp50 = (int) (50 * getResources().getDisplayMetrics().density);

                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp50);

                    lp.setMargins(0, 0, 0, 0);

                    button2.setLayoutParams(lp);

                }

                // When force update is mandatory, back button terminates the app

                materialDialog.setOnKeyListener((dialog, keyCode, event) -> {

                    if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {

                        finishAffinity();

                        return true;

                    }

                    return false;

                });

            } else {

                int dp50 = (int) (50 * getResources().getDisplayMetrics().density);

                int margin6 = (int) (6 * getResources().getDisplayMetrics().density);

                if (button1 != null) {

                    button1.setVisibility(View.VISIBLE);

                    button1.setText("Later");

                    LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, dp50, 1.0f);

                    lp1.setMarginEnd(margin6);

                    button1.setLayoutParams(lp1);

                    button1.setOnClickListener(v -> {

                        isUpdateDialogShowing = false;

                        if (materialDialog != null) {

                            materialDialog.dismiss();

                            materialDialog = null;

                        }

                        startToMainActivity();

                    });

                }

                if (button2 != null) {

                    LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, dp50, 1.0f);

                    lp2.setMarginStart(margin6);

                    button2.setLayoutParams(lp2);

                }

            }



            materialDialog.setOnCancelListener(dialog -> {

                if (!isForceUpdate) {

                    isUpdateDialogShowing = false;

                    materialDialog = null;

                    startToMainActivity();

                }

            });



            materialDialog.setOnDismissListener(dialog -> {

                isUpdateDialogShowing = false;

            });



            materialDialog.show();

        });

    }



    private void startIntent() {

        if (isUpdateDialogShowing || (materialDialog != null && materialDialog.isShowing())) {

            Log.d("SPLASH_ADS", "⛔ Navigation blocked: App update dialog is showing.");

            return;

        }

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);

        if (!rc.isAdsGloballyEnabled()) {

            Log.d("SPLASH_ADS", "All ads globally disabled (ads_enabled: false). Proceeding directly to app.");

            callMainActivity();

            return;

        }



        int splashPref = (taskPreferenceClass != null) ? taskPreferenceClass.getInt("splashscreen", rc.getSplashScreenAdsManage()) : rc.getSplashScreenAdsManage();

        

        if (splashPref == 1) {

            // Option 1: Show App Open Ad on Splash (with automatic Interstitial fallback)

            if (rc.isAppOpenAdGloballyEnabled()) {

                callStartActivity();

            } else if (rc.getAppOpenFallbackInterstitial() == 1 && rc.isInterstitialAdGloballyEnabled()) {

                showSplashInterstitialAd();

            } else {

                callMainActivity();

            }

        } else if (splashPref == 3) {

            // Option 3: Show Google Interstitial Ad on Splash

            if (rc.isInterstitialAdGloballyEnabled()) {

                showSplashInterstitialAd();

            } else {

                callMainActivity();

            }

        } else if (splashPref == 2) {

            // Option 2: Show Facebook Interstitial Ad on Splash

            showSplashFbInterstitialAd();

        } else {

            // Option 0: Direct to main app without any ads on Splash

            callMainActivity();

        }

    }



    private void showSplashInterstitialAd() {

        if (isUpdateDialogShowing || (materialDialog != null && materialDialog.isShowing())) {

            Log.d("SPLASH_ADS", "⛔ Navigation blocked: App update dialog is showing.");

            return;

        }

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);

        if (!rc.isAdsGloballyEnabled() || !rc.isInterstitialAdGloballyEnabled()) {

            callMainActivity();

            return;

        }

        MyApplication.forceShowInterstitialAd(this, new Task_InterstitialAdManager.OnAdLoadInterface() {

            @Override

            public void onAdClose() {

                callMainActivity();

            }

        });

    }



    private void showSplashFbInterstitialAd() {

        if (isUpdateDialogShowing || (materialDialog != null && materialDialog.isShowing())) {

            Log.d("SPLASH_ADS", "⛔ Navigation blocked: App update dialog is showing.");

            return;

        }

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);

        if (!rc.isAdsGloballyEnabled()) {

            callMainActivity();

            return;

        }

        String fbId = taskPreferenceClass.getAdsId("FbInterstitialAd");

        if (fbId == null || fbId.trim().isEmpty()) {

            callMainActivity();

            return;

        }

        try {

            final String fbPlacement = "splash_fb_interstitial";
            final String splashScreenName = getClass().getSimpleName();
            final com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager.AdRequestTracker fbTracker =
                    com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager.getInstance(this)
                            .trackAdRequest("facebook_interstitial", fbId.trim(), fbPlacement, splashScreenName);

            interstitialFB = new com.facebook.ads.InterstitialAd(this, fbId.trim());

            com.facebook.ads.InterstitialAdListener listener = new com.facebook.ads.InterstitialAdListener() {

                @Override

                public void onInterstitialDisplayed(com.facebook.ads.Ad ad) {
                    com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager.getInstance(Task_SplashScreenActivity.this)
                            .trackAdImpression("facebook_interstitial", fbId.trim(), fbPlacement, splashScreenName);
                }

                @Override

                public void onInterstitialDismissed(com.facebook.ads.Ad ad) {
                    com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager.getInstance(Task_SplashScreenActivity.this)
                            .trackAdDismissed("facebook_interstitial", fbId.trim(), fbPlacement, splashScreenName);

                    callMainActivity();

                }

                @Override

                public void onError(com.facebook.ads.Ad ad, com.facebook.ads.AdError adError) {
                    int errCode = adError != null ? adError.getErrorCode() : -1;
                    String errMsg = adError != null ? adError.getErrorMessage() : "fb_error";
                    com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager.getInstance(Task_SplashScreenActivity.this)
                            .trackAdLoadFailed(fbTracker, errCode, errMsg);

                    callMainActivity();

                }

                @Override

                public void onAdLoaded(com.facebook.ads.Ad ad) {
                    com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager.getInstance(Task_SplashScreenActivity.this)
                            .trackAdLoaded(fbTracker, false);
                    com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager.getInstance(Task_SplashScreenActivity.this)
                            .trackAdShowAttempt("facebook_interstitial", fbId.trim(), fbPlacement, splashScreenName, false);

                    if (interstitialFB != null) interstitialFB.show();

                }

                @Override

                public void onAdClicked(com.facebook.ads.Ad ad) {
                    com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager.getInstance(Task_SplashScreenActivity.this)
                            .trackAdClicked("facebook_interstitial", fbId.trim(), fbPlacement, splashScreenName);
                }

                @Override

                public void onLoggingImpression(com.facebook.ads.Ad ad) {}

            };

            interstitialFB.loadAd(interstitialFB.buildLoadAdConfig().withAdListener(listener).build());

        } catch (Exception e) {

            callMainActivity();

        }

    }

    public void callStartActivity() {

        if (isUpdateDialogShowing || (materialDialog != null && materialDialog.isShowing())) {

            Log.d("SPLASH_ADS", "⛔ Navigation blocked: App update dialog is showing.");

            return;

        }

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);

        if (!rc.isAdsGloballyEnabled() || !rc.isAppOpenAdGloballyEnabled()) {

            callMainActivity();

            return;

        }

        Application application = getApplication();

        ((MyApplication) application).showAdIfAvailable(Task_SplashScreenActivity.this, () -> {

            if (isUpdateDialogShowing || (materialDialog != null && materialDialog.isShowing())) {

                Log.d("SPLASH_ADS", "⛔ Navigation blocked: App update dialog is showing.");

                return;

            }

            MyApplication.isAdsSplash = false;

            // High Show-Rate Architecture: App Open Ad is fetched on ProcessLifecycleOwner onStop when user backgrounds app

            navigateToNextScreen();

        });

    }



    private void navigateToNextScreen() {

        Task_PreferenceClass pref = (taskPreferenceClass != null) ? taskPreferenceClass : new Task_PreferenceClass(this);

        Intent intent;

        if (pref.isFirstTimeLaunch()) {
            // First time user: Onboarding comes FIRST!
            intent = new Intent(Task_SplashScreenActivity.this, Task_OnboardingActivity.class);
        } else {
            // Returning user: Loading/Anticipation screen comes directly
            intent = new Intent(Task_SplashScreenActivity.this, Task_AnticipationActivity.class);
        }

        startActivity(intent);

        overridePendingTransition(R.anim.task_fade_in, R.anim.task_stay_still);

        finish();

    }



    public void callMainActivity() {

        if (isUpdateDialogShowing || (materialDialog != null && materialDialog.isShowing())) {

            Log.d("SPLASH_ADS", "⛔ Navigation blocked: App update dialog is showing.");

            return;

        }

        if (Task_AppOpenManager.isShowingAd()) {

            Log.d("SPLASH_ADS", "⛔ Navigation deferred: App Open Ad is currently showing on screen.");

            return;

        }

        MyApplication.isAdsSplash = false;

        // High Show-Rate Architecture: App Open Ad is fetched on ProcessLifecycleOwner onStop when user backgrounds app

        navigateToNextScreen();

    }



    @Override

    protected void onDestroy() {

        super.onDestroy();

        MyApplication.isAdsSplash = false;

        if (watchdogHandler != null && watchdogRunnable != null) {

            watchdogHandler.removeCallbacks(watchdogRunnable);

        }

        if (nextHandler != null && nextRunnable != null) {

            nextHandler.removeCallbacks(nextRunnable);

        }

        if (materialDialog != null && materialDialog.isShowing()) {

            materialDialog.dismiss();

            materialDialog = null;

        }

    }

}

