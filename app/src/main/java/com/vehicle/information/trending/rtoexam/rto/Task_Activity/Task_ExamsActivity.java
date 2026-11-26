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
import com.google.android.material.button.MaterialButton;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_MistakesManager;
import com.vehicle.information.trending.rtoexam.rto.BuildConfig;
import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;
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
                Toast.makeText(Task_ExamsActivity.this, "🛠️ [Debug] Daily free limit & 24h pass reset! Ready for testing.", Toast.LENGTH_SHORT).show();
                updateDailyExamUI();
                return true;
            });
        }

        this.btnStart.setOnClickListener(view -> {
            Task_AnalyticsManager.getInstance(this).trackExamCategorySelected("RTO Mock Test", str_language);
            com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc =
                    com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(this);
            boolean isLimitModuleEnabled = rc.isAdsGloballyEnabled() && rc.isRewardAdGloballyEnabled() && rc.isRewardModuleEnabled("mock_test_limit");

            if (!isLimitModuleEnabled) {
                startExamPreparationFlow(false);
            } else if (rc.isPass24hMode()) {
                if (Task_ExamDailyLimitManager.isExamPassActive(this)) {
                    startExamPreparationFlow(false);
                } else {
                    Task_ExamDailyLimitManager.showPassUnlockRewardAdDialog(this, str_language, () -> startExamPreparationFlow(true));
                }
            } else if (Task_ExamDailyLimitManager.canTakeFreeExam(this)) {
                Task_ExamDailyLimitManager.recordFreeExamUsed(this);
                startExamPreparationFlow(false);
            } else {
                Task_ExamDailyLimitManager.showRewardAdDialog(this, str_language, () -> startExamPreparationFlow(true));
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
        new Task_PreferenceClass(this).setDataType("user_selected_language", stringExtra.toLowerCase().trim());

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
        } else if (stringExtra.equalsIgnoreCase("marathi")) {
            this.tv_title_bar.setText("RTO परीक्षा सराव");
            this.btnStart.setText("परीक्षा सुरू करा");
            this.tv_header.setText("RTO ड्रायव्हिंग लायसन्स मॉक टेस्ट");
            this.tv_pattern_sub.setText("अधिकृत महाराष्ट्र RTO टेस्ट पॅटर्न");
            this.tv_stat_q_lbl.setText("प्रश्न");
            this.tv_stat_t_lbl.setText("प्रति प्रश्न");
            this.tv_stat_p_lbl.setText("उत्तीर्ण गुण");
            this.tv_point_1.setText("वाहतुकीचे नियम, रस्ते संकेत आणि मोटर वाहन कायद्याशी संबंधित प्रश्न विचारले जातील.");
            this.tv_point_2.setText("या परीक्षेत एकूण १५ प्रश्न विचारले जातील. उत्तीर्ण होण्यासाठी किमान ११ प्रश्नांची अचूक उत्तरे आवश्यक आहेत.");
            this.tv_point_3.setText("प्रत्येक प्रश्नाचे उत्तर देण्यासाठी ४८ सेकंदांचा वेळ दिला जाईल.");
        } else if (stringExtra.equalsIgnoreCase("kannada")) {
            this.tv_title_bar.setText("RTO ಪರೀಕ್ಷೆ");
            this.btnStart.setText("ಪರೀಕ್ಷೆ ಪ್ರಾರಂಭಿಸಿ");
            this.tv_header.setText("RTO ಚಾಲನಾ ಪರವಾನಗಿ ಪರೀಕ್ಷೆ");
            this.tv_pattern_sub.setText("ಕರ್ನಾಟಕ RTO ಪರೀಕ್ಷಾ ಮಾದರಿ");
            this.tv_stat_q_lbl.setText("ಪ್ರಶ್ನೆಗಳು");
            this.tv_stat_t_lbl.setText("ಪ್ರತಿ ಪ್ರಶ್ನೆಗೆ");
            this.tv_stat_p_lbl.setText("ತೇರ್ಗಡೆ ಅಂಕ");
            this.tv_point_1.setText("ಸಂಚಾರ ನಿಯಮಗಳು, ರಸ್ತೆ ಚಿಹ್ನೆಗಳು ಮತ್ತು ಮೋಟಾರು ವಾಹನ ಕಾಯ್ದೆಗೆ ಸಂಬಂಧಿಸಿದ ಪ್ರಶ್ನೆಗಳನ್ನು ಕೇಳಲಾಗುತ್ತದೆ.");
            this.tv_point_2.setText("ಒಟ್ಟು 15 ಪ್ರಶ್ನೆಗಳನ್ನು ಕೇಳಲಾಗುತ್ತದೆ. ತೇರ್ಗಡೆಯಾಗಲು ಕನಿಷ್ಠ 9 ಪ್ರಶ್ನೆಗಳಿಗೆ ಸರಿಯಾದ ಉತ್ತರ ನೀಡಬೇಕು.");
            this.tv_point_3.setText("ಪ್ರತಿ ಪ್ರಶ್ನೆಗೆ ಉತ್ತರಿಸಲು 30 ಸೆಕೆಂಡುಗಳ ಕಾಲಾವಕಾಶ ನೀಡಲಾಗುತ್ತದೆ.");
        } else if (stringExtra.equalsIgnoreCase("telugu")) {
            this.tv_title_bar.setText("RTO పరీక్ష");
            this.btnStart.setText("పరీక్ష ప్రారంభించండి");
            this.tv_header.setText("డ్రైవింగ్ లైసెన్స్ పరీక్ష మార్గదర్శకాలు");
            this.tv_pattern_sub.setText("ఆంధ్ర & తెలంగాణ RTO పరీక్షా విధానం");
            this.tv_stat_q_lbl.setText("ప్రశ్నలు");
            this.tv_stat_t_lbl.setText("ప్రతి ప్రశ్నకు");
            this.tv_stat_p_lbl.setText("పాస్ మార్కులు");
            this.tv_point_1.setText("ట్రాఫిక్ నిబంధనలు, రహదారి చిహ్నాలు మరియు నియంత్రణలకు సంబంధించిన ప్రశ్నలు ఉంటాయి.");
            this.tv_point_2.setText("మొత్తం 15 ప్రశ్నలు ఉంటాయి. పాస్ కావడానికి కనీసం 9 సరైన సమాధానాలు ఇవ్వాలి.");
            this.tv_point_3.setText("ప్రతి ప్రశ్నకు సమాధానం ఇవ్వడానికి 30 సెకన్ల సమయం ఇవ్వబడుతుంది.");
        } else if (stringExtra.equalsIgnoreCase("tamil")) {
            this.tv_title_bar.setText("RTO தேர்வு");
            this.btnStart.setText("தேர்வைத் தொடங்குங்கள்");
            this.tv_header.setText("ஓட்டுநர் உரிம மாதிரி தேர்வு");
            this.tv_pattern_sub.setText("தமிழ்நாடு RTO தேர்வு முறை");
            this.tv_stat_q_lbl.setText("கேள்விகள்");
            this.tv_stat_t_lbl.setText("ஒரு கேள்விக்கு");
            this.tv_stat_p_lbl.setText("தேர்ச்சி மதிப்பெண்");
            this.tv_point_1.setText("போக்குவரத்து விதிகள், சாலைக் குறியீடுகள் மற்றும் விதிமுறைகள் தொடர்பான கேள்விகள் கேட்கப்படும்.");
            this.tv_point_2.setText("மொத்தம் 15 கேள்விகள் கேட்கப்படும். தேர்ச்சி பெற குறைந்தது 9 சரியான பதில்கள் அளிக்க வேண்டும்.");
            this.tv_point_3.setText("ஒவ்வொரு கேள்விக்கும் பதிலளிக்க 30 வினாடிகள் அவகாசம் அளிக்கப்படும்.");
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
        } else if ("marathi".equalsIgnoreCase(str_language)) {
            if (tvLoaderTitle != null) tvLoaderTitle.setText("📋 RTO परीक्षा प्रणाली सुरू होत आहे");
            if (pillStepQuestions != null) pillStepQuestions.setText("● १५ प्रश्न");
            if (pillStepTimer != null) pillStepTimer.setText("● ४८s टायमर");
            if (pillStepReady != null) pillStepReady.setText("● सज्ज! 🎉");
        } else if ("kannada".equalsIgnoreCase(str_language)) {
            if (tvLoaderTitle != null) tvLoaderTitle.setText("📋 RTO ಪರೀಕ್ಷಾ ವ್ಯವಸ್ಥೆ ಪ್ರಾರಂಭವಾಗುತ್ತಿದೆ");
            if (pillStepQuestions != null) pillStepQuestions.setText("● 15 ಪ್ರಶ್ನೆಗಳು");
            if (pillStepTimer != null) pillStepTimer.setText("● 30s ಟೈಮರ್");
            if (pillStepReady != null) pillStepReady.setText("● ಸಿದ್ಧ! 🎉");
        } else if ("telugu".equalsIgnoreCase(str_language)) {
            if (tvLoaderTitle != null) tvLoaderTitle.setText("📋 RTO పరీక్షా వ్యవస్థ ప్రారంభమవుతోంది");
            if (pillStepQuestions != null) pillStepQuestions.setText("● 15 ప్రశ్నలు");
            if (pillStepTimer != null) pillStepTimer.setText("● 30s టైమర్");
            if (pillStepReady != null) pillStepReady.setText("● సిద్ధంగా ఉంది! 🎉");
        } else if ("tamil".equalsIgnoreCase(str_language)) {
            if (tvLoaderTitle != null) tvLoaderTitle.setText("📋 RTO தேர்வு அமைப்பு தொடங்குகிறது");
            if (pillStepQuestions != null) pillStepQuestions.setText("● 15 கேள்விகள்");
            if (pillStepTimer != null) pillStepTimer.setText("● 30s டைமர்");
            if (pillStepReady != null) pillStepReady.setText("● தயார்! 🎉");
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
    private boolean isUnlockedViaRewardAd = false;

    private void startExamPreparationFlow() {
        startExamPreparationFlow(false);
    }

    private void startExamPreparationFlow(boolean fromRewardAd) {
        if (isExamStarted) return;
        this.isUnlockedViaRewardAd = fromRewardAd;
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

        // Preload Interstitial ad in background ONLY if examsactivity enables interstitial and ForceExamStartAd == 1
        if (!isUnlockedViaRewardAd) {
            Task_RemoteConfigManager rc = Task_RemoteConfigManager.getInstance(this);
            if (rc.isInterstitialAdGloballyEnabled() && rc.isInterstitialAdEnabled("examsactivity")) {
                Task_PreferenceClass pref = new Task_PreferenceClass(this);
                if (pref.getInt("ForceExamStartAd", 0) == 1) {
                    MyApplication.getInstance().loadInterstitialAd("examsactivity");
                }
            }
        }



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
        } else if ("marathi".equalsIgnoreCase(str_language)) {
            switch (phase) {
                case 0:
                    status = "प्रश्नपत्रिका तयार होत आहे...";
                    substatus = "RTO डेटाबेसमधून १५ महत्त्वाचे प्रश्न निवडले जात आहेत...";
                    dotColor = Color.parseColor("#F59E0B");
                    break;
                case 1:
                    status = "रस्ते संकेत आणि नियम लोड होत आहेत...";
                    substatus = "वाहतूक सुरक्षेचे अधिकृत नियम तपासले जात आहेत...";
                    dotColor = Color.parseColor("#EF4444");
                    break;
                case 2:
                    status = "४८ सेकंदांचा टायमर सेट होत आहे...";
                    substatus = "उत्तीर्ण होण्यासाठी १५ पैकी ११ (७०%) अचूक उत्तरे आवश्यक आहेत...";
                    dotColor = Color.parseColor("#0EA5E9");
                    break;
                default:
                    status = "परीक्षेसाठी सज्ज! 🎉";
                    substatus = "हार्दिक शुभेच्छा! चाचणी सुरू होत आहे... 🚀";
                    dotColor = Color.parseColor("#10B981");
                    break;
            }
        } else if ("kannada".equalsIgnoreCase(str_language)) {
            switch (phase) {
                case 0:
                    status = "ಪ್ರಶ್ನೆಪತ್ರಿಕೆ ಸಿದ್ಧಪಡಿಸಲಾಗುತ್ತಿದೆ...";
                    substatus = "RTO ಡೇಟಾಬೇಸ್‌ನಿಂದ 15 ಪ್ರಶ್ನೆಗಳನ್ನು ಆಯ್ಕೆಮಾಡಲಾಗುತ್ತಿದೆ...";
                    dotColor = Color.parseColor("#F59E0B");
                    break;
                case 1:
                    status = "ಸಂಚಾರ ನಿಯಮಗಳು ಮತ್ತು ಚಿಹ್ನೆಗಳು ಲೋಡ್ ಆಗುತ್ತಿವೆ...";
                    substatus = "ರಸ್ತೆ ಸುರಕ್ಷತಾ ನಿಯಮಗಳನ್ನು ಪರಿಶೀಲಿಸಲಾಗುತ್ತಿದೆ...";
                    dotColor = Color.parseColor("#EF4444");
                    break;
                case 2:
                    status = "30 ಸೆಕೆಂಡುಗಳ ಟೈಮರ್ ಹೊಂದಿಸಲಾಗುತ್ತಿದೆ...";
                    substatus = "ತೇರ್ಗಡೆಯಾಗಲು 15 ರಲ್ಲಿ 9 (60%) ಸರಿಯಾದ ಉತ್ತರಗಳು ಅಗತ್ಯವಿದೆ...";
                    dotColor = Color.parseColor("#0EA5E9");
                    break;
                default:
                    status = "ಪರೀಕ್ಷೆಗೆ ಸಿದ್ಧವಾಗಿದೆ! 🎉";
                    substatus = "ಶುಭಹಾರೈಕೆಗಳು! ಪರೀಕ್ಷಾ ಪರದೆ ಪ್ರಾರಂಭವಾಗುತ್ತಿದೆ... 🚀";
                    dotColor = Color.parseColor("#10B981");
                    break;
            }
        } else if ("telugu".equalsIgnoreCase(str_language)) {
            switch (phase) {
                case 0:
                    status = "ప్రశ్నాపత్రం సిద్ధం చేయబడుతోంది...";
                    substatus = "RTO డేటాబేస్ నుండి 15 ప్రశ్నలు ఎంపిక చేయబడుతున్నాయి...";
                    dotColor = Color.parseColor("#F59E0B");
                    break;
                case 1:
                    status = "ట్రాఫిక్ నిబంధనలు మరియు చిహ్నాలు లోడ్ అవుతున్నాయి...";
                    substatus = "రహదారి భద్రతా నియమాలు ధృవీకరించబడుతున్నాయి...";
                    dotColor = Color.parseColor("#EF4444");
                    break;
                case 2:
                    status = "30 సెకన్ల టైమర్ సెట్ చేయబడుతోంది...";
                    substatus = "పాస్ కావడానికి 15 లో 9 (60%) సరైన సమాధానాలు అవసరం...";
                    dotColor = Color.parseColor("#0EA5E9");
                    break;
                default:
                    status = "పరీక్ష రాయడానికి సిద్ధంగా ఉంది! 🎉";
                    substatus = "శుభాకాంక్షలు! పరీక్ష స్క్రీన్ తెరవబడుతోంది... 🚀";
                    dotColor = Color.parseColor("#10B981");
                    break;
            }
        } else if ("tamil".equalsIgnoreCase(str_language)) {
            switch (phase) {
                case 0:
                    status = "வினாத்தாள் தயார் செய்யப்படுகிறது...";
                    substatus = "RTO தரவுத்தளத்திலிருந்து 15 கேள்விகள் தேர்ந்தெடுக்கப்படுகின்றன...";
                    dotColor = Color.parseColor("#F59E0B");
                    break;
                case 1:
                    status = "போக்குவரத்து விதிகள் மற்றும் குறியீடுகள் ஏற்றப்படுகின்றன...";
                    substatus = "சாலை பாதுகாப்பு விதிகள் சரிபார்க்கப்படுகின்றன...";
                    dotColor = Color.parseColor("#EF4444");
                    break;
                case 2:
                    status = "30 வினாடி டைமர் அமைக்கப்படுகிறது...";
                    substatus = "தேர்ச்சி பெற 15 இல் 9 (60%) சரியான பதில்கள் தேவை...";
                    dotColor = Color.parseColor("#0EA5E9");
                    break;
                default:
                    status = "தேர்வுக்கு தயாராகிவிட்டது! 🎉";
                    substatus = "வாழ்த்துகள்! தேர்வு திரை தொடங்குகிறது... 🚀";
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
            // CRITICAL AD POLICY & USER EXPERIENCE FIX:
            // If the user already watched a Rewarded Video Ad to unlock this attempt,
            // DO NOT force another Interstitial ad right after!
            if (!isUnlockedViaRewardAd && pref.getInt("ForceExamStartAd", 0) == 1) {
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

        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc =
                com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(this);
        boolean isLimitModuleEnabled = rc.isAdsGloballyEnabled() && rc.isRewardAdGloballyEnabled() && rc.isRewardModuleEnabled("mock_test_limit");

        if (!isLimitModuleEnabled) {
            // If 24-hour limit is disabled via Remote Config, hide the status card entirely
            cardDailyExamStatus.setVisibility(View.GONE);
            if (btnStart != null) {
                if ("gujarati".equalsIgnoreCase(str_language)) {
                    btnStart.setText("પ્રારંભ પરીક્ષા");
                } else if ("hindi".equalsIgnoreCase(str_language)) {
                    btnStart.setText("परीक्षा प्रारंभ करें");
                } else if ("marathi".equalsIgnoreCase(str_language)) {
                    btnStart.setText("परीक्षा सुरू करा");
                } else if ("kannada".equalsIgnoreCase(str_language)) {
                    btnStart.setText("ಪರೀಕ್ಷೆ ಪ್ರಾರಂಭಿಸಿ");
                } else if ("telugu".equalsIgnoreCase(str_language)) {
                    btnStart.setText("పరీక్ష ప్రారంభించండి");
                } else if ("tamil".equalsIgnoreCase(str_language)) {
                    btnStart.setText("தேர்வைத் தொடங்குங்கள்");
                } else {
                    btnStart.setText("START EXAM");
                }
                btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
            }
            return;
        }

        cardDailyExamStatus.setVisibility(View.VISIBLE);

        // MODE 1: 24-HOUR ALL ACCESS PASS ("pass_24h")
        if (rc.isPass24hMode()) {
            boolean isPassActive = Task_ExamDailyLimitManager.isExamPassActive(this);

            if (isPassActive) {
                cardDailyExamStatus.setCardBackgroundColor(Color.parseColor("#ECFDF5"));
                cardDailyExamStatus.setStrokeColor(Color.parseColor("#10B981"));
                if (tvDailyIcon != null) tvDailyIcon.setText("⚡");

                String remaining = Task_ExamDailyLimitManager.getFormattedPassRemainingTime(this, str_language);

                if ("gujarati".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("૨૪ કલાક અનલિમિટેડ પાસ સક્રિય (Active) ✅");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("બાકી સમય: " + remaining + " • અનલિમિટેડ પરીક્ષાઓ ઉપલબ્ધ");
                    if (btnStart != null) {
                        btnStart.setText("પ્રારંભ પરીક્ષા (અનલિમિટેડ ફ્રી)");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                    }
                } else if ("hindi".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("२४ घंटे अनलिमिटेड पास सक्रिय (Active) ✅");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("शेष समय: " + remaining + " • असीमित परीक्षाएं उपलब्ध");
                    if (btnStart != null) {
                        btnStart.setText("परीक्षा प्रारंभ करें (असीमित)");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                    }
                } else if ("marathi".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("२४ तास अमर्याद पास सक्रिय (Active) ✅");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("शिल्लक वेळ: " + remaining + " • अमर्याद परीक्षा उपलब्ध");
                    if (btnStart != null) {
                        btnStart.setText("परीक्षा सुरू करा (मोफत)");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                    }
                } else if ("kannada".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("24 ಗಂಟೆ ಅನಿಯಮಿತ ಪಾಸ್ ಸಕ್ರಿಯವಾಗಿದೆ ✅");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("ಉಳಿದ ಸಮಯ: " + remaining + " • ಅನಿಯಮಿತ ಪರೀಕ್ಷೆಗಳು ಲಭ್ಯವಿದೆ");
                    if (btnStart != null) {
                        btnStart.setText("ಅನಿಯಮಿತ ಪರೀಕ್ಷೆ ಪ್ರಾರಂಭಿಸಿ");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                    }
                } else if ("telugu".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("24 గంటల అపరిమిత పాస్ యాక్టివ్‌గా ఉంది ✅");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("మిగిలిన సమయం: " + remaining + " • అపరిమిత పరీక్షలు సిద్ధంగా ఉన్నాయి");
                    if (btnStart != null) {
                        btnStart.setText("అపరిమిత పరీక్ష ప్రారంభించండి");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                    }
                } else if ("tamil".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("24 மணிநேர வரம்பற்ற பாஸ் செயலில் உள்ளது ✅");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("மீதமுள்ள நேரம்: " + remaining + " • வரம்பற்ற தேர்வுகள் தயார்");
                    if (btnStart != null) {
                        btnStart.setText("வரம்பற்ற தேர்வைத் தொடங்குங்கள்");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                    }
                } else {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("24h Unlimited Pass Active ✅");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("Expires in: " + remaining + " • Unlimited mock exams ready");
                    if (btnStart != null) {
                        btnStart.setText("START EXAM (UNLIMITED)");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                    }
                }
            } else {
                cardDailyExamStatus.setCardBackgroundColor(Color.parseColor("#FFFBEB"));
                cardDailyExamStatus.setStrokeColor(Color.parseColor("#F59E0B"));
                if (tvDailyIcon != null) tvDailyIcon.setText("🎫");

                if ("gujarati".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("૨૪ કલાક અનલિમિટેડ પરીક્ષા પાસ 🎫");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("૧ વિડિયો જુઓ અને આખો દિવસ અનલિમિટેડ મોક ટેસ્ટ ફ્રી આપો");
                    if (btnStart != null) {
                        btnStart.setText("વિડિઓ જોઈને પાસ અનલૉક કરો 🎬");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                    }
                } else if ("hindi".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("२४ घंटे अनलिमिटेड परीक्षा पास 🎫");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("१ वीडियो देखें और पूरा दिन असीमित मॉक टेस्ट मुफ्त दें");
                    if (btnStart != null) {
                        btnStart.setText("वीडियो देखकर पास अनलॉक करें 🎬");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                    }
                } else if ("marathi".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("२४ तास अमर्याद परीक्षा पास 🎫");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("१ व्हिडिओ पहा आणि दिवसभर अमर्याद मॉक टेस्ट मोफत द्या");
                    if (btnStart != null) {
                        btnStart.setText("व्हिडिओ पाहून पास अनलॉक करा 🎬");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                    }
                } else if ("kannada".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("24 ಗಂಟೆಗಳ ಅನಿಯಮಿತ ಪರೀಕ್ಷಾ ಪಾಸ್ 🎫");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("1 ವೀಡಿಯೊ ನೋಡಿ ದಿನವಿಡೀ ಅನಿಯಮಿತ ಮಾಕ್ ಪರೀಕ್ಷೆಗಳನ್ನು ತೆಗೆದುಕೊಳ್ಳಿ");
                    if (btnStart != null) {
                        btnStart.setText("ವೀಡಿಯೊ ನೋಡಿ ಪಾಸ್ ಅನ್‌ಲಾಕ್ ಮಾಡಿ 🎬");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                    }
                } else if ("telugu".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("24 గంటల అపరిమిత పరీక్ష పాస్ 🎫");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("1 వీడియో చూసి రోజంతా అపరిమిత మాక్ టెస్ట్‌లను రాయండి");
                    if (btnStart != null) {
                        btnStart.setText("వీడియో చూసి పాస్ అన్‌లాక్ చేయండి 🎬");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                    }
                } else if ("tamil".equalsIgnoreCase(str_language)) {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("24 மணிநேர வரம்பற்ற தேர்வு பாஸ் 🎫");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("1 வீடியோ பார்த்து நாள் முழுவதும் வரம்பற்ற மாதிரித் தேர்வுகளை எழுதுங்கள்");
                    if (btnStart != null) {
                        btnStart.setText("வீடியோ பார்த்து பாஸ் திறக்கவும் 🎬");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                    }
                } else {
                    if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("24-Hour Unlimited Exam Pass 🎫");
                    if (tvDailyStatusSub != null) tvDailyStatusSub.setText("Watch 1 video ad & get unlimited mock exams for 24 hours");
                    if (btnStart != null) {
                        btnStart.setText("UNLOCK 24-HOUR PASS 🎬");
                        btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                    }
                }
            }
            return;
        }

        // MODE 2: DAILY FREE LIMIT (1 free per 24h, repeat requires ad - "daily_limit")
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
            } else if ("marathi".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("दैनिक मोफत परीक्षा: १/१ उपलब्ध");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("तुम्ही दर २४ तासांत १ परीक्षा मोफत देऊ शकता.");
                if (btnStart != null) {
                    btnStart.setText("परीक्षा सुरू करा (मोफत)");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                }
            } else if ("kannada".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("ದೈನಂದಿನ ಉಚಿತ ಪರೀಕ್ಷೆ: 1/1 ಲಭ್ಯವಿದೆ");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("ನೀವು ಪ್ರತಿ 24 ಗಂಟೆಗಳಲ್ಲಿ 1 ಪರೀಕ್ಷೆಯನ್ನು ಉಚಿತವಾಗಿ ತೆಗೆದುಕೊಳ್ಳಬಹುದು.");
                if (btnStart != null) {
                    btnStart.setText("ಉಚಿತ ಪರೀಕ್ಷೆ ಪ್ರಾರಂಭಿಸಿ");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                }
            } else if ("telugu".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("రోజువారీ ఉచిత పరీక్ష: 1/1 అందుబాటులో ఉంది");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("మీరు ప్రతి 24 గంటలకు 1 పరీక్షను ఉచితంగా రాయవచ్చు.");
                if (btnStart != null) {
                    btnStart.setText("ఉచిత పరీక్ష ప్రారంభించండి");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_start_btn);
                }
            } else if ("tamil".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("தினசரி இலவச தேர்வு: 1/1 உள்ளது");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("ஒவ்வொரு 24 மணி நேரத்திற்கும் 1 தேர்வை இலவசமாக எழுதலாம்.");
                if (btnStart != null) {
                    btnStart.setText("இலவச தேர்வைத் தொடங்குங்கள்");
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
            } else if ("marathi".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("दैनिक मोफत परीक्षा समाप्त (१/१ वापरली)");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("पुढील मोफत परीक्षा: " + remaining + " नंतर • व्हिडिओ पाहून सुरू करा");
                if (btnStart != null) {
                    btnStart.setText("व्हिडिओ जाहिरात पाहून सुरू करा 🎬");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                }
            } else if ("kannada".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("ದೈನಂದಿನ ಉಚಿತ ಪರೀಕ್ಷೆ ಮುಗಿದಿದೆ (1/1 ಬಳಸಲಾಗಿದೆ)");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("ಮುಂದಿನ ಉಚಿತ ಪರೀಕ್ಷೆ: " + remaining + " ನಂತರ • ವೀಡಿಯೊ ನೋಡಿ ಪ್ರಾರಂಭಿಸಿ");
                if (btnStart != null) {
                    btnStart.setText("ವೀಡಿಯೊ ಜಾಹೀರಾತು ನೋಡಿ ಪ್ರಾರಂಭಿಸಿ 🎬");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                }
            } else if ("telugu".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("రోజువారీ ఉచిత పరీక్ష ముగిసింది (1/1 ఉపయోగించబడింది)");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("తదుపరి ఉచిత పరీక్ష: " + remaining + " తర్వాత • వీడియో చూసి ప్రారంభించండి");
                if (btnStart != null) {
                    btnStart.setText("వీడియో ప్రకటన చూసి ప్రారంభించండి 🎬");
                    btnStart.setBackgroundResource(R.drawable.bg_exam_reward_btn);
                }
            } else if ("tamil".equalsIgnoreCase(str_language)) {
                if (tvDailyStatusTitle != null) tvDailyStatusTitle.setText("இன்றைய இலவச தேர்வு முடிந்தது (1/1 பயன்படுத்தப்பட்டது)");
                if (tvDailyStatusSub != null) tvDailyStatusSub.setText("அடுத்த இலவச தேர்வு: " + remaining + " பிறகு • வீடியோ பார்த்து தொடங்குங்கள்");
                if (btnStart != null) {
                    btnStart.setText("வீடியோ விளம்பரம் பார்த்து தொடங்குங்கள் 🎬");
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