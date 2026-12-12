package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.vehicle.information.trending.rtoexam.rto.R;
import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_FuelModel;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FuelRateHelper;
import com.vehicle.information.trending.rtoexam.rto.Task_utils.Task_FuelSparklineView;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Thread-safe stock-market style adapter for displaying fuel prices with 7D sparklines,
 * percentage/rupee change badges, flash tick animations, and expandable 7D High/Low drawers.
 */
public class Task_FuelAdapter extends RecyclerView.Adapter<Task_FuelAdapter.ViewHolder> {

    public interface OnFuelRowClickListener {
        void onFuelRowSelected(Task_FuelModel model, boolean expanded);
    }

    private final Context context;
    private final ArrayList<Task_FuelModel> list = new ArrayList<>();
    private OnFuelRowClickListener rowClickListener;
    private int expandedPosition = -1;
    private int dataGeneration = 1;
    private int animatedGeneration = -1;

    public Task_FuelAdapter(Context context, ArrayList<Task_FuelModel> arrayList) {
        this.context = context;
        if (arrayList != null) {
            this.list.addAll(arrayList);
        }
    }

    public void setOnFuelRowClickListener(OnFuelRowClickListener listener) {
        this.rowClickListener = listener;
    }

    public synchronized void updateData(ArrayList<Task_FuelModel> newList) {
        this.list.clear();
        if (newList != null) {
            this.list.addAll(newList);
        }
        this.expandedPosition = -1;
        this.dataGeneration++;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        return new ViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.task_lay_fuel_price, viewGroup, false));
    }

    @SuppressLint("RestrictedApi")
    @Override
    public void onBindViewHolder(@NonNull ViewHolder viewHolder, int i) {
        if (this.list.isEmpty() || i < 0 || i >= this.list.size()) {
            return;
        }
        try {
            Task_FuelModel taskFuelModel = this.list.get(i);
            if (taskFuelModel == null) return;

            String fuelName = taskFuelModel.getFuelName() != null ? taskFuelModel.getFuelName() : "";
            viewHolder.fuelName.setText(fuelName);
            if (viewHolder.currently != null) {
                viewHolder.currently.setText(taskFuelModel.getCurrently() != null ? taskFuelModel.getCurrently() : "");
            }
            if (viewHolder.fuelUnit != null) {
                viewHolder.fuelUnit.setText(getFuelUnitLabel(fuelName));
            }
            bindFuelIcon(viewHolder, fuelName);

            if (viewHolder.divider != null) {
                viewHolder.divider.setVisibility(i == this.list.size() - 1 ? View.GONE : View.VISIBLE);
            }

            viewHolder.currentPrice.setText(Task_FuelRateHelper.formatPriceText(taskFuelModel.getCurrentPrice()));

            String marketScale = taskFuelModel.getMarketScale();
            if (marketScale == null || marketScale.isEmpty()) {
                marketScale = taskFuelModel.getScale() != null ? taskFuelModel.getScale().trim() : Task_FuelRateHelper.SCALE_SAME;
            }
            String pctText = taskFuelModel.getMarketPercentText();
            String changeText = taskFuelModel.getMarketChangeText();
            String contextLabel = taskFuelModel.getMarketContextLabel();
            String prevPrice = taskFuelModel.getPreviousPrice() != null ? taskFuelModel.getPreviousPrice().trim() : "";

            int sparkMode = Task_FuelSparklineView.TREND_FLAT;
            int accentColor = Color.parseColor("#64748B");
            int subColor = Color.parseColor("#64748B");
            int badgeBgRes = R.drawable.bg_fuel_diff_neutral;
            int flashColor = Color.parseColor("#1864748B");

            if (Task_FuelRateHelper.SCALE_UP.equals(marketScale) || prevPrice.startsWith("+")) {
                sparkMode = Task_FuelSparklineView.TREND_UP;
                accentColor = Color.parseColor("#DC2626");
                subColor = Color.parseColor("#B91C1C");
                badgeBgRes = R.drawable.bg_fuel_diff_up;
                flashColor = Color.parseColor("#24DC2626");
                viewHolder.previousPrice.setText("▲ " + (pctText != null ? pctText : (prevPrice.isEmpty() ? "+0.00%" : prevPrice)));
            } else if (Task_FuelRateHelper.SCALE_DOWN.equals(marketScale) || prevPrice.startsWith("-")) {
                sparkMode = Task_FuelSparklineView.TREND_DOWN;
                accentColor = Color.parseColor("#16A34A");
                subColor = Color.parseColor("#15803D");
                badgeBgRes = R.drawable.bg_fuel_diff_down;
                flashColor = Color.parseColor("#2416A34A");
                viewHolder.previousPrice.setText("▼ " + (pctText != null ? pctText : (prevPrice.isEmpty() ? "-0.00%" : prevPrice)));
            } else {
                viewHolder.previousPrice.setText(pctText != null ? pctText : (prevPrice.isEmpty() ? "0.00%" : prevPrice));
            }

            viewHolder.previousPrice.setTextColor(accentColor);
            viewHolder.previousPrice.setVisibility(View.VISIBLE);

            if (viewHolder.changeBadge != null) {
                viewHolder.changeBadge.setBackgroundResource(badgeBgRes);
            }
            if (viewHolder.changeSub != null) {
                String rupeePart = changeText != null ? changeText : (prevPrice.isEmpty() ? "₹0.00" : prevPrice);
                String ctxPart = (contextLabel != null && !contextLabel.isEmpty()) ? (" " + contextLabel) : "";
                viewHolder.changeSub.setText(rupeePart + ctxPart);
                viewHolder.changeSub.setTextColor(subColor);
            }

            boolean shouldAnimate = (viewHolder.lastAnimatedGen != this.dataGeneration);
            long staggerDelay = i * 65L;
            if (viewHolder.sparklineView != null) {
                viewHolder.sparklineView.setTrendData(taskFuelModel.getTrendPoints(), sparkMode, shouldAnimate, staggerDelay);
            }

            if (shouldAnimate) {
                viewHolder.lastAnimatedGen = this.dataGeneration;
                if (i == this.list.size() - 1) {
                    this.animatedGeneration = this.dataGeneration;
                }
                playLiveTickFlash(viewHolder, flashColor, accentColor, staggerDelay);
            }

            // Expandable 7D High / Low / National Avg Drawer
            final boolean isExpanded = (i == expandedPosition);
            if (viewHolder.marketDetails != null) {
                viewHolder.marketDetails.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
                if (isExpanded) {
                    if (viewHolder.detailLow != null) {
                        viewHolder.detailLow.setText(String.format(Locale.US, "₹ %.2f", taskFuelModel.getPeriodLow()));
                    }
                    if (viewHolder.detailAvg != null) {
                        viewHolder.detailAvg.setText(String.format(Locale.US, "₹ %.2f", taskFuelModel.getBaselineAvg()));
                    }
                    if (viewHolder.detailHigh != null) {
                        viewHolder.detailHigh.setText(String.format(Locale.US, "₹ %.2f", taskFuelModel.getPeriodHigh()));
                    }
                }
            }

            viewHolder.itemView.setOnClickListener(v -> {
                int pos = viewHolder.getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION || pos >= list.size()) return;
                int prevExpanded = expandedPosition;
                boolean nowExpanded = (prevExpanded != pos);
                expandedPosition = nowExpanded ? pos : -1;
                if (prevExpanded >= 0 && prevExpanded < list.size()) {
                    notifyItemChanged(prevExpanded);
                }
                if (nowExpanded) {
                    notifyItemChanged(pos);
                }
                if (rowClickListener != null) {
                    rowClickListener.onFuelRowSelected(list.get(pos), nowExpanded);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void playLiveTickFlash(ViewHolder holder, int flashColor, int accentColor, long delayMs) {
        if (holder.rowFlashAnimator != null) {
            holder.rowFlashAnimator.cancel();
        }
        if (holder.rowMain != null) {
            ValueAnimator flash = ValueAnimator.ofObject(new ArgbEvaluator(), flashColor, Color.TRANSPARENT);
            flash.setDuration(750);
            flash.setStartDelay(delayMs);
            flash.addUpdateListener(anim -> holder.rowMain.setBackgroundColor((int) anim.getAnimatedValue()));
            flash.start();
            holder.rowFlashAnimator = flash;
        }

        if (holder.changeBadge != null) {
            holder.changeBadge.setScaleX(0.90f);
            holder.changeBadge.setScaleY(0.90f);
            holder.changeBadge.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setStartDelay(delayMs)
                    .setDuration(320)
                    .setInterpolator(new OvershootInterpolator(1.6f))
                    .start();
        }

        if (holder.currentPrice != null) {
            int normalTextColor = Color.parseColor("#0F172A");
            ValueAnimator priceColorAnim = ValueAnimator.ofObject(new ArgbEvaluator(), accentColor, normalTextColor);
            priceColorAnim.setDuration(750);
            priceColorAnim.setStartDelay(delayMs);
            priceColorAnim.addUpdateListener(anim -> holder.currentPrice.setTextColor((int) anim.getAnimatedValue()));
            priceColorAnim.start();
        }
    }

    private static String getFuelUnitLabel(String fuelName) {
        String lower = fuelName != null ? fuelName.trim().toLowerCase(Locale.US) : "";
        if (lower.contains("lpg")) return "14.2 Kg Cylinder";
        if (lower.contains("cng")) return "Per Kg";
        return "Per Litre";
    }

    private static void bindFuelIcon(ViewHolder holder, String fuelName) {
        String lower = fuelName != null ? fuelName.trim().toLowerCase(Locale.US) : "";
        int bgColor;
        int iconColor;
        int iconRes;

        if (lower.contains("petrol")) {
            bgColor = Color.parseColor("#EFF6FF");
            iconColor = Color.parseColor("#2563EB");
            iconRes = R.drawable.ic_fuel_station_vec;
        } else if (lower.contains("diesel")) {
            bgColor = Color.parseColor("#FFFBEB");
            iconColor = Color.parseColor("#D97706");
            iconRes = R.drawable.ic_fuel_drop_vec;
        } else if (lower.contains("lpg")) {
            bgColor = Color.parseColor("#FFF1F2");
            iconColor = Color.parseColor("#E11D48");
            iconRes = R.drawable.ic_fuel_flame_vec;
        } else if (lower.contains("cng")) {
            bgColor = Color.parseColor("#ECFDF5");
            iconColor = Color.parseColor("#059669");
            iconRes = R.drawable.ic_fuel_eco_vec;
        } else {
            bgColor = Color.parseColor("#F5F3FF");
            iconColor = Color.parseColor("#7C3AED");
            iconRes = R.drawable.ic_fuel_station_vec;
        }

        if (holder.fuelIconBg != null) {
            ViewCompat.setBackgroundTintList(holder.fuelIconBg, ColorStateList.valueOf(bgColor));
        }
        if (holder.fuelIcon != null) {
            holder.fuelIcon.setImageResource(iconRes);
            ImageViewCompat.setImageTintList(holder.fuelIcon, ColorStateList.valueOf(iconColor));
        }
    }

    @Override
    public int getItemCount() {
        return this.list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View bg;
        View rowMain;
        View fuelIconBg;
        ImageView fuelIcon;
        View divider;
        TextView currentPrice;
        TextView currently;
        TextView fuelName;
        TextView fuelUnit;
        TextView previousPrice;
        TextView changeSub;
        LinearLayout changeBadge;
        Task_FuelSparklineView sparklineView;
        LinearLayout marketDetails;
        TextView detailLow;
        TextView detailAvg;
        TextView detailHigh;
        ImageView scale;
        int lastAnimatedGen = -1;
        ValueAnimator rowFlashAnimator;

        public ViewHolder(View view) {
            super(view);
            this.rowMain = view.findViewById(R.id.ll_row_main);
            this.fuelIconBg = view.findViewById(R.id.fl_fuel_icon);
            this.fuelIcon = view.findViewById(R.id.iv_fuel_icon);
            this.divider = view.findViewById(R.id.v_divider);
            this.fuelName = view.findViewById(R.id.FuelName);
            this.fuelUnit = view.findViewById(R.id.tv_fuel_unit);
            this.currently = view.findViewById(R.id.current);
            this.currentPrice = view.findViewById(R.id.price);
            this.previousPrice = view.findViewById(R.id.previousPrice);
            this.changeSub = view.findViewById(R.id.tv_change_sub);
            this.changeBadge = view.findViewById(R.id.ll_change_badge);
            this.sparklineView = view.findViewById(R.id.sparkline_view);
            this.marketDetails = view.findViewById(R.id.ll_market_details);
            this.detailLow = view.findViewById(R.id.tv_detail_low);
            this.detailAvg = view.findViewById(R.id.tv_detail_avg);
            this.detailHigh = view.findViewById(R.id.tv_detail_high);
            this.scale = view.findViewById(R.id.PriceIndicator);
            this.bg = view.findViewById(R.id.lay);
        }
    }
}
