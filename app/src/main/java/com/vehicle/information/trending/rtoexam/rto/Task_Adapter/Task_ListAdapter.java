package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_CitiesModel;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_LoaderLanguageHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Task_ListAdapter extends BaseAdapter {
    public static final int VIEW_TYPE_ITEM = 0;
    public static final int VIEW_TYPE_AD = 1;
    public static final int VIEW_TYPE_LOADER = 2;

    private final List<Task_CitiesModel> originalList;
    private final List<Task_CitiesModel> filteredList;
    private final Context context;
    private final String stateName;
    private final int interval;
    private final boolean isAdEnabled;
    private final Task_PreferenceClass pref;

    // Smart Gated Loading: Paging sync with Native Ad rendering
    private int unlockedItemsCount;
    private final Set<Integer> unlockedAdPositions = new HashSet<>();
    private final Set<Integer> pendingLoaderPositions = new HashSet<>();
    private final Map<Integer, Runnable> pendingTimeouts = new HashMap<>();
    private final Map<Integer, Runnable> pendingPostLoads = new HashMap<>();
    private final Handler timeoutHandler = new Handler(Looper.getMainLooper());
    private static final long AD_LOAD_TIMEOUT_MS = 3000L;
    private static final long AD_POST_LOAD_SPIN_MS = 2000L;

    public Task_ListAdapter(Context context, ArrayList<Task_CitiesModel> arrayList, String stateName) {
        this.context = context;
        this.stateName = stateName;
        this.originalList = new ArrayList<>();
        this.filteredList = new ArrayList<>();
        if (arrayList != null) {
            this.originalList.addAll(arrayList);
            this.filteredList.addAll(arrayList);
        }

        if (context != null) {
            this.pref = new Task_PreferenceClass(context);
            int prefInterval = pref.getAdsStatus("NativeAdIntervalCount");
            this.interval = prefInterval > 0 ? prefInterval : 4;
            this.isAdEnabled = pref.getInt("NativeAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(context);
        } else {
            this.pref = null;
            this.interval = 7;
            this.isAdEnabled = false;
        }

        int total = this.filteredList.size();
        boolean loaderEnabled = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(context);
        if (!isAdEnabled || interval <= 0 || total <= interval || !loaderEnabled) {
            this.unlockedItemsCount = total;
        } else {
            this.unlockedItemsCount = Math.min(interval + 1, total);
        }
    }

    public boolean isAdPosition(int position) {
        if (!isAdEnabled || interval <= 0 || filteredList == null || filteredList.isEmpty()) {
            return false;
        }
        return (position + 1) % (interval + 1) == 0;
    }

    public int getRealPosition(int position) {
        if (!isAdEnabled || interval <= 0 || filteredList == null || filteredList.isEmpty()) {
            return position;
        }
        return position - (position / (interval + 1));
    }

    private int getCurrentLockedAdPosition() {
        if (filteredList == null || filteredList.isEmpty() || interval <= 0) return -1;
        int size = filteredList.size();
        if (filteredList.size() != originalList.size()) return -1;
        int currentItems = Math.min(unlockedItemsCount, size);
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

        long spinMs = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.getNativeAdLoaderDurationMs(context);
        timeoutHandler.postDelayed(() -> {
            pendingLoaderPositions.remove(adPos);
            unlockNextBatch(adPos);
        }, Math.max(50, spinMs));
    }

    private void unlockNextBatch(int adPos) {
        if (!unlockedAdPositions.contains(adPos)) {
            unlockedAdPositions.add(adPos);
            int total = this.filteredList.size();
            unlockedItemsCount = Math.min(unlockedItemsCount + interval, total);
            if (context instanceof Activity) {
                ((Activity) context).runOnUiThread(this::notifyDataSetChanged);
            }
        }
    }

    public void filter(String query) {
        this.filteredList.clear();
        if (query == null || query.trim().isEmpty()) {
            this.filteredList.addAll(this.originalList);
            this.unlockedItemsCount = Math.min(filteredList.size(), interval + 1);
            this.unlockedAdPositions.clear();
        } else {
            String lower = query.trim().toLowerCase();
            for (Task_CitiesModel item : this.originalList) {
                String field2 = item.getField2() != null ? item.getField2().toLowerCase() : "";
                String code = item.getCode() != null ? item.getCode().toLowerCase() : "";
                String district = item.getDistrict() != null ? item.getDistrict().toLowerCase() : "";
                if (field2.contains(lower) || code.contains(lower) || district.contains(lower)) {
                    this.filteredList.add(item);
                }
            }
            this.unlockedItemsCount = this.filteredList.size();
        }
        notifyDataSetChanged();
    }

    private boolean isLoaderPosition(int position) {
        if (!com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(context)) {
            return false;
        }
        if (filteredList == null || filteredList.isEmpty() || filteredList.size() != originalList.size()) return false;
        if (unlockedItemsCount >= filteredList.size()) return false;
        return position == getCount() - 1;
    }

    @Override
    public int getViewTypeCount() {
        return 3;
    }

    @Override
    public int getItemViewType(int position) {
        if (isLoaderPosition(position)) {
            return VIEW_TYPE_LOADER;
        }
        return isAdPosition(position) ? VIEW_TYPE_AD : VIEW_TYPE_ITEM;
    }

    @Override
    public boolean areAllItemsEnabled() {
        return false;
    }

    @Override
    public boolean isEnabled(int position) {
        return getItemViewType(position) == VIEW_TYPE_ITEM;
    }

    @Override
    public int getCount() {
        if (this.filteredList == null || this.filteredList.isEmpty()) {
            return 0;
        }
        int size = this.filteredList.size();
        if (!isAdEnabled || interval <= 0) {
            return size;
        }

        // If search query is active, show all results immediately
        if (filteredList.size() != originalList.size()) {
            int totalAds = size / interval;
            return size + totalAds;
        }

        int currentItems = Math.min(unlockedItemsCount, size);
        int totalAds = currentItems / interval;
        int total = currentItems + totalAds;

        boolean loaderEnabled = com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_RemoteConfigManager.isNativeAdLoaderEnabled(context);
        if (loaderEnabled) {
            for (int pos = interval; pos < total; pos += (interval + 1)) {
                if (!unlockedAdPositions.contains(pos)) {
                    int clamped = Math.min(pos + 2, total);
                    if (currentItems < size) {
                        return clamped + 1;
                    }
                    return clamped;
                }
            }
        }
        return total;
    }

    @Override
    public Task_CitiesModel getItem(int i) {
        if (getItemViewType(i) == VIEW_TYPE_AD) {
            return null;
        }
        int realPos = getRealPosition(i);
        if (realPos >= 0 && realPos < this.filteredList.size()) {
            return this.filteredList.get(realPos);
        }
        return null;
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    private static class ViewHolder {
        TextView tv_rto_code;
        TextView tv_district_name;
        TextView tv_state_name;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        int viewType = getItemViewType(i);

        if (viewType == VIEW_TYPE_LOADER) {
            if (view == null || view.findViewById(R.id.layout_footer_loader) == null) {
                view = LayoutInflater.from(context).inflate(R.layout.task_item_footer_loader, viewGroup, false);
            }
            TextView tvLoadingText = view.findViewById(R.id.tv_footer_loading_text);
            if (tvLoadingText != null) {
                tvLoadingText.setText(Task_LoaderLanguageHelper.getLocationsLoadingText(context, "english"));
            }
            int lockedAdPos = getCurrentLockedAdPosition();
            if (lockedAdPos != -1) {
                triggerLoaderCountdown(lockedAdPos);
            }
            return view;
        }

        if (viewType == VIEW_TYPE_AD) {
            if (view == null || view.findViewById(R.id.native_ad_container) == null) {
                view = LayoutInflater.from(context).inflate(R.layout.task_item_list_native_ad, viewGroup, false);
            }
            RelativeLayout nativeAdContainer = view.findViewById(R.id.native_ad_container);
            LinearLayout layoutNextLoader = view.findViewById(R.id.layout_next_loader);
            if (layoutNextLoader != null) layoutNextLoader.setVisibility(View.GONE);

            final int adPosition = i;
            if (nativeAdContainer != null && context instanceof Activity) {
                Activity activity = (Activity) context;
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    Task_NativeAdUtil.loadNativeAdForPosition(nativeAdContainer, activity, adPosition, Task_NativeAdUtil.LayoutType.MEDIUM, null);
                }
            }
            return view;
        }

        ViewHolder viewHolder;
        if (view == null || view.findViewById(R.id.tv_rto_code) == null) {
            view = LayoutInflater.from(context).inflate(R.layout.task_item_list_offices_city, viewGroup, false);
            viewHolder = new ViewHolder();
            viewHolder.tv_rto_code = view.findViewById(R.id.tv_rto_code);
            viewHolder.tv_district_name = view.findViewById(R.id.tv_district_name);
            viewHolder.tv_state_name = view.findViewById(R.id.tv_state_name);
            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
        }

        int realPos = getRealPosition(i);
        if (realPos >= 0 && realPos < this.filteredList.size()) {
            Task_CitiesModel item = this.filteredList.get(realPos);
            String code = item.getCode();
            String district = item.getDistrict();
            String state = item.getState();
            if (state == null || state.isEmpty()) {
                state = this.stateName;
            }

            viewHolder.tv_rto_code.setText(code != null && !code.isEmpty() ? code : "RTO");
            viewHolder.tv_district_name.setText(district != null && !district.isEmpty() ? district : (item.getField2() != null ? item.getField2() : ""));
            viewHolder.tv_state_name.setText(state != null ? state : "");
        }

        return view;
    }
}
