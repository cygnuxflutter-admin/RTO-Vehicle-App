package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_AdBlockDetector;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.GlobalTracker;

public class AllBaseActivity extends AppCompatActivity {
    private static final String TAG = "AllBaseActivity";
    BroadcastReceiver h;
    boolean i = false;
    private AlertDialog mInternetDialog;
    private Dialog mAdBlockDialog;
    private boolean mIsAdBlockChecking = false;
    private boolean mPendingAdBlockRecheck = false;

    public static boolean getConnectivityStatus(Context context) {
        if (context == null) return true;
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return true;
            NetworkInfo activeNetworkInfo = cm.getActiveNetworkInfo();
            return activeNetworkInfo != null && activeNetworkInfo.isConnected();
        } catch (Exception e) {
            return true;
        }
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setView(getLayoutInflater().inflate(R.layout.aa_dialog_no_internet, (ViewGroup) null));
            mInternetDialog = builder.create();
            mInternetDialog.setCancelable(false);
            if (mInternetDialog.getWindow() != null) {
                mInternetDialog.getWindow().setBackgroundDrawable(new ColorDrawable(0));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (this.i && this.h != null) {
            try {
                this.i = false;
                unregisterReceiver(this.h);
            } catch (Exception e) {
                Log.e(TAG, "onPause: unregisterReceiver = " + e);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        try {
            GlobalTracker.from(this).logScreenView(this, getScreenTrackingName());
        } catch (Exception e) {
            Log.e(TAG, "onResume: logScreenView error = " + e.getMessage());
        }

        try {
            // Check internet connectivity immediately on resume
            if (!getConnectivityStatus(this)) {
                dismissAdBlockDialog();
                if (mInternetDialog != null && !mInternetDialog.isShowing() && !isFinishing()) {
                    mInternetDialog.show();
                }
            } else {
                if (mInternetDialog != null && mInternetDialog.isShowing()) {
                    mInternetDialog.dismiss();
                }
                // Check if Ad Blocker or Private DNS is active (force fresh check if returning from Settings)
                boolean forceRecheck = mPendingAdBlockRecheck;
                mPendingAdBlockRecheck = false;
                checkAdBlockStatus(forceRecheck);
            }

            BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    try {
                        if (AllBaseActivity.getConnectivityStatus(context)) {
                            if (mInternetDialog != null && mInternetDialog.isShowing()) {
                                mInternetDialog.dismiss();
                            }
                            checkAdBlockStatus(false);
                        } else {
                            dismissAdBlockDialog();
                            if (mInternetDialog != null && !mInternetDialog.isShowing() && !AllBaseActivity.this.isFinishing()) {
                                mInternetDialog.show();
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            this.h = broadcastReceiver;
            this.i = true;
            if (Build.VERSION.SDK_INT >= 33) {
                registerReceiver(broadcastReceiver, new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE"), Context.RECEIVER_EXPORTED);
            } else {
                registerReceiver(broadcastReceiver, new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Check whether an ad blocker / Private DNS is active
     */
    public void checkAdBlockStatus(boolean force) {
        if (isFinishing() || isDestroyed()) return;
        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc =
                com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(this);
        if (!rc.isAdsGloballyEnabled() || !rc.isAdBlockDetectionEnabled()) {
            dismissAdBlockDialog();
            return;
        }
        Task_AdBlockDetector.checkAdBlocker(this, force, isBlocked -> {
            if (isFinishing() || isDestroyed()) return;
            if (isBlocked) {
                showAdBlockDialog();
            } else {
                dismissAdBlockDialog();
            }
        });
    }

    /**
     * Show non-cancelable Ad Blocker Dialog, preventing user from working in the app
     */
    public void showAdBlockDialog() {
        if (isFinishing() || isDestroyed()) return;
        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc =
                com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(this);
        if (!rc.isAdsGloballyEnabled() || !rc.isAdBlockDetectionEnabled()) {
            dismissAdBlockDialog();
            return;
        }
        try {
            if (mAdBlockDialog == null) {
                mAdBlockDialog = new Dialog(this);
                mAdBlockDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                mAdBlockDialog.setContentView(R.layout.aa_dialog_ad_block);
                mAdBlockDialog.setCancelable(false);
                mAdBlockDialog.setCanceledOnTouchOutside(false);
                if (mAdBlockDialog.getWindow() != null) {
                    mAdBlockDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    mAdBlockDialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                }

                // Primary Action: Open Settings
                TextView btnOpenSettings = mAdBlockDialog.findViewById(R.id.btn_open_settings);
                if (btnOpenSettings != null) {
                    btnOpenSettings.setOnClickListener(v -> {
                        mPendingAdBlockRecheck = true;
                        Task_AdBlockDetector.clearCache();
                        Task_AdBlockDetector.openDnsSettings(AllBaseActivity.this);
                    });
                }

                // Secondary Action: Check Again with Progress Feedback
                View btnCheckAgainLayout = mAdBlockDialog.findViewById(R.id.btn_check_again_layout);
                ProgressBar pbChecking = mAdBlockDialog.findViewById(R.id.pb_checking);
                TextView btnCheckAgainText = mAdBlockDialog.findViewById(R.id.btn_check_again_text);

                if (btnCheckAgainLayout != null) {
                    btnCheckAgainLayout.setOnClickListener(v -> {
                        if (mIsAdBlockChecking) return;
                        mIsAdBlockChecking = true;
                        if (pbChecking != null) pbChecking.setVisibility(View.VISIBLE);
                        if (btnCheckAgainText != null) btnCheckAgainText.setText("Checking...");

                        Task_AdBlockDetector.checkAdBlocker(AllBaseActivity.this, true, isBlocked -> {
                            mIsAdBlockChecking = false;
                            if (pbChecking != null) pbChecking.setVisibility(View.GONE);
                            if (btnCheckAgainText != null) btnCheckAgainText.setText("Check Again");

                            if (!isBlocked) {
                                Toast.makeText(AllBaseActivity.this, "Ad blocker disabled! Thank you.", Toast.LENGTH_SHORT).show();
                                dismissAdBlockDialog();
                            } else {
                                Toast.makeText(AllBaseActivity.this, "Ad blocker is still active! Please disable Private DNS / VPN to continue.", Toast.LENGTH_LONG).show();
                            }
                        });
                    });
                }

                // Tertiary Action: Exit App
                TextView btnExit = mAdBlockDialog.findViewById(R.id.btn_exit_app);
                if (btnExit != null) {
                    btnExit.setOnClickListener(v -> finishAffinity());
                }

                // Prevent dismissing with back key; exit app if user presses back while blocked
                mAdBlockDialog.setOnKeyListener((dialogInterface, keyCode, keyEvent) -> {
                    if (keyCode == KeyEvent.KEYCODE_BACK && keyEvent.getAction() == KeyEvent.ACTION_UP) {
                        finishAffinity();
                        return true;
                    }
                    return false;
                });
            }

            if (!mAdBlockDialog.isShowing() && !isFinishing() && !isDestroyed()) {
                mAdBlockDialog.show();
                if (mAdBlockDialog.getWindow() != null) {
                    int screenWidth = getResources().getDisplayMetrics().widthPixels;
                    int maxDialogWidth = (int) (380 * getResources().getDisplayMetrics().density);
                    int targetWidth = (int) (screenWidth * 0.90f);
                    int finalWidth = Math.min(targetWidth, maxDialogWidth);
                    mAdBlockDialog.getWindow().setLayout(finalWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
                    mAdBlockDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    View cardRoot = mAdBlockDialog.findViewById(R.id.dialog_card_root);
                    if (cardRoot != null) {
                        int p = (int) (24 * getResources().getDisplayMetrics().density);
                        cardRoot.setPadding(p, p, p, p);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "showAdBlockDialog error: " + e.getMessage());
        }
    }

    public void dismissAdBlockDialog() {
        try {
            if (mAdBlockDialog != null && mAdBlockDialog.isShowing()) {
                mAdBlockDialog.dismiss();
            }
        } catch (Exception ignored) {
        }
    }

    public boolean isAdBlockDialogShowing() {
        return mAdBlockDialog != null && mAdBlockDialog.isShowing();
    }

    @Override
    public void onBackPressed() {
        if (isAdBlockDialogShowing()) {
            finishAffinity();
            return;
        }
        if (com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_LoadAds.isScreenLocked(this)) {
            Log.d("FIREBASE_ADS", "Back navigation paused while banner ad is loading (max 3s)");
            return;
        }
        try {
            GlobalTracker.from(this).logNavigationBack(getScreenTrackingName(), "system_back");
        } catch (Exception e) {
            Log.e(TAG, "onBackPressed: logNavigationBack error = " + e.getMessage());
        }
        super.onBackPressed();
    }

    public void trackToolbarBack() {
        try {
            GlobalTracker.from(this).logNavigationBack(getScreenTrackingName(), "toolbar_back");
        } catch (Exception e) {
            Log.e(TAG, "trackToolbarBack error = " + e.getMessage());
        }
    }

    public String getScreenTrackingName() {
        String simpleName = getClass().getSimpleName();
        if (simpleName.startsWith("Task_")) {
            return simpleName.substring(5);
        }
        return simpleName;
    }

    @Override
    public void startActivity(Intent intent) {
        checkAndMarkExternalIntent(intent);
        super.startActivity(intent);
    }

    @Override
    public void startActivityForResult(Intent intent, int requestCode) {
        checkAndMarkExternalIntent(intent);
        super.startActivityForResult(intent, requestCode);
    }

    private void checkAndMarkExternalIntent(Intent intent) {
        try {
            if (intent != null) {
                if (intent.getComponent() != null && !getPackageName().equals(intent.getComponent().getPackageName())) {
                    com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_AppOpenManager.setReturningFromIntent(true);
                } else if (intent.getAction() != null && !intent.getAction().startsWith(getPackageName())) {
                    String action = intent.getAction();
                    if (action.startsWith("android.intent.action.") || action.startsWith("android.settings.") || action.equals(Intent.ACTION_VIEW) || action.equals(Intent.ACTION_SEND) || action.equals(Intent.ACTION_PICK) || action.equals(Intent.ACTION_GET_CONTENT)) {
                        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_AppOpenManager.setReturningFromIntent(true);
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    public void Go_ad_Page(Intent intent) {
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mInternetDialog != null && mInternetDialog.isShowing()) {
            try {
                mInternetDialog.dismiss();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        dismissAdBlockDialog();
        if (this.i && this.h != null) {
            try {
                this.i = false;
                unregisterReceiver(this.h);
            } catch (Exception e) {
                Log.e(TAG, "onDestroy: unregisterReceiver = " + e);
            }
        }
    }
}
