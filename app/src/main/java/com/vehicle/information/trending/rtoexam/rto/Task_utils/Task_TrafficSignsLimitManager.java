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

public class Task_TrafficSignsLimitManager {

    private static final String TAG = "TrafficSignsLimit";
    public static final String KEY_SIGNS_UNLOCK_TIME = "traffic_signs_unlock_timestamp";
    public static final long TWENTY_FOUR_HOURS_MILLIS = 24L * 60L * 60L * 1000L; // 24 Hours

    /**
     * Checks if the Traffic Signs module is currently unlocked.
     * Returns true if unlocked within 24 hours or if ad unlock is disabled remotely.
     * Returns false if locked or 24 hours have elapsed.
     */
    public static boolean isUnlocked(Context context) {
        if (context == null) return false;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);

        // Remote kill switch: if RewardUnlockEnabled is explicitly turned off (0), keep unlocked
        if (pref.getInt("RewardUnlockEnabled", 1) == 0) {
            return true;
        }

        // Remote Config module toggle check
        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc =
                com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(context);
        if (!rc.isAdsGloballyEnabled() || !rc.isRewardAdGloballyEnabled() || !rc.isRewardModuleEnabled("traffic_signs")) {
            return true;
        }

        long lastUnlockTime = pref.getLong(KEY_SIGNS_UNLOCK_TIME);
        if (lastUnlockTime <= 0) {
            return false;
        }

