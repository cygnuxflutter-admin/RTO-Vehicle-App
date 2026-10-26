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
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.Task;
import com.google.android.play.core.review.ReviewInfo;
import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;
import com.vehicle.information.trending.rtoexam.rto.R;

public class Task_RatingManager {
    private static final String TAG = "Task_RatingManager";

    private static final String PREF_NAME = "rto_rating_prefs";
    private static final String KEY_HAS_RATED = "rto_has_rated_app";
    private static final String KEY_LAST_DISMISSED_TIME = "rto_rating_dismissed_time";
    private static final String KEY_SUCCESS_ACTION_COUNT = "rto_success_action_count";
    private static final String KEY_APP_OPEN_COUNT = "rto_app_open_count";

    // 7 Days cooldown between dismissals
    private static final long COOLDOWN_MILLIS = 7L * 24 * 60 * 60 * 1000L;
    // Show after at least 2 successful actions
    private static final int MIN_SUCCESS_ACTIONS = 2;

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Record a successful user achievement / action (e.g. searched vehicle, checked challan, completed quiz)
     */
    public static void recordSuccessfulAction(Context context) {
        if (context == null) return;
        SharedPreferences prefs = getPrefs(context);
        int currentCount = prefs.getInt(KEY_SUCCESS_ACTION_COUNT, 0);
        prefs.edit().putInt(KEY_SUCCESS_ACTION_COUNT, currentCount + 1).apply();
        Log.d(TAG, "Recorded successful action. Total: " + (currentCount + 1));
    }

    /**
     * Record app launch count
     */
    public static void recordAppOpen(Context context) {
        if (context == null) return;
        SharedPreferences prefs = getPrefs(context);
        int currentCount = prefs.getInt(KEY_APP_OPEN_COUNT, 0);
        prefs.edit().putInt(KEY_APP_OPEN_COUNT, currentCount + 1).apply();
    }

    /**
     * Checks if it is the right time to prompt user for rating
     */
    public static boolean shouldShowRating(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = getPrefs(context);

        // 1. If already rated, never ask again
        if (prefs.getBoolean(KEY_HAS_RATED, false)) {
            return false;
        }

        // 2. If user clicked later, respect cooldown
        long lastDismissed = prefs.getLong(KEY_LAST_DISMISSED_TIME, 0);
        long now = System.currentTimeMillis();
        if (now - lastDismissed < COOLDOWN_MILLIS) {
            return false;
        }

        // 3. User must have experienced real value
        int actions = prefs.getInt(KEY_SUCCESS_ACTION_COUNT, 0);
        int opens = prefs.getInt(KEY_APP_OPEN_COUNT, 0);

        return actions >= MIN_SUCCESS_ACTIONS || opens >= 4;
    }

