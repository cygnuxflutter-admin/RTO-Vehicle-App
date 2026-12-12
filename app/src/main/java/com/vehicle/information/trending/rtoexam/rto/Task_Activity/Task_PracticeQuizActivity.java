package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.util.Log;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;
import androidx.core.widget.NestedScrollView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_DataBase.Task_DBHandler;
import com.vehicle.information.trending.rtoexam.rto.Task_DataBase.Task_HardQuestionsBank;
import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_QueConstructor;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AdaptiveDifficultyHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_MistakesManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_SymbolImageProvider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Task_PracticeQuizActivity extends AllBaseActivity {

    private String str_language = "english";

    // Header & live counters
    private TextView tvTitle;
    private TextView tvCorrectCount, tvWrongCount;
    private TextView chipAll, chipHard, chipSigns, chipRules, chipMistakes;

    // Question Card Views
    private NestedScrollView scrollQuestionContainer;
    private MaterialCardView cardPracticeQuestion;
    private TextView tvQuestionNumber, tvQuestionTag;
    private ImageView ivStatusIcon;
    private TextView tvQuestion;
    private CardView cvImageWrapper;
    private ImageView ivQuestionImage;

    // Options
    private LinearLayout llOption1, llOption2, llOption3;
    private TextView tvOptionBadge1, tvOptionBadge2, tvOptionBadge3;
    private TextView tvOption1, tvOption2, tvOption3;
    private ImageView ivOptionIcon1, ivOptionIcon2, ivOptionIcon3;

    // Feedback
    private LinearLayout llFeedback;
    private TextView tvFeedbackText;

    // Navigation Controls
    private MaterialButton btnPrevQuestion, btnNextQuestion;

    // Empty state & Ad container
    private LinearLayout llEmptyState;
    private TextView tvEmptyTitle, tvEmptySub;
    private RelativeLayout nativeAdContainer;

    // Data structures
    private final List<Task_QueConstructor> masterQuestions = new ArrayList<>();
    private final List<Task_QueConstructor> filteredQuestions = new ArrayList<>();
    private final Map<Integer, Integer> answeredMap = new HashMap<>(); // Question ID -> Selected Option (1, 2, 3)

    private int currentIndex = 0;
    private int correctScore = 0;
    private int wrongScore = 0;
    private int activeFilter = 0; // 0=All, 1=Signs, 2=Rules, 3=Mistakes
    private int questionsAnsweredSinceLastAd = 0;
    private int[] signImages;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#1E40AF"));
        setContentView(R.layout.task_activity_practice_quiz);

        String langExtra = getIntent().getStringExtra("language");
        if (langExtra != null && !langExtra.trim().isEmpty()) {
            this.str_language = langExtra.toLowerCase().trim();
            new com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass(this)
                    .setDataType("user_selected_language", this.str_language);
        }

        signImages = Task_SymbolImageProvider.getImagesForLanguage(str_language);

        initViews();
        setupLanguageLabels();
        loadQuestionsFromDb();
        setupFilterChips();
        loadNativeAd();
        // Do NOT eagerly preload on item 0 to avoid wasted ad requests if user immediately exits

        String initialFilter = getIntent().getStringExtra("initial_filter");
        if ("mistakes".equalsIgnoreCase(initialFilter)) {
            applyFilter(3);
        } else if ("hard".equalsIgnoreCase(initialFilter)) {
            applyFilter(4);
        } else {
            applyFilter(0);
        }
    }

    private void initViews() {
        ImageView ivBack = findViewById(R.id.iv_back);
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> onBackPressed());
        }

        tvTitle = findViewById(R.id.tv_title);
        tvCorrectCount = findViewById(R.id.tv_correct_count);
        tvWrongCount = findViewById(R.id.tv_wrong_count);

        chipAll = findViewById(R.id.chip_all);
        chipHard = findViewById(R.id.chip_hard);
        chipSigns = findViewById(R.id.chip_signs);
        chipRules = findViewById(R.id.chip_rules);
        chipMistakes = findViewById(R.id.chip_mistakes);

        scrollQuestionContainer = findViewById(R.id.scroll_question_container);
        cardPracticeQuestion = findViewById(R.id.card_practice_question);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvQuestionTag = findViewById(R.id.tvQuestionTag);
        ivStatusIcon = findViewById(R.id.ivStatusIcon);
        tvQuestion = findViewById(R.id.tvQuestion);
        cvImageWrapper = findViewById(R.id.cvImageWrapper);
        ivQuestionImage = findViewById(R.id.ivQuestionImage);

        llOption1 = findViewById(R.id.llOption1);
        llOption2 = findViewById(R.id.llOption2);
        llOption3 = findViewById(R.id.llOption3);

        tvOptionBadge1 = findViewById(R.id.tvOptionBadge1);
        tvOptionBadge2 = findViewById(R.id.tvOptionBadge2);
        tvOptionBadge3 = findViewById(R.id.tvOptionBadge3);

        tvOption1 = findViewById(R.id.tvOption1);
        tvOption2 = findViewById(R.id.tvOption2);
        tvOption3 = findViewById(R.id.tvOption3);

        ivOptionIcon1 = findViewById(R.id.ivOptionIcon1);
        ivOptionIcon2 = findViewById(R.id.ivOptionIcon2);
        ivOptionIcon3 = findViewById(R.id.ivOptionIcon3);

        llFeedback = findViewById(R.id.llFeedback);
        tvFeedbackText = findViewById(R.id.tvFeedbackText);

        btnPrevQuestion = findViewById(R.id.btn_prev_question);
        btnNextQuestion = findViewById(R.id.btn_next_question);

        llEmptyState = findViewById(R.id.llEmptyState);
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle);
        tvEmptySub = findViewById(R.id.tvEmptySub);
        nativeAdContainer = findViewById(R.id.native_ad_container);

        if (btnPrevQuestion != null) {
            btnPrevQuestion.setOnClickListener(v -> onPrevClicked());
        }
        if (btnNextQuestion != null) {
            btnNextQuestion.setOnClickListener(v -> onNextClicked());
        }
    }

    private void loadNativeAd() {
        if (nativeAdContainer != null && Task_NetworkUtils.isNetworkAvailable(this)) {
            Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
            if (rc.isPracticeNativeAdEnabled()) {
                Task_NativeAdUtil.LayoutType layoutType = rc.getPracticeNativeLayoutType();
                int customHeightDp = rc.getPracticeNativeHeightDp();
                if (customHeightDp > 0) {
                    int heightPx = (int) (customHeightDp * getResources().getDisplayMetrics().density);
                    android.view.ViewGroup.LayoutParams lp = nativeAdContainer.getLayoutParams();
                    if (lp != null) {
                        lp.height = heightPx;
                        nativeAdContainer.setLayoutParams(lp);
                    }
                }
                Task_NativeAdUtil.loadNativeAd(nativeAdContainer, this, layoutType);
            } else {
                nativeAdContainer.setVisibility(View.GONE);
            }
        }
    }

    private void preloadInterstitialAd() {
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        if (rc.isPracticeInterstitialAdEnabled()) {
            ((MyApplication) getApplication()).loadInterstitialAd("Task_PracticeQuizActivity");
        }
    }

    private void setupLanguageLabels() {
        if ("gujarati".equalsIgnoreCase(str_language)) {
            tvTitle.setText("RTO સરાવ ક્વિઝ (Practice)");
            chipAll.setText("બધા પ્રશ્નો (All)");
            if (chipHard != null) chipHard.setText("🔥 અઘરા પ્રશ્નો (Hard)");
            chipSigns.setText("ટ્રાફિક સંકેતો (Signs)");
            chipRules.setText("નિયમો (Rules)");
            btnPrevQuestion.setText("⏴ અગાઉ");
            btnNextQuestion.setText("આગળ વધો (Next) ⏵");
            updateMistakeChipCount();
            tvEmptyTitle.setText("કોઈ ભૂલો નથી!");
            tvEmptySub.setText("તમે હજુ સુધી કોઈ પ્રશ્ન ખોટો પાડ્યો નથી, અથવા બધી ભૂલો સુધરી ગઈ છે. 🎉");
        } else if ("hindi".equalsIgnoreCase(str_language)) {
            tvTitle.setText("RTO अभ्यास क्विज़ (Practice)");
            chipAll.setText("सभी प्रश्न (All)");
            if (chipHard != null) chipHard.setText("🔥 कठिन सवाल (Hard)");
            chipSigns.setText("सड़क संकेत (Signs)");
            chipRules.setText("नियम (Rules)");
            btnPrevQuestion.setText("⏴ पिछला");
            btnNextQuestion.setText("आगे बढ़ें (Next) ⏵");
            updateMistakeChipCount();
            tvEmptyTitle.setText("कोई गलती नहीं!");
            tvEmptySub.setText("आपने अभी तक कोई प्रश्न गलत नहीं किया है, या सभी गलतियाँ सुधर गई हैं। 🎉");
        } else if ("marathi".equalsIgnoreCase(str_language)) {
            tvTitle.setText("RTO सराव प्रश्नमंजुषा (Practice)");
            chipAll.setText("सर्व प्रश्न (All)");
            if (chipHard != null) chipHard.setText("🔥 अवघड प्रश्न (Hard)");
            chipSigns.setText("वाहतूक चिन्हे (Signs)");
            chipRules.setText("नियम (Rules)");
            btnPrevQuestion.setText("⏴ मागे");
            btnNextQuestion.setText("पुढे चला (Next) ⏵");
            updateMistakeChipCount();
            tvEmptyTitle.setText("कोणतीही चूक नाही!");
            tvEmptySub.setText("तुम्ही अद्याप कोणताही प्रश्न चुकीचा सोडवला नाही, किंवा सर्व चुका सुधारल्या आहेत. 🎉");
        } else if ("kannada".equalsIgnoreCase(str_language)) {
            tvTitle.setText("RTO ಅಭ್ಯಾಸ ರಸಪ್ರಶ್ನೆ (Practice)");
            chipAll.setText("ಎಲ್ಲಾ ಪ್ರಶ್ನೆಗಳು (All)");
            if (chipHard != null) chipHard.setText("🔥 ಕಠಿಣ ಪ್ರಶ್ನೆಗಳು (Hard)");
            chipSigns.setText("ಸಂಚಾರ ಚಿಹ್ನೆಗಳು (Signs)");
            chipRules.setText("ನಿಯಮಗಳು (Rules)");
            btnPrevQuestion.setText("⏴ ಹಿಂದಿನ");
            btnNextQuestion.setText("ಮುಂದೆ (Next) ⏵");
            updateMistakeChipCount();
            tvEmptyTitle.setText("ಯಾವುದೇ ತಪ್ಪುಗಳಿಲ್ಲ!");
            tvEmptySub.setText("ನೀವು ಇನ್ನೂ ಯಾವುದೇ ತಪ್ಪು ಮಾಡಿಲ್ಲ ಅಥವಾ ಎಲ್ಲಾ ತಪ್ಪುಗಳನ್ನು ಸರಿಪಡಿಸಲಾಗಿದೆ. 🎉");
        } else if ("telugu".equalsIgnoreCase(str_language)) {
            tvTitle.setText("RTO అభ్యాస క్విజ్ (Practice)");
            chipAll.setText("అన్ని ప్రశ్నలు (All)");
            if (chipHard != null) chipHard.setText("🔥 కష్టమైన ప్రశ్నలు (Hard)");
            chipSigns.setText("ట్రాఫిక్ చిహ్నాలు (Signs)");
            chipRules.setText("నియమాలు (Rules)");
            btnPrevQuestion.setText("⏴ వెనుకకు");
            btnNextQuestion.setText("తర్వాత (Next) ⏵");
            updateMistakeChipCount();
            tvEmptyTitle.setText("ఎలాంటి తప్పులు లేవు!");
            tvEmptySub.setText("మీరు ఇంకా ఏ ప్రశ్నను తప్పుగా సమాధానం ఇవ్వలేదు, లేదా అన్ని తప్పులు సరిదిద్దబడ్డాయి. 🎉");
        } else if ("tamil".equalsIgnoreCase(str_language)) {
            tvTitle.setText("RTO பயிற்சி வினாடி வினா (Practice)");
            chipAll.setText("அனைத்து கேள்விகள் (All)");
            if (chipHard != null) chipHard.setText("🔥 கடின கேள்விகள் (Hard)");
            chipSigns.setText("போக்குவரத்து சின்னங்கள் (Signs)");
            chipRules.setText("விதிகள் (Rules)");
            btnPrevQuestion.setText("⏴ முந்தைய");
            btnNextQuestion.setText("அடுத்து (Next) ⏵");
            updateMistakeChipCount();
            tvEmptyTitle.setText("தவறுகள் ஏதுமில்லை!");
            tvEmptySub.setText("நீங்கள் இன்னும் எந்த கேள்விக்கும் தவறாக பதிலளிக்கவில்லை அல்லது திருத்தப்பட்டுவிட்டன. 🎉");
        } else {
            tvTitle.setText("RTO Practice Quiz (No Timer)");
            chipAll.setText("All Questions");
            if (chipHard != null) chipHard.setText("🔥 Hard Traps");
            chipSigns.setText("Traffic Signs");
            chipRules.setText("Traffic Rules");
            btnPrevQuestion.setText("⏴ Previous");
            btnNextQuestion.setText("Next Question ⏵");
            updateMistakeChipCount();
            tvEmptyTitle.setText("No Mistakes Recorded!");
            tvEmptySub.setText("You haven't gotten any questions wrong yet, or all weak questions have been cleared! 🎉");
        }
    }

    private void updateMistakeChipCount() {
        if (chipMistakes == null) return;
        int mistakeCount = Task_MistakesManager.getMistakesCount(this, str_language);
        if ("gujarati".equalsIgnoreCase(str_language)) {
            chipMistakes.setText("❌ મારી ભૂલો (" + mistakeCount + ")");
        } else if ("hindi".equalsIgnoreCase(str_language)) {
            chipMistakes.setText("❌ मेरी गलतियाँ (" + mistakeCount + ")");
        } else if ("marathi".equalsIgnoreCase(str_language)) {
            chipMistakes.setText("❌ माझ्या चुका (" + mistakeCount + ")");
        } else if ("kannada".equalsIgnoreCase(str_language)) {
            chipMistakes.setText("❌ ನನ್ನ ತಪ್ಪುಗಳು (" + mistakeCount + ")");
        } else if ("telugu".equalsIgnoreCase(str_language)) {
            chipMistakes.setText("❌ నా తప్పులు (" + mistakeCount + ")");
        } else if ("tamil".equalsIgnoreCase(str_language)) {
            chipMistakes.setText("❌ எனது தவறுகள் (" + mistakeCount + ")");
        } else {
            chipMistakes.setText("❌ My Mistakes (" + mistakeCount + ")");
        }
    }

    private void loadQuestionsFromDb() {
        Task_DBHandler handler = new Task_DBHandler(this);
        Task_HardQuestionsBank.ensureHardQuestionsLoaded(handler, str_language);
        List<Task_QueConstructor> list = handler.getAllQuestions2();
        masterQuestions.clear();
        if (list != null && !list.isEmpty()) {
            List<Task_QueConstructor> hardFirst = new ArrayList<>();
            List<Task_QueConstructor> standard = new ArrayList<>();
            for (Task_QueConstructor q : list) {
                if (Task_AdaptiveDifficultyHelper.isHardQuestion(q)) {
                    hardFirst.add(q);
                } else {
                    standard.add(q);
                }
            }
            masterQuestions.addAll(hardFirst);
            masterQuestions.addAll(standard);
        }
    }

    private void setupFilterChips() {
        chipAll.setOnClickListener(v -> applyFilter(0));
        if (chipHard != null) chipHard.setOnClickListener(v -> applyFilter(4));
        chipSigns.setOnClickListener(v -> applyFilter(1));
        chipRules.setOnClickListener(v -> applyFilter(2));
        chipMistakes.setOnClickListener(v -> applyFilter(3));
        updateChipStyles();
    }

    private void applyFilter(int filterIndex) {
        this.activeFilter = filterIndex;
        updateChipStyles();

        filteredQuestions.clear();
        if (filterIndex == 0) {
            filteredQuestions.addAll(masterQuestions);
        } else if (filterIndex == 1) {
            for (Task_QueConstructor q : masterQuestions) {
                if ("photo".equalsIgnoreCase(q.getPhoto())) {
                    filteredQuestions.add(q);
                }
            }
        } else if (filterIndex == 2) {
            for (Task_QueConstructor q : masterQuestions) {
                if (!"photo".equalsIgnoreCase(q.getPhoto())) {
                    filteredQuestions.add(q);
                }
            }
        } else if (filterIndex == 4) {
            for (Task_QueConstructor q : masterQuestions) {
                if (Task_AdaptiveDifficultyHelper.isHardQuestion(q)) {
                    filteredQuestions.add(q);
                }
            }
        } else if (filterIndex == 3) {
            Set<Integer> wrongIds = Task_MistakesManager.getMistakeQuestionIds(this, str_language);
            for (Task_QueConstructor q : masterQuestions) {
                if (wrongIds.contains(q.getId())) {
                    filteredQuestions.add(q);
                    // Allow the user to re-attempt and clear their mistakes fresh
                    answeredMap.remove(q.getId());
                }
            }
        }

        if (filteredQuestions.isEmpty()) {
            if (scrollQuestionContainer != null) scrollQuestionContainer.setVisibility(View.GONE);
            if (llEmptyState != null) llEmptyState.setVisibility(View.VISIBLE);
        } else {
            if (scrollQuestionContainer != null) scrollQuestionContainer.setVisibility(View.VISIBLE);
            if (llEmptyState != null) llEmptyState.setVisibility(View.GONE);
            currentIndex = 0;
            displayCurrentQuestion();
        }
    }

    private void updateChipStyles() {
        resetChip(chipAll, "All");
        resetChip(chipHard, "Hard");
        resetChip(chipSigns, "Signs");
        resetChip(chipRules, "Rules");
        resetChip(chipMistakes, "Mistakes");

        int hPad = (int) (16 * getResources().getDisplayMetrics().density);

        if (activeFilter == 0) {
            chipAll.setBackgroundResource(R.drawable.bg_quiz_chip_selected_blue);
            chipAll.setTextColor(Color.parseColor("#1E40AF"));
            chipAll.setPadding(hPad, 0, hPad, 0);
        } else if (activeFilter == 4 && chipHard != null) {
            chipHard.setBackgroundResource(R.drawable.bg_quiz_chip_mistakes_selected);
            chipHard.setTextColor(Color.parseColor("#B91C1C"));
            chipHard.setPadding(hPad, 0, hPad, 0);
        } else if (activeFilter == 1) {
            chipSigns.setBackgroundResource(R.drawable.bg_quiz_chip_selected_amber);
            chipSigns.setTextColor(Color.parseColor("#D97706"));
            chipSigns.setPadding(hPad, 0, hPad, 0);
        } else if (activeFilter == 2) {
            chipRules.setBackgroundResource(R.drawable.bg_quiz_chip_selected_blue);
            chipRules.setTextColor(Color.parseColor("#1E40AF"));
            chipRules.setPadding(hPad, 0, hPad, 0);
        } else if (activeFilter == 3) {
            chipMistakes.setBackgroundResource(R.drawable.bg_quiz_chip_mistakes_selected);
            chipMistakes.setTextColor(Color.parseColor("#B91C1C"));
            chipMistakes.setPadding(hPad, 0, hPad, 0);
        }
    }

    private void resetChip(TextView chip, String type) {
        if (chip == null) return;
        int hPad = (int) (16 * getResources().getDisplayMetrics().density);
        if ("Mistakes".equals(type) || "Hard".equals(type)) {
            chip.setBackgroundResource(R.drawable.bg_quiz_chip_mistakes_default);
            chip.setTextColor(Color.parseColor("#DC2626"));
        } else {
            chip.setBackgroundResource(R.drawable.bg_quiz_chip_default);
            chip.setTextColor(Color.parseColor("#475569"));
        }
        chip.setPadding(hPad, 0, hPad, 0);
    }

    private void displayCurrentQuestion() {
        if (currentIndex < 0 || currentIndex >= filteredQuestions.size()) return;

        Task_QueConstructor q = filteredQuestions.get(currentIndex);
        int totalQuestions = filteredQuestions.size();

        // Meta row
        tvQuestionNumber.setText("# " + (currentIndex + 1) + " / " + totalQuestions);
        boolean isSign = "photo".equalsIgnoreCase(q.getPhoto());
        if (isSign) {
            tvQuestionTag.setText(getSignTagLabel());
            tvQuestionTag.setBackgroundColor(Color.parseColor("#FEF3C7"));
            tvQuestionTag.setTextColor(Color.parseColor("#D97706"));

            int qId = q.getId();
            int resId = 0;
            if (signImages != null && qId >= 0 && qId < signImages.length) {
                resId = signImages[qId];
            }
            if (resId > 1000) {
                cvImageWrapper.setVisibility(View.VISIBLE);
                ivQuestionImage.setImageResource(resId);
            } else {
                cvImageWrapper.setVisibility(View.GONE);
            }
        } else if (Task_AdaptiveDifficultyHelper.isHardQuestion(q)) {
            tvQuestionTag.setText(getHardTagLabel());
            tvQuestionTag.setBackgroundColor(Color.parseColor("#FEF2F2"));
            tvQuestionTag.setTextColor(Color.parseColor("#DC2626"));
            cvImageWrapper.setVisibility(View.GONE);
        } else {
            tvQuestionTag.setText(getRuleTagLabel());
            tvQuestionTag.setBackgroundColor(Color.parseColor("#F1F5F9"));
            tvQuestionTag.setTextColor(Color.parseColor("#475569"));
            cvImageWrapper.setVisibility(View.GONE);
        }

        // Question text
        tvQuestion.setText(q.getQuestion());

        // Option strings
        tvOption1.setText(q.getOption1());
        tvOption2.setText(q.getOption2());
        tvOption3.setText(q.getOption3());

        // Reset option styles
        resetOptionStyle(llOption1, tvOptionBadge1, tvOption1, ivOptionIcon1, "A");
        resetOptionStyle(llOption2, tvOptionBadge2, tvOption2, ivOptionIcon2, "B");
        resetOptionStyle(llOption3, tvOptionBadge3, tvOption3, ivOptionIcon3, "C");
        llFeedback.setVisibility(View.GONE);
        ivStatusIcon.setVisibility(View.GONE);

        // Previous button state
        btnPrevQuestion.setVisibility(currentIndex > 0 ? View.VISIBLE : View.INVISIBLE);

        // Next button state
        boolean isLast = (currentIndex == totalQuestions - 1);
        btnNextQuestion.setText(isLast ? getFinishButtonLabel() : getNextButtonLabel());

        // Check if question was already answered previously in this session
        Integer previousAnswer = answeredMap.get(q.getId());
        if (previousAnswer != null) {
            applyAnswerVisuals(q, previousAnswer, false);
        } else {
            if (activeFilter == 3) {
                applyMistakeReviewVisuals(q);
            }
            llOption1.setOnClickListener(v -> handleOptionSelection(q, 1));
            llOption2.setOnClickListener(v -> handleOptionSelection(q, 2));
            llOption3.setOnClickListener(v -> handleOptionSelection(q, 3));
        }

        // Scroll back to top of question card smoothly
        if (scrollQuestionContainer != null) {
            scrollQuestionContainer.smoothScrollTo(0, 0);
        }
        Task_AnimationHelper.animateSlideInFromRight(cardPracticeQuestion, 40f, 250, 0);
    }

    private void handleOptionSelection(Task_QueConstructor q, int selectedOpt) {
        if (answeredMap.containsKey(q.getId())) return;
        answeredMap.put(q.getId(), selectedOpt);

        String selectedAnswer = (selectedOpt == 1) ? q.getOption1() : (selectedOpt == 2) ? q.getOption2() : q.getOption3();
        boolean isCorrect = q.getAnswer().trim().equals(selectedAnswer != null ? selectedAnswer.trim() : "");

        if (isCorrect) {
            correctScore++;
            tvCorrectCount.setText("✓ " + correctScore);
            Task_AnimationHelper.animatePop(tvCorrectCount);
            Task_MistakesManager.removeMistake(this, str_language, q.getId());
        } else {
            wrongScore++;
            tvWrongCount.setText("✗ " + wrongScore);
            Task_AnimationHelper.animatePop(tvWrongCount);
            Task_MistakesManager.recordMistake(this, str_language, q.getId(), selectedOpt);
        }

        updateMistakeChipCount();
        applyAnswerVisuals(q, selectedOpt, true);
    }

    private int getCorrectOptionIndex(Task_QueConstructor q) {
        String ans = q.getAnswer() != null ? q.getAnswer().trim() : "";
        if (q.getOption2() != null && ans.equals(q.getOption2().trim())) {
            return 2;
        }
        if (q.getOption3() != null && ans.equals(q.getOption3().trim())) {
            return 3;
        }
        return 1;
    }

    private void applyMistakeReviewVisuals(Task_QueConstructor q) {
        int correctOpt = getCorrectOptionIndex(q);
        int wrongOpt = Task_MistakesManager.getMistakeWrongOption(this, str_language, q.getId());

        // Highlight right option in green
        highlightOptionByIndex(correctOpt, true);

        // Highlight the wrong option chosen earlier in red (if available and distinct from correct)
        if (wrongOpt >= 1 && wrongOpt <= 3 && wrongOpt != correctOpt) {
            highlightOptionByIndex(wrongOpt, false);
        } else {
            wrongOpt = 0;
        }

        if (ivStatusIcon != null) {
            ivStatusIcon.setVisibility(View.VISIBLE);
            ivStatusIcon.setImageResource(R.drawable.ic_close);
            ivStatusIcon.setColorFilter(Color.parseColor("#DC2626"));
        }

        llFeedback.setVisibility(View.VISIBLE);
        llFeedback.setBackgroundResource(R.drawable.bg_practice_option_wrong);
        tvFeedbackText.setTextColor(Color.parseColor("#DC2626"));
        tvFeedbackText.setText(getMistakeReviewFeedbackText(wrongOpt, correctOpt));
    }

    private void highlightOptionByIndex(int optIndex, boolean isCorrect) {
        if (optIndex == 1) {
            setOptionState(llOption1, tvOptionBadge1, tvOption1, ivOptionIcon1, isCorrect);
        } else if (optIndex == 2) {
            setOptionState(llOption2, tvOptionBadge2, tvOption2, ivOptionIcon2, isCorrect);
        } else if (optIndex == 3) {
            setOptionState(llOption3, tvOptionBadge3, tvOption3, ivOptionIcon3, isCorrect);
        }
    }

    private void applyAnswerVisuals(Task_QueConstructor q, int selectedOpt, boolean animate) {
        llOption1.setOnClickListener(null);
        llOption2.setOnClickListener(null);
        llOption3.setOnClickListener(null);

        int correctOpt = getCorrectOptionIndex(q);
        boolean isCorrect = (selectedOpt == correctOpt);

        // Reset all options first so previous mistake-review colors don't linger
        resetOptionStyle(llOption1, tvOptionBadge1, tvOption1, ivOptionIcon1, "A");
        resetOptionStyle(llOption2, tvOptionBadge2, tvOption2, ivOptionIcon2, "B");
        resetOptionStyle(llOption3, tvOptionBadge3, tvOption3, ivOptionIcon3, "C");

        // Highlight selected option
        highlightOptionByIndex(selectedOpt, isCorrect);

        // If selected option was wrong, highlight the correct one in green
        if (!isCorrect) {
            highlightOptionByIndex(correctOpt, true);
        }

        if (ivStatusIcon != null) {
            ivStatusIcon.setVisibility(View.VISIBLE);
            ivStatusIcon.setImageResource(isCorrect ? R.drawable.ic_exam_pass : R.drawable.ic_close);
            ivStatusIcon.setColorFilter(Color.parseColor(isCorrect ? "#16A34A" : "#DC2626"));
        }

        // Feedback Banner
        llFeedback.setVisibility(View.VISIBLE);
        if (isCorrect) {
            llFeedback.setBackgroundResource(R.drawable.bg_practice_option_correct);
            tvFeedbackText.setTextColor(Color.parseColor("#16A34A"));
            tvFeedbackText.setText(getCorrectFeedbackText());
        } else {
            llFeedback.setBackgroundResource(R.drawable.bg_practice_option_wrong);
            tvFeedbackText.setTextColor(Color.parseColor("#DC2626"));
            tvFeedbackText.setText(getWrongFeedbackText());
        }

        if (animate) {
            Task_AnimationHelper.animatePop(llFeedback);
        }
    }

    private void resetOptionStyle(LinearLayout container, TextView badge, TextView text, ImageView icon, String letter) {
        container.setBackgroundResource(R.drawable.bg_practice_option_default);
        badge.setText(letter);
        badge.setTextColor(Color.parseColor("#475569"));
        text.setTextColor(Color.parseColor("#1E293B"));
        icon.setVisibility(View.GONE);
    }

    private void setOptionState(LinearLayout container, TextView badge, TextView text, ImageView icon, boolean isCorrect) {
        if (isCorrect) {
            container.setBackgroundResource(R.drawable.bg_practice_option_correct);
            badge.setTextColor(Color.parseColor("#16A34A"));
            text.setTextColor(Color.parseColor("#15803D"));
            icon.setVisibility(View.VISIBLE);
            icon.setImageResource(R.drawable.ic_exam_pass);
            icon.setColorFilter(Color.parseColor("#16A34A"));
        } else {
            container.setBackgroundResource(R.drawable.bg_practice_option_wrong);
            badge.setTextColor(Color.parseColor("#DC2626"));
            text.setTextColor(Color.parseColor("#B91C1C"));
            icon.setVisibility(View.VISIBLE);
            icon.setImageResource(R.drawable.ic_close);
            icon.setColorFilter(Color.parseColor("#DC2626"));
        }
    }

    private void onPrevClicked() {
        if (currentIndex > 0) {
            currentIndex--;
            displayCurrentQuestion();
        }
    }

    private void onNextClicked() {
        if (currentIndex < filteredQuestions.size() - 1) {
            checkAndTriggerInterstitialThenAdvance();
        } else {
            // Reached the end of questions
            Toast.makeText(this, getCongratulationsText(), Toast.LENGTH_SHORT).show();
            MyApplication.showInterstitialAd(this, this::finish);
        }
    }

    private void checkAndTriggerInterstitialThenAdvance() {
        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
        int adInterval = rc.getPracticeInterstitialInterval();
        questionsAnsweredSinceLastAd++;
        Log.d("USER_TIER", "📝 [PRACTICE_QUIZ] Question #" + (currentIndex + 1) + " checked | Progress: " + questionsAnsweredSinceLastAd + "/" + adInterval + " answers towards Ad");

        if (rc.isPracticeInterstitialAdEnabled() && questionsAnsweredSinceLastAd >= adInterval) {
            questionsAnsweredSinceLastAd = 0;
            Log.d("USER_TIER", "🎬 [PRACTICE_QUIZ] Target " + adInterval + " answers reached -> Showing Interstitial Ad now!");
            MyApplication.showInterstitialAdWithOutCount(this, this::advanceToNextQuestion);
        } else {
            advanceToNextQuestion();
        }
    }

    private void advanceToNextQuestion() {
        currentIndex++;
        displayCurrentQuestion();
    }

    // Localized Strings
    private String getSignTagLabel() {
        if ("gujarati".equalsIgnoreCase(str_language)) return "ટ્રાફિક સંકેત";
        if ("hindi".equalsIgnoreCase(str_language)) return "सड़क संकेत";
        if ("marathi".equalsIgnoreCase(str_language)) return "वाहतूक चिन्ह";
        if ("kannada".equalsIgnoreCase(str_language)) return "ಸಂಚಾರ ಚಿಹ್ನೆ";
        if ("telugu".equalsIgnoreCase(str_language)) return "ట్రాఫిక్ చిహ్నం";
        if ("tamil".equalsIgnoreCase(str_language)) return "சாலை சின்னம்";
        return "Traffic Sign";
    }

    private String getRuleTagLabel() {
        if ("gujarati".equalsIgnoreCase(str_language)) return "ટ્રાફિક નિયમ";
        if ("hindi".equalsIgnoreCase(str_language)) return "यातायात नियम";
        if ("marathi".equalsIgnoreCase(str_language)) return "वाहतूक नियम";
        if ("kannada".equalsIgnoreCase(str_language)) return "ಸಂಚಾರ ನಿಯಮ";
        if ("telugu".equalsIgnoreCase(str_language)) return "ట్రాఫిక్ నియమం";
        if ("tamil".equalsIgnoreCase(str_language)) return "போக்குவரத்து விதி";
        return "Traffic Rule";
    }

    private String getNextButtonLabel() {
        if ("gujarati".equalsIgnoreCase(str_language)) return "આગળ વધો (Next) ⏵";
        if ("hindi".equalsIgnoreCase(str_language)) return "आगे बढ़ें (Next) ⏵";
        if ("marathi".equalsIgnoreCase(str_language)) return "पुढे चला (Next) ⏵";
        if ("kannada".equalsIgnoreCase(str_language)) return "ಮುಂದೆ (Next) ⏵";
        if ("telugu".equalsIgnoreCase(str_language)) return "తర్వాత (Next) ⏵";
        if ("tamil".equalsIgnoreCase(str_language)) return "அடுத்து (Next) ⏵";
        return "Next Question ⏵";
    }

    private String getFinishButtonLabel() {
        if ("gujarati".equalsIgnoreCase(str_language)) return "સરાવ પૂર્ણ કરો 🎉";
        if ("hindi".equalsIgnoreCase(str_language)) return "अभ्यास समाप्त 🎉";
        if ("marathi".equalsIgnoreCase(str_language)) return "सराव पूर्ण 🎉";
        if ("kannada".equalsIgnoreCase(str_language)) return "ಅಭ್ಯಾಸ ಮುಕ್ತಾಯ 🎉";
        if ("telugu".equalsIgnoreCase(str_language)) return "అభ్యాసం పూర్తయింది 🎉";
        if ("tamil".equalsIgnoreCase(str_language)) return "பயிற்சி முடிந்தது 🎉";
        return "Finish Practice 🎉";
    }

    private String getCorrectFeedbackText() {
        if ("gujarati".equalsIgnoreCase(str_language)) return "✓ ઉત્તમ! સાચો જવાબ છે.";
        if ("hindi".equalsIgnoreCase(str_language)) return "✓ उत्तम! सही उत्तर है।";
        if ("marathi".equalsIgnoreCase(str_language)) return "✓ उत्तम! अचूक उत्तर.";
        if ("kannada".equalsIgnoreCase(str_language)) return "✓ ಅತ್ಯುತ್ತಮ! ಸರಿಯಾದ ಉತ್ತರ.";
        if ("telugu".equalsIgnoreCase(str_language)) return "✓ చాలా బాగుంది! సరైన సమాధానం.";
        if ("tamil".equalsIgnoreCase(str_language)) return "✓ நன்று! சரியான பதில்.";
        return "✓ Excellent! Correct Answer.";
    }

    private String getHardTagLabel() {
        if ("gujarati".equalsIgnoreCase(str_language)) return "🔥 અઘરો પ્રશ્ન";
        if ("hindi".equalsIgnoreCase(str_language)) return "🔥 कठिन सवाल";
        if ("marathi".equalsIgnoreCase(str_language)) return "🔥 अवघड प्रश्न";
        if ("kannada".equalsIgnoreCase(str_language)) return "🔥 ಕಠಿಣ ಪ್ರಶ್ನೆ";
        if ("telugu".equalsIgnoreCase(str_language)) return "🔥 కష్టమైన ప్రశ్న";
        if ("tamil".equalsIgnoreCase(str_language)) return "🔥 கடின கேள்வி";
        return "🔥 Exam Trap";
    }

    private String getWrongFeedbackText() {
        if ("gujarati".equalsIgnoreCase(str_language)) return "✗ ખોટો જવાબ! સાચો જવાબ લીલા રંગમાં દર્શાવેલ છે.";
        if ("hindi".equalsIgnoreCase(str_language)) return "✗ गलत उत्तर! सही उत्तर हरे रंग में हाइलाइट है।";
        if ("marathi".equalsIgnoreCase(str_language)) return "✗ चुकीचे उत्तर! अचूक उत्तर हिरव्या रंगात दाखवले आहे.";
        if ("kannada".equalsIgnoreCase(str_language)) return "✗ ತಪ್ಪಾದ ಉತ್ತರ! ಸರಿಯಾದ ಉತ್ತರವನ್ನು ಹಸಿರು ಬಣ್ಣದಲ್ಲಿ ತೋರಿಸಲಾಗಿದೆ.";
        if ("telugu".equalsIgnoreCase(str_language)) return "✗ తప్పు సమాధానం! సరైన సమాధానం ఆకుపచ్చ రంగులో చూపబడింది.";
        if ("tamil".equalsIgnoreCase(str_language)) return "✗ தவறான பதில்! சரியான பதில் பச்சை நிறத்தில் காட்டப்பட்டுள்ளது.";
        return "✗ Incorrect! The correct answer is highlighted in green.";
    }

    private String getMistakeReviewFeedbackText(int wrongOpt, int correctOpt) {
        String wrongLetter = wrongOpt == 1 ? "A" : wrongOpt == 2 ? "B" : wrongOpt == 3 ? "C" : "";
        String rightLetter = correctOpt == 1 ? "A" : correctOpt == 2 ? "B" : "C";
        if ("gujarati".equalsIgnoreCase(str_language)) {
            if (!wrongLetter.isEmpty()) {
                return "✗ તમે વિકલ્પ " + wrongLetter + " ખોટો પસંદ કર્યો હતો • સાચો જવાબ: " + rightLetter + " (લીલા રંગમાં)";
            }
            return "✗ અગાઉ ખોટો જવાબ • સાચો જવાબ: " + rightLetter + " (લીલા રંગમાં)";
        }
        if ("hindi".equalsIgnoreCase(str_language)) {
            if (!wrongLetter.isEmpty()) {
                return "✗ आपने विकल्प " + wrongLetter + " गलत चुना था • सही उत्तर: " + rightLetter + " (हरे रंग में)";
            }
            return "✗ पिछला गलत उत्तर • सही उत्तर: " + rightLetter + " (हरे रंग में)";
        }
        if ("marathi".equalsIgnoreCase(str_language)) {
            if (!wrongLetter.isEmpty()) {
                return "✗ तुम्ही पर्याय " + wrongLetter + " चुकीचा निवडला होता • अचूक उत्तर: " + rightLetter;
            }
            return "✗ मागील चुकीचे उत्तर • अचूक उत्तर: " + rightLetter;
        }
        if ("kannada".equalsIgnoreCase(str_language)) {
            if (!wrongLetter.isEmpty()) {
                return "✗ ನೀವು ಆಯ್ಕೆ " + wrongLetter + " ತಪ್ಪಾಗಿ ಆರಿಸಿದ್ದೀರಿ • ಸರಿ ಉತ್ತರ: " + rightLetter;
            }
            return "✗ ಹಿಂದಿನ ತಪ್ಪಾದ ಉತ್ತರ • ಸರಿ ಉತ್ತರ: " + rightLetter;
        }
        if ("telugu".equalsIgnoreCase(str_language)) {
            if (!wrongLetter.isEmpty()) {
                return "✗ మీరు ఎంపిక " + wrongLetter + " తప్పుగా ఎంచుకున్నారు • సరైన సమాధానం: " + rightLetter;
            }
            return "✗ మునుపటి తప్పు సమాధానం • సరైన సమాధానం: " + rightLetter;
        }
        if ("tamil".equalsIgnoreCase(str_language)) {
            if (!wrongLetter.isEmpty()) {
                return "✗ நீங்கள் விருப்பம் " + wrongLetter + " தவறாக தேர்ந்தெடுத்தீர்கள் • சரியான பதில்: " + rightLetter;
            }
            return "✗ முந்தைய தவறான பதில் • சரியான பதில்: " + rightLetter;
        }
        if (!wrongLetter.isEmpty()) {
            return "✗ You chose Option " + wrongLetter + " (Wrong) • Correct: Option " + rightLetter + " (Green)";
        }
        return "✗ Answered wrong earlier • Correct Answer: Option " + rightLetter + " (Green)";
    }

    private String getCongratulationsText() {
        if ("gujarati".equalsIgnoreCase(str_language)) return "🎉 અભિનંદન! તમે તમામ પ્રશ્નો પૂર્ણ કરી લીધા છે.";
        if ("hindi".equalsIgnoreCase(str_language)) return "🎉 बधाई हो! आपने सभी प्रश्न पूरे कर लिए हैं।";
        if ("marathi".equalsIgnoreCase(str_language)) return "🎉 अभिनंदन! तुम्ही सर्व प्रश्न पूर्ण केले आहेत.";
        if ("kannada".equalsIgnoreCase(str_language)) return "🎉 ಅಭಿನಂದನೆಗಳು! ನೀವು ಎಲ್ಲಾ ಪ್ರಶ್ನೆಗಳನ್ನು ಪೂರ್ಣಗೊಳಿಸಿದ್ದೀರಿ.";
        if ("telugu".equalsIgnoreCase(str_language)) return "🎉 అభినందనలు! మీరు అన్ని ప్రశ్నలను పూర్తి చేసారు.";
        if ("tamil".equalsIgnoreCase(str_language)) return "🎉 வாழ்த்துகள்! நீங்கள் அனைத்து கேள்விகளையும் முடித்துவிட்டீர்கள்.";
        return "🎉 Congratulations! You have completed all questions.";
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateMistakeChipCount();
        if (activeFilter == 3) {
            Set<Integer> wrongIds = Task_MistakesManager.getMistakeQuestionIds(this, str_language);
            filteredQuestions.clear();
            for (Task_QueConstructor q : masterQuestions) {
                if (wrongIds.contains(q.getId())) {
                    filteredQuestions.add(q);
                    answeredMap.remove(q.getId());
                }
            }
            if (filteredQuestions.isEmpty()) {
                if (scrollQuestionContainer != null) scrollQuestionContainer.setVisibility(View.GONE);
                if (llEmptyState != null) llEmptyState.setVisibility(View.VISIBLE);
            } else {
                if (scrollQuestionContainer != null) scrollQuestionContainer.setVisibility(View.VISIBLE);
                if (llEmptyState != null) llEmptyState.setVisibility(View.GONE);
                if (currentIndex >= filteredQuestions.size()) currentIndex = 0;
                displayCurrentQuestion();
            }
        }
    }

    @Override
    public void onBackPressed() {
        MyApplication.showInterstitialAd(this, this::finish);
    }
}
