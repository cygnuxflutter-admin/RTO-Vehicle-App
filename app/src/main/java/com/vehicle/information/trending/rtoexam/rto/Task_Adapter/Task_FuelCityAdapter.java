package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_StateListModel;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FuelRateHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LoaderLanguageHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Task_FuelCityAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_ITEM = 0;
    private static final int VIEW_TYPE_AD = 1;
    private static final int VIEW_TYPE_LOADER = 2;

    private static final long AD_LOAD_TIMEOUT_MS = 3000L; // 3-second maximum wait buffer
    private static final long AD_POST_LOAD_SPIN_MS = 2000L; // 2-second loader spin after ad loads

    private final Activity activity;
    private ArrayList<Task_StateListModel> list;
    private final OnItemClickListener listener;
    private OnCityActionListener actionListener;
    private final int interval;
    private final boolean isAdEnabled;

    // Smart Gated Loading: Paging sync with Native Ad rendering
    private int unlockedItemsCount;
    private final Set<Integer> unlockedAdPositions = new HashSet<>();
    private final Set<Integer> pendingLoaderPositions = new HashSet<>();
    private final Set<String> pinnedCityNamesLower = new HashSet<>();
    private final Set<String> fetchingCityNamesLower = new HashSet<>();
    private final Map<Integer, Runnable> pendingTimeouts = new HashMap<>();
    private final Map<Integer, Runnable> pendingPostLoads = new HashMap<>();
    private final Handler timeoutHandler = new Handler(Looper.getMainLooper());

    public interface OnItemClickListener {
        void onItemClick(Task_StateListModel item);
    }

    public interface OnCityActionListener {
        void onCityAction(Task_StateListModel item, boolean currentlyPinned);
    }

    public Task_FuelCityAdapter(Activity activity, ArrayList<Task_StateListModel> arrayList, OnItemClickListener listener) {
        this.activity = activity;
        this.list = arrayList != null ? arrayList : new ArrayList<>();
        this.listener = listener;
        refreshPinnedCities(false);

        if (activity != null) {
            Task_PreferenceClass pref = new Task_PreferenceClass(activity);
            int baseInterval = pref.getAdsStatus("NativeAdIntervalCount");
            this.interval = (baseInterval > 0) ? baseInterval : 4;
            this.isAdEnabled = pref.getInt("NativeAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(activity);
        } else {
            this.interval = 5;
            this.isAdEnabled = false;
        }

        int total = this.list.size();
        boolean loaderEnabled = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(activity);
        if (!isAdEnabled || interval <= 0 || total <= interval || !loaderEnabled) {
            this.unlockedItemsCount = total;
        } else {
            this.unlockedItemsCount = Math.min(interval + 1, total);
        }
    }

    public void setOnCityActionListener(OnCityActionListener actionListener) {
        this.actionListener = actionListener;
    }

    /**
     * Reloads the pinned city set from preferences and optionally refreshes bound rows.
     */
    public void refreshPinnedCities() {
        refreshPinnedCities(true);
    }

    private void refreshPinnedCities(boolean notify) {
        pinnedCityNamesLower.clear();
        if (activity != null) {
            List<Task_FuelRateHelper.CityEntry> entries = Task_FuelRateHelper.getPinnedCities(activity);
            for (Task_FuelRateHelper.CityEntry entry : entries) {
                if (entry != null && entry.name != null) {
                    pinnedCityNamesLower.add(entry.name.trim().toLowerCase(Locale.US));
                }
            }
        }
        if (notify) {
            notifyDataSetChanged();
        }
    }

    /**
     * Marks cities currently fetching live fuel rates so rows reflect sync state.
     */
    public void setFetchingCities(Set<String> fetchingLower) {
        fetchingCityNamesLower.clear();
        if (fetchingLower != null) {
            fetchingCityNamesLower.addAll(fetchingLower);
        }
        notifyDataSetChanged();
    }

    public void setFilteredList(ArrayList<Task_StateListModel> arrayList) {
        setFilteredList(arrayList, false);
    }

    public void setFilteredList(ArrayList<Task_StateListModel> arrayList, boolean isSearching) {
        this.list = arrayList != null ? arrayList : new ArrayList<>();
        this.unlockedAdPositions.clear();
        this.pendingTimeouts.clear();
        this.pendingPostLoads.clear();

        int total = this.list.size();
        if (isSearching || !isAdEnabled || interval <= 0 || total <= interval) {
            this.unlockedItemsCount = total;
        } else {
            this.unlockedItemsCount = Math.min(interval + 1, total);
        }
        notifyDataSetChanged();
    }

    private int getCurrentLockedAdPosition() {
        if (list == null || list.isEmpty() || interval <= 0) return -1;
        int currentItems = Math.min(unlockedItemsCount, list.size());
        int total = currentItems + (currentItems / interval);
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

        long spinMs = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getNativeAdLoaderDurationMs(activity);
        timeoutHandler.postDelayed(() -> {
            pendingLoaderPositions.remove(adPos);
            unlockNextBatch(adPos);
        }, Math.max(50, spinMs));
    }

    private synchronized void unlockNextBatch(int adPos) {
        if (unlockedAdPositions.contains(adPos)) return;
        unlockedAdPositions.add(adPos);
        pendingLoaderPositions.remove(adPos);

        int total = this.list.size();
        if (unlockedItemsCount < total) {
            unlockedItemsCount = Math.min(unlockedItemsCount + interval, total);
            if (activity != null && !activity.isFinishing()) {
                activity.runOnUiThread(this::notifyDataSetChanged);
            }
        }
    }

    private boolean isLoaderPosition(int position) {
        if (!com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(activity)) {
            return false;
        }
        if (list == null || list.isEmpty()) return false;
        if (unlockedItemsCount >= list.size()) return false;
        return position == getItemCount() - 1;
    }

    private boolean isAdPosition(int position) {
        if (!isAdEnabled || interval <= 0 || list == null || list.isEmpty()) return false;
        return (position + 1) % (interval + 1) == 0;
    }

    private int getRealPosition(int position) {
        if (!isAdEnabled || interval <= 0 || list == null || list.isEmpty()) return position;
        return position - (position / (interval + 1));
    }

    @Override
    public int getItemViewType(int position) {
        if (isLoaderPosition(position)) {
            return VIEW_TYPE_LOADER;
        }
        return isAdPosition(position) ? VIEW_TYPE_AD : VIEW_TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        if (viewType == VIEW_TYPE_LOADER) {
            View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.task_item_footer_loader, viewGroup, false);
            return new LoaderViewHolder(view);
        }
        if (viewType == VIEW_TYPE_AD) {
            View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.task_item_native_ad_row, viewGroup, false);
            return new AdViewHolder(view);
        }
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.task_lay_fuel, viewGroup, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (viewHolder.getItemViewType() == VIEW_TYPE_LOADER) {
            LoaderViewHolder loaderHolder = (LoaderViewHolder) viewHolder;
            if (loaderHolder.tvLoadingText != null) {
                loaderHolder.tvLoadingText.setText(Task_LoaderLanguageHelper.getLocationsLoadingText(activity, "english"));
            }
            int lockedAdPos = getCurrentLockedAdPosition();
            if (lockedAdPos != -1) {
                triggerLoaderCountdown(lockedAdPos);
            }
            return;
        }
        if (viewHolder.getItemViewType() == VIEW_TYPE_AD) {
            AdViewHolder adHolder = (AdViewHolder) viewHolder;
            if (adHolder.layoutNextLoader != null) adHolder.layoutNextLoader.setVisibility(View.GONE);
            final int adPosition = position;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                Task_NativeAdUtil.loadNativeAdForPosition(adHolder.nativeAdContainer, activity, adPosition, Task_NativeAdUtil.LayoutType.MEDIUM, null);
            }
        } else {
            ItemViewHolder itemHolder = (ItemViewHolder) viewHolder;
            int realPos = getRealPosition(position);
            if (realPos >= 0 && realPos < this.list.size()) {
                final Task_StateListModel item = this.list.get(realPos);
                itemHolder.txt.setText(item.getStateName());

                String subtitle = item.getSubtitle();
                if (subtitle != null && !subtitle.trim().isEmpty()) {
                    itemHolder.tvSubtitle.setText(subtitle);
                    itemHolder.tvSubtitle.setVisibility(View.VISIBLE);
                } else {
                    itemHolder.tvSubtitle.setVisibility(View.GONE);
                }

                itemHolder.layout.setBackgroundResource(R.drawable.bg_city_item);
                if (activity != null) {
                    itemHolder.ivIcon.setColorFilter(ContextCompat.getColor(activity, R.color.theme_primary));
                }

                if (item.isState() || itemHolder.tvCityAction == null) {
                    itemHolder.ivArrow.setVisibility(View.VISIBLE);
                    if (itemHolder.tvCityAction != null) {
                        itemHolder.tvCityAction.setVisibility(View.GONE);
                    }
                } else {
                    itemHolder.ivArrow.setVisibility(View.GONE);
                    bindCityActionButton(itemHolder.tvCityAction, item);
                }

                itemHolder.layout.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onItemClick(item);
                    }
                });
            }
        }
    }

    private void bindCityActionButton(TextView actionBtn, Task_StateListModel item) {
        actionBtn.setVisibility(View.VISIBLE);
        String cityKey = item.getStateName() != null ? item.getStateName().trim().toLowerCase(Locale.US) : "";
        boolean isFetching = !cityKey.isEmpty() && fetchingCityNamesLower.contains(cityKey);
        boolean isPinned = !cityKey.isEmpty() && pinnedCityNamesLower.contains(cityKey);
        boolean isLastPinned = isPinned && pinnedCityNamesLower.size() <= 1;

        float density = activity != null ? activity.getResources().getDisplayMetrics().density : 2f;
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(16 * density);

        if (isFetching) {
            actionBtn.setText("Loading...");
            actionBtn.setTextColor(Color.parseColor("#1E40AF"));
            pill.setColor(Color.parseColor("#DBEAFE"));
            pill.setStroke((int) density, Color.parseColor("#93C5FD"));
        } else if (isLastPinned) {
            actionBtn.setText("Saved");
            actionBtn.setTextColor(Color.parseColor("#64748B"));
            pill.setColor(Color.parseColor("#F1F5F9"));
            pill.setStroke((int) density, Color.parseColor("#CBD5E1"));
        } else if (isPinned) {
            actionBtn.setText("Remove");
            actionBtn.setTextColor(Color.parseColor("#E11D48"));
            pill.setColor(Color.parseColor("#FFF1F2"));
            pill.setStroke((int) density, Color.parseColor("#FECDD3"));
        } else {
            actionBtn.setText("+ Add");
            actionBtn.setTextColor(Color.parseColor("#1E40AF"));
            pill.setColor(Color.parseColor("#EFF6FF"));
            pill.setStroke((int) density, Color.parseColor("#BFDBFE"));
        }
        actionBtn.setBackground(pill);
        actionBtn.setOnClickListener(v -> {
            if (isFetching) {
                return;
            }
            if (actionListener != null) {
                actionListener.onCityAction(item, isPinned);
            }
        });
    }

    @Override
    public int getItemCount() {
        if (this.list == null || this.list.isEmpty()) return 0;
        if (!isAdEnabled || interval <= 0) return this.list.size();

        int currentItems = Math.min(unlockedItemsCount, this.list.size());
        int totalAds = currentItems / interval;
        int total = currentItems + totalAds;

        boolean loaderEnabled = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(activity);
        if (loaderEnabled) {
            for (int pos = interval; pos < total; pos += (interval + 1)) {
                if (!unlockedAdPositions.contains(pos)) {
                    int clamped = Math.min(pos + 2, total);
                    if (currentItems < list.size()) {
                        return clamped + 1;
                    }
                    return clamped;
                }
            }
        }
        return total;
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        View layout;
        TextView txt;
        TextView tvSubtitle;
        TextView tvCityAction;
        ImageView ivIcon;
        ImageView ivArrow;

        public ItemViewHolder(View view) {
            super(view);
            this.txt = view.findViewById(R.id.textView4);
            this.tvSubtitle = view.findViewById(R.id.tv_subtitle);
            this.tvCityAction = view.findViewById(R.id.tv_city_action);
            this.layout = view.findViewById(R.id.lay);
            this.ivIcon = view.findViewById(R.id.iv_icon);
            this.ivArrow = view.findViewById(R.id.iv_arrow);
        }
    }

    public static class LoaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvLoadingText;

        public LoaderViewHolder(View view) {
            super(view);
            this.tvLoadingText = view.findViewById(R.id.tv_footer_loading_text);
        }
    }

    public static class AdViewHolder extends RecyclerView.ViewHolder {
        RelativeLayout nativeAdContainer;
        LinearLayout layoutNextLoader;
        TextView tvLoadingText;

        public AdViewHolder(View view) {
            super(view);
            this.nativeAdContainer = view.findViewById(R.id.native_ad_container);
            this.layoutNextLoader = view.findViewById(R.id.layout_next_loader);
            this.tvLoadingText = view.findViewById(R.id.tv_loading_text);
        }
    }
}
