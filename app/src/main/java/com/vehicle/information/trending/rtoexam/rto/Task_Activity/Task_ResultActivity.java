package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_DataBase.Task_DBHandler;
import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_QueConstructor;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_LoadAds;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import java.util.ArrayList;

public class Task_ResultActivity extends AllBaseActivity {
    Button btnHome;
    Button btnViewResult;
    Button btnRetry;
    Button btnPractice;
    android.widget.LinearLayout cardResultSuggestion;
    TextView tvSuggestionTitle;
    TextView tvSuggestionDesc;
    ImageView ivSmiley;
    String str_language;
    TextView tvResult;
    TextView tvScore;
    TextView tv_title;
    TextView tvUserScore;
    TextView tvScoreLabel;
    TextView tvPassLabel;

    private Task_PreferenceClass taskPreferenceClass;
    ArrayList<String> stringArrayList = new ArrayList<>();
    ArrayList<String> stringArrayList2 = new ArrayList<>();
    ArrayList<String> stringArrayList3 = new ArrayList<>();
    ArrayList<Integer> integerArrayList = new ArrayList<>();
    ArrayList<Integer> integerArrayList2 = new ArrayList<>();
    ArrayList<String> stringArrayList4 = new ArrayList<>();
    ArrayList<String> arrayList3 = new ArrayList<>();
    ArrayList<Integer> arrayList4 = new ArrayList<>();

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setStatusBarColor(Color.parseColor("#1E40AF"));
        setContentView(R.layout.task_activity_results);

        RelativeLayout nativeAdContainer = findViewById(R.id.native_banner_ad_container);
        if (nativeAdContainer != null) {
            com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil.loadNativeAd(nativeAdContainer, this);
        }
        View rlBanner = findViewById(R.id.rlBanner);
        if (rlBanner != null) {
            rlBanner.setVisibility(View.GONE);
        }

        taskPreferenceClass = new Task_PreferenceClass(this);

        ImageView ivBack = findViewById(R.id.iv_back);
        if (ivBack != null) {
            ivBack.setOnClickListener(view -> goHome());
        }

        this.tv_title = findViewById(R.id.tv_title);
        this.tvResult = findViewById(R.id.tvResult);
        this.tvScore = findViewById(R.id.tvScore);
        this.tvUserScore = findViewById(R.id.tvUserScore);
        this.tvScoreLabel = findViewById(R.id.tvScoreLabel);
        this.tvPassLabel = findViewById(R.id.tvPassLabel);
        this.ivSmiley = findViewById(R.id.ivSmiley);
        this.btnHome = findViewById(R.id.btnHome);
        this.btnViewResult = findViewById(R.id.btnViewResult);
        this.btnRetry = findViewById(R.id.btnRetry);
        this.btnPractice = findViewById(R.id.btnPractice);
        this.cardResultSuggestion = findViewById(R.id.card_result_suggestion);
        this.tvSuggestionTitle = findViewById(R.id.tv_suggestion_title);
        this.tvSuggestionDesc = findViewById(R.id.tv_suggestion_desc);

        Bundle extras = getIntent().getExtras();
        int score = 0;
        if (extras != null) {
            score = extras.getInt("score", 0);
            ArrayList<String> tempAns = extras.getStringArrayList("myanswer");
            if (tempAns != null) stringArrayList = tempAns;
            ArrayList<String> tempQues = extras.getStringArrayList("questionnumbers");
            if (tempQues != null) stringArrayList2 = tempQues;
            ArrayList<String> tempCorr = extras.getStringArrayList("Correct");
            if (tempCorr != null) stringArrayList3 = tempCorr;
            ArrayList<Integer> tempImg = extras.getIntegerArrayList("Image");
            if (tempImg != null) integerArrayList = tempImg;
            ArrayList<Integer> tempNums = extras.getIntegerArrayList("Numbers");
            if (tempNums != null) integerArrayList2 = tempNums;
            ArrayList<String> tempPhoto = extras.getStringArrayList("photo");
            if (tempPhoto != null) stringArrayList4 = tempPhoto;
            this.str_language = extras.getString("language");
        }

        // Ensure latest Mock Test performance is recorded for Home Screen Readiness Meter
        if (this.taskPreferenceClass != null) {
            int percentInt = (int) Math.round((score / 15.0) * 100.0);
            this.taskPreferenceClass.setInt("latest_mock_score", score);
            this.taskPreferenceClass.setInt("latest_mock_total", 15);
            this.taskPreferenceClass.setInt("latest_mock_percentage", percentInt);
            int prevTests = this.taskPreferenceClass.getInt("total_mock_tests_taken", 0);
            if (prevTests == 0) {
                this.taskPreferenceClass.setInt("total_mock_tests_taken", 1);
            }
        }

        // Fallback safety if lists were empty
        if (stringArrayList2.isEmpty()) {
            ArrayList<Task_QueConstructor> dbList = new Task_DBHandler(this).getAllQuestions2();
            int limit = Math.min(15, dbList.size());
            for (int k = 0; k < limit; k++) {
                Task_QueConstructor q = dbList.get(k);
                stringArrayList2.add(q.getQuestion());
                stringArrayList3.add(q.getAnswer());
                stringArrayList.add(q.getAnswer());
                stringArrayList4.add(q.getPhoto());
                integerArrayList.add(q.getId());
                integerArrayList2.add(k + 1);
            }
        }

