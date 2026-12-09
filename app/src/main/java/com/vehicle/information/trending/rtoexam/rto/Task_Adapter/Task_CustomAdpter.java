package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;



import android.app.Activity;

import android.content.Context;

import android.os.Handler;

import android.os.Looper;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.BaseAdapter;

import android.widget.ImageView;

import android.widget.LinearLayout;

import android.widget.RelativeLayout;

import android.widget.TextView;

import android.widget.Toast;



import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_SignModel;

import com.vehicle.information.trending.rtoexam.rto.R;

import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;

import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RewardVideoManager;

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LoaderLanguageHelper;

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;

import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;



import java.util.ArrayList;

import java.util.HashMap;

import java.util.HashSet;

import java.util.Map;

import java.util.Set;



public class Task_CustomAdpter extends BaseAdapter {

    private static final int VIEW_TYPE_ITEM = 0;

    private static final int VIEW_TYPE_AD = 1;

    private static final int VIEW_TYPE_UNLOCK = 2;

    private static final int VIEW_TYPE_LOADER = 3;

    public static final String KEY_SIGNS_UNLOCK_TIMESTAMP = "traffic_signs_unlock_timestamp";
    public static final long TWENTY_FOUR_HOURS_MILLIS = 24L * 60L * 60L * 1000L; // 24-Hour Pass

    public static boolean isSignsPassActive(Task_PreferenceClass pref) {
        if (pref == null) return false;
        long lastUnlock = pref.getLong(KEY_SIGNS_UNLOCK_TIMESTAMP);
        if (lastUnlock <= 0) return false;
        long diff = System.currentTimeMillis() - lastUnlock;
        return diff >= 0 && diff < TWENTY_FOUR_HOURS_MILLIS;
    }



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



    // Smart Gated Loading: Paging sync with Native Ad rendering

    private int unlockedSignsCount;

    private final Set<Integer> unlockedAdPositions = new HashSet<>();

    private final Set<Integer> pendingLoaderPositions = new HashSet<>();

    private boolean isFragmentVisible = true;

    private final Map<Integer, Runnable> pendingTimeouts = new HashMap<>();

    private final Map<Integer, Runnable> pendingPostLoads = new HashMap<>();

    private final Handler timeoutHandler = new Handler(Looper.getMainLooper());

    private static final long AD_LOAD_TIMEOUT_MS = 3000L;

    private static final long AD_POST_LOAD_SPIN_MS = 2000L;



    public Task_CustomAdpter(Context context, ArrayList<Task_SignModel> arrayList) {

        this(context, arrayList, "gujarati");

    }



