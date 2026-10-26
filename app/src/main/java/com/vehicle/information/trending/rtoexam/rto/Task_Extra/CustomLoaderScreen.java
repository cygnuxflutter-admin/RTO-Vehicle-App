package com.vehicle.information.trending.rtoexam.rto.Task_Extra;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.mikhaellopez.circularfillableloaders.CircularFillableLoaders;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

public class CustomLoaderScreen extends FrameLayout {

    CircularFillableLoaders f1285a;
    public Callback callback;
    public boolean loadingStarted = false;
    Handler b = new Handler(Looper.getMainLooper());
    public int progress = 0;

    // Stage 1 (Scanner)
    private View viewPulseRing1, viewPulseRing2;
    private View viewRadarSweep, viewLaserScan;
    private ImageView ivScannerCar;

    // Stage 2 (Highway Driving Track)
    private RelativeLayout roadProgressContainer, roadTrackBar;
    private View viewRoadProgressFill;
    private LinearLayout unitDrivingCar;
    private TextView tvCarBubble;
    private ImageView ivHighwayCar;

    // Status & Milestones
    private TextView tvProgressPercent;
    private TextView txvLoaderTxt, tvSyncSubstatus;
    private TextView pillStep0, pillStep50, pillStep100;
    private RelativeLayout betweenAd;

    // Animators
    private AnimatorSet radarAnimSet;
    private ObjectAnimator radarSweepAnim;
    private ObjectAnimator laserScanAnim;
    private ObjectAnimator scannerCarFloatAnim;
    private ObjectAnimator highwayCarSuspensionAnim;

    Runnable e = new Runnable() {
        @Override
        public void run() {
            loadingStarted = true;
            if (callback != null) {
                callback.start();
            }
        }
    };

    Runnable c = new Runnable() {
        @Override
        public final void run() {
            int i = progress + 10;
            if (i > 95) i = 95;
            setProgressVal(i);
            d.run();
        }
    };

    Runnable d = new Runnable() {
        @Override
        public final void run() {
            if (progress < 90) {
                b.postDelayed(c, 800L);
            }
        }
    };

    public interface Callback {
        void start();
    }