    /**
     * Call this at "Moment of Delight" (e.g. RC details loaded, quiz completed)
     */
    public static void maybeShowRatingDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        if (shouldShowRating(activity)) {
            // Delay by 1.2 seconds so user sees their content first
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                showRatingDialog(activity, null);
            }, 1200);
        }
    }

    /**
     * Shows the Smart Rating Dialog
     */
    public static void showRatingDialog(Activity activity, Runnable onComplete) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_rate_experience);
        dialog.setCancelable(true);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90),
                    WindowManager.LayoutParams.WRAP_CONTENT
            );
        }

        final int[] selectedRating = {5}; // Default 5 stars

        ImageView[] stars = new ImageView[]{
                dialog.findViewById(R.id.iv_star_1),
                dialog.findViewById(R.id.iv_star_2),
                dialog.findViewById(R.id.iv_star_3),
                dialog.findViewById(R.id.iv_star_4),
                dialog.findViewById(R.id.iv_star_5)
        };

        TextView tvRatingMood = dialog.findViewById(R.id.tv_rating_mood);
        LinearLayout layoutFeedbackInput = dialog.findViewById(R.id.layout_feedback_input);
        EditText etFeedbackText = dialog.findViewById(R.id.et_feedback_text);
        TextView btnRateAction = dialog.findViewById(R.id.btn_rate_action);
        TextView tvRateLater = dialog.findViewById(R.id.tv_rate_later);
        ImageView ivClose = dialog.findViewById(R.id.iv_close_rate_dialog);

        // Helper to update star UI
        Runnable updateStarUI = () -> {
            for (int i = 0; i < 5; i++) {
                if (i < selectedRating[0]) {
                    stars[i].setImageResource(R.drawable.ic_star_filled);
                } else {
                    stars[i].setImageResource(R.drawable.ic_star_outline);
                }
            }

            int rating = selectedRating[0];
            if (rating >= 4) {
                // Happy user -> Google Play Flow
                layoutFeedbackInput.setVisibility(View.GONE);
                btnRateAction.setText("Rate on Google Play ⭐");
                if (rating == 5) {
                    tvRatingMood.setText("Loved it! 🤩");
                } else {
                    tvRatingMood.setText("Good experience! 😊");
                }
            } else {
                // Unhappy/Average user -> In-App Feedback Flow (prevents public 1-star reviews!)
                layoutFeedbackInput.setVisibility(View.VISIBLE);
                btnRateAction.setText("Send Feedback 📩");
                if (rating == 3) {
                    tvRatingMood.setText("It's OK 🙂");
                } else if (rating == 2) {
                    tvRatingMood.setText("Needs improvement 😕");
                } else {
                    tvRatingMood.setText("Disappointed 😔");
                }
            }
        };

        // Initialize with 5 stars
        updateStarUI.run();

        // Setup click listeners for each star
        for (int i = 0; i < 5; i++) {
            final int starIndex = i + 1;
            stars[i].setOnClickListener(v -> {
                selectedRating[0] = starIndex;
                v.animate().scaleX(1.25f).scaleY(1.25f).setDuration(120)
                        .setInterpolator(new OvershootInterpolator())
                        .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(100).start())
                        .start();
                updateStarUI.run();
            });
        }

        // Action button (Rate on Play Store OR Send Feedback)
        btnRateAction.setOnClickListener(v -> {
            int rating = selectedRating[0];
            if (rating >= 4) {
                // Mark rated
                markAsRated(activity);
                dialog.dismiss();

                // Launch In-App Review Flow
                launchInAppReview(activity, onComplete);
            } else {
                // Feedback submitted
                String feedback = etFeedbackText.getText() != null ? etFeedbackText.getText().toString().trim() : "";
                markDismissedWithCooldown(activity);
                dialog.dismiss();

                if (!feedback.isEmpty()) {
                    sendFeedbackEmail(activity, feedback, rating);
                } else {
                    Toast.makeText(activity, "Thank you for your valuable feedback!", Toast.LENGTH_SHORT).show();
                }

                if (onComplete != null) onComplete.run();
            }
        });

        // Remind me later
        tvRateLater.setOnClickListener(v -> {
            markDismissedWithCooldown(activity);
            dialog.dismiss();
            if (onComplete != null) onComplete.run();
        });

        // Close button
        ivClose.setOnClickListener(v -> {
            markDismissedWithCooldown(activity);
            dialog.dismiss();
            if (onComplete != null) onComplete.run();
        });

        dialog.show();
    }

    /**
     * Triggers Google Play In-App Review API with graceful fallback
     */
    public static void launchInAppReview(Activity activity, Runnable onComplete) {
        if (activity == null || activity.isFinishing()) return;

        try {
            ReviewManager manager = ReviewManagerFactory.create(activity);
            Task<ReviewInfo> request = manager.requestReviewFlow();
            request.addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    ReviewInfo reviewInfo = task.getResult();
                    Task<Void> flow = manager.launchReviewFlow(activity, reviewInfo);
                    flow.addOnCompleteListener(flowTask -> {
                        if (onComplete != null) onComplete.run();
                    });
                } else {
                    // Fallback to Play Store app page
                    openPlayStore(activity);
                    if (onComplete != null) onComplete.run();
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error launching In-App Review: " + e.getMessage());
            openPlayStore(activity);
            if (onComplete != null) onComplete.run();
        }
    }

    /**
     * Opens Play Store page directly (useful for manual 'Rate App' button in drawer/start screen)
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

    /**
     * User clicked 'Later' or closed dialog: set 7-day cooldown
     */
    public static void markDismissedWithCooldown(Context context) {
        if (context == null) return;
        getPrefs(context).edit().putLong(KEY_LAST_DISMISSED_TIME, System.currentTimeMillis()).apply();
    }

    /**
     * User rated the app: never disturb again
     */
    public static void markAsRated(Context context) {
        if (context == null) return;
        getPrefs(context).edit().putBoolean(KEY_HAS_RATED, true).apply();
    }

    public static final String SUPPORT_FEEDBACK_EMAIL = "cygnuxmobile@gmail.com";

    /**
     * Send in-app feedback via Email intent to developer
     */
    private static void sendFeedbackEmail(Context context, String feedback, int stars) {
        try {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:" + SUPPORT_FEEDBACK_EMAIL));
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{SUPPORT_FEEDBACK_EMAIL});
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "RTO Vehicle App Feedback (" + stars + " Stars)");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Feedback / Suggestions:\n" + feedback + "\n\n---\nApp Version: 4.0\nPackage: " + context.getPackageName() + "\nDevice: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL + "\nAndroid OS: " + android.os.Build.VERSION.RELEASE);
            emailIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(Intent.createChooser(emailIntent, "Send Feedback"));
        } catch (Exception e) {
            Toast.makeText(context, "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
        }
    }
}
