package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RewardVideoManager;

import java.util.concurrent.TimeUnit;

public class Task_SpecialModulesLimitManager {

    private static final String TAG = "SpecialModulesLimit";

    public static final String KEY_ALL_SPECIAL = "special_all_unlock_timestamp";
    public static final String KEY_LOAN_EMI = "special_loan_emi_unlock_timestamp";
    public static final String KEY_MILEAGE = "special_mileage_unlock_timestamp";
    public static final String KEY_RESALE = "special_resale_unlock_timestamp";
    public static final String KEY_FORMS_HUB = "special_forms_hub_unlock_timestamp";
    public static final String KEY_EXPIRY_REMINDER = "special_expiry_unlock_timestamp";

    public static final long TWENTY_FOUR_HOURS_MILLIS = 24L * 60L * 60L * 1000L; // 24 Hours

    /**
     * Checks if a special module is currently unlocked.
     */
    public static boolean isUnlocked(Context context, String moduleKey) {
        if (context == null) return false;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);

        // Remote kill switch
        if (pref.getInt("RewardUnlockEnabled", 1) == 0) {
            return true;
        }

        // Remote Config module toggle check
        com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager rc =
                com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getInstance(context);
        if (!rc.isAdsGloballyEnabled() || !rc.isRewardAdGloballyEnabled() || (moduleKey != null && !rc.isRewardModuleEnabled(moduleKey))) {
            return true;
        }

        long now = System.currentTimeMillis();

        // 1. Check if all special modules unlocked
        long allUnlockTime = pref.getLong(KEY_ALL_SPECIAL);
        if (allUnlockTime > 0) {
            long diffAll = now - allUnlockTime;
            if (diffAll >= 0 && diffAll < TWENTY_FOUR_HOURS_MILLIS) {
                return true;
            }
        }

