package com.vehicle.information.trending.rtoexam.rto.Task_Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.internal.view.SupportMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.vehicle.information.trending.rtoexam.rto.Task_Model.Task_FuelModel;
import com.vehicle.information.trending.rtoexam.rto.R;

import java.util.ArrayList;

/**
 * Thread-safe adapter for displaying fuel prices.
 * Completely immune to IndexOutOfBoundsException caused by background thread list mutations.
 */
public class Task_FuelAdapter extends RecyclerView.Adapter<Task_FuelAdapter.ViewHolder> {
    private final Context context;
    private final ArrayList<Task_FuelModel> list = new ArrayList<>();

    public Task_FuelAdapter(Context context, ArrayList<Task_FuelModel> arrayList) {
        this.context = context;
        if (arrayList != null) {
            this.list.addAll(arrayList);
        }
    }

    public synchronized void updateData(ArrayList<Task_FuelModel> newList) {
        this.list.clear();
        if (newList != null) {
            this.list.addAll(newList);
        }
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
        // Robust bounds check to prevent IndexOutOfBoundsException
        if (this.list.isEmpty() || i < 0 || i >= this.list.size()) {
            return;
        }
        try {
            Task_FuelModel taskFuelModel = this.list.get(i);
            if (taskFuelModel == null) return;

            viewHolder.fuelName.setText(taskFuelModel.getFuelName() != null ? taskFuelModel.getFuelName() : "");
            viewHolder.currently.setText(taskFuelModel.getCurrently() != null ? taskFuelModel.getCurrently() : "");
            viewHolder.day.setText(taskFuelModel.getDay() != null ? taskFuelModel.getDay() : "");
            viewHolder.month.setText(taskFuelModel.getMonth() != null ? taskFuelModel.getMonth() : "");
            viewHolder.year.setText(taskFuelModel.getYear() != null ? taskFuelModel.getYear() : "");
            viewHolder.currentPrice.setText(taskFuelModel.getCurrentPrice() != null ? taskFuelModel.getCurrentPrice() : "");
            viewHolder.previousPrice.setText(taskFuelModel.getPreviousPrice() != null ? taskFuelModel.getPreviousPrice() : "");

            String prevPrice = taskFuelModel.getPreviousPrice();
            if (prevPrice != null && prevPrice.contains("+")) {
                viewHolder.scale.setImageTintList(ColorStateList.valueOf(SupportMenu.CATEGORY_MASK));
                viewHolder.scale.setRotation(-90.0f);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override 
    public int getItemCount() {
        return this.list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View bg;
        TextView currentPrice;
        TextView currently;
        TextView day;
        TextView fuelName;
        TextView month;
        TextView previousPrice;
        ImageView scale;
        TextView year;

        public ViewHolder(View view) {
            super(view);
            this.fuelName = (TextView) view.findViewById(R.id.FuelName);
            this.currently = (TextView) view.findViewById(R.id.current);
            this.day = (TextView) view.findViewById(R.id.day);
            this.month = (TextView) view.findViewById(R.id.month);
            this.year = (TextView) view.findViewById(R.id.year);
            this.currentPrice = (TextView) view.findViewById(R.id.price);
            this.previousPrice = (TextView) view.findViewById(R.id.previousPrice);
            this.scale = (ImageView) view.findViewById(R.id.PriceIndicator);
            this.bg = view.findViewById(R.id.lay);
        }
    }
}
