package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.RelativeLayout;

import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_Adapter.Task_FuelCityAdapter;
import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_Constant;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_StateListModel;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_LoadAds;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FuelRateHelper;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Task_FuelCityActivity extends AllBaseActivity {

    private Task_FuelCityAdapter adapter;
    private EditText etSearch;
    private ImageView ivClearSearch;
    private TextView tvHeaderTitle;
    private TextView tvHeaderSubtitle;
    private LinearLayout llSavedCitiesSection;
    private LinearLayout llSavedCitiesChips;

    private final Map<String, ArrayList<Task_StateListModel>> stateCityMap = new LinkedHashMap<>();
    private final ArrayList<Task_StateListModel> stateList = new ArrayList<>();
    private final ArrayList<Task_StateListModel> currentDisplayList = new ArrayList<>();
    private final Set<String> fetchingCityNamesLower = new HashSet<>();

    private String selectedState = null;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        setContentView(R.layout.task_activity_fuel);

        tvHeaderTitle = findViewById(R.id.tv_header_title);
        tvHeaderSubtitle = findViewById(R.id.tv_header_subtitle);
        etSearch = findViewById(R.id.editTextTextPersonName);
        ivClearSearch = findViewById(R.id.iv_clear_search);
        llSavedCitiesSection = findViewById(R.id.ll_saved_cities_section);
        llSavedCitiesChips = findViewById(R.id.ll_saved_cities_chips);

        if (ivClearSearch != null) {
            ivClearSearch.setOnClickListener(v -> {
                if (etSearch != null) {
                    etSearch.setText("");
                }
            });
        }

        findViewById(R.id.imageView4).setOnClickListener(v -> onBackPressed());

        try {
            getData();
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }

        RecyclerView recyclerView = findViewById(R.id.fuelCityRec);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    hideKeyboard();
                }
            }
        });

        adapter = new Task_FuelCityAdapter(this, currentDisplayList, this::onItemClicked);
        adapter.setOnCityActionListener(this::onCityActionClicked);
        recyclerView.setAdapter(adapter);

        loadBannerAd();

        renderSavedCitiesStrip();
        showStateList();

        if (etSearch != null) {
            etSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    String query = s != null ? s.toString() : "";
                    if (ivClearSearch != null) {
                        ivClearSearch.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                    }
                    filterText(query);
                }

                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });
        }
    }

    private void hideKeyboard() {
        View view = getCurrentFocus();
        if (view != null) {
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
        if (etSearch != null) {
            etSearch.clearFocus();
        }
    }

    private void showStateList() {
        selectedState = null;
        if (tvHeaderTitle != null) tvHeaderTitle.setText("Select State");
        if (tvHeaderSubtitle != null) tvHeaderSubtitle.setText("Choose your state to view cities");
        if (etSearch != null) {
            etSearch.setHint("Search State or City...");
            etSearch.setText("");
            etSearch.clearFocus();
        }
        currentDisplayList.clear();
        currentDisplayList.addAll(stateList);
        if (adapter != null) {
            adapter.setFilteredList(currentDisplayList);
        }
    }

    private void showCityList(String stateName) {
        selectedState = stateName;
        if (tvHeaderTitle != null) tvHeaderTitle.setText("Select City");
        if (tvHeaderSubtitle != null) tvHeaderSubtitle.setText(stateName + " - Choose City");
        if (etSearch != null) {
            etSearch.setHint("Search city in " + stateName + "...");
            etSearch.setText("");
            etSearch.clearFocus();
        }
        currentDisplayList.clear();
        ArrayList<Task_StateListModel> cities = stateCityMap.get(stateName);
        if (cities != null) {
            currentDisplayList.addAll(cities);
        }
        if (adapter != null) {
            adapter.setFilteredList(currentDisplayList);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshPinnedUi();
    }

    private void onItemClicked(Task_StateListModel item) {
        if (item.isState()) {
            showCityList(item.getStateName());
        } else {
            // City selected - pin to multi-city strip, set active, and prefetch live rates immediately
            Task_FuelRateHelper.addPinnedCity(this, item.getStateName(), item.getId());
            Task_FuelRateHelper.prefetchCity(this, item.getStateName(), item.getId());
            Task_AnalyticsManager.getInstance(this).trackFuelCitySelected(item.getStateName(), selectedState);

            // Show Interstitial ad on location change
            MyApplication.forceShowInterstitialAd(Task_FuelCityActivity.this, () -> finish());
        }
    }

    private void onCityActionClicked(Task_StateListModel item, boolean currentlyPinned) {
        if (item == null || item.getStateName() == null) return;
        String cityName = item.getStateName().trim();
        String cityKey = cityName.toLowerCase(Locale.US);

        if (currentlyPinned) {
            List<Task_FuelRateHelper.CityEntry> pinned = Task_FuelRateHelper.getPinnedCities(this);
            if (pinned.size() <= 1) {
                Toast.makeText(this, "Keep at least 1 city saved", Toast.LENGTH_SHORT).show();
                return;
            }
            Task_FuelRateHelper.removePinnedCity(this, cityName);
            fetchingCityNamesLower.remove(cityKey);
            if (adapter != null) {
                adapter.setFetchingCities(fetchingCityNamesLower);
            }
            refreshPinnedUi();
            Toast.makeText(this, cityName + " removed", Toast.LENGTH_SHORT).show();
            return;
        }

        Task_FuelRateHelper.addPinnedCity(this, cityName, item.getId());
        Task_AnalyticsManager.getInstance(this).trackFuelCitySelected(cityName, selectedState);

        if (!Task_FuelRateHelper.hasRealRatesCached(this, item.getId())) {
            fetchingCityNamesLower.add(cityKey);
            if (adapter != null) {
                adapter.setFetchingCities(fetchingCityNamesLower);
            }
            refreshPinnedUi();
            Task_FuelRateHelper.loadCityRatesAsync(this, item.getId(), cityName, (rates, isLive) -> {
                fetchingCityNamesLower.remove(cityKey);
                if (!isFinishing() && !isDestroyed()) {
                    if (adapter != null) {
                        adapter.setFetchingCities(fetchingCityNamesLower);
                    }
                    refreshPinnedUi();
                }
            });
        } else {
            Task_FuelRateHelper.prefetchCity(this, cityName, item.getId());
            refreshPinnedUi();
        }
        Toast.makeText(this, cityName + " added", Toast.LENGTH_SHORT).show();
    }

    private void refreshPinnedUi() {
        if (adapter != null) {
            adapter.refreshPinnedCities();
        }
        renderSavedCitiesStrip();
    }

    private void renderSavedCitiesStrip() {
        if (llSavedCitiesSection == null || llSavedCitiesChips == null) return;
        List<Task_FuelRateHelper.CityEntry> pinnedCities = Task_FuelRateHelper.getPinnedCities(this);
        if (pinnedCities.isEmpty()) {
            llSavedCitiesSection.setVisibility(View.GONE);
            return;
        }
        llSavedCitiesSection.setVisibility(View.VISIBLE);
        llSavedCitiesChips.removeAllViews();

        String[] active = Task_FuelRateHelper.ensureActiveCity(this);
        String activeName = active != null && active.length > 0 ? active[0] : "";
        float density = getResources().getDisplayMetrics().density;

        for (Task_FuelRateHelper.CityEntry entry : pinnedCities) {
            if (entry == null || entry.name == null) continue;
            boolean isSelected = entry.name.equalsIgnoreCase(activeName);
            String cityKey = entry.name.trim().toLowerCase(Locale.US);
            boolean isFetching = fetchingCityNamesLower.contains(cityKey);

            LinearLayout chip = new LinearLayout(this);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setPadding((int) (11 * density), (int) (6 * density), (int) (11 * density), (int) (6 * density));

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(16 * density);
            if (isSelected) {
                bg.setColor(Color.parseColor("#1E40AF"));
            } else {
                bg.setColor(Color.WHITE);
                bg.setStroke((int) density, Color.parseColor("#CBD5E1"));
            }
            chip.setBackground(bg);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMarginEnd((int) (8 * density));
            chip.setLayoutParams(lp);

            if (isFetching) {
                ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleSmall);
                LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams((int) (13 * density), (int) (13 * density));
                pbLp.setMarginEnd((int) (5 * density));
                pb.setLayoutParams(pbLp);
                chip.addView(pb);
            }

            TextView tvName = new TextView(this);
            tvName.setText(entry.name);
            tvName.setTextSize(12f);
            tvName.setTypeface(null, isSelected ? Typeface.BOLD : Typeface.NORMAL);
            tvName.setTextColor(isSelected ? Color.WHITE : Color.parseColor("#0F172A"));
            chip.addView(tvName);

            chip.setOnClickListener(v -> {
                Task_FuelRateHelper.setActiveCity(this, entry.name, entry.id);
                Task_FuelRateHelper.prefetchCity(this, entry.name, entry.id);
                finish();
            });

            if (pinnedCities.size() > 1) {
                TextView tvRemove = new TextView(this);
                tvRemove.setText("×");
                tvRemove.setTextSize(14f);
                tvRemove.setTypeface(null, Typeface.BOLD);
                tvRemove.setTextColor(isSelected ? Color.parseColor("#FECDD3") : Color.parseColor("#E11D48"));
                tvRemove.setPadding((int) (7 * density), 0, (int) (2 * density), 0);
                tvRemove.setOnClickListener(v -> {
                    Task_FuelRateHelper.removePinnedCity(this, entry.name);
                    fetchingCityNamesLower.remove(cityKey);
                    if (adapter != null) {
                        adapter.setFetchingCities(fetchingCityNamesLower);
                    }
                    refreshPinnedUi();
                    Toast.makeText(this, entry.name + " removed", Toast.LENGTH_SHORT).show();
                });
                chip.addView(tvRemove);
            }

            llSavedCitiesChips.addView(chip);
        }
    }

    private void filterText(String query) {
        String trimmed = query != null ? query.trim().toLowerCase() : "";
        ArrayList<Task_StateListModel> filtered = new ArrayList<>();

        if (selectedState == null) {
            // In State Selection Mode
            if (trimmed.isEmpty()) {
                filtered.addAll(stateList);
            } else {
                // 1. First add matching states
                for (Task_StateListModel state : stateList) {
                    if (state.getStateName().toLowerCase().contains(trimmed)) {
                        filtered.add(state);
                    }
                }
                // 2. Also search matching cities across all states for direct pick
                for (Map.Entry<String, ArrayList<Task_StateListModel>> entry : stateCityMap.entrySet()) {
                    String stateName = entry.getKey();
                    for (Task_StateListModel city : entry.getValue()) {
                        if (city.getStateName().toLowerCase().contains(trimmed)) {
                            filtered.add(new Task_StateListModel(city.getStateName(), city.getId(), stateName, false));
                        }
                    }
                }
            }
        } else {
            // In City Selection Mode for selectedState
            ArrayList<Task_StateListModel> cities = stateCityMap.get(selectedState);
            if (cities != null) {
                if (trimmed.isEmpty()) {
                    filtered.addAll(cities);
                } else {
                    for (Task_StateListModel city : cities) {
                        if (city.getStateName().toLowerCase().contains(trimmed)) {
                            filtered.add(city);
                        }
                    }
                }
            }
        }

        if (adapter != null) {
            adapter.setFilteredList(filtered, !trimmed.isEmpty());
        }
    }

    @Override
    public void onBackPressed() {
        if (selectedState != null) {
            // Return back to state selection
            showStateList();
        } else {
            super.onBackPressed();
        }
    }

    public String readFile(String str) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(getAssets().open(str), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String readLine;
        while ((readLine = bufferedReader.readLine()) != null) {
            sb.append(readLine);
        }
        bufferedReader.close();
        return sb.toString();
    }

    public void getData() throws JSONException, IOException {
        stateCityMap.clear();
        stateList.clear();

        JSONObject jsonObject = new JSONObject(readFile("allcitystate.json"));
        JSONArray names = jsonObject.names();
        if (names == null) return;

        List<String> stateNamesSorted = new ArrayList<>();
        for (int i = 0; i < names.length(); i++) {
            stateNamesSorted.add(names.getString(i));
        }
        Collections.sort(stateNamesSorted);

        for (String stateName : stateNamesSorted) {
            JSONArray cityArray = jsonObject.getJSONArray(stateName);
            ArrayList<Task_StateListModel> cityList = new ArrayList<>();

            for (int j = 0; j < cityArray.length(); j++) {
                JSONObject cityObj = cityArray.getJSONObject(j);
                String cName = cityObj.getString("cityName");
                String cId = cityObj.getString("id");
                cityList.add(new Task_StateListModel(cName, cId, stateName, false));
            }

            stateCityMap.put(stateName, cityList);
            stateList.add(new Task_StateListModel(stateName, "STATE", cityList.size() + " cities available", true));
        }
    }

    private void loadBannerAd() {
        RelativeLayout rlBannerAd = findViewById(R.id.rl_banner_ad);
        if (rlBannerAd == null) return;

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        if (rc.isBannerAdEnabled(this) && Task_NetworkUtils.isNetworkAvailable(this)) {
            rlBannerAd.setVisibility(View.VISIBLE);
            if (rc.isCollapsibleBannerEnabled(this)) {
                Task_LoadAds.loadCollapsibleBanner(this, "bottom", rlBannerAd);
            } else {
                Task_LoadAds.loadAdmobBannerAd(this, rlBannerAd);
            }
        } else {
            rlBannerAd.setVisibility(View.GONE);
        }
    }
}
