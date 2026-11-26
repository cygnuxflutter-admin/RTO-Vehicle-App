package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

/**
 * Manages the "મારી ભૂલો" (Review Mistakes / Weak Questions) bank.
 * Stores question IDs that the user answered incorrectly during exams or practice.
 * When the user corrects a mistake in review mode, it is automatically removed.
 */
public class Task_MistakesManager {

    private static final String PREF_NAME = "rto_user_mistakes_pref";
    private static final String KEY_PREFIX = "mistakes_ids_";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private static String getPrefKey(String language) {
        if (language == null || language.trim().isEmpty()) {
            language = "english";
        }
        return KEY_PREFIX + language.toLowerCase().trim();
    }

    /**
     * Record a question answered incorrectly.
     */
    public static synchronized void recordMistake(Context context, String language, int questionId) {
        if (context == null || questionId <= 0) return;
        SharedPreferences sp = getPrefs(context);
        String key = getPrefKey(language);
        Set<String> set = new HashSet<>(sp.getStringSet(key, new HashSet<>()));
        set.add(String.valueOf(questionId));
        sp.edit().putStringSet(key, set).apply();
    }

    /**
     * Remove a question after the user answers it correctly in Review mode.
     */
    public static synchronized void removeMistake(Context context, String language, int questionId) {
        if (context == null || questionId <= 0) return;
        SharedPreferences sp = getPrefs(context);
        String key = getPrefKey(language);
        Set<String> set = new HashSet<>(sp.getStringSet(key, new HashSet<>()));
        if (set.remove(String.valueOf(questionId))) {
            sp.edit().putStringSet(key, set).apply();
        }
    }

    /**
     * Returns the set of question IDs the user answered incorrectly.
     */
    public static synchronized Set<Integer> getMistakeQuestionIds(Context context, String language) {
        Set<Integer> result = new HashSet<>();
        if (context == null) return result;
        SharedPreferences sp = getPrefs(context);
        String key = getPrefKey(language);
        Set<String> set = sp.getStringSet(key, new HashSet<>());
        for (String s : set) {
            try {
                result.add(Integer.parseInt(s));
            } catch (Exception ignored) {}
        }
        return result;
    }

    /**
     * Returns the total count of mistakes recorded for the current language.
     */
    public static synchronized int getMistakesCount(Context context, String language) {
        if (context == null) return 0;
        SharedPreferences sp = getPrefs(context);
        String key = getPrefKey(language);
        Set<String> set = sp.getStringSet(key, new HashSet<>());
        return set.size();
    }

    /**
     * Clear all recorded mistakes for a specific language.
     */
    public static synchronized void clearAllMistakes(Context context, String language) {
        if (context == null) return;
        SharedPreferences sp = getPrefs(context);
        String key = getPrefKey(language);
        sp.edit().remove(key).apply();
    }
}
