package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_LoadAds;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_SymbolDataProvider;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_TrafficSignsLimitManager;

public class Task_SymbolActivity extends AllBaseActivity {

    private String str_language = "english";
    private TextView tvHeaderTitle;

    private TextView tvMandatoryTitle, tvMandatorySub;
    private TextView tvCautionaryTitle, tvCautionarySub;
    private TextView tvInformatoryTitle, tvInformatorySub;
    private TextView tvRoadSignalsTitle, tvRoadSignalsSub;
    private TextView tvDrivingRulesTitle, tvDrivingRulesSub;
    private TextView tvTrafficPoliceTitle, tvTrafficPoliceSub;

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setStatusBarColor(Color.parseColor("#1E40AF"));
        setContentView(R.layout.task_activity_symbol);

        String langExtra = getIntent().getStringExtra("language");
        if (langExtra != null && !langExtra.isEmpty()) {
            this.str_language = langExtra;
        }

        RelativeLayout rl_ad = this.findViewById(R.id.rl_ad);
        if (Task_NetworkUtils.isNetworkAvailable(this)) {
            Task_PreferenceClass taskPreferenceClass = new Task_PreferenceClass(this);
            if (taskPreferenceClass.getInt("BannerAdShow") == 1) {
                Task_LoadAds.loadAdmobBannerAd(this, rl_ad);
            } else {
                if (rl_ad != null) rl_ad.setVisibility(View.GONE);
                View rlBanner = findViewById(R.id.rlBanner);
                if (rlBanner != null) rlBanner.setVisibility(View.GONE);
            }

            RelativeLayout nativeAdContainer = findViewById(R.id.native_ad_container_symbols);
            if (taskPreferenceClass.getInt("NativeAdShow", 1) == 1) {
                Task_NativeAdUtil.loadNativeAd(nativeAdContainer, this);
            }
        }

        ImageView ivBack = findViewById(R.id.iv_back);
        if (ivBack != null) {
            ivBack.setOnClickListener(view -> onBackPressed());
        }

        tvHeaderTitle = findViewById(R.id.tv_header_title);


        tvMandatoryTitle = findViewById(R.id.tv_mandatory_title);
        tvMandatorySub = findViewById(R.id.tv_mandatory_sub);
        tvCautionaryTitle = findViewById(R.id.tv_cautionary_title);
        tvCautionarySub = findViewById(R.id.tv_cautionary_sub);
        tvInformatoryTitle = findViewById(R.id.tv_informatory_title);
        tvInformatorySub = findViewById(R.id.tv_informatory_sub);
        tvRoadSignalsTitle = findViewById(R.id.tv_roadsignals_title);
        tvRoadSignalsSub = findViewById(R.id.tv_roadsignals_sub);
        tvDrivingRulesTitle = findViewById(R.id.tv_drivingrules_title);
        tvDrivingRulesSub = findViewById(R.id.tv_drivingrules_sub);
        tvTrafficPoliceTitle = findViewById(R.id.tv_trafficpolice_title);
        tvTrafficPoliceSub = findViewById(R.id.tv_trafficpolice_sub);



        updateUiLanguage();

        View cvMandatory = findViewById(R.id.cv_mandatory);
        if (cvMandatory != null) {
            cvMandatory.setOnClickListener(view -> openDetail("Mandatory"));
        }

        View cvCautionary = findViewById(R.id.cv_cautionary);
        if (cvCautionary != null) {
            cvCautionary.setOnClickListener(view -> openDetail("Cautionary"));
        }

        View cvInformatory = findViewById(R.id.cv_informatory);
        if (cvInformatory != null) {
            cvInformatory.setOnClickListener(view -> openDetail("Informatory"));
        }

        View cvRoadSignals = findViewById(R.id.cv_roadsignals);
        if (cvRoadSignals != null) {
            cvRoadSignals.setOnClickListener(view -> openDetail("Road & Signals"));
        }

        View cvDrivingRules = findViewById(R.id.cv_drivingrules);
        if (cvDrivingRules != null) {
            cvDrivingRules.setOnClickListener(view -> openDetail("Driving Rules"));
        }

        View cvTrafficPolice = findViewById(R.id.cv_trafficpolice_signals);
        if (cvTrafficPolice != null) {
            cvTrafficPolice.setOnClickListener(view -> openDetail("Traffic Police Signals"));
        }
    }

    public void setLanguage(String lang) {
        this.str_language = lang;
        updateUiLanguage();
    }

        private void updateUiLanguage() {
        if (tvHeaderTitle != null) tvHeaderTitle.setText(Task_SymbolDataProvider.getCategoryTitle("Header", str_language));
        if (tvMandatoryTitle != null) tvMandatoryTitle.setText(Task_SymbolDataProvider.getCategoryTitle("Mandatory", str_language));
        if (tvMandatorySub != null) tvMandatorySub.setText(Task_SymbolDataProvider.getCategorySubtitle("Mandatory", str_language));
        if (tvCautionaryTitle != null) tvCautionaryTitle.setText(Task_SymbolDataProvider.getCategoryTitle("Cautionary", str_language));
        if (tvCautionarySub != null) tvCautionarySub.setText(Task_SymbolDataProvider.getCategorySubtitle("Cautionary", str_language));
        if (tvInformatoryTitle != null) tvInformatoryTitle.setText(Task_SymbolDataProvider.getCategoryTitle("Informatory", str_language));
        if (tvInformatorySub != null) tvInformatorySub.setText(Task_SymbolDataProvider.getCategorySubtitle("Informatory", str_language));
        if (tvRoadSignalsTitle != null) tvRoadSignalsTitle.setText(Task_SymbolDataProvider.getCategoryTitle("Road & Signals", str_language));
        if (tvRoadSignalsSub != null) tvRoadSignalsSub.setText(Task_SymbolDataProvider.getCategorySubtitle("Road & Signals", str_language));
        if (tvDrivingRulesTitle != null) tvDrivingRulesTitle.setText(Task_SymbolDataProvider.getCategoryTitle("Driving Rules", str_language));
        if (tvDrivingRulesSub != null) tvDrivingRulesSub.setText(Task_SymbolDataProvider.getCategorySubtitle("Driving Rules", str_language));
        if (tvTrafficPoliceTitle != null) tvTrafficPoliceTitle.setText(Task_SymbolDataProvider.getCategoryTitle("Traffic Police Signals", str_language));
        if (tvTrafficPoliceSub != null) tvTrafficPoliceSub.setText(Task_SymbolDataProvider.getCategorySubtitle("Traffic Police Signals", str_language));
    }

    private void openDetail(String passValue) {
        Intent intent = new Intent(Task_SymbolActivity.this, Task_SymbolDetailActivity.class);
        intent.putExtra("passvalue", passValue);
        intent.putExtra("language", str_language);
        MyApplication.showInterstitialAd(Task_SymbolActivity.this, () -> Task_SymbolActivity.this.startActivity(intent));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Task_TrafficSignsLimitManager.isUnlocked(this)) {
            Task_TrafficSignsLimitManager.showUnlockDialog(this, str_language, () -> {
                // Unlocked successfully, stay in activity
            }, () -> {
                finish();
            });
        }
    }

    @Override
    public void onBackPressed() {
        MyApplication.showInterstitialAd(this, () -> super.onBackPressed());
    }
}