    public Task_CustomAdpter(Context context, ArrayList<Task_SignModel> arrayList, String str_language) {

        this.f12c = context;

        this.signs = arrayList != null ? arrayList : new ArrayList<>();

        this.str_language = str_language != null ? str_language : "gujarati";



        if (context != null) {

            this.pref = new Task_PreferenceClass(context);

            int baseInterval = pref.getAdsStatus("NativeAdIntervalCount");

            this.interval = (baseInterval > 0) ? baseInterval : 4;

            this.isAdEnabled = pref.getInt("NativeAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(context);

            this.isRewardGateEnabled = pref.getAdsStatus("RewardUnlockEnabled") == 1;

            this.freeLimit = pref.getAdsStatus("FreeSignsCount");

            boolean isPassActive = isSignsPassActive(pref);
        this.isUnlocked = isPassActive || !isRewardGateEnabled;

        } else {

            this.pref = null;

            this.interval = 5;

            this.isAdEnabled = false;

            this.isRewardGateEnabled = false;

            this.freeLimit = 8;

            this.isUnlocked = true;

        }



        int effTotal = getEffectiveSignsCount();

        boolean loaderEnabled = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(f12c);

        if (!isAdEnabled || interval <= 0 || effTotal <= interval || !loaderEnabled) {

            this.unlockedSignsCount = effTotal;

        } else {

            this.unlockedSignsCount = Math.min(interval + 1, effTotal);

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



    public void setFragmentVisible(boolean visible) {

        this.isFragmentVisible = visible;

        if (visible && f12c instanceof Activity) {

            ((Activity) f12c).runOnUiThread(this::notifyDataSetChanged);

        }

    }



    private int getCurrentLockedAdPosition() {

        int effCount = getEffectiveSignsCount();

        int currentSigns = Math.min(unlockedSignsCount, effCount);

        if (interval <= 0) return -1;

        int total = currentSigns + (currentSigns / interval);

        for (int pos = interval; pos < total; pos += (interval + 1)) {

            if (!unlockedAdPositions.contains(pos)) {

                return pos;

            }

        }

        return -1;

    }



    private void triggerLoaderCountdown(int adPos) {

        if (unlockedAdPositions.contains(adPos) || pendingLoaderPositions.contains(adPos)) {

            return;

        }

        pendingLoaderPositions.add(adPos);



        long spinMs = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getNativeAdLoaderDurationMs(f12c);

        if (spinMs <= 0) {

            pendingLoaderPositions.remove(adPos);

            unlockNextBatch(adPos);

        } else {

            timeoutHandler.postDelayed(() -> {

                pendingLoaderPositions.remove(adPos);

                unlockNextBatch(adPos);

            }, spinMs);

        }

    }



    private synchronized void unlockNextBatch(int adPos) {

        if (unlockedAdPositions.contains(adPos)) return;

        unlockedAdPositions.add(adPos);

        pendingLoaderPositions.remove(adPos);



        int effTotal = getEffectiveSignsCount();

        if (unlockedSignsCount < effTotal) {

            unlockedSignsCount = Math.min(unlockedSignsCount + interval, effTotal);

            if (f12c instanceof Activity) {

                ((Activity) f12c).runOnUiThread(this::notifyDataSetChanged);

            }

        }

    }



    private boolean isUnlockCardPosition(int position) {

        if (!isLocked()) return false;

        int effCount = getEffectiveSignsCount();

        int currentSigns = Math.min(unlockedSignsCount, effCount);

        return currentSigns >= effCount && position == getCount() - 1;

    }



    private boolean isLoaderPosition(int position) {

        if (!com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(f12c)) {

            return false;

        }

        int effCount = getEffectiveSignsCount();

        int currentSigns = Math.min(unlockedSignsCount, effCount);

        if (currentSigns >= effCount) return false;

        return position == getCount() - 1;

    }



    @Override

    public boolean areAllItemsEnabled() {

        return false;

    }



    @Override

    public boolean isEnabled(int position) {

        return getItemViewType(position) == VIEW_TYPE_ITEM;

    }



    @Override

    public int getViewTypeCount() {

        return 4;

    }



    @Override

    public int getItemViewType(int position) {

        if (isUnlockCardPosition(position)) {

            return VIEW_TYPE_UNLOCK;

        }

        if (isLoaderPosition(position)) {

            return VIEW_TYPE_LOADER;

        }

        return isAdPosition(position) ? VIEW_TYPE_AD : VIEW_TYPE_ITEM;

    }



    @Override

    public int getCount() {

        int effCount = getEffectiveSignsCount();

        if (effCount == 0) return 0;

        int currentSigns = Math.min(unlockedSignsCount, effCount);

        if (!isAdEnabled || interval <= 0) {

            return isLocked() ? effCount + 1 : effCount;

        }

        int adsCount = currentSigns / interval;

        int total = currentSigns + adsCount;

        if (isLocked() && currentSigns >= effCount) {

            total += 1;

        }



        boolean loaderEnabled = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(f12c);

        if (loaderEnabled) {

            for (int pos = interval; pos < total; pos += (interval + 1)) {

                if (!unlockedAdPositions.contains(pos)) {

                    int clamped = Math.min(pos + 2, total);

                    if (currentSigns < effCount) {

                        return clamped + 1;

                    }

                    return clamped;

                }

            }

        }

        return total;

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



        if (viewType == VIEW_TYPE_LOADER) {

            if (view == null || view.findViewById(R.id.layout_footer_loader) == null) {

                view = this.inflater.inflate(R.layout.task_item_footer_loader, viewGroup, false);

            }

            TextView tvLoadingText = view.findViewById(R.id.tv_footer_loading_text);

            if (tvLoadingText != null) {

                tvLoadingText.setText(Task_LoaderLanguageHelper.getSignsLoadingText(f12c, str_language));

            }



            int lockedAdPos = getCurrentLockedAdPosition();

            if (lockedAdPos != -1 && isFragmentVisible) {

                triggerLoaderCountdown(lockedAdPos);

            }

            return view;

        }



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

                if (tvBadge != null) tvBadge.setText("🔒 ૨૪ કલાક પાસ - ટ્રાફિક ચિહ્નો");

                if (tvTitle != null) tvTitle.setText(remaining + "+ વધુ ટ્રાફિક ચિહ્નો અનલોક કરો");

                if (tvDesc != null) tvDesc.setText("૨૪ કલાક માટે તમામ ટ્રાફિક ચિહ્નો અનલોક કરવા માટે એક નાનો વિડીયો જુઓ.");

                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 ૨૪ કલાક માટે અનલોક કરો");

            } else if ("hindi".equalsIgnoreCase(this.str_language)) {

                if (tvBadge != null) tvBadge.setText("🔒 प्रीमियम ट्रैफिक प्रतीक");

                if (tvTitle != null) tvTitle.setText(remaining + "+ और ट्रैफिक प्रतीक अनलॉक करें");

                if (tvDesc != null) tvDesc.setText("RTO परीक्षा की पूरी तैयारी के लिए १ छोटा वीडियो देखकर सभी ट्रैफिक प्रतीक मुफ्त में अनलॉक करें।");

                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 २४ घंटे के लिए अनलॉक करें");

            } else if ("marathi".equalsIgnoreCase(this.str_language)) {

                if (tvBadge != null) tvBadge.setText("🔒 २४ तास पास - वाहतूक चिन्हे");

                if (tvTitle != null) tvTitle.setText(remaining + "+ अधिक वाहतूक चिन्हे अनलॉक करा");

                if (tvDesc != null) tvDesc.setText("२४ तासांसाठी सर्व वाहतूक चिन्हे अनलॉक करण्यासाठी एक छोटा व्हिडिओ पहा.");

                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 २४ तासांसाठी अनलॉक करा");

            } else if ("kannada".equalsIgnoreCase(this.str_language)) {

                if (tvBadge != null) tvBadge.setText("🔒 24 ಗಂಟೆಗಳ ಪಾಸ್ - ಸಂಚಾರ ಚಿಹ್ನೆಗಳು");

                if (tvTitle != null) tvTitle.setText(remaining + "+ ಹೆಚ್ಚಿನ ಸಂಚಾರ ಚಿಹ್ನೆಗಳನ್ನು ಅನ್‌ಲಾಕ್ ಮಾಡಿ");

                if (tvDesc != null) tvDesc.setText("24 ಗಂಟೆಗಳ ಕಾಲ ಎಲ್ಲಾ ಸಂಚಾರ ಚಿಹ್ನೆಗಳನ್ನು ಅನ್‌ಲಾಕ್ ಮಾಡಲು ಒಂದು ಸಣ್ಣ ವೀಡಿಯೊ ನೋಡಿ.");

                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 24 ಗಂಟೆಗಳ ಕಾಲ ಅನ್‌ಲಾಕ್ ಮಾಡಿ");

            } else if ("telugu".equalsIgnoreCase(this.str_language)) {

                if (tvBadge != null) tvBadge.setText("🔒 24 గంటల పాస్ - ట్రాఫిక్ గుర్తులు");

                if (tvTitle != null) tvTitle.setText(remaining + "+ మరిన్ని ట్రాఫిక్ గుర్తులను అన్‌లాక్ చేయండి");

                if (tvDesc != null) tvDesc.setText("24 గంటల పాటు అన్ని ట్రాఫిక్ గుర్తులను అన్‌లాక్ చేయడానికి ఒక చిన్న వీడియో చూడండి.");

                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 24 గంటల కోసం అన్‌లాక్ చేయండి");

            } else if ("tamil".equalsIgnoreCase(this.str_language)) {

                if (tvBadge != null) tvBadge.setText("🔒 24 மணிநேர பாஸ் - சாலை சின்னங்கள்");

                if (tvTitle != null) tvTitle.setText(remaining + "+ கூடுதல் சாலை சின்னங்களைத் திறக்கவும்");

                if (tvDesc != null) tvDesc.setText("24 மணிநேரத்திற்கு அனைத்து சாலை சின்னங்களையும் திறக்க ஒரு சிறிய வீடியோவைப் பார்க்கவும்.");

                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 24 மணிநேரத்திற்கு திறக்கவும்");

            } else {

                if (tvBadge != null) tvBadge.setText("🔒 PREMIUM TRAFFIC SIGNS");

                if (tvTitle != null) tvTitle.setText("Unlock " + remaining + "+ More Traffic Signs");

                if (tvDesc != null) tvDesc.setText("Watch a short video ad to unlock all remaining traffic signs for free.");

                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 Watch Video to Unlock (24h)");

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

                                    if (pref != null) { pref.setLong(KEY_SIGNS_UNLOCK_TIMESTAMP, System.currentTimeMillis()); pref.setInt("is_signs_unlocked", 0); }

                                    // Expand to include next batch with +1 sign after ad!

                                    int currentBatches = unlockedSignsCount / interval;

                                    int nextBatchSigns = (currentBatches + 1) * interval + 1;

                                    unlockedSignsCount = Math.min(nextBatchSigns, signs.size());

                                    notifyDataSetChanged();

                                    String msg = "gujarati".equalsIgnoreCase(str_language) ? "🎉 તમામ ટ્રાફિક ચિહ્નો ૨૪ કલાક માટે અનલોક થયા!" :
                                            ("hindi".equalsIgnoreCase(str_language) ? "🎉 सभी ट्रैफिक प्रतीक सफलतापूर्वक अनलॉक हो गए!" :
                                            ("marathi".equalsIgnoreCase(str_language) ? "🎉 सर्व वाहतूक चिन्हे २४ तासांसाठी अनलॉक झाली!" :
                                            ("kannada".equalsIgnoreCase(str_language) ? "🎉 ಎಲ್ಲಾ ಸಂಚಾರ ಚಿಹ್ನೆಗಳು 24 ಗಂಟೆಗಳ ಕಾಲ ಅನ್‌ಲಾಕ್ ಆಗಿವೆ!" :
                                            ("telugu".equalsIgnoreCase(str_language) ? "🎉 అన్ని ట్రాఫిక్ గుర్తులు 24 గంటల పాటు అన్‌లాక్ చేయబడ్డాయి!" :
                                            ("tamil".equalsIgnoreCase(str_language) ? "🎉 அனைத்து சாலை சின்னங்களும் 24 மணிநேரத்திற்கு திறக்கப்பட்டன!" :
                                                    "🎉 All traffic signs unlocked successfully!")))));

                                    Toast.makeText(f12c, msg, Toast.LENGTH_LONG).show();

                                } else {

                                    String cancelMsg = "gujarati".equalsIgnoreCase(str_language) ? "અનલોક કરવા માટે કૃપા કરીને આખો વીડિયો જુઓ." :
                                            ("hindi".equalsIgnoreCase(str_language) ? "अनलॉक करने के लिए कृपया पूरा वीडियो देखें।" :
                                            ("marathi".equalsIgnoreCase(str_language) ? "अनलॉक करण्यासाठी कृपया पूर्ण व्हिडिओ पहा." :
                                            ("kannada".equalsIgnoreCase(str_language) ? "ಅನ್‌ಲಾಕ್ ಮಾಡಲು ದಯವಿಟ್ಟು ಪೂರ್ಣ ವೀಡಿಯೊ ನೋಡಿ." :
                                            ("telugu".equalsIgnoreCase(str_language) ? "అన్‌లాక్ చేయడానికి దయచేసి పూర్తి వీడియో చూడండి." :
                                            ("tamil".equalsIgnoreCase(str_language) ? "திறக்க தயவுசெய்து முழு வீடியோவையும் பார்க்கவும்." :
                                                    "Please watch the full video to unlock.")))));

                                    Toast.makeText(f12c, cancelMsg, Toast.LENGTH_SHORT).show();

                                }

                            }



                            @Override

                            public void onAdFail() {

                                isUnlocked = true;

                                if (pref != null) { pref.setLong(KEY_SIGNS_UNLOCK_TIMESTAMP, System.currentTimeMillis()); pref.setInt("is_signs_unlocked", 0); }

                                int currentBatches = unlockedSignsCount / interval;

                                int nextBatchSigns = (currentBatches + 1) * interval + 1;

                                unlockedSignsCount = Math.min(nextBatchSigns, signs.size());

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

            LinearLayout layoutNextLoader = view.findViewById(R.id.layout_next_loader);

            if (layoutNextLoader != null) layoutNextLoader.setVisibility(View.GONE);



            final int adPosition = i;

            if (nativeAdContainer != null && f12c instanceof Activity) {

                Activity activity = (Activity) f12c;

                if (!activity.isFinishing() && !activity.isDestroyed()) {

                    Task_NativeAdUtil.loadNativeAdForPosition(nativeAdContainer, activity, adPosition, Task_NativeAdUtil.LayoutType.MEDIUM, null);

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

