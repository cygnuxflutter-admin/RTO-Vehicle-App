package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import com.vehicle.information.trending.rtoexam.rto.Task_DataBase.Task_HardQuestionsBank;
import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_QueConstructor;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Task_AdaptiveDifficultyHelperTest {

    @Test
    public void testAllSevenLanguagesHaveValidHardQuestions() {
        String[] languages = {"english", "gujarati", "hindi", "marathi", "kannada", "telugu", "tamil"};
        for (String lang : languages) {
            List<Task_QueConstructor> list = Task_HardQuestionsBank.getHardQuestionsForLanguage(lang);
            assertEquals("Expected 40 hard questions for " + lang, 40, list.size());

            Set<Integer> ids = new HashSet<>();
            for (Task_QueConstructor q : list) {
                assertTrue("ID out of range for " + lang, q.getId() >= 9001 && q.getId() <= 9040);
                assertTrue("Duplicate ID in " + lang, ids.add(q.getId()));
                assertFalse("Empty question in " + lang, q.getQuestion() == null || q.getQuestion().trim().isEmpty());
                String ans = q.getAnswer() != null ? q.getAnswer().trim() : "";
                boolean matchesOption = ans.equals(q.getOption1().trim())
                        || ans.equals(q.getOption2().trim())
                        || ans.equals(q.getOption3().trim());
                assertTrue("Answer must match one of the 3 options in " + lang + " id=" + q.getId(), matchesOption);
                assertTrue("Curated question must classify as hard", Task_AdaptiveDifficultyHelper.isHardQuestion(q));
            }
        }
    }

    @Test
    public void testAdaptiveDifficultyAttemptProgression() {
        List<Task_QueConstructor> pool = new ArrayList<>();
        // 40 curated hard questions (9001..9040)
        pool.addAll(Task_HardQuestionsBank.getHardQuestionsForLanguage("english"));
        // 30 standard questions (1..30)
        for (int i = 1; i <= 30; i++) {
            pool.add(new Task_QueConstructor(i, "Basic traffic sign question #" + i, "Stop", "Stop", "Go", "Wait", "nophoto"));
        }

        Random rng = new Random(42L);

        // Attempt 1: 15 Hard + 0 Standard
        List<Task_QueConstructor> attempt1 = Task_AdaptiveDifficultyHelper.buildAdaptiveExamQuestions(pool, 1, rng);
        assertEquals(15, attempt1.size());
        assertEquals(15, countHard(attempt1));
        for (int i = 0; i < 10; i++) {
            assertTrue("First 10 questions on Attempt #1 should be hard", Task_AdaptiveDifficultyHelper.isHardQuestion(attempt1.get(i)));
        }

        // Attempt 2: 11 Hard + 4 Standard
        List<Task_QueConstructor> attempt2 = Task_AdaptiveDifficultyHelper.buildAdaptiveExamQuestions(pool, 2, rng);
        assertEquals(15, attempt2.size());
        assertEquals(11, countHard(attempt2));

        // Attempt 3+: 8 Hard + 7 Standard
        List<Task_QueConstructor> attempt3 = Task_AdaptiveDifficultyHelper.buildAdaptiveExamQuestions(pool, 3, rng);
        assertEquals(15, attempt3.size());
        assertEquals(8, countHard(attempt3));
    }

    @Test
    public void testNoQuestionRepetitionAcrossThreeConsecutiveExams() {
        List<Task_QueConstructor> pool = new ArrayList<>(Task_HardQuestionsBank.getHardQuestionsForLanguage("english"));
        for (int i = 1; i <= 30; i++) {
            pool.add(new Task_QueConstructor(i, "Standard rule #" + i, "Stop", "Stop", "Go", "Wait", "nophoto"));
        }

        Random rng = new Random(123L);
        Set<Integer> seenIds = new HashSet<>();
        Set<Integer> lastExamIds = new HashSet<>();

        List<Task_QueConstructor> exam1 = Task_AdaptiveDifficultyHelper.buildAdaptiveExamQuestions(pool, 1, seenIds, lastExamIds, rng);
        Set<Integer> exam1Ids = collectIds(exam1);
        assertEquals(15, exam1Ids.size());
        seenIds.addAll(exam1Ids);
        lastExamIds = new HashSet<>(exam1Ids);

        List<Task_QueConstructor> exam2 = Task_AdaptiveDifficultyHelper.buildAdaptiveExamQuestions(pool, 2, seenIds, lastExamIds, rng);
        Set<Integer> exam2Ids = collectIds(exam2);
        assertEquals(15, exam2Ids.size());
        for (int id : exam2Ids) {
            assertFalse("Exam #2 must not repeat any question from Exam #1 (id=" + id + ")", exam1Ids.contains(id));
        }
        seenIds.addAll(exam2Ids);
        lastExamIds = new HashSet<>(exam2Ids);

        List<Task_QueConstructor> exam3 = Task_AdaptiveDifficultyHelper.buildAdaptiveExamQuestions(pool, 3, seenIds, lastExamIds, rng);
        Set<Integer> exam3Ids = collectIds(exam3);
        assertEquals(15, exam3Ids.size());
        for (int id : exam3Ids) {
            assertFalse("Exam #3 must not repeat any question from Exams #1-#2 (id=" + id + ")", seenIds.contains(id));
        }
    }

    private Set<Integer> collectIds(List<Task_QueConstructor> questions) {
        Set<Integer> ids = new HashSet<>();
        for (Task_QueConstructor q : questions) {
            ids.add(q.getId());
        }
        return ids;
    }

    private int countHard(List<Task_QueConstructor> questions) {
        int hard = 0;
        Set<Integer> seen = new HashSet<>();
        for (Task_QueConstructor q : questions) {
            assertTrue("Duplicate question ID in exam", seen.add(q.getId()));
            if (Task_AdaptiveDifficultyHelper.isHardQuestion(q)) {
                hard++;
            }
        }
        return hard;
    }
}
