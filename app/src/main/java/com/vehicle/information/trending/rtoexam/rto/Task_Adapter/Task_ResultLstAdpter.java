package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_adManager.Task_NativeAdUtil;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_NetworkUtils;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_PreferenceClass;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_SymbolImageProvider;

import java.util.ArrayList;
import java.util.HashMap;

public class Task_ResultLstAdpter extends BaseAdapter {
    private static final int VIEW_TYPE_ITEM = 0;
    private static final int VIEW_TYPE_AD = 1;

    public static String KEY_CANS = "canswer";
    public static String KEY_Photo = "Pphoto";
    public static String KEY_QUES = "questions";
    public static String KEY_YANS = "yanswer";
    public static String key_image = "key_image";

    private final Context context;
    private final ArrayList<Integer> Image;
    private int[] images;
    private final LayoutInflater inflater;
    private final ArrayList<Integer> number;
    private final ArrayList<HashMap<String, Object>> originalValues;
    private final ArrayList<HashMap<String, Integer>> originalValues1;
    private final String str_language;
    private final int interval;
    private final boolean isAdEnabled;

    public static class ViewHolder {
        public ImageView ivImage;
        public TextView tvCans;
        public TextView tvQS;
        public TextView tvYouans;
    }

    public Task_ResultLstAdpter(Context context, int resource, ArrayList<HashMap<String, Object>> arrayList, ArrayList<HashMap<String, Integer>> arrayList2, ArrayList<Integer> arrayList3, ArrayList<Integer> arrayList4, String str) {
        this.context = context;
        this.originalValues = arrayList != null ? arrayList : new ArrayList<>();
        this.originalValues1 = arrayList2 != null ? arrayList2 : new ArrayList<>();
        this.Image = arrayList3 != null ? arrayList3 : new ArrayList<>();
        this.number = arrayList4 != null ? arrayList4 : new ArrayList<>();
        this.str_language = str != null ? str : "english";
        this.inflater = LayoutInflater.from(context);

        if (context != null) {
            Task_PreferenceClass pref = new Task_PreferenceClass(context);
            int prefInterval = pref.getAdsStatus("NativeAdIntervalCount");
            this.interval = prefInterval > 0 ? prefInterval : 10;
            this.isAdEnabled = pref.getInt("NativeAdShow", 1) == 1 && Task_NetworkUtils.isNetworkAvailable(context);
        } else {
            this.interval = 10;
            this.isAdEnabled = false;
        }

        this.images = Task_SymbolImageProvider.getImagesForLanguage(this.str_language);
    }

    private boolean isAdPosition(int position) {
        if (!isAdEnabled || interval <= 0) return false;
        return (position + 1) % (interval + 1) == 0;
    }

