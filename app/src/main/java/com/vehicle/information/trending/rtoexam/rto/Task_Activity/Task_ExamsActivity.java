package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.card.MaterialCardView;
import com.vehicle.information.trending.rtoexam.rto.BuildConfig;
import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RewardVideoManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_ExamDailyLimitManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import android.widget.Toast;

public class Task_ExamsActivity extends AllBaseActivity {

    private Button btnStart;
    private String str_language;
    private TextView tv_header;
    private TextView tv_instructions;
    private TextView tv_title_bar, tv_pattern_sub;
    private TextView tv_stat_q_lbl, tv_stat_t_lbl, tv_stat_p_lbl;
    private TextView tv_point_1, tv_point_2, tv_point_3;

    // Daily Free Exam Status Views
    private MaterialCardView cardDailyExamStatus;
    private TextView tvDailyIcon;
    private TextView tvDailyStatusTitle;
    private TextView tvDailyStatusSub;

    // Compact UI Containers & Animation Views
    private View scrollExamInstructions;
    private View llExamLoader;
    private RelativeLayout nativeAdContainer;

    private LottieAnimationView lottieExamAnim;
    private TextView tvProgressPercent;
    private ProgressBar progressBarExam;
    private TextView tvLoaderTitle;
    private TextView tvExamStatus, tvExamSubstatus;
    private TextView pillStepQuestions, pillStepTimer, pillStepReady;
    private View viewOnlineDot;

    private ValueAnimator examProgressAnim;
    private ObjectAnimator onlineDotAnim;
    private boolean isExamStarted = false;
    private boolean isNavigatingAway = false;
    private int lastPhase = -1;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setStatusBarColor(Color.parseColor("#1E40AF"));
        setContentView(R.layout.task_activity_exam);

        initViews();
        setupLanguageContent();
        setupLoaderLanguageStrings();
        loadNativeAd();

        // Preload Interstitial and Native ads immediately so they are hot & ready



        ((ImageView) findViewById(R.id.iv_back)).setOnClickListener(view -> onBackPressed());

        if (BuildConfig.DEBUG && this.cardDailyExamStatus != null) {
            this.cardDailyExamStatus.setOnLongClickListener(v -> {
                Task_ExamDailyLimitManager.resetDailyLimitForTesting(Task_ExamsActivity.this);
                Toast.makeText(Task_ExamsActivity.this, "🛠️ [Debug] Daily free limit reset! 1 Free exam now available.", Toast.LENGTH_SHORT).show();
                updateDailyExamUI();
                return true;
            });
        }

        this.btnStart.setOnClickListener(view -> {
            Task_AnalyticsManager.getInstance(this).trackExamCategorySelected("RTO Mock Test", str_language);
            if (Task_ExamDailyLimitManager.canTakeFreeExam(this)) {
                Task_ExamDailyLimitManager.recordFreeExamUsed(this);
                startExamPreparationFlow();
            } else {
                Task_ExamDailyLimitManager.showRewardAdDialog(this, str_language, this::startExamPreparationFlow);
            }
        });

