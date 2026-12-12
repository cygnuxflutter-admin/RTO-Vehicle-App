package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.vehicle.information.trending.rtoexam.rto.Task_DataBase.Task_HardQuestionsBank;

import java.util.HashSet;
import java.util.Set;

/**
 * Tracks mock exam question history per language so users do not get
 * repetitive questions across consecutive mock exams.
 */
public final class Task_ExamHistoryManager {

    private static final String PREF_NAME = "rto_exam_history_pref";
    private static final String KEY_SEEN_PREFIX = "seen_exam_ids_";
    private static final String KEY_LAST_PREFIX = "last_exam_ids_";
    private static final String KEY_CURR_PREFIX = "curr_exam_ids_";

    private Task_ExamHistoryManager() {
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private static String normalizeLang(String language) {
        if (language == null || language.trim().isEmpty()) {
            return "english";
        }
        return language.toLowerCase().trim();
    }

    /**
     * Call at the start of a new Mock Exam so questions shown in the previous attempt
     * are stored as the "last exam" blocklist before picking the new 15 questions.
     */
    public static synchronized void startNewExamSession(Context context, String language) {
        if (context == null) return;
        String lang = normalizeLang(language);
        SharedPreferences prefs = getPrefs(context);
        Set<String> curr = prefs.getStringSet(KEY_CURR_PREFIX + lang, null);
        SharedPreferences.Editor editor = prefs.edit();
        if (curr != null && !curr.isEmpty()) {
            editor.putStringSet(KEY_LAST_PREFIX + lang, new HashSet<>(curr));
        }
        editor.remove(KEY_CURR_PREFIX + lang);
        editor.apply();
    }

    /**
     * Records a question ID when displayed on screen in the active Mock Exam.
     */
    public static synchronized void recordQuestionShown(Context context, String language, int questionId) {
        if (context == null || questionId <= 0) return;
        String lang = normalizeLang(language);
        SharedPreferences prefs = getPrefs(context);
        String idStr = String.valueOf(questionId);

        Set<String> seen = new HashSet<>(getStringSet(prefs, KEY_SEEN_PREFIX + lang));
        seen.add(idStr);

        Set<String> curr = new HashSet<>(getStringSet(prefs, KEY_CURR_PREFIX + lang));
        curr.add(idStr);

        // Once the entire 40-question curated hard bank has been cycled through, reset the seen
        // hard IDs (keeping last exam IDs blocked) so fresh non-repeating rotations continue cleanly.
        int hardSeenCount = 0;
        for (int id = Task_HardQuestionsBank.HARD_ID_START; id <= Task_HardQuestionsBank.HARD_ID_END; id++) {
            if (seen.contains(String.valueOf(id))) {
                hardSeenCount++;
            }
        }
        int totalCuratedHard = (Task_HardQuestionsBank.HARD_ID_END - Task_HardQuestionsBank.HARD_ID_START) + 1;
        if (hardSeenCount >= totalCuratedHard) {
            for (int id = Task_HardQuestionsBank.HARD_ID_START; id <= Task_HardQuestionsBank.HARD_ID_END; id++) {
                String hs = String.valueOf(id);
                if (!curr.contains(hs)) {
                    seen.remove(hs);
                }
            }
        }

        prefs.edit()
                .putStringSet(KEY_SEEN_PREFIX + lang, seen)
                .putStringSet(KEY_CURR_PREFIX + lang, curr)
                .apply();
    }

    public static synchronized Set<Integer> getSeenQuestionIds(Context context, String language) {
        if (context == null) return new HashSet<>();
        String lang = normalizeLang(language);
        return parseIntSet(getStringSet(getPrefs(context), KEY_SEEN_PREFIX + lang));
    }

    public static synchronized Set<Integer> getLastExamQuestionIds(Context context, String language) {
        if (context == null) return new HashSet<>();
        String lang = normalizeLang(language);
        return parseIntSet(getStringSet(getPrefs(context), KEY_LAST_PREFIX + lang));
    }

    private static Set<String> getStringSet(SharedPreferences prefs, String key) {
        Set<String> set = prefs.getStringSet(key, null);
        return set != null ? set : new HashSet<>();
    }

    private static Set<Integer> parseIntSet(Set<String> raw) {
        Set<Integer> result = new HashSet<>();
        for (String s : raw) {
            try {
                result.add(Integer.parseInt(s));
            } catch (NumberFormatException ignored) {
            }
        }
        return result;
    }
}
