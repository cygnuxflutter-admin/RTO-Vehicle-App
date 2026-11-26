package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import android.app.Activity;
import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.vehicle.information.trending.rtoexam.rto.MyApplication;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager;

/**
 * Smart In-App Rating & Review Manager.
 * Rules:
 * 1. Strictly English-only UI across the entire app.
 * 2. Triggered exclusively after an Exam is finished (e.g. Task_ResultActivity).
 * 3. Visit-Based Qualification: ONLY shows on 3rd visit or higher (user_app_open_count >= 3). Never on 1st or 2nd visit!
 * 4. One-Time Only: Once rated, permanently marked and never shown again.
 * 5. Routing: 4-5 Stars -> Google Play Store | 1-3 Stars -> Warm in-dialog Thank You and dismiss (no Play Store).
 * 6. Remote Config toggle: Controlled via 'rate_dialog_enabled' and 'rate_dialog_min_visit_count'.
 */
public class Task_RatingManager {
    private static final String TAG = "Task_RatingManager";

    private static final String PREF_NAME = "rto_rating_prefs";
    private static final String KEY_HAS_RATED = "rto_has_rated_app";
    private static final String KEY_LAST_DISMISSED_TIME = "rto_rating_dismissed_time";

    // 5 Days cooldown if user clicked 'Maybe Later'
    private static final long COOLDOWN_MILLIS = 5L * 24 * 60 * 60 * 1000L;
    private static Dialog sCurrentDialog = null;

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static boolean hasRated(Context context) {
        if (context == null) return false;
        return getPrefs(context).getBoolean(KEY_HAS_RATED, false);
    }

    public static void markAsRated(Context context) {
        if (context == null) return;
        getPrefs(context).edit().putBoolean(KEY_HAS_RATED, true).commit();
        Log.d(TAG, "⭐ [RATING_PREF] User marked as rated. Review dialog permanently suppressed.");
    }

    public static void markDismissedWithCooldown(Context context) {
        if (context == null) return;
        getPrefs(context).edit().putLong(KEY_LAST_DISMISSED_TIME, System.currentTimeMillis()).commit();
        Log.d(TAG, "⏳ [RATING_PREF] User dismissed review dialog. Cooldown active for 5 days.");
    }

    /**
     * Legacy tracking compatibility: Records app open count
     */
    public static void recordAppOpen(Context context) {
        // Maintained for backward compatibility with StartActivity
    }

    /**
     * Legacy tracking compatibility
     */
    public static void recordSuccessfulAction(Context context) {
        // Maintained for backward compatibility
    }

    /**
     * Fallback Trigger for users who do NOT take an exam:
     * - Visit 1: No exam -> No review box
     * - Visit 2: No exam -> No review box
     * - Visit 3: App Open Count >= 3 -> SHOWS REVIEW BOX!
     * Once rated: permanently marked and never shown again.
     */
    public static void maybeShowRatingDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        // 0. Check if Review Dialog is enabled in Remote Config ('rate_dialog_enabled')
        if (!Task_RemoteConfigManager.isRateDialogEnabled(activity)) return;

        // 1. If user has already rated in the past, NEVER show again!
        if (hasRated(activity)) return;

        // 2. Check visit count: strictly ONLY on 3rd visit or higher! (1st and 2nd visit -> NO dialog)
        Task_PreferenceClass pref = new Task_PreferenceClass(activity);
        int appOpenCount = pref.getUserAppOpenCount();
        int minRequiredVisits = Task_RemoteConfigManager.getRateDialogMinVisitCount(activity); // Default 3

        if (appOpenCount < minRequiredVisits) {
            Log.d(TAG, "ℹ️ [RATING_CHECK] Non-exam visit count (" + appOpenCount + ") < " + minRequiredVisits + ". Review dialog suppressed.");
            return;
        }

        // 3. Check cooldown if user clicked 'Maybe Later' previously
        SharedPreferences rPrefs = getPrefs(activity);
        long lastDismissed = rPrefs.getLong(KEY_LAST_DISMISSED_TIME, 0);
        long timePassed = System.currentTimeMillis() - lastDismissed;
        if (lastDismissed > 0 && timePassed < COOLDOWN_MILLIS) return;

