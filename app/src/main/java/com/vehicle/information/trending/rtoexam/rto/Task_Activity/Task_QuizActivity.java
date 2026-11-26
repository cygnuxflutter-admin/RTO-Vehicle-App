package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.app.Dialog;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_DataBase.Task_DBHandler;
import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_MemsUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_QueConstructor;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RewardVideoManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnalyticsManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_MistakesManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_AnimationHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

public class Task_QuizActivity extends AllBaseActivity {
    private static final float BYTES_PER_PX = 4.0f;
    private static final int TOTAL_EXAM_QUESTIONS = 15;
    private static final int PASSING_SCORE = 9;

    Button btnNext;
    int curr;
    int curr1;
    Task_QueConstructor currentquestion;
    int[] images;
    ImageView ivImage;
    ArrayList<String> myAnsList;
    ArrayList<Task_QueConstructor> quesList;
    RadioButton radioButton;
    RadioButton radioButton2;
    RadioButton radioButton3;
    RadioGroup rgChoice;
    String str_language;
    TextView tvNegative;
    TextView tvPositive;
    TextView tvQuestion;
    TextView tvTimer;
    ArrayList<String> Correctans = new ArrayList<>();
    ArrayList<String> Photo = new ArrayList<>();
    ArrayList<String> QuestionNumbers = new ArrayList<>();
    int Score = 0;
    int answeredquestno = 0;
    final ArrayList<Integer> array = new ArrayList<>();
    int f16k = 0;
    ArrayList<Integer> image = new ArrayList<>();