        if (this.str_language == null || this.str_language.isEmpty()) {
            this.str_language = "english";
        }

        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc =
                com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(this);
        boolean isRetryAdRequired = rc.isRetryExamRewardAdEnabled();

        if (this.btnRetry != null) {
            this.btnRetry.setBackgroundResource(isRetryAdRequired ? R.drawable.bg_exam_reward_btn : R.drawable.bg_exam_start_btn);
        }

        if (this.str_language.equalsIgnoreCase("gujarati")) {
            this.tv_title.setText("પરીક્ષા પરિણામ");
            this.btnHome.setText("હોમ પર જાઓ");
            this.btnViewResult.setText("જવાબો જુઓ");
            if (this.btnRetry != null) this.btnRetry.setText(isRetryAdRequired ? "🔄 ફરી પરીક્ષા આપો 🎬" : "🔄 ફરી પરીક્ષા આપો");
            if (this.tvScoreLabel != null) this.tvScoreLabel.setText("તમારો સ્કોર");
            if (this.tvPassLabel != null) this.tvPassLabel.setText("પાસ માર્ક");
        } else if (this.str_language.equalsIgnoreCase("hindi")) {
            this.tv_title.setText("परीक्षा परिणाम");
            this.btnHome.setText("होम पर जाएं");
            this.btnViewResult.setText("जवाब देखिए");
            if (this.btnRetry != null) this.btnRetry.setText(isRetryAdRequired ? "🔄 फिर से परीक्षा दें 🎬" : "🔄 फिर से परीक्षा दें");
            if (this.tvScoreLabel != null) this.tvScoreLabel.setText("आपका स्कोर");
            if (this.tvPassLabel != null) this.tvPassLabel.setText("पास स्कोर");
        } else if (this.str_language.equalsIgnoreCase("marathi")) {
            this.tv_title.setText("परीक्षा निकाल");
            this.btnHome.setText("मुख्यपृष्ठावर जा");
            this.btnViewResult.setText("उत्तरे पहा");
            if (this.btnRetry != null) this.btnRetry.setText(isRetryAdRequired ? "🔄 पुन्हा परीक्षा द्या 🎬" : "🔄 पुन्हा परीक्षा द्या");
            if (this.tvScoreLabel != null) this.tvScoreLabel.setText("तुमचा स्कोअर");
            if (this.tvPassLabel != null) this.tvPassLabel.setText("उत्तीर्ण गुण");
        } else if (this.str_language.equalsIgnoreCase("kannada")) {
            this.tv_title.setText("ಪರೀಕ್ಷಾ ಫಲಿತಾಂಶ");
            this.btnHome.setText("ಮುಖಪುಟಕ್ಕೆ ಹೋಗಿ");
            this.btnViewResult.setText("ಉತ್ತರಗಳನ್ನು ವೀಕ್ಷಿಸಿ");
            if (this.btnRetry != null) this.btnRetry.setText(isRetryAdRequired ? "🔄 ಮತ್ತೆ ಪರೀಕ್ಷೆ ನೀಡಿ 🎬" : "🔄 ಮತ್ತೆ ಪರೀಕ್ಷೆ ನೀಡಿ");
            if (this.tvScoreLabel != null) this.tvScoreLabel.setText("ನಿಮ್ಮ ಅಂಕಗಳು");
            if (this.tvPassLabel != null) this.tvPassLabel.setText("ತೇರ್ಗಡೆ ಅಂಕ");
        } else if (this.str_language.equalsIgnoreCase("telugu")) {
            this.tv_title.setText("పరీక్ష ఫలితాలు");
            this.btnHome.setText("హోమ్‌కి వెళ్లండి");
            this.btnViewResult.setText("సమాధానాలు చూడండి");
            if (this.btnRetry != null) this.btnRetry.setText(isRetryAdRequired ? "🔄 మళ్ళీ పరీక్ష రాయండి 🎬" : "🔄 మళ్ళీ పరీక్ష రాయండి");
            if (this.tvScoreLabel != null) this.tvScoreLabel.setText("మీ స్కోరు");
            if (this.tvPassLabel != null) this.tvPassLabel.setText("పాస్ మార్కులు");
        } else if (this.str_language.equalsIgnoreCase("tamil")) {
            this.tv_title.setText("தேர்வு முடிவுகள்");
            this.btnHome.setText("முகப்புக்குச் செல்");
            this.btnViewResult.setText("பதில்களைப் பார்க்கவும்");
            if (this.btnRetry != null) this.btnRetry.setText(isRetryAdRequired ? "🔄 மீண்டும் தேர்வு எழுதுங்கள் 🎬" : "🔄 மீண்டும் தேர்வு எழுதுங்கள்");
            if (this.tvScoreLabel != null) this.tvScoreLabel.setText("உங்கள் மதிப்பெண்");
            if (this.tvPassLabel != null) this.tvPassLabel.setText("தேர்ச்சி மதிப்பெண்");
        } else {
            this.tv_title.setText("Exam Result");
            this.btnHome.setText("Back to Home");
            this.btnViewResult.setText("See Answers");
            if (this.btnRetry != null) this.btnRetry.setText(isRetryAdRequired ? "🔄 Retake Exam 🎬" : "🔄 Retake Exam");
            if (this.tvScoreLabel != null) this.tvScoreLabel.setText("Your Score");
            if (this.tvPassLabel != null) this.tvPassLabel.setText("Pass Mark");
        }

