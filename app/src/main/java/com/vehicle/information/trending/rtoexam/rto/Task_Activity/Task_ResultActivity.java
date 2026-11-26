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

        if (score >= 9) {
            if (this.str_language.equalsIgnoreCase("gujarati")) {
                this.tvResult.setText("અભિનંદન, તમે પરીક્ષા પાસ કરી છે! 🎉");
            } else if (this.str_language.equalsIgnoreCase("hindi")) {
                this.tvResult.setText("बधाई हो, आपने परीक्षा उत्तीर्ण कर ली है! 🎉");
            } else if (this.str_language.equalsIgnoreCase("marathi")) {
                this.tvResult.setText("अभिनंदन, तुम्ही परीक्षा उत्तीर्ण झाला आहात! 🎉");
            } else if (this.str_language.equalsIgnoreCase("kannada")) {
                this.tvResult.setText("ಅಭಿನಂದನೆಗಳು, ನೀವು ಪರೀಕ್ಷೆಯಲ್ಲಿ ಉತ್ತೀರ್ಣರಾಗಿದ್ದೀರಿ! 🎉");
            } else if (this.str_language.equalsIgnoreCase("telugu")) {
                this.tvResult.setText("అభినందనలు, మీరు పరీక్షలో ఉత్తీర్ణులయ్యారు! 🎉");
            } else if (this.str_language.equalsIgnoreCase("tamil")) {
                this.tvResult.setText("வாழ்த்துகள், நீங்கள் தேர்வில் தேர்ச்சி பெற்றுவிட்டீர்கள்! 🎉");
            } else {
                this.tvResult.setText("Congratulations, You passed the exam! 🎉");
            }
            this.ivSmiley.setImageResource(R.drawable.emojis_happy);
            this.tvResult.setTextColor(Color.parseColor("#16A34A"));

        } else {
            if (this.str_language.equalsIgnoreCase("gujarati")) {
                this.tvResult.setText("દુઃખદ, તમે પરીક્ષા પાસ કરી શક્યા નથી");
            } else if (this.str_language.equalsIgnoreCase("hindi")) {
                this.tvResult.setText("दुःखद, आप परीक्षा पास नहीं कर सके");
            } else if (this.str_language.equalsIgnoreCase("marathi")) {
                this.tvResult.setText("खेदाची गोष्ट आहे, तुम्ही परीक्षा उत्तीर्ण होऊ शकला नाही");
            } else if (this.str_language.equalsIgnoreCase("kannada")) {
                this.tvResult.setText("ಕ್ಷಮಿಸಿ, ನೀವು ಪರೀಕ್ಷೆಯಲ್ಲಿ ತೇರ್ಗಡೆಯಾಗಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ");
            } else if (this.str_language.equalsIgnoreCase("telugu")) {
                this.tvResult.setText("విచారకరం, మీరు పరీక్షలో ఉత్తీర్ణత సాధించలేకపోయారు");
            } else if (this.str_language.equalsIgnoreCase("tamil")) {
                this.tvResult.setText("வருந்துகிறோம், நீங்கள் தேர்வில் தேர்ச்சி பெறவில்லை");
            } else {
                this.tvResult.setText("You did not pass the exam");
            }
            this.ivSmiley.setImageResource(R.drawable.emojis_sad);
            this.tvResult.setTextColor(Color.parseColor("#DC2626"));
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