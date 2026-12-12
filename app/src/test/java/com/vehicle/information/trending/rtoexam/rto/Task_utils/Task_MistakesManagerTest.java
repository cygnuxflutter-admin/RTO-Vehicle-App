package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.SharedPreferences;

import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;

public class Task_MistakesManagerTest {

    @Test
    public void testRecordAndRemoveMistakeWithWrongOption() {
        InMemoryPrefs prefs = new InMemoryPrefs();

        Task_MistakesManager.recordMistake(prefs, "gujarati", 101, 2);
        assertEquals(2, Task_MistakesManager.getMistakeWrongOption(prefs, "gujarati", 101));

        // Recording unanswered/timed out clears specific wrong option
        Task_MistakesManager.recordMistake(prefs, "gujarati", 102, 0);
        assertEquals(0, Task_MistakesManager.getMistakeWrongOption(prefs, "gujarati", 102));

        // Removing mistake clears both ID and saved wrong option
        Task_MistakesManager.removeMistake(prefs, "gujarati", 101);
        assertEquals(0, Task_MistakesManager.getMistakeWrongOption(prefs, "gujarati", 101));
    }

    private static class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override public Map<String, ?> getAll() { return data; }
        @Override public String getString(String key, String defValue) {
            Object v = data.get(key);
            return v instanceof String ? (String) v : defValue;
        }
        @Override @SuppressWarnings("unchecked") public Set<String> getStringSet(String key, Set<String> defValues) {
            Object v = data.get(key);
            return v instanceof Set ? (Set<String>) v : defValues;
        }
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
                @Override public Editor putStringSet(String key, Set<String> values) { pending.put(key, new HashSet<>(values)); return this; }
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
