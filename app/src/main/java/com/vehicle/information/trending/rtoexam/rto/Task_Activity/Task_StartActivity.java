package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.vehicle.information.trending.rtoexam.rto.Task_Adapter.Task_FuelAdapter;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_FuelModel;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_Constant;

import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_LoadAds;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.GlobalReferenceEngine;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdLogRecorder;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.MyApplication;

import org.jsoup.Jsoup;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;

import com.onesignal.OneSignal;

public class Task_StartActivity extends AllBaseActivity implements GlobalReferenceEngine.Callback{

    private static final String TAG = "123";
    ArrayList<Task_FuelModel> FuelList;
    String cityId;
    String cityName;
    public OutputStream outputStream;
    TextView textView8, textView9;
    RecyclerView fuelRec;
    boolean doubleBackToExitPressedOnce = false;
    private Task_PreferenceClass taskPreferenceClass;
    RelativeLayout rl_collapsible,rl_banner_ad;
    View fuelLoader;
    private boolean isStarting = false;
    private Task_FuelAdapter fuelAdapter;
    private GetData getDataTask;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setBackgroundDrawableResource(R.color.theme_bg);
        setContentView(R.layout.task_start_activity);
        // Notifications permission requested gracefully on MainActivity to avoid freezing Start screen
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_RatingManager.recordAppOpen(this);
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_RatingManager.maybeShowRatingDialog(this);

        taskPreferenceClass = new Task_PreferenceClass(this);
        rl_collapsible = findViewById(R.id.rl_collapsible);
        rl_banner_ad = findViewById(R.id.rl_banner_ad);
        View adsView = findViewById(R.id.ads);
        RelativeLayout native_banner_ad_container = findViewById(R.id.native_banner_ad_container);

        RelativeLayout rl_ad = findViewById(R.id.rl_ad);
        int adPref = taskPreferenceClass.getInt("StartScreen_AD", 0);
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        boolean isBannerEnabled = rc.isBannerAdEnabled(this) && Task_NetworkUtils.isNetworkAvailable(this);
        boolean isNativeEnabled = rc.isNativeAdEnabled(this) && Task_NetworkUtils.isNetworkAvailable(this);
        if (!isBannerEnabled && !isNativeEnabled) {
            if (rl_collapsible != null) rl_collapsible.setVisibility(View.GONE);
            if (adsView != null) adsView.setVisibility(View.GONE);
            if (rl_banner_ad != null) rl_banner_ad.setVisibility(View.GONE);
        } else if (adPref == 1 && isBannerEnabled) {
            if (rl_collapsible != null) rl_collapsible.setVisibility(View.GONE);
            if (adsView != null) adsView.setVisibility(View.GONE);
            if (rl_banner_ad != null) {
                rl_banner_ad.setVisibility(View.VISIBLE);
                Task_LoadAds.loadCollapsibleBanner(this, "bottom", rl_ad != null ? rl_ad : rl_banner_ad);
            }
        } else if (adPref == 2 && isBannerEnabled) {
            if (rl_collapsible != null) rl_collapsible.setVisibility(View.GONE);
            if (adsView != null) adsView.setVisibility(View.GONE);
            if (rl_banner_ad != null) rl_banner_ad.setVisibility(View.VISIBLE);
            Task_LoadAds.loadAdmobBannerAd(this, rl_ad != null ? rl_ad : rl_banner_ad);
        } else if (adPref == 3 && isNativeEnabled) {
            if (rl_collapsible != null) rl_collapsible.setVisibility(View.GONE);
            if (adsView != null) adsView.setVisibility(View.VISIBLE);
            if (rl_banner_ad != null) rl_banner_ad.setVisibility(View.GONE);
            if (native_banner_ad_container != null) {
                String nativeLayout = taskPreferenceClass.getDataType("StartScreen_NativeLayout", "compact").trim().toLowerCase();
                Task_NativeAdUtil.LayoutType layoutType = Task_NativeAdUtil.LayoutType.COMPACT;
                if ("standard".equals(nativeLayout) || "large".equals(nativeLayout)) {
                    layoutType = Task_NativeAdUtil.LayoutType.STANDARD;
                } else if ("medium".equals(nativeLayout)) {
                    layoutType = Task_NativeAdUtil.LayoutType.MEDIUM;
                }
                Task_NativeAdUtil.loadNativeAd(native_banner_ad_container, this, layoutType);
            }
        } else if (adPref == 4 && isNativeEnabled) {
            if (rl_collapsible != null) rl_collapsible.setVisibility(View.GONE);
            if (adsView != null) adsView.setVisibility(View.VISIBLE);
            if (rl_banner_ad != null) rl_banner_ad.setVisibility(View.GONE);
            if (native_banner_ad_container != null) {
                Task_NativeAdUtil.loadNativeAd(native_banner_ad_container, this, Task_NativeAdUtil.LayoutType.STANDARD);
            }
        } else if (isBannerEnabled) {
            if (rl_collapsible != null) rl_collapsible.setVisibility(View.GONE);
            if (adsView != null) adsView.setVisibility(View.GONE);
            if (rl_banner_ad != null) {
                rl_banner_ad.setVisibility(View.VISIBLE);
                Task_LoadAds.loadAdmobBannerAd(this, rl_ad != null ? rl_ad : rl_banner_ad);
            }
        } else {
            if (rl_collapsible != null) rl_collapsible.setVisibility(View.GONE);
            if (adsView != null) adsView.setVisibility(View.GONE);
            if (rl_banner_ad != null) rl_banner_ad.setVisibility(View.GONE);
        }