        if (this.tvUserScore != null) {
            Task_AnimationHelper.animateScoreCount(this.tvUserScore, score, 15, 800, 200);
        }

        if (score >= 15) {
            if (this.str_language.equalsIgnoreCase("gujarati")) {
                this.tvResult.setText("અભિનંદન, તમે સંપૂર્ણ 15/15 સાથે પાસ થયા! 🎉");
            } else if (this.str_language.equalsIgnoreCase("hindi")) {
                this.tvResult.setText("बधाई हो, आप पूरे 15/15 अंकों के साथ पास हुए! 🎉");
            } else if (this.str_language.equalsIgnoreCase("marathi")) {
                this.tvResult.setText("अभिनंदन, तुम्ही पूर्ण 15/15 गुणांसह पास झालात! 🎉");
            } else if (this.str_language.equalsIgnoreCase("kannada")) {
                this.tvResult.setText("ಅಭಿನಂದನೆಗಳು, ನೀವು ಪೂರ್ಣ 15/15 ಅಂಕಗಳೊಂದಿಗೆ ಪಾಸ್ ಆಗಿದ್ದೀರಿ! 🎉");
            } else if (this.str_language.equalsIgnoreCase("telugu")) {
                this.tvResult.setText("అభినందనలు, మీరు పూర్తి 15/15 మార్కులతో పాస్ అయ్యారు! 🎉");
            } else if (this.str_language.equalsIgnoreCase("tamil")) {
                this.tvResult.setText("வாழ்த்துகள், நீங்கள் முழு 15/15 மதிப்பெண்களுடன் தேர்ச்சி பெற்றீர்கள்! 🎉");
            } else {
                this.tvResult.setText("Congratulations, Perfect 15/15 Pass! 🎉");
            }
            this.ivSmiley.setImageResource(R.drawable.emojis_happy);
            this.tvResult.setTextColor(Color.parseColor("#16A34A"));
            if (this.tvUserScore != null) this.tvUserScore.setTextColor(Color.parseColor("#16A34A"));
        } else if (score >= 12) {
            int missed = 15 - score;
            if (this.str_language.equalsIgnoreCase("gujarati")) {
                this.tvResult.setText("પાસ થયા, પણ " + missed + " ભૂલો જોખમી છે ⚠️");
            } else if (this.str_language.equalsIgnoreCase("hindi")) {
                this.tvResult.setText("पास हुए, लेकिन " + missed + " गलतियाँ खतरनाक हैं ⚠️");
            } else if (this.str_language.equalsIgnoreCase("marathi")) {
                this.tvResult.setText("पास झालात, पण " + missed + " चुका धोकादायक आहेत ⚠️");
            } else if (this.str_language.equalsIgnoreCase("kannada")) {
                this.tvResult.setText("ಪಾಸ್ ಆಗಿದ್ದೀರಿ, ಆದರೆ " + missed + " ತಪ್ಪುಗಳು ಅಪಾಯಕಾರಿ ⚠️");
            } else if (this.str_language.equalsIgnoreCase("telugu")) {
                this.tvResult.setText("పాసయ్యారు, కానీ " + missed + " తప్పులు ప్రమాదకరం ⚠️");
            } else if (this.str_language.equalsIgnoreCase("tamil")) {
                this.tvResult.setText("தேர்ச்சி, ஆனால் " + missed + " தவறுகள் ஆபத்தானவை ⚠️");
            } else {
                this.tvResult.setText("Passed, but " + missed + " mistakes are risky ⚠️");
            }
            this.ivSmiley.setImageResource(R.drawable.emojis_happy);
            this.tvResult.setTextColor(Color.parseColor("#D97706"));
            if (this.tvUserScore != null) this.tvUserScore.setTextColor(Color.parseColor("#D97706"));
        } else if (score >= 9) {
            // Borderline pass (9-11/15): explicitly trigger fear on the main card — NO happy celebration!
            if (this.str_language.equalsIgnoreCase("gujarati")) {
                this.tvResult.setText("⚠️ માંડ માંડ પાસ થયા છો! અસલી RTO માં ફેલ થવાનું જોખમ!");
            } else if (this.str_language.equalsIgnoreCase("hindi")) {
                this.tvResult.setText("⚠️ मुश्किल से पास हुए! असली RTO में फेल होने का खतरा!");
            } else if (this.str_language.equalsIgnoreCase("marathi")) {
                this.tvResult.setText("⚠️ कसेबसे पास झालात! खऱ्या RTO मध्ये नापास होण्याचा धोका!");
            } else if (this.str_language.equalsIgnoreCase("kannada")) {
                this.tvResult.setText("⚠️ ಅಂಚಿನಲ್ಲಿ ಪಾಸ್ ಆಗಿದ್ದೀರಿ! ನಿಜವಾದ RTO ನಲ್ಲಿ ಫೇಲ್ ಆಗುವ ಅಪಾಯ!");
            } else if (this.str_language.equalsIgnoreCase("telugu")) {
                this.tvResult.setText("⚠️ తృటిలో పాస్ అయ్యారు! అసలు RTOలో ఫెయిల్ అయ్యే ప్రమాదం!");
            } else if (this.str_language.equalsIgnoreCase("tamil")) {
                this.tvResult.setText("⚠️ மயிரிழையில் தேர்ச்சி! உண்மையான RTO-வில் தோல்வியடையும் அபாயம்!");
            } else {
                this.tvResult.setText("⚠️ Barely Passed! High Risk of Failing Real RTO!");
            }
            this.ivSmiley.setImageResource(R.drawable.emojis_sad);
            this.tvResult.setTextColor(Color.parseColor("#EA580C"));
            if (this.tvUserScore != null) this.tvUserScore.setTextColor(Color.parseColor("#EA580C"));
        } else {
            if (this.str_language.equalsIgnoreCase("gujarati")) {
                this.tvResult.setText("❌ દુઃખદ, તમે પરીક્ષામાં ફેલ થયા છો!");
            } else if (this.str_language.equalsIgnoreCase("hindi")) {
                this.tvResult.setText("❌ दुःखद, आप परीक्षा में फेल हो गए हैं!");
            } else if (this.str_language.equalsIgnoreCase("marathi")) {
                this.tvResult.setText("❌ खेदाची गोष्ट, तुम्ही परीक्षेत नापास झाला आहात!");
            } else if (this.str_language.equalsIgnoreCase("kannada")) {
                this.tvResult.setText("❌ ವಿಷಾದಕರ, ನೀವು ಪರೀಕ್ಷೆಯಲ್ಲಿ ಫೇಲ್ ಆಗಿದ್ದೀರಿ!");
            } else if (this.str_language.equalsIgnoreCase("telugu")) {
                this.tvResult.setText("❌ విచారకరం, మీరు పరీక్షలో ఫెయిల్ అయ్యారు!");
            } else if (this.str_language.equalsIgnoreCase("tamil")) {
                this.tvResult.setText("❌ வருத்தம், நீங்கள் தேர்வில் தோல்வியடைந்துவிட்டீர்கள்!");
            } else {
                this.tvResult.setText("❌ Failed! You did not pass the exam");
            }
            this.ivSmiley.setImageResource(R.drawable.emojis_sad);
            this.tvResult.setTextColor(Color.parseColor("#DC2626"));
            if (this.tvUserScore != null) this.tvUserScore.setTextColor(Color.parseColor("#DC2626"));
        }

