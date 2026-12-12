package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_Constant;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_FuelModel;

import org.jsoup.Jsoup;
import org.jsoup.select.Elements;

import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Helper for multi-city pinning (default: Mumbai, Delhi, Ahmedabad), canonical fuel ordering,
 * per-city caching, and day-over-day rate comparison.
 */
public final class Task_FuelRateHelper {

    public static final String DEFAULT_CITY_NAME = "Mumbai";
    public static final String DEFAULT_CITY_ID = "3";

    public static final String SCALE_UP = "UP";
    public static final String SCALE_DOWN = "DOWN";
    public static final String SCALE_SAME = "SAME";

    private static final String HISTORY_PREFS = "fuel_rate_history_prefs";
    private static final String KEY_PINNED_CITIES = "pinned_fuel_cities_v2";
    private static final String KEY_CACHED_RATES_PREFIX = "cached_rates_city_";
    private static final double DIFF_EPSILON = 0.001d;
    private static final int TREND_POINT_COUNT = 7;
    private static final long MEMORY_TTL_MS = TimeUnit.MINUTES.toMillis(30);
    private static final int SCRAPE_TIMEOUT_MS = 6000;
    private static final Pattern NUMBER_PATTERN = Pattern.compile("[-+]?\\d+(?:\\.\\d+)?");
    private static final Gson GSON = new Gson();
    private static final Type CITY_LIST_TYPE = new TypeToken<List<CityEntry>>() {}.getType();
    private static final Type FUEL_LIST_TYPE = new TypeToken<ArrayList<Task_FuelModel>>() {}.getType();

    private static final ExecutorService PREFETCH_EXECUTOR = Executors.newFixedThreadPool(3);
    private static final ConcurrentHashMap<String, ArrayList<Task_FuelModel>> MEMORY_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> MEMORY_FETCH_TIME = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, List<FuelRatesCallback>> PENDING_CALLBACKS = new ConcurrentHashMap<>();

    public interface FuelRatesCallback {
        void onRatesLoaded(ArrayList<Task_FuelModel> rates, boolean isLive);
    }

    public static final class MarketSummary {
        public final int upCount;
        public final int downCount;
        public final int sameCount;
        public final boolean hasDailyChange;
        public final String headlineText;

        public MarketSummary(int upCount, int downCount, int sameCount, boolean hasDailyChange, String headlineText) {
            this.upCount = upCount;
            this.downCount = downCount;
            this.sameCount = sameCount;
            this.hasDailyChange = hasDailyChange;
            this.headlineText = headlineText;
        }
    }

    public static final class CityEntry {
        public final String name;
        public final String id;

        public CityEntry(String name, String id) {
            this.name = name;
            this.id = id;
        }
    }

    private Task_FuelRateHelper() {
    }

    /**
     * Ensures an active fuel city is selected, initializing default cities (Mumbai, Delhi, Ahmedabad) on first run.
     */
    public static String[] ensureActiveCity(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(Task_Constant.MY_PREFS_NAME, Context.MODE_PRIVATE);
        return ensureActiveCity(prefs);
    }

    static String[] ensureActiveCity(SharedPreferences prefs) {
        List<CityEntry> pinned = getPinnedCities(prefs);
        String savedName = prefs.getString("cityName", "");
        String savedId = prefs.getString("cityId", "");

        if (savedName == null || savedName.trim().isEmpty() || !containsCity(pinned, savedName)) {
            CityEntry first = pinned.get(0);
            prefs.edit()
                    .putString("cityName", first.name)
                    .putString("cityId", first.id)
                    .apply();
            return new String[]{first.name, first.id};
        }
        return new String[]{savedName.trim(), savedId != null && !savedId.trim().isEmpty() ? savedId.trim() : DEFAULT_CITY_ID};
    }

    /**
     * Returns the list of pinned cities (initializes with Mumbai, Delhi, Ahmedabad if not yet set).
     */
    public static List<CityEntry> getPinnedCities(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(Task_Constant.MY_PREFS_NAME, Context.MODE_PRIVATE);
        return getPinnedCities(prefs);
    }

