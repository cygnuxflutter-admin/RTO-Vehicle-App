package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;



import android.app.Activity;

import android.content.Context;

import android.os.Handler;

import android.os.Looper;

import android.view.LayoutInflater;

import android.view.View;

import android.view.ViewGroup;

import android.widget.BaseAdapter;

import android.widget.LinearLayout;

import android.widget.ProgressBar;

import android.widget.RelativeLayout;

import android.widget.TextView;

import android.widget.Toast;



import com.vehicle.information.trending.rtoexam.rto.Task_Extra.Task_QueConstructor;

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



public class Task_QuestionListAdapter extends BaseAdapter {

    private static final int VIEW_TYPE_ITEM = 0;

    private static final int VIEW_TYPE_AD = 1;

    private static final int VIEW_TYPE_UNLOCK = 2;

    private static final int VIEW_TYPE_LOADER = 3;

    public static final String KEY_QUESTIONS_UNLOCK_TIMESTAMP = "questions_unlock_timestamp";
    public static final long TWENTY_FOUR_HOURS_MILLIS = 24L * 60L * 60L * 1000L; // 24-Hour Pass

    public static boolean isQuestionsPassActive(Task_PreferenceClass pref) {
        if (pref == null) return false;
        long lastUnlock = pref.getLong(KEY_QUESTIONS_UNLOCK_TIMESTAMP);
        if (lastUnlock <= 0) return false;
        long diff = System.currentTimeMillis() - lastUnlock;
        return diff >= 0 && diff < TWENTY_FOUR_HOURS_MILLIS;
    }



    private static final long AD_LOAD_TIMEOUT_MS = 3000L; // 3-second maximum wait buffer

    private static final long AD_POST_LOAD_SPIN_MS = 2000L; // 2-second loader spin after ad loads



    private final ArrayList<Task_QueConstructor> arrayList;

    private final Context context;

    private final LayoutInflater inflater;

    private final String str_language;

    private final int interval;

    private final boolean isAdEnabled;

    private final boolean isRewardGateEnabled;

    private final int freeLimit;

    private boolean isUnlocked;

    private final Task_PreferenceClass pref;



    // Smart Gated Loading: Paging sync with Native Ad rendering

    private int unlockedQuestionsCount;

    private final Set<Integer> unlockedAdPositions = new HashSet<>();

    private final Set<Integer> pendingLoaderPositions = new HashSet<>();

    private boolean isFragmentVisible = true;

    private final Map<Integer, Runnable> pendingTimeouts = new HashMap<>();

    private final Map<Integer, Runnable> pendingPostLoads = new HashMap<>();

    private final Handler timeoutHandler = new Handler(Looper.getMainLooper());



