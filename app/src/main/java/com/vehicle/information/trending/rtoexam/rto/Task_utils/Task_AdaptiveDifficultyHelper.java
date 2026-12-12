package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import com.vehicle.information.trending.rtoexam.rto.Task_DataBase.Task_HardQuestionsBank;
import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_QueConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Adaptive difficulty selector for the 15-question Mock Exam:
 * - Attempt #1: Full-hard (15 hard traps + 0 standard) so first-time users
 *   experience maximum exam pressure, spot mistakes, and return to practice.
 * - Attempt #2: Fairly tough (11 hard + 4 standard) - noticeably fairer than the first attempt.
 * - Attempt #3+: Balanced-challenging (8 hard + 7 standard) - still keeps real exam standards.
 */
public final class Task_AdaptiveDifficultyHelper {

    public static final int TOTAL_EXAM_QUESTIONS = 15;

    private static final String[] HARD_KEYWORDS = {
            "section", "કલમ", "धारा", "कलम", "ಸೆಕ್ಷನ್", "సెక్షన్", "பிரிவு",
            "₹", "rs.", "fine", "jail", "imprisonment", "દંડ", "જુર્માના", "जुर्माना", "दंड", "ದಂಡ", "జరిమానా", "அபராதம்",
            "km/h", "mg", "alcohol", "આલ્કોહોલ", "अल्कोहल", "अल्कोहोल", "ಆಲ್ಕೋಹಾಲ್", "ఆల్కహాల్", "ஆல்கஹால்",
            "form 2", "form 3", "ફોર્મ", "फॉर्म", "ಫಾರ್ಮ್", "ఫారమ్", "படிவம்",
            "validity", "valid", "months", "years", "માસ", "મહિના", "वर्ष", "वर्षे", "ತಿಂಗಳು", "నెలలు", "மாத",
            "braking", "stopping distance", "cc", "axle", "weight", "noc"
    };

    private Task_AdaptiveDifficultyHelper() {
    }