    public CustomLoaderScreen(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        try {
            View view = View.inflate(context, R.layout.view_custom_loader, this);
            this.f1285a = view.findViewById(R.id.cfl_progress);
            this.viewPulseRing1 = view.findViewById(R.id.view_pulse_ring_1);
            this.viewPulseRing2 = view.findViewById(R.id.view_pulse_ring_2);
            this.viewRadarSweep = view.findViewById(R.id.view_radar_sweep);
            this.viewLaserScan = view.findViewById(R.id.view_laser_scan);
            this.ivScannerCar = view.findViewById(R.id.iv_scanner_car);

            this.roadProgressContainer = view.findViewById(R.id.road_progress_container);
            this.roadTrackBar = view.findViewById(R.id.road_track_bar);
            this.viewRoadProgressFill = view.findViewById(R.id.view_road_progress_fill);
            this.unitDrivingCar = view.findViewById(R.id.unit_driving_car);
            this.tvCarBubble = view.findViewById(R.id.tv_car_bubble);
            this.ivHighwayCar = view.findViewById(R.id.iv_highway_car);

            this.tvProgressPercent = view.findViewById(R.id.tv_progress_percent);
            this.txvLoaderTxt = view.findViewById(R.id.txvLoaderTxt);
            this.tvSyncSubstatus = view.findViewById(R.id.tv_sync_substatus);
            this.pillStep0 = view.findViewById(R.id.pill_step_0);
            this.pillStep50 = view.findViewById(R.id.pill_step_50);
            this.pillStep100 = view.findViewById(R.id.pill_step_100);
            this.betweenAd = view.findViewById(R.id.betweenAd);

            startScannerAnimations(context);
            startHighwayCarPhysics(context);
            startRadarPulseAnimation();
            loadNativeAd(context);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startScannerAnimations(Context context) {
        if (viewRadarSweep != null) {
            radarSweepAnim = ObjectAnimator.ofFloat(viewRadarSweep, "rotation", 0f, 360f);
            radarSweepAnim.setDuration(2400);
            radarSweepAnim.setRepeatCount(ValueAnimator.INFINITE);
            radarSweepAnim.setInterpolator(new LinearInterpolator());
            radarSweepAnim.start();
        }

        if (viewLaserScan != null) {
            float density = context.getResources().getDisplayMetrics().density;
            float scanDist = 22f * density;
            laserScanAnim = ObjectAnimator.ofFloat(viewLaserScan, "translationY", -scanDist, scanDist);
            laserScanAnim.setDuration(1200);
            laserScanAnim.setRepeatCount(ValueAnimator.INFINITE);
            laserScanAnim.setRepeatMode(ValueAnimator.REVERSE);
            laserScanAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            laserScanAnim.start();
        }

        if (ivScannerCar != null) {
            float floatDist = -3f * context.getResources().getDisplayMetrics().density;
            scannerCarFloatAnim = ObjectAnimator.ofFloat(ivScannerCar, "translationY", 0f, floatDist, 0f);
            scannerCarFloatAnim.setDuration(1600);
            scannerCarFloatAnim.setRepeatCount(ValueAnimator.INFINITE);
            scannerCarFloatAnim.setRepeatMode(ValueAnimator.RESTART);
            scannerCarFloatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            scannerCarFloatAnim.start();
        }
    }

    private void startHighwayCarPhysics(Context context) {
        if (ivHighwayCar != null) {
            float density = context.getResources().getDisplayMetrics().density;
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

    private void loadNativeAd(Context context) {
        if (betweenAd != null && context instanceof Activity) {
            Task_PreferenceClass pref = new Task_PreferenceClass(context);
            if (pref.getInt("NativeAdShow", 1) == 1) {
                Task_NativeAdUtil.loadNativeAd(betweenAd, (Activity) context);
            } else {
                betweenAd.setVisibility(View.GONE);
            }
        }
    }

    public void setProgressVal(int val) {
        this.progress = val;
        if (f1285a != null) {
            f1285a.setProgress(val);
        }
        if (tvProgressPercent != null) {
            tvProgressPercent.setText(val + "%");
        }
        if (tvCarBubble != null) {
            tvCarBubble.setText(val + "%");
        }

        // 1. Dynamic Highway Progress Fill
        if (roadTrackBar != null && viewRoadProgressFill != null) {
            int trackWidth = roadTrackBar.getWidth();
            if (trackWidth > 0) {
                int fillWidth = (trackWidth * val) / 100;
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
                float currentX = (travelDistance * val) / 100f;
                unitDrivingCar.setTranslationX(currentX);
            }
        }

        if (val >= 50 && pillStep50 != null) {
            pillStep50.setBackgroundResource(R.drawable.bg_milestone_active);
            pillStep50.setTextColor(ContextCompat.getColor(getContext(), R.color.theme_accent_blue));
            pillStep50.setText("● 50% Fetch");
        }
        if (val >= 100 && pillStep100 != null) {
            pillStep100.setBackgroundResource(R.drawable.bg_milestone_active);
            pillStep100.setTextColor(ContextCompat.getColor(getContext(), R.color.theme_accent_blue));
            pillStep100.setText("● 100% Ready");
        }

        if (txvLoaderTxt != null) {
            if (val < 30) {
                txvLoaderTxt.setText("Searching Vehicle Records...");
            } else if (val < 60) {
                txvLoaderTxt.setText("Retrieving Registration & Specs...");
            } else if (val < 90) {
                txvLoaderTxt.setText("Validating Vehicle Information...");
            } else {
                txvLoaderTxt.setText("100% Complete! Opening Details...");
            }
        }
    }

    public void setVisibilityCustomLoaderScreen(final int i) {
        if (i == 0) {
            this.b.postDelayed(this.e, 1000L);
            setProgressVal(10);
            this.c.run();
            super.setVisibility(i);
        } else if (i == 8) {
            setProgressVal(100);
            this.b.removeCallbacksAndMessages(null);
            restartProgress();
            this.b.postDelayed(() -> CustomLoaderScreen.this.setVisibilityCustomLoaderScreen(i), 400L);
        }
    }

    private void restartProgress() {
        this.b.removeCallbacks(this.e);
        this.b.removeCallbacksAndMessages(null);
        this.progress = 0;
        this.loadingStarted = false;
    }

    public void finishLoading() {
        this.b.removeCallbacks(this.e);
        setProgressVal(100);

        if (unitDrivingCar != null) {
            unitDrivingCar.animate()
                    .translationXBy(500f)
                    .alpha(0f)
                    .setDuration(300)
                    .setInterpolator(new AccelerateInterpolator(1.6f))
                    .start();
        }

        this.b.removeCallbacksAndMessages(null);
        restartProgress();
        this.b.postDelayed(this::finishloadingCustomLoaderScreen, 300L);
    }

    public void finishloadingCustomLoaderScreen() {
        super.setVisibility(View.GONE);
        setProgressVal(0);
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
    }

    public boolean isLoadingStarted() {
        return this.loadingStarted;
    }

    public void setCallback(Callback callback2) {
        this.callback = callback2;
    }
}
