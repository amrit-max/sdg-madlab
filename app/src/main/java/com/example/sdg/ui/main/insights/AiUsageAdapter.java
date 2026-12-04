package com.example.sdg.ui.main.insights;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sdg.data.local.entity.AiUsageEntity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AiUsageAdapter extends RecyclerView.Adapter<AiUsageAdapter.ViewHolder> {
    private List<AiUsageEntity> usages = new ArrayList<>();
    private final OnItemLongClickListener longClickListener;

    public interface OnItemLongClickListener {
        void onItemLongClick(AiUsageEntity usage);
    }

    public AiUsageAdapter(OnItemLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void setUsages(List<AiUsageEntity> usages) {
        this.usages = usages;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AiUsageEntity usage = usages.get(position);
        double litres = usage.getEstimatedWaterMl() / 1000.0;
        holder.text1.setText(usage.getPlatform() + " (" + usage.getTaskType() + ") - " + String.format(Locale.getDefault(), "%.2f L", litres));
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        holder.text2.setText(sdf.format(new Date(usage.getTimestamp())) + " • " + usage.getPromptCount() + " prompts • Confidence: " + usage.getConfidenceLevel());

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onItemLongClick(usage);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return usages.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            text1 = itemView.findViewById(android.R.id.text1);
            text2 = itemView.findViewById(android.R.id.text2);
        }
    }
}