        if (this.ivSmiley != null) {
            Task_AnimationHelper.animateOvershootEntrance(this.ivSmiley, 500, 150);
        }
        if (this.tvResult != null) {
            Task_AnimationHelper.animateSlideUpEntrance(this.tvResult, 30f, 400, 250);
        }

        // Trigger smart in-app rating prompt upon exam completion (strictly shows on 3rd exam)
        com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_RatingManager.onExamCompleted(this, this.str_language);

        Task_AnimationHelper.applyTouchFeedback(this.btnHome);
        Task_AnimationHelper.applyTouchFeedback(this.btnViewResult);
        setupSuggestionAndPracticeCard(score);
        if (this.btnRetry != null) {
            Task_AnimationHelper.applyTouchFeedback(this.btnRetry);
            this.btnRetry.setOnClickListener(view -> {
                Task_AnimationHelper.performClickPunch(view);
                com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_ExamDailyLimitManager.showRetryExamRewardAdDialog(
                        Task_ResultActivity.this, str_language, () -> {
                            Intent intent = new Intent(Task_ResultActivity.this, Task_QuizActivity.class);
                            intent.putExtra("language", Task_ResultActivity.this.str_language);
                            Task_ResultActivity.this.startActivity(intent);
                            Task_ResultActivity.this.finish();
                        });
            });
        }

        this.btnHome.setOnClickListener(view -> {
            Task_AnimationHelper.performClickPunch(view);
            goHome();
        });

        arrayList3 = stringArrayList4;
        arrayList4 = integerArrayList2;