    int[] images_english = {1, 2, R.drawable.ic_symbol_1, 4, R.drawable.ic_symbol_70, 6, R.drawable.ic_symbol_3, 8, R.drawable.ic_symbol_81, 10, R.drawable.ic_symbol_8, 12, R.drawable.ic_symbol_6, 14, R.drawable.ic_symbol_7, 16, R.drawable.ic_symbol_72, 18, R.drawable.ic_symbol_9, 20, R.drawable.ic_symbol_10, 22, R.drawable.ic_symbol_71, 24, R.drawable.ic_symbol_83, 26, R.drawable.ic_symbol_78, 28, R.drawable.ic_symbol_11, 30, R.drawable.ic_symbol_12, 32, R.drawable.ic_symbol_84, 34, R.drawable.ic_symbol_14, 36, R.drawable.ic_symbol_15, 38, R.drawable.ic_symbol_4, 40, R.drawable.ic_symbol_71, 42, R.drawable.ic_symbol_17, 44, R.drawable.ic_symbol_85, 46, R.drawable.ic_symbol_69, 48, R.drawable.ic_symbol_86, 50, R.drawable.ic_symbol_21, 52, R.drawable.ic_symbol_22, 54, 55, R.drawable.ic_symbol_24, 57, R.drawable.ic_symbol_25, 59, R.drawable.ic_symbol_26, 61, R.drawable.ic_symbol_87, 63, R.drawable.ic_symbol_88, 65, R.drawable.ic_symbol_19, 67, R.drawable.ic_symbol_20, 69, R.drawable.ic_symbol_16, 71, R.drawable.ic_symbol_2, 73, R.drawable.ic_symbol_5, 75, R.drawable.ic_symbol_29, 77, R.drawable.ic_symbol_30, 79, R.drawable.ic_symbol_31, R.drawable.ic_symbol_32, 82, R.drawable.ic_symbol_33, 84, R.drawable.ic_symbol_89, R.drawable.ic_symbol_18, 87, R.drawable.ic_symbol_90, 89, R.drawable.ic_symbol_37, 91, R.drawable.ic_symbol_38, 93, R.drawable.ic_symbol_79, 95, R.drawable.ic_symbol_40, 97, R.drawable.ic_symbol_39, 99, R.drawable.ic_symbol_34, 108, R.drawable.ic_symbol_27, 110, R.drawable.ic_symbol_41, 112, R.drawable.ic_symbol_42, 114, R.drawable.ic_symbol_43, 117, R.drawable.ic_symbol_44, 119, R.drawable.ic_symbol_45, 121, R.drawable.ic_symbol_46, 123, R.drawable.ic_symbol_47, 125, R.drawable.ic_symbol_56, R.drawable.ic_symbol_49, 120, R.drawable.ic_symbol_50, 122, R.drawable.ic_symbol_51, 124, R.drawable.ic_symbol_52, 126, R.drawable.ic_symbol_53, 128, R.drawable.ic_symbol_54, 130, R.drawable.ic_symbol_55, R.drawable.ic_symbol_80, 133, R.drawable.ic_symbol_57, 133, R.drawable.ic_symbol_58, 137, R.drawable.ic_symbol_60, 139, R.drawable.ic_symbol_59, 141, R.drawable.ic_symbol_63, 143, R.drawable.ic_symbol_64, 145, R.drawable.ic_symbol_65, 147, R.drawable.ic_symbol_66, 149, R.drawable._symbol_91, 151, R.drawable.ic_symbol_92, 153, R.drawable.ic_symbol_93, 155, 156, 157, 158, 159, 160, 161, 162, 163, 164, 165, 166, 167, 168, 169, 170, 171, 172, 173, 174, 175, 176, 177, 178, 179, 180, 181, 182, 183, 184, 185, 186, 187, 188, 189, 190, 191, 192, 193, 194, 195, 196, 197, 198, 199, R.drawable.ic_symbol_74, R.drawable.ic_symbol_94, 202, 203, R.drawable.ic_symbol_95, R.drawable.ic_symbol_96, R.drawable.ic_symbol_97, R.drawable.ic_symbol_98, R.drawable.ic_symbol_99, R.drawable.ic_symbol_100, 210, 211, 212, R.drawable.ic_symbol_76, R.drawable.ic_symbol_77, R.drawable.ic_symbol_123, R.drawable.ic_symbol_101, R.drawable.ic_symbol_102, R.drawable.ic_symbol_103, R.drawable.ic_symbol_104, R.drawable.ic_symbol_105, R.drawable.ic_symbol_106, R.drawable.ic_symbol_107, R.drawable.ic_symbol_61, R.drawable.ic_symbol_108, R.drawable.ic_symbol_48, R.drawable.ic_symbol_109, 227, 228, 229, 231, 232, 233, 232, 233, 234, 235, 236, 237, 238, 239, R.drawable.ic_symbol_110, R.drawable.ic_symbol_111, 242, 243, 244, 245, 246, 247, 248, 249, 250, 251, 252, 253, 254, 255, 256, 257, 258, 259, 260, 261, 262, 263, 264, 265, 266, 267, 268, 269, 270, 271, 272, 273, 274, 275, 276, 277, 278, 279, 280, 281, 282, 283, 284, 285, 286, 287, 288, 289, 290, 291, 292, 293, 294, 295, 296, 297, 298, 299, R.drawable.ic_symbol_112, R.drawable.ic_symbol_113, R.drawable.ic_symbol_114, R.drawable.ic_symbol_115, 304, 305, 306, 307, 308, 309, 310, R.drawable.ic_symbol_116, R.drawable.ic_symbol_117, R.drawable.ic_symbol_118, 314, 315, R.drawable.ic_symbol_119, R.drawable.ic_symbol_120, R.drawable.ic_symbol_121, R.drawable.ic_symbol_122, 320, 321, 322, 323, 324, 325, 326, 327, 328, 329, 330, 331, 332, 333, 334, 335, 336, 337, 338, 339, 340, 341, 342, 343, 344, 345, 346, 347, 348, 349, 350, 351, 352, 353, 354, 355, 356, 357, 358, 359, 360, 361, 362, 363, 364, 365, 366, 367, 368, 369, 370, 371, 372, 373, 374, 375, 376, 377, 378, 379, 380, 381, 382, 383, 384, 385, 386, 387, 388, 389, 390, 391, 392, 393, 394, 395, 396, 397, 398, 399, 400, 301, 302, 403, 404, 405, 406, 407, 408, 409, 410, 411, 412, 413, 414, 415, 416, 417, 418, 419, 420, 421, 422, 423, 424, 425, 426, 427};
    int[] images_gujarati = {0, R.drawable.ic_symbol_2, R.drawable.ic_symbol_1, R.drawable.ic_symbol_56, R.drawable.ic_symbol_42, R.drawable.ic_symbol_43, R.drawable.ic_symbol_40, R.drawable.ic_symbol_39, R.drawable.ic_symbol_10, R.drawable.ic_symbol_38, R.drawable.ic_symbol_12, R.drawable.ic_symbol_11, R.drawable.ic_symbol_13, R.drawable.ic_symbol_18, R.drawable.ic_symbol_77, R.drawable.ic_symbol_32, R.drawable.ic_symbol_33, R.drawable.ic_symbol_31, R.drawable.ic_symbol_30, R.drawable.ic_symbol_72, R.drawable.ic_symbol_8, R.drawable.ic_symbol_23, R.drawable.ic_symbol_22, R.drawable.ic_symbol_16, R.drawable.ic_symbol_15, R.drawable.ic_symbol_27, R.drawable.ic_symbol_17, R.drawable.ic_symbol_7, R.drawable.ic_symbol_35, R.drawable.ic_symbol_46, R.drawable.ic_symbol_37, R.drawable.ic_symbol_34, R.drawable.ic_symbol_80, R.drawable.ic_symbol_81, R.drawable.ic_symbol_49, R.drawable.ic_symbol_50, R.drawable.ic_symbol_70, R.drawable.ic_symbol_19, R.drawable.ic_symbol_76, R.drawable.ic_symbol_73, R.drawable.ic_symbol_134, R.drawable.ic_symbol_71, R.drawable.ic_symbol_51, R.drawable.ic_symbol_14, R.drawable.ic_symbol_3, R.drawable.ic_symbol_4, R.drawable.ic_symbol_5, R.drawable.ic_symbol_29, R.drawable.ic_symbol_9, R.drawable.ic_symbol_6, R.drawable.ic_symbol_24, R.drawable.ic_symbol_75, R.drawable.ic_symbol_79, R.drawable.ic_symbol_45, R.drawable.ic_symbol_20, R.drawable.ic_symbol_74, R.drawable.ic_symbol_47, R.drawable.ic_symbol_55, R.drawable.ic_symbol_54, R.drawable.ic_symbol_41, R.drawable.ic_symbol_21, R.drawable.ic_symbol_69, R.drawable.ic_symbol_96, R.drawable.ic_symbol_48, R.drawable.ic_symbol_52, R.drawable.ic_symbol_44, R.drawable.ic_symbol_57, R.drawable.ic_symbol_61, R.drawable.ic_symbol_60, R.drawable.ic_symbol_59, R.drawable.ic_symbol_58, R.drawable.ic_symbol_85, R.drawable.ic_symbol_26, R.drawable.ic_symbol_25, R.drawable.ic_symbol_66, R.drawable.ic_symbol_67, R.drawable.ic_symbol_65, R.drawable.ic_symbol_63, R.drawable.ic_symbol_64, R.drawable.ic_symbol_204, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99, 100, 43, 39, 46, 47, 48, 49, 70, 91, 92, 93, 94, 96, 100, 101, 77, 115, 114, 56, 119, 120, 121, 122, 123, 124, 125, 126, 127, 128, 129, 130, 131, 132, 133, 134, 133, 136, 137, 138, 139, 140, 141, 142, 143, 144, 145, 146, 147, 148, 149, 150, 151, 152, 153, 154, 155, 156, 157, 158, 159, 160, 161, 162, 163, 164, 165, 166, 167, 168, 169, 170, 171, 172, 173, 174, 175, 176, 177, 178, 179, 180, 181, 182, 183, 184, 185, 186, 187, 188, 189, 190, 191, 192, 193, 194, 195, 196, 197, 198, 199, 200};
    int[] images_hindi = {1, 2, R.drawable.ic_symbol_1, 4, R.drawable.ic_symbol_70, 6, R.drawable.ic_symbol_3, 8, R.drawable.ic_symbol_81, 10, R.drawable.ic_symbol_8, 12, R.drawable.ic_symbol_6, 14, R.drawable.ic_symbol_7, 16, R.drawable.ic_symbol_72, 18, R.drawable.ic_symbol_9, 20, R.drawable.ic_symbol_10, 22, R.drawable.ic_symbol_76, 24, R.drawable.ic_symbol_78, 26, R.drawable.ic_symbol_75, 28, R.drawable.ic_symbol_11, 30, R.drawable.ic_symbol_12, 32, R.drawable.ic_symbol_84, 34, R.drawable.ic_symbol_14, 36, R.drawable.ic_symbol_15, 38, R.drawable.ic_symbol_4, 40, R.drawable.ic_symbol_71, 42, R.drawable.ic_symbol_17, 44, R.drawable.ic_symbol_85, 46, R.drawable.ic_symbol_69, 48, R.drawable.ic_symbol_86, 50, R.drawable.ic_symbol_21, 52, R.drawable.ic_symbol_22, 54, 55, R.drawable.ic_symbol_24, 57, R.drawable.ic_symbol_25, 59, R.drawable.ic_symbol_26, 61, R.drawable.ic_symbol_87, 63, R.drawable.ic_symbol_88, 65, R.drawable.ic_symbol_19, 67, R.drawable.ic_symbol_20, 69, R.drawable.ic_symbol_16, 71, R.drawable.ic_symbol_2, 73, R.drawable.ic_symbol_5, 75, R.drawable.ic_symbol_29, 77, R.drawable.ic_symbol_30, 79, R.drawable.ic_symbol_31, R.drawable.ic_symbol_32, 82, R.drawable.ic_symbol_33, 84, R.drawable.ic_symbol_89, R.drawable.ic_symbol_18, 87, R.drawable.ic_symbol_90, 89, R.drawable.ic_symbol_37, 91, R.drawable.ic_symbol_38, 93, R.drawable.ic_symbol_79, 95, R.drawable.ic_symbol_40, 97, R.drawable.ic_symbol_39, 99, R.drawable.ic_symbol_34, 101, R.drawable.ic_symbol_27, 103, R.drawable.ic_symbol_41, 105, R.drawable.ic_symbol_42, 107, R.drawable.ic_symbol_43, 109, R.drawable.ic_symbol_44, 111, R.drawable.ic_symbol_45, 113, R.drawable.ic_symbol_46, 115, R.drawable.ic_symbol_47, 117, R.drawable.ic_symbol_56, R.drawable.ic_symbol_49, 120, R.drawable.ic_symbol_50, 122, R.drawable.ic_symbol_51, 124, R.drawable.ic_symbol_52, 126, R.drawable.ic_symbol_53, 128, R.drawable.ic_symbol_54, 130, R.drawable.ic_symbol_55, R.drawable.ic_symbol_80, 133, R.drawable.ic_symbol_57, 133, R.drawable.ic_symbol_58, 137, R.drawable.ic_symbol_60, 139, R.drawable.ic_symbol_59, 141, R.drawable.ic_symbol_63, 143, R.drawable.ic_symbol_64, 145, R.drawable.ic_symbol_65, 147, R.drawable.ic_symbol_66, 149, R.drawable._symbol_91, 151, R.drawable.ic_symbol_92, 153, R.drawable.ic_symbol_93, 155, 156, 157, 158, 159, 160, 161, 162, 163, 164, 165, 166, 167, 168, 169, 170, 171, 172, 173, 174, 175, 176, 177, 178, 1, 180, 181, 182, 183, 184, 185, 186, 187, 188, 189, 190, 191, 192, 193, 194, 195, 196, 197, 198, 199, R.drawable.ic_symbol_74, R.drawable.ic_symbol_94, 202, 203, R.drawable.ic_symbol_95, R.drawable.ic_symbol_96, R.drawable.ic_symbol_97, R.drawable.ic_symbol_98, R.drawable.ic_symbol_99, R.drawable.ic_symbol_100, 210, 211, 212, R.drawable.ic_symbol_76, R.drawable.ic_symbol_77, R.drawable.ic_symbol_123, R.drawable.ic_symbol_101, R.drawable.ic_symbol_102, R.drawable.ic_symbol_103, R.drawable.ic_symbol_104, R.drawable.ic_symbol_105, R.drawable.ic_symbol_106, R.drawable.ic_symbol_107, R.drawable.ic_symbol_61, R.drawable.ic_symbol_108, R.drawable.ic_symbol_48, R.drawable.ic_symbol_109, 227, 228, 229, 231, 232, 233, 232, 233, 234, 235, 236, 237, 238, 239, R.drawable.ic_symbol_110, R.drawable.ic_symbol_111, 242, 243, 244, 245, 246, 247, 248, 249, 250, 251, 252, 253, 254, 255, 256, 257, 258, 259, 260, 261, 262, 263, 264, 265, 266, 267, 268, 269, 270, 271, 272, 273, 274, 275, 276, 277, 278, 279, 280, 281, 282, 283, 284, 285, 286, 287, 288, 289, 290, 291, 292, 293, 294, 295, 296, 297, 298, 299, R.drawable.ic_symbol_112, R.drawable.ic_symbol_113, R.drawable.ic_symbol_114, R.drawable.ic_symbol_115, 304, 305, 306, 307, 308, 309, 310, R.drawable.ic_symbol_116, R.drawable.ic_symbol_117, R.drawable.ic_symbol_118, 314, 315, R.drawable.ic_symbol_119, R.drawable.ic_symbol_120, R.drawable.ic_symbol_121, R.drawable.ic_symbol_122, 320, 321, 322, 323, 324, 325, 326, 327, 328, 329, 330, 331, 332, 333, 334, 335, 336, 337, 338, 339, 340, 341, 342, 343, 344, 345, 346, 347, 348, 349, 350, 351, 352, 353, 354, 355, 356, 357, 358, 359, 360, 361, 362, 363, 364, 365, 366, 367, 368, 369, 370, 371, 372, 373, 374, 375, 376, 377, 378, 379, 380, 381, 382, 383, 384, 385, 386, 387, 388, 389, 390, 391, 392, 393, 394, 395, 396, 397, 398, 399, 400, 301, 302, 403, 404, 405, 406, 407, 408, 409, 410, 411, 412, 413, 414, 415, 416, 417, 418, 419, 420, 421, 422, 423, 424, 425, 426, 427};
    int negative = 0;
    String nophoto = "nophoto";
    ArrayList<Integer> numbers = new ArrayList<>();
    String photo = "photo";
    int positive = 0;
    int questionId = 0;
    final CounterClass timer = new CounterClass(31000, 1000);
    private Dialog wrongLimitDialog;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setStatusBarColor(Color.parseColor("#1E40AF"));
        setContentView(R.layout.task_activity_quizes);

