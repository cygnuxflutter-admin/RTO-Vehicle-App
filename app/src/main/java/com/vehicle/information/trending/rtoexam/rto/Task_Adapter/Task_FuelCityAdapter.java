package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_StateListModel;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;

import java.util.ArrayList;

public class Task_FuelCityAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_ITEM = 0;
    private static final int VIEW_TYPE_AD = 1;

    private final Activity activity;
    private ArrayList<Task_StateListModel> list;
    private final OnItemClickListener listener;
    private final int interval;
    private final boolean isAdEnabled;

    public interface OnItemClickListener {
        void onItemClick(Task_StateListModel item);
    }

    public Task_FuelCityAdapter(Activity activity, ArrayList<Task_StateListModel> arrayList, OnItemClickListener listener) {
        this.activity = activity;
        this.list = arrayList != null ? arrayList : new ArrayList<>();
        this.listener = listener;

        if (activity != null) {
            Task_PreferenceClass pref = new Task_PreferenceClass(activity);
            int prefInterval = pref.getAdsStatus("NativeAdIntervalCount");
            this.interval = prefInterval > 0 ? prefInterval : 5;
            this.isAdEnabled = pref.getInt("NativeAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(activity);
        } else {
            this.interval = 5;
            this.isAdEnabled = false;
        }
    }

    public void setFilteredList(ArrayList<Task_StateListModel> arrayList) {
        this.list = arrayList != null ? arrayList : new ArrayList<>();
        notifyDataSetChanged();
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
        return isAdPosition(position) ? VIEW_TYPE_AD : VIEW_TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int viewType) {
        if (viewType == VIEW_TYPE_AD) {
            View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.task_item_native_ad_row, viewGroup, false);
            return new AdViewHolder(view);
        }
        View view = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.task_lay_fuel, viewGroup, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        if (viewHolder.getItemViewType() == VIEW_TYPE_AD) {
            AdViewHolder adHolder = (AdViewHolder) viewHolder;
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                Task_NativeAdUtil.loadNativeAdForPosition(adHolder.nativeAdContainer, activity, position, Task_NativeAdUtil.LayoutType.MEDIUM);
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
                itemHolder.ivArrow.setVisibility(View.VISIBLE);

                itemHolder.layout.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onItemClick(item);
                    }
                });
            }
        }
    }

    @Override
    public int getItemCount() {
        if (this.list == null || this.list.isEmpty()) return 0;
        if (!isAdEnabled || interval <= 0) return this.list.size();
        int totalAds = this.list.size() / interval;
        return this.list.size() + totalAds;
    }

    public static class ItemViewHolder extends RecyclerView.ViewHolder {
        View layout;
        TextView txt;
        TextView tvSubtitle;
        ImageView ivIcon;
        ImageView ivArrow;

        public ItemViewHolder(View view) {
            super(view);
            this.txt = view.findViewById(R.id.textView4);
            this.tvSubtitle = view.findViewById(R.id.tv_subtitle);
            this.layout = view.findViewById(R.id.lay);
            this.ivIcon = view.findViewById(R.id.iv_icon);
            this.ivArrow = view.findViewById(R.id.iv_arrow);
        }
    }

    public static class AdViewHolder extends RecyclerView.ViewHolder {
        RelativeLayout nativeAdContainer;

        public AdViewHolder(View view) {
            super(view);
            this.nativeAdContainer = view.findViewById(R.id.native_ad_container);
        }
    }
}