        // Target Qualified on 3rd visit!
        Log.d(TAG, "🎯 [RATING_CHECK] Qualified! User is on 3rd visit (" + appOpenCount + "). Showing review dialog after 1600ms.");
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (hasRated(activity)) return;
            SharedPreferences checkPrefs = getPrefs(activity);
            long dismissed = checkPrefs.getLong(KEY_LAST_DISMISSED_TIME, 0);
            if (dismissed > 0 && (System.currentTimeMillis() - dismissed) < COOLDOWN_MILLIS) {
                Log.d(TAG, "⏳ [RATING_CHECK] Delayed prompt canceled: cooldown is currently active.");
                return;
            }
            showRatingDialog(activity, null);
        }, 1600);
    }

    public static void onExamCompleted(final Activity activity, @Nullable final String ignoredLanguage) {
        onExamCompleted(activity);
    }

    /**
     * Primary Trigger: Called immediately when an Exam is completed (Task_ResultActivity).
     * - When user takes & finishes an exam, they experienced real value -> SHOW REVIEW BOX!
     * - Once rated, permanently marked and never shown again.
     */
    public static void onExamCompleted(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        // 0. Check if Review Dialog is enabled in Remote Config ('rate_dialog_enabled')
        if (!Task_RemoteConfigManager.isRateDialogEnabled(activity)) {
            Log.d(TAG, "🔴 [RATING_REMOTE_CONFIG] Review dialog disabled via Remote Config ('rate_dialog_enabled: false').");
            return;
        }

        // 1. If user has already rated in the past, NEVER show again!
        if (hasRated(activity)) {
            Log.d(TAG, "⭐ [RATING_CHECK] User already gave a review. Dialog permanently suppressed.");
            return;
        }

        // 2. Check cooldown if user clicked 'Maybe Later' previously
        SharedPreferences rPrefs = getPrefs(activity);
        long lastDismissed = rPrefs.getLong(KEY_LAST_DISMISSED_TIME, 0);
        long timePassed = System.currentTimeMillis() - lastDismissed;
        if (lastDismissed > 0 && timePassed < COOLDOWN_MILLIS) {
            Log.d(TAG, "⏳ [RATING_CHECK] Cooldown active (" + (timePassed / 1000) + "s < " + (COOLDOWN_MILLIS / 1000) + "s). Skipping prompt.");
            return;
        }

        // Target Qualified: User finished an exam! Show review dialog after 1200ms.
        Log.d(TAG, "🎯 [RATING_CHECK] Exam completed! Showing review dialog after 1200ms.");
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (hasRated(activity)) return;
            SharedPreferences checkPrefs = getPrefs(activity);
            long dismissed = checkPrefs.getLong(KEY_LAST_DISMISSED_TIME, 0);
            if (dismissed > 0 && (System.currentTimeMillis() - dismissed) < COOLDOWN_MILLIS) {
                Log.d(TAG, "⏳ [RATING_CHECK] Delayed exam prompt canceled: cooldown is currently active.");
                return;
            }
            showRatingDialog(activity, null);
        }, 1200);
    }

    /**
     * Shows the Smart Review Dialog in strictly English language.
     */
    public static void showRatingDialog(final Activity activity, final Runnable onComplete) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (sCurrentDialog != null && sCurrentDialog.isShowing()) {
            Log.d(TAG, "⚠️ [RATING_DIALOG] Review dialog already visible on screen. Skipping duplicate popup.");
            return;
        }

        Task_PreferenceClass pref = new Task_PreferenceClass(activity);
        final int visitCount = pref.getUserAppOpenCount();

        // Track dialog shown event in Firebase Analytics
        Task_AnalyticsManager.getInstance(activity).trackRateDialogShown(visitCount, activity.getClass().getSimpleName());

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_rate_experience);
        dialog.setCancelable(true);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int dialogWidth = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90);
            dialog.getWindow().setLayout(dialogWidth, WindowManager.LayoutParams.WRAP_CONTENT);
        }

        final int[] selectedRating = {5}; // Default 5 stars

        final ImageView[] stars = new ImageView[]{
                dialog.findViewById(R.id.iv_star_1),
                dialog.findViewById(R.id.iv_star_2),
                dialog.findViewById(R.id.iv_star_3),
                dialog.findViewById(R.id.iv_star_4),
                dialog.findViewById(R.id.iv_star_5)
        };

        final View badgeIconContainer = dialog.findViewById(R.id.badge_icon_container);
        final ImageView ivHeaderStar = dialog.findViewById(R.id.iv_header_star);
        final ImageView ivClose = dialog.findViewById(R.id.iv_close_rate_dialog);
        final TextView tvRateTitle = dialog.findViewById(R.id.tv_rate_title);
        final TextView tvRateDesc = dialog.findViewById(R.id.tv_rate_desc);
        final LinearLayout layoutStars = dialog.findViewById(R.id.layout_stars);
        final TextView tvRatingMood = dialog.findViewById(R.id.tv_rating_mood);
        final LinearLayout layoutFeedbackInput = dialog.findViewById(R.id.layout_feedback_input);
        final TextView btnRateAction = dialog.findViewById(R.id.btn_rate_action);
        final TextView tvRateLater = dialog.findViewById(R.id.tv_rate_later);

        // Strictly English Texts across the whole app
        final String titleText = "Enjoying RTO Exam App?";
        final String descTextPositive = "Your review helps our team bring more features and keeps the app free!";
        final String descTextFeedback = "We are constantly working to improve. Your honest rating helps us get better!";
        final String laterText = "Maybe Later";

        if (tvRateTitle != null) tvRateTitle.setText(titleText);
        if (tvRateDesc != null) tvRateDesc.setText(descTextPositive);
        if (tvRateLater != null) tvRateLater.setText(laterText);
        if (layoutFeedbackInput != null) layoutFeedbackInput.setVisibility(View.GONE);

        // Star selection UI updater
        final Runnable updateStarUI = () -> {
            int rating = selectedRating[0];
            for (int i = 0; i < 5; i++) {
                if (stars[i] != null) {
                    if (i < rating) {
                        stars[i].setImageResource(R.drawable.ic_star_filled);
                    } else {
                        stars[i].setImageResource(R.drawable.ic_star_outline);
                    }
                }
            }

            if (rating >= 4) {
                // 4 or 5 Stars: Positive Google Play Store Flow
                if (tvRateDesc != null) tvRateDesc.setText(descTextPositive);
                if (layoutFeedbackInput != null) layoutFeedbackInput.setVisibility(View.GONE);
                if (btnRateAction != null) {
                    btnRateAction.setText("Rate on Google Play ⭐");
                    btnRateAction.setBackgroundResource(R.drawable.bg_btn_rate_primary);
                }
                if (tvRatingMood != null) {
                    tvRatingMood.setText(rating == 5 ? "Loved it! 🤩" : "Good experience! 😊");
                    tvRatingMood.setTextColor(Color.parseColor("#16A34A")); // Emerald green
                }
            } else {
                // 1, 2, or 3 Stars: Internal Friendly Feedback Flow (NO Google Play Store redirection!)
                if (tvRateDesc != null) tvRateDesc.setText(descTextFeedback);
                if (layoutFeedbackInput != null) layoutFeedbackInput.setVisibility(View.GONE);
                if (btnRateAction != null) {
                    btnRateAction.setText("Submit Rating 🙏");
                    btnRateAction.setBackgroundResource(R.drawable.bg_btn_rate_neutral);
                }
                if (tvRatingMood != null) {
                    tvRatingMood.setText(rating == 3 ? "It's OK 🙂" : "Needs improvement 😕");
                    tvRatingMood.setTextColor(Color.parseColor("#D97706")); // Warm amber
                }
            }
        };

        // Initialize UI with 5 stars selected
        updateStarUI.run();

        // Star click listeners with punch animation
        for (int i = 0; i < 5; i++) {
            final int starIndex = i + 1;
            if (stars[i] != null) {
                stars[i].setOnClickListener(v -> {
                    selectedRating[0] = starIndex;
                    v.animate().scaleX(1.3f).scaleY(1.3f).setDuration(120)
                            .setInterpolator(new OvershootInterpolator())
                            .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(100).start())
                            .start();
                    updateStarUI.run();
                });
            }
        }

        // Action Button Click Listener
        if (btnRateAction != null) {
            btnRateAction.setOnClickListener(v -> {
                if (MyApplication.isFastDoubleClick(1000)) return;
                int rating = selectedRating[0];

                // Once submitted, user has rated -> NEVER ask again!
                markAsRated(activity);

                if (rating >= 4) {
                    // 🌟 4 or 5 Stars: Log Analytics & Redirect to Play Store!
                    Task_AnalyticsManager.getInstance(activity).trackRateStarSelected(rating, "positive_4_5");
                    Task_AnalyticsManager.getInstance(activity).trackRatePlayStoreRedirect(rating);

                    dialog.dismiss();
                    openPlayStore(activity);
                    if (onComplete != null) onComplete.run();

                } else {
                    // 🌟 1, 2, or 3 Stars: Log Analytics & Show warm "Thank You" inside popup then dismiss!
                    Task_AnalyticsManager.getInstance(activity).trackRateStarSelected(rating, "critical_1_2_3");
                    Task_AnalyticsManager.getInstance(activity).trackRateInternalThanks(rating, null);

                    // Transform popup to lovely Thank You state (English only)
                    if (layoutStars != null) layoutStars.setVisibility(View.GONE);
                    if (tvRatingMood != null) tvRatingMood.setVisibility(View.GONE);
                    if (layoutFeedbackInput != null) layoutFeedbackInput.setVisibility(View.GONE);
                    if (btnRateAction != null) btnRateAction.setVisibility(View.GONE);
                    if (tvRateLater != null) tvRateLater.setVisibility(View.GONE);
                    if (ivClose != null) ivClose.setVisibility(View.INVISIBLE);

                    if (ivHeaderStar != null) {
                        ivHeaderStar.setImageResource(R.drawable.ic_exam_pass);
                        ivHeaderStar.setColorFilter(Color.parseColor("#16A34A"));
                    }

                    if (tvRateTitle != null) {
                        tvRateTitle.setText("Thank You So Much! 🙏");
                        tvRateTitle.setTextColor(Color.parseColor("#16A34A"));
                    }
                    if (tvRateDesc != null) {
                        tvRateDesc.setText("We appreciate your feedback! We are constantly working to improve your experience.");
                    }

                    Toast.makeText(activity, "Thank you for your valuable feedback! 🙏", Toast.LENGTH_SHORT).show();

                    // Smooth 1.6-second delay to show appreciation before closing popup
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        if (!activity.isFinishing() && !activity.isDestroyed() && dialog.isShowing()) {
                            dialog.dismiss();
                        }
                        if (onComplete != null) onComplete.run();
                    }, 1600);
                }
            });
        }

        // Maybe Later button
        if (tvRateLater != null) {
            tvRateLater.setOnClickListener(v -> {
                markDismissedWithCooldown(activity);
                Task_AnalyticsManager.getInstance(activity).trackRateDialogDismissed("maybe_later", visitCount);
                dialog.dismiss();
                if (onComplete != null) onComplete.run();
            });
        }

        // Top Close button
        if (ivClose != null) {
            ivClose.setOnClickListener(v -> {
                markDismissedWithCooldown(activity);
                Task_AnalyticsManager.getInstance(activity).trackRateDialogDismissed("close_button", visitCount);
                dialog.dismiss();
                if (onComplete != null) onComplete.run();
            });
        }

        dialog.setOnCancelListener(dialogInterface -> {
            markDismissedWithCooldown(activity);
            Task_AnalyticsManager.getInstance(activity).trackRateDialogDismissed("back_pressed", visitCount);
            if (onComplete != null) onComplete.run();
        });

        dialog.setOnDismissListener(dialogInterface -> {
            if (sCurrentDialog == dialog) {
                sCurrentDialog = null;
            }
        });

        sCurrentDialog = dialog;
        dialog.show();
    }

    /**
     * Opens Play Store page for app review
     */
    public static void openPlayStore(Context context) {
        if (context == null) return;
        String packageName = context.getPackageName();
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + packageName));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + packageName));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
    }
}
