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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.vehicle.information.trending.rtoexam.rto.BuildConfig;
import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_AppOpenManager;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_InterstitialAdManager;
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
    public FirebaseDatabase database;
    private DatabaseReference project_data2;
    private InterstitialAd interstitial = null;
    public com.facebook.ads.InterstitialAd interstitialFB;


    private long startTime = 0;

    @Override
    public void onCreate(Bundle bundle) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(bundle);
        startTime = System.currentTimeMillis();
        requestWindowFeature(1);
        getWindow().setFlags(1024, 1024);
        setContentView(R.layout.task_activity_splash_screen);

        // Preload anticipation crash & tow animation in cache for instant display
        com.airbnb.lottie.LottieCompositionFactory.fromRawRes(this, R.raw.task_anim_funny_crash);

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
        MyApplication.isAdsSplash = true;
        try {
            if (((MyApplication) getApplication()).taskAppOpenManager != null) {
                ((MyApplication) getApplication()).taskAppOpenManager.fetchAd();
            }
            ((MyApplication) getApplication()).loadInterstitialAd();
        } catch (Exception ignored) {}
        
        // Safety Watchdog: Ensure Splash screen NEVER gets stuck if Firebase is slow/disconnected
        watchdogHandler = new Handler(Looper.getMainLooper());
        watchdogRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isFinishing() && !hasStarted && !isUpdateDialogShowing) {
                    Log.w("FIREBASE_FETCH", "Firebase fetch timed out or taking too long -> Proceeding safely to Next Screen");
                    startToMainActivity();
                }
            }
        };
        watchdogHandler.postDelayed(watchdogRunnable, 3000);

        if (Task_NetworkUtils.isNetworkAvailable(this)) {
            getData();
        } else {
            next();
        }
    }

    private Handler watchdogHandler;
    private Runnable watchdogRunnable;
    private boolean hasStarted = false;
    private boolean isUpdateDialogShowing = false;

    public synchronized void startToMainActivity() {
        if (hasStarted) return;
        if (isAdBlockDialogShowing()) {
            return;
        }
        hasStarted = true;
        if (watchdogHandler != null && watchdogRunnable != null) {
            watchdogHandler.removeCallbacks(watchdogRunnable);
        }
        startIntent();
    }

    @Override
    public void dismissAdBlockDialog() {
        super.dismissAdBlockDialog();
        if (!hasStarted && !isFinishing() && !isDestroyed()) {
            startToMainActivity();
        }
    }

    public void next() {
        long elapsed = System.currentTimeMillis() - startTime;
        long remaining = Math.max(300, 1200 - elapsed);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                startToMainActivity();
            }
        }, remaining);
    }


    private void getData() {
        if (Task_NetworkUtils.isNetworkAvailable(this)) {
            Log.d("FIREBASE_ADS", "Fetching config via Firebase Realtime Database ('Ads_data')...");
            Task_RemoteConfigManager.getInstance(this).fetchRealtimeDbConfig(new Task_RemoteConfigManager.OnConfigFetchListener() {
                @Override
                public void onComplete(boolean success) {
                    if (isFinishing() || isDestroyed()) return;
                    Log.d("FIREBASE_ADS", "Realtime Database config received (success=" + success + ")");
                    try {
                        ((MyApplication) getApplication()).loadInterstitialAd();
                    } catch (Exception ignored) {}
                    try {
                        if (((MyApplication) getApplication()).taskAppOpenManager != null) {
                            ((MyApplication) getApplication()).taskAppOpenManager.fetchAd();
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
                Log.e("FIREBASE_ADS", "🔔 TRIGGERING UPDATE DIALOG -> Version: " + targetVersionName + " (Force: " + isForceUpdate + ")");
                showUpdateDialog(targetVersionName, isForceUpdate == 1, updateMessage);
            } else {
                Log.e("FIREBASE_ADS", "✅ No update required. Proceeding to splash flow.");
                next();
            }
        } catch (Exception e) {
            next();
        }
    }

    private void fetchRealtimeDatabaseFallback() {
        if (Task_NetworkUtils.isNetworkAvailable(this)) {
            try {
                database = FirebaseDatabase.getInstance();
                project_data2 = database.getReference("Ads_data");
                project_data2.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    Log.e("Firebase_Ads_data", "Realtime Snapshot received: " + snapshot);
                    try {
                        taskPreferenceClass.setInt("splashscreen", getFirebaseInt(snapshot, "SplashScreenAdsManage", 0));
                        taskPreferenceClass.setInt("AppOpenFallbackInterstitial", getFirebaseInt(snapshot, "AppOpenFallbackInterstitial", 0));
                        taskPreferenceClass.setInt("ForegroundAppOpenAd", getFirebaseInt(snapshot, "ForegroundAppOpenAd", 0));
                        taskPreferenceClass.setInt("UpdateAvailable", getFirebaseInt(snapshot, "UpdateAvailable", 0));
                        taskPreferenceClass.setInt("UpdateVersionCode", getFirebaseInt(snapshot, "UpdateVersionCode", BuildConfig.VERSION_CODE));
                        taskPreferenceClass.setDataType("UpdateVersionName", getFirebaseString(snapshot, "UpdateVersionName", BuildConfig.VERSION_NAME));
                        taskPreferenceClass.setInt("ForceUpdate", getFirebaseInt(snapshot, "ForceUpdate", 0));
                        taskPreferenceClass.setDataType("UpdateMessage", getFirebaseString(snapshot, "UpdateMessage", ""));
                        taskPreferenceClass.setInt("MockTestResultRewardAd", getFirebaseInt(snapshot, "MockTestResultRewardAd", 0));
                        taskPreferenceClass.setInt("ForceExamStartAd", getFirebaseInt(snapshot, "ForceExamStartAd", 0));
                        taskPreferenceClass.setInt("RetryQuizRewardAd", getFirebaseInt(snapshot, "RetryQuizRewardAd", 0));
                        taskPreferenceClass.setInt("ViewAnswersRewardAd", getFirebaseInt(snapshot, "ViewAnswersRewardAd", 0));

                        // Ad Units
                        taskPreferenceClass.setDataType("GoogleBannerAd", getFirebaseString(snapshot, "GoogleBannerAd", ""));
                        taskPreferenceClass.setDataType("GoogleAppopenAd", getFirebaseString(snapshot, "GoogleAppopenAd", ""));
                        taskPreferenceClass.setDataType("GoogleInterstitialAd", getFirebaseString(snapshot, "GoogleInterstitialAd", ""));
                        taskPreferenceClass.setDataType("GoogleInterstialRewardAd", getFirebaseString(snapshot, "GoogleInterstialRewardAd", ""));
                        taskPreferenceClass.setDataType("GoogleRewardedAd", getFirebaseString(snapshot, "GoogleRewardedAd", ""));
                        taskPreferenceClass.setDataType("GoogleNativeAd", getFirebaseString(snapshot, "GoogleNativeAd", ""));
                        taskPreferenceClass.setDataType("CollapsibleBannerID", getFirebaseString(snapshot, "CollapsibleBannerID", ""));

                        taskPreferenceClass.setDataType("FbNativeAd", getFirebaseString(snapshot, "FbNativeAd", ""));
                        taskPreferenceClass.setDataType("FbInterstitialAd", getFirebaseString(snapshot, "FbInterstitialAd", ""));
                        taskPreferenceClass.setDataType("FbBannerAd", getFirebaseString(snapshot, "FbBannerAd", ""));

                        String adxBanner = getFirebaseString(snapshot, "AdxBannerAdunitID", getFirebaseString(snapshot, "AdxBannerUnitID", ""));
                        taskPreferenceClass.setDataType("AdxBannerAdunitID", adxBanner);
                        taskPreferenceClass.setDataType("AdxBannerUnitID", adxBanner);

                        String adxInter = getFirebaseString(snapshot, "AdxInterstitalAdunitID", getFirebaseString(snapshot, "AdxInterstialUnitID", ""));
                        taskPreferenceClass.setDataType("AdxInterstitalAdunitID", adxInter);
                        taskPreferenceClass.setDataType("AdxInterstialUnitID", adxInter);

                        String adxReward = getFirebaseString(snapshot, "AdxRewardVideoUnitID", getFirebaseString(snapshot, "AdxRewardUnitID", ""));
                        taskPreferenceClass.setDataType("AdxRewardVideoUnitID", adxReward);
                        taskPreferenceClass.setDataType("AdxRewardUnitID", adxReward);

                        String adxNative = getFirebaseString(snapshot, "AdxNativeUnitID", getFirebaseString(snapshot, "AdxNativeAdunitID", ""));
                        taskPreferenceClass.setDataType("AdxNativeUnitID", adxNative);
                        taskPreferenceClass.setDataType("AdxNativeAdunitID", adxNative);

                        String adxAppOpen = getFirebaseString(snapshot, "AdxAppOpenID", "");
                        taskPreferenceClass.setDataType("AdxAppOpenID", adxAppOpen);

                        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(Task_SplashScreenActivity.this);
                        if (!rc.isAdsGloballyEnabled()) {
                            taskPreferenceClass.setInt("NativeAdShow", 0);
                            taskPreferenceClass.setInt("BannerAdShow", 0);
                            taskPreferenceClass.setInt("MainScreenAd", 0);
                            taskPreferenceClass.setInt("StartScreen_AD", 0);
                            Task_AppOpenManager.AppOpenAdShow = 0;
                            taskPreferenceClass.setInt("InerstialClickCount", 0);
                        } else {
                            taskPreferenceClass.setInt("NativeAdShow", getFirebaseInt(snapshot, "NativeAdShow", 1));
                            taskPreferenceClass.setInt("BannerAdShow", getFirebaseInt(snapshot, "BannerAdShow", 1));
                            taskPreferenceClass.setInt("MainScreenAd", getFirebaseInt(snapshot, "MainScreenAd", 1));
                            taskPreferenceClass.setInt("StartScreen_AD", getFirebaseInt(snapshot, "StartScreen_AD", 1));
                            Task_AppOpenManager.AppOpenAdShow = getFirebaseInt(snapshot, "AppOpenAdShow", 1);
                            taskPreferenceClass.setInt("InerstialClickCount", getFirebaseInt(snapshot, "InerstialClickCount", 3));
                        }
                        taskPreferenceClass.setInt("NativeAdIntervalCount", getFirebaseInt(snapshot, "NativeAdIntervalCount", 0));
                        taskPreferenceClass.setInt("RewardUnlockEnabled", getFirebaseInt(snapshot, "RewardUnlockEnabled", 1));
                        taskPreferenceClass.setInt("FreeQuestionsCount", getFirebaseInt(snapshot, "FreeQuestionsCount", 20));
                        taskPreferenceClass.setInt("FreeSignsCount", getFirebaseInt(snapshot, "FreeSignsCount", 8));
                    } catch (Exception e) {
                        Log.e("FIREBASE_ADS", "❌ Error parsing Realtime Firebase data: " + e.getMessage());
                    }

                    try {
                        ((MyApplication) getApplication()).loadInterstitialAd();
                    } catch (Exception ignored) {}
                    checkAppUpdateAndProceed();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e("Firebase_Ads_data", "Database error: " + error.getMessage());
                    next();
                }
            });
            } catch (Exception e) {
                Log.e("Firebase_Ads_data", "Error connecting to Firebase: " + e.getMessage());
                next();
            }
        } else {
            next();
        }
    }

    private String getFirebaseString(DataSnapshot snapshot, String key, String defaultValue) {
        try {
            if (snapshot != null && snapshot.hasChild(key) && snapshot.child(key).getValue() != null) {
                String val = snapshot.child(key).getValue().toString().trim();
                if (!val.isEmpty()) return val;
            }
        } catch (Exception ignored) {}
        return defaultValue;
    }

    private int getFirebaseInt(DataSnapshot snapshot, String key, int defaultValue) {
        try {
            if (snapshot != null && snapshot.hasChild(key) && snapshot.child(key).getValue() != null) {
                return Integer.parseInt(snapshot.child(key).getValue().toString().trim());
            }
        } catch (Exception ignored) {}
        return defaultValue;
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
                        if (materialDialog != null && materialDialog.isShowing()) {
                            materialDialog.dismiss();
                        }
                        next();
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
                    next();
                }
            });

            materialDialog.show();
        });
    }

    private void startIntent() {
        int splashPref = taskPreferenceClass.getInt("splashscreen", 1);
        
        if (splashPref == 1) {
            // Option 1: Show App Open Ad on Splash (with automatic Interstitial fallback)
            callStartActivity();
        } else if (splashPref == 3) {
            // Option 3: Show Google Interstitial Ad on Splash
            showSplashInterstitialAd();
        } else if (splashPref == 2) {
            // Option 2: Show Facebook Interstitial Ad on Splash
            showSplashFbInterstitialAd();
        } else {
            // Option 0: Direct to main app without any ads on Splash
            callMainActivity();
        }
    }

    private void showSplashInterstitialAd() {
        MyApplication.forceShowInterstitialAd(this, new Task_InterstitialAdManager.OnAdLoadInterface() {
            @Override
            public void onAdClose() {
                callMainActivity();
            }
        });
    }

    private void showSplashFbInterstitialAd() {
        String fbId = taskPreferenceClass.getAdsId("FbInterstitialAd");
        if (fbId == null || fbId.trim().isEmpty()) {
            callMainActivity();
            return;
        }
        try {
            interstitialFB = new com.facebook.ads.InterstitialAd(this, fbId.trim());
            com.facebook.ads.InterstitialAdListener listener = new com.facebook.ads.InterstitialAdListener() {
                @Override
                public void onInterstitialDisplayed(com.facebook.ads.Ad ad) {}
                @Override
                public void onInterstitialDismissed(com.facebook.ads.Ad ad) {
                    callMainActivity();
                }
                @Override
                public void onError(com.facebook.ads.Ad ad, com.facebook.ads.AdError adError) {
                    callMainActivity();
                }
                @Override
                public void onAdLoaded(com.facebook.ads.Ad ad) {
                    if (interstitialFB != null) interstitialFB.show();
                }
                @Override
                public void onAdClicked(com.facebook.ads.Ad ad) {}
                @Override
                public void onLoggingImpression(com.facebook.ads.Ad ad) {}
            };
            interstitialFB.loadAd(interstitialFB.buildLoadAdConfig().withAdListener(listener).build());
        } catch (Exception e) {
            callMainActivity();
        }
    }
    public void callStartActivity() {
        Application application = getApplication();
        ((MyApplication) application).showAdIfAvailable(Task_SplashScreenActivity.this, () -> {
            MyApplication.isAdsSplash = false;

            Intent intent = new Intent(getApplicationContext(), Task_AnticipationActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        });
    }

    public void callMainActivity() {
        MyApplication.isAdsSplash = false;
        // Continuous Preload Loop: Preload App Open ad as user enters main app
        try {
            if (((MyApplication) getApplication()).taskAppOpenManager != null) {
                ((MyApplication) getApplication()).taskAppOpenManager.fetchAd();
            }
        } catch (Exception ignored) {}



        Intent intent = new Intent(getApplicationContext(), Task_AnticipationActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}








