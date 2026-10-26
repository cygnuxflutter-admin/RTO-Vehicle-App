package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RewardVideoManager;

import java.util.concurrent.TimeUnit;

public class Task_ExamDailyLimitManager {

    private static final String TAG = "ExamDailyLimit";
    public static final String KEY_LAST_FREE_EXAM_TIME = "last_free_exam_timestamp";
    public static final long TWENTY_FOUR_HOURS_MILLIS = 24L * 60L * 60L * 1000L; // 24 Hours

    /**
     * Checks if the user is eligible for a free exam attempt.
     * Returns true if user has never taken an exam or 24 hours have elapsed since the last free attempt.
     */
    public static boolean canTakeFreeExam(Context context) {
        if (context == null) return true;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        long lastTime = pref.getLong(KEY_LAST_FREE_EXAM_TIME);
        if (lastTime <= 0) {
            return true;
        }

        long diff = System.currentTimeMillis() - lastTime;
        // If 24 hours have passed or device clock was manually set backwards significantly
        return diff >= TWENTY_FOUR_HOURS_MILLIS || diff < 0;
    }

    /**
     * Marks the daily free exam attempt as used at current timestamp.
     */
    public static void recordFreeExamUsed(Context context) {
        if (context == null) return;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        long now = System.currentTimeMillis();
        pref.setLong(KEY_LAST_FREE_EXAM_TIME, now);
        Log.d(TAG, "Recorded daily free exam used at: " + now);
    }

    /**
     * Gets milliseconds remaining until the next free exam attempt unlocks.
     */
    public static long getRemainingMillis(Context context) {
        if (context == null) return 0;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        long lastTime = pref.getLong(KEY_LAST_FREE_EXAM_TIME);
        if (lastTime <= 0) return 0;

        long diff = System.currentTimeMillis() - lastTime;
        if (diff >= TWENTY_FOUR_HOURS_MILLIS || diff < 0) {
            return 0;
        }
        return TWENTY_FOUR_HOURS_MILLIS - diff;
    }

