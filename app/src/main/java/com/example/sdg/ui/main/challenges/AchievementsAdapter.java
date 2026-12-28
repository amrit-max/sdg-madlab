package com.example.sdg.ui.main.challenges;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sdg.R;
import com.example.sdg.domain.model.BadgeStatus;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AchievementsAdapter extends RecyclerView.Adapter<AchievementsAdapter.ViewHolder> {
    private List<BadgeStatus> badges = new ArrayList<>();

    public void setAchievements(List<BadgeStatus> badges) {
        this.badges = badges;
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
        BadgeStatus b = badges.get(position);
        holder.text1.setText(b.achievement.getBadgeName());
        holder.value.setVisibility(View.GONE);
        if (b.unlocked) {
            String when = new SimpleDateFormat("d MMM", Locale.getDefault()).format(new Date(b.unlockedAt));
            holder.text2.setText(b.achievement.getDescription() + " · " + when);
            holder.icon.setImageResource(R.drawable.ic_star);
            holder.icon.setImageTintList(ContextCompat.getColorStateList(holder.itemView.getContext(), R.color.accent_amber));
            holder.itemView.setAlpha(1f);
        } else {
            holder.text2.setText("Locked · " + b.achievement.getUnlockCondition());
            holder.icon.setImageResource(R.drawable.ic_lock);
            holder.icon.setImageTintList(ContextCompat.getColorStateList(holder.itemView.getContext(), R.color.outline));
            holder.itemView.setAlpha(0.7f);
        }
    }

    @Override
    public int getItemCount() {
        return badges.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView text1, text2;
        TextView value;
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
