package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_SignModel;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RewardVideoManager;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import java.util.ArrayList;

public class Task_CustomAdpter extends BaseAdapter {
    private static final int VIEW_TYPE_ITEM = 0;
    private static final int VIEW_TYPE_AD = 1;
    private static final int VIEW_TYPE_UNLOCK = 2;

    private final Context f12c;
    private LayoutInflater inflater;
    private final ArrayList<Task_SignModel> signs;
    private final String str_language;
    private final int interval;
    private final boolean isAdEnabled;
    private final boolean isRewardGateEnabled;
    private final int freeLimit;
    private boolean isUnlocked;
    private final Task_PreferenceClass pref;

    public Task_CustomAdpter(Context context, ArrayList<Task_SignModel> arrayList) {
        this(context, arrayList, "gujarati");
    }

    public Task_CustomAdpter(Context context, ArrayList<Task_SignModel> arrayList, String str_language) {
        this.f12c = context;
        this.signs = arrayList != null ? arrayList : new ArrayList<>();
        this.str_language = str_language != null ? str_language : "gujarati";

        if (context != null) {
            this.pref = new Task_PreferenceClass(context);
            this.interval = pref.getAdsStatus("NativeAdIntervalCount");
            this.isAdEnabled = pref.getInt("NativeAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(context);
            this.isRewardGateEnabled = pref.getAdsStatus("RewardUnlockEnabled") == 1;
            this.freeLimit = pref.getAdsStatus("FreeSignsCount");
            this.isUnlocked = pref.getInt("is_signs_unlocked", 0) == 1 || !isRewardGateEnabled;
        } else {
            this.pref = null;
            this.interval = 5;
            this.isAdEnabled = false;
            this.isRewardGateEnabled = false;
            this.freeLimit = 8;
            this.isUnlocked = true;
        }
    }

    private boolean isLocked() {
        return !isUnlocked && isRewardGateEnabled && signs.size() > freeLimit;
    }

    private int getEffectiveSignsCount() {
        return isLocked() ? freeLimit : signs.size();
    }

    private boolean isAdPosition(int position) {
        if (!isAdEnabled || interval <= 0) return false;
        return (position + 1) % (interval + 1) == 0;
    }

    private int getRealPosition(int position) {
        if (!isAdEnabled || interval <= 0) return position;
        return position - (position / (interval + 1));
    }

    @Override
    public int getViewTypeCount() {
        return 3;
    }

    @Override
    public int getItemViewType(int position) {
        if (isLocked() && position == getCount() - 1) {
            return VIEW_TYPE_UNLOCK;
        }
        return isAdPosition(position) ? VIEW_TYPE_AD : VIEW_TYPE_ITEM;
    }

    @Override
    public int getCount() {
        int effCount = getEffectiveSignsCount();
        if (effCount == 0) return 0;
        int totalAds = (isAdEnabled && interval > 0) ? (effCount / interval) : 0;
        int total = effCount + totalAds;
        return isLocked() ? total + 1 : total;
    }

    @Override
    public Object getItem(int i) {
        if (getItemViewType(i) != VIEW_TYPE_ITEM) return null;
        int realPos = getRealPosition(i);
        if (realPos >= 0 && realPos < this.signs.size()) {
            return this.signs.get(realPos);
        }
        return null;
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        if (this.inflater == null) {
            this.inflater = (LayoutInflater) this.f12c.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        }

        int viewType = getItemViewType(i);

        if (viewType == VIEW_TYPE_UNLOCK) {
            if (view == null || view.findViewById(R.id.btn_watch_unlock) == null) {
                view = this.inflater.inflate(R.layout.task_item_unlock_card, viewGroup, false);
            }
            TextView tvBadge = view.findViewById(R.id.tv_badge);
            TextView tvTitle = view.findViewById(R.id.tv_unlock_title);
            TextView tvDesc = view.findViewById(R.id.tv_unlock_desc);
            View btnUnlock = view.findViewById(R.id.btn_watch_unlock);

            int remaining = Math.max(0, this.signs.size() - freeLimit);

            if ("gujarati".equalsIgnoreCase(this.str_language)) {
                if (tvBadge != null) tvBadge.setText("🔒 પ્રીમિયમ ટ્રાફિક ચિહ્નો");
                if (tvTitle != null) tvTitle.setText(remaining + "+ વધુ ટ્રાફિક ચિહ્નો અનલોક કરો");
                if (tvDesc != null) tvDesc.setText("RTO પરીક્ષાની સંપૂર્ણ તૈયારી માટે ૧ નાનો વીડિયો જોઈને બાકીના તમામ ટ્રાફિક ચિહ્નો ફ્રીમાં અનલોક કરો.");
                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 વીડિયો જુઓ અને અનલોક કરો");
            } else if ("hindi".equalsIgnoreCase(this.str_language)) {
                if (tvBadge != null) tvBadge.setText("🔒 प्रीमियम ट्रैफिक प्रतीक");
                if (tvTitle != null) tvTitle.setText(remaining + "+ और ट्रैफिक प्रतीक अनलॉक करें");
                if (tvDesc != null) tvDesc.setText("RTO परीक्षा की पूरी तैयारी के लिए १ छोटा वीडियो देखकर सभी ट्रैफिक प्रतीक मुफ्त में अनलॉक करें।");
                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 वीडियो देखें और अनलॉक करें");
            } else {
                if (tvBadge != null) tvBadge.setText("🔒 PREMIUM TRAFFIC SIGNS");
                if (tvTitle != null) tvTitle.setText("Unlock " + remaining + "+ More Traffic Signs");
                if (tvDesc != null) tvDesc.setText("Watch a short video ad to unlock all remaining traffic signs for free.");
                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 Watch Video to Unlock");
            }

            if (btnUnlock != null) {
                btnUnlock.setOnClickListener(v -> {
                    if (f12c instanceof Activity) {
                        Activity activity = (Activity) f12c;
                        Task_RewardVideoManager.showRewardVideoAd(activity, new Task_RewardVideoManager.OnRewardAdLoadInterface() {
                            @Override
                            public void onAdClose(boolean isWithReward) {
                                if (isWithReward) {
                                    isUnlocked = true;
                                    if (pref != null) pref.setInt("is_signs_unlocked", 1);
                                    notifyDataSetChanged();
                                    String msg = "gujarati".equalsIgnoreCase(str_language) ? "🎉 તમામ ટ્રાફિક ચિહ્નો સફળતાપૂર્વક અનલોક થયા!" :
                                            ("hindi".equalsIgnoreCase(str_language) ? "🎉 सभी ट्रैफिक प्रतीक सफलतापूर्वक अनलॉक हो गए!" : "🎉 All traffic signs unlocked successfully!");
                                    Toast.makeText(f12c, msg, Toast.LENGTH_LONG).show();
                                } else {
                                    String cancelMsg = "gujarati".equalsIgnoreCase(str_language) ? "અનલોક કરવા માટે કૃપા કરીને આખો વીડિયો જુઓ." :
                                            ("hindi".equalsIgnoreCase(str_language) ? "अनलॉक करने के लिए कृपया पूरा वीडियो देखें।" : "Please watch the full video to unlock.");
                                    Toast.makeText(f12c, cancelMsg, Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onAdFail() {
                                isUnlocked = true;
                                if (pref != null) pref.setInt("is_signs_unlocked", 1);
                                notifyDataSetChanged();
                            }
                        });
                    }
                });
            }
            return view;
        }

        if (viewType == VIEW_TYPE_AD) {
            if (view == null || view.findViewById(R.id.native_ad_container) == null) {
                view = this.inflater.inflate(R.layout.task_item_native_ad_row, viewGroup, false);
            }
            RelativeLayout nativeAdContainer = view.findViewById(R.id.native_ad_container);
            if (nativeAdContainer != null && f12c instanceof Activity) {
                Activity activity = (Activity) f12c;
                if (!activity.isFinishing()) {
                    Task_NativeAdUtil.loadNativeAdForPosition(nativeAdContainer, activity, i, Task_NativeAdUtil.LayoutType.MEDIUM);
                }
            }
            return view;
        }

        if (view == null || view.findViewById(R.id.nameTxt) == null) {
            view = this.inflater.inflate(R.layout.task_m_model, viewGroup, false);
        }

        int realPos = getRealPosition(i);
        if (realPos >= 0 && realPos < this.signs.size()) {
            final String text = this.signs.get(realPos).getText();
            int image = this.signs.get(realPos).getImage();
            ((TextView) view.findViewById(R.id.nameTxt)).setText(text);
            ((ImageView) view.findViewById(R.id.movieImage)).setImageResource(image);
            view.setOnClickListener(view2 -> Toast.makeText(Task_CustomAdpter.this.f12c, text, Toast.LENGTH_SHORT).show());
        }
        return view;
    }
}
