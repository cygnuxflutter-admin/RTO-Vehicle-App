package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_Adapter.Task_SymbolAdpter;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_LoadAds;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_SymbolDataProvider;

public class Task_SymbolDetailActivity extends AllBaseActivity {

    Task_SymbolAdpter rtoSymbolDet_rcyAdp;
    RecyclerView rto_list_recycler;
    String str_pass_value = "Mandatory";
    String str_language = "english";

    TextView tvHeaderTitle;

    // 1. Cautionary (21 items)
    int[] cautionary_img_ary = {
            R.drawable.caution_1, R.drawable.caution_2, R.drawable.caution_3, R.drawable.caution_4,
            R.drawable.caution_5, R.drawable.caution_6, R.drawable.caution_7, R.drawable.caution_8,
            R.drawable.caution_9, R.drawable.caution_10, R.drawable.caution_11, R.drawable.caution_12,
            R.drawable.caution_13, R.drawable.caution_14, R.drawable.caution_15, R.drawable.caution_16,
            R.drawable.caution_17, R.drawable.caution_18, R.drawable.caution_19, R.drawable.caution_20,
            R.drawable.caution_21
    };

    // 2. Driving Rules (5 items)
    int[] drivingrules_img_ary = {
            R.drawable.ic_drive_1, R.drawable.ic_drive_2, R.drawable.ic_drive_3,
            R.drawable.ic_drive_4, R.drawable.ic_drive_5
    };

    // 3. Informatory (14 items)
    int[] informatory_img_ary = {
            R.drawable.ic_informatory_1, R.drawable.ic_informatory_2, R.drawable.ic_informatory_3,
            R.drawable.ic_informatory_4, R.drawable.ic_informatory_5, R.drawable.ic_informatory_6,
            R.drawable.ic_informatory_7, R.drawable.ic_informatory_8, R.drawable.ic_informatory_9,
            R.drawable.ic_informatory_10, R.drawable.ic_informatory_11, R.drawable.ic_informatory_12,
            R.drawable.ic_informatory_13, R.drawable.ic_informatory_14
    };

    // 4. Mandatory (25 items)
    int[] mandatory_img_ary = {
            R.drawable.ic_mandtory_1, R.drawable.ic_mandtory_2, R.drawable.ic_mandtory_3,
            R.drawable.ic_mandtory_4, R.drawable.ic_mandtory_5, R.drawable.ic_mandtory_6,
            R.drawable.ic_mandtory_7, R.drawable.ic_mandtory_8, R.drawable.ic_mandtory_9,
            R.drawable.ic_mandtory_10, R.drawable.ic_mandtory_11, R.drawable.ic_mandtory_12,
            R.drawable.ic_mandtory_13, R.drawable.ic_mandtory_14, R.drawable.ic_mandtory_15,
            R.drawable.ic_mandtory_16, R.drawable.ic_mandtory_17, R.drawable.ic_mandtory_18,
            R.drawable.ic_mandtory_19, R.drawable.ic_mandtory_20, R.drawable.ic_mandtory_21,
            R.drawable.ic_mandtory_22, R.drawable.ic_mandtory_23, R.drawable.ic_mandtory_24,
            R.drawable.ic_mandtory_25
    };

    // 5. Road & Signals (12 items)
    int[] roadsignals_img_ary = {
            R.drawable.ic_road_1, R.drawable.ic_road_2, R.drawable.ic_road_3,
            R.drawable.ic_road_4, R.drawable.ic_road_5, R.drawable.ic_road_6,
            R.drawable.ic_road_7, R.drawable.ic_road_8, R.drawable.ic_road_9,
            R.drawable.ic_road_10, R.drawable.ic_road_11, R.drawable.ic_road_12
    };

    // 6. Traffic Police Signals (9 items)
    int[] trafficpolicesignals_img_ary = {
            R.drawable.traffic_police_1, R.drawable.traffic_police_2, R.drawable.traffic_police_3,
            R.drawable.traffic_police_4, R.drawable.traffic_police_5, R.drawable.traffic_police_6,
            R.drawable.traffic_police_7, R.drawable.traffic_police_8, R.drawable.traffic_police_9
    };

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().setStatusBarColor(Color.parseColor("#1E40AF"));
        setContentView(R.layout.task_activity_symbolic_detail);

        RelativeLayout rl_ad = findViewById(R.id.rl_ad);
        if (Task_NetworkUtils.isNetworkAvailable(this)) {
            Task_PreferenceClass taskPreferenceClass = new Task_PreferenceClass(this);
            if (taskPreferenceClass.getInt("BannerAdShow") == 1) {
                Task_LoadAds.loadAdmobBannerAd(this, rl_ad);
            } else {
                if (rl_ad != null) rl_ad.setVisibility(View.GONE);
                View rlBanner = findViewById(R.id.rlBanner);
                if (rlBanner != null) rlBanner.setVisibility(View.GONE);
            }
        }

        ImageView ivBack = findViewById(R.id.iv_back);
        if (ivBack != null) {
            ivBack.setOnClickListener(view -> onBackPressed());
        }

        this.str_pass_value = getIntent().getStringExtra("passvalue");
        if (this.str_pass_value == null) {
            this.str_pass_value = "Mandatory";
        }

        String lang = getIntent().getStringExtra("language");
        if (lang != null && !lang.isEmpty()) {
            this.str_language = lang;
        }

        tvHeaderTitle = findViewById(R.id.tv_header_title);

        this.rto_list_recycler = findViewById(R.id.rto_list_recycler);
        this.rto_list_recycler.setHasFixedSize(true);
        this.rto_list_recycler.setLayoutManager(new LinearLayoutManager(this));
        this.rto_list_recycler.setItemAnimator(new DefaultItemAnimator());

        loadSymbolData();
    }

    private void loadSymbolData() {
        if (tvHeaderTitle != null) {
            tvHeaderTitle.setText(Task_SymbolDataProvider.getCategoryTitle(this.str_pass_value, this.str_language));
        }

        String[] selectedTextArray = Task_SymbolDataProvider.getTextArray(this.str_pass_value, this.str_language);
        int[] selectedImageArray = getImageArray(this.str_pass_value);

        this.rtoSymbolDet_rcyAdp = new Task_SymbolAdpter(this, selectedTextArray, selectedImageArray, this.str_language);
        this.rto_list_recycler.setAdapter(this.rtoSymbolDet_rcyAdp);
    }

    private int[] getImageArray(String category) {
        if ("Cautionary".equals(category)) {
            return this.cautionary_img_ary;
        } else if ("Informatory".equals(category)) {
            return this.informatory_img_ary;
        } else if ("Road & Signals".equals(category)) {
            return this.roadsignals_img_ary;
        } else if ("Driving Rules".equals(category)) {
            return this.drivingrules_img_ary;
        } else if ("Traffic Police Signals".equals(category)) {
            return this.trafficpolicesignals_img_ary;
        }
        return this.mandatory_img_ary;
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