        long diff = System.currentTimeMillis() - lastUnlockTime;
        return diff >= 0 && diff < TWENTY_FOUR_HOURS_MILLIS;
    }

    /**
     * Records the unlock timestamp when the user completes watching a rewarded video ad.
     */
    public static void recordUnlocked(Context context) {
        if (context == null) return;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        long now = System.currentTimeMillis();
        pref.setLong(KEY_SIGNS_UNLOCK_TIME, now);
        Log.d(TAG, "Traffic signs unlocked for 24h at: " + now);
    }

    /**
     * Gets remaining milliseconds before the 24-hour unlock expires.
     */
    public static long getRemainingMillis(Context context) {
        if (context == null) return 0;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        long lastUnlockTime = pref.getLong(KEY_SIGNS_UNLOCK_TIME);
        if (lastUnlockTime <= 0) return 0;

        long diff = System.currentTimeMillis() - lastUnlockTime;
        if (diff < 0 || diff >= TWENTY_FOUR_HOURS_MILLIS) {
            return 0;
        }
        return TWENTY_FOUR_HOURS_MILLIS - diff;
    }

    /**
     * Formats remaining time nicely for badge and status texts.
     */
    public static String getFormattedRemainingTime(Context context, String language) {
        long remaining = getRemainingMillis(context);
        if (remaining <= 0) {
            return "";
        }

        long hours = TimeUnit.MILLISECONDS.toHours(remaining);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(remaining) - TimeUnit.HOURS.toMinutes(hours);

        if ("gujarati".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " કલાક " + minutes + " મિનિટ બાકી";
            } else if (minutes > 0) {
                return minutes + " મિનિટ બાકી";
            } else {
                return "૧ મિનિટથી ઓછો સમય બાકી";
            }
        } else if ("hindi".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " घंटे " + minutes + " मिनट शेष";
            } else if (minutes > 0) {
                return minutes + " मिनट शेष";
            } else {
                return "१ मिनट से कम शेष";
            }
        } else if ("marathi".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " तास " + minutes + " मिनिटे शिल्लक";
            } else if (minutes > 0) {
                return minutes + " मिनिटे शिल्लक";
            } else {
                return "१ मिनिटापेक्षा कमी वेळ शिल्लक";
            }
        } else if ("kannada".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " ಗಂಟೆ " + minutes + " ನಿಮಿಷ ಬಾಕಿ";
            } else if (minutes > 0) {
                return minutes + " ನಿಮಿಷ ಬಾಕಿ";
            } else {
                return "1 ನಿಮಿಷಕ್ಕಿಂತ ಕಡಿಮೆ ಬಾಕಿ";
            }
        } else if ("telugu".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " గం " + minutes + " ని మిగిలి ఉంది";
            } else if (minutes > 0) {
                return minutes + " నిమిషాలు మిగిలి ఉన్నాయి";
            } else {
                return "1 నిమిషం కంటే తక్కువ";
            }
        } else if ("tamil".equalsIgnoreCase(language)) {
            if (hours > 0) {
                return hours + " மணி " + minutes + " நிமிடம் மீதி";
            } else if (minutes > 0) {
                return minutes + " நிமிடங்கள் மீதி";
            } else {
                return "1 நிமிடத்திற்கும் குறைவு";
            }
        } else {
            if (hours > 0) {
                return hours + "h " + minutes + "m left";
            } else if (minutes > 0) {
                return minutes + "m left";
            } else {
                return "< 1m left";
            }
        }
    }

    /**
     * Shows the 24-hour unlock dialog prompting the user to watch a rewarded video ad.
     */
    public static void showUnlockDialog(final Activity activity, final String language, final Runnable onUnlocked) {
        showUnlockDialog(activity, language, onUnlocked, null);
    }

    public static void showUnlockDialog(final Activity activity, final String language, final Runnable onUnlocked, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.task_dialog_traffic_signs_unlock);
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
        TextView tvBenefit1 = dialog.findViewById(R.id.tv_benefit_1);
        TextView tvBenefit2 = dialog.findViewById(R.id.tv_benefit_2);
        TextView btnWatchAd = dialog.findViewById(R.id.btn_dialog_watch_ad);
        TextView btnCancel = dialog.findViewById(R.id.btn_dialog_cancel);

        if ("gujarati".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 ૨૪ કલાક લૉક");
            if (tvTitle != null) tvTitle.setText("ટ્રાફિક ચિહ્નો અનલૉક કરો 🎬");
            if (tvMessage != null) tvMessage.setText("ટ્રાફિક ચિહ્નો ૨૪ કલાક માટે અનલૉક કરવા માટે એક નાનો વિડિયો જાહેરાત જુઓ.\n૨૪ કલાક પૂરા થતાં તે ફરીથી લૉક થશે.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ ૨૪ કલાક સુધી સંપૂર્ણ એક્સેસ");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ તમામ મેન્ડેટરી, કૉશનરી અને માહિતી ચિહ્નો");
            if (btnWatchAd != null) btnWatchAd.setText("વિડિયો જાહેરાત જુઓ 🎬");
            if (btnCancel != null) btnCancel.setText("રદ કરો");
        } else if ("hindi".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 २४ घंटे का लॉक");
            if (tvTitle != null) tvTitle.setText("ट्रैफिक संकेत अनलॉक करें 🎬");
            if (tvMessage != null) tvMessage.setText("ट्रैफिक संकेत २४ घंटे के लिए अनलॉक करने के लिए एक छोटा वीडियो विज्ञापन देखें।\n२४ घंटे पूरे होने पर यह पुनः लॉक हो जाएगा।");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ २४ घंटे तक पूर्ण एक्सेस");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ सभी अनिवार्य, चेतावनी और सूचना संकेत");
            if (btnWatchAd != null) btnWatchAd.setText("वीडियो विज्ञापन देखें 🎬");
            if (btnCancel != null) btnCancel.setText("रद्द करें");
        } else if ("marathi".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 २४ तासांचा लॉक");
            if (tvTitle != null) tvTitle.setText("वाहतूक चिन्हे अनलॉक करा 🎬");
            if (tvMessage != null) tvMessage.setText("वाहतूक चिन्हे २४ तासांसाठी अनलॉक करण्यासाठी एक छोटा व्हिडिओ पहा.\n२४ तास पूर्ण झाल्यावर ते पुन्हा लॉक होतील.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ २४ तासांसाठी पूर्ण प्रवेश");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ सर्व अनिवार्य, चेतावणी आणि माहिती चिन्हे");
            if (btnWatchAd != null) btnWatchAd.setText("व्हिडिओ पहा 🎬");
            if (btnCancel != null) btnCancel.setText("रद्द करा");
        } else if ("kannada".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 24 ಗಂಟೆಗಳ ಲಾಕ್");
            if (tvTitle != null) tvTitle.setText("ಸಂಚಾರ ಚಿಹ್ನೆಗಳನ್ನು ಅನ್‌ಲಾಕ್ ಮಾಡಿ 🎬");
            if (tvMessage != null) tvMessage.setText("24 ಗಂಟೆಗಳ ಕಾಲ ಸಂಚಾರ ಚಿಹ್ನೆಗಳನ್ನು ಅನ್‌ಲಾಕ್ ಮಾಡಲು ಒಂದು ಸಣ್ಣ ವೀಡಿಯೊ ಜಾಹೀರಾತನ್ನು ನೋಡಿ.\n24 ಗಂಟೆಗಳ ನಂತರ ಅದು ಮತ್ತೆ ಲಾಕ್ ಆಗುತ್ತದೆ.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ 24 ಗಂಟೆಗಳವರೆಗೆ ಪೂರ್ಣ ಪ್ರವೇಶ");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ ಎಲ್ಲಾ ಕಡ್ಡಾಯ, ಎಚ್ಚರಿಕೆ ಮತ್ತು ಮಾಹಿತಿ ಚಿಹ್ನೆಗಳು");
            if (btnWatchAd != null) btnWatchAd.setText("ವೀಡಿಯೊ ನೋಡಿ 🎬");
            if (btnCancel != null) btnCancel.setText("ರದ್ದುಮಾಡಿ");
        } else if ("telugu".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 24 గంటల లాక్");
            if (tvTitle != null) tvTitle.setText("ట్రాఫిక్ గుర్తులను అన్‌లాక్ చేయండి 🎬");
            if (tvMessage != null) tvMessage.setText("24 గంటల పాటు ట్రాఫిక్ గుర్తులను అన్‌లాక్ చేయడానికి ఒక చిన్న వీడియో ప్రకటన చూడండి.\n24 గంటల తర్వాత మళ్లీ లాక్ అవుతుంది.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ 24 గంటల పాటు పూర్తి యాక్సెస్");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ అన్ని తప్పనిసரி, హెచ్చరిక మరియు సమాచార గుర్తులు");
            if (btnWatchAd != null) btnWatchAd.setText("వీడియో చూడండి 🎬");
            if (btnCancel != null) btnCancel.setText("రద్దు చేయండి");
        } else if ("tamil".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 24 மணிநேர பூட்டு");
            if (tvTitle != null) tvTitle.setText("சாலை சின்னங்களைத் திறக்கவும் 🎬");
            if (tvMessage != null) tvMessage.setText("24 மணிநேரத்திற்கு சாலை சின்னங்களைத் திறக்க ஒரு சிறிய வீடியோ விளம்பரத்தைப் பார்க்கவும்.\n24 மணிநேரத்திற்குப் பிறகு மீண்டும் பூட்டப்படும்.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ 24 மணிநேரத்திற்கு முழு அணுகல்");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ அனைத்து கட்டாய, எச்சரிக்கை & தகவல் சின்னங்கள்");
            if (btnWatchAd != null) btnWatchAd.setText("வீடியோவைப் பார்க்கவும் 🎬");
            if (btnCancel != null) btnCancel.setText("ரத்து செய்");
        } else {
            if (tvBadge != null) tvBadge.setText("🔒 24 HOURS LOCK");
            if (tvTitle != null) tvTitle.setText("Unlock Traffic Signs 🎬");
            if (tvMessage != null) tvMessage.setText("Watch a short video ad to unlock Traffic Signs for 24 hours.\nIt will automatically re-lock after 24 hours.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ Full access for 24 hours");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ Mandatory, Cautionary & Informatory signs");
            if (btnWatchAd != null) btnWatchAd.setText("Watch Video Ad to Unlock 🎬");
            if (btnCancel != null) btnCancel.setText("Cancel");
        }

        if (btnWatchAd != null) {
            btnWatchAd.setOnClickListener(v -> {
                Task_AnalyticsManager.getInstance(activity).trackRewardPopupAccepted("traffic_signs_unlock", "signs_dialog");
                dialog.dismiss();
                Log.d(TAG, "User clicked Watch Ad to unlock Traffic Signs for 24 hours.");
                Task_RewardVideoManager.showRewardVideoAd(activity, new Task_RewardVideoManager.OnRewardAdLoadInterface() {
                    @Override
                    public void onAdClose(boolean isWithReward) {
                        if (activity.isFinishing() || activity.isDestroyed()) return;

                        if (isWithReward) {
                            Log.d(TAG, "Reward granted! Unlocking Traffic Signs for 24 hours.");
                            recordUnlocked(activity);

                            String successMsg;
                            if ("gujarati".equalsIgnoreCase(language)) {
                                successMsg = "🎉 ટ્રાફિક ચિહ્નો ૨૪ કલાક માટે અનલૉક થઈ ગયા!";
                            } else if ("hindi".equalsIgnoreCase(language)) {
                                successMsg = "🎉 ट्रैफिक संकेत २४ घंटे के लिए अनलॉक हो गए!";
                            } else if ("marathi".equalsIgnoreCase(language)) {
                                successMsg = "🎉 वाहतूक चिन्हे २४ तासांसाठी अनलॉक झाली!";
                            } else if ("kannada".equalsIgnoreCase(language)) {
                                successMsg = "🎉 ಸಂಚಾರ ಚಿಹ್ನೆಗಳು 24 ಗಂಟೆಗಳ ಕಾಲ ಅನ್‌ಲಾಕ್ ಆಗಿವೆ!";
                            } else if ("telugu".equalsIgnoreCase(language)) {
                                successMsg = "🎉 ట్రాఫిక్ గుర్తులు 24 గంటల పాటు అన్‌లాక్ చేయబడ్డాయి!";
                            } else if ("tamil".equalsIgnoreCase(language)) {
                                successMsg = "🎉 சாலை சின்னங்கள் 24 மணிநேரத்திற்கு திறக்கப்பட்டன!";
                            } else {
                                successMsg = "🎉 Traffic Signs unlocked for 24 hours!";
                            }
                            Toast.makeText(activity, successMsg, Toast.LENGTH_SHORT).show();

                            if (onUnlocked != null) {
                                onUnlocked.run();
                            }
                        } else {
                            Log.w(TAG, "User skipped or cancelled the reward video.");
                            String cancelMsg;
                            if ("gujarati".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ ટ્રાફિક ચિહ્નો અનલૉક કરવા માટે વિડિઓ પૂરો જોવો જરૂરી છે.";
                            } else if ("hindi".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ ट्रैफिक संकेत अनलॉक करने के लिए पूरा वीडियो देखना आवश्यक है।";
                            } else if ("marathi".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ वाहतूक चिन्हे अनलॉक करण्यासाठी पूर्ण व्हिडिओ पाहणे आवश्यक आहे.";
                            } else if ("kannada".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ ಸಂಚಾರ ಚಿಹ್ನೆಗಳನ್ನು ಅನ್‌ಲಾಕ್ ಮಾಡಲು ಪೂರ್ಣ ವೀಡಿಯೊ ನೋಡುವುದು ಕಡ್ಡಾಯವಾಗಿದೆ.";
                            } else if ("telugu".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ ట్రాఫిక్ గుర్తులను అన్‌లాక్ చేయడానికి పూర్తి వీడియో చూడడం తప్పనిసరి.";
                            } else if ("tamil".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ சாலை சின்னங்களைத் திறக்க முழு வீடியோவையும் பார்க்க வேண்டும்.";
                            } else {
                                cancelMsg = "⚠️ You must watch the complete video ad to unlock Traffic Signs.";
                            }
                            Toast.makeText(activity, cancelMsg, Toast.LENGTH_LONG).show();
                            if (onDismiss != null) {
                                onDismiss.run();
                            }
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
                        recordUnlocked(activity);
                        if (onUnlocked != null) {
                            onUnlocked.run();
                        }
                    }
                });
            });
        }

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> {
                Task_AnalyticsManager.getInstance(activity).trackRewardPopupDismissed("traffic_signs_unlock", "signs_dialog");
                dialog.dismiss();
                if (onDismiss != null) {
                    onDismiss.run();
                }
            });
        }

        dialog.setOnCancelListener(d -> {
            Task_AnalyticsManager.getInstance(activity).trackRewardPopupDismissed("traffic_signs_unlock", "signs_dialog");
            if (onDismiss != null) {
                onDismiss.run();
            }
        });

        Task_AnalyticsManager.getInstance(activity).trackRewardPopupShown("traffic_signs_unlock", "signs_dialog");
        dialog.show();
    }

    /**
     * Resets the 24-hour unlock timestamp (for development / testing).
     */
    public static void resetUnlockForTesting(Context context) {
        if (context == null) return;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        pref.setLong(KEY_SIGNS_UNLOCK_TIME, 0);
        Log.d(TAG, "Traffic signs 24h unlock reset for testing.");
    }
}