        View cardHero = findViewById(R.id.card_start_hero);
        if (cardHero != null) {
            Task_AnimationHelper.applyTouchFeedback(cardHero);
            cardHero.setOnClickListener(this::onClick);
        }
        View startBtn = findViewById(R.id.start);
        if (startBtn != null) {
            Task_AnimationHelper.applyTouchFeedback(startBtn);
            startBtn.setOnClickListener(this::onClick);
        }
        View rateBtn = findViewById(R.id.rate);
        if (rateBtn != null) {
            Task_AnimationHelper.applyTouchFeedback(rateBtn);
            rateBtn.setOnClickListener(this::onClick);
        }
        View shareBtn = findViewById(R.id.share);
        if (shareBtn != null) {
            Task_AnimationHelper.applyTouchFeedback(shareBtn);
            shareBtn.setOnClickListener(this::onClick);
        }
        View privacyBtn = findViewById(R.id.privacy);
        if (privacyBtn != null) {
            Task_AnimationHelper.applyTouchFeedback(privacyBtn);
            privacyBtn.setOnClickListener(this::onClick);
        }

        View fuelCard = findViewById(R.id.fuelInclude);
        if (fuelCard != null) {
            Task_AnimationHelper.animateSlideUpEntrance(fuelCard, 40f, 380, 50);
        }
        if (startBtn != null) {
            Task_AnimationHelper.animateSlideUpEntrance(startBtn, 50f, 400, 120);
        }
        View bottomButtonsRow = findViewById(R.id.rate) != null && findViewById(R.id.rate).getParent() instanceof View
                ? (View) findViewById(R.id.rate).getParent() : null;
        if (bottomButtonsRow != null) {
            Task_AnimationHelper.animateSlideUpEntrance(bottomButtonsRow, 40f, 380, 180);
        }

        this.FuelList = new ArrayList<>();
        textView8 = findViewById(R.id.textView8);
        textView9 = findViewById(R.id.textView9);
        fuelRec = findViewById(R.id.fuel_rec);
        fuelLoader = findViewById(R.id.fuel_loader);

        SharedPreferences sharedPreferences = getSharedPreferences(Task_Constant.MY_PREFS_NAME, 0);
        this.cityName = sharedPreferences.getString("cityName", "Kolkata");
        this.cityId = sharedPreferences.getString("cityId", "4");
        if (textView8 != null) {
            textView8.setText(this.cityName);
        }
        loadFuelData();

