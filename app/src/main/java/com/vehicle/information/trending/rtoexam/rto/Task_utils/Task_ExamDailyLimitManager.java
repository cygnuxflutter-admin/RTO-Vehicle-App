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
    public static final String KEY_EXAM_PASS_UNLOCKED_TIME = "exam_pass_unlocked_timestamp";
    public static final long TWENTY_FOUR_HOURS_MILLIS = 24L * 60L * 60L * 1000L; // 24 Hours

    /**
     * Checks if the 24-hour Unlimited Exam Pass is currently active.
     */
    public static boolean isExamPassActive(Context context) {
        if (context == null) return false;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        long unlockTime = pref.getLong(KEY_EXAM_PASS_UNLOCKED_TIME);
        if (unlockTime <= 0) return false;

        long diff = System.currentTimeMillis() - unlockTime;
        return diff >= 0 && diff < TWENTY_FOUR_HOURS_MILLIS;
    }

    /**
     * Activates the 24-hour Unlimited Exam Pass upon completing a rewarded video ad.
     */
    public static void activateExamPass(Context context) {
        if (context == null) return;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        long now = System.currentTimeMillis();
        pref.setLong(KEY_EXAM_PASS_UNLOCKED_TIME, now);
        Log.d(TAG, "Activated 24-hour Unlimited Exam Pass at: " + now);
    }

    /**
     * Gets milliseconds remaining on the 24-hour Unlimited Exam Pass.
     */
    public static long getExamPassRemainingMillis(Context context) {
        if (context == null) return 0;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        long unlockTime = pref.getLong(KEY_EXAM_PASS_UNLOCKED_TIME);
        if (unlockTime <= 0) return 0;

        long diff = System.currentTimeMillis() - unlockTime;
        if (diff < 0 || diff >= TWENTY_FOUR_HOURS_MILLIS) return 0;
        return TWENTY_FOUR_HOURS_MILLIS - diff;
    }

    /**
     * Formats remaining time for the 24-hour Unlimited Exam Pass.
     */
    public static String getFormattedPassRemainingTime(Context context, String language) {
        long remaining = getExamPassRemainingMillis(context);
        return formatDuration(remaining, language);
    }

    /**
     * Checks if the user is eligible for a free exam attempt (daily_limit mode).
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
     * Formats remaining time nicely in Gujarati, Hindi, Marathi, Kannada, Telugu, Tamil or English.
     */
    public static String getFormattedRemainingTime(Context context, String language) {
        long remaining = getRemainingMillis(context);
        return formatDuration(remaining, language);
    }

    public static String formatDuration(long remaining, String language) {
        if (remaining <= 0) {
            if ("gujarati".equalsIgnoreCase(language)) return "હમણાં ઉપલબ્ધ";
            if ("hindi".equalsIgnoreCase(language)) return "अभी उपलब्ध";
            if ("marathi".equalsIgnoreCase(language)) return "आता उपलब्ध";
            if ("kannada".equalsIgnoreCase(language)) return "ಈಗ ಲಭ್ಯವಿದೆ";
            if ("telugu".equalsIgnoreCase(language)) return "ఇప్పుడు అందుబాటులో ఉంది";
            if ("tamil".equalsIgnoreCase(language)) return "இப்போது கிடைக்கிறது";
            return "Available now";
        }

        long hours = TimeUnit.MILLISECONDS.toHours(remaining);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(remaining) - TimeUnit.HOURS.toMinutes(hours);

        if ("marathi".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " तास " + minutes + " मिनिटे";
            } else if (minutes > 0) {
                return minutes + " मिनिटे";
            } else {
                return "१ मिनिटापेक्षा कमी";
            }
        } else if ("gujarati".equalsIgnoreCase(language)) {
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
        } else if ("kannada".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " ಗಂಟೆ " + minutes + " ನಿಮಿಷ";
            } else if (minutes > 0) {
                return minutes + " ನಿಮಿಷ";
            } else {
                return "1 ನಿಮಿಷಕ್ಕಿಂತ ಕಡಿಮೆ";
            }
        } else if ("telugu".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " గంటల " + minutes + " నిమిషాలు";
            } else if (minutes > 0) {
                return minutes + " నిమిషాలు";
            } else {
                return "1 నిమిషం కంటే తక్కువ";
            }
        } else if ("tamil".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " மணி " + minutes + " நிமிடம்";
            } else if (minutes > 0) {
                return minutes + " நிமிடம்";
            } else {
                return "1 நிமிடத்திற்கும் குறைவு";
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
     * Shows a customized dialog for the 24-HOUR ALL ACCESS PASS.
     * Watching 1 video unlocks unlimited mock tests for 24 hours.
     */
    public static void showPassUnlockRewardAdDialog(final Activity activity, final String language, final Runnable onUnlocked) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc =
                com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(activity);

        boolean isModuleActive = rc.isAdsGloballyEnabled() && rc.isRewardAdGloballyEnabled() && rc.isRewardModuleEnabled("mock_test_limit");
        if (!isModuleActive) {
            if (onUnlocked != null) {
                onUnlocked.run();
            }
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

        if ("gujarati".equalsIgnoreCase(language)) {
            tvBadge.setText("૨૪ કલાક અનલિમિટેડ પાસ 🎫");
            tvTitle.setText("૨૪ કલાક માટે અનલિમિટેડ પરીક્ષા અનલૉક કરો 🎬");
            tvMessage.setText("માત્ર ૧ નાનકડી વિડિયો જાહેરાત જુઓ અને આગામી ૨૪ કલાક સુધી ગમે તેટલી મોક ટેસ્ટ બિલકુલ ફ્રી આપો!\n\n✨ કોઈ મર્યાદા નહીં • આખો દિવસ અમર્યાદિત પ્રેક્ટિસ!");
            tvTimer.setText("⚡ ૧ વાર વિડિયો જુઓ = ૨૪ કલાક ફ્રી પાસ");
            btnWatchAd.setText("વિડિયો જાહેરાત જુઓ અને અનલૉક કરો 🎬");
            btnCancel.setText("પછી કરીશ");
        } else if ("hindi".equalsIgnoreCase(language)) {
            tvBadge.setText("२४ घंटे अनलिमिटेड पास 🎫");
            tvTitle.setText("२४ घंटे के लिए असीमित परीक्षा अनलॉक करें 🎬");
            tvMessage.setText("सिर्फ १ छोटा वीडियो विज्ञापन देखें और अगले २४ घंटों तक असीमित मॉक टेस्ट बिल्कुल मुफ्त दें!\n\n✨ कोई सीमा नहीं • पूरा दिन अनलिमिटेड प्रयास!");
            tvTimer.setText("⚡ १ बार वीडियो देखें = २४ घंटे फ्री पास");
            btnWatchAd.setText("वीडियो विज्ञापन देखकर अनलॉक करें 🎬");
            btnCancel.setText("बाद में");
        } else if ("marathi".equalsIgnoreCase(language)) {
            tvBadge.setText("२४ तास अमर्याद पास 🎫");
            tvTitle.setText("२४ तासांसाठी अमर्याद परीक्षा अनलॉक करा 🎬");
            tvMessage.setText("फक्त १ लहान व्हिडिओ जाहिरात पहा आणि पुढील २४ तास कितीही मॉक टेस्ट अगदी मोफत द्या!\n\n✨ कोणतीही मर्यादा नाही • दिवसभर मोफत सराव!");
            tvTimer.setText("⚡ १ वेळा व्हिडिओ पहा = २४ तास मोफत पास");
            btnWatchAd.setText("व्हिडिओ जाहिरात पाहून अनलॉक करा 🎬");
            btnCancel.setText("नंतर करा");
        } else if ("kannada".equalsIgnoreCase(language)) {
            tvBadge.setText("24 ಗಂಟೆಗಳ ಅನಿಯಮಿತ ಪಾಸ್ 🎫");
            tvTitle.setText("24 ಗಂಟೆಗಳ ಕಾಲ ಅನಿಯಮಿತ ಪರೀಕ್ಷೆ ಅನ್‌ಲಾಕ್ ಮಾಡಿ 🎬");
            tvMessage.setText("ಕೇವಲ 1 ಸಣ್ಣ ವೀಡಿಯೊ ಜಾಹೀರಾತು ನೋಡಿ ಮತ್ತು ಮುಂದಿನ 24 ಗಂಟೆಗಳವರೆಗೆ ಅನಿಯಮಿತ ಮಾಕ್ ಪರೀಕ್ಷೆಗಳನ್ನು ಸಂಪೂರ್ಣವಾಗಿ ಉಚಿತವಾಗಿ ನೀಡಿ!");
            tvTimer.setText("⚡ 1 ಬಾರಿ ವೀಡಿಯೊ ನೋಡಿ = 24 ಗಂಟೆ ಪಾಸ್");
            btnWatchAd.setText("ವೀಡಿಯೊ ನೋಡಿ ಪಾಸ್ ಅನ್‌ಲಾಕ್ ಮಾಡಿ 🎬");
            btnCancel.setText("ರದ್ದುಮಾಡಿ");
        } else if ("telugu".equalsIgnoreCase(language)) {
            tvBadge.setText("24 గంటల అపరిమిత పాస్ 🎫");
            tvTitle.setText("24 గంటల పాటు అపరిమిత పరీక్షలను అన్‌లాక్ చేయండి 🎬");
            tvMessage.setText("కేవలం 1 చిన్న వీడియో ప్రకటనను చూడండి మరియు తదుపరి 24 గంటల వరకు అపరిమిత మాక్ టెస్ట్‌లను పూర్తిగా ఉచితంగా రాయండి!");
            tvTimer.setText("⚡ 1 సారి వీడియో చూడండి = 24 గంటల పాస్");
            btnWatchAd.setText("వీడియో చూసి పాస్ అన్‌లాక్ చేయండి 🎬");
            btnCancel.setText("రద్దు చేయండి");
        } else if ("tamil".equalsIgnoreCase(language)) {
            tvBadge.setText("24 மணிநேர வரம்பற்ற பாஸ் 🎫");
            tvTitle.setText("24 மணிநேரத்திற்கு வரம்பற்ற தேர்வுகளைத் திறக்கவும் 🎬");
            tvMessage.setText("1 சிறிய வீடியோ விளம்பரத்தைப் பார்த்து அடுத்த 24 மணிநேரத்திற்கு வரம்பற்ற மாதிரித் தேர்வுகளை முற்றிலும் இலவசமாக எழுதுங்கள்!");
            tvTimer.setText("⚡ 1 முறை பார்க்கவும் = 24 மணிநேர பாஸ்");
            btnWatchAd.setText("வீடியோ பார்த்து பாஸ் திறக்கவும் 🎬");
            btnCancel.setText("ரத்து செய்");
        } else {
            tvBadge.setText("24-HOUR ALL ACCESS PASS 🎫");
            tvTitle.setText("Unlock Unlimited Exams for 24 Hours 🎬");
            tvMessage.setText("Watch just 1 short video ad and get unlimited mock test exams completely free for the next 24 hours!\n\n✨ Zero limits • Unlimited attempts all day long!");
            tvTimer.setText("⚡ Watch once = 24-Hour All Access Pass");
            btnWatchAd.setText("Watch Video to Unlock Pass 🎬");
            btnCancel.setText("Maybe Later");
        }

        btnWatchAd.setOnClickListener(v -> {
            Task_AnalyticsManager.getInstance(activity).trackRewardPopupAccepted("exam_pass_24h", "pass_unlock_dialog");
            dialog.dismiss();
            Log.d(TAG, "User clicked Watch Ad to unlock 24-hour Exam Pass.");
            Task_RewardVideoManager.showRewardVideoAd(activity, new Task_RewardVideoManager.OnRewardAdLoadInterface() {
                @Override
                public void onAdClose(boolean isWithReward) {
                    if (activity.isFinishing() || activity.isDestroyed()) return;

                    if (isWithReward) {
                        activateExamPass(activity);
                        Log.d(TAG, "Reward granted! 24-Hour Exam Pass activated.");
                        String successMsg;
                        if ("gujarati".equalsIgnoreCase(language)) {
                            successMsg = "🎉 ૨૪ કલાકનો અનલિમિટેડ પરીક્ષા પાસ સક્રિય થયો! પરીક્ષા શરૂ થઈ રહી છે...";
                        } else if ("hindi".equalsIgnoreCase(language)) {
                            successMsg = "🎉 २४ घंटे का असीमित परीक्षा पास सक्रिय हुआ! परीक्षा शुरू हो रही है...";
                        } else if ("marathi".equalsIgnoreCase(language)) {
                            successMsg = "🎉 २४ तासांचा अमर्याद पास सक्रिय झाला! परीक्षा सुरू होत आहे...";
                        } else {
                            successMsg = "🎉 24-Hour Unlimited Exam Pass activated! Starting...";
                        }
                        Toast.makeText(activity, successMsg, Toast.LENGTH_SHORT).show();

                        if (onUnlocked != null) {
                            onUnlocked.run();
                        }
                    } else {
                        Log.w(TAG, "User skipped or cancelled the reward video for pass unlock.");
                        String cancelMsg;
                        if ("gujarati".equalsIgnoreCase(language)) {
                            cancelMsg = "⚠️ ૨૪ કલાકનો પાસ મેળવવા માટે વિડિઓ પૂરો જોવો જરૂરી છે.";
                        } else if ("hindi".equalsIgnoreCase(language)) {
                            cancelMsg = "⚠️ २४ घंटे का पास पाने के लिए पूरा वीडियो देखना आवश्यक है।";
                        } else {
                            cancelMsg = "⚠️ You must watch the complete video ad to activate your 24-Hour Pass.";
                        }
                        Toast.makeText(activity, cancelMsg, Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onAdFail() {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    Log.e(TAG, "Reward ad failed to load/show for pass unlock.");
                    String failMsg;
                    if ("gujarati".equalsIgnoreCase(language)) {
                        failMsg = "વિડિયો લોડ થઈ શક્યો નથી. કૃપા કરીને થોડીવાર પછી પ્રયત્ન કરો.";
                    } else if ("hindi".equalsIgnoreCase(language)) {
                        failMsg = "वीडियो लोड नहीं हो सका। कृपया थोड़ी देर बाद पुनः प्रयास करें।";
                    } else {
                        failMsg = "Video ad could not be loaded. Please try again later.";
                    }
                    Toast.makeText(activity, failMsg, Toast.LENGTH_SHORT).show();
                    activateExamPass(activity); // Graceful fallback
                    if (onUnlocked != null) {
                        onUnlocked.run();
                    }
                }
            });
        });

        btnCancel.setOnClickListener(v -> {
            Task_AnalyticsManager.getInstance(activity).trackRewardPopupDismissed("exam_pass_24h", "pass_unlock_dialog");
            dialog.dismiss();
        });

        Task_AnalyticsManager.getInstance(activity).trackRewardPopupShown("exam_pass_24h", "pass_unlock_dialog");
        dialog.show();
    }

    /**
     * Shows a customized dialog prompting the user that their 24h free attempt has been used,
     * and they must watch a rewarded video ad to unlock an extra attempt (daily_limit mode).
     */
    public static void showRewardAdDialog(final Activity activity, final String language, final Runnable onUnlocked) {
        showRewardAdDialog(activity, "mock_test_limit", language, onUnlocked);
    }

    /**
     * Dedicated method for Retake Exam / "ફરી ક્વિઝ આપો".
     * Governed strictly and independently by "retry_exam_limit" and "RetryExamRewardAd".
     */
    public static void showRetryExamRewardAdDialog(final Activity activity, final String language, final Runnable onUnlocked) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        showRewardAdDialog(activity, "retry_exam_limit", language, onUnlocked);
    }

    public static void showRewardAdDialog(final Activity activity, final String moduleKey, final String language, final Runnable onUnlocked) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc =
                com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(activity);

        boolean isModuleActive;
        if ("retry_exam_limit".equals(moduleKey)) {
            isModuleActive = rc.isRetryExamRewardAdEnabled();
        } else {
            isModuleActive = rc.isAdsGloballyEnabled() && rc.isRewardAdGloballyEnabled() && rc.isRewardModuleEnabled(moduleKey);
        }

        if (!isModuleActive) {
            if (onUnlocked != null) {
                onUnlocked.run();
            }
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
        } else if ("marathi".equalsIgnoreCase(language)) {
            tvBadge.setText("२४ तास मर्यादा");
            tvTitle.setText("परीक्षा अनलॉक करा 🎬");
            tvMessage.setText("तुम्ही आजची १ विनामूल्य परीक्षा दिली आहे.\n२४ तासांत १ मोफत परीक्षा मिळते. पुन्हा परीक्षा देण्यासाठी एक लहान व्हिडिओ जाहिरात पहा.");
            tvTimer.setText("⏳ पुढील मोफत परीक्षा: " + timeLeft + " नंतर");
            btnWatchAd.setText("व्हिडिओ जाहिरात पहा 🎬");
            btnCancel.setText("रद्द करा");
        } else if ("kannada".equalsIgnoreCase(language)) {
            tvBadge.setText("24 ಗಂಟೆಗಳ ಮಿತಿ");
            tvTitle.setText("ಪರೀಕ್ಷೆಯನ್ನು ಅನ್‌ಲಾಕ್ ಮಾಡಿ 🎬");
            tvMessage.setText("ನೀವು ಇಂದಿನ 1 ಉಚಿತ ಪರೀಕ್ಷೆಯನ್ನು ಮುಗಿಸಿದ್ದೀರಿ.\n24 ಗಂಟೆಗಳಲ್ಲಿ 1 ಉಚಿತ ಪರೀಕ್ಷೆ ಲಭ್ಯವಿದೆ. ಮತ್ತೊಂದು ಪರೀಕ್ಷೆಯನ್ನು ಪ್ರಾರಂಭಿಸಲು ಸಣ್ಣ ವೀಡಿಯೊ ಜಾಹೀರಾತನ್ನು ವೀಕ್ಷಿಸಿ.");
            tvTimer.setText("⏳ ಮುಂದಿನ ಉಚಿತ ಪರೀಕ್ಷೆ: " + timeLeft + " ನಂತರ");
            btnWatchAd.setText("ವೀಡಿಯೊ ಜಾಹೀರಾತು ವೀಕ್ಷಿಸಿ 🎬");
            btnCancel.setText("ರದ್ದುಮಾಡಿ");
        } else if ("telugu".equalsIgnoreCase(language)) {
            tvBadge.setText("24 గంటల పరిమితి");
            tvTitle.setText("పరీక్షను అన్‌లాక్ చేయండి 🎬");
            tvMessage.setText("మీరు ఈ రోజు మీ 1 ఉచిత పరీక్షను పూర్తి చేశారు.\n24 గంటల్లో 1 ఉచిత పరీక్ష మాత్రమే లభిస్తుంది. మరో పరీక్ష రాయడానికి చిన్న వీడియో ప్రకటన చూడండి.");
            tvTimer.setText("⏳ తదుపరి ఉచిత పరీక్ష: " + timeLeft + " తర్వాత");
            btnWatchAd.setText("వీడియో ప్రకటన చూడండి 🎬");
            btnCancel.setText("రద్దు చేయండి");
        } else if ("tamil".equalsIgnoreCase(language)) {
            tvBadge.setText("24 மணிநேர வரம்பு");
            tvTitle.setText("தேர்வைத் திறக்கவும் 🎬");
            tvMessage.setText("இன்றைய 1 இலவச தேர்வை நீங்கள் முடித்துவிட்டீர்கள்.\n24 மணி நேரத்தில் 1 தேர்வு இலவசம். மற்றொரு தேர்வைத் தொடங்க ஒரு சிறிய வீடியோ விளம்பரத்தைப் பாருங்கள்.");
            tvTimer.setText("⏳ அடுத்த இலவச தேர்வு: " + timeLeft + " பிறகு");
            btnWatchAd.setText("வீடியோ விளம்பரம் பார்க்கவும் 🎬");
            btnCancel.setText("ரத்து செய்");
        } else {
            tvBadge.setText("24 HOURS LIMIT");
            tvTitle.setText("Unlock Exam Attempt 🎬");
            tvMessage.setText("You have completed your 1 free exam today.\nWatch a short video ad to start another exam attempt right away!");
            tvTimer.setText("⏳ Next free exam in: " + timeLeft);
            btnWatchAd.setText("Watch Video Ad to Play 🎬");
            btnCancel.setText("Cancel");
        }

        btnWatchAd.setOnClickListener(v -> {
            Task_AnalyticsManager.getInstance(activity).trackRewardPopupAccepted(moduleKey, "exam_limit_dialog");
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

        btnCancel.setOnClickListener(v -> { Task_AnalyticsManager.getInstance(activity).trackRewardPopupDismissed(moduleKey, "exam_limit_dialog"); dialog.dismiss(); });

        Task_AnalyticsManager.getInstance(activity).trackRewardPopupShown(moduleKey, "exam_limit_dialog");
        dialog.show();
    }

    /**
     * Resets both the daily free exam timer and 24-hour pass (for development / testing).
     */
    public static void resetDailyLimitForTesting(Context context) {
        if (context == null) return;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        pref.setLong(KEY_LAST_FREE_EXAM_TIME, 0);
        pref.setLong(KEY_EXAM_PASS_UNLOCKED_TIME, 0);
        Log.d(TAG, "Daily exam limit and 24h pass reset for testing.");
    }
}