    public Task_QuestionListAdapter(Context context, ArrayList<Task_QueConstructor> arrayList, String str) {

        this.context = context;

        this.inflater = LayoutInflater.from(context);

        this.arrayList = new ArrayList<>();

        if (arrayList != null) {

            this.arrayList.addAll(arrayList);

        }

        this.str_language = str != null ? str : "english";



        if (context != null) {

            this.pref = new Task_PreferenceClass(context);

            int baseInterval = pref.getAdsStatus("NativeAdIntervalCount");

            this.interval = (baseInterval > 0) ? baseInterval : 4;

            this.isAdEnabled = pref.getInt("NativeAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(context);

            this.isRewardGateEnabled = pref.getAdsStatus("RewardUnlockEnabled") == 1;

            this.freeLimit = pref.getAdsStatus("FreeQuestionsCount");

            boolean isPassActive = isQuestionsPassActive(pref);
            this.isUnlocked = isPassActive || !isRewardGateEnabled;

        } else {

            this.pref = null;

            this.interval = 5;

            this.isAdEnabled = false;

            this.isRewardGateEnabled = false;

            this.freeLimit = 20;

            this.isUnlocked = true;

        }



        // Initialize first batch of questions (e.g. first 6 questions)

        int effTotal = getEffectiveQuestionsCount();

        boolean loaderEnabled = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(context);

        if (!isAdEnabled || interval <= 0 || effTotal <= interval || !loaderEnabled) {

            this.unlockedQuestionsCount = effTotal;

        } else {

            this.unlockedQuestionsCount = Math.min(interval + 1, effTotal);

        }

    }



    private boolean isLocked() {

        return !isUnlocked && isRewardGateEnabled && arrayList.size() > freeLimit;

    }



    private int getEffectiveQuestionsCount() {

        return isLocked() ? freeLimit : arrayList.size();

    }



    private boolean isAdPosition(int position) {

        if (!isAdEnabled || interval <= 0) return false;

        return (position + 1) % (interval + 1) == 0;

    }



    private int getRealPosition(int position) {

        if (!isAdEnabled || interval <= 0) return position;

        return position - (position / (interval + 1));

    }



    /**

     * Unlocks the next batch of questions once the Native Ad loads or 3s timer expires.

     */

    public void setFragmentVisible(boolean visible) {

        this.isFragmentVisible = visible;

        if (visible && context instanceof Activity) {

            ((Activity) context).runOnUiThread(this::notifyDataSetChanged);

        }

    }



    private int getCurrentLockedAdPosition() {

        int effCount = getEffectiveQuestionsCount();

        int currentQuestions = Math.min(unlockedQuestionsCount, effCount);

        if (interval <= 0) return -1;

        int total = currentQuestions + (currentQuestions / interval);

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



        long spinMs = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getNativeAdLoaderDurationMs(context);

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



        int effTotal = getEffectiveQuestionsCount();

        if (unlockedQuestionsCount < effTotal) {

            unlockedQuestionsCount = Math.min(unlockedQuestionsCount + interval, effTotal);

            if (context instanceof Activity) {

                ((Activity) context).runOnUiThread(this::notifyDataSetChanged);

            }

        }

    }



    private boolean isUnlockCardPosition(int position) {

        if (!isLocked()) return false;

        int effCount = getEffectiveQuestionsCount();

        int currentQuestions = Math.min(unlockedQuestionsCount, effCount);

        return currentQuestions >= effCount && position == getCount() - 1;

    }



    private boolean isLoaderPosition(int position) {

        if (!com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(context)) {

            return false;

        }

        int effCount = getEffectiveQuestionsCount();

        int currentQuestions = Math.min(unlockedQuestionsCount, effCount);

        if (currentQuestions >= effCount) return false;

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

        int effCount = getEffectiveQuestionsCount();

        if (effCount == 0) return 0;



        if (!isAdEnabled || interval <= 0) {

            return isLocked() ? effCount + 1 : effCount;

        }



        // Current unlocked questions (batch controlled)

        int currentQuestions = Math.min(unlockedQuestionsCount, effCount);

        int adsCount = currentQuestions / interval;

        int total = currentQuestions + adsCount;



        // If all available questions are shown and reward lock applies, show unlock card

        if (currentQuestions >= effCount && isLocked()) {

            total += 1;

        }



        boolean loaderEnabled = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(context);

        if (loaderEnabled) {

            for (int pos = interval; pos < total; pos += (interval + 1)) {

                if (!unlockedAdPositions.contains(pos)) {

                    int clamped = Math.min(pos + 2, total);

                    if (currentQuestions < effCount) {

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

        if (realPos >= 0 && realPos < this.arrayList.size()) {

            return this.arrayList.get(realPos);

        }

        return null;

    }



    @Override

    public long getItemId(int i) {

        return i;

    }



    @Override

    public View getView(int i, View view, ViewGroup viewGroup) {

        int viewType = getItemViewType(i);



        if (viewType == VIEW_TYPE_LOADER) {

            if (view == null || view.findViewById(R.id.layout_footer_loader) == null) {

                view = this.inflater.inflate(R.layout.task_item_footer_loader, viewGroup, false);

            }

            TextView tvLoadingText = view.findViewById(R.id.tv_footer_loading_text);

            if (tvLoadingText != null) {

                tvLoadingText.setText(Task_LoaderLanguageHelper.getQuestionsLoadingText(context, str_language));

            }



            int lockedAdPos = getCurrentLockedAdPosition();

            if (lockedAdPos != -1 && isFragmentVisible) {

                triggerLoaderCountdown(lockedAdPos);

            }

            return view;

        }



        if (viewType == VIEW_TYPE_UNLOCK) {

            if (view == null) {

                view = this.inflater.inflate(R.layout.task_item_unlock_card, viewGroup, false);

            }

            TextView tvBadge = view.findViewById(R.id.tv_badge);

            TextView tvTitle = view.findViewById(R.id.tv_unlock_title);

            TextView tvDesc = view.findViewById(R.id.tv_unlock_desc);

            View btnUnlock = view.findViewById(R.id.btn_watch_unlock);



            int remaining = Math.max(0, this.arrayList.size() - freeLimit);



            if ("gujarati".equalsIgnoreCase(this.str_language)) {

                if (tvBadge != null) tvBadge.setText("🔒 ૨૪ કલાક પાસ - પ્રશ્ન બેંક");

                if (tvTitle != null) tvTitle.setText(remaining + "+ વધુ પ્રશ્નો અનલોક કરો");

                if (tvDesc != null) tvDesc.setText("૨૪ કલાક માટે તમામ પ્રશ્નો વાંચવા માટે એક નાનો વિડીયો જુઓ.");

                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 ૨૪ કલાક માટે અનલોક કરો");

            } else if ("hindi".equalsIgnoreCase(this.str_language)) {

                if (tvBadge != null) tvBadge.setText("🔒 प्रीमियम प्रश्न बैंक");

                if (tvTitle != null) tvTitle.setText(remaining + "+ और प्रश्न अनलॉक करें");

                if (tvDesc != null) tvDesc.setText("RTO परीक्षा पास करने के लिए सभी प्रश्नों को अनलॉक करने हेतु एक छोटा वीडियो देखें।");

                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 २४ घंटे के लिए अनलॉक करें");

            } else {

                if (tvBadge != null) tvBadge.setText("🔒 PREMIUM QUESTION BANK");

                if (tvTitle != null) tvTitle.setText("Unlock " + remaining + "+ More Questions");

                if (tvDesc != null) tvDesc.setText("Watch a short video ad to unlock all remaining questions for free.");

                if (btnUnlock instanceof TextView) ((TextView) btnUnlock).setText("🎬 Watch Video to Unlock (24h)");

            }



            if (btnUnlock != null) {

                btnUnlock.setOnClickListener(v -> {

                    if (context instanceof Activity) {

                        Activity activity = (Activity) context;

                        Task_RewardVideoManager.showRewardVideoAd(activity, new Task_RewardVideoManager.OnRewardAdLoadInterface() {

                            @Override

                            public void onAdClose(boolean isWithReward) {

                                if (isWithReward) {

                                    isUnlocked = true;

                                    if (pref != null) { pref.setLong(KEY_QUESTIONS_UNLOCK_TIMESTAMP, System.currentTimeMillis()); pref.setInt("is_questions_unlocked", 0); }

                                    // Expand to include next batch with +1 question after ad!

                                    int currentBatches = unlockedQuestionsCount / interval;

                                    int nextBatchQuestions = (currentBatches + 1) * interval + 1;

                                    unlockedQuestionsCount = Math.min(nextBatchQuestions, arrayList.size());

                                    notifyDataSetChanged();

                                    String msg = "gujarati".equalsIgnoreCase(str_language) ? "🎉 બધા પ્રશ્નો ૨૪ કલાક માટે અનલોક થયા!" :

                                            ("hindi".equalsIgnoreCase(str_language) ? "🎉 सभी प्रश्न सफलतापूर्वक अनलॉक हो गए!" : "🎉 All questions unlocked successfully!");

                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show();

                                } else {

                                    String cancelMsg = "gujarati".equalsIgnoreCase(str_language) ? "અનલોક કરવા માટે કૃપા કરીને આખો વિડીયો જુઓ." :

                                            ("hindi".equalsIgnoreCase(str_language) ? "अनलॉक करने के लिए कृपया पूरा वीडियो देखें।" : "Please watch the full video to unlock.");

                                    Toast.makeText(context, cancelMsg, Toast.LENGTH_SHORT).show();

                                }

                            }



                            @Override

                            public void onAdFail() {

                                isUnlocked = true;

                                if (pref != null) { pref.setLong(KEY_QUESTIONS_UNLOCK_TIMESTAMP, System.currentTimeMillis()); pref.setInt("is_questions_unlocked", 0); }

                                int currentBatches = unlockedQuestionsCount / interval;

                                int nextBatchQuestions = (currentBatches + 1) * interval + 1;

                                unlockedQuestionsCount = Math.min(nextBatchQuestions, arrayList.size());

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

            if (nativeAdContainer != null && context instanceof Activity) {

                Activity activity = (Activity) context;

                if (!activity.isFinishing() && !activity.isDestroyed()) {

                    Task_NativeAdUtil.loadNativeAdForPosition(nativeAdContainer, activity, adPosition, Task_NativeAdUtil.LayoutType.MEDIUM, null);

                }

            }

            return view;

        }



        if (view == null) {

            view = this.inflater.inflate(R.layout.task_add_questions, viewGroup, false);

        }



        TextView textView = view.findViewById(R.id.tv_question);

        TextView textView2 = view.findViewById(R.id.tv_question_data);

        TextView textView3 = view.findViewById(R.id.tv_answer);

        TextView textView4 = view.findViewById(R.id.tv_answer_data);



        int realPos = getRealPosition(i);

        if (realPos >= 0 && realPos < this.arrayList.size()) {

            Task_QueConstructor q = this.arrayList.get(realPos);



            if ("gujarati".equalsIgnoreCase(this.str_language)) {

                textView.setText("પ્રશ્ન");

                textView3.setText("જવાબ");

            } else if ("hindi".equalsIgnoreCase(this.str_language)) {

                textView.setText("प्रश्न");

                textView3.setText("उत्तर");

            } else {

                textView.setText("Que");

                textView3.setText("Ans");

            }



            textView2.setText(q.getQuestion());

            textView4.setText(q.getAnswer());

        }



        return view;

    }

}

