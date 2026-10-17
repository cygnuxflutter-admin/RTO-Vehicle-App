package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;


public class GlobalTracker {
    public static final String BIKE = "BIKE";
    public static final String BIKE_BRAND = "BIKE_BRAND";
    public static final String BIKE_MODEL = "BIKE_MODEL";
    public static final String BIKE_PRICE_RANGE = "BIKE_PRICE_RANGE";
    public static final String BIKE_VARIANT = "BIKE_VARIANT";
    public static final String BUTTON = "BUTTON";
    public static final String BUTTON_BIKE_BRANDS = "BIKE_BRANDS";
    public static final String BUTTON_CAR_BRANDS = "CAR_BRANDS";
    public static final String BUTTON_COMPARE_BIKES = "COMPARE_BIKES";
    public static final String BUTTON_COMPARE_CARS = "COMPARE_CARS";
    public static final String BUTTON_CONTACT_US = "CONTACT_US";
    public static final String BUTTON_FAVOURITES = "FAVOURITES";
    public static final String BUTTON_MORE_APPS = "MORE_APPS";
    public static final String BUTTON_NEW_FEATURES = "NEW_FEATURES";
    public static final String BUTTON_PLAY_GAMES = "PLAY_GAMES";
    public static final String BUTTON_PROFILE = "PROFILE";
    public static final String BUTTON_RATE_APP = "RATE_APP";
    public static final String BUTTON_RATE_APP_NO = "RATE_APP_NO";
    public static final String BUTTON_RATE_APP_YES = "RATE_APP_YES";
    public static final String BUTTON_REPORT_INACCURACY = "REPORT_INACCURACY";
    public static final String BUTTON_RESALE_VALUE_CALCULATOR = "RESALE_VALUE_CALCULATOR";
    public static final String BUTTON_RTO_OFFICES = "RTO_OFFICES";
    public static final String BUTTON_SEARCH_CHALLAN = "SEARCH_CHALLAN";
    public static final String BUTTON_SEARCH_LICENSE = "SEARCH_LICENSE";
    public static final String BUTTON_SEARCH_RC = "SEARCH_RC";
    public static final String BUTTON_SHARE_APP = "SHARE_APP";
    public static final String BUTTON_SHARE_BIKE_DEALERS = "SHARE_BIKE_DEALERS";
    public static final String BUTTON_SHARE_BIKE_MODEL = "SHARE_BIKE_MODEL";
    public static final String BUTTON_SHARE_CAR_DEALERS = "SHARE_CAR_DEALERS";
    public static final String BUTTON_SHARE_CAR_MODEL = "SHARE_CAR_MODEL";
    public static final String BUTTON_SHARE_CHALLAN_DETAILS = "SHARE_CHALLAN_DETAILS";
    public static final String BUTTON_SHARE_DRIVING_SCHOOLS = "SHARE_DRIVING_SCHOOLS";
    public static final String BUTTON_SHARE_FINANCE_DETAILS = "SHARE_FINANCE_DETAILS";
    public static final String BUTTON_SHARE_INSURANCE_DETAILS = "SHARE_INSURANCE_DETAILS";
    public static final String BUTTON_SHARE_LICENSE_DETAILS = "SHARE_LICENSE_DETAILS";
    public static final String BUTTON_SHARE_VEHICLE_DETAILS = "SHARE_VEHICLE_DETAILS";
    public static final String BUTTON_START_APP = "START_APP";
    public static final String BUTTON_TRENDING_PERSONS = "TRENDING_PERSONS";
    public static final String CAR = "CAR";
    public static final String CAR_BRAND = "CAR_BRAND";
    public static final String CAR_MODEL = "CAR_MODEL";
    public static final String CAR_PRICE_RANGE = "CAR_PRICE_RANGE";
    public static final String CAR_VARIANT = "CAR_VARIANT";
    public static final String EVENT_CHALLAN_NO = "CHALLAN_NO";
    public static final String EVENT_DL_NO = "DL_NO";
    public static final String EVENT_DOB = "DOB";
    public static final String EVENT_JSON_RESPONSE = "JSON_RESPONSE";
    public static final String EVENT_LOG_LICENSE_DETAILS = "EVENT_LOG_LICENSE_DETAILS";
    public static final String EVENT_LOG_VEHICLE_DETAILS = "EVENT_LOG_VEHICLE_DETAILS";
    public static final String EVENT_VEHICLE_DETAILS_RESPONSE_MESSAGE = "VEHICLE_DETAILS_RESPONSE_MESSAGE";
    public static final String EVENT_VEHICLE_DETAILS_RESPONSE_STATUS = "VEHICLE_DETAILS_RESPONSE_STATUS";
    public static final String EVENT_VEHICLE_NO = "VEHICLE_NO";
    private static final String TAG = "GlobalTracker";