        updateDailyExamUI();
    }

    private void initViews() {
        this.tv_title_bar = findViewById(R.id.tv_title_bar);
        this.tv_header = findViewById(R.id.tv_header);
        this.tv_pattern_sub = findViewById(R.id.tv_pattern_sub);
        this.tv_instructions = findViewById(R.id.tv_instructions);
        this.tv_stat_q_lbl = findViewById(R.id.tv_stat_q_lbl);
        this.tv_stat_t_lbl = findViewById(R.id.tv_stat_t_lbl);
        this.tv_stat_p_lbl = findViewById(R.id.tv_stat_p_lbl);
        this.tv_point_1 = findViewById(R.id.tv_point_1);
        this.tv_point_2 = findViewById(R.id.tv_point_2);
        this.tv_point_3 = findViewById(R.id.tv_point_3);
        this.btnStart = findViewById(R.id.btnStart);

        this.cardDailyExamStatus = findViewById(R.id.card_daily_exam_status);
        this.tvDailyIcon = findViewById(R.id.tv_daily_icon);
        this.tvDailyStatusTitle = findViewById(R.id.tv_daily_status_title);
        this.tvDailyStatusSub = findViewById(R.id.tv_daily_status_sub);

        this.scrollExamInstructions = findViewById(R.id.scroll_exam_instructions);
        this.llExamLoader = findViewById(R.id.ll_exam_loader);
        this.nativeAdContainer = findViewById(R.id.native_ad_container);

        this.lottieExamAnim = findViewById(R.id.lottie_exam_anim);
        this.tvProgressPercent = findViewById(R.id.tv_progress_percent);
        this.progressBarExam = findViewById(R.id.progress_bar_exam);
        this.tvLoaderTitle = findViewById(R.id.tv_loader_title);
        this.tvExamStatus = findViewById(R.id.tv_exam_status);
        this.tvExamSubstatus = findViewById(R.id.tv_exam_substatus);
        this.pillStepQuestions = findViewById(R.id.pill_step_questions);
        this.pillStepTimer = findViewById(R.id.pill_step_timer);
        this.pillStepReady = findViewById(R.id.pill_step_ready);
        this.viewOnlineDot = findViewById(R.id.view_online_dot);
    }

    private void loadNativeAd() {
        if (nativeAdContainer != null && Task_NetworkUtils.isNetworkAvailable(this)) {
            Task_PreferenceClass taskPreferenceClass = new Task_PreferenceClass(this);
            if (taskPreferenceClass.getInt("NativeAdShow", 1) == 1) {
                Task_NativeAdUtil.loadNativeAd(nativeAdContainer, this);
            } else {
                nativeAdContainer.setVisibility(View.GONE);
            }
        }
    }

    private void setupLanguageContent() {
        String stringExtra = getIntent().getStringExtra("language");
        if (stringExtra == null) stringExtra = "english";
        this.str_language = stringExtra;

        if (stringExtra.equalsIgnoreCase("gujarati")) {
            this.tv_title_bar.setText("RTO પરીક્ષા");
            this.btnStart.setText("પ્રારંભ પરીક્ષા");
            this.tv_header.setText("પરીક્ષા માર્ગદર્શિકા");
            this.tv_pattern_sub.setText("ડ્રાઇવિંગ લાયસન્સ ટેસ્ટ પેટર્ન");
            this.tv_stat_q_lbl.setText("પ્રશ્નો");
            this.tv_stat_t_lbl.setText("પ્રતિ પ્રશ્ન");
            this.tv_stat_p_lbl.setText("પાસ ગુણ");
            this.tv_point_1.setText("ટ્રાફિક અને ટ્રાફિક સંકેતોના નિયમો જેવા વિષયોમાંથી ટેસ્ટમાં પ્રશ્નો પૂછવામાં આવશે.");
            this.tv_point_2.setText("પરીક્ષામાં કુલ 15 પ્રશ્નો પૂછવામાં આવશે. પાસ થવા માટે ઓછામાં ઓછા 9 પ્રશ્નોના સાચા જવાબ આપવા જરૂરી છે.");
            this.tv_point_3.setText("દરેક પ્રશ્નનો જવાબ આપવા માટે 30 સેકન્ડનો સમય મળશે.");
        } else if (stringExtra.equalsIgnoreCase("hindi")) {
            this.tv_title_bar.setText("RTO परीक्षा");
            this.btnStart.setText("परीक्षा प्रारंभ करें");
            this.tv_header.setText("परीक्षा निर्देश");
            this.tv_pattern_sub.setText("ड्राइविंग लाइसेंस टेस्ट पैटर्न");
            this.tv_stat_q_lbl.setText("प्रश्न");
            this.tv_stat_t_lbl.setText("प्रति प्रश्न");
            this.tv_stat_p_lbl.setText("उत्तीर्ण अंक");
            this.tv_point_1.setText("यातायात नियमों और सड़क संकेतों से संबंधित महत्वपूर्ण प्रश्न परीक्षा में पूछे जाएंगे।");
            this.tv_point_2.setText("परीक्षा में कुल 15 प्रश्न पूछे जाएंगे। परीक्षा पास करने के लिए कम से कम 9 प्रश्नों के सही उत्तर आवश्यक हैं।");
            this.tv_point_3.setText("प्रत्येक प्रश्न का उत्तर देने के लिए 30 सेकंड का समय दिया जाएगा।");
        } else {
            this.tv_title_bar.setText("RTO Exam");
            this.btnStart.setText("START EXAM");
            this.tv_header.setText("Exam Instructions");
            this.tv_pattern_sub.setText("Driving License Test Pattern");
            this.tv_stat_q_lbl.setText("Questions");
            this.tv_stat_t_lbl.setText("Per Que");
            this.tv_stat_p_lbl.setText("Pass Marks");
            this.tv_point_1.setText("Questions related to traffic rules, regulations and road signages will be included in the test.");
            this.tv_point_2.setText("15 multiple choice questions will be asked randomly. You must answer at least 9 questions correctly to pass.");
            this.tv_point_3.setText("You are allowed 30 seconds to answer each question.");
        }
    }

    private void setupLoaderLanguageStrings() {
        if ("gujarati".equalsIgnoreCase(str_language)) {
            if (tvLoaderTitle != null) tvLoaderTitle.setText("📋 RTO પરીક્ષા સિસ્ટમ પ્રારંભ");
            if (pillStepQuestions != null) pillStepQuestions.setText("● 15 પ્રશ્નો");
            if (pillStepTimer != null) pillStepTimer.setText("● 30s ટાઈમર");
            if (pillStepReady != null) pillStepReady.setText("● તૈયાર! 🎉");
        } else if ("hindi".equalsIgnoreCase(str_language)) {
            if (tvLoaderTitle != null) tvLoaderTitle.setText("📋 RTO परीक्षा प्रणाली प्रारंभ");
            if (pillStepQuestions != null) pillStepQuestions.setText("● 15 प्रश्न");
            if (pillStepTimer != null) pillStepTimer.setText("● 30s टाइमर");
            if (pillStepReady != null) pillStepReady.setText("● तैयार! 🎉");
        } else {
            if (tvLoaderTitle != null) tvLoaderTitle.setText("📋 RTO EXAM SYSTEM INITIALIZING");
            if (pillStepQuestions != null) pillStepQuestions.setText("● 15 Questions");
            if (pillStepTimer != null) pillStepTimer.setText("● 30s Timer");
            if (pillStepReady != null) pillStepReady.setText("● Ready! 🎉");
        }
        updateLoaderStatusByPhase(0);
    }

    /**
     * Starts the 4.5-second proper exam preparation animation.
     * During these 4-5 seconds:
     * - Ads (Interstitial & Native) are given generous time to download and cache in background.
     * - Live Lottie animation and custom gradient progress bar animate in lockstep.
     * - Real-time milestone pills light up.
     * - Bottom Native Ad is kept visible for maximum impression viewability.
     */
    private void startExamPreparationFlow() {
        if (isExamStarted) return;
        isExamStarted = true;

        // Transition UI: Hide instructions, show exam loader with smooth fade
        if (scrollExamInstructions != null) {
            scrollExamInstructions.animate().alpha(0f).setDuration(200).withEndAction(() -> {
                scrollExamInstructions.setVisibility(View.GONE);
                if (llExamLoader != null) {
                    llExamLoader.setAlpha(0f);
                    llExamLoader.setVisibility(View.VISIBLE);
                    llExamLoader.animate().alpha(1f).setDuration(250).start();
                }
            }).start();
        } else if (llExamLoader != null) {
            llExamLoader.setVisibility(View.VISIBLE);
        }

        // Start pulsing online dot
        startOnlineDotAnimation();

        // Aggressively preload ads in background during the 4.5 seconds
        MyApplication.getInstance().loadInterstitialAd();



        // 4500ms duration (4.5 seconds) gives ample time for ads to load
        examProgressAnim = ValueAnimator.ofFloat(0f, 1f);
        examProgressAnim.setDuration(4500);
        examProgressAnim.setInterpolator(new LinearInterpolator());

        examProgressAnim.addUpdateListener(animation -> {
            if (isFinishing() || isDestroyed()) return;
            float frac = (float) animation.getAnimatedValue();
            int progress = Math.min(100, Math.round(frac * 100));

            if (tvProgressPercent != null) {
                tvProgressPercent.setText(progress + "%");
            }
            if (progressBarExam != null) {
                progressBarExam.setProgress(progress);
            }

            // Milestone updating
            if (progress >= 25 && pillStepQuestions != null) {
                pillStepQuestions.setBackgroundResource(R.drawable.bg_milestone_active);
                pillStepQuestions.setTextColor(Color.parseColor("#1E40AF"));
            }
            if (progress >= 55 && pillStepTimer != null) {
                pillStepTimer.setBackgroundResource(R.drawable.bg_milestone_active);
                pillStepTimer.setTextColor(Color.parseColor("#0284C7"));
            }
            if (progress >= 90 && pillStepReady != null) {
                pillStepReady.setBackgroundResource(R.drawable.bg_milestone_active);
                pillStepReady.setTextColor(Color.parseColor("#16A34A"));
            }

            // Update status by phase
            int currentPhase;
            if (progress < 25) {
                currentPhase = 0;
            } else if (progress < 55) {
                currentPhase = 1;
            } else if (progress < 85) {
                currentPhase = 2;
            } else {
                currentPhase = 3;
            }

            if (currentPhase != lastPhase) {
                lastPhase = currentPhase;
                updateLoaderStatusByPhase(currentPhase);
            }
        });

        examProgressAnim.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (isFinishing() || isDestroyed() || isNavigatingAway) return;
                finishExamLoaderAndLaunchQuiz();
            }
        });

        examProgressAnim.start();
    }

    private void updateLoaderStatusByPhase(int phase) {
        String status, substatus;
        int dotColor;
        if ("gujarati".equalsIgnoreCase(str_language)) {
            switch (phase) {
                case 0:
                    status = "પ્રશ્નપત્ર તૈયાર થઈ રહ્યું છે...";
                    substatus = "RTO ડેટાબેઝમાંથી 15 પ્રશ્નો પસંદ થઈ રહ્યા છે...";
                    dotColor = Color.parseColor("#F59E0B");
                    break;
                case 1:
                    status = "ટ્રાફિક સંકેતો અને નિયમો લોડ થઈ રહ્યા છે...";
                    substatus = "માર્ગ સલામતી ચિહ્નો અને પ્રતીકો ચકાસાઈ રહ્યા છે...";
                    dotColor = Color.parseColor("#EF4444");
                    break;
                case 2:
                    status = "30 સેકન્ડ ટેસ્ટ ટાઈમર સેટ થઈ રહ્યું છે...";
                    substatus = "પાસ થવા માટે 15 માંથી 9 (60%) સાચા જવાબ જરૂરી છે...";
                    dotColor = Color.parseColor("#0EA5E9");
                    break;
                default:
                    status = "પરીક્ષા આપવા માટે તૈયાર! 🎉";
                    substatus = "શુભેચ્છાઓ! ટેસ્ટ સ્ક્રીન શરૂ થઈ રહી છે... 🚀";
                    dotColor = Color.parseColor("#10B981");
                    break;
            }
        } else if ("hindi".equalsIgnoreCase(str_language)) {
            switch (phase) {
                case 0:
                    status = "प्रश्न पत्र तैयार किया जा रहा है...";
                    substatus = "RTO डेटाबेस से 15 प्रश्न चुने जा रहे हैं...";
                    dotColor = Color.parseColor("#F59E0B");
                    break;
                case 1:
                    status = "सड़क संकेत और नियम लोड हो रहे हैं...";
                    substatus = "यातायात सुरक्षा नियमों का सत्यापन हो रहा है...";
                    dotColor = Color.parseColor("#EF4444");
                    break;
                case 2:
                    status = "30 सेकंड का टाइमर सेट हो रहा है...";
                    substatus = "पास होने के लिए 15 में से 9 (60%) सही उत्तर आवश्यक हैं...";
                    dotColor = Color.parseColor("#0EA5E9");
                    break;
                default:
                    status = "परीक्षा शुरू होने के लिए तैयार! 🎉";
                    substatus = "शुभकामनाएं! टेस्ट स्क्रीन खुल रही है... 🚀";
                    dotColor = Color.parseColor("#10B981");
                    break;
            }
        } else {
            switch (phase) {
                case 0:
                    status = "Generating Question Paper...";
                    substatus = "Selecting 15 questions from official RTO bank...";
                    dotColor = Color.parseColor("#F59E0B");
                    break;
                case 1:
                    status = "Loading Traffic Signs & Signals...";
                    substatus = "Syncing mandatory & cautionary road symbols...";
                    dotColor = Color.parseColor("#EF4444");
                    break;
                case 2:
                    status = "Configuring 30-Sec Test Timer...";
                    substatus = "Passing criteria locked at 9/15 (60%)...";
                    dotColor = Color.parseColor("#0EA5E9");
                    break;
                default:
                    status = "Exam Ready to Launch! 🎉";
                    substatus = "All set! Fasten your seatbelt & good luck! 🚀";
                    dotColor = Color.parseColor("#10B981");
                    break;
            }
        }

        if (viewOnlineDot != null) {
            viewOnlineDot.setBackgroundTintList(ColorStateList.valueOf(dotColor));
        }
        if (tvExamStatus != null) {
            tvExamStatus.setText(status);
        }
        if (tvExamSubstatus != null) {
            tvExamSubstatus.setText(substatus);
        }
    }

    private void startOnlineDotAnimation() {
        if (viewOnlineDot == null) return;
        if (onlineDotAnim != null) onlineDotAnim.cancel();
        onlineDotAnim = ObjectAnimator.ofFloat(viewOnlineDot, "alpha", 1f, 0.25f, 1f);
        onlineDotAnim.setDuration(700);
        onlineDotAnim.setRepeatCount(ValueAnimator.INFINITE);
        onlineDotAnim.setRepeatMode(ValueAnimator.RESTART);
        onlineDotAnim.start();
    }

    private void finishExamLoaderAndLaunchQuiz() {
        if (isNavigatingAway) return;
        isNavigatingAway = true;

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;

            Task_PreferenceClass pref = new Task_PreferenceClass(Task_ExamsActivity.this);
            if (pref.getInt("ForceExamStartAd", 0) == 1) {
                // Interstitial Ad was given 4.5 seconds to load and is guaranteed ready!
                MyApplication.forceShowInterstitialAd(Task_ExamsActivity.this, this::navigateToQuiz);
            } else {
                navigateToQuiz();
            }
        }, 200);
    }

    private void navigateToQuiz() {
        if (isFinishing() || isDestroyed()) return;
        Task_AnalyticsManager.getInstance(this).trackQuizStarted(15, str_language);
        Intent intent = new Intent(Task_ExamsActivity.this, Task_QuizActivity.class);
        intent.putExtra("language", "" + str_language);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (isExamStarted) {
            // Cancel loader and return to instructions
            if (examProgressAnim != null) examProgressAnim.cancel();
            if (onlineDotAnim != null) onlineDotAnim.cancel();
            isExamStarted = false;
            if (llExamLoader != null) llExamLoader.setVisibility(View.GONE);
            if (scrollExamInstructions != null) {
                scrollExamInstructions.setVisibility(View.VISIBLE);
                scrollExamInstructions.setAlpha(1f);
            }
            return;
        }
        MyApplication.showInterstitialAd(this, this::finish);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDailyExamUI();
    }

    private void updateDailyExamUI() {
        if (cardDailyExamStatus == null) return;
        boolean isFreeAvailable = Task_ExamDailyLimitManager.canTakeFreeExam(this);

        if (isFreeAvailable) {
            cardDailyExamStatus.setCardBackgroundColor(Color.parseColor("#ECFDF5"));
            cardDailyExamStatus.setStrokeColor(Color.parseColor("#A7F3D0"));
            if (tvDailyIcon != null) tvDailyIcon.setText("🎁");

            if ("gujarati".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("દૈનિક મફત પરીક્ષા: ૧/૧ ઉપલબ્ધ");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("તમે દર ૨૪ કલાકમાં ૧ પરીક્ષા મફત આપી શકો છો.");
                if (btnStart != null) {
                    btnStart.setText("પ્રારંભ પરીક્ષા (મફત)");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                }
            } else if ("hindi".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("दैनिक मुफ्त परीक्षा: १/१ उपलब्ध");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("आप हर २४ घंटे में १ परीक्षा मुफ्त दे सकते हैं।");
                if (btnStart != null) {
                    btnStart.setText("परीक्षा प्रारंभ करें (मुफ्त)");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                }
            } else {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("Daily Free Exam: 1/1 Available");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("You can take 1 free exam every 24 hours.");
                if (btnStart != null) {
                    btnStart.setText("START FREE EXAM");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                }
            }
        } else {
            cardDailyExamStatus.setCardBackgroundColor(Color.parseColor("#FFFBEB"));
            cardDailyExamStatus.setStrokeColor(Color.parseColor("#FDE68A"));
            if (tvDailyIcon != null) tvDailyIcon.setText("⏳");

            String remaining = Task_ExamDailyLimitManager.getFormattedRemainingTime(this, str_language);

            if ("gujarati".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("દૈનિક મફત પરીક્ષા પૂર્ણ (૧/૧ વપરાયેલ)");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("આગળની મફત પરીક્ષા: " + remaining + " પછી • વિડિયો જોઈને શરૂ કરો");
                if (btnStart != null) {
                    btnStart.setText("વિડિઓ જાહેરાત જોઈને શરૂ કરો 🎬");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                }
            } else if ("hindi".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("दैनिक मुफ्त परीक्षा समाप्त (१/१ प्रयुक्त)");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("अगली मुफ्त परीक्षा: " + remaining + " बाद • वीडियो देखकर शुरू करें");
                if (btnStart != null) {
                    btnStart.setText("वीडियो विज्ञापन देखकर शुरू करें 🎬");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                }
            } else {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("Daily Free Exam Used (1/1 Used)");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("Next free in: " + remaining + " • Watch short video ad to play now");
                if (btnStart != null) {
                    btnStart.setText("WATCH AD TO START EXAM 🎬");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                }
            }
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (examProgressAnim != null) {
            examProgressAnim.cancel();
            examProgressAnim.removeAllUpdateListeners();
        }
        if (onlineDotAnim != null) {
            onlineDotAnim.cancel();
        }
    }
}
