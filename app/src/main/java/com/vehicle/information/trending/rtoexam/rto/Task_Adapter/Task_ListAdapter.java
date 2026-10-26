package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_CitiesModel;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import java.util.ArrayList;
import java.util.List;

public class Task_ListAdapter extends BaseAdapter {
    public static final int VIEW_TYPE_ITEM = 0;
    public static final int VIEW_TYPE_AD = 1;

    private final List<Task_CitiesModel> originalList;
    private final List<Task_CitiesModel> filteredList;
    private final Context context;
    private final String stateName;
    private final int interval;
    private final boolean isAdEnabled;
    private final Task_PreferenceClass pref;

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
            this.interval = prefInterval > 0 ? prefInterval : 7;
            this.isAdEnabled = pref.getInt("NativeAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(context);
        } else {
            this.pref = null;
            this.interval = 7;
            this.isAdEnabled = false;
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

    public void filter(String query) {
        this.filteredList.clear();
        if (query == null || query.trim().isEmpty()) {
            this.filteredList.addAll(this.originalList);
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
        }
        notifyDataSetChanged();
    }

    @Override
    public int getViewTypeCount() {
        return 2;
    }

    @Override
    public int getItemViewType(int position) {
        return isAdPosition(position) ? VIEW_TYPE_AD : VIEW_TYPE_ITEM;
    }

    @Override
    public boolean areAllItemsEnabled() {
        return false;
    }

    @Override
    public boolean isEnabled(int position) {
        // Disables list item clicking and touch highlight on native ad rows (AdMob policy compliant)
        return getItemViewType(position) != VIEW_TYPE_AD;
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
        int totalAds = size / interval;
        return size + totalAds;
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

        if (viewType == VIEW_TYPE_AD) {
            if (view == null || view.findViewById(R.id.native_ad_container) == null) {
                view = LayoutInflater.from(context).inflate(R.layout.task_item_list_native_ad, viewGroup, false);
            }
            RelativeLayout nativeAdContainer = view.findViewById(R.id.native_ad_container);
            if (nativeAdContainer != null && context instanceof Activity) {
                Activity activity = (Activity) context;
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    Task_NativeAdUtil.loadNativeAdForPosition(nativeAdContainer, activity, i, Task_NativeAdUtil.LayoutType.MEDIUM);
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