        ((ImageView) findViewById(R.id.iv_back)).setOnClickListener(view -> onBackPressed());

        this.str_language = getIntent().getStringExtra("language");
        if (this.str_language == null || this.str_language.isEmpty()) {
            this.str_language = new Task_PreferenceClass(this).getDataType("user_selected_language", "gujarati");
        }
        Log.d("R_Quiz", "Language is = " + this.str_language);

        android.widget.RelativeLayout rl_ad = findViewById(R.id.rl_ad);
        if (rl_ad != null) {
            com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc =
                    com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(this);

            if (!rc.isBannerAdEnabled(this)) {
                rl_ad.removeAllViews();
                rl_ad.setVisibility(android.view.View.GONE);
            } else if (rc.isCollapsibleBannerEnabled(this)) {
                // Collapsible Banner requested in JSON -> Only Collapsible Banner loads and requests!
                com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_LoadAds.loadCollapsibleBanner(this, "bottom", rl_ad);
            } else {
                // Standard Banner requested in JSON -> Only Standard Banner loads and requests!
                com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_LoadAds.loadAdmobBannerAd(this, rl_ad);
            }
        }

        // Ensure free daily attempt is marked as used if this exam was the free one
        if (com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_ExamDailyLimitManager.canTakeFreeExam(this)) {
            com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_ExamDailyLimitManager.recordFreeExamUsed(this);
        }

        // Preload rewarded video ad for results screen / next attempt

        if (this.str_language.equalsIgnoreCase("gujarati")) {
            this.images = this.images_gujarati;
        } else if (this.str_language.equalsIgnoreCase("hindi") || this.str_language.equalsIgnoreCase("marathi")
                || this.str_language.equalsIgnoreCase("kannada") || this.str_language.equalsIgnoreCase("telugu")
                || this.str_language.equalsIgnoreCase("tamil")) {
            this.images = this.images_hindi;
        } else {
            this.images = this.images_english;
        }

        this.tvTimer = findViewById(R.id.tvTimer);
        this.tvPositive = findViewById(R.id.tvPositive);
        this.tvNegative = findViewById(R.id.tvNegative);
        this.ivImage = findViewById(R.id.ivImage);
        this.tvQuestion = findViewById(R.id.tvQuestion);
        this.radioButton3 = findViewById(R.id.radioButton3);
        this.radioButton = findViewById(R.id.radioButton);
        this.radioButton2 = findViewById(R.id.radioButton2);
        this.rgChoice = findViewById(R.id.rgChoice);
        this.btnNext = findViewById(R.id.btnNext);
        Task_AnimationHelper.applyTouchFeedback(this.btnNext);
        Task_AnimationHelper.applyTouchFeedback(this.radioButton);
        Task_AnimationHelper.applyTouchFeedback(this.radioButton2);
        Task_AnimationHelper.applyTouchFeedback(this.radioButton3);

        if (this.str_language.equalsIgnoreCase("gujarati")) {
            this.btnNext.setText("આગળ");
        } else if (this.str_language.equalsIgnoreCase("hindi")) {
            this.btnNext.setText("आगे");
        } else if (this.str_language.equalsIgnoreCase("marathi")) {
            this.btnNext.setText("पुढे");
        } else if (this.str_language.equalsIgnoreCase("kannada")) {
            this.btnNext.setText("ಮುಂದೆ");
        } else if (this.str_language.equalsIgnoreCase("telugu")) {
            this.btnNext.setText("తర్వాత");
        } else if (this.str_language.equalsIgnoreCase("tamil")) {
            this.btnNext.setText("அடுத்து");
        } else {
            this.btnNext.setText("Next");
        }

        this.myAnsList = new ArrayList<>();
        ArrayList<Task_QueConstructor> allQuestions2 = new Task_DBHandler(this).getAllQuestions2();
        this.quesList = allQuestions2;
        Collections.shuffle(allQuestions2);
        this.currentquestion = this.quesList.get(this.questionId);
        setQuestionsView();
        curr();
        this.timer.start();
        ButtonEnable();