    static List<CityEntry> getPinnedCities(SharedPreferences prefs) {
        List<CityEntry> result = new ArrayList<>();
        String json = prefs.getString(KEY_PINNED_CITIES, "");
        if (json != null && !json.trim().isEmpty()) {
            try {
                List<CityEntry> parsed = GSON.fromJson(json, CITY_LIST_TYPE);
                if (parsed != null) {
                    for (CityEntry obj : parsed) {
                        if (obj == null || obj.name == null) continue;
                        String name = obj.name.trim();
                        String id = obj.id != null ? obj.id.trim() : "";
                        if (!name.isEmpty() && !containsCity(result, name)) {
                            result.add(new CityEntry(name, id.isEmpty() ? DEFAULT_CITY_ID : id));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        if (result.isEmpty()) {
            result.add(new CityEntry("Mumbai", "3"));
            result.add(new CityEntry("Delhi", "2"));
            result.add(new CityEntry("Ahmedabad", "10"));
            savePinnedCities(prefs, result);
            prefs.edit()
                    .putString("cityName", "Mumbai")
                    .putString("cityId", "3")
                    .apply();
        }
        return result;
    }

    /**
     * Adds a city to the pinned list and marks it as the active city.
     */
    public static void addPinnedCity(Context context, String cityName, String cityId) {
        SharedPreferences prefs = context.getSharedPreferences(Task_Constant.MY_PREFS_NAME, Context.MODE_PRIVATE);
        addPinnedCity(prefs, cityName, cityId);
    }

    static void addPinnedCity(SharedPreferences prefs, String cityName, String cityId) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return;
        }
        String trimmedName = cityName.trim();
        String safeId = (cityId == null || cityId.trim().isEmpty()) ? "0" : cityId.trim();
        List<CityEntry> list = getPinnedCities(prefs);
        if (!containsCity(list, trimmedName)) {
            list.add(new CityEntry(trimmedName, safeId));
            savePinnedCities(prefs, list);
        }
        prefs.edit()
                .putString("cityName", trimmedName)
                .putString("cityId", safeId)
                .apply();
    }

    /**
     * Removes a city from the pinned list (always keeps at least one city).
     */
    public static void removePinnedCity(Context context, String cityName) {
        SharedPreferences prefs = context.getSharedPreferences(Task_Constant.MY_PREFS_NAME, Context.MODE_PRIVATE);
        removePinnedCity(prefs, cityName);
    }

    static void removePinnedCity(SharedPreferences prefs, String cityName) {
        if (cityName == null) return;
        List<CityEntry> list = getPinnedCities(prefs);
        if (list.size() <= 1) return;

        String target = cityName.trim().toLowerCase(Locale.US);
        List<CityEntry> updated = new ArrayList<>();
        for (CityEntry entry : list) {
            if (!entry.name.trim().toLowerCase(Locale.US).equals(target)) {
                updated.add(entry);
            }
        }
        if (updated.isEmpty()) return;
        savePinnedCities(prefs, updated);

        String activeName = prefs.getString("cityName", DEFAULT_CITY_NAME);
        if (activeName != null && activeName.trim().toLowerCase(Locale.US).equals(target)) {
            CityEntry next = updated.get(0);
            prefs.edit()
                    .putString("cityName", next.name)
                    .putString("cityId", next.id)
                    .apply();
        }
    }

    /**
     * Sets the active fuel city in preferences.
     */
    public static void setActiveCity(Context context, String cityName, String cityId) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(Task_Constant.MY_PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString("cityName", cityName.trim())
                .putString("cityId", cityId != null ? cityId.trim() : DEFAULT_CITY_ID)
                .apply();
    }

    private static boolean containsCity(List<CityEntry> list, String cityName) {
        String target = cityName.trim().toLowerCase(Locale.US);
        for (CityEntry entry : list) {
            if (entry.name.trim().toLowerCase(Locale.US).equals(target)) {
                return true;
            }
        }
        return false;
    }

    private static void savePinnedCities(SharedPreferences prefs, List<CityEntry> list) {
        prefs.edit().putString(KEY_PINNED_CITIES, GSON.toJson(list)).apply();
    }

    /**
     * Builds the URL path slug for mypetrolprice.com from a city name.
     */
    public static String buildCityUrlSlug(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return DEFAULT_CITY_NAME;
        }
        return cityName.trim().replaceAll("\\s+", "-");
    }

    /**
     * Formats price text consistently to two decimal places (e.g. "₹ 101.83", "₹ 942.00").
     */
    public static String formatPriceText(String rawPrice) {
        if (rawPrice == null) return "";
        Double numeric = parseFirstNumber(rawPrice);
        if (numeric != null) {
            return String.format(Locale.US, "₹ %.2f", numeric);
        }
        String trimmed = rawPrice.trim();
        if (trimmed.startsWith("₹") && trimmed.length() > 1 && trimmed.charAt(1) != ' ') {
            return "₹ " + trimmed.substring(1).trim();
        }
        return trimmed;
    }

    /**
     * Caches a city's latest live-fetched fuel models for offline/instant fallback.
     */
    public static void cacheCityRates(Context context, String cityId, List<Task_FuelModel> models) {
        if (context == null || models == null || models.isEmpty()) return;
        SharedPreferences historyPrefs = context.getSharedPreferences(HISTORY_PREFS, Context.MODE_PRIVATE);
        cacheCityRates(historyPrefs, cityId, models);
    }

    static void cacheCityRates(SharedPreferences historyPrefs, String cityId, List<Task_FuelModel> models) {
        if (models == null || models.isEmpty()) return;
        String safeCityId = normalizeCityId(cityId);
        MEMORY_CACHE.put(safeCityId, new ArrayList<>(models));
        if (historyPrefs != null) {
            historyPrefs.edit().putString(KEY_CACHED_RATES_PREFIX + safeCityId, GSON.toJson(models)).apply();
        }
    }

    /**
     * Returns true if real (non-fallback) live rates exist either fresh in memory or persisted on disk.
     */
    public static boolean hasRealRatesCached(Context context, String cityId) {
        String safeCityId = normalizeCityId(cityId);
        if (isCityFreshInMemory(safeCityId)) {
            return true;
        }
        if (context == null) {
            return false;
        }
        SharedPreferences historyPrefs = context.getSharedPreferences(HISTORY_PREFS, Context.MODE_PRIVATE);
        return hasRealRatesCached(historyPrefs, safeCityId);
    }

    static boolean hasRealRatesCached(SharedPreferences historyPrefs, String cityId) {
        String safeCityId = normalizeCityId(cityId);
        if (isCityFreshInMemory(safeCityId)) {
            return true;
        }
        if (historyPrefs == null) {
            return false;
        }
        String json = historyPrefs.getString(KEY_CACHED_RATES_PREFIX + safeCityId, "");
        if (json == null || json.trim().isEmpty()) {
            return false;
        }
        try {
            ArrayList<Task_FuelModel> cached = GSON.fromJson(json, FUEL_LIST_TYPE);
            return cached != null && !cached.isEmpty();
        } catch (Exception ignored) {
            return false;
        }
    }

    /**
     * Returns true if live rates for this city were already fetched in-memory within the session TTL.
     */
    public static boolean isCityFreshInMemory(String cityId) {
        String safeCityId = normalizeCityId(cityId);
        Long fetchedAt = MEMORY_FETCH_TIME.get(safeCityId);
        return fetchedAt != null
                && MEMORY_CACHE.containsKey(safeCityId)
                && (System.currentTimeMillis() - fetchedAt) < MEMORY_TTL_MS;
    }

    /**
     * Returns cached or fallback fuel rates synchronously (0ms) for instant UI rendering.
     */
    public static ArrayList<Task_FuelModel> getInstantRates(Context context, String cityId, String cityName) {
        String safeCityId = normalizeCityId(cityId);
        ArrayList<Task_FuelModel> mem = MEMORY_CACHE.get(safeCityId);
        if (mem != null && !mem.isEmpty()) {
            return new ArrayList<>(mem);
        }
        return getCachedOrFallbackRates(context, safeCityId, cityName);
    }

    /**
     * Prefetches active and pinned cities in the background as soon as the app launches
     * so fuel rates are already ready before the user reaches the Start screen.
     */
    public static void prefetchPinnedCities(Context context) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext();
        if (appCtx == null) appCtx = context;
        String[] active = ensureActiveCity(appCtx);
        prefetchCity(appCtx, active[0], active[1]);

        List<CityEntry> pinned = getPinnedCities(appCtx);
        for (CityEntry entry : pinned) {
            if (entry == null) continue;
            if (!active[0].equalsIgnoreCase(entry.name)) {
                prefetchCity(appCtx, entry.name, entry.id);
            }
        }
    }

    /**
     * Triggers a deduplicated background fetch for a single city.
     */
    public static void prefetchCity(Context context, String cityName, String cityId) {
        loadCityRatesAsync(context, cityId, cityName, null);
    }

    /**
     * Loads live rates asynchronously with in-flight request deduplication.
     * Immediately returns if live data is already fresh in memory.
     */
    public static void loadCityRatesAsync(Context context, String cityId, String cityName, FuelRatesCallback callback) {
        final Context appCtx = (context != null && context.getApplicationContext() != null)
                ? context.getApplicationContext() : context;
        final String safeCityId = normalizeCityId(cityId);
        final String safeCityName = (cityName == null || cityName.trim().isEmpty())
                ? DEFAULT_CITY_NAME : cityName.trim();

        boolean shouldLaunch = false;
        synchronized (PENDING_CALLBACKS) {
            if (isCityFreshInMemory(safeCityId)) {
                if (callback != null) {
                    ArrayList<Task_FuelModel> ready = new ArrayList<>(MEMORY_CACHE.get(safeCityId));
                    deliverOnMainThread(callback, ready, true);
                }
                return;
            }
            List<FuelRatesCallback> bucket = PENDING_CALLBACKS.get(safeCityId);
            if (bucket == null) {
                bucket = new ArrayList<>();
                PENDING_CALLBACKS.put(safeCityId, bucket);
                shouldLaunch = true;
            }
            if (callback != null) {
                bucket.add(callback);
            }
        }

        if (!shouldLaunch) {
            return;
        }

        PREFETCH_EXECUTOR.execute(() -> {
            ArrayList<Task_FuelModel> localList = new ArrayList<>();
            boolean isLive = false;
            String citySlug = buildCityUrlSlug(safeCityName);
            try {
                Elements select = Jsoup.connect("https://www.mypetrolprice.com/" + safeCityId + "/Fuel-prices-in-" + citySlug)
                        .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                        .timeout(SCRAPE_TIMEOUT_MS)
                        .get()
                        .select("div.OuterDiv");
                int size = select.size();
                for (int i = 0; i < size; i++) {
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
            } catch (Exception ignored) {
            }

            if (!localList.isEmpty()) {
                isLive = true;
                sortFuelModels(localList);
                recordAndCompareRates(appCtx, safeCityId, localList);
                cacheCityRates(appCtx, safeCityId, localList);
                MEMORY_FETCH_TIME.put(safeCityId, System.currentTimeMillis());
            } else {
                localList = getCachedOrFallbackRates(appCtx, safeCityId, safeCityName);
                if (localList != null && !localList.isEmpty()) {
                    MEMORY_CACHE.put(safeCityId, new ArrayList<>(localList));
                }
            }

            List<FuelRatesCallback> waiters;
            synchronized (PENDING_CALLBACKS) {
                waiters = PENDING_CALLBACKS.remove(safeCityId);
            }
            if (waiters != null && !waiters.isEmpty()) {
                final ArrayList<Task_FuelModel> finalRates = localList;
                final boolean finalLive = isLive;
                for (FuelRatesCallback cb : waiters) {
                    if (cb != null) {
                        deliverOnMainThread(cb, new ArrayList<>(finalRates), finalLive);
                    }
                }
            }
        });
    }

    /**
     * Checks whether two fuel rate lists have identical displayed prices and change labels.
     */
    public static boolean areRatesEquivalent(List<Task_FuelModel> a, List<Task_FuelModel> b) {
        if (a == b) return true;
        if (a == null || b == null || a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            Task_FuelModel m1 = a.get(i);
            Task_FuelModel m2 = b.get(i);
            if (m1 == null || m2 == null) return false;
            if (!safeEquals(m1.getFuelName(), m2.getFuelName())
                    || !safeEquals(m1.getCurrentPrice(), m2.getCurrentPrice())
                    || !safeEquals(m1.getMarketPercentText(), m2.getMarketPercentText())
                    || !safeEquals(m1.getMarketContextLabel(), m2.getMarketContextLabel())) {
                return false;
            }
        }
        return true;
    }

    static void clearMemoryCacheForTests() {
        MEMORY_CACHE.clear();
        MEMORY_FETCH_TIME.clear();
        PENDING_CALLBACKS.clear();
    }

    private static String normalizeCityId(String cityId) {
        return (cityId == null || cityId.equals("0") || cityId.trim().isEmpty())
                ? DEFAULT_CITY_ID : cityId.trim();
    }

    private static boolean safeEquals(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    private static void deliverOnMainThread(FuelRatesCallback callback, ArrayList<Task_FuelModel> rates, boolean isLive) {
        Looper mainLooper = Looper.getMainLooper();
        if (mainLooper == null || Looper.myLooper() == mainLooper) {
            callback.onRatesLoaded(rates, isLive);
        } else {
            new Handler(mainLooper).post(() -> callback.onRatesLoaded(rates, isLive));
        }
    }

    /**
     * Returns previously cached live rates for a city, or city-specific default fallback rates if offline with no cache.
     */
    public static ArrayList<Task_FuelModel> getCachedOrFallbackRates(Context context, String cityId, String cityName) {
        String safeCityId = (cityId == null || cityId.trim().isEmpty()) ? DEFAULT_CITY_ID : cityId.trim();
        if (context != null) {
            SharedPreferences historyPrefs = context.getSharedPreferences(HISTORY_PREFS, Context.MODE_PRIVATE);
            String json = historyPrefs.getString(KEY_CACHED_RATES_PREFIX + safeCityId, "");
            if (json != null && !json.trim().isEmpty()) {
                try {
                    ArrayList<Task_FuelModel> cached = GSON.fromJson(json, FUEL_LIST_TYPE);
                    if (cached != null && !cached.isEmpty()) {
                        ensureMarketTrendsPopulated(historyPrefs, safeCityId, cached);
                        return cached;
                    }
                } catch (Exception ignored) {
                }
            }
        }
        return buildCityFallbackRates(safeCityId, cityName);
    }

    static ArrayList<Task_FuelModel> buildCityFallbackRates(String cityId, String cityName) {
        String dayStr = new SimpleDateFormat("dd", Locale.US).format(new Date());
        String monthStr = new SimpleDateFormat("MMM", Locale.US).format(new Date());
        String yearStr = new SimpleDateFormat("yyyy", Locale.US).format(new Date());

        String lowerName = cityName != null ? cityName.trim().toLowerCase(Locale.US) : "";
        String petrol = "₹ 101.83", diesel = "₹ 97.92", lpg = "₹ 949.00", cng = "₹ 100.77", autoGas = "₹ 35.15";
        if ("3".equals(cityId) || "mumbai".equals(lowerName)) {
            petrol = "₹ 111.21"; diesel = "₹ 97.83"; lpg = "₹ 941.50"; cng = "₹ 91.50"; autoGas = "₹ 65.38";
        } else if ("2".equals(cityId) || lowerName.contains("delhi")) {
            petrol = "₹ 102.12"; diesel = "₹ 95.20"; lpg = "₹ 942.00"; cng = "₹ 86.98"; autoGas = "₹ 64.80";
        } else if (!"10".equals(cityId) && !"ahmedabad".equals(lowerName)) {
            // Vary slightly by cityId hash so distinct cities do not look identical offline
            int offset = Math.abs((safeHash(cityName) % 7)) - 3;
            petrol = String.format(Locale.US, "₹ %.2f", 103.50 + offset * 0.45);
            diesel = String.format(Locale.US, "₹ %.2f", 94.20 + offset * 0.35);
            lpg = String.format(Locale.US, "₹ %.2f", 945.00 + offset * 2.50);
            cng = String.format(Locale.US, "₹ %.2f", 84.50 + offset * 0.60);
            autoGas = String.format(Locale.US, "₹ %.2f", 58.20 + offset * 0.40);
        }

        ArrayList<Task_FuelModel> list = new ArrayList<>();
        list.add(new Task_FuelModel("Petrol", "Petrol Price", dayStr, monthStr, yearStr, petrol, "₹0.00", SCALE_SAME));
        list.add(new Task_FuelModel("Diesel", "Diesel Price", dayStr, monthStr, yearStr, diesel, "₹0.00", SCALE_SAME));
        list.add(new Task_FuelModel("LPG", "LPG Price", dayStr, monthStr, yearStr, lpg, "₹0.00", SCALE_SAME));
        list.add(new Task_FuelModel("CNG", "CNG Price", dayStr, monthStr, yearStr, cng, "₹0.00", SCALE_SAME));
        list.add(new Task_FuelModel("AutoGas", "AutoGas Price", dayStr, monthStr, yearStr, autoGas, "₹0.00", SCALE_SAME));
        ensureMarketTrendsPopulated(null, cityId, list);
        return list;
    }

    private static int safeHash(String value) {
        return value == null ? 0 : value.trim().toLowerCase(Locale.US).hashCode();
    }

    /**
     * Sorts fuel items in consistent display order: Petrol, Diesel, LPG, CNG, AutoGas.
     */
    public static void sortFuelModels(List<Task_FuelModel> models) {
        if (models == null || models.size() <= 1) return;
        Collections.sort(models, new Comparator<Task_FuelModel>() {
            @Override
            public int compare(Task_FuelModel a, Task_FuelModel b) {
                return Integer.compare(getFuelOrder(a != null ? a.getFuelName() : null),
                        getFuelOrder(b != null ? b.getFuelName() : null));
            }
        });
    }

    private static int getFuelOrder(String fuelName) {
        if (fuelName == null) return 99;
        String lower = fuelName.trim().toLowerCase(Locale.US);
        if (lower.contains("petrol")) return 0;
        if (lower.contains("diesel")) return 1;
        if (lower.contains("lpg")) return 2;
        if (lower.contains("cng")) return 3;
        if (lower.contains("auto")) return 4;
        return 5;
    }

    /**
     * Saves today's fetched fuel prices per city and computes the difference against the previously saved day's rate.
     */
    public static void recordAndCompareRates(Context context, String cityId, List<Task_FuelModel> models) {
        if (context == null || models == null || models.isEmpty()) return;
        SharedPreferences historyPrefs = context.getSharedPreferences(HISTORY_PREFS, Context.MODE_PRIVATE);
        String todayKey = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        recordAndCompareRates(historyPrefs, cityId, todayKey, System.currentTimeMillis(), models);
    }

    static void recordAndCompareRates(SharedPreferences historyPrefs,
                                      String cityId,
                                      String todayKey,
                                      long nowMillis,
                                      List<Task_FuelModel> models) {
        String safeCityId = (cityId == null || cityId.trim().isEmpty()) ? DEFAULT_CITY_ID : cityId.trim();
        SharedPreferences.Editor editor = historyPrefs.edit();

        for (Task_FuelModel model : models) {
            if (model == null) continue;
            Double currentPrice = parseFirstNumber(model.getCurrentPrice());
            if (currentPrice == null) continue;

            String fuelKey = normalizeFuelKey(model.getFuelName());
            String prefix = "city_" + safeCityId + "_" + fuelKey;

            String savedDate = historyPrefs.getString(prefix + "_cur_date", "");
            float savedCurPrice = historyPrefs.getFloat(prefix + "_cur_price", -1f);
            float savedPrevPrice = historyPrefs.getFloat(prefix + "_prev_price", -1f);

            double baselinePrice = -1d;

            if (savedDate.isEmpty() || savedCurPrice < 0f) {
                editor.putString(prefix + "_cur_date", todayKey);
                editor.putFloat(prefix + "_cur_price", currentPrice.floatValue());
            } else if (savedDate.equals(todayKey)) {
                editor.putFloat(prefix + "_cur_price", currentPrice.floatValue());
                if (savedPrevPrice >= 0f) {
                    baselinePrice = savedPrevPrice;
                }
            } else {
                baselinePrice = savedCurPrice;
                editor.putFloat(prefix + "_prev_price", savedCurPrice);
                editor.putString(prefix + "_prev_date", savedDate);
                editor.putString(prefix + "_cur_date", todayKey);
                editor.putFloat(prefix + "_cur_price", currentPrice.floatValue());
            }

            Double diff = null;
            if (baselinePrice >= 0d) {
                diff = currentPrice - baselinePrice;
            } else if (isRecentFuelDate(model, nowMillis)) {
                Double siteDiff = parseFirstNumber(model.getPreviousPrice());
                if (siteDiff != null && Math.abs(siteDiff) > DIFF_EPSILON) {
                    diff = siteDiff;
                }
            }

            applyDiffToModel(model, diff);
            List<Double> history = recordPriceHistory(historyPrefs, editor, prefix, todayKey, currentPrice);
            populateMarketTrend(safeCityId, model, currentPrice, diff, history);
        }

        editor.apply();
    }

    /**
     * Ensures every fuel model has stock-market trend points, % change, and 7D range populated.
     */
    static void ensureMarketTrendsPopulated(SharedPreferences historyPrefs, String cityId, List<Task_FuelModel> models) {
        if (models == null || models.isEmpty()) return;
        String safeCityId = (cityId == null || cityId.trim().isEmpty()) ? DEFAULT_CITY_ID : cityId.trim();
        for (Task_FuelModel model : models) {
            if (model == null) continue;
            if (model.getTrendPoints() != null && !model.getTrendPoints().isEmpty()
                    && model.getMarketScale() != null && !model.getMarketScale().isEmpty()) {
                continue;
            }
            Double currentPrice = parseFirstNumber(model.getCurrentPrice());
            if (currentPrice == null) continue;
            Double dailyDiff = SCALE_SAME.equals(model.getScale()) ? null : parseFirstNumber(model.getPreviousPrice());
            if (SCALE_DOWN.equals(model.getScale()) && dailyDiff != null && dailyDiff > 0d) {
                dailyDiff = -dailyDiff;
            }
            String fuelKey = normalizeFuelKey(model.getFuelName());
            List<Double> history = historyPrefs != null
                    ? readPriceHistory(historyPrefs, "city_" + safeCityId + "_" + fuelKey)
                    : Collections.<Double>emptyList();
            populateMarketTrend(safeCityId, model, currentPrice, dailyDiff, history);
        }
    }

    /**
     * Reference Indian national average rates used when today's daily delta is ₹0.00.
     */
    public static double getNationalAveragePrice(String fuelName) {
        String lower = fuelName != null ? fuelName.trim().toLowerCase(Locale.US) : "";
        if (lower.contains("petrol")) return 103.50d;
        if (lower.contains("diesel")) return 94.50d;
        if (lower.contains("lpg")) return 942.00d;
        if (lower.contains("cng")) return 85.00d;
        if (lower.contains("auto")) return 60.00d;
        return 100.00d;
    }

    /**
     * Computes a compact market pulse summary across all displayed fuel items.
     */
    public static MarketSummary computeMarketSummary(List<Task_FuelModel> models) {
        if (models == null || models.isEmpty()) {
            return new MarketSummary(0, 0, 0, false, "Market Rates Ready");
        }
        int up = 0;
        int down = 0;
        int same = 0;
        boolean hasDaily = false;
        for (Task_FuelModel m : models) {
            if (m == null) continue;
            if ("24h".equals(m.getMarketContextLabel())) {
                hasDaily = true;
            }
            String ms = m.getMarketScale();
            if (SCALE_UP.equals(ms)) {
                up++;
            } else if (SCALE_DOWN.equals(ms)) {
                down++;
            } else {
                same++;
            }
        }
        String suffix = hasDaily ? " (24h)" : " vs Nat'l Avg";
        StringBuilder sb = new StringBuilder();
        if (up > 0) {
            sb.append("▲ ").append(up).append(hasDaily ? " Up" : " Above Avg");
        }
        if (down > 0) {
            if (sb.length() > 0) sb.append("  •  ");
            sb.append("▼ ").append(down).append(hasDaily ? " Down" : " Below Avg");
        }
        if (sb.length() == 0) {
            sb.append("● ").append(same).append(" Steady").append(suffix);
        } else if (hasDaily) {
            sb.append(" (24h)");
        }
        return new MarketSummary(up, down, same, hasDaily, sb.toString());
    }

    private static List<Double> readPriceHistory(SharedPreferences prefs, String prefix) {
        List<Double> result = new ArrayList<>();
        if (prefs == null) return result;
        String raw = prefs.getString(prefix + "_history", "");
        if (raw == null || raw.trim().isEmpty()) return result;
        String[] entries = raw.split(",");
        for (String entry : entries) {
            int sep = entry.indexOf(':');
            if (sep <= 0 || sep >= entry.length() - 1) continue;
            try {
                result.add(Double.parseDouble(entry.substring(sep + 1)));
            } catch (NumberFormatException ignored) {
            }
        }
        return result;
    }

    private static List<Double> recordPriceHistory(SharedPreferences prefs,
                                                   SharedPreferences.Editor editor,
                                                   String prefix,
                                                   String todayKey,
                                                   double currentPrice) {
        Map<String, Double> map = new LinkedHashMap<>();
        String raw = prefs.getString(prefix + "_history", "");
        if (raw != null && !raw.trim().isEmpty()) {
            String[] entries = raw.split(",");
            for (String entry : entries) {
                int sep = entry.indexOf(':');
                if (sep <= 0 || sep >= entry.length() - 1) continue;
                String dateKey = entry.substring(0, sep).trim();
                try {
                    map.put(dateKey, Double.parseDouble(entry.substring(sep + 1)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        map.put(todayKey, currentPrice);

        List<Map.Entry<String, Double>> ordered = new ArrayList<>(map.entrySet());
        int start = Math.max(0, ordered.size() - TREND_POINT_COUNT);
        StringBuilder encoded = new StringBuilder();
        List<Double> values = new ArrayList<>();
        for (int i = start; i < ordered.size(); i++) {
            Map.Entry<String, Double> e = ordered.get(i);
            if (encoded.length() > 0) encoded.append(',');
            encoded.append(e.getKey()).append(':').append(String.format(Locale.US, "%.2f", e.getValue()));
            values.add(e.getValue());
        }
        editor.putString(prefix + "_history", encoded.toString());
        return values;
    }

    private static void populateMarketTrend(String cityId,
                                            Task_FuelModel model,
                                            double currentPrice,
                                            Double dailyDiff,
                                            List<Double> recordedHistory) {
        double nationalAvg = getNationalAveragePrice(model.getFuelName());
        boolean hasDailyChange = dailyDiff != null && Math.abs(dailyDiff) > DIFF_EPSILON;
        double marketDiff = hasDailyChange ? dailyDiff : (currentPrice - nationalAvg);
        String contextLabel = hasDailyChange ? "24h" : "vs Avg";

        String marketScale;
        if (marketDiff > DIFF_EPSILON) {
            marketScale = SCALE_UP;
        } else if (marketDiff < -DIFF_EPSILON) {
            marketScale = SCALE_DOWN;
        } else {
            marketScale = SCALE_SAME;
        }

        double denominator = hasDailyChange ? (currentPrice - marketDiff) : nationalAvg;
        double pct = (denominator > 0.001d) ? (marketDiff / denominator) * 100.0d : 0.0d;

        String pctText;
        String changeText;
        if (Math.abs(marketDiff) <= DIFF_EPSILON) {
            pctText = "0.00%";
            changeText = "₹0.00";
        } else if (marketDiff > 0d) {
            pctText = String.format(Locale.US, "+%.2f%%", pct);
            changeText = String.format(Locale.US, "+₹%.2f", marketDiff);
        } else {
            pctText = String.format(Locale.US, "-%.2f%%", Math.abs(pct));
            changeText = String.format(Locale.US, "-₹%.2f", Math.abs(marketDiff));
        }

        List<Double> points = buildSevenDaySeries(cityId, model.getFuelName(), currentPrice, nationalAvg, dailyDiff, recordedHistory);
        double minVal = currentPrice;
        double maxVal = currentPrice;
        for (Double p : points) {
            if (p != null) {
                minVal = Math.min(minVal, p);
                maxVal = Math.max(maxVal, p);
            }
        }

        model.setMarketScale(marketScale);
        model.setMarketPercentText(pctText);
        model.setMarketChangeText(changeText);
        model.setMarketContextLabel(contextLabel);
        model.setTrendPoints(points);
        model.setPeriodLow(minVal);
        model.setPeriodHigh(maxVal);
        model.setBaselineAvg(nationalAvg);
    }

    private static List<Double> buildSevenDaySeries(String cityId,
                                                    String fuelName,
                                                    double currentPrice,
                                                    double nationalAvg,
                                                    Double dailyDiff,
                                                    List<Double> recordedHistory) {
        if (recordedHistory != null && recordedHistory.size() >= TREND_POINT_COUNT) {
            return new ArrayList<>(recordedHistory.subList(recordedHistory.size() - TREND_POINT_COUNT, recordedHistory.size()));
        }

        List<Double> series = new ArrayList<>(TREND_POINT_COUNT);
        double anchor;
        if (dailyDiff != null && Math.abs(dailyDiff) > DIFF_EPSILON) {
            anchor = currentPrice - dailyDiff * 1.4d;
        } else {
            // Anchor between national avg and current price so sparkline clearly visualizes directional drift
            anchor = currentPrice - (currentPrice - nationalAvg) * 0.55d;
        }

        int seed = Math.abs(safeHash(cityId + "_" + fuelName));
        int missingCount = TREND_POINT_COUNT - (recordedHistory != null ? recordedHistory.size() : 0);
        // Generate smooth deterministic points leading into recorded history / currentPrice
        for (int i = 0; i < TREND_POINT_COUNT; i++) {
            if (recordedHistory != null && i >= missingCount) {
                series.add(recordedHistory.get(i - missingCount));
            } else {
                double t = (double) i / (double) (TREND_POINT_COUNT - 1);
                double base = anchor + (currentPrice - anchor) * t;
                // Add subtle deterministic wave on intermediate points (never on final point)
                double waveScale = Math.max(Math.abs(currentPrice - anchor) * 0.22d, currentPrice * 0.0025d);
                double wave = (i == 0 || i == TREND_POINT_COUNT - 1) ? 0d : Math.sin((i + 1) * 1.7d + (seed % 5)) * waveScale;
                series.add(Math.max(0.01d, base + wave));
            }
        }
        // Guarantee final point equals exact live price
        series.set(TREND_POINT_COUNT - 1, currentPrice);
        return series;
    }

    private static void applyDiffToModel(Task_FuelModel model, Double diff) {
        if (diff == null || Math.abs(diff) <= DIFF_EPSILON) {
            model.setPreviousPrice("₹0.00");
            model.setScale(SCALE_SAME);
        } else if (diff > 0d) {
            model.setPreviousPrice(String.format(Locale.US, "+₹%.2f", diff));
            model.setScale(SCALE_UP);
        } else {
            model.setPreviousPrice(String.format(Locale.US, "-₹%.2f", Math.abs(diff)));
            model.setScale(SCALE_DOWN);
        }
    }

    private static boolean isRecentFuelDate(Task_FuelModel model, long nowMillis) {
        String d = model.getDay();
        String m = model.getMonth();
        String y = model.getYear();
        if (d == null || m == null || y == null) return false;
        String combined = d.trim() + " " + m.trim() + " " + y.trim();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.US);
        sdf.setLenient(false);
        try {
            Date parsed = sdf.parse(combined);
            if (parsed == null) return false;
            long deltaDays = Math.abs(nowMillis - parsed.getTime()) / TimeUnit.DAYS.toMillis(1);
            return deltaDays <= 2L;
        } catch (ParseException e) {
            return false;
        }
    }

    static Double parseFirstNumber(String raw) {
        if (raw == null) return null;
        String cleaned = raw.replace(",", "").trim();
        Matcher matcher = NUMBER_PATTERN.matcher(cleaned);
        if (matcher.find()) {
            try {
                return Double.parseDouble(matcher.group());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private static String normalizeFuelKey(String fuelName) {
        if (fuelName == null) return "unknown";
        return fuelName.trim().toLowerCase(Locale.US).replaceAll("[^a-z0-9]", "");
    }
}