        // 2. Check individual module unlock
        if (moduleKey == null || moduleKey.isEmpty()) {
            return false;
        }
        long moduleUnlockTime = pref.getLong(moduleKey);
        if (moduleUnlockTime <= 0) {
            return false;
        }
        long diff = now - moduleUnlockTime;
        return diff >= 0 && diff < TWENTY_FOUR_HOURS_MILLIS;
    }

    /**
     * Records individual module unlock.
     */
    public static void recordUnlocked(Context context, String moduleKey) {
        if (context == null || moduleKey == null) return;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        long now = System.currentTimeMillis();
        pref.setLong(moduleKey, now);
        Log.d(TAG, "Special module [" + moduleKey + "] unlocked for 24h at: " + now);
    }

    /**
     * Records all special modules unlocked.
     */
    public static void recordAllUnlocked(Context context) {
        if (context == null) return;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        long now = System.currentTimeMillis();
        pref.setLong(KEY_ALL_SPECIAL, now);
        pref.setLong(KEY_LOAN_EMI, now);
        pref.setLong(KEY_MILEAGE, now);
        pref.setLong(KEY_RESALE, now);
        pref.setLong(KEY_FORMS_HUB, now);
        pref.setLong(KEY_EXPIRY_REMINDER, now);
        Log.d(TAG, "All special modules unlocked for 24h at: " + now);
    }

    /**
     * Gets remaining milliseconds before 24h expires for this module.
     */
    public static long getRemainingMillis(Context context, String moduleKey) {
        if (context == null) return 0;
        Task_PreferenceClass pref = new Task_PreferenceClass(context);
        long now = System.currentTimeMillis();

        long allUnlock = pref.getLong(KEY_ALL_SPECIAL);
        long modUnlock = (moduleKey != null) ? pref.getLong(moduleKey) : 0;
        long bestUnlock = Math.max(allUnlock, modUnlock);

        if (bestUnlock <= 0) return 0;
        long diff = now - bestUnlock;
        if (diff < 0 || diff >= TWENTY_FOUR_HOURS_MILLIS) {
            return 0;
        }
        return TWENTY_FOUR_HOURS_MILLIS - diff;
    }

    /**
     * Shows the unlock dialog for a specific module.
     */
    public static void showUnlockDialog(final Activity activity, final String moduleKey, final String language, final Runnable onUnlocked) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.task_dialog_special_module_unlock);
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

        ImageView ivIcon = dialog.findViewById(R.id.iv_dialog_icon);
        TextView tvBadge = dialog.findViewById(R.id.tv_dialog_badge);
        TextView tvTitle = dialog.findViewById(R.id.tv_dialog_title);
        TextView tvMessage = dialog.findViewById(R.id.tv_dialog_message);
        TextView tvBenefit1 = dialog.findViewById(R.id.tv_benefit_1);
        TextView tvBenefit2 = dialog.findViewById(R.id.tv_benefit_2);
        TextView btnWatchAd = dialog.findViewById(R.id.btn_dialog_watch_ad);
        TextView btnCancel = dialog.findViewById(R.id.btn_dialog_cancel);

        // Configure per-module content
        int iconRes = R.drawable.icon_3d_hp_endorse;
        String modNameGuj = "સ્પેશિયલ મોડ્યુલ";
        String modNameHin = "विशेष मॉड्यूल";
        String modNameEng = "Special Module";
        String benefitGuj = "તમામ ગણતરી અને રિપોર્ટ્સ અનલિમિટેડ";
        String benefitHin = "सभी गणना और रिपोर्ट्स असीमित";
        String benefitEng = "Full calculation & reports unlimited";

        if (KEY_LOAN_EMI.equals(moduleKey)) {
            iconRes = R.drawable.icon_3d_hp_endorse;
            modNameGuj = "Loan & EMI કેલ્ક્યુલેટર";
            modNameHin = "Loan & EMI कैलकुलेटर";
            modNameEng = "Loan & EMI Calculator";
            benefitGuj = "માસિક EMI, કુલ વ્યાજ અને પેમેન્ટ ગણતરી";
            benefitHin = "मासिक ईएमआई, कुल ब्याज और पुनर्भुगतान विवरण";
            benefitEng = "Monthly EMI, total interest & loan tenure";
        } else if (KEY_MILEAGE.equals(moduleKey)) {
            iconRes = R.drawable.img_3d_fuel_pump;
            modNameGuj = "Mileage & Fuel કેલ્ક્યુલેટર";
            modNameHin = "माइलेज और ईंधन कैलकुलेटर";
            modNameEng = "Mileage & Fuel Calculator";
            benefitGuj = "ટ્રીપ બજેટ, માઇલેજ (km/L) અને ઇંધણ ખર્ચ";
            benefitHin = "यात्रा बजट, माइलेज (km/L) और ईंधन खर्च";
            benefitEng = "Trip budget, km/L mileage & fuel cost";
        } else if (KEY_RESALE.equals(moduleKey)) {
            iconRes = R.drawable.icon_3d_owner_trans;
            modNameGuj = "Resale Value એસ્ટીમેટર";
            modNameHin = "रीसेल वैल्यू एस्टीमेटर";
            modNameEng = "Resale Value Estimator";
            benefitGuj = "કાર અને બાઇકનું સચોટ સેકન્ડ-હેન્ડ વેલ્યુએશન";
            benefitHin = "कार और बाइक का सटीक पुराना मूल्यांकन";
            benefitEng = "Accurate used car & bike market valuation";
        } else if (KEY_FORMS_HUB.equals(moduleKey)) {
            iconRes = R.drawable.icon_3d_temp_reg;
            modNameGuj = "RTO ફોર્મ્સ હબ";
            modNameHin = "आरटीओ फॉर्म्स हब";
            modNameEng = "RTO Forms Hub";
            benefitGuj = "તમામ સત્તાવાર RTO ફોર્મ્સ 20, 26, 28, 35";
            benefitHin = "सभी आधिकारिक आरटीओ फॉर्म 20, 26, 28, 35";
            benefitEng = "Official RTO forms 20, 26, 28, 35 & more";
        } else if (KEY_EXPIRY_REMINDER.equals(moduleKey)) {
            iconRes = R.drawable.icon_3d_noc;
            modNameGuj = "PUC & વીમા રીમાઇન્ડર";
            modNameHin = "पीयूसी और बीमा रिमाइंडर";
            modNameEng = "PUC & Insurance Reminder";
            benefitGuj = "દસ્તાવેજ એક્સપાયરી એલર્ટ્સ અને રિન્યુઅલ રીમાઇન્ડર";
            benefitHin = "दस्तावेज़ समाप्ति अलर्ट और नवीनीकरण अनुस्मारक";
            benefitEng = "Expiry alerts & renewal reminders vault";
        } else if (KEY_ALL_SPECIAL.equals(moduleKey)) {
            iconRes = R.drawable.icon_3d_hp_endorse;
            modNameGuj = "તમામ સ્પેશિયલ મોડ્યુલ્સ";
            modNameHin = "सभी विशेष मॉड्यूल";
            modNameEng = "All Special Modules";
            benefitGuj = "તમામ ૫ સ્પેશિયલ ટૂલ્સ ૨૪ કલાક માટે અનલિમિટેડ";
            benefitHin = "सभी ५ विशेष उपकरण २४ घंटे के लिए असीमित";
            benefitEng = "All 5 special tools unlocked for 24 hours";
        }

        if (ivIcon != null) ivIcon.setImageResource(iconRes);

        final String finalModNameGuj = modNameGuj;
        final String finalModNameHin = modNameHin;
        final String finalModNameEng = modNameEng;

        if ("gujarati".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 ૨૪ કલાક લૉક");
            if (tvTitle != null) tvTitle.setText(modNameGuj + " અનલૉક કરો 🎬");
            if (tvMessage != null) tvMessage.setText(modNameGuj + " ૨૪ કલાક માટે અનલૉક કરવા માટે એક નાનો વિડિયો જાહેરાત જુઓ.\n૨૪ કલાક પૂરા થતાં તે ફરીથી લૉક થશે.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ ૨૪ કલાક સુધી સંપૂર્ણ એક્સેસ");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ " + benefitGuj);
            if (btnWatchAd != null) btnWatchAd.setText("વિડિયો જાહેરાત જુઓ 🎬");
            if (btnCancel != null) btnCancel.setText("રદ કરો");
        } else if ("hindi".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 २४ घंटे का लॉक");
            if (tvTitle != null) tvTitle.setText(modNameHin + " अनलॉक करें 🎬");
            if (tvMessage != null) tvMessage.setText(modNameHin + " २४ घंटे के लिए अनलॉक करने के लिए एक छोटा वीडियो विज्ञापन देखें।\n२४ घंटे पूरे होने पर यह पुनः लॉक हो जाएगा।");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ २४ घंटे तक पूर्ण एक्सेस");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ " + benefitHin);
            if (btnWatchAd != null) btnWatchAd.setText("वीडियो विज्ञापन देखें 🎬");
            if (btnCancel != null) btnCancel.setText("रद्द करें");
        } else if ("marathi".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 २४ तासांचा लॉक");
            if (tvTitle != null) tvTitle.setText(modNameEng + " अनलॉक करा 🎬");
            if (tvMessage != null) tvMessage.setText(modNameEng + " २४ तासांसाठी अनलॉक करण्यासाठी एक छोटा व्हिडिओ पहा.\n२४ तासांनंतर ते पुन्हा लॉक होईल.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ २४ तासांसाठी पूर्ण प्रवेश");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ " + benefitEng);
            if (btnWatchAd != null) btnWatchAd.setText("व्हिडिओ पहा 🎬");
            if (btnCancel != null) btnCancel.setText("रद्द करा");
        } else if ("kannada".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 24 ಗಂಟೆಗಳ ಲಾಕ್");
            if (tvTitle != null) tvTitle.setText(modNameEng + " ಅನ್‌ಲಾಕ್ ಮಾಡಿ 🎬");
            if (tvMessage != null) tvMessage.setText(modNameEng + " 24 ಗಂಟೆಗಳ ಕಾಲ ಅನ್‌ಲಾಕ್ ಮಾಡಲು ಒಂದು ಸಣ್ಣ ವೀಡಿಯೊ ನೋಡಿ.\n24 ಗಂಟೆಗಳ ನಂತರ ಅದು ಮತ್ತೆ ಲಾಕ್ ಆಗುತ್ತದೆ.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ 24 ಗಂಟೆಗಳವರೆಗೆ ಪೂರ್ಣ ಪ್ರವೇಶ");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ " + benefitEng);
            if (btnWatchAd != null) btnWatchAd.setText("ವೀಡಿಯೊ ನೋಡಿ 🎬");
            if (btnCancel != null) btnCancel.setText("ರದ್ದುಮಾಡಿ");
        } else if ("telugu".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 24 గంటల లాక్");
            if (tvTitle != null) tvTitle.setText(modNameEng + " అన్‌లాక్ చేయండి 🎬");
            if (tvMessage != null) tvMessage.setText(modNameEng + " 24 గంటల పాటు అన్‌లాక్ చేయడానికి ఒక చిన్న వీడియో చూడండి.\n24 గంటల తర్వాత మళ్లీ లాక్ అవుతుంది.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ 24 గంటల పాటు పూర్తి యాక్సెస్");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ " + benefitEng);
            if (btnWatchAd != null) btnWatchAd.setText("వీడియో చూడండి 🎬");
            if (btnCancel != null) btnCancel.setText("రద్దు చేయండి");
        } else if ("tamil".equalsIgnoreCase(language)) {
            if (tvBadge != null) tvBadge.setText("🔒 24 மணிநேர பூட்டு");
            if (tvTitle != null) tvTitle.setText(modNameEng + " திறக்கவும் 🎬");
            if (tvMessage != null) tvMessage.setText(modNameEng + " 24 மணிநேரத்திற்கு திறக்க ஒரு சிறிய வீடியோவைப் பார்க்கவும்.\n24 மணிநேரத்திற்குப் பிறகு மீண்டும் பூட்டப்படும்.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ 24 மணிநேரத்திற்கு முழு அணுகல்");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ " + benefitEng);
            if (btnWatchAd != null) btnWatchAd.setText("வீடியோவைப் பார்க்கவும் 🎬");
            if (btnCancel != null) btnCancel.setText("ரத்து செய்");
        } else {
            if (tvBadge != null) tvBadge.setText("🔒 24 HOURS LOCK");
            if (tvTitle != null) tvTitle.setText("Unlock " + modNameEng + " 🎬");
            if (tvMessage != null) tvMessage.setText("Watch a short video ad to unlock " + modNameEng + " for 24 hours.\nIt will automatically re-lock after 24 hours.");
            if (tvBenefit1 != null) tvBenefit1.setText("✓ Full access for 24 hours");
            if (tvBenefit2 != null) tvBenefit2.setText("✓ " + benefitEng);
            if (btnWatchAd != null) btnWatchAd.setText("Watch Video Ad to Unlock 🎬");
            if (btnCancel != null) btnCancel.setText("Cancel");
        }

        if (btnWatchAd != null) {
            btnWatchAd.setOnClickListener(v -> {
                Task_AnalyticsManager.getInstance(activity).trackRewardPopupAccepted("special_module_" + moduleKey, "special_module_dialog");
                dialog.dismiss();
                Log.d(TAG, "User clicked Watch Ad to unlock special module: " + moduleKey);
                Task_RewardVideoManager.showRewardVideoAd(activity, new Task_RewardVideoManager.OnRewardAdLoadInterface() {
                    @Override
                    public void onAdClose(boolean isWithReward) {
                        if (activity.isFinishing() || activity.isDestroyed()) return;

                        if (isWithReward) {
                            Log.d(TAG, "Reward earned! Unlocking module: " + moduleKey);
                            if (KEY_ALL_SPECIAL.equals(moduleKey)) {
                                recordAllUnlocked(activity);
                            } else {
                                recordUnlocked(activity, moduleKey);
                            }

                            String successMsg;
                            if ("gujarati".equalsIgnoreCase(language)) {
                                successMsg = "🎉 " + finalModNameGuj + " ૨૪ કલાક માટે અનલૉક થઈ ગયું!";
                            } else if ("hindi".equalsIgnoreCase(language)) {
                                successMsg = "🎉 " + finalModNameHin + " २४ घंटे के लिए अनलॉक हो गया!";
                            } else if ("marathi".equalsIgnoreCase(language)) {
                                successMsg = "🎉 " + finalModNameEng + " २४ तासांसाठी अनलॉक झाले!";
                            } else if ("kannada".equalsIgnoreCase(language)) {
                                successMsg = "🎉 " + finalModNameEng + " 24 ಗಂಟೆಗಳ ಕಾಲ ಅನ್‌ಲಾಕ್ ಆಗಿದೆ!";
                            } else if ("telugu".equalsIgnoreCase(language)) {
                                successMsg = "🎉 " + finalModNameEng + " 24 గంటల పాటు అన్‌లాక్ చేయబడింది!";
                            } else if ("tamil".equalsIgnoreCase(language)) {
                                successMsg = "🎉 " + finalModNameEng + " 24 மணிநேரத்திற்கு திறக்கப்பட்டது!";
                            } else {
                                successMsg = "🎉 " + finalModNameEng + " unlocked for 24 hours!";
                            }
                            Toast.makeText(activity, successMsg, Toast.LENGTH_SHORT).show();

                            if (onUnlocked != null) {
                                onUnlocked.run();
                            }
                        } else {
                            Log.w(TAG, "User skipped or cancelled the reward video.");
                            String cancelMsg;
                            if ("gujarati".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ મોડ્યુલ અનલૉક કરવા માટે વિડિઓ પૂરો જોવો જરૂરી છે.";
                            } else if ("hindi".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ मॉड्यूल अनलॉक करने के लिए पूरा वीडियो देखना आवश्यक है।";
                            } else if ("marathi".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ मॉड्यूल अनलॉक करण्यासाठी पूर्ण व्हिडिओ पाहणे आवश्यक आहे.";
                            } else if ("kannada".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ ಮಾಡ್ಯೂಲ್ ಅನ್‌ಲಾಕ್ ಮಾಡಲು ಪೂರ್ಣ ವೀಡಿಯೊ ನೋಡುವುದು ಕಡ್ಡಾಯವಾಗಿದೆ.";
                            } else if ("telugu".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ మాడ్యూల్ అన్‌లాక్ చేయడానికి పూర్తి వీడియో చూడడం తప్పనిసరి.";
                            } else if ("tamil".equalsIgnoreCase(language)) {
                                cancelMsg = "⚠️ தொகுதியைத் திறக்க முழு வீடியோவையும் பார்க்க வேண்டும்.";
                            } else {
                                cancelMsg = "⚠️ You must watch the complete video ad to unlock this module.";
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
                        } else if ("marathi".equalsIgnoreCase(language)) {
                            failMsg = "व्हिडिओ लोड होऊ शकला नाही. कृपया थोड्या वेळाने पुन्हा प्रयत्न करा.";
                        } else if ("kannada".equalsIgnoreCase(language)) {
                            failMsg = "ವೀಡಿಯೊ ಲೋಡ್ ಆಗಲಿಲ್ಲ. ದಯವಿಟ್ಟು ಸ್ವಲ್ಪ ಸಮಯದ ನಂತರ ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.";
                        } else if ("telugu".equalsIgnoreCase(language)) {
                            failMsg = "వీడియో లోడ్ కాలేదు. దయచేసి కాసేపటి తర్వాత మళ్లీ ప్రయత్నించండి.";
                        } else if ("tamil".equalsIgnoreCase(language)) {
                            failMsg = "வீடியோவை ஏற்ற முடியவில்லை. சிறிது நேரம் கழித்து மீண்டும் முயற்சிக்கவும்.";
                        } else {
                            failMsg = "Video ad could not be loaded. Please try again later.";
                        }
                        Toast.makeText(activity, failMsg, Toast.LENGTH_SHORT).show();
                    if (KEY_ALL_SPECIAL.equals(moduleKey)) {
                        recordAllUnlocked(activity);
                    } else {
                        recordUnlocked(activity, moduleKey);
                    }
                    if (onUnlocked != null) {
                        onUnlocked.run();
                    }
                    }
                });
            });
        }

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> { Task_AnalyticsManager.getInstance(activity).trackRewardPopupDismissed("special_module_" + moduleKey, "special_module_dialog"); dialog.dismiss(); });
        }

        Task_AnalyticsManager.getInstance(activity).trackRewardPopupShown("special_module_" + moduleKey, "special_module_dialog");
        dialog.show();
    }
}
