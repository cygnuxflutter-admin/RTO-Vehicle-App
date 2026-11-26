package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;

import android.app.Activity;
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
import androidx.recyclerview.widget.RecyclerView;
import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LoaderLanguageHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Task_SymbolAdpter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_ITEM = 0;
    private static final int VIEW_TYPE_AD = 1;
    private static final int VIEW_TYPE_LOADER = 2;
    private static final long AD_LOAD_TIMEOUT_MS = 3000L;
    private static final long AD_POST_LOAD_SPIN_MS = 2000L;

    private final Activity activity;
    private final int[] img_ary;
    private final String[] txt_ary;
    private final String language;
    private final int interval;
    private final boolean isAdEnabled;

    // Smart Gated Loading: Paging sync with Native Ad rendering
    private int unlockedItemsCount;
    private final Set<Integer> unlockedAdPositions = new HashSet<>();
    private final Set<Integer> pendingLoaderPositions = new HashSet<>();
    private final Map<Integer, Runnable> pendingTimeouts = new HashMap<>();
    private final Map<Integer, Runnable> pendingPostLoads = new HashMap<>();
    private final Handler timeoutHandler = new Handler(Looper.getMainLooper());

    public Task_SymbolAdpter(Activity activity, String[] strArr, int[] iArr) {
        this(activity, strArr, iArr, null);
    }

    public Task_SymbolAdpter(Activity activity, String[] strArr, int[] iArr, String language) {
        this.activity = activity;
        this.txt_ary = strArr != null ? strArr : new String[0];
        this.img_ary = iArr != null ? iArr : new int[0];
        this.language = language;

        if (activity != null) {
            Task_PreferenceClass pref = new Task_PreferenceClass(activity);
            int baseInterval = pref.getAdsStatus("NativeAdIntervalCount");
            this.interval = (baseInterval > 0) ? baseInterval : 4;
            this.isAdEnabled = pref.getInt("NativeAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(activity);
        } else {
            this.interval = 5;
            this.isAdEnabled = false;
        }

        int total = this.txt_ary.length;
        boolean loaderEnabled = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(activity);
        if (!isAdEnabled || interval <= 0 || total <= interval || !loaderEnabled) {
            this.unlockedItemsCount = total;
        } else {
            this.unlockedItemsCount = Math.min(interval + 1, total);
        }
    }

    public Task_SymbolAdpter(String[] strArr, int[] iArr) {
        this(null, strArr, iArr);
    }

    private boolean isLoaderPosition(int position) {
        if (!com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(activity)) {
            return false;
        }
        if (txt_ary == null || txt_ary.length == 0) return false;
        if (unlockedItemsCount >= txt_ary.length) return false;
        return position == getItemCount() - 1;
    }

    private boolean isAdPosition(int position) {
        if (!isAdEnabled || interval <= 0) return false;
        return (position + 1) % (interval + 1) == 0;
    }

    private int getRealPosition(int position) {
        if (!isAdEnabled || interval <= 0) return position;
        return position - (position / (interval + 1));
    }

    private int getCurrentLockedAdPosition() {
        if (txt_ary == null || txt_ary.length == 0 || interval <= 0) return -1;
        int currentItems = Math.min(unlockedItemsCount, txt_ary.length);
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

        int total = this.txt_ary.length;
        if (unlockedItemsCount < total) {
            unlockedItemsCount = Math.min(unlockedItemsCount + interval, total);
            if (activity != null && !activity.isFinishing()) {
                activity.runOnUiThread(this::notifyDataSetChanged);
            }
        }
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
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.task_item_symbolic_detail, viewGroup, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder.getItemViewType() == VIEW_TYPE_LOADER) {
            LoaderViewHolder loaderHolder = (LoaderViewHolder) holder;
            if (loaderHolder.tvLoadingText != null) {
                loaderHolder.tvLoadingText.setText(Task_LoaderLanguageHelper.getSignsLoadingText(activity, this.language));
            }
            int lockedAdPos = getCurrentLockedAdPosition();
            if (lockedAdPos != -1) {
                triggerLoaderCountdown(lockedAdPos);
            }
            return;
        }
        if (holder.getItemViewType() == VIEW_TYPE_AD) {
            AdViewHolder adHolder = (AdViewHolder) holder;
            if (adHolder.layoutNextLoader != null) adHolder.layoutNextLoader.setVisibility(View.GONE);
            final int adPosition = position;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                Task_NativeAdUtil.loadNativeAdForPosition(adHolder.nativeAdContainer, activity, adPosition, Task_NativeAdUtil.LayoutType.MEDIUM, null);
            }
                } else {
            ItemViewHolder itemHolder = (ItemViewHolder) holder;
            int realPos = getRealPosition(position);
            if (realPos >= 0 && realPos < this.img_ary.length && realPos < this.txt_ary.length) {
                itemHolder.iv_imgg.setImageResource(this.img_ary[realPos]);
                itemHolder.tv_txtt.setText(this.txt_ary[realPos]);
            }
        }
    }

    @Override
    public int getItemCount() {
        if (this.txt_ary.length == 0) return 0;
        if (!isAdEnabled || interval <= 0) return this.txt_ary.length;

        int currentItems = Math.min(unlockedItemsCount, this.txt_ary.length);
        int adsCount = currentItems / interval;
        int total = currentItems + adsCount;

        boolean loaderEnabled = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(activity);
        if (loaderEnabled) {
            for (int pos = interval; pos < total; pos += (interval + 1)) {
                if (!unlockedAdPositions.contains(pos)) {
                    int clamped = Math.min(pos + 2, total);
                    if (currentItems < txt_ary.length) {
                        return clamped + 1;
                    }
                    return clamped;
                }
            }
        }
        return total;
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        public ImageView iv_imgg;
        public TextView tv_txtt;

        public ItemViewHolder(View view) {
            super(view);
            this.iv_imgg = view.findViewById(R.id.iv_imgg);
            this.tv_txtt = view.findViewById(R.id.tv_txtt);
        }
    }

    public static class LoaderViewHolder extends RecyclerView.ViewHolder {
        public TextView tvLoadingText;

        public LoaderViewHolder(View view) {
            super(view);
            this.tvLoadingText = view.findViewById(R.id.tv_footer_loading_text);
        }
    }

    public static class AdViewHolder extends RecyclerView.ViewHolder {
        public RelativeLayout nativeAdContainer;
        public LinearLayout layoutNextLoader;
        public TextView tvLoadingText;

        public AdViewHolder(View view) {
            super(view);
            this.nativeAdContainer = view.findViewById(R.id.native_ad_container);
            this.layoutNextLoader = view.findViewById(R.id.layout_next_loader);
            this.tvLoadingText = view.findViewById(R.id.tv_loading_text);
        }
    }
}
