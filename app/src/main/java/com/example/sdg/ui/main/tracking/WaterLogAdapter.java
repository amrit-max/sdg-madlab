package com.example.sdg.ui.main.tracking;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.example.sdg.R;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sdg.data.local.entity.WaterActivityEntity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WaterLogAdapter extends RecyclerView.Adapter<WaterLogAdapter.ViewHolder> {
    private List<WaterActivityEntity> activities = new ArrayList<>();
    private final OnItemLongClickListener longClickListener;

    public interface OnItemLongClickListener {
        void onItemLongClick(WaterActivityEntity activity);
    }

    public WaterLogAdapter(OnItemLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void setActivities(List<WaterActivityEntity> activities) {
        this.activities = activities;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WaterActivityEntity activity = activities.get(position);
        String category = activity.getCategory() != null ? activity.getCategory() : "Water";
        holder.text1.setText(activity.getNotes() != null && !activity.getNotes().isEmpty()
                ? capitalize(activity.getNotes()) : category);
        SimpleDateFormat sdf = new SimpleDateFormat("d MMM, HH:mm", Locale.getDefault());
        String source = "MEASURED".equals(activity.getSourceType()) ? "measured"
                : "USER_REPORTED".equals(activity.getSourceType()) ? "entered" : "estimated";
        holder.text2.setText(friendly(category) + " · " + sdf.format(new Date(activity.getTimestamp())) + " · " + source);
        double litres = activity.getAmountLitres();
        holder.value.setVisibility(View.VISIBLE);
        holder.value.setText(litres < 1
                ? String.format(Locale.getDefault(), "%.0f ml", litres * 1000)
                : String.format(Locale.getDefault(), "%.0f L", litres));
        int iconRes;
        switch (category) {
            case "Showering":
            case "Bathing": iconRes = R.drawable.ic_shower; break;
            case "Gardening": iconRes = R.drawable.ic_leaf; break;
            case "Laundry": iconRes = R.drawable.ic_laundry; break;
            case "Drinking": iconRes = R.drawable.ic_glass; break;
            default: iconRes = R.drawable.ic_drop;
        }
        holder.icon.setImageResource(iconRes);

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onItemLongClick(activity);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return activities.size();
    }

    private static String friendly(String category) {
        switch (category) {
            case "VehicleWashing": return "Car wash";
            case "Toilet": return "Toilet";
            default: return category;
        }
    }

    private static String capitalize(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2, value;
        ImageView icon;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
            value = itemView.findViewById(R.id.rowValue);
            icon = itemView.findViewById(R.id.rowIcon);
        }
    }
}
