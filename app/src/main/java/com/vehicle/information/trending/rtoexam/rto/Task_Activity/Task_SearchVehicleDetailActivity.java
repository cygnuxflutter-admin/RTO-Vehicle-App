package com.vehicle.information.trending.rtoexam.rto.Task_Activity;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.google.gson.Gson;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_ListenerData.Task_TaskHandler;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_VehiclseDetailRespondModel;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import org.json.JSONObject;

public class Task_SearchVehicleDetailActivity extends AllBaseActivity {

    private String actionName;
    private String registrationNo;
    private String type;
    public Task_VehiclseDetailRespondModel vehicleDetailsResponse;

    // Header & Stage 1 Views (Digital Radar Scanner)
    private View cardAnticipation;
    private View viewPulseRing1, viewPulseRing2, viewOnlineDot;
    private View viewRadarSweep, viewLaserScan;
    private ImageView ivScannerCar;

    // Stage 2 Views (Highway Driving Track)
    private RelativeLayout roadProgressContainer, roadTrackBar;
    private View viewRoadProgressFill;
    private LinearLayout unitDrivingCar;
    private TextView tvCarBubble;
    private ImageView ivHighwayCar;

    // Status & Milestones
    private TextView tvProgressPercent, txvLoaderTxt, tvSyncSubstatus, tvVehicleRegBadge;
    private TextView pillStep0, pillStep50, pillStep100;
    private RelativeLayout nativeBannerAdContainer;

    // Animators
    private AnimatorSet radarAnimSet;
    private ObjectAnimator radarSweepAnim;
    private ObjectAnimator laserScanAnim;
    private ObjectAnimator scannerCarFloatAnim;
    private ObjectAnimator highwayCarSuspensionAnim;
    private ObjectAnimator onlineDotAnim;
    private ValueAnimator progressAnimator;