    /**
     * Returns true if a question belongs to the curated hard bank or tests tough rules/penalties/numbers.
     */
    public static boolean isHardQuestion(Task_QueConstructor q) {
        if (q == null) return false;
        int id = q.getId();
        if (id >= Task_HardQuestionsBank.HARD_ID_START && id <= Task_HardQuestionsBank.HARD_ID_END) {
            return true;
        }
        String text = (q.getQuestion() != null ? q.getQuestion() : "").toLowerCase(Locale.US);
        String ans = (q.getAnswer() != null ? q.getAnswer() : "").toLowerCase(Locale.US);
        String combined = text + " " + ans;
        for (String kw : HARD_KEYWORDS) {
            if (combined.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Target number of hard questions out of 15 based on exam attempt number (1-indexed).
     */
    public static int getHardQuestionTargetForAttempt(int attemptNumber) {
        if (attemptNumber <= 1) return 15;
        if (attemptNumber == 2) return 11;
        return 8;
    }

    public static ArrayList<Task_QueConstructor> buildAdaptiveExamQuestions(
            List<Task_QueConstructor> allQuestions,
            int attemptNumber) {
        return buildAdaptiveExamQuestions(allQuestions, attemptNumber, null, null, new Random());
    }

    public static ArrayList<Task_QueConstructor> buildAdaptiveExamQuestions(
            List<Task_QueConstructor> allQuestions,
            int attemptNumber,
            Random random) {
        return buildAdaptiveExamQuestions(allQuestions, attemptNumber, null, null, random);
    }

    /**
     * Selects 15 adaptive exam questions while preventing repetition across exams:
     * Tier 0: Never seen in current cycle AND not in last exam
     * Tier 1: Seen earlier in cycle, but NOT in immediately previous exam
     * Tier 2: Shown in immediately previous exam (last resort only if pool < needed)
     */
    public static ArrayList<Task_QueConstructor> buildAdaptiveExamQuestions(
            List<Task_QueConstructor> allQuestions,
            int attemptNumber,
            Set<Integer> seenQuestionIds,
            Set<Integer> lastExamQuestionIds,
            Random random) {
        ArrayList<Task_QueConstructor> result = new ArrayList<>();
        if (allQuestions == null || allQuestions.isEmpty()) {
            return result;
        }
        Random rng = random != null ? random : new Random();
        Set<Integer> seenSet = seenQuestionIds != null ? seenQuestionIds : Collections.emptySet();
        Set<Integer> lastSet = lastExamQuestionIds != null ? lastExamQuestionIds : Collections.emptySet();

        List<Task_QueConstructor> curatedHard = new ArrayList<>();
        List<Task_QueConstructor> otherHard = new ArrayList<>();
        List<Task_QueConstructor> standardPool = new ArrayList<>();
        Set<Integer> uniqueIds = new HashSet<>();
        Set<String> uniqueTexts = new HashSet<>();

        for (Task_QueConstructor q : allQuestions) {
            if (q == null) continue;
            if (!uniqueIds.add(q.getId())) continue;
            String normalizedText = q.getQuestion() != null
                    ? q.getQuestion().trim().toLowerCase(Locale.ROOT)
                    : "";
            if (!normalizedText.isEmpty() && !uniqueTexts.add(normalizedText)) continue;

            if (q.getId() >= Task_HardQuestionsBank.HARD_ID_START && q.getId() <= Task_HardQuestionsBank.HARD_ID_END) {
                curatedHard.add(q);
            } else if (isHardQuestion(q)) {
                otherHard.add(q);
            } else {
                standardPool.add(q);
            }
        }

        curatedHard = orderFreshFirst(curatedHard, seenSet, lastSet, rng);
        otherHard = orderFreshFirst(otherHard, seenSet, lastSet, rng);
        standardPool = orderFreshFirst(standardPool, seenSet, lastSet, rng);

        List<Task_QueConstructor> hardPool = new ArrayList<>(curatedHard.size() + otherHard.size());
        // Interleave fresh curated & fresh other hard only after curated tier-0/1? Keep curated traps prioritized
        // within each freshness tier so unseen curated traps always come before older repeats.
        List<Task_QueConstructor> freshHard = new ArrayList<>();
        List<Task_QueConstructor> olderSeenHard = new ArrayList<>();
        List<Task_QueConstructor> lastExamHard = new ArrayList<>();
        splitByFreshness(curatedHard, seenSet, lastSet, freshHard, olderSeenHard, lastExamHard);
        splitByFreshness(otherHard, seenSet, lastSet, freshHard, olderSeenHard, lastExamHard);
        hardPool.addAll(freshHard);
        hardPool.addAll(olderSeenHard);
        hardPool.addAll(lastExamHard);

        int targetTotal = Math.min(TOTAL_EXAM_QUESTIONS, hardPool.size() + standardPool.size());
        int hardTarget = Math.min(getHardQuestionTargetForAttempt(attemptNumber), targetTotal);

        int hardPickCount = Math.min(hardTarget, hardPool.size());
        int standardPickCount = Math.min(targetTotal - hardPickCount, standardPool.size());

        // If standard pool was smaller than needed, pull extra from hard pool
        if (hardPickCount + standardPickCount < targetTotal) {
            int extraHard = Math.min(targetTotal - (hardPickCount + standardPickCount), hardPool.size() - hardPickCount);
            hardPickCount += extraHard;
        }

        List<Task_QueConstructor> pickedHard = new ArrayList<>(hardPool.subList(0, hardPickCount));
        List<Task_QueConstructor> pickedStandard = new ArrayList<>(standardPool.subList(0, standardPickCount));

        if (attemptNumber <= 1 && !pickedHard.isEmpty()) {
            // Attempt #1: lead with top psychological traps right at the start so the user immediately feels challenged
            int frontCount = Math.min(10, pickedHard.size());
            result.addAll(pickedHard.subList(0, frontCount));

            List<Task_QueConstructor> tail = new ArrayList<>();
            tail.addAll(pickedHard.subList(frontCount, pickedHard.size()));
            tail.addAll(pickedStandard);
            Collections.shuffle(tail, rng);
            result.addAll(tail);
        } else {
            result.addAll(pickedHard);
            result.addAll(pickedStandard);
            Collections.shuffle(result, rng);
        }

        return result;
    }

    private static List<Task_QueConstructor> orderFreshFirst(
            List<Task_QueConstructor> source,
            Set<Integer> seenSet,
            Set<Integer> lastSet,
            Random rng) {
        List<Task_QueConstructor> fresh = new ArrayList<>();
        List<Task_QueConstructor> olderSeen = new ArrayList<>();
        List<Task_QueConstructor> lastExam = new ArrayList<>();
        splitByFreshness(source, seenSet, lastSet, fresh, olderSeen, lastExam);
        Collections.shuffle(fresh, rng);
        Collections.shuffle(olderSeen, rng);
        Collections.shuffle(lastExam, rng);

        List<Task_QueConstructor> ordered = new ArrayList<>(source.size());
        ordered.addAll(fresh);
        ordered.addAll(olderSeen);
        ordered.addAll(lastExam);
        return ordered;
    }

    private static void splitByFreshness(
            List<Task_QueConstructor> source,
            Set<Integer> seenSet,
            Set<Integer> lastSet,
            List<Task_QueConstructor> freshOut,
            List<Task_QueConstructor> olderSeenOut,
            List<Task_QueConstructor> lastExamOut) {
        for (Task_QueConstructor q : source) {
            int id = q.getId();
            if (lastSet.contains(id)) {
                lastExamOut.add(q);
            } else if (seenSet.contains(id)) {
                olderSeenOut.add(q);
            } else {
                freshOut.add(q);
            }
        }
    }
}
