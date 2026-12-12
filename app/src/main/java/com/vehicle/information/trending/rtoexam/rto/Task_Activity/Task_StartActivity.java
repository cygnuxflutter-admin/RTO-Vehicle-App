package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.vehicle.information.trending.rtoexam.rto.Task_Adapter.Task_FuelAdapter;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_FuelModel;
import com.vehicle.information.trending.rtoexam.rto.R;

import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_LoadAds;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FuelRateHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.GlobalReferenceEngine;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import com.vehicle.information.trending.rtoexam.rto.MyApplication;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class Task_StartActivity extends AllBaseActivity implements GlobalReferenceEngine.Callback{

    private static final String TAG = "123";
    ArrayList<Task_FuelModel> FuelList;
    String cityId;
    String cityName;
    public OutputStream outputStream;
    TextView textView8, textView9;
    TextView tvMarketSummary, tvMarketRangeHint;
    RecyclerView fuelRec;
    boolean doubleBackToExitPressedOnce = false;
    private Task_PreferenceClass taskPreferenceClass;
    RelativeLayout rl_banner_ad;
    LinearLayout llCityChips;
    View fuelLoader;
    private ObjectAnimator liveDotAnimator;
    private boolean isStarting = false;
    private Task_FuelAdapter fuelAdapter;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setBackgroundDrawableResource(R.color.theme_bg);
        setContentView(R.layout.task_start_activity);
        // Notifications permission requested gracefully on MainActivity to avoid freezing Start screen
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_RatingManager.recordAppOpen(this);
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_RatingManager.maybeShowRatingDialog(this);

        taskPreferenceClass = new Task_PreferenceClass(this);
        rl_banner_ad = findViewById(R.id.rl_banner_ad);
        RelativeLayout rl_ad = findViewById(R.id.rl_ad);

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        int adPref = taskPreferenceClass.getInt("StartScreen_AD", 0);
        boolean isBannerEnabled = rc.isBannerAdEnabled(this) && Task_NetworkUtils.isNetworkAvailable(this);
        if (isBannerEnabled && rl_banner_ad != null) {
            rl_banner_ad.setVisibility(View.VISIBLE);
            if (adPref == 1) {
                Task_LoadAds.loadCollapsibleBanner(this, "bottom", rl_ad != null ? rl_ad : rl_banner_ad);
            } else {
                Task_LoadAds.loadAdmobBannerAd(this, rl_ad != null ? rl_ad : rl_banner_ad);
            }
        } else if (rl_banner_ad != null) {
            rl_banner_ad.setVisibility(View.GONE);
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
        tvMarketSummary = findViewById(R.id.tv_market_summary);
        tvMarketRangeHint = findViewById(R.id.tv_market_range_hint);
        fuelRec = findViewById(R.id.fuel_rec);
        fuelLoader = findViewById(R.id.fuel_loader);
        llCityChips = findViewById(R.id.ll_city_chips);
        View liveDot = findViewById(R.id.v_live_dot);
        if (liveDot != null) {
            liveDotAnimator = ObjectAnimator.ofFloat(liveDot, "alpha", 1.0f, 0.25f);
            liveDotAnimator.setDuration(900);
            liveDotAnimator.setRepeatCount(ValueAnimator.INFINITE);
            liveDotAnimator.setRepeatMode(ValueAnimator.REVERSE);
            liveDotAnimator.start();
        }

        String[] cityInfo = Task_FuelRateHelper.ensureActiveCity(this);
        this.cityName = cityInfo[0];
        this.cityId = cityInfo[1];
        if (textView8 != null) {
            textView8.setText(this.cityName + " • Updated Daily");
        }
        renderPinnedCityChips();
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
        if (sBtn != null) sBtn.setEnabled(true);
        GlobalReferenceEngine.setCallback(Task_StartActivity.this);
        GlobalReferenceEngine.updateConfig();
        String[] cityInfo = Task_FuelRateHelper.ensureActiveCity(this);
        String savedCity = cityInfo[0];
        String savedId = cityInfo[1];
        renderPinnedCityChips();
        if (this.cityName == null || !this.cityName.equals(savedCity) || this.FuelList == null || this.FuelList.isEmpty()) {
            this.cityName = savedCity;
            this.cityId = savedId;
            if (textView8 != null) {
                textView8.setText(this.cityName + " • Updated Daily");
            }
            if (FuelList != null) {
                FuelList.clear();
            }
            loadFuelData();
        }
    }

    private void renderPinnedCityChips() {
        if (llCityChips == null) return;
        llCityChips.removeAllViews();

        List<Task_FuelRateHelper.CityEntry> pinnedCities = Task_FuelRateHelper.getPinnedCities(this);
        float density = getResources().getDisplayMetrics().density;
        int primaryColor = ContextCompat.getColor(this, R.color.theme_primary);

        for (int i = 0; i < pinnedCities.size(); i++) {
            final Task_FuelRateHelper.CityEntry entry = pinnedCities.get(i);
            final boolean isSelected = this.cityName != null && this.cityName.equalsIgnoreCase(entry.name);

            LinearLayout chipLayout = new LinearLayout(this);
            chipLayout.setOrientation(LinearLayout.HORIZONTAL);
            chipLayout.setGravity(Gravity.CENTER_VERTICAL);
            chipLayout.setPadding((int) (10 * density), (int) (5 * density), (int) (10 * density), (int) (5 * density));

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(16 * density);
            if (isSelected) {
                bg.setColor(Color.WHITE);
            } else {
                bg.setColor(Color.parseColor("#26FFFFFF"));
                bg.setStroke((int) density, Color.parseColor("#4DFFFFFF"));
            }
            chipLayout.setBackground(bg);

            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            chipLp.setMarginEnd((int) (7 * density));
            chipLayout.setLayoutParams(chipLp);

            TextView tvCity = new TextView(this);
            tvCity.setText(entry.name);
            tvCity.setTextSize(11.5f);
            tvCity.setTypeface(null, isSelected ? Typeface.BOLD : Typeface.NORMAL);
            tvCity.setTextColor(isSelected ? primaryColor : Color.WHITE);
            chipLayout.addView(tvCity);

            chipLayout.setOnClickListener(v -> {
                if (this.cityName != null && this.cityName.equalsIgnoreCase(entry.name)) return;
                Task_FuelRateHelper.setActiveCity(Task_StartActivity.this, entry.name, entry.id);
                this.cityName = entry.name;
                this.cityId = entry.id;
                if (textView8 != null) {
                    textView8.setText(this.cityName + " • Updated Daily");
                }
                if (FuelList != null) FuelList.clear();
                renderPinnedCityChips();
                loadFuelData();
            });

            if (pinnedCities.size() > 1) {
                TextView tvRemove = new TextView(this);
                tvRemove.setText("×");
                tvRemove.setTextSize(13f);
                tvRemove.setTypeface(null, Typeface.BOLD);
                tvRemove.setTextColor(isSelected ? Color.parseColor("#64748B") : Color.parseColor("#DBEAFE"));
                tvRemove.setPadding((int) (6 * density), 0, 0, 0);
                tvRemove.setOnClickListener(v -> {
                    Task_FuelRateHelper.removePinnedCity(Task_StartActivity.this, entry.name);
                    String[] updated = Task_FuelRateHelper.ensureActiveCity(Task_StartActivity.this);
                    boolean activeChanged = this.cityName == null || !this.cityName.equalsIgnoreCase(updated[0]);
                    this.cityName = updated[0];
                    this.cityId = updated[1];
                    if (textView8 != null) {
                        textView8.setText(this.cityName + " • Updated Daily");
                    }
                    renderPinnedCityChips();
                    if (activeChanged) {
                        if (FuelList != null) FuelList.clear();
                        loadFuelData();
                    }
                });
                chipLayout.addView(tvRemove);
            }

            llCityChips.addView(chipLayout);
        }
    }

    private void loadFuelData() {
        final String targetCityId = this.cityId;
        final String targetCityName = this.cityName;

        if (Task_FuelRateHelper.hasRealRatesCached(this, targetCityId)) {
            ArrayList<Task_FuelModel> instantRates = Task_FuelRateHelper.getInstantRates(this, targetCityId, targetCityName);
            if (instantRates != null && !instantRates.isEmpty()) {
                applyFuelRatesToUi(instantRates, true);
            }
        } else {
            if (FuelList != null) {
                FuelList.clear();
            }
            if (tvMarketSummary != null) {
                tvMarketSummary.setText("Syncing live market trend...");
            }
            if (tvMarketRangeHint != null) {
                tvMarketRangeHint.setText("Tap row for 7D");
            }
            if (fuelLoader != null) {
                fuelLoader.setVisibility(View.VISIBLE);
            }
            if (fuelRec != null) {
                fuelRec.setVisibility(View.GONE);
            }
        }

        if (!Task_FuelRateHelper.isCityFreshInMemory(targetCityId)) {
            Task_FuelRateHelper.loadCityRatesAsync(this, targetCityId, targetCityName, (rates, isLive) -> {
                if (isFinishing() || isDestroyed()) return;
                if (Task_StartActivity.this.cityName != null
                        && !Task_StartActivity.this.cityName.equalsIgnoreCase(targetCityName)) {
                    return;
                }
                if (rates != null && !rates.isEmpty()
                        && (FuelList == null || FuelList.isEmpty() || !Task_FuelRateHelper.areRatesEquivalent(FuelList, rates))) {
                    applyFuelRatesToUi(rates, true);
                } else if (fuelLoader != null && fuelLoader.getVisibility() == View.VISIBLE) {
                    fuelLoader.setVisibility(View.GONE);
                    if (fuelRec != null) fuelRec.setVisibility(View.VISIBLE);
                }
            });
            // Keep remaining pinned cities warm in background so chip switching is instant too
            Task_FuelRateHelper.prefetchPinnedCities(this);
        }
    }

    private void applyFuelRatesToUi(ArrayList<Task_FuelModel> result, boolean animateSummary) {
        if (fuelLoader != null) {
            fuelLoader.setVisibility(View.GONE);
        }
        if (result == null || result.isEmpty()) {
            return;
        }
        if (FuelList == null) {
            FuelList = new ArrayList<>();
        }
        FuelList.clear();
        FuelList.addAll(result);

        if (fuelRec != null) {
            if (fuelAdapter == null) {
                fuelAdapter = new Task_FuelAdapter(Task_StartActivity.this, FuelList);
                fuelAdapter.setOnFuelRowClickListener((model, expanded) -> {
                    if (tvMarketRangeHint == null) return;
                    if (expanded && model != null) {
                        tvMarketRangeHint.setText(String.format(java.util.Locale.US,
                                "%s 7D: ₹%.1f–₹%.1f",
                                model.getFuelName(),
                                model.getPeriodLow(),
                                model.getPeriodHigh()));
                    } else {
                        tvMarketRangeHint.setText("Tap row for 7D");
                    }
                });
                fuelRec.setLayoutManager(new LinearLayoutManager(Task_StartActivity.this, RecyclerView.VERTICAL, false));
                fuelRec.setNestedScrollingEnabled(false);
                fuelRec.setAdapter(fuelAdapter);
            } else {
                fuelAdapter.updateData(FuelList);
            }
            fuelRec.setVisibility(View.VISIBLE);
        }

        if (tvMarketSummary != null) {
            Task_FuelRateHelper.MarketSummary summary = Task_FuelRateHelper.computeMarketSummary(FuelList);
            tvMarketSummary.setText(summary.headlineText);
            if (animateSummary) {
                Task_AnimationHelper.animatePop(tvMarketSummary);
            }
        }
        if (tvMarketRangeHint != null) {
            tvMarketRangeHint.setText("Tap row for 7D");
        }
    }

    private void Next_FuelCityActivity() {
        MyApplication.showInterstitialAd(Task_StartActivity.this, () ->
            startActivity(new Intent(Task_StartActivity.this, Task_FuelCityActivity.class))
        );
    }
    @Override
    public void onConfigLoaded() {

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
            case R.id.start:
                if (isStarting) {
                    return;
                }
                isStarting = true;
                View sBtn = findViewById(R.id.start);
                if (sBtn != null) sBtn.setEnabled(false);

                MyApplication.showInterstitialAdWithLoader(Task_StartActivity.this, () -> {
                    isStarting = false;
                    if (sBtn != null) sBtn.setEnabled(true);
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
        if (liveDotAnimator != null) {
            liveDotAnimator.cancel();
            liveDotAnimator = null;
        }
        super.onDestroy();
    }
}