    /**
     * Formats remaining time nicely in Gujarati, Hindi, or English.
     */
    public static String getFormattedRemainingTime(Context context, String language) {
        long remaining = getRemainingMillis(context);
        if (remaining <= 0) {
            if ("gujarati".equalsIgnoreCase(language)) return "હમણાં ઉપલબ્ધ";
            if ("hindi".equalsIgnoreCase(language)) return "अभी उपलब्ध";
            return "Available now";
        }

        long hours = TimeUnit.MILLISECONDS.toHours(remaining);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(remaining) - TimeUnit.HOURS.toMinutes(hours);

        if ("gujarati".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " કલાક " + minutes + " મિનિટ";
            } else if (minutes > 0) {
                return minutes + " મિનિટ";
            } else {
                return "૧ મિનિટથી ઓછો સમય";
            }
        } else if ("hindi".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " घंटे " + minutes + " मिनट";
            } else if (minutes > 0) {
                return minutes + " मिनट";
            } else {
                return "१ मिनट से कम";
            }
        } else {
            if (hours > 0) {
                return hours + "h " + minutes + "m";
            } else if (minutes > 0) {
                return minutes + "m";
            } else {
                return "< 1m";
            }
        }
    }

    /**
     * Shows a customized dialog prompting the user that their 24h free attempt has been used,
     * and they must watch a rewarded video ad to unlock an extra attempt.
     */
    public static void showRewardAdDialog(final Activity activity, final String language, final Runnable onUnlocked) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.task_dialog_exam_reward);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
            int maxDialogWidth = (int) (420 * activity.getResources().getDisplayMetrics().density);
            int finalWidth = Math.min(screenWidth, maxDialogWidth);
            dialog.getWindow().setLayout(finalWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setGravity(android.view.Gravity.CENTER);
        }
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(true);

        TextView tvBadge = dialog.findViewById(R.id.tv_dialog_badge);
        TextView tvTitle = dialog.findViewById(R.id.tv_dialog_title);
        TextView tvMessage = dialog.findViewById(R.id.tv_dialog_message);
        TextView tvTimer = dialog.findViewById(R.id.tv_dialog_timer);
        TextView btnWatchAd = dialog.findViewById(R.id.btn_dialog_watch_ad);
        TextView btnCancel = dialog.findViewById(R.id.btn_dialog_cancel);

        String timeLeft = getFormattedRemainingTime(activity, language);

        if ("gujarati".equalsIgnoreCase(language)) {
            tvBadge.setText("૨૪ કલાક મર્યાદા");
            tvTitle.setText("પરીક્ષા અનલૉક કરો 🎬");
            tvMessage.setText("તમે આજના દિવસની ૧ મફત પરીક્ષા આપી દીધી છે.\n૨૪ કલાકમાં ૧ મફત પરીક્ષા મળે છે. બીજી પરીક્ષા શરૂ કરવા માટે ટૂંકી વિડિયો જાહેરાત જુઓ.");
            tvTimer.setText("⏳ આગળની મફત પરીક્ષા: " + timeLeft + " પછી");
            btnWatchAd.setText("વિડિયો જાહેરાત જુઓ 🎬");
            btnCancel.setText("રદ કરો");
        } else if ("hindi".equalsIgnoreCase(language)) {
            tvBadge.setText("२४ घंटे की सीमा");
            tvTitle.setText("परीक्षा अनलॉक करें 🎬");
            tvMessage.setText("आप आज की १ मुफ्त परीक्षा दे चुके हैं।\n२४ घंटे में केवल १ मुफ्त परीक्षा मिलती है। दोबारा परीक्षा देने के लिए एक छोटा वीडियो विज्ञापन देखें।");
            tvTimer.setText("⏳ अगली मुफ्त परीक्षा: " + timeLeft + " बाद");
            btnWatchAd.setText("वीडियो विज्ञापन देखें 🎬");
            btnCancel.setText("रद्द करें");
        } else {
            tvBadge.setText("24 HOURS LIMIT");
            tvTitle.setText("Unlock Exam Attempt 🎬");
            tvMessage.setText("You have completed your 1 free exam today.\nWatch a short video ad to start another exam attempt right away!");
            tvTimer.setText("⏳ Next free exam in: " + timeLeft);
            btnWatchAd.setText("Watch Video Ad to Play 🎬");
            btnCancel.setText("Cancel");
        }

        btnWatchAd.setOnClickListener(v -> {
            Task_AnalyticsManager.getInstance(activity).trackRewardPopupAccepted("daily_exam_limit", "exam_limit_dialog");
            dialog.dismiss();
            Log.d(TAG, "User clicked Watch Ad to unlock exam.");
            Task_RewardVideoManager.showRewardVideoAd(activity, new Task_RewardVideoManager.OnRewardAdLoadInterface() {
                @Override
                public void onAdClose(boolean isWithReward) {
                    if (activity.isFinishing() || activity.isDestroyed()) return;

                    if (isWithReward) {
                        Log.d(TAG, "Reward granted! Unlocking exam.");
                        String successMsg;
                        if ("gujarati".equalsIgnoreCase(language)) {
                            successMsg = "🎉 પરીક્ષા અનલૉક થઈ ગઈ! શરૂ થઈ રહી છે...";
                        } else if ("hindi".equalsIgnoreCase(language)) {
                            successMsg = "🎉 परीक्षा अनलॉक हो गई! शुरू हो रही है...";
                        } else {
                            successMsg = "🎉 Exam unlocked! Starting...";
                        }
                        Toast.makeText(activity, successMsg, Toast.LENGTH_SHORT).show();

                        if (onUnlocked != null) {
                            onUnlocked.run();
                        }
                    } else {
                        Log.w(TAG, "User skipped or cancelled the reward video.");
                        String cancelMsg;
                        if ("gujarati".equalsIgnoreCase(language)) {
                            cancelMsg = "⚠️ પરીક્ષા આપવા માટે વિડિઓ પૂરો જોવો જરૂરી છે.";
                        } else if ("hindi".equalsIgnoreCase(language)) {
                            cancelMsg = "⚠️ परीक्षा देने के लिए पूरा वीडियो देखना आवश्यक है।";
                        } else {
                            cancelMsg = "⚠️ You must watch the complete video ad to unlock the exam.";
                        }
                        Toast.makeText(activity, cancelMsg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onAdFail() {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    Log.e(TAG, "Reward ad failed to load/show.");
                    String failMsg;
                    if ("gujarati".equalsIgnoreCase(language)) {
                        failMsg = "વિડિયો લોડ થઈ શક્યો નથી. કૃપા કરીને થોડીવાર પછી પ્રયત્ન કરો.";
                    } else if ("hindi".equalsIgnoreCase(language)) {
                        failMsg = "वीडियो लोड नहीं हो सका। कृपया थोड़ी देर बाद पुनः प्रयास करें।";
                    } else {
                        failMsg = "Video ad could not be loaded. Please try again later.";
                    }
                    Toast.makeText(activity, failMsg, Toast.LENGTH_SHORT).show();
                    if (onUnlocked != null) {
                        onUnlocked.run();
                    }
                }
            });
        });

        btnCancel.setOnClickListener(v -> { Task_AnalyticsManager.getInstance(activity).trackRewardPopupDismissed("daily_exam_limit", "exam_limit_dialog"); dialog.dismiss(); });

        Task_AnalyticsManager.getInstance(activity).trackRewardPopupShown("daily_exam_limit", "exam_limit_dialog");
        dialog.show();
    }

    /**
     * Resets the daily free exam timer (for development / testing).
     */
    public static void resetDailyLimitForTesting(Context context) {
        if (context == null) return;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        pref.setLong(KEY_LAST_FREE_EXAM_TIME, 0);
        Log.d(TAG, "Daily exam limit reset for testing.");
    }
}