    private boolean isDataFetched = false;
    private boolean isNavigated = false;
    private int currentProgress = 0;

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.task_activity_search_results_loader);

        this.registrationNo = getIntent().getStringExtra("REGISTRATION_NO");
        this.actionName = getIntent().getStringExtra("ACTION");
        this.type = getIntent().getStringExtra("TYPE");

        initViews();
        startScannerAnimations();
        startHighwayCarPhysics();
        startRadarPulseAnimation();
        startOnlineDotAnimation();
        loadNativeAd();
        startProgressTimerLoader();

        Log.d("VehicleDetailsAPI", "Task_SearchVehicleDetailActivity: onCreate | Reg No: " + this.registrationNo);
        loadWebServerData(true);
    }

    private void initViews() {
        cardAnticipation = findViewById(R.id.card_anticipation);
        viewPulseRing1 = findViewById(R.id.view_pulse_ring_1);
        viewPulseRing2 = findViewById(R.id.view_pulse_ring_2);
        viewOnlineDot = findViewById(R.id.view_online_dot);
        viewRadarSweep = findViewById(R.id.view_radar_sweep);
        viewLaserScan = findViewById(R.id.view_laser_scan);
        ivScannerCar = findViewById(R.id.iv_scanner_car);

        roadProgressContainer = findViewById(R.id.road_progress_container);
        roadTrackBar = findViewById(R.id.road_track_bar);
        viewRoadProgressFill = findViewById(R.id.view_road_progress_fill);
        unitDrivingCar = findViewById(R.id.unit_driving_car);
        tvCarBubble = findViewById(R.id.tv_car_bubble);
        ivHighwayCar = findViewById(R.id.iv_highway_car);

        tvProgressPercent = findViewById(R.id.tv_progress_percent);
        txvLoaderTxt = findViewById(R.id.txvLoaderTxt);
        tvSyncSubstatus = findViewById(R.id.tv_sync_substatus);
        tvVehicleRegBadge = findViewById(R.id.tv_vehicle_reg_badge);
        pillStep0 = findViewById(R.id.pill_step_0);
        pillStep50 = findViewById(R.id.pill_step_50);
        pillStep100 = findViewById(R.id.pill_step_100);
        nativeBannerAdContainer = findViewById(R.id.native_banner_ad_container);

        if (registrationNo != null && !registrationNo.trim().isEmpty() && tvVehicleRegBadge != null) {
            tvVehicleRegBadge.setText("Vehicle No: " + registrationNo.toUpperCase().trim());
        }

        if (cardAnticipation != null) {
            cardAnticipation.setAlpha(0f);
            cardAnticipation.setTranslationY(30f);
            cardAnticipation.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(500)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    private void startScannerAnimations() {
        // 1. 360-degree radar beam sweep
        if (viewRadarSweep != null) {
            radarSweepAnim = ObjectAnimator.ofFloat(viewRadarSweep, "rotation", 0f, 360f);
            radarSweepAnim.setDuration(2400);
            radarSweepAnim.setRepeatCount(ValueAnimator.INFINITE);
            radarSweepAnim.setInterpolator(new LinearInterpolator());
            radarSweepAnim.start();
        }

        // 2. Laser scan sweeping across vehicle
        if (viewLaserScan != null) {
            float density = getResources().getDisplayMetrics().density;
            float scanDist = 22f * density;
            laserScanAnim = ObjectAnimator.ofFloat(viewLaserScan, "translationY", -scanDist, scanDist);
            laserScanAnim.setDuration(1200);
            laserScanAnim.setRepeatCount(ValueAnimator.INFINITE);
            laserScanAnim.setRepeatMode(ValueAnimator.REVERSE);
            laserScanAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            laserScanAnim.start();
        }

        // 3. Scanner car subtle hover
        if (ivScannerCar != null) {
            float floatDist = -3f * getResources().getDisplayMetrics().density;
            scannerCarFloatAnim = ObjectAnimator.ofFloat(ivScannerCar, "translationY", 0f, floatDist, 0f);
            scannerCarFloatAnim.setDuration(1600);
            scannerCarFloatAnim.setRepeatCount(ValueAnimator.INFINITE);
            scannerCarFloatAnim.setRepeatMode(ValueAnimator.RESTART);
            scannerCarFloatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            scannerCarFloatAnim.start();
        }
    }

    private void startHighwayCarPhysics() {
        if (ivHighwayCar != null) {
            float density = getResources().getDisplayMetrics().density;
            highwayCarSuspensionAnim = ObjectAnimator.ofFloat(ivHighwayCar, "translationY", 0f, -1.8f * density, 0.8f * density, 0f);
            highwayCarSuspensionAnim.setDuration(240);
            highwayCarSuspensionAnim.setRepeatCount(ValueAnimator.INFINITE);
            highwayCarSuspensionAnim.setRepeatMode(ValueAnimator.RESTART);
            highwayCarSuspensionAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            highwayCarSuspensionAnim.start();
        }
    }

    private void startRadarPulseAnimation() {
        if (viewPulseRing1 == null || viewPulseRing2 == null) return;

        ObjectAnimator r1ScaleX = ObjectAnimator.ofFloat(viewPulseRing1, "scaleX", 0.75f, 1.3f);
        r1ScaleX.setRepeatCount(ValueAnimator.INFINITE);
        r1ScaleX.setRepeatMode(ValueAnimator.RESTART);

        ObjectAnimator r1ScaleY = ObjectAnimator.ofFloat(viewPulseRing1, "scaleY", 0.75f, 1.3f);
        r1ScaleY.setRepeatCount(ValueAnimator.INFINITE);
        r1ScaleY.setRepeatMode(ValueAnimator.RESTART);

        ObjectAnimator r1Alpha = ObjectAnimator.ofFloat(viewPulseRing1, "alpha", 0.75f, 0f);
        r1Alpha.setRepeatCount(ValueAnimator.INFINITE);
        r1Alpha.setRepeatMode(ValueAnimator.RESTART);

        ObjectAnimator r2ScaleX = ObjectAnimator.ofFloat(viewPulseRing2, "scaleX", 0.65f, 1.3f);
        r2ScaleX.setRepeatCount(ValueAnimator.INFINITE);
        r2ScaleX.setRepeatMode(ValueAnimator.RESTART);
        r2ScaleX.setStartDelay(350);

        ObjectAnimator r2ScaleY = ObjectAnimator.ofFloat(viewPulseRing2, "scaleY", 0.65f, 1.3f);
        r2ScaleY.setRepeatCount(ValueAnimator.INFINITE);
        r2ScaleY.setRepeatMode(ValueAnimator.RESTART);
        r2ScaleY.setStartDelay(350);

        ObjectAnimator r2Alpha = ObjectAnimator.ofFloat(viewPulseRing2, "alpha", 0.6f, 0f);
        r2Alpha.setRepeatCount(ValueAnimator.INFINITE);
        r2Alpha.setRepeatMode(ValueAnimator.RESTART);
        r2Alpha.setStartDelay(350);

        radarAnimSet = new AnimatorSet();
        radarAnimSet.playTogether(r1ScaleX, r1ScaleY, r1Alpha, r2ScaleX, r2ScaleY, r2Alpha);
        radarAnimSet.setDuration(1700);
        radarAnimSet.setInterpolator(new AccelerateDecelerateInterpolator());
        radarAnimSet.start();
    }

    private void startOnlineDotAnimation() {
        if (viewOnlineDot == null) return;
        onlineDotAnim = ObjectAnimator.ofFloat(viewOnlineDot, "alpha", 1f, 0.25f, 1f);
        onlineDotAnim.setDuration(1200);
        onlineDotAnim.setRepeatCount(ValueAnimator.INFINITE);
        onlineDotAnim.setRepeatMode(ValueAnimator.RESTART);
        onlineDotAnim.start();
    }

    private void loadNativeAd() {
        if (nativeBannerAdContainer != null) {
            Task_PreferenceClass pref = new Task_PreferenceClass(this);
            if (pref.getInt("NativeAdShow", 1) == 1) {
                Task_NativeAdUtil.loadNativeAd(nativeBannerAdContainer, this);
            } else {
                nativeBannerAdContainer.setVisibility(View.GONE);
            }
        }
    }

    private void startProgressTimerLoader() {
        if (roadProgressContainer != null) {
            roadProgressContainer.post(() -> updateProgressViews(0));
        }

        // Progress smoothly advances up to 85% while waiting for network API
        progressAnimator = ValueAnimator.ofInt(0, 85);
        progressAnimator.setDuration(3000);
        progressAnimator.setInterpolator(new AccelerateDecelerateInterpolator());

        progressAnimator.addUpdateListener(animation -> {
            if (isFinishing() || isDestroyed()) return;
            currentProgress = (int) animation.getAnimatedValue();
            updateProgressViews(currentProgress);
        });

        progressAnimator.start();
    }

    private void updateProgressViews(int progress) {
        if (tvProgressPercent != null) {
            tvProgressPercent.setText(progress + "%");
        }
        if (tvCarBubble != null) {
            tvCarBubble.setText(progress + "%");
        }

        // 1. Dynamic Highway Progress Fill
        if (roadTrackBar != null && viewRoadProgressFill != null) {
            int trackWidth = roadTrackBar.getWidth();
            if (trackWidth > 0) {
                int fillWidth = (trackWidth * progress) / 100;
                ViewGroup.LayoutParams lp = viewRoadProgressFill.getLayoutParams();
                if (lp != null && lp.width != fillWidth) {
                    lp.width = fillWidth;
                    viewRoadProgressFill.setLayoutParams(lp);
                }
            }
        }

        // 2. PHYSICALLY DRIVE THE CAR FORWARD ALONG THE ROAD TRACK!
        if (unitDrivingCar != null && roadTrackBar != null) {
            int trackWidth = roadTrackBar.getWidth();
            int carWidth = unitDrivingCar.getWidth();
            if (trackWidth > 0) {
                float travelDistance = Math.max(0, trackWidth - carWidth);
                float currentX = (travelDistance * progress) / 100f;
                unitDrivingCar.setTranslationX(currentX);
            }
        }

        // 3. Milestones
        if (progress >= 50 && pillStep50 != null) {
            pillStep50.setBackgroundResource(R.drawable.bg_milestone_active);
            pillStep50.setTextColor(ContextCompat.getColor(this, R.color.theme_accent_blue));
            pillStep50.setText("● 50% Fetching");
        }
        if (progress >= 100 && pillStep100 != null) {
            pillStep100.setBackgroundResource(R.drawable.bg_milestone_active);
            pillStep100.setTextColor(ContextCompat.getColor(this, R.color.theme_accent_blue));
            pillStep100.setText("● 100% Ready");
        }

        if (txvLoaderTxt != null && tvSyncSubstatus != null) {
            if (progress < 30) {
                txvLoaderTxt.setText("Locating Vehicle Records...");
                tvSyncSubstatus.setText("Connecting to RTO registry servers...");
            } else if (progress < 60) {
                txvLoaderTxt.setText("Fetching Registration Data...");
                tvSyncSubstatus.setText("Retrieving maker, model & fitness records...");
            } else if (progress < 90) {
                txvLoaderTxt.setText("Validating Vehicle Specs...");
                tvSyncSubstatus.setText("Formatting official vehicle details...");
            } else {
                txvLoaderTxt.setText("100% Complete! Opening Details...");
                tvSyncSubstatus.setText("Vehicle record ready!");
            }
        }
    }

    private void fastForwardTo100AndNavigate() {
        if (progressAnimator != null) {
            progressAnimator.cancel();
        }

        ValueAnimator finishAnim = ValueAnimator.ofInt(currentProgress, 100);
        finishAnim.setDuration(400);
        finishAnim.setInterpolator(new DecelerateInterpolator());
        finishAnim.addUpdateListener(anim -> {
            if (isFinishing() || isDestroyed()) return;
            int val = (int) anim.getAnimatedValue();
            updateProgressViews(val);
        });
        finishAnim.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                // ACCELERATE CAR OFF SCREEN INTO DETAILS ACTIVITY!
                if (unitDrivingCar != null) {
                    unitDrivingCar.animate()
                            .translationXBy(500f)
                            .alpha(0f)
                            .setDuration(300)
                            .setInterpolator(new AccelerateInterpolator(1.6f))
                            .start();
                }

                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (isFinishing() || isDestroyed() || isNavigated) return;
                    isNavigated = true;
                    startActivity(new Intent(Task_SearchVehicleDetailActivity.this, Task_VehiclesDetailActivity.class)
                            .putExtra("detail", (Parcelable) vehicleDetailsResponse));
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    finish();
                }, 200);
            }
        });
        finishAnim.start();
    }

    private void loadWebServerData(boolean z) {
        Log.d("VehicleDetailsAPI", "Task_SearchVehicleDetailActivity: loadWebServerData() called for Reg No: " + this.registrationNo);
        Task_TaskHandler.newInstance().fetchVehicleDetails(this, this.registrationNo, false, z, false, new Task_TaskHandler.ResponseHandler<JSONObject>() {
            @Override
            public void onError(String str) {
                Log.e("VehicleDetailsAPI", "Task_SearchVehicleDetailActivity: API Error Callback -> " + str);
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(Task_SearchVehicleDetailActivity.this, "Vehicle Data Not Found!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onResponse(JSONObject jSONObject) {
                Log.d("VehicleDetailsAPI", "Task_SearchVehicleDetailActivity: API Response Callback -> " + (jSONObject != null ? jSONObject.toString() : "null"));
                Task_SearchVehicleDetailActivity.this.manipulateJsonResponse(jSONObject);
            }
        });
    }

    public void manipulateJsonResponse(JSONObject jSONObject) {
        try {
            Task_VehiclseDetailRespondModel m_rtoVehiclseDetailRespond = (Task_VehiclseDetailRespondModel) new Gson().fromJson(jSONObject.toString(), Task_VehiclseDetailRespondModel.class);
            this.vehicleDetailsResponse = m_rtoVehiclseDetailRespond;
            if (m_rtoVehiclseDetailRespond.getStatusCode() != 200) {
                finish();
                Toast.makeText(this, "Vehicle Details Not Found!", Toast.LENGTH_SHORT).show();
                return;
            }
            isDataFetched = true;
            fastForwardTo100AndNavigate();
        } catch (Exception e) {
            e.printStackTrace();
            finish();
            Toast.makeText(this, "Vehicle Details Not Found!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (progressAnimator != null) {
            progressAnimator.cancel();
        }
        if (radarSweepAnim != null) {
            radarSweepAnim.cancel();
        }
        if (laserScanAnim != null) {
            laserScanAnim.cancel();
        }
        if (scannerCarFloatAnim != null) {
            scannerCarFloatAnim.cancel();
        }
        if (highwayCarSuspensionAnim != null) {
            highwayCarSuspensionAnim.cancel();
        }
        if (radarAnimSet != null) {
            radarAnimSet.cancel();
        }
        if (onlineDotAnim != null) {
            onlineDotAnim.cancel();
        }
    }
}
