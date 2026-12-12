package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.SharedPreferences;

import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_FuelModel;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Task_FuelRateHelperTest {

    @Test
    public void testSortFuelModels() {
        List<Task_FuelModel> list = new ArrayList<>(Arrays.asList(
                new Task_FuelModel("AutoGas", "", "08", "Dec", "2026", "₹ 35.15", "0.00", "AutoGas"),
                new Task_FuelModel("CNG", "", "08", "Dec", "2026", "₹ 78.25", "0.00", "CNG"),
                new Task_FuelModel("LPG", "", "08", "Dec", "2026", "₹ 860.00", "0.00", "LPG"),
                new Task_FuelModel("Diesel", "", "08", "Dec", "2026", "₹ 97.92", "0.00", "Diesel"),
                new Task_FuelModel("Petrol", "", "08", "Dec", "2026", "₹ 101.83", "0.00", "Petrol")
        ));

        Task_FuelRateHelper.sortFuelModels(list);

        assertEquals("Petrol", list.get(0).getFuelName());
        assertEquals("Diesel", list.get(1).getFuelName());
        assertEquals("LPG", list.get(2).getFuelName());
        assertEquals("CNG", list.get(3).getFuelName());
        assertEquals("AutoGas", list.get(4).getFuelName());
    }

    @Test
    public void testDailySaveAndCompareUpDownSameAndSameDayReopen() {
        InMemoryPrefs prefs = new InMemoryPrefs();
        long now = 1796817600000L;

        // Day 1 (2026-12-08): Initial visit
        List<Task_FuelModel> day1 = Arrays.asList(
                new Task_FuelModel("Petrol", "", "01", "Jan", "2020", "₹ 101.50", "(0.00)", "Petrol"),
                new Task_FuelModel("Diesel", "", "01", "Jan", "2020", "₹ 98.00", "(0.00)", "Diesel"),
                new Task_FuelModel("CNG", "", "01", "Jan", "2020", "₹ 78.00", "(0.00)", "CNG")
        );
        Task_FuelRateHelper.recordAndCompareRates(prefs, "10", "2026-12-08", now, day1);
        assertEquals(Task_FuelRateHelper.SCALE_SAME, day1.get(0).getScale());
        assertEquals("₹0.00", day1.get(0).getPreviousPrice());

        // Day 2 (2026-12-09): Petrol UP +0.50, Diesel DOWN -0.75, CNG SAME
        List<Task_FuelModel> day2 = Arrays.asList(
                new Task_FuelModel("Petrol", "", "09", "Dec", "2026", "₹ 102.00", "(0.00)", "Petrol"),
                new Task_FuelModel("Diesel", "", "09", "Dec", "2026", "₹ 97.25", "(0.00)", "Diesel"),
                new Task_FuelModel("CNG", "", "09", "Dec", "2026", "₹ 78.00", "(0.00)", "CNG")
        );
        Task_FuelRateHelper.recordAndCompareRates(prefs, "10", "2026-12-09", now, day2);
        assertEquals(Task_FuelRateHelper.SCALE_UP, day2.get(0).getScale());
        assertEquals("+₹0.50", day2.get(0).getPreviousPrice());
        assertEquals(Task_FuelRateHelper.SCALE_DOWN, day2.get(1).getScale());
        assertEquals("-₹0.75", day2.get(1).getPreviousPrice());
        assertEquals(Task_FuelRateHelper.SCALE_SAME, day2.get(2).getScale());
        assertEquals("₹0.00", day2.get(2).getPreviousPrice());

        // Day 2 Reopen (still 2026-12-09): preserves Day 1 baseline
        List<Task_FuelModel> day2Reopen = Arrays.asList(
                new Task_FuelModel("Petrol", "", "09", "Dec", "2026", "₹ 102.00", "(0.00)", "Petrol"),
                new Task_FuelModel("Diesel", "", "09", "Dec", "2026", "₹ 97.25", "(0.00)", "Diesel")
        );
        Task_FuelRateHelper.recordAndCompareRates(prefs, "10", "2026-12-09", now, day2Reopen);
        assertEquals(Task_FuelRateHelper.SCALE_UP, day2Reopen.get(0).getScale());
        assertEquals("+₹0.50", day2Reopen.get(0).getPreviousPrice());
        assertEquals(Task_FuelRateHelper.SCALE_DOWN, day2Reopen.get(1).getScale());
        assertEquals("-₹0.75", day2Reopen.get(1).getPreviousPrice());
    }

    @Test
    public void testDefaultMumbaiDelhiAhmedabadAndDistinctRates() {
        InMemoryPrefs prefs = new InMemoryPrefs();
        // Simulate legacy saved city before v2 migration
        prefs.edit().putString("cityName", "Dhubri").putString("cityId", "548").apply();

        String[] active = Task_FuelRateHelper.ensureActiveCity(prefs);
        assertEquals("Mumbai", active[0]);
        assertEquals("3", active[1]);

        List<Task_FuelRateHelper.CityEntry> initial = Task_FuelRateHelper.getPinnedCities(prefs);
        assertEquals(3, initial.size());
        assertEquals("Mumbai", initial.get(0).name);
        assertEquals("Delhi", initial.get(1).name);
        assertEquals("Ahmedabad", initial.get(2).name);

        // Distinct fallback rates per city
        List<Task_FuelModel> mumbaiRates = Task_FuelRateHelper.buildCityFallbackRates("3", "Mumbai");
        List<Task_FuelModel> delhiRates = Task_FuelRateHelper.buildCityFallbackRates("2", "Delhi");
        List<Task_FuelModel> ahmedabadRates = Task_FuelRateHelper.buildCityFallbackRates("10", "Ahmedabad");
        assertNotEquals(mumbaiRates.get(0).getCurrentPrice(), delhiRates.get(0).getCurrentPrice());
        assertNotEquals(delhiRates.get(0).getCurrentPrice(), ahmedabadRates.get(0).getCurrentPrice());
        assertNotEquals(mumbaiRates.get(0).getCurrentPrice(), ahmedabadRates.get(0).getCurrentPrice());

        // Adding Surat activates it
        Task_FuelRateHelper.addPinnedCity(prefs, "Surat", "51");
        assertEquals(4, Task_FuelRateHelper.getPinnedCities(prefs).size());
        assertEquals("Surat", prefs.getString("cityName", ""));

        // Removing Surat switches active back to first remaining city (Mumbai)
        Task_FuelRateHelper.removePinnedCity(prefs, "Surat");
        assertEquals(3, Task_FuelRateHelper.getPinnedCities(prefs).size());
        assertEquals("Mumbai", prefs.getString("cityName", ""));

        assertEquals("₹ 111.21", Task_FuelRateHelper.formatPriceText("₹111.21"));
    }

    @Test
    public void testMarketTrendFallbackAndDailyChangeSummary() {
        // Mumbai fallback rates: Petrol 111.21 (> 103.50 avg), LPG 941.50 (< 942.00 avg)
        List<Task_FuelModel> mumbai = Task_FuelRateHelper.buildCityFallbackRates("3", "Mumbai");
        Task_FuelModel petrol = mumbai.get(0);
        Task_FuelModel lpg = mumbai.get(2);

        assertEquals(Task_FuelRateHelper.SCALE_UP, petrol.getMarketScale());
        assertEquals("vs Avg", petrol.getMarketContextLabel());
        assertTrue(petrol.getMarketPercentText().startsWith("+"));
        assertTrue(petrol.getMarketChangeText().startsWith("+₹"));
        assertEquals(7, petrol.getTrendPoints().size());
        assertEquals(111.21, petrol.getTrendPoints().get(6), 0.01);
        assertTrue(petrol.getPeriodHigh() >= petrol.getPeriodLow());

        assertEquals(Task_FuelRateHelper.SCALE_DOWN, lpg.getMarketScale());
        assertEquals("vs Avg", lpg.getMarketContextLabel());
        assertTrue(lpg.getMarketPercentText().startsWith("-"));

        Task_FuelRateHelper.MarketSummary fallbackSummary = Task_FuelRateHelper.computeMarketSummary(mumbai);
        assertFalse(fallbackSummary.hasDailyChange);
        assertEquals(4, fallbackSummary.upCount);
        assertEquals(1, fallbackSummary.downCount);
        assertTrue(fallbackSummary.headlineText.contains("Above Avg"));

        // Daily change takes precedence over vs Avg
        InMemoryPrefs prefs = new InMemoryPrefs();
        long now = 1796817600000L;
        List<Task_FuelModel> day1 = Arrays.asList(
                new Task_FuelModel("Petrol", "", "01", "Jan", "2020", "₹ 100.00", "(0.00)", "Petrol"),
                new Task_FuelModel("Diesel", "", "01", "Jan", "2020", "₹ 95.00", "(0.00)", "Diesel")
        );
        Task_FuelRateHelper.recordAndCompareRates(prefs, "10", "2026-12-08", now, day1);

        List<Task_FuelModel> day2 = Arrays.asList(
                new Task_FuelModel("Petrol", "", "09", "Dec", "2026", "₹ 101.00", "(0.00)", "Petrol"),
                new Task_FuelModel("Diesel", "", "09", "Dec", "2026", "₹ 94.00", "(0.00)", "Diesel")
        );
        Task_FuelRateHelper.recordAndCompareRates(prefs, "10", "2026-12-09", now, day2);

        assertEquals(Task_FuelRateHelper.SCALE_UP, day2.get(0).getMarketScale());
        assertEquals("24h", day2.get(0).getMarketContextLabel());
        assertEquals("+1.00%", day2.get(0).getMarketPercentText());
        assertEquals("+₹1.00", day2.get(0).getMarketChangeText());
        assertEquals(100.00, day2.get(0).getTrendPoints().get(5), 0.01);
        assertEquals(101.00, day2.get(0).getTrendPoints().get(6), 0.01);

        assertEquals(Task_FuelRateHelper.SCALE_DOWN, day2.get(1).getMarketScale());
        assertEquals("24h", day2.get(1).getMarketContextLabel());

        Task_FuelRateHelper.MarketSummary dailySummary = Task_FuelRateHelper.computeMarketSummary(day2);
        assertTrue(dailySummary.hasDailyChange);
        assertEquals(1, dailySummary.upCount);
        assertEquals(1, dailySummary.downCount);
        assertTrue(dailySummary.headlineText.contains("(24h)"));
    }

    @Test
    public void testInstantRatesAndEquivalenceCheck() {
        Task_FuelRateHelper.clearMemoryCacheForTests();
        assertFalse(Task_FuelRateHelper.isCityFreshInMemory("3"));

        ArrayList<Task_FuelModel> instant = Task_FuelRateHelper.getInstantRates(null, "3", "Mumbai");
        assertEquals(5, instant.size());
        assertEquals("Petrol", instant.get(0).getFuelName());
        assertEquals("₹ 111.21", instant.get(0).getCurrentPrice());

        ArrayList<Task_FuelModel> secondCall = Task_FuelRateHelper.getInstantRates(null, "3", "Mumbai");
        assertTrue(Task_FuelRateHelper.areRatesEquivalent(instant, secondCall));

        ArrayList<Task_FuelModel> delhi = Task_FuelRateHelper.getInstantRates(null, "2", "Delhi");
        assertFalse(Task_FuelRateHelper.areRatesEquivalent(instant, delhi));
    }

    @Test
    public void testHasRealRatesCachedDistinguishesFallbackFromLiveCache() {
        Task_FuelRateHelper.clearMemoryCacheForTests();
        InMemoryPrefs historyPrefs = new InMemoryPrefs();

        assertFalse(Task_FuelRateHelper.hasRealRatesCached(historyPrefs, "777"));

        // Fallback via getInstantRates must NOT count as real cached rates
        ArrayList<Task_FuelModel> fallback = Task_FuelRateHelper.getInstantRates(null, "777", "Surat");
        assertEquals(5, fallback.size());
        assertFalse(Task_FuelRateHelper.hasRealRatesCached(historyPrefs, "777"));

        // Persisting real fetched rates marks city as having real cached rates
        Task_FuelRateHelper.cacheCityRates(historyPrefs, "777", fallback);
        assertTrue(Task_FuelRateHelper.hasRealRatesCached(historyPrefs, "777"));
    }

    private static class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override public Map<String, ?> getAll() { return data; }
        @Override public String getString(String key, String defValue) {
            Object v = data.get(key);
            return v instanceof String ? (String) v : defValue;
        }
        @Override public Set<String> getStringSet(String key, Set<String> defValues) { return defValues; }
        @Override public int getInt(String key, int defValue) {
            Object v = data.get(key);
            return v instanceof Integer ? (Integer) v : defValue;
        }
        @Override public long getLong(String key, long defValue) {
            Object v = data.get(key);
            return v instanceof Long ? (Long) v : defValue;
        }
        @Override public float getFloat(String key, float defValue) {
            Object v = data.get(key);
            return v instanceof Float ? (Float) v : defValue;
        }
        @Override public boolean getBoolean(String key, boolean defValue) {
            Object v = data.get(key);
            return v instanceof Boolean ? (Boolean) v : defValue;
        }
        @Override public boolean contains(String key) { return data.containsKey(key); }
        @Override public Editor edit() {
            return new Editor() {
                private final Map<String, Object> pending = new HashMap<>();
                private final Set<String> removed = new HashSet<>();
                private boolean clear = false;

                @Override public Editor putString(String key, String value) { pending.put(key, value); return this; }
                @Override public Editor putStringSet(String key, Set<String> values) { pending.put(key, values); return this; }
                @Override public Editor putInt(String key, int value) { pending.put(key, value); return this; }
                @Override public Editor putLong(String key, long value) { pending.put(key, value); return this; }
                @Override public Editor putFloat(String key, float value) { pending.put(key, value); return this; }
                @Override public Editor putBoolean(String key, boolean value) { pending.put(key, value); return this; }
                @Override public Editor remove(String key) { removed.add(key); return this; }
                @Override public Editor clear() { clear = true; return this; }
                @Override public boolean commit() { apply(); return true; }
                @Override public void apply() {
                    if (clear) data.clear();
                    for (String k : removed) data.remove(k);
                    data.putAll(pending);
                }
            };
        }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {}
    }
}
