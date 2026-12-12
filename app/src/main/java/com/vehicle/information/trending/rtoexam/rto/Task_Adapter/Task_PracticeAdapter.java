package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;

import android.app.Activity;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_QueConstructor;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_MistakesManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import android.os.Handler;
import android.os.Looper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LoaderLanguageHelper;
import java.util.HashSet;
import java.util.Set;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Task_PracticeAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_QUESTION = 0;
    private static final int VIEW_TYPE_AD = 1;
    private static final int VIEW_TYPE_LOADER = 2;

    private final Activity activity;
    private final List<Task_QueConstructor> questions = new ArrayList<>();
    private final String str_language;
    private final int[] images;
    private final boolean isAdEnabled;
    private final int adInterval;
    private final OnPracticeScoreListener listener;

    // Track answered questions: questionId -> selectedOption (1, 2, 3)
    private final Map<Integer, Integer> answeredMap = new HashMap<>();
    // Smart Gated Progressive Loading
    private int unlockedQuestionsCount;
    private final Set<Integer> unlockedAdPositions = new HashSet<>();
    private final Set<Integer> pendingLoaderPositions = new HashSet<>();
    private final Map<Integer, Runnable> pendingTimeouts = new HashMap<>();
    private final Map<Integer, Runnable> pendingPostLoads = new HashMap<>();
    private final Handler timeoutHandler = new Handler(Looper.getMainLooper());
    private static final long AD_LOAD_TIMEOUT_MS = 3000L;
    private static final long AD_POST_LOAD_SPIN_MS = 2000L;

    public interface OnPracticeScoreListener {
        void onAnswerGiven(boolean isCorrect, int currentTotalCorrect, int currentTotalWrong);
    }

    public Task_PracticeAdapter(Activity activity, List<Task_QueConstructor> questionsList, String language,
                                int[] images, OnPracticeScoreListener listener) {
        this.activity = activity;
        this.str_language = (language != null) ? language : "english";
        this.images = images;
        this.listener = listener;

        if (questionsList != null) {
            this.questions.addAll(questionsList);
        }

        Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(activity);
        boolean net = Task_NetworkUtils.isNetworkAvailable(activity);
        this.isAdEnabled = net && rc.isPracticeNativeAdEnabled();
        Task_PreferenceClass pref = new Task_PreferenceClass(activity);
        int baseInterval = pref.getAdsStatus("NativeAdIntervalCount");
        this.adInterval = (baseInterval > 0) ? baseInterval : 4;

        int total = this.questions.size();
        boolean loaderEnabled = Task_RemoteConfigManager.isNativeAdLoaderEnabled(activity);
        if (!isAdEnabled || adInterval <= 0 || total <= adInterval || !loaderEnabled) {
            this.unlockedQuestionsCount = total;
        } else {
            this.unlockedQuestionsCount = Math.min(adInterval + 1, total);
        }
    }

    private int getCurrentLockedAdPosition() {
        if (questions == null || questions.isEmpty() || adInterval <= 0) return -1;
        int currentQuestions = Math.min(unlockedQuestionsCount, questions.size());
        int total = currentQuestions + (currentQuestions / adInterval);
        for (int pos = adInterval; pos < total; pos += (adInterval + 1)) {
            if (!unlockedAdPositions.contains(pos)) {
                return pos;
            }
        }
        return -1;
    }

    private void triggerLoaderCountdown(int adPos) {
        if (unlockedAdPositions.contains(adPos) || pendingLoaderPositions.contains(adPos)) {
            return;
        }
        pendingLoaderPositions.add(adPos);

        long spinMs = Task_RemoteConfigManager.getNativeAdLoaderDurationMs(activity);
        timeoutHandler.postDelayed(() -> {
            pendingLoaderPositions.remove(adPos);
            unlockNextBatch(adPos);
        }, Math.max(50, spinMs));
    }

    private synchronized void unlockNextBatch(int adPos) {
        if (unlockedAdPositions.contains(adPos)) return;
        unlockedAdPositions.add(adPos);
        pendingLoaderPositions.remove(adPos);

        int total = this.questions.size();
        if (unlockedQuestionsCount < total) {
            unlockedQuestionsCount = Math.min(unlockedQuestionsCount + adInterval, total);
            if (activity != null && !activity.isFinishing()) {
                activity.runOnUiThread(this::notifyDataSetChanged);
            }
        }
    }

    public void setQuestions(List<Task_QueConstructor> newQuestions) {
        this.questions.clear();
        if (newQuestions != null) {
            this.questions.addAll(newQuestions);
        }
        int total = this.questions.size();
        boolean loaderEnabled = Task_RemoteConfigManager.isNativeAdLoaderEnabled(activity);
        if (!isAdEnabled || adInterval <= 0 || total <= adInterval || !loaderEnabled) {
            this.unlockedQuestionsCount = total;
        } else {
            this.unlockedQuestionsCount = Math.min(adInterval + 1, total);
        }
        unlockedAdPositions.clear();
        notifyDataSetChanged();
    }

    private boolean isLoaderPosition(int position) {
        if (!Task_RemoteConfigManager.isNativeAdLoaderEnabled(activity)) {
            return false;
        }
        if (questions == null || questions.isEmpty()) return false;
        if (unlockedQuestionsCount >= questions.size()) return false;
        return position == getItemCount() - 1;
    }

    private boolean isAdPosition(int position) {
        if (!isAdEnabled || adInterval <= 0) return false;
        return (position + 1) % (adInterval + 1) == 0;
    }

    private int getQuestionIndexForPosition(int position) {
        if (!isAdEnabled || adInterval <= 0) return position;
        int adsBefore = (position + 1) / (adInterval + 1);
        return position - adsBefore;
    }

    @Override
    public int getItemCount() {
        if (questions.isEmpty()) return 0;
        if (!isAdEnabled || adInterval <= 0) return questions.size();

        int currentQuestions = Math.min(unlockedQuestionsCount, questions.size());
        int totalAds = currentQuestions / adInterval;
        int total = currentQuestions + totalAds;

        boolean loaderEnabled = Task_RemoteConfigManager.isNativeAdLoaderEnabled(activity);
        if (loaderEnabled) {
            for (int pos = adInterval; pos < total; pos += (adInterval + 1)) {
                if (!unlockedAdPositions.contains(pos)) {
                    int clamped = Math.min(pos + 2, total);
                    if (currentQuestions < questions.size()) {
                        return clamped + 1;
                    }
                    return clamped;
                }
            }
        }
        return total;
    }

    @Override
    public int getItemViewType(int position) {
        if (isLoaderPosition(position)) {
            return VIEW_TYPE_LOADER;
        }
        return isAdPosition(position) ? VIEW_TYPE_AD : VIEW_TYPE_QUESTION;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_LOADER) {
            View view = inflater.inflate(R.layout.task_item_footer_loader, parent, false);
            return new LoaderViewHolder(view);
        } else if (viewType == VIEW_TYPE_AD) {
            View adView = inflater.inflate(R.layout.task_item_native_ad_row, parent, false);
            return new AdViewHolder(adView);
        } else {
            View qView = inflater.inflate(R.layout.task_item_practice_question, parent, false);
            return new QuestionViewHolder(qView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof LoaderViewHolder) {
            LoaderViewHolder loaderHolder = (LoaderViewHolder) holder;
            if (loaderHolder.tvLoadingText != null) {
                loaderHolder.tvLoadingText.setText(Task_LoaderLanguageHelper.getQuestionsLoadingText(activity, str_language));
            }
            int lockedAdPos = getCurrentLockedAdPosition();
            if (lockedAdPos != -1) {
                triggerLoaderCountdown(lockedAdPos);
            }
            return;
        }
        if (holder instanceof AdViewHolder) {
            AdViewHolder adHolder = (AdViewHolder) holder;
            if (adHolder.layoutNextLoader != null) adHolder.layoutNextLoader.setVisibility(View.GONE);
            final int adPosition = position;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                Task_NativeAdUtil.loadNativeAdForPosition(adHolder.nativeAdContainer, activity, adPosition, Task_NativeAdUtil.LayoutType.MEDIUM, null);
            }
                } else if (holder instanceof QuestionViewHolder) {
            int qIndex = getQuestionIndexForPosition(position);
            if (qIndex >= 0 && qIndex < questions.size()) {
                ((QuestionViewHolder) holder).bind(questions.get(qIndex), qIndex + 1);
            }
        }
    }

    public class QuestionViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestionNumber, tvQuestionTag, tvQuestion;
        ImageView ivStatusIcon, ivQuestionImage;
        CardView cvImageWrapper;

        LinearLayout llOption1, llOption2, llOption3;
        TextView tvOptionBadge1, tvOptionBadge2, tvOptionBadge3;
        TextView tvOption1, tvOption2, tvOption3;
        ImageView ivOptionIcon1, ivOptionIcon2, ivOptionIcon3;

        LinearLayout llFeedback;
        TextView tvFeedbackText;

        public QuestionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestionNumber = itemView.findViewById(R.id.tvQuestionNumber);
            tvQuestionTag = itemView.findViewById(R.id.tvQuestionTag);
            tvQuestion = itemView.findViewById(R.id.tvQuestion);
            ivStatusIcon = itemView.findViewById(R.id.ivStatusIcon);
            cvImageWrapper = itemView.findViewById(R.id.cvImageWrapper);
            ivQuestionImage = itemView.findViewById(R.id.ivQuestionImage);

            llOption1 = itemView.findViewById(R.id.llOption1);
            llOption2 = itemView.findViewById(R.id.llOption2);
            llOption3 = itemView.findViewById(R.id.llOption3);

            tvOptionBadge1 = itemView.findViewById(R.id.tvOptionBadge1);
            tvOptionBadge2 = itemView.findViewById(R.id.tvOptionBadge2);
            tvOptionBadge3 = itemView.findViewById(R.id.tvOptionBadge3);

            tvOption1 = itemView.findViewById(R.id.tvOption1);
            tvOption2 = itemView.findViewById(R.id.tvOption2);
            tvOption3 = itemView.findViewById(R.id.tvOption3);

            ivOptionIcon1 = itemView.findViewById(R.id.ivOptionIcon1);
            ivOptionIcon2 = itemView.findViewById(R.id.ivOptionIcon2);
            ivOptionIcon3 = itemView.findViewById(R.id.ivOptionIcon3);

            llFeedback = itemView.findViewById(R.id.llFeedback);
            tvFeedbackText = itemView.findViewById(R.id.tvFeedbackText);
        }

        public void bind(Task_QueConstructor q, int displayNum) {
            tvQuestionNumber.setText("# " + displayNum);
            tvQuestion.setText(q.getQuestion());

            boolean isSign = "photo".equalsIgnoreCase(q.getPhoto());
            if (isSign) {
                tvQuestionTag.setText(getLocalizedSignTag());
                tvQuestionTag.setBackgroundColor(Color.parseColor("#FEF3C7"));
                tvQuestionTag.setTextColor(Color.parseColor("#D97706"));

                int qId = q.getId();
                int resId = 0;
                if (images != null && qId >= 0 && qId < images.length) {
                    resId = images[qId];
                }
                if (resId > 1000) {
                    cvImageWrapper.setVisibility(View.VISIBLE);
                    ivQuestionImage.setImageResource(resId);
                } else {
                    cvImageWrapper.setVisibility(View.GONE);
                }
            } else {
                tvQuestionTag.setText(getLocalizedRuleTag());
                tvQuestionTag.setBackgroundColor(Color.parseColor("#F1F5F9"));
                tvQuestionTag.setTextColor(Color.parseColor("#475569"));
                cvImageWrapper.setVisibility(View.GONE);
            }

            tvOption1.setText(q.getOption1());
            tvOption2.setText(q.getOption2());
            tvOption3.setText(q.getOption3());

            // Reset styles
            resetOptionStyle(llOption1, tvOptionBadge1, tvOption1, ivOptionIcon1, "A");
            resetOptionStyle(llOption2, tvOptionBadge2, tvOption2, ivOptionIcon2, "B");
            resetOptionStyle(llOption3, tvOptionBadge3, tvOption3, ivOptionIcon3, "C");
            llFeedback.setVisibility(View.GONE);
            ivStatusIcon.setVisibility(View.GONE);

            // Check if already answered
            Integer previousAnswer = answeredMap.get(q.getId());
            if (previousAnswer != null) {
                applyAnswerVisuals(q, previousAnswer, false);
            } else {
                llOption1.setOnClickListener(v -> handleOptionClick(q, 1));
                llOption2.setOnClickListener(v -> handleOptionClick(q, 2));
                llOption3.setOnClickListener(v -> handleOptionClick(q, 3));
            }
        }

        private void handleOptionClick(Task_QueConstructor q, int selectedOpt) {
            if (answeredMap.containsKey(q.getId())) return;
            answeredMap.put(q.getId(), selectedOpt);

            String selectedAnswer = (selectedOpt == 1) ? q.getOption1() : (selectedOpt == 2) ? q.getOption2() : q.getOption3();
            boolean isCorrect = q.getAnswer().trim().equals(selectedAnswer != null ? selectedAnswer.trim() : "");

            if (isCorrect) {
                Task_MistakesManager.removeMistake(activity, str_language, q.getId());
            } else {
                Task_MistakesManager.recordMistake(activity, str_language, q.getId(), selectedOpt);
            }

            if (listener != null) {
                listener.onAnswerGiven(isCorrect, 0, 0);
            }

            applyAnswerVisuals(q, selectedOpt, true);
        }

        private void applyAnswerVisuals(Task_QueConstructor q, int selectedOpt, boolean animate) {
            llOption1.setOnClickListener(null);
            llOption2.setOnClickListener(null);
            llOption3.setOnClickListener(null);

            int correctOpt = 1;
            if (q.getAnswer().trim().equals(q.getOption2().trim())) {
                correctOpt = 2;
            } else if (q.getAnswer().trim().equals(q.getOption3().trim())) {
                correctOpt = 3;
            }

            boolean isCorrect = (selectedOpt == correctOpt);

            // Highlight selected
            if (selectedOpt == 1) {
                setOptionState(llOption1, tvOptionBadge1, tvOption1, ivOptionIcon1, isCorrect);
            } else if (selectedOpt == 2) {
                setOptionState(llOption2, tvOptionBadge2, tvOption2, ivOptionIcon2, isCorrect);
            } else {
                setOptionState(llOption3, tvOptionBadge3, tvOption3, ivOptionIcon3, isCorrect);
            }

            // If selected was wrong, highlight the correct one in green
            if (!isCorrect) {
                if (correctOpt == 1) {
                    setOptionState(llOption1, tvOptionBadge1, tvOption1, ivOptionIcon1, true);
                } else if (correctOpt == 2) {
                    setOptionState(llOption2, tvOptionBadge2, tvOption2, ivOptionIcon2, true);
                } else {
                    setOptionState(llOption3, tvOptionBadge3, tvOption3, ivOptionIcon3, true);
                }
            }

            // Top status icon & bottom feedback banner
            ivStatusIcon.setVisibility(View.VISIBLE);
            llFeedback.setVisibility(View.VISIBLE);

            if (isCorrect) {
                ivStatusIcon.setImageResource(R.drawable.emojis_happy);
                llFeedback.setBackgroundResource(R.drawable.bg_practice_option_correct);
                tvFeedbackText.setTextColor(Color.parseColor("#15803D"));
                tvFeedbackText.setText(getLocalizedCorrectMsg());
            } else {
                ivStatusIcon.setImageResource(R.drawable.emojis_sad);
                llFeedback.setBackgroundResource(R.drawable.bg_practice_option_wrong);
                tvFeedbackText.setTextColor(Color.parseColor("#B91C1C"));
                String correctText = (correctOpt == 1) ? q.getOption1() : (correctOpt == 2) ? q.getOption2() : q.getOption3();
                tvFeedbackText.setText(getLocalizedWrongMsg(correctText));
            }

            if (animate) {
                Task_AnimationHelper.animatePop(ivStatusIcon);
                Task_AnimationHelper.animateSlideUpEntrance(llFeedback, 20f, 300, 50);
            }
        }

        private void resetOptionStyle(LinearLayout container, TextView badge, TextView text, ImageView icon, String letter) {
            container.setBackgroundResource(R.drawable.bg_practice_option_default);
            badge.setText(letter);
            badge.setTextColor(Color.parseColor("#475569"));
            text.setTextColor(Color.parseColor("#1E293B"));
            icon.setVisibility(View.GONE);
        }

        private void setOptionState(LinearLayout container, TextView badge, TextView text, ImageView icon, boolean correct) {
            if (correct) {
                container.setBackgroundResource(R.drawable.bg_practice_option_correct);
                badge.setTextColor(Color.parseColor("#15803D"));
                text.setTextColor(Color.parseColor("#14532D"));
                icon.setVisibility(View.VISIBLE);
                icon.setImageResource(android.R.drawable.checkbox_on_background);
            } else {
                container.setBackgroundResource(R.drawable.bg_practice_option_wrong);
                badge.setTextColor(Color.parseColor("#B91C1C"));
                text.setTextColor(Color.parseColor("#7F1D1D"));
                icon.setVisibility(View.VISIBLE);
                icon.setImageResource(android.R.drawable.ic_delete);
            }
        }

        private String getLocalizedSignTag() {
            if ("gujarati".equalsIgnoreCase(str_language)) return "ટ્રાફિક સંકેત";
            if ("hindi".equalsIgnoreCase(str_language)) return "सड़क संकेत";
            if ("marathi".equalsIgnoreCase(str_language)) return "वाहतूक चिन्ह";
            if ("kannada".equalsIgnoreCase(str_language)) return "ಸಂಚಾರ ಚಿಹ್ನೆ";
            if ("telugu".equalsIgnoreCase(str_language)) return "ట్రాఫిక్ చిహ్నం";
            if ("tamil".equalsIgnoreCase(str_language)) return "போக்குவரத்து சின்னம்";
            return "Traffic Sign";
        }

        private String getLocalizedRuleTag() {
            if ("gujarati".equalsIgnoreCase(str_language)) return "ટ્રાફિક નિયમ";
            if ("hindi".equalsIgnoreCase(str_language)) return "यातायात नियम";
            if ("marathi".equalsIgnoreCase(str_language)) return "रहदारी नियम";
            if ("kannada".equalsIgnoreCase(str_language)) return "ಸಂಚಾರ ನಿಯಮ";
            if ("telugu".equalsIgnoreCase(str_language)) return "ట్రాఫిక్ నియమం";
            if ("tamil".equalsIgnoreCase(str_language)) return "விதிகள்";
            return "Traffic Rule";
        }

        private String getLocalizedCorrectMsg() {
            if ("gujarati".equalsIgnoreCase(str_language)) return "✓ એકદમ સાચો જવાબ! ખૂબ સરસ.";
            if ("hindi".equalsIgnoreCase(str_language)) return "✓ बिल्कुल सही उत्तर! बहुत बढ़िया।";
            if ("marathi".equalsIgnoreCase(str_language)) return "✓ अगदी बरोबर उत्तर! खूप छान.";
            if ("kannada".equalsIgnoreCase(str_language)) return "✓ ಅತ್ಯುತ್ತಮ, ಸರಿಯಾದ ಉತ್ತರ!";
            if ("telugu".equalsIgnoreCase(str_language)) return "✓ సరైన సమాధానం! చాలా బాగుంది.";
            if ("tamil".equalsIgnoreCase(str_language)) return "✓ சரியான விடை! வாழ்த்துகள்.";
            return "✓ Correct Answer! Well done.";
        }

        private String getLocalizedWrongMsg(String correct) {
            if ("gujarati".equalsIgnoreCase(str_language)) return "✗ ખોટો જવાબ! સાચો જવાબ: " + correct;
            if ("hindi".equalsIgnoreCase(str_language)) return "✗ गलत उत्तर! सही उत्तर है: " + correct;
            if ("marathi".equalsIgnoreCase(str_language)) return "✗ चुकीचे उत्तर! अचूक उत्तर: " + correct;
            if ("kannada".equalsIgnoreCase(str_language)) return "✗ ತಪ್ಪು ಉತ್ತರ! ಸರಿಯಾದ ಉತ್ತರ: " + correct;
            if ("telugu".equalsIgnoreCase(str_language)) return "✗ తప్పు సమాధానం! సరైన సమాధానం: " + correct;
            if ("tamil".equalsIgnoreCase(str_language)) return "✗ தவறான விடை! சரியான விடை: " + correct;
            return "✗ Wrong Answer! Correct Answer: " + correct;
        }
    }

    public static class LoaderViewHolder extends RecyclerView.ViewHolder {
        public TextView tvLoadingText;

        public LoaderViewHolder(@NonNull View itemView) {
            super(itemView);
            this.tvLoadingText = itemView.findViewById(R.id.tv_footer_loading_text);
        }
    }

    public static class AdViewHolder extends RecyclerView.ViewHolder {
        RelativeLayout nativeAdContainer;
        LinearLayout layoutNextLoader;
        TextView tvLoadingText;

        public AdViewHolder(@NonNull View itemView) {
            super(itemView);
            nativeAdContainer = itemView.findViewById(R.id.native_ad_container);
            layoutNextLoader = itemView.findViewById(R.id.layout_next_loader);
            tvLoadingText = itemView.findViewById(R.id.tv_loading_text);
        }
    }
}