    private static volatile GlobalTracker sInstance;
    private final com.google.firebase.analytics.FirebaseAnalytics mFirebaseAnalytics;

    public interface Provider {
        GlobalTracker getTracker();
    }

    public GlobalTracker(Context context) {
        com.google.firebase.analytics.FirebaseAnalytics fa = null;
        if (context != null) {
            try {
                Context appContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
                fa = com.google.firebase.analytics.FirebaseAnalytics.getInstance(appContext);
            } catch (Exception e) {
                Log.e(TAG, "Error initializing FirebaseAnalytics: " + e.getMessage());
            }
        }
        this.mFirebaseAnalytics = fa;
    }

    public static GlobalTracker from(Context context) {
        if (context != null && context.getApplicationContext() instanceof Provider) {
            try {
                return ((Provider) context.getApplicationContext()).getTracker();
            } catch (Exception ignored) {}
        }
        if (sInstance == null) {
            synchronized (GlobalTracker.class) {
                if (sInstance == null && context != null) {
                    sInstance = new GlobalTracker(context);
                }
            }
        }
        return sInstance;
    }

    public static GlobalTracker from(Fragment fragment) {
        if (fragment != null && fragment.getActivity() != null) {
            return from(fragment.getActivity());
        }
        return sInstance;
    }

    public void sendSelectButtonEvent(String str) {
        if (str == null) return;
        try {
            Bundle bundle = new Bundle();
            bundle.putString(com.google.firebase.analytics.FirebaseAnalytics.Param.ITEM_NAME, str);
            bundle.putString(com.google.firebase.analytics.FirebaseAnalytics.Param.CONTENT_TYPE, BUTTON);
            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.logEvent(com.google.firebase.analytics.FirebaseAnalytics.Event.SELECT_ITEM, bundle);
                Log.d(TAG, "Logged SELECT_ITEM: " + str);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error logging select button event: " + e.getMessage());
        }
    }

    public void logScreenView(Activity activity, String screenName) {
        if (activity == null || screenName == null) return;
        try {
            Bundle bundle = new Bundle();
            bundle.putString(com.google.firebase.analytics.FirebaseAnalytics.Param.SCREEN_NAME, screenName);
            bundle.putString(com.google.firebase.analytics.FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.logEvent(com.google.firebase.analytics.FirebaseAnalytics.Event.SCREEN_VIEW, bundle);
                Log.d(TAG, "Logged SCREEN_VIEW: " + screenName);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error logging screen view: " + e.getMessage());
        }
    }

    public void logNavigationBack(String fromScreen, String backType) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString("from_screen", fromScreen != null ? fromScreen : "UnknownScreen");
            bundle.putString("back_type", backType != null ? backType : "system_back");
            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.logEvent("navigation_back", bundle);
                Log.d(TAG, "Logged navigation_back: " + fromScreen + " (" + backType + ")");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error logging navigation back: " + e.getMessage());
        }
    }

    public void logFeatureOpened(String featureId, String category) {
        if (featureId == null) return;
        try {
            Bundle bundle = new Bundle();
            bundle.putString("feature_id", featureId);
            if (category != null) {
                bundle.putString("category", category);
            }
            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.logEvent("feature_opened", bundle);
                Log.d(TAG, "Logged feature_opened: " + featureId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error logging feature_opened: " + e.getMessage());
        }
    }

    public void logCustomEvent(String eventName, Bundle bundle) {
        if (eventName == null) return;
        try {
            if (mFirebaseAnalytics != null) {
                mFirebaseAnalytics.logEvent(eventName, bundle != null ? bundle : new Bundle());
                Log.d(TAG, "Logged custom event: " + eventName);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error logging custom event: " + e.getMessage());
        }
    }
}