    private int getRealPosition(int position) {
        if (!isAdEnabled || interval <= 0) return position;
        return position - (position / (interval + 1));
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
    public int getCount() {
        if (this.originalValues.isEmpty()) return 0;
        if (!isAdEnabled || interval <= 0) return this.originalValues.size();
        int totalAds = this.originalValues.size() / interval;
        return this.originalValues.size() + totalAds;
    }

    @Override
    public Object getItem(int i) {
        return i;
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        int viewType = getItemViewType(i);

        if (viewType == VIEW_TYPE_AD) {
            if (view == null) {
                view = this.inflater.inflate(R.layout.task_item_native_ad_row, viewGroup, false);
            }
            RelativeLayout nativeAdContainer = view.findViewById(R.id.native_ad_container);
            if (nativeAdContainer != null && context instanceof Activity) {
                Task_NativeAdUtil.loadNativeAdForPosition(nativeAdContainer, (Activity) context, i, Task_NativeAdUtil.LayoutType.MEDIUM);
            }
            return view;
        }

        ViewHolder viewHolder;
        if (view == null) {
            view = this.inflater.inflate(R.layout.task_view_ans_custom, viewGroup, false);
            viewHolder = new ViewHolder();
            viewHolder.tvQS = view.findViewById(R.id.tvQuestion2);
            viewHolder.tvYouans = view.findViewById(R.id.yourAnswer);
            viewHolder.tvCans = view.findViewById(R.id.RightAnwer);
            viewHolder.ivImage = view.findViewById(R.id.ivImage);
            view.setTag(viewHolder);
        } else {
            Object tag = view.getTag();
            if (tag instanceof ViewHolder) {
                viewHolder = (ViewHolder) tag;
            } else {
                view = this.inflater.inflate(R.layout.task_view_ans_custom, viewGroup, false);
                viewHolder = new ViewHolder();
                viewHolder.tvQS = view.findViewById(R.id.tvQuestion2);
                viewHolder.tvYouans = view.findViewById(R.id.yourAnswer);
                viewHolder.tvCans = view.findViewById(R.id.RightAnwer);
                viewHolder.ivImage = view.findViewById(R.id.ivImage);
                view.setTag(viewHolder);
            }
        }

        int realPos = getRealPosition(i);
        if (realPos < 0 || realPos >= this.originalValues.size()) {
            return view;
        }

        HashMap<String, Object> map = this.originalValues.get(realPos);
        int num = (this.number != null && realPos < this.number.size()) ? this.number.get(realPos) : (realPos + 1);

        String ques = map.containsKey(KEY_QUES) && map.get(KEY_QUES) != null ? map.get(KEY_QUES).toString() : "";
        String cans = map.containsKey(KEY_CANS) && map.get(KEY_CANS) != null ? map.get(KEY_CANS).toString() : "";
        String yans = map.containsKey(KEY_YANS) && map.get(KEY_YANS) != null ? map.get(KEY_YANS).toString() : "";
        String photoVal = map.containsKey(KEY_Photo) && map.get(KEY_Photo) != null ? map.get(KEY_Photo).toString() : "";

        if (this.str_language.equalsIgnoreCase("gujarati")) {
            viewHolder.tvQS.setText("પ્રશ્ન " + num + ". " + ques);
            viewHolder.tvCans.setText("સાચો જવાબ: " + cans);
            viewHolder.tvYouans.setText("તમારો જવાબ: " + yans);
        } else if (this.str_language.equalsIgnoreCase("hindi")) {
            viewHolder.tvQS.setText("प्रश्न " + num + ". " + ques);
            viewHolder.tvCans.setText("सही जवाब: " + cans);
            viewHolder.tvYouans.setText("आपका जवाब: " + yans);
        } else if (this.str_language.equalsIgnoreCase("marathi")) {
            viewHolder.tvQS.setText("प्रश्न " + num + ". " + ques);
            viewHolder.tvCans.setText("बरोबर उत्तर: " + cans);
            viewHolder.tvYouans.setText("तुमचे उत्तर: " + yans);
        } else if (this.str_language.equalsIgnoreCase("kannada")) {
            viewHolder.tvQS.setText("ಪ್ರಶ್ನೆ " + num + ". " + ques);
            viewHolder.tvCans.setText("ಸರಿಯಾದ ಉತ್ತರ: " + cans);
            viewHolder.tvYouans.setText("ನಿಮ್ಮ ಉತ್ತರ: " + yans);
        } else if (this.str_language.equalsIgnoreCase("telugu")) {
            viewHolder.tvQS.setText("ప్రశ్న " + num + ". " + ques);
            viewHolder.tvCans.setText("సరైన సమాధానం: " + cans);
            viewHolder.tvYouans.setText("మీ సమాధానం: " + yans);
        } else if (this.str_language.equalsIgnoreCase("tamil")) {
            viewHolder.tvQS.setText("கேள்வி " + num + ". " + ques);
            viewHolder.tvCans.setText("சரியான பதில்: " + cans);
            viewHolder.tvYouans.setText("உங்கள் பதில்: " + yans);
        } else {
            viewHolder.tvQS.setText("Que " + num + ". " + ques);
            viewHolder.tvCans.setText("Correct Ans: " + cans);
            viewHolder.tvYouans.setText("Your Ans: " + yans);
        }

        if (cans != null && yans != null && cans.trim().equalsIgnoreCase(yans.trim())) {
            viewHolder.tvYouans.setTextColor(Color.parseColor("#16A34A"));
        } else {
            viewHolder.tvYouans.setTextColor(Color.parseColor("#DC2626"));
        }

        if ("photo".equals(photoVal)) {
            try {
                int resId = 0;
                if (this.Image != null && realPos < this.Image.size()) {
                    int imgIdx = this.Image.get(realPos);
                    if (this.images != null && imgIdx >= 0 && imgIdx < this.images.length) {
                        resId = this.images[imgIdx];
                    }
                }
                if (resId > 1000) {
                    viewHolder.ivImage.setImageResource(resId);
                    viewHolder.ivImage.setVisibility(View.VISIBLE);
                } else {
                    viewHolder.ivImage.setVisibility(View.GONE);
                }
            } catch (Exception e) {
                viewHolder.ivImage.setVisibility(View.GONE);
            }
        } else {
            viewHolder.ivImage.setVisibility(View.GONE);
        }

        return view;
    }
}