        if (this.textView9 != null) {
            this.textView9.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Next_FuelCityActivity();
                }
            });
        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        isStarting = false;
        View sBtn = findViewById(R.id.start);
        View cHero = findViewById(R.id.card_start_hero);
        if (sBtn != null) sBtn.setEnabled(true);
        if (cHero != null) cHero.setEnabled(true);
        GlobalReferenceEngine.setCallback(Task_StartActivity.this);
        GlobalReferenceEngine.updateConfig();
        SharedPreferences sharedPreferences = getSharedPreferences(Task_Constant.MY_PREFS_NAME, 0);
        String savedCity = sharedPreferences.getString("cityName", "Kolkata");
        String savedId = sharedPreferences.getString("cityId", "4");
        if (this.cityName == null || !this.cityName.equals(savedCity) || this.FuelList == null || this.FuelList.isEmpty()) {
            this.cityName = savedCity;
            this.cityId = savedId;
            if (textView8 != null) {
                textView8.setText(this.cityName);
            }
            loadFuelData();
        }
    }

    private void loadFuelData() {
        if (fuelLoader != null && (fuelAdapter == null || fuelAdapter.getItemCount() == 0)) {
            fuelLoader.setVisibility(View.VISIBLE);
        }
        if (fuelRec != null && (fuelAdapter == null || fuelAdapter.getItemCount() == 0)) {
            fuelRec.setVisibility(View.GONE);
        }
        if (getDataTask != null && getDataTask.getStatus() == AsyncTask.Status.RUNNING) {
            getDataTask.cancel(true);
        }
        getDataTask = new GetData();
        getDataTask.execute();
    }

    private void Next_FuelCityActivity() {
        MyApplication.showInterstitialAd(Task_StartActivity.this, () ->
            startActivity(new Intent(Task_StartActivity.this, Task_FuelCityActivity.class))
        );
    }
    @Override
    public void onConfigLoaded() {

    }

    private class GetData extends AsyncTask<Void, Void, ArrayList<Task_FuelModel>> {
        @Override
        public ArrayList<Task_FuelModel> doInBackground(Void... voids) {
            ArrayList<Task_FuelModel> localList = new ArrayList<>();
            String fetchId = Task_StartActivity.this.cityId;
            if (fetchId == null || fetchId.equals("0") || fetchId.trim().isEmpty()) {
                fetchId = "4";
            }
            try {
                Elements select = Jsoup.connect("https://www.mypetrolprice.com/" + fetchId + "/Fuel-prices-in-Kolkata")
                        .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                        .timeout(8000)
                        .get()
                        .select("div.OuterDiv");
                int size = select.size();
                for (int i = 0; i < size; i++) {
                    if (isCancelled()) return localList;
                    String name = select.eq(i).select("div.UCFuelName").text();
                    if (!name.isEmpty()) {
                        localList.add(new Task_FuelModel(
                                name,
                                select.eq(i).select("div.Italic").text(),
                                select.eq(i).select("span.day").text(),
                                select.eq(i).select("span.month").text(),
                                select.eq(i).select("span.year").text(),
                                select.eq(i).select("div.fnt27").text(),
                                select.eq(i).select("div.fnt18").text(),
                                name
                        ));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (localList.isEmpty()) {
                java.text.SimpleDateFormat sdfDay = new java.text.SimpleDateFormat("dd", java.util.Locale.getDefault());
                java.text.SimpleDateFormat sdfMonth = new java.text.SimpleDateFormat("MMM", java.util.Locale.getDefault());
                java.text.SimpleDateFormat sdfYear = new java.text.SimpleDateFormat("yyyy", java.util.Locale.getDefault());
                java.util.Date now = new java.util.Date();
                String dayStr = sdfDay.format(now);
                String monthStr = sdfMonth.format(now);
                String yearStr = sdfYear.format(now);

                localList.add(new Task_FuelModel("Petrol", "Petrol Price", dayStr, monthStr, yearStr, "₹ 101.50", "0.00", "Petrol"));
                localList.add(new Task_FuelModel("Diesel", "Diesel Price", dayStr, monthStr, yearStr, "₹ 89.70", "0.00", "Diesel"));
                localList.add(new Task_FuelModel("CNG", "CNG Price", dayStr, monthStr, yearStr, "₹ 76.20", "0.00", "CNG"));
                localList.add(new Task_FuelModel("AutoGas", "AutoGas Price", dayStr, monthStr, yearStr, "₹ 52.40", "0.00", "AutoGas"));
            }
            return localList;
        }

        @Override
        public void onPostExecute(ArrayList<Task_FuelModel> result) {
            super.onPostExecute(result);
            if (isFinishing() || isDestroyed() || isCancelled()) return;

            if (fuelLoader != null) {
                fuelLoader.setVisibility(View.GONE);
            }
            if (result != null && !result.isEmpty()) {
                if (FuelList == null) {
                    FuelList = new ArrayList<>();
                }
                FuelList.clear();
                FuelList.addAll(result);

                if (fuelRec != null) {
                    if (fuelAdapter == null) {
                        fuelAdapter = new Task_FuelAdapter(Task_StartActivity.this, FuelList);
                        fuelRec.setLayoutManager(new LinearLayoutManager(Task_StartActivity.this, RecyclerView.HORIZONTAL, false));
                        fuelRec.setAdapter(fuelAdapter);
                    } else {
                        fuelAdapter.updateData(FuelList);
                    }
                    fuelRec.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    public void onClick(View view) {
        if (view != null) {
            Task_AnimationHelper.performClickPunch(view);
        }
        switch (view.getId()) {

            case R.id.privacy:
                Intent privacyIntent = new Intent(Task_StartActivity.this, Task_DetailActivity.class);
                privacyIntent.putExtra("position", "Privacy Policy");
                privacyIntent.putExtra("main_url", "file:///android_asset/privacy_policy.html");
                startActivity(privacyIntent);
                return;
            case R.id.rate :
                com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_RatingManager.showRatingDialog(this, null);
                return;
            case R.id.share:
                ShareApp();
                return;
            case R.id.card_start_hero:
            case R.id.start:
                if (isStarting) {
                    return;
                }
                isStarting = true;
                View sBtn = findViewById(R.id.start);
                View cHero = findViewById(R.id.card_start_hero);
                if (sBtn != null) sBtn.setEnabled(false);
                if (cHero != null) cHero.setEnabled(false);

                MyApplication.showInterstitialAdWithLoader(Task_StartActivity.this, () -> {
                    isStarting = false;
                    if (sBtn != null) sBtn.setEnabled(true);
                    if (cHero != null) cHero.setEnabled(true);
                    startActivity(new Intent(Task_StartActivity.this, Task_MainActivity.class));
                });
                return;
            default:
                return;
        }
    }

    private boolean checkAndRequestPermissions() {
        ArrayList<String> arrayList = new ArrayList<>();
        if (Build.VERSION.SDK_INT < 33) {
            int checkSelfPermission = ContextCompat.checkSelfPermission(this, "android.permission.READ_EXTERNAL_STORAGE");
            int checkSelfPermission2 = ContextCompat.checkSelfPermission(this, "android.permission.WRITE_EXTERNAL_STORAGE");
            if (checkSelfPermission2 != 0) {
                arrayList.add("android.permission.WRITE_EXTERNAL_STORAGE");
            }
            if (checkSelfPermission != 0) {
                arrayList.add("android.permission.READ_EXTERNAL_STORAGE");
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != 0) {
                arrayList.add(android.Manifest.permission.POST_NOTIFICATIONS);
            }
        }
        if (arrayList.isEmpty()) {
            return true;
        }
        ActivityCompat.requestPermissions(this, arrayList.toArray(new String[0]), 1);
        return false;
    }

    @Override
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i != 6 || iArr[0] == 0 || Build.VERSION.SDK_INT < 23 || checkSelfPermission("android.permission.READ_EXTERNAL_STORAGE") == PackageManager.PERMISSION_GRANTED) {
            return;
        }
        requestPermissions(new String[]{"android.permission.READ_EXTERNAL_STORAGE"}, 6);
    }

    public void StoreLink() {
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(this, "You don't have Google Play installed", Toast.LENGTH_LONG).show();
        }
    }

    private void ShareApp() {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        intent.putExtra("android.intent.extra.SUBJECT", getResources().getString(R.string.app_name));
        intent.putExtra("android.intent.extra.TEXT", "https://play.google.com/store/apps/details?id=" + getPackageName());
        startActivity(Intent.createChooser(intent, "Share Link"));
    }

    @Override
    public void onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            moveTaskToBack(true);
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(1);
            return;
        }
        this.doubleBackToExitPressedOnce = true;
        Toast.makeText(this, "double tap to exit!", Toast.LENGTH_SHORT).show();
        new Handler(Looper.getMainLooper()).postDelayed(() -> doubleBackToExitPressedOnce = false, 2000);

    }

    @Override
    public void onDestroy() {
        if (getDataTask != null) {
            getDataTask.cancel(true);
            getDataTask = null;
        }
        super.onDestroy();
    }
}