        this.btnNext.setOnClickListener(view -> {
            Task_AnimationHelper.performClickPunch(view);
            Task_QuizActivity.this.timer.cancel();
            Task_QuizActivity.this.tvTimer.setText("");
            Task_QuizActivity m_rtoQuizes = Task_QuizActivity.this;
            m_rtoQuizes.rgChoice = (RadioGroup) m_rtoQuizes.findViewById(R.id.rgChoice);
            RadioButton selectedRb = (RadioButton) m_rtoQuizes.findViewById(m_rtoQuizes.rgChoice.getCheckedRadioButtonId());

            if (selectedRb != null) {
                String chosenAns = selectedRb.getText() != null ? selectedRb.getText().toString().trim() : "";
                String targetAns = Task_QuizActivity.this.currentquestion.getAnswer() != null ? Task_QuizActivity.this.currentquestion.getAnswer().trim() : "";
                Task_QuizActivity.this.myAnsList.add("" + selectedRb.getText());
                boolean isCorrectOption = !chosenAns.isEmpty() && chosenAns.equalsIgnoreCase(targetAns);
                Task_AnalyticsManager.getInstance(Task_QuizActivity.this).trackQuizOptionSelected(Task_QuizActivity.this.f16k, isCorrectOption);
                if (isCorrectOption) {
                    Task_MistakesManager.removeMistake(Task_QuizActivity.this, Task_QuizActivity.this.str_language, Task_QuizActivity.this.currentquestion.getId());
                    Task_QuizActivity.this.Score++;
                    Task_QuizActivity.this.positive++;
                    Task_QuizActivity.this.tvPositive.setText("" + Task_QuizActivity.this.positive);
                    Task_AnimationHelper.animatePop(Task_QuizActivity.this.tvPositive);
                } else {
                    Task_MistakesManager.recordMistake(Task_QuizActivity.this, Task_QuizActivity.this.str_language, Task_QuizActivity.this.currentquestion.getId());
                    Task_QuizActivity.this.negative++;
                    Task_QuizActivity.this.tvNegative.setText("" + Task_QuizActivity.this.negative);
                    Task_AnimationHelper.animatePop(Task_QuizActivity.this.tvNegative);
                }
            } else {
                if (Task_QuizActivity.this.str_language.equalsIgnoreCase("gujarati")) {
                    Task_QuizActivity.this.myAnsList.add("તમે આ પ્રશ્નનો જવાબ આપ્યો નથી");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("hindi")) {
                    Task_QuizActivity.this.myAnsList.add("आपने इस प्रश्न का उत्तर नहीं दिया है");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("kannada")) {
                    Task_QuizActivity.this.myAnsList.add("ನೀವು ಈ ಪ್ರಶ್ನೆಗೆ ಉತ್ತರಿಸಿಲ್ಲ");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("telugu")) {
                    Task_QuizActivity.this.myAnsList.add("మీరు ఈ ప్రశ్నకు సమాధానం ఇవ్వలేదు");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("tamil")) {
                    Task_QuizActivity.this.myAnsList.add("நீங்கள் இந்தக் கேள்விக்கு பதிலளிக்கவில்லை");
                } else {
                    Task_QuizActivity.this.myAnsList.add("You have not answered this question");
                }
                Task_MistakesManager.recordMistake(Task_QuizActivity.this, Task_QuizActivity.this.str_language, Task_QuizActivity.this.currentquestion.getId());
                Task_QuizActivity.this.negative++;
                Task_QuizActivity.this.tvNegative.setText("" + Task_QuizActivity.this.negative);
            }

            // Check if exam is finished or 2 wrong answers reached
            if (Task_QuizActivity.this.Score >= PASSING_SCORE) {
                Task_QuizActivity.this.finishQuiz();
            } else if (Task_QuizActivity.this.isRetryRewardGateActive() && Task_QuizActivity.this.negative >= 2) {
                Task_QuizActivity.this.showWrongLimitRewardDialog();
            } else if (Task_QuizActivity.this.f16k >= TOTAL_EXAM_QUESTIONS || Task_QuizActivity.this.questionId >= Task_QuizActivity.this.quesList.size()) {
                Task_QuizActivity.this.finishQuiz();
            } else {
                Task_QuizActivity.this.loadNextQuestion();
            }
        });
    }

    private void finishQuiz() {
        this.timer.cancel();
        proceedToResult();
    }

    private void proceedToResult() {
        double percentage = (this.Score / (double) TOTAL_EXAM_QUESTIONS) * 100.0;
        boolean isPassed = this.Score >= PASSING_SCORE;
        Task_AnalyticsManager.getInstance(this).trackQuizCompleted(this.Score, TOTAL_EXAM_QUESTIONS, percentage, isPassed);

        // Store latest Mock Test performance for Home Screen Readiness Meter
        Task_PreferenceClass pref = new Task_PreferenceClass(this);
        int percentInt = (int) Math.round(percentage);
        pref.setInt("latest_mock_score", this.Score);
        pref.setInt("latest_mock_total", TOTAL_EXAM_QUESTIONS);
        pref.setInt("latest_mock_percentage", percentInt);
        int prevTests = pref.getInt("total_mock_tests_taken", 0);
        pref.setInt("total_mock_tests_taken", prevTests + 1);
        int bestPercent = pref.getInt("best_mock_percentage", 0);
        if (percentInt > bestPercent) {
            pref.setInt("best_mock_percentage", percentInt);
        }
        if (this.str_language != null && !this.str_language.trim().isEmpty()) {
            pref.setDataType("user_selected_language", this.str_language.toLowerCase().trim());
        }
        Intent intent = new Intent(Task_QuizActivity.this, Task_ResultActivity.class);
        Bundle bundle = new Bundle();
        bundle.putInt("score", this.Score);
        bundle.putStringArrayList("questionnumbers", this.QuestionNumbers);
        bundle.putStringArrayList("myanswer", this.myAnsList);
        bundle.putStringArrayList("Correct", this.Correctans);
        bundle.putIntegerArrayList("Image", this.image);
        bundle.putIntegerArrayList("Numbers", this.numbers);
        bundle.putStringArrayList("photo", this.Photo);
        bundle.putString("language", this.str_language);
        intent.putExtras(bundle);
        startActivity(intent);
        finish();
    }

    public class CounterClass extends CountDownTimer {
        public CounterClass(long j, long j2) {
            super(j, j2);
        }

        @Override
        public void onTick(long j) {
            TextView textView = Task_QuizActivity.this.tvTimer;
            long secondsLeft = java.util.concurrent.TimeUnit.MILLISECONDS.toSeconds(j) - java.util.concurrent.TimeUnit.MINUTES.toSeconds(java.util.concurrent.TimeUnit.MILLISECONDS.toMinutes(j));
            textView.setText(String.format("%02ds", secondsLeft));

            if (secondsLeft <= 5 && secondsLeft > 0) {
                textView.setTextColor(android.graphics.Color.parseColor("#FF4444"));
                android.widget.LinearLayout ll_timer = findViewById(R.id.ll_timer);
                if (ll_timer != null) {
                    ll_timer.animate().scaleX(1.15f).scaleY(1.15f).setDuration(250).withEndAction(() -> {
                        ll_timer.animate().scaleX(1.0f).scaleY(1.0f).setDuration(250).start();
                    }).start();
                }
            } else {
                textView.setTextColor(android.graphics.Color.WHITE);
                android.widget.LinearLayout ll_timer = findViewById(R.id.ll_timer);
                if (ll_timer != null) {
                    ll_timer.setScaleX(1.0f);
                    ll_timer.setScaleY(1.0f);
                }
            }
        }

        @Override
        public void onFinish() {
            // If already at 15th question, show Exam Over dialog and finish
            if (Task_QuizActivity.this.f16k >= TOTAL_EXAM_QUESTIONS || Task_QuizActivity.this.questionId >= Task_QuizActivity.this.quesList.size() || Task_QuizActivity.this.Score >= PASSING_SCORE) {
                final Dialog dialog2 = new Dialog(Task_QuizActivity.this);
                dialog2.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog2.setContentView(R.layout.task_dialog_exam_over);
                if (dialog2.getWindow() != null) {
                    dialog2.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    dialog2.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                }
                dialog2.setCanceledOnTouchOutside(false);
                dialog2.setCancelable(false);
                dialog2.show();

                TextView textView3 = dialog2.findViewById(R.id.tv_header);
                TextView textView4 = dialog2.findViewById(R.id.tv_sub_text);
                Button button2 = dialog2.findViewById(R.id.btn_dia_next);

                if (Task_QuizActivity.this.str_language.equalsIgnoreCase("gujarati")) {
                    textView3.setText("પરીક્ષા પૂર્ણ થઈ!");
                    textView4.setText("તમે તમામ 15 પ્રશ્નો પૂર્ણ કરી લીધા છે.\nપરિણામ જોવા માટે નીચે ક્લિક કરો.");
                    button2.setText("પરિણામ જુઓ");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("hindi")) {
                    textView3.setText("परीक्षा समाप्त!");
                    textView4.setText("आपने सभी 15 प्रश्न पूरे कर लिए हैं।\nपरिणाम देखने के लिए नीचे क्लिक करें।");
                    button2.setText("परिणाम देखें");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("kannada")) {
                    textView3.setText("ಪರೀಕ್ಷೆ ಪೂರ್ಣಗೊಂಡಿದೆ!");
                    textView4.setText("ನೀವು ಎಲ್ಲಾ 15 ಪ್ರಶ್ನೆಗಳನ್ನು ಪೂರ್ಣಗೊಳಿಸಿದ್ದೀರಿ.\nಫಲಿತಾಂಶ ನೋಡಲು ಕೆಳಗೆ ಕ್ಲಿಕ್ ಮಾಡಿ.");
                    button2.setText("ಫಲಿತಾಂಶ ನೋಡಿ");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("telugu")) {
                    textView3.setText("పరీక్ష పూర్తయింది!");
                    textView4.setText("మీరు మొత్తం 15 ప్రశ్నలను పూర్తి చేశారు.\nఫలితం చూడటానికి క్రింద క్లిక్ చేయండి.");
                    button2.setText("ఫలితాలు చూడండి");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("tamil")) {
                    textView3.setText("தேர்வு முடிந்தது!");
                    textView4.setText("நீங்கள் அனைத்து 15 கேள்விகளையும் முடித்துவிட்டீர்கள்.\nமுடிவைக் காண கீழே கிளிக் செய்யவும்.");
                    button2.setText("முடிவுகளைக் காண்க");
                } else {
                    textView3.setText("Exam Completed!");
                    textView4.setText("You have finished all 15 questions.\nTap below to view your test result.");
                    button2.setText("View Result");
                }

                button2.setOnClickListener(view -> {
                    String str;
                    if (Task_QuizActivity.this.str_language.equalsIgnoreCase("gujarati")) {
                        str = "તમે આ પ્રશ્નનો જવાબ આપ્યો નથી";
                    } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("hindi")) {
                        str = "आपने इस प्रश्न का उत्तर नहीं दिया है";
                    } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("marathi")) {
                        str = "तुम्ही या प्रश्नाचे उत्तर दिलेले नाही";
                    } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("kannada")) {
                        str = "ನೀವು ಈ ಪ್ರಶ್ನೆಗೆ ಉತ್ತರಿಸಿಲ್ಲ";
                    } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("telugu")) {
                        str = "మీరు ఈ ప్రశ్నకు సమాధానం ఇవ్వలేదు";
                    } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("tamil")) {
                        str = "இந்த கேள்விக்கு நீங்கள் பதிலளிக்கவில்லை";
                    } else {
                        str = "You have not answered this question";
                    }
                    Task_MistakesManager.recordMistake(Task_QuizActivity.this, Task_QuizActivity.this.str_language, Task_QuizActivity.this.currentquestion.getId());
                    Task_QuizActivity.this.myAnsList.add(str);
                    dialog2.cancel();
                    finishQuiz();
                });
            } else {
                // Shake effect and Vibration
                android.os.Vibrator vibrator = (android.os.Vibrator) Task_QuizActivity.this.getSystemService(android.content.Context.VIBRATOR_SERVICE);
                if (vibrator != null) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        vibrator.vibrate(android.os.VibrationEffect.createOneShot(300, android.os.VibrationEffect.DEFAULT_AMPLITUDE));
                    } else {
                        vibrator.vibrate(300);
                    }
                }
                android.view.View rootView = Task_QuizActivity.this.findViewById(android.R.id.content);
                if (rootView != null) {
                    android.view.animation.Animation shake = android.view.animation.AnimationUtils.loadAnimation(Task_QuizActivity.this, com.vehicle.information.trending.rtoexam.rto.R.anim.task_shake);
                    rootView.startAnimation(shake);
                }

                // Show Time Over dialog and proceed to next question
                final Dialog dialog = new Dialog(Task_QuizActivity.this);
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.setContentView(R.layout.task_dialog_exam_time_over);
                if (dialog.getWindow() != null) {
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                }
                dialog.setCanceledOnTouchOutside(false);
                dialog.setCancelable(false);
                dialog.show();

                TextView textView = dialog.findViewById(R.id.tv_header);
                TextView textView2 = dialog.findViewById(R.id.tv_sub_text);
                Button button = dialog.findViewById(R.id.btn_dia_next);

                if (Task_QuizActivity.this.str_language.equalsIgnoreCase("gujarati")) {
                    textView.setText("સમય પુરો!");
                    textView2.setText("આ પ્રશ્ન માટે 30 સેકન્ડ પૂર્ણ થઈ ગયા છે.\nઆગળનો પ્રશ્ન જોવા માટે નીચે ક્લિક કરો.");
                    button.setText("આગળનો પ્રશ્ન");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("hindi")) {
                    textView.setText("समय समाप्त!");
                    textView2.setText("इस प्रश्न के लिए 30 सेकंड समाप्त हो गए हैं।\nअगला प्रश्न देखने के लिए नीचे क्लिक करें।");
                    button.setText("अगला सवाल");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("marathi")) {
                    textView.setText("वेळ संपली!");
                    textView2.setText("या प्रश्नासाठी ३० सेकंद संपले आहेत।\nपुढील प्रश्न पाहण्यासाठी खाली टॅप करा.");
                    button.setText("पुढील प्रश्न");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("kannada")) {
                    textView.setText("ಸಮಯ ಮುಗಿದಿದೆ!");
                    textView2.setText("ಈ ಪ್ರಶ್ನೆಗೆ 30 ಸೆಕೆಂಡುಗಳು ಮುಗಿದಿವೆ.\nಮುಂದಿನ ಪ್ರಶ್ನೆಗೆ ಹೋಗಲು ಕೆಳಗೆ ಕ್ಲಿಕ್ ಮಾಡಿ.");
                    button.setText("ಮುಂದಿನ ಪ್ರಶ್ನೆ");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("telugu")) {
                    textView.setText("సమయం ముగిసింది!");
                    textView2.setText("ఈ ప్రశ్నకు 30 సెకన్లు పూర్తయ్యాయి.\nతదుపరి ప్రశ్నకు వెళ్ళడానికి క్రింద క్లిక్ చేయండి.");
                    button.setText("తదుపరి ప్రశ్న");
                } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("tamil")) {
                    textView.setText("நேரம் முடிந்தது!");
                    textView2.setText("இந்தக் கேள்விக்கான 30 வினாடிகள் முடிந்துவிட்டன.\nஅடுத்த கேள்விக்குச் செல்ல கீழே கிளிக் செய்யவும்.");
                    button.setText("அடுத்த கேள்வி");
                } else {
                    textView.setText("Time Over!");
                    textView2.setText("30 seconds have passed for this question.\nTap below to proceed to the next question.");
                    button.setText("Next Question");
                }

                button.setOnClickListener(view -> {
                    String str;
                    if (Task_QuizActivity.this.str_language.equalsIgnoreCase("gujarati")) {
                        str = "તમે આ પ્રશ્નનો જવાબ આપ્યો નથી";
                    } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("hindi")) {
                        str = "आपने इस प्रश्न का उत्तर नहीं दिया है";
                    } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("marathi")) {
                        str = "तुम्ही या प्रश्नाचे उत्तर दिलेले नाही";
                    } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("kannada")) {
                        str = "ನೀವು ಈ ಪ್ರಶ್ನೆಗೆ ಉತ್ತರಿಸಿಲ್ಲ";
                    } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("telugu")) {
                        str = "మీరు ఈ ప్రశ్నకు సమాధానం ఇవ్వలేదు";
                    } else if (Task_QuizActivity.this.str_language.equalsIgnoreCase("tamil")) {
                        str = "இந்த கேள்விக்கு நீங்கள் பதிலளிக்கவில்லை";
                    } else {
                        str = "You have not answered this question";
                    }

                    Task_MistakesManager.recordMistake(Task_QuizActivity.this, Task_QuizActivity.this.str_language, Task_QuizActivity.this.currentquestion.getId());
                    Task_QuizActivity.this.myAnsList.add(str);
                    Task_QuizActivity.this.tvTimer.setText("");
                    Task_QuizActivity.this.negative++;
                    Task_QuizActivity.this.tvNegative.setText("" + Task_QuizActivity.this.negative);

                    dialog.cancel();

                    if (Task_QuizActivity.this.Score >= PASSING_SCORE) {
                        Task_QuizActivity.this.finishQuiz();
                    } else if (Task_QuizActivity.this.isRetryRewardGateActive() && Task_QuizActivity.this.negative >= 2) {
                        Task_QuizActivity.this.showWrongLimitRewardDialog();
                    } else if (Task_QuizActivity.this.f16k >= TOTAL_EXAM_QUESTIONS || Task_QuizActivity.this.questionId >= Task_QuizActivity.this.quesList.size()) {
                        Task_QuizActivity.this.finishQuiz();
                    } else {
                        Task_QuizActivity.this.loadNextQuestion();
                    }
                });
            }
        }
    }

    public void curr() {
        int id = this.currentquestion.getId();
        this.curr = id;
        this.array.add(Integer.valueOf(id));
    }

    public void ButtonEnable() {
        RadioGroup radioGroup = findViewById(R.id.rgChoice);
        this.rgChoice = radioGroup;
        radioGroup.setOnCheckedChangeListener((radioGroup2, i) -> {
            if (Task_QuizActivity.this.radioButton.isChecked() ||
                Task_QuizActivity.this.radioButton2.isChecked() ||
                Task_QuizActivity.this.radioButton3.isChecked()) {
                Task_QuizActivity.this.btnNext.setEnabled(true);
            }
        });
    }

    public void setQuestionsView() {
        this.radioButton.setChecked(false);
        this.radioButton2.setChecked(false);
        this.radioButton3.setChecked(false);
        this.radioButton.jumpDrawablesToCurrentState();
        this.radioButton2.jumpDrawablesToCurrentState();
        this.radioButton3.jumpDrawablesToCurrentState();
        this.radioButton.clearFocus();
        this.radioButton2.clearFocus();
        this.radioButton3.clearFocus();
        this.f16k++;
        this.answeredquestno = this.questionId + 1;

        TextView tvQuestionBadge = findViewById(R.id.tv_question_badge);
        TextView tvOptionsTitle = findViewById(R.id.tv_options_title);
        TextView tvHeaderTitle = findViewById(R.id.tv_header_title);

        if (this.str_language.equalsIgnoreCase("gujarati")) {
            this.btnNext.setText("આગળ");
            if (tvHeaderTitle != null) tvHeaderTitle.setText("RTO પરીક્ષા");
            if (tvQuestionBadge != null) tvQuestionBadge.setText("પ્રશ્ન " + this.f16k + " / " + TOTAL_EXAM_QUESTIONS);
            if (tvOptionsTitle != null) tvOptionsTitle.setText("યોગ્ય વિકલ્પ પસંદ કરો:");
        } else if (this.str_language.equalsIgnoreCase("hindi")) {
            this.btnNext.setText("आगे");
            if (tvHeaderTitle != null) tvHeaderTitle.setText("RTO परीक्षा");
            if (tvQuestionBadge != null) tvQuestionBadge.setText("प्रश्न " + this.f16k + " / " + TOTAL_EXAM_QUESTIONS);
            if (tvOptionsTitle != null) tvOptionsTitle.setText("सही विकल्प चुनें:");
        } else if (this.str_language.equalsIgnoreCase("marathi")) {
            this.btnNext.setText("पुढे");
            if (tvHeaderTitle != null) tvHeaderTitle.setText("RTO परीक्षा");
            if (tvQuestionBadge != null) tvQuestionBadge.setText("प्रश्न " + this.f16k + " / " + TOTAL_EXAM_QUESTIONS);
            if (tvOptionsTitle != null) tvOptionsTitle.setText("योग्य पर्याय निवडा:");
        } else if (this.str_language.equalsIgnoreCase("kannada")) {
            this.btnNext.setText("ಮುಂದೆ");
            if (tvHeaderTitle != null) tvHeaderTitle.setText("RTO ಪರೀಕ್ಷೆ");
            if (tvQuestionBadge != null) tvQuestionBadge.setText("ಪ್ರಶ್ನೆ " + this.f16k + " / " + TOTAL_EXAM_QUESTIONS);
            if (tvOptionsTitle != null) tvOptionsTitle.setText("ಸರಿಯಾದ ಆಯ್ಕೆಯನ್ನು ಆರಿಸಿ:");
        } else if (this.str_language.equalsIgnoreCase("telugu")) {
            this.btnNext.setText("తర్వాత");
            if (tvHeaderTitle != null) tvHeaderTitle.setText("RTO పరీక్ష");
            if (tvQuestionBadge != null) tvQuestionBadge.setText("ప్రశ్న " + this.f16k + " / " + TOTAL_EXAM_QUESTIONS);
            if (tvOptionsTitle != null) tvOptionsTitle.setText("సరైన ఎంపికను ఎంచుకోండి:");
        } else if (this.str_language.equalsIgnoreCase("tamil")) {
            this.btnNext.setText("அடுத்து");
            if (tvHeaderTitle != null) tvHeaderTitle.setText("RTO தேர்வு");
            if (tvQuestionBadge != null) tvQuestionBadge.setText("கேள்வி " + this.f16k + " / " + TOTAL_EXAM_QUESTIONS);
            if (tvOptionsTitle != null) tvOptionsTitle.setText("சரியான விருப்பத்தைத் தேர்ந்தெடுக்கவும்:");
        } else {
            this.btnNext.setText("Next");
            if (tvHeaderTitle != null) tvHeaderTitle.setText("RTO Exam");
            if (tvQuestionBadge != null) tvQuestionBadge.setText("QUESTION " + this.f16k + " / " + TOTAL_EXAM_QUESTIONS);
            if (tvOptionsTitle != null) tvOptionsTitle.setText("Select one option:");
        }

        this.tvQuestion.setText(this.currentquestion.getQuestion());
        this.radioButton.setText(this.currentquestion.getOption1());
        this.radioButton2.setText(this.currentquestion.getOption2());
        this.radioButton3.setText(this.currentquestion.getOption3());

        Task_AnimationHelper.animateSlideInFromRight(this.tvQuestion, 100f, 250, 0);
        if (this.rgChoice != null) {
            Task_AnimationHelper.animateSlideInFromRight(this.rgChoice, 140f, 280, 40);
        }

        this.QuestionNumbers.add("" + this.currentquestion.getQuestion());
        this.Correctans.add("" + this.currentquestion.getAnswer());
        this.Photo.add("" + this.currentquestion.getPhoto());
        int id = this.currentquestion.getId();
        this.curr1 = id;
        this.image.add(Integer.valueOf(id));
        this.numbers.add(Integer.valueOf(this.f16k));

        if (this.photo.equals(this.currentquestion.getPhoto())) {
            loadImage();
        } else {
            View cvImageWrapper = findViewById(R.id.cv_image_wrapper);
            if (cvImageWrapper != null) cvImageWrapper.setVisibility(View.GONE);
            this.ivImage.setVisibility(View.GONE);
        }
        this.questionId++;
    }

    private void loadImage() {
        View cvImageWrapper = findViewById(R.id.cv_image_wrapper);
        try {
            if (currentquestion == null || "nophoto".equalsIgnoreCase(currentquestion.getPhoto())) {
                this.ivImage.setVisibility(View.GONE);
                if (cvImageWrapper != null) cvImageWrapper.setVisibility(View.GONE);
                return;
            }
            int qId = currentquestion.getId();
            int resId = 0;
            if (this.images != null && qId >= 0 && qId < this.images.length) {
                resId = this.images[qId];
            }
            if (resId > 1000) {
                this.ivImage.setImageResource(resId);
                this.ivImage.setVisibility(View.VISIBLE);
                if (cvImageWrapper != null) {
                    cvImageWrapper.setVisibility(View.VISIBLE);
                    Task_AnimationHelper.animateSlideInFromRight(cvImageWrapper, 80f, 240, 20);
                }
            } else {
                this.ivImage.setVisibility(View.GONE);
                if (cvImageWrapper != null) cvImageWrapper.setVisibility(View.GONE);
            }
        } catch (Exception e) {
            this.ivImage.setVisibility(View.GONE);
            if (cvImageWrapper != null) cvImageWrapper.setVisibility(View.GONE);
        }
    }

    @Override
    public void onBackPressed() {
        showExitConfirmationDialog();
    }

    private void showExitConfirmationDialog() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.task_dialog_exit_exam);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.setCanceledOnTouchOutside(true);
        dialog.setCancelable(true);

        TextView tvTitle = dialog.findViewById(R.id.tv_exit_title);
        TextView tvMessage = dialog.findViewById(R.id.tv_exit_message);
        Button btnExit = dialog.findViewById(R.id.btn_confirm_exit);
        Button btnContinue = dialog.findViewById(R.id.btn_cancel_exit);

        if (this.str_language != null && this.str_language.equalsIgnoreCase("gujarati")) {
            tvTitle.setText("પરીક્ષા છોડવી છે?");
            tvMessage.setText("જો તમે અત્યારે બહાર જશો, તો તમારી ચાલુ પરીક્ષા રદ થઈ જશે અને પ્રગતિ સેવ થશે નહીં.");
            btnExit.setText("બહાર નીકળો");
            btnContinue.setText("ચાલુ રાખો");
        } else if (this.str_language != null && this.str_language.equalsIgnoreCase("hindi")) {
            tvTitle.setText("परीक्षा छोड़ना चाहते हैं?");
            tvMessage.setText("यदि आप अभी बाहर निकलते हैं, तो आपकी वर्तमान परीक्षा रद्द हो जाएगी और प्रगति सेव नहीं होगी।");
            btnExit.setText("बाहर निकलें");
            btnContinue.setText("जारी रखें");
        } else if (this.str_language != null && this.str_language.equalsIgnoreCase("marathi")) {
            tvTitle.setText("परीक्षा सोडायची आहे का?");
            tvMessage.setText("तुम्ही अर्धवट परीक्षा सोडल्यास तुमची प्रगती जतन केली जाणार नाही.");
            btnExit.setText("होय, सोडा");
            btnContinue.setText("सुरू ठेवा");
        } else if (this.str_language != null && this.str_language.equalsIgnoreCase("kannada")) {
            tvTitle.setText("ಪರೀಕ್ಷೆಯಿಂದ ಹೊರಹೋಗಲು ಬಯಸುವಿರಾ?");
            tvMessage.setText("ನೀವು ಈಗ ನಿರ್ಗಮಿಸಿದರೆ, ನಿಮ್ಮ ಪ್ರಗತಿಯನ್ನು ಉಳಿಸಲಾಗುವುದಿಲ್ಲ.");
            btnExit.setText("ಹೌದು, ನಿರ್ಗಮಿಸಿ");
            btnContinue.setText("ಮುಂದುವರಿಸಿ");
        } else if (this.str_language != null && this.str_language.equalsIgnoreCase("telugu")) {
            tvTitle.setText("పరీక్ష నుండి నిష్క్రమించాలనుకుంటున్నారా?");
            tvMessage.setText("మీరు ఇప్పుడు నిష్క్రమిస్తే, మీ ప్రస్తుత పరీక్ష పురోగతి కోల్పోతారు.");
            btnExit.setText("నిష్క్రమించు");
            btnContinue.setText("కొనసాగించు");
        } else if (this.str_language != null && this.str_language.equalsIgnoreCase("tamil")) {
            tvTitle.setText("தேர்விலிருந்து வெளியேற விரும்புகிறீர்களா?");
            tvMessage.setText("நீங்கள் இப்போது வெளியேறினால் உங்கள் தேர்வு முன்னேற்றம் சேமிக்கப்படாது.");
            btnExit.setText("வெளியேறு");
            btnContinue.setText("தொடரவும்");
        } else {
            tvTitle.setText("Exit Exam?");
            tvMessage.setText("Are you sure you want to quit? Your current test progress will be lost.");
            btnExit.setText("Exit");
            btnContinue.setText("Continue");
        }

        btnExit.setOnClickListener(v -> {
            dialog.dismiss();
            this.timer.cancel();
            com.vehicle.information.trending.rtoexam.rto.MyApplication.showInterstitialAd(Task_QuizActivity.this, () -> finish());
        });

        btnContinue.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    public void loadNextQuestion() {
        if (this.Score >= PASSING_SCORE || this.f16k >= TOTAL_EXAM_QUESTIONS || this.questionId >= this.quesList.size()) {
            finishQuiz();
            return;
        }
        this.currentquestion = this.quesList.get(this.questionId);
        this.rgChoice.clearCheck();
        setQuestionsView();
        curr();
        this.timer.start();
    }

    public boolean isRetryRewardGateActive() {
        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc =
                com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(this);
        return rc.isRetryQuizRewardAdEnabled();
    }

    public void showWrongLimitRewardDialog() {
        if (isFinishing() || isDestroyed()) return;

        if (!isRetryRewardGateActive()) {
            loadNextQuestion();
            return;
        }

        this.timer.cancel();

        if (this.wrongLimitDialog != null && this.wrongLimitDialog.isShowing()) {
            try {
                this.wrongLimitDialog.dismiss();
            } catch (Exception ignored) {}
        }

        final Dialog dialog = new Dialog(this);
        this.wrongLimitDialog = dialog;
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.task_dialog_wrong_limit_reward);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);

        TextView tvTitle = dialog.findViewById(R.id.tv_wrong_title);
        TextView tvBadge = dialog.findViewById(R.id.tv_wrong_badge);
        TextView tvMessage = dialog.findViewById(R.id.tv_wrong_message);
        Button btnRewardAd = dialog.findViewById(R.id.btn_watch_reward_ad);
        Button btnQuitExam = dialog.findViewById(R.id.btn_quit_exam);

        Task_AnimationHelper.applyTouchFeedback(btnRewardAd);
        Task_AnimationHelper.applyTouchFeedback(btnQuitExam);

        if (this.str_language != null && this.str_language.equalsIgnoreCase("gujarati")) {
            tvTitle.setText("2 ખોટા જવાબો આપ્યા!");
            tvBadge.setText("⚠️ મહત્તમ ખોટા જવાબોની મર્યાદા પૂરી થઈ (2/2)");
            tvMessage.setText("તમે 2 પ્રશ્નોના ખોટા જવાબ આપ્યા છે.\nપરીક્ષા આગળ ચાલુ રાખવા માટે 1 વધારાનો ચાન્સ મેળવવા વિડીયો જાહેરાત જુઓ, અથવા પરીક્ષા છોડી દો.");
            btnRewardAd.setText("▶ જાહેરાત જુઓ (+1 ચાન્સ મેળવો)");
            btnQuitExam.setText("પરીક્ષા છોડો (Exit Exam)");
        } else if (this.str_language != null && this.str_language.equalsIgnoreCase("hindi")) {
            tvTitle.setText("2 गलत उत्तर दिए गए!");
            tvBadge.setText("⚠️ अधिकतम गलत उत्तरों की सीमा समाप्त (2/2)");
            tvMessage.setText("आपने 2 प्रश्नों के गलत उत्तर दिए हैं।\nपरीक्षा जारी रखने के लिए 1 अतिरिक्त मौका पाने हेतु वीडियो विज्ञापन देखें, या परीक्षा छोड़ें।");
            btnRewardAd.setText("▶ विज्ञापन देखें (+1 मौका पाएं)");
            btnQuitExam.setText("परीक्षा छोड़ें (Exit Exam)");
        } else if (this.str_language != null && this.str_language.equalsIgnoreCase("marathi")) {
            tvTitle.setText("२ चुकीची उत्तरे दिली!");
            tvBadge.setText("⚠️ कमाल चुकीच्या उत्तरांची मर्यादा गाठली (२/२)");
            tvMessage.setText("तुम्ही २ प्रश्नांची चुकीची उत्तरे दिली आहेत.\nपरीक्षा पुढे चालू ठेवण्यासाठी आणि १ अतिरिक्त संधी मिळवण्यासाठी व्हिडिओ जाहिरात पहा, किंवा परीक्षा सोडा.");
            btnRewardAd.setText("▶ जाहिरात पहा (+१ संधी मिळवा)");
            btnQuitExam.setText("परीक्षा सोडा (Exit Exam)");
        } else if (this.str_language != null && this.str_language.equalsIgnoreCase("kannada")) {
            tvTitle.setText("2 ತಪ್ಪು ಉತ್ತರಗಳನ್ನು ನೀಡಲಾಗಿದೆ!");
            tvBadge.setText("⚠️ ಗರಿಷ್ಠ ತಪ್ಪು ಉತ್ತರಗಳ ಮಿತಿ ತಲುಪಿದೆ (2/2)");
            tvMessage.setText("ನೀವು 2 ಪ್ರಶ್ನೆಗಳಿಗೆ ತಪ್ಪು ಉತ್ತರ ನೀಡಿದ್ದೀರಿ.\nಪರೀಕ್ಷೆಯನ್ನು ಮುಂದುವರಿಸಲು 1 ಹೆಚ್ಚುವರಿ ಅವಕಾಶ ಪಡೆಯಲು ವೀಡಿಯೊ ಜಾಹೀರಾತು ವೀಕ್ಷಿಸಿ, ಅಥವಾ ನಿರ್ಗಮಿಸಿ.");
            btnRewardAd.setText("▶ ಜಾಹೀರಾತು ವೀಕ್ಷಿಸಿ (+1 ಅವಕಾಶ)");
            btnQuitExam.setText("ಪರೀಕ್ಷೆಯಿಂದ ನಿರ್ಗಮಿಸಿ (Exit Exam)");
        } else if (this.str_language != null && this.str_language.equalsIgnoreCase("telugu")) {
            tvTitle.setText("2 తప్పు సమాధానాలు ఇచ్చారు!");
            tvBadge.setText("⚠️ గరిష్ట తప్పు సమాధానాల పరిమితి చేరుకుంది (2/2)");
            tvMessage.setText("మీరు 2 ప్రశ్నలకు తప్పు సమాధానం ఇచ్చారు.\nపరీక్షను కొనసాగించడానికి 1 అదనపు అవకాశం పొందడానికి వీడియో ప్రకటన చూడండి, లేదా నిష్క్రమించండి.");
            btnRewardAd.setText("▶ ప్రకటన చూడండి (+1 అవకాశం)");
            btnQuitExam.setText("పరీక్ష నుండి నిష్క్రమించు (Exit Exam)");
        } else if (this.str_language != null && this.str_language.equalsIgnoreCase("tamil")) {
            tvTitle.setText("2 தவறான பதில்கள் அளிக்கப்பட்டன!");
            tvBadge.setText("⚠️ அதிகபட்ச தவறான பதில்களின் வரம்பு முடிந்தது (2/2)");
            tvMessage.setText("நீங்கள் 2 கேள்விகளுக்கு தவறான பதிலளித்துள்ளீர்கள்.\nதேர்வைத் தொடர 1 கூடுதல் வாய்ப்பைப் பெற வீடியோ விளம்பரத்தைப் பார்க்கவும், அல்லது வெளியேறவும்.");
            btnRewardAd.setText("▶ விளம்பரம் பார்க்கவும் (+1 வாய்ப்பு)");
            btnQuitExam.setText("வெளியேறு (Exit Exam)");
        } else {
            tvTitle.setText("2 Wrong Answers Given!");
            tvBadge.setText("⚠️ Max wrong answers limit reached (2/2)");
            tvMessage.setText("You have given 2 wrong answers.\nWatch a short video ad to get 1 extra chance and continue the exam, or quit now.");
            btnRewardAd.setText("▶ Watch Ad (Get +1 Chance)");
            btnQuitExam.setText("Quit Exam");
        }

        btnQuitExam.setOnClickListener(v -> {
            Task_AnimationHelper.performClickPunch(v);
            dialog.dismiss();
            this.timer.cancel();
            MyApplication.showInterstitialAd(Task_QuizActivity.this, this::finishQuiz);
        });

        dialog.setOnKeyListener((dialogInterface, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                dialog.dismiss();
                this.timer.cancel();
                MyApplication.showInterstitialAd(Task_QuizActivity.this, this::finishQuiz);
                return true;
            }
            return false;
        });

        btnRewardAd.setOnClickListener(v -> {
            Task_AnimationHelper.performClickPunch(v);
            btnRewardAd.setEnabled(false);

            Task_RewardVideoManager.showRewardVideoAd(Task_QuizActivity.this, new Task_RewardVideoManager.OnRewardAdLoadInterface() {
                @Override
                public void onAdClose(boolean isWithReward) {
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        btnRewardAd.setEnabled(true);
                        if (isWithReward) {
                            dialog.dismiss();
                            // Restore 1 chance: decrease negative counter back to 1
                            Task_QuizActivity.this.negative = 1;
                            Task_QuizActivity.this.tvNegative.setText("" + Task_QuizActivity.this.negative);
                            Task_AnimationHelper.animatePop(Task_QuizActivity.this.tvNegative);

                            String toastMsg;
                            if ("gujarati".equalsIgnoreCase(Task_QuizActivity.this.str_language)) {
                                toastMsg = "🎉 તમને 1 વધારાનો ચાન્સ મળ્યો છે! પરીક્ષા ચાલુ રાખો.";
                            } else if ("hindi".equalsIgnoreCase(Task_QuizActivity.this.str_language)) {
                                toastMsg = "🎉 आपको 1 अतिरिक्त मौका मिला है! परीक्षा जारी रखें।";
                            } else if ("marathi".equalsIgnoreCase(Task_QuizActivity.this.str_language)) {
                                toastMsg = "🎉 तुम्हाला १ अतिरिक्त संधी मिळाली आहे! परीक्षा चालू ठेवा.";
                            } else if ("kannada".equalsIgnoreCase(Task_QuizActivity.this.str_language)) {
                                toastMsg = "🎉 ನಿಮಗೆ 1 ಹೆಚ್ಚುವರಿ ಅವಕಾಶ ಸಿಕ್ಕಿದೆ! ಪರೀಕ್ಷೆಯನ್ನು ಮುಂದುವರಿಸಿ.";
                            } else if ("telugu".equalsIgnoreCase(Task_QuizActivity.this.str_language)) {
                                toastMsg = "🎉 మీకు 1 అదనపు అవకాశం లభించింది! పరీక్షను కొనసాగించండి.";
                            } else if ("tamil".equalsIgnoreCase(Task_QuizActivity.this.str_language)) {
                                toastMsg = "🎉 உங்களுக்கு 1 கூடுதல் வாய்ப்பு கிடைத்துள்ளது! தேர்வைத் தொடரவும்.";
                            } else {
                                toastMsg = "🎉 You earned 1 extra chance! Continuing exam.";
                            }
                            Toast.makeText(Task_QuizActivity.this, toastMsg, Toast.LENGTH_SHORT).show();

                            // Preload next reward ad

                            if (Task_QuizActivity.this.Score >= PASSING_SCORE || Task_QuizActivity.this.f16k >= TOTAL_EXAM_QUESTIONS || Task_QuizActivity.this.questionId >= Task_QuizActivity.this.quesList.size()) {
                                finishQuiz();
                            } else {
                                loadNextQuestion();
                            }
                        } else {
                            String skipMsg;
                            if ("gujarati".equalsIgnoreCase(Task_QuizActivity.this.str_language)) {
                                skipMsg = "તમે સંપૂર્ણ જાહેરાત જોઈ નથી. ચાન્સ મેળવવા માટે કૃપા કરીને આખી જાહેરાત જુઓ.";
                            } else if ("hindi".equalsIgnoreCase(Task_QuizActivity.this.str_language)) {
                                skipMsg = "आपने पूरा विज्ञापन नहीं देखा। मौका पाने के लिए कृपया पूरा विज्ञापन देखें।";
                            } else {
                                skipMsg = "You did not watch the complete ad. Please watch fully to get an extra chance.";
                            }
                            Toast.makeText(Task_QuizActivity.this, skipMsg, Toast.LENGTH_LONG).show();
                        }
                    });
                }

                @Override
                public void onAdFail() {
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        btnRewardAd.setEnabled(true);
                        dialog.dismiss();
                        // Fallback: If ad failed to load, give reward so user isn't stuck
                        Task_QuizActivity.this.negative = 1;
                        Task_QuizActivity.this.tvNegative.setText("" + Task_QuizActivity.this.negative);
                        Task_AnimationHelper.animatePop(Task_QuizActivity.this.tvNegative);

                        String toastMsg;
                        if ("gujarati".equalsIgnoreCase(Task_QuizActivity.this.str_language)) {
                            toastMsg = "🎉 તમને 1 વધારાનો ચાન્સ મળ્યો છે! પરીક્ષા ચાલુ રાખો.";
                        } else if ("hindi".equalsIgnoreCase(Task_QuizActivity.this.str_language)) {
                            toastMsg = "🎉 आपको 1 अतिरिक्त मौका मिला है! परीक्षा जारी रखें।";
                        } else {
                            toastMsg = "🎉 You earned 1 extra chance! Continuing exam.";
                        }
                        Toast.makeText(Task_QuizActivity.this, toastMsg, Toast.LENGTH_SHORT).show();

                        if (Task_QuizActivity.this.Score >= PASSING_SCORE || Task_QuizActivity.this.f16k >= TOTAL_EXAM_QUESTIONS || Task_QuizActivity.this.questionId >= Task_QuizActivity.this.quesList.size()) {
                            finishQuiz();
                        } else {
                            loadNextQuestion();
                        }
                    });
                }
            });
        });

        try {
            dialog.show();
        } catch (Exception ignored) {}
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (this.timer != null) {
            this.timer.cancel();
        }
        android.widget.RelativeLayout rl_ad = findViewById(R.id.rl_ad);
        if (rl_ad != null) {
            rl_ad.removeAllViews();
        }
        if (this.wrongLimitDialog != null && this.wrongLimitDialog.isShowing()) {
            try {
                this.wrongLimitDialog.dismiss();
            } catch (Exception ignored) {}
            this.wrongLimitDialog = null;
        }
    }
}










