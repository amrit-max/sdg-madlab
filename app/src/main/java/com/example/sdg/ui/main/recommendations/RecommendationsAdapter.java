package com.example.sdg.ui.main.recommendations;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sdg.R;
import com.example.sdg.data.local.entity.RecommendationEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecommendationsAdapter extends RecyclerView.Adapter<RecommendationsAdapter.ViewHolder> {
    private List<RecommendationEntity> recommendations = new ArrayList<>();
    private final OnRecommendationActionListener listener;

    public interface OnRecommendationActionListener {
        void onComplete(RecommendationEntity rec);
        void onDismiss(RecommendationEntity rec);
    }

    public RecommendationsAdapter(OnRecommendationActionListener listener) {
        this.listener = listener;
    }

    public void setRecommendations(List<RecommendationEntity> recommendations) {
        this.recommendations = recommendations;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recommendation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecommendationEntity rec = recommendations.get(position);
        holder.tvTitle.setText(rec.getTitle());
        holder.tvDescription.setText(rec.getDescription());
        holder.tvWhy.setText(rec.getProblemIdentified());
        double litres = rec.getEstimatedSavingLitres();
        holder.tvSaving.setText(litres < 10
                ? String.format(Locale.getDefault(), "%.1f L/wk", litres)
                : String.format(Locale.getDefault(), "%.0f L/wk", litres));
        holder.tvCategory.setText(rec.getCategory() + " · " + rec.getDifficultyLevel() + " · " + rec.getPriority() + " impact");
        holder.ivIcon.setImageResource(iconFor(rec.getCategory()));

        holder.btnComplete.setOnClickListener(v -> {
            if (listener != null) listener.onComplete(rec);
        });

        holder.btnDismiss.setOnClickListener(v -> {
            if (listener != null) listener.onDismiss(rec);
        });
    }

    @Override
    public int getItemCount() {
        return recommendations.size();
    }

    private static int iconFor(String category) {
        if (category == null) return R.drawable.ic_bulb;
        switch (category) {
            case "Bathroom": return R.drawable.ic_shower;
            case "Laundry": return R.drawable.ic_laundry;
            case "Kitchen": return R.drawable.ic_glass;
            case "Outdoor": return R.drawable.ic_leaf;
            case "AI": return R.drawable.ic_chip;
            case "Home": return R.drawable.ic_home;
            default: return R.drawable.ic_bulb;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvCategory, tvWhy, tvSaving;
        ImageView ivIcon;
        Button btnComplete, btnDismiss;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvWhy = itemView.findViewById(R.id.tvWhy);
            tvSaving = itemView.findViewById(R.id.tvSaving);
            ivIcon = itemView.findViewById(R.id.ivIcon);
            btnComplete = itemView.findViewById(R.id.btnComplete);
            btnDismiss = itemView.findViewById(R.id.btnDismiss);
        }
    }
}
