package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.Context;

public class Task_LoaderLanguageHelper {

    public static String resolveLanguage(Context context, String explicitLanguage) {
        if (explicitLanguage != null && !explicitLanguage.trim().isEmpty()) {
            return explicitLanguage.toLowerCase().trim();
        }
        if (context != null) {
            Task_PreferenceClass pref = new Task_PreferenceClass(context);
            String lang = pref.getDataType("user_selected_language", "");
            if (lang != null && !lang.trim().isEmpty()) {
                return lang.toLowerCase().trim();
            }
            String lanName = pref.getDataType("LanName", "english");
            if (lanName != null && !lanName.trim().isEmpty()) {
                return lanName.toLowerCase().trim();
            }
        }
        return "english";
    }

    public static String getQuestionsLoadingText(Context context, String lang) {
        String resolved = resolveLanguage(context, lang);
        if ("gujarati".equalsIgnoreCase(resolved)) {
            return "વધુ પ્રશ્નો લોડ થઈ રહ્યા છે...";
        } else if ("hindi".equalsIgnoreCase(resolved)) {
            return "और प्रश्न लोड हो रहे हैं...";
        } else if ("marathi".equalsIgnoreCase(resolved)) {
            return "अधिक प्रश्न लोड होत आहेत...";
        } else if ("kannada".equalsIgnoreCase(resolved)) {
            return "ಹೆಚ್ಚಿನ ಪ್ರಶ್ನೆಗಳು ಲೋಡ್ ಆಗುತ್ತಿವೆ...";
        } else if ("telugu".equalsIgnoreCase(resolved)) {
            return "మరిన్ని ప్రశ్నలు లోడ్ అవుతున్నాయి...";
        } else if ("tamil".equalsIgnoreCase(resolved)) {
            return "மேலும் கேள்விகள் ஏற்றப்படுகின்றன...";
        } else {
            return "Loading more questions...";
        }
    }

    public static String getSignsLoadingText(Context context, String lang) {
        String resolved = resolveLanguage(context, lang);
        if ("gujarati".equalsIgnoreCase(resolved)) {
            return "વધુ ટ્રાફિક ચિહ્નો લોડ થઈ રહ્યા છે...";
        } else if ("hindi".equalsIgnoreCase(resolved)) {
            return "और ट्रैफिक संकेत लोड हो रहे हैं...";
        } else if ("marathi".equalsIgnoreCase(resolved)) {
            return "अधिक वाहतूक चिन्हे लोड होत आहेत...";
        } else if ("kannada".equalsIgnoreCase(resolved)) {
            return "ಹೆಚ್ಚಿನ ಸಂಚಾರ ಚಿಹ್ನೆಗಳು ಲೋಡ್ ಆಗುತ್ತಿವೆ...";
        } else if ("telugu".equalsIgnoreCase(resolved)) {
            return "మరిన్ని ట్రాఫిక్ సంకేతాలు లోడ్ అవుతున్నాయి...";
        } else if ("tamil".equalsIgnoreCase(resolved)) {
            return "மேலும் போக்குவரத்து அறிகுறிகள் ஏற்றப்படுகின்றன...";
        } else {
            return "Loading more traffic signs...";
        }
    }

    public static String getLocationsLoadingText(Context context, String lang) {
        String resolved = resolveLanguage(context, lang);
        if ("gujarati".equalsIgnoreCase(resolved)) {
            return "વધુ રાજ્યો અને શહેરો લોડ થઈ રહ્યા છે...";
        } else if ("hindi".equalsIgnoreCase(resolved)) {
            return "और राज्य और शहर लोड हो रहे हैं...";
        } else if ("marathi".equalsIgnoreCase(resolved)) {
            return "अधिक राज्ये आणि शहरे लोड होत आहेत...";
        } else if ("kannada".equalsIgnoreCase(resolved)) {
            return "ಹೆಚ್ಚಿನ ರಾಜ್ಯಗಳು ಮತ್ತು ನಗರಗಳು ಲೋಡ್ ಆಗುತ್ತಿವೆ...";
        } else if ("telugu".equalsIgnoreCase(resolved)) {
            return "మరిన్ని రాష్ట్రాలు మరియు నగరాలు లోడ్ అవుతున్నాయి...";
        } else if ("tamil".equalsIgnoreCase(resolved)) {
            return "மேலும் மாநிலங்கள் மற்றும் நகரங்கள் ஏற்றப்படுகின்றன...";
        } else {
            return "Loading more states & cities...";
        }
    }
}