        this.btnViewResult.setOnClickListener(view -> {
            Task_AnimationHelper.performClickPunch(view);
            com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass pref = new com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass(Task_ResultActivity.this);
            boolean isViewAnswersRewardEnabled = rc.isRewardModuleEnabled("view_answers") && (pref.getAdsStatus("ViewAnswersRewardAd") == 1);
            if (isViewAnswersRewardEnabled) {
                new androidx.appcompat.app.AlertDialog.Builder(Task_ResultActivity.this)
                    .setTitle("View Answers")
                    .setMessage("Watch a short video ad to view all the correct answers.")
                    .setCancelable(true)
                    .setPositiveButton("Watch Ad", (dialog, which) -> {
                        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RewardVideoManager.showRewardVideoAd(Task_ResultActivity.this, new com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RewardVideoManager.OnRewardAdLoadInterface() {
                            @Override
                            public void onAdClose(boolean isEarn) {
                                if (isEarn) {
                                    Next_ResultCardsActivity();
                                } else {
                                    android.widget.Toast.makeText(Task_ResultActivity.this, "Video skipped. Answers not unlocked.", android.widget.Toast.LENGTH_LONG).show();
                                }
                            }
                            @Override
                            public void onAdFail() {
                                Next_ResultCardsActivity();
                            }
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            } else {
                MyApplication.showInterstitialAd(Task_ResultActivity.this, this::Next_ResultCardsActivity);
            }
        });
    }

    private void goHome() {
        MyApplication.showInterstitialAd(Task_ResultActivity.this, () -> {
            Intent homeIntent = new Intent(Task_ResultActivity.this, Task_MainActivity.class);
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(homeIntent);
            finish();
        });
    }

    private void setupSuggestionAndPracticeCard(int score) {
        if (this.cardResultSuggestion == null || this.btnPractice == null
                || this.tvSuggestionTitle == null || this.tvSuggestionDesc == null) {
            return;
        }
        final String lang = this.str_language == null
                ? "english"
                : this.str_language.toLowerCase(java.util.Locale.ROOT);
        final int savedMistakes = com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_MistakesManager
                .getMistakesCount(this, lang);
        final int examWrong = Math.max(0, 15 - score);
        final int actionableMistakes = Math.max(examWrong, savedMistakes);

        String title;
        String desc;
        String btnText;
        int bgColor;
        int strokeColor;
        int titleColor;
        int btnBgColor;

        if (score < 9) {
            // High fear / urgency state on failure
            bgColor = Color.parseColor("#FEF2F2");
            strokeColor = Color.parseColor("#EF4444");
            titleColor = Color.parseColor("#B91C1C");
            btnBgColor = Color.parseColor("#DC2626");
            title = getLocalizedUrgencyTitle(lang, "fail", score, actionableMistakes);
            desc = getLocalizedUrgencyDesc(lang, "fail", score, examWrong, actionableMistakes);
            btnText = getLocalizedPracticeButtonText(lang, true, actionableMistakes);
        } else if (score <= 11) {
            // Borderline pass fear warning (9-11 / 15)
            bgColor = Color.parseColor("#FFF7ED");
            strokeColor = Color.parseColor("#F97316");
            titleColor = Color.parseColor("#C2410C");
            btnBgColor = Color.parseColor("#EA580C");
            title = getLocalizedUrgencyTitle(lang, "borderline", score, actionableMistakes);
            desc = getLocalizedUrgencyDesc(lang, "borderline", score, examWrong, actionableMistakes);
            btnText = getLocalizedPracticeButtonText(lang, true, actionableMistakes);
        } else if (score < 15) {
            // Good score, still warn about traps missed
            bgColor = Color.parseColor("#FFFBEB");
            strokeColor = Color.parseColor("#F59E0B");
            titleColor = Color.parseColor("#B45309");
            btnBgColor = Color.parseColor("#D97706");
            title = getLocalizedUrgencyTitle(lang, "good", score, actionableMistakes);
            desc = getLocalizedUrgencyDesc(lang, "good", score, examWrong, actionableMistakes);
            btnText = getLocalizedPracticeButtonText(lang, savedMistakes > 0, actionableMistakes);
        } else {
            // Perfect 15/15: encourage staying sharp
            bgColor = Color.parseColor("#ECFDF5");
            strokeColor = Color.parseColor("#10B981");
            titleColor = Color.parseColor("#047857");
            btnBgColor = Color.parseColor("#1E40AF");
            title = getLocalizedUrgencyTitle(lang, "perfect", score, savedMistakes);
            desc = getLocalizedUrgencyDesc(lang, "perfect", score, 0, savedMistakes);
            btnText = getLocalizedPracticeButtonText(lang, savedMistakes > 0, savedMistakes);
        }

        float density = getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable cardBg = new android.graphics.drawable.GradientDrawable();
        cardBg.setColor(bgColor);
        cardBg.setCornerRadius(16f * density);
        cardBg.setStroke((int) Math.max(1f, 1.5f * density), strokeColor);
        this.cardResultSuggestion.setBackground(cardBg);

        android.graphics.drawable.GradientDrawable btnBg = new android.graphics.drawable.GradientDrawable();
        btnBg.setColor(btnBgColor);
        btnBg.setCornerRadius(12f * density);
        this.btnPractice.setBackground(btnBg);

        this.tvSuggestionTitle.setTextColor(titleColor);
        this.tvSuggestionTitle.setText(title);
        this.tvSuggestionDesc.setText(desc);
        this.btnPractice.setText(btnText);
        this.cardResultSuggestion.setVisibility(View.VISIBLE);
        this.btnPractice.setVisibility(View.VISIBLE);

        Task_AnimationHelper.applyTouchFeedback(this.btnPractice);
        this.btnPractice.setOnClickListener(v -> {
            Task_AnimationHelper.performClickPunch(v);
            openPracticeFromResult(lang, savedMistakes > 0);
        });
    }

    private void openPracticeFromResult(String lang, boolean openMistakes) {
        Intent intent = new Intent(Task_ResultActivity.this, Task_PracticeQuizActivity.class);
        intent.putExtra("language", lang);
        if (openMistakes) {
            intent.putExtra("initial_filter", "mistakes");
        } else {
            intent.putExtra("initial_filter", "hard");
        }
        startActivity(intent);
    }

    private String getLocalizedUrgencyTitle(String lang, String tier, int score, int mistakes) {
        switch (lang) {
            case "gujarati":
                switch (tier) {
                    case "fail": return "⚠️ અસલી RTO પરીક્ષામાં ફેલ થવાનું મોટું જોખમ!";
                    case "borderline": return "😰 માંડ માંડ પાસ (" + score + "/15) — અસલી RTO માં જોખમ!";
                    case "good": return "⚡ સારો સ્કોર (" + score + "/15) — પણ આ ભૂલો જોખમી છે!";
                    default: return "🏆 15/15 પરફેક્ટ સ્કોર — તૈયારી ચાલુ રાખો!";
                }
            case "hindi":
                switch (tier) {
                    case "fail": return "⚠️ असली RTO परीक्षा में फेल होने का बड़ा खतरा!";
                    case "borderline": return "😰 मुश्किल से पास (" + score + "/15) — असली RTO में खतरा!";
                    case "good": return "⚡ अच्छा स्कोर (" + score + "/15) — लेकिन ये गलतियाँ खतरनाक हैं!";
                    default: return "🏆 15/15 परफेक्ट स्कोर — अभ्यास जारी रखें!";
                }
            case "marathi":
                switch (tier) {
                    case "fail": return "⚠️ खऱ्या RTO परीक्षेत नापास होण्याचा मोठा धोका!";
                    case "borderline": return "😰 कसेबसे पास (" + score + "/15) — खऱ्या RTO मध्ये धोका!";
                    case "good": return "⚡ चांगला स्कोअर (" + score + "/15) — पण या चुका धोकादायक आहेत!";
                    default: return "🏆 15/15 परिपूर्ण स्कोअर — सराव सुरू ठेवा!";
                }
            case "kannada":
                switch (tier) {
                    case "fail": return "⚠️ ನಿಜವಾದ RTO ಪರೀಕ್ಷೆಯಲ್ಲಿ ಫೇಲ್ ಆಗುವ ಅಪಾಯ!";
                    case "borderline": return "😰 ಅಂಚಿನಲ್ಲಿ ಪಾಸ್ (" + score + "/15) — ನಿಜವಾದ RTO ನಲ್ಲಿ ಅಪಾಯ!";
                    case "good": return "⚡ ಉತ್ತಮ ಅಂಕ (" + score + "/15) — ಆದರೆ ಈ ತಪ್ಪುಗಳು ಅಪಾಯಕಾರಿ!";
                    default: return "🏆 15/15 ಪೂರ್ಣ ಅಂಕ — ಅಭ್ಯಾಸ ಮುಂದುವರಿಸಿ!";
                }
            case "telugu":
                switch (tier) {
                    case "fail": return "⚠️ అసలు RTO పరీక్షలో ఫెయిల్ అయ్యే ప్రమాదం ఉంది!";
                    case "borderline": return "😰 తృటిలో పాస్ (" + score + "/15) — అసలు RTOలో ప్రమాదం!";
                    case "good": return "⚡ మంచి స్కోర్ (" + score + "/15) — కానీ ఈ తప్పులు ప్రమాదకరం!";
                    default: return "🏆 15/15 పూర్తి స్కోర్ — ప్రాక్టీస్ కొనసాగించండి!";
                }
            case "tamil":
                switch (tier) {
                    case "fail": return "⚠️ உண்மையான RTO தேர்வில் தோல்வியடையும் அபாயம்!";
                    case "borderline": return "😰 மயிரிழையில் தேர்ச்சி (" + score + "/15) — உண்மையான RTO-வில் அபாயம்!";
                    case "good": return "⚡ நல்ல மதிப்பெண் (" + score + "/15) — ஆனால் இந்தத் தவறுகள் ஆபத்தானவை!";
                    default: return "🏆 15/15 முழு மதிப்பெண் — பயிற்சியைத் தொடரவும்!";
                }
            default:
                switch (tier) {
                    case "fail": return "⚠️ High Risk of Failing Real RTO Test!";
                    case "borderline": return "😰 Barely Passed (" + score + "/15) — Danger Zone for Real RTO!";
                    case "good": return "⚡ Good Score (" + score + "/15) — Don't Risk Those Traps!";
                    default: return "🏆 15/15 Top Score — Stay Sharp for Real RTO!";
                }
        }
    }

    private String getLocalizedUrgencyDesc(String lang, String tier, int score, int examWrong, int savedMistakes) {
        switch (lang) {
            case "gujarati":
                switch (tier) {
                    case "fail":
                        return "તમારો સ્કોર " + score + "/15 છે (" + examWrong + " ખોટા જવાબ). અસલી RTO કોમ્પ્યુટર ટેસ્ટમાં ફેલ થવાથી ફી અને સમય બંને બગડે છે અને ફરી સ્લોટની રાહ જોવી પડે છે. હમણાં જ પ્રેક્ટિસ કરો!";
                    case "borderline":
                        return "તમે ફક્ત બોર્ડર પર પાસ થયા છો (" + examWrong + " ખોટા પડ્યા). અસલી RTO પરીક્ષામાં ટાઈમરના દબાણ વચ્ચે માત્ર 1 અઘરો પ્રશ્ન પણ તમને ફેલ કરાવી શકે છે! RTO જતા પહેલા ભૂલો સુધારો.";
                    case "good":
                        return "અસલી RTO ટેસ્ટમાં ફેરવીને પૂછેલા પ્રશ્નો મૂંઝવે છે. પરીક્ષાના દિવસે 100% પાસ થવા માટે તમારી " + examWrong + " ભૂલોની હમણાં જ પ્રેક્ટિસ કરી લો.";
                    default:
                        return "તમે બધા પ્રશ્નો સાચા પાડ્યા છે, પણ અસલી RTO ટાઈમર હેઠળ આત્મવિશ્વાસ જાળવી રાખવા નિયમિત પ્રેક્ટિસ કરતા રહો.";
                }
            case "hindi":
                switch (tier) {
                    case "fail":
                        return "आपका स्कोर " + score + "/15 है (" + examWrong + " गलत जवाब)। असली RTO कंप्यूटर टेस्ट में फेल होने पर फीस और समय दोनों बर्बाद होते हैं और दोबारा स्लॉट का इंतजार करना पड़ता है। अभी अभ्यास करें!";
                    case "borderline":
                        return "आप सिर्फ बॉर्डर पर पास हुए हैं (" + examWrong + " सवाल गलत थे)। असली RTO परीक्षा के टाइमर दबाव में सिर्फ 1 ट्रिकी सवाल भी आपको फेल करा सकता है! RTO जाने से पहले गलतियाँ सुधारें।";
                    case "good":
                        return "असली RTO टेस्ट में घुमाकर पूछे गए सवाल अक्सर फंसा देते हैं। परीक्षा के दिन 100% पास होने के लिए अपनी " + examWrong + " गलतियों का अभी अभ्यास करें।";
                    default:
                        return "आपने सभी सवाल सही किए हैं, लेकिन असली RTO टाइमर में गलती से बचने के लिए नियमित अभ्यास जारी रखें।";
                }
            case "marathi":
                switch (tier) {
                    case "fail":
                        return "तुमचा स्कोअर " + score + "/15 आहे (" + examWrong + " उत्तरे चुकली). खऱ्या RTO संगणक परीक्षेत नापास झाल्यास फी व वेळ वाया जातो आणि पुन्हा स्लॉटची वाट पहावी लागते. आताच सराव करा!";
                    case "borderline":
                        return "तुम्ही अगदी काठावर पास झाला आहात (" + examWrong + " उत्तरे चुकली). खऱ्या RTO परीक्षेत वेळेच्या दबावाखाली फक्त 1 अवघड प्रश्नही तुम्हाला नापास करू शकतो! RTO ला जाण्यापूर्वी चुका सुधारा.";
                    case "good":
                        return "खऱ्या RTO परीक्षेत फिरवून विचारलेले प्रश्न अनेकदा गोंधळात टाकतात. परीक्षेच्या दिवशी 100% पास होण्यासाठी तुमच्या " + examWrong + " चुकांचा आताच सराव करा.";
                    default:
                        return "तुम्ही सर्व उत्तरे बरोबर दिली आहेत, पण खऱ्या RTO वेळेच्या दबावाखाली अचूक राहण्यासाठी सराव सुरू ठेवा.";
                }
            case "kannada":
                switch (tier) {
                    case "fail":
                        return "ನಿಮ್ಮ ಅಂಕ " + score + "/15 (" + examWrong + " ತಪ್ಪು ಉತ್ತರಗಳು). ನಿಜವಾದ RTO ಕಂಪ್ಯೂಟರ್ ಪರೀಕ್ಷೆಯಲ್ಲಿ ಫೇಲ್ ಆದರೆ ಶುಲ್ಕ ಮತ್ತು ಸಮಯ ವ್ಯರ್ಥವಾಗುತ್ತದೆ. ಈಗಲೇ ಅಭ್ಯಾಸ ಮಾಡಿ!";
                    case "borderline":
                        return "ನೀವು ಕೇವಲ ಗಡಿರೇಖೆಯಲ್ಲಿ ಪಾಸ್ ಆಗಿದ್ದೀರಿ (" + examWrong + " ತಪ್ಪುಗಳು). ನಿಜವಾದ RTO ಪರೀಕ್ಷೆಯ ಒತ್ತಡದಲ್ಲಿ ಕೇವಲ 1 ಟ್ರಿಕಿ ಪ್ರಶ್ನೆಯೂ ನಿಮ್ಮನ್ನು ಫೇಲ್ ಮಾಡಬಹುದು! ತಪ್ಪುಗಳನ್ನು ಈಗಲೇ ಸರಿಪಡಿಸಿ.";
                    case "good":
                        return "ನಿಜವಾದ RTO ಪರೀಕ್ಷೆಯಲ್ಲಿ ತಿರುಗಿಸಿ ಕೇಳುವ ಪ್ರಶ್ನೆಗಳು ಗೊಂದಲ ಉಂಟುಮಾಡಬಹುದು. 100% ಪಾಸ್ ಆಗಲು ನಿಮ್ಮ " + examWrong + " ತಪ್ಪುಗಳನ್ನು ಅಭ್ಯಾಸ ಮಾಡಿ.";
                    default:
                        return "ನೀವು ಎಲ್ಲಾ ಪ್ರಶ್ನೆಗಳಿಗೆ ಸರಿಯಾಗಿ ಉತ್ತರಿಸಿದ್ದೀರಿ, ಆದರೆ ನಿಜವಾದ ಪರೀಕ್ಷೆಯಲ್ಲಿ ಚುರುಕಾಗಿರಲು ಅಭ್ಯಾಸ ಮುಂದುವರಿಸಿ.";
                }
            case "telugu":
                switch (tier) {
                    case "fail":
                        return "మీ స్కోర్ " + score + "/15 (" + examWrong + " తప్పులు). అసలు RTO కంప్యూటర్ టెస్ట్‌లో ఫెయిల్ అయితే ఫీజు, సమయం వృథా అవుతాయి మరియు మళ్ళీ స్లాట్ కోసం వేచి ఉండాలి. ఇప్పుడే ప్రాక్టీస్ చేయండి!";
                    case "borderline":
                        return "మీరు కేవలం కనీస మార్కులతో పాస్ అయ్యారు (" + examWrong + " తప్పులు). అసలు RTO పరీక్ష ఒత్తిడిలో ఒక్క కష్టమైన ప్రశ్న కూడా మిమ్మల్ని ఫెయిల్ చేయగలదు! RTO కి వెళ్లే ముందు తప్పులు సరిదిద్దండి.";
                    case "good":
                        return "అసలు RTO పరీక్షలో తిప్పి అడిగే ప్రశ్నలు తికమక పెడతాయి. పరీక్ష రోజున 100% పాస్ కావడానికి మీ " + examWrong + " తప్పులను ప్రాక్టీస్ చేయండి.";
                    default:
                        return "మీరు అన్ని ప్రశ్నలకు సరైన సమాధానం ఇచ్చారు, కానీ అసలు RTO టైమర్‌లో తప్పులు జరగకుండా ప్రాక్టీస్ కొనసాగించండి.";
                }
            case "tamil":
                switch (tier) {
                    case "fail":
                        return "உங்கள் மதிப்பெண் " + score + "/15 (" + examWrong + " தவறுகள்). உண்மையான RTO கணினி தேர்வில் தோல்வியடைந்தால் கட்டணமும் நேரமும் வீணாகும், மீண்டும் தேதி பெற காத்திருக்க வேண்டும். இப்போதே பயிற்சி செய்யுங்கள்!";
                    case "borderline":
                        return "நீங்கள் குறைந்தபட்ச மதிப்பெண்ணில் மட்டுமே தேர்ச்சி பெற்றுள்ளீர்கள் (" + examWrong + " தவறுகள்). உண்மையான RTO தேர்வு அழுத்தத்தில் ஒரே ஒரு கடினமான கேள்வி கூட உங்களை தோல்வியடையச் செய்யலாம்! இப்போதே சரிசெய்யுங்கள்.";
                    case "good":
                        return "உண்மையான RTO தேர்வில் சுற்றி வளைத்து கேட்கப்படும் கேள்விகள் குழப்பத்தை ஏற்படுத்தும். தேர்வு நாளில் 100% தேர்ச்சி பெற உங்கள் " + examWrong + " தவறுகளை பயிற்சி செய்யுங்கள்.";
                    default:
                        return "நீங்கள் அனைத்து கேள்விகளுக்கும் சரியாகப் பதிலளித்துள்ளீர்கள், ஆனால் உண்மையான தேர்வு நேர அழுத்தத்திலும் சிறப்பாக இருக்க தொடர்ந்து பயிற்சி செய்யுங்கள்.";
                }
            default:
                switch (tier) {
                    case "fail":
                        return "You scored " + score + "/15 (" + examWrong + " wrong). Failing the real RTO computer test costs retest fees and days waiting for a new slot. Practice your weak questions before trying again!";
                    case "borderline":
                        return "You barely scraped by on the 9/15 mark (" + examWrong + " wrong). Under real RTO timer pressure, just 1 extra trap question can fail you. Fix your weak rules right now!";
                    case "good":
                        return "Real RTO computer tests twist common road rules in unexpected ways. Review your " + examWrong + " missed questions so you walk in 100% confident.";
                    default:
                        return "Clean sweep! Even top scorers keep practicing tricky wording so exam-day timer pressure never catches them off guard."
                                + (savedMistakes > 0 ? " (" + savedMistakes + " past mistakes still saved to review.)" : "");
                }
        }
    }

    private String getLocalizedPracticeButtonText(String lang, boolean highlightMistakes, int count) {
        switch (lang) {
            case "gujarati":
                return (highlightMistakes && count > 0)
                        ? "🎯 તમારી " + count + " ભૂલોની પ્રેક્ટિસ કરો"
                        : "📝 અઘરા પ્રશ્નોની પ્રેક્ટિસ કરો";
            case "hindi":
                return (highlightMistakes && count > 0)
                        ? "🎯 अपनी " + count + " गलतियों का अभ्यास करें"
                        : "📝 कठिन प्रश्नों का अभ्यास करें";
            case "marathi":
                return (highlightMistakes && count > 0)
                        ? "🎯 तुमच्या " + count + " चुकांचा सराव करा"
                        : "📝 अवघड प्रश्नांचा सराव करा";
            case "kannada":
                return (highlightMistakes && count > 0)
                        ? "🎯 ನಿಮ್ಮ " + count + " ತಪ್ಪುಗಳನ್ನು ಅಭ್ಯಾಸ ಮಾಡಿ"
                        : "📝 ಕಠಿಣ ಪ್ರಶ್ನೆಗಳನ್ನು ಅಭ್ಯಾಸ ಮಾಡಿ";
            case "telugu":
                return (highlightMistakes && count > 0)
                        ? "🎯 మీ " + count + " తప్పులను ప్రాక్టీస్ చేయండి"
                        : "📝 కష్టమైన ప్రశ్నలు ప్రాక్టీస్ చేయండి";
            case "tamil":
                return (highlightMistakes && count > 0)
                        ? "🎯 உங்கள் " + count + " தவறுகளை பயிற்சி செய்யுங்கள்"
                        : "📝 கடினமான கேள்விகளை பயிற்சி செய்யுங்கள்";
            default:
                return (highlightMistakes && count > 0)
                        ? "🎯 Practice & Fix " + count + " Mistakes"
                        : "📝 Practice Tricky Questions";
        }
    }

    public void Next_ResultCardsActivity() {
        Intent intent = new Intent(Task_ResultActivity.this, Task_ResultCardsActivity.class);
        intent.putExtra("myanswer", stringArrayList);
        intent.putExtra("questionnumbers", stringArrayList2);
        intent.putExtra("Correct", stringArrayList3);
        intent.putExtra("Image", integerArrayList);
        intent.putExtra("Numbers", arrayList4);
        intent.putExtra("photo", arrayList3);
        intent.putExtra("language", str_language);
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        goHome();
    }
}