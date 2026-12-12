package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

/**
 * Manages the "મારી ભૂલો" (Review Mistakes / Weak Questions) bank.
 * Stores question IDs and the wrong option index selected by the user during exams or practice.
 * When the user corrects a mistake in review mode, it is automatically removed.
 */
public class Task_MistakesManager {

    private static final String PREF_NAME = "rto_user_mistakes_pref";
    private static final String KEY_PREFIX = "mistakes_ids_";
    private static final String KEY_WRONG_OPT_PREFIX = "mistake_wrong_opt_";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private static String getPrefKey(String language) {
        if (language == null || language.trim().isEmpty()) {
            language = "english";
        }
        return KEY_PREFIX + language.toLowerCase().trim();
    }

    private static String getWrongOptionKey(String language, int questionId) {
        if (language == null || language.trim().isEmpty()) {
            language = "english";
        }
        return KEY_WRONG_OPT_PREFIX + language.toLowerCase().trim() + "_" + questionId;
    }

    /**
     * Record a question answered incorrectly without a specific option index (e.g., timed out).
     */
    public static synchronized void recordMistake(Context context, String language, int questionId) {
        recordMistake(context, language, questionId, 0);
    }

    /**
     * Record a question answered incorrectly along with the wrong option index (1, 2, 3, or 0 if unanswered).
     */
    public static synchronized void recordMistake(Context context, String language, int questionId, int wrongOption) {
        if (context == null || questionId <= 0) return;
        recordMistake(getPrefs(context), language, questionId, wrongOption);
    }

    static synchronized void recordMistake(SharedPreferences sp, String language, int questionId, int wrongOption) {
        if (sp == null || questionId <= 0) return;
        String key = getPrefKey(language);
        Set<String> set = new HashSet<>(sp.getStringSet(key, new HashSet<>()));
        set.add(String.valueOf(questionId));
        SharedPreferences.Editor editor = sp.edit().putStringSet(key, set);
        if (wrongOption >= 1 && wrongOption <= 3) {
            editor.putInt(getWrongOptionKey(language, questionId), wrongOption);
        } else {
            editor.remove(getWrongOptionKey(language, questionId));
        }
        editor.apply();
    }

    /**
     * Returns the previously selected wrong option index (1, 2, or 3), or 0 if unavailable/unanswered.
     */
    public static synchronized int getMistakeWrongOption(Context context, String language, int questionId) {
        if (context == null || questionId <= 0) return 0;
        return getMistakeWrongOption(getPrefs(context), language, questionId);
    }

    static synchronized int getMistakeWrongOption(SharedPreferences sp, String language, int questionId) {
        if (sp == null || questionId <= 0) return 0;
        int opt = sp.getInt(getWrongOptionKey(language, questionId), 0);
        return (opt >= 1 && opt <= 3) ? opt : 0;
    }

    /**
     * Remove a question after the user answers it correctly in Review mode.
     */
    public static synchronized void removeMistake(Context context, String language, int questionId) {
        if (context == null || questionId <= 0) return;
        removeMistake(getPrefs(context), language, questionId);
    }

    static synchronized void removeMistake(SharedPreferences sp, String language, int questionId) {
        if (sp == null || questionId <= 0) return;
        String key = getPrefKey(language);
        Set<String> set = new HashSet<>(sp.getStringSet(key, new HashSet<>()));
        boolean removed = set.remove(String.valueOf(questionId));
        SharedPreferences.Editor editor = sp.edit();
        if (removed) {
            editor.putStringSet(key, set);
        }
        editor.remove(getWrongOptionKey(language, questionId));
        editor.apply();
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
        Set<String> set = sp.getStringSet(key, new HashSet<>());
        SharedPreferences.Editor editor = sp.edit().remove(key);
        for (String s : set) {
            try {
                editor.remove(getWrongOptionKey(language, Integer.parseInt(s)));
            } catch (Exception ignored) {}
        }
        editor.apply();
    }
}
