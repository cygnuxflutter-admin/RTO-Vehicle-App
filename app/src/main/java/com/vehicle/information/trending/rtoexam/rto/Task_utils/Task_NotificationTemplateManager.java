package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Task_NotificationTemplateManager {

    private static final String TAG = "NotificationTemplateMgr";
    private static final String PREF_NAME = "rto_local_notification_prefs";
    private static final String KEY_CURRENT_INDEX = "local_template_current_index";
    private static final String ASSET_FILE = "rto_notification_templates.json";

    public static class Template {
        private final int id;
        private final String title;
        private final String message;
        private final String type;
        private final String target;

        public Template(int id, String title, String message, String type, String target) {
            this.id = id;
            this.title = title;
            this.message = message;
            this.type = type;
            this.target = target;
        }

        public int getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public String getMessage() {
            return message;
        }

        public String getType() {
            return type;
        }

        public String getTarget() {
            return target;
        }
    }

    private static List<Template> sCachedTemplates = null;

    /**
     * Loads the 1,000 static notification templates from assets.
     */
    public static synchronized List<Template> getTemplates(Context context) {
        if (sCachedTemplates != null && !sCachedTemplates.isEmpty()) {
            return sCachedTemplates;
        }

        List<Template> list = new ArrayList<>();
        try {
            InputStream is = context.getAssets().open(ASSET_FILE);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            is.close();

            JSONArray array = new JSONArray(sb.toString());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                int id = obj.optInt("id", i + 1);
                String title = obj.optString("title", "🚗 RTO Daily Tip");
                String message = obj.optString("message", "Stay updated with daily traffic rules & vehicle guidance.");
                String type = obj.optString("type", "GENERAL");
                String target = obj.optString("target", "EXAM");
                list.add(new Template(id, title, message, type, target));
            }
            Log.d(TAG, "Loaded " + list.size() + " static templates from assets.");
        } catch (Exception e) {
            Log.e(TAG, "Failed to load templates from assets: " + e.getMessage(), e);
        }

        if (list.isEmpty()) {
            // Algorithmic safety fallback: generate 1000 fallback templates so it NEVER fails
            list = generateFallbackTemplates();
            Log.w(TAG, "Using generated fallback templates. Total: " + list.size());
        }

        sCachedTemplates = list;
        return sCachedTemplates;
    }

    /**
     * Retrieves the next template sequentially from the 1,000 template pool and advances the index.
     * When reaching 1,000, it safely loops back to 1.
     */
    public static synchronized Template getNextTemplate(Context context) {
        List<Template> templates = getTemplates(context);
        if (templates.isEmpty()) {
            return new Template(1, "🚗 Daily RTO Tip", "Keep your vehicle documents updated and follow traffic rules.", "GENERAL", "EXAM");
        }

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int currentIndex = prefs.getInt(KEY_CURRENT_INDEX, 0);

        if (currentIndex < 0 || currentIndex >= templates.size()) {
            currentIndex = 0;
        }

        Template selected = templates.get(currentIndex);

        // Advance to next index for the next scheduled alarm
        int nextIndex = (currentIndex + 1) % templates.size();
        prefs.edit().putInt(KEY_CURRENT_INDEX, nextIndex).apply();

        Log.d(TAG, "Delivered template index " + currentIndex + " (ID: " + selected.getId() + "). Next index: " + nextIndex);
        return selected;
    }

    /**
     * Retrieves a random template from the pool without advancing the sequential counter.
     */
    public static Template getRandomTemplate(Context context) {
        List<Template> templates = getTemplates(context);
        if (templates.isEmpty()) {
            return new Template(1, "🚗 Daily RTO Tip", "Follow traffic signs and drive safely today!", "GENERAL", "EXAM");
        }
        int randomIndex = new Random().nextInt(templates.size());
        return templates.get(randomIndex);
    }

    public static int getTotalTemplatesCount(Context context) {
        return getTemplates(context).size();
    }

    public static int getCurrentTemplateIndex(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_CURRENT_INDEX, 0);
    }

    /**
     * Fallback generator ensuring 1,000 valid templates exist even if assets reading encounters an error.
     */
    private static List<Template> generateFallbackTemplates() {
        List<Template> list = new ArrayList<>();
        String[] titles = {
                "🚦 RTO Traffic Rule Alert",
                "📝 Daily RTO Exam Question",
                "🔧 Vehicle Maintenance Tip",
                "⛽ Fuel Saving & Mileage Hack",
                "🛑 Traffic Road Sign Guide",
                "📄 Vehicle Document Reminder",
                "🛡️ Safe Driving Technique",
                "💡 Smart Vehicle Calculator"
        };
        String[] types = {"RULES", "EXAM", "MAINTENANCE", "FUEL", "SYMBOL", "DOCUMENT", "SAFETY", "CALCULATOR"};
        String[] targets = {"RULES", "EXAM", "MAINTENANCE", "MILEAGE", "SYMBOL", "DOCUMENT", "RULES", "LOAN"};

        for (int i = 1; i <= 1000; i++) {
            int catIndex = (i - 1) % titles.length;
            String title = titles[catIndex] + " #" + i;
            String message = "RTO Tip #" + i + ": Stay compliant with MV Act, renew PUC & Insurance on time, and practice daily mock tests!";
            list.add(new Template(i, title, message, types[catIndex], targets[catIndex]));
        }
        return list;
    }
}
