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
import com.example.sdg.domain.model.ChallengeProgress;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Today's challenges. Progress fills in automatically as the user logs; XP is awarded on completion. */
public class ChallengesAdapter extends RecyclerView.Adapter<ChallengesAdapter.ViewHolder> {
    private List<ChallengeProgress> items = new ArrayList<>();

    public void setChallenges(List<ChallengeProgress> items) {
        this.items = items;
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
        ChallengeProgress p = items.get(position);
        holder.text1.setText(p.challenge.getTitle());
        holder.value.setVisibility(View.VISIBLE);
        holder.icon.setImageResource(iconFor(p.challenge.getChallengeId()));
        int target = p.challenge.getTargetCount();
        if (p.completed) {
            holder.text2.setText("Done today · +" + p.challenge.getRewardXp() + " XP earned");
            holder.value.setText("✓");
            holder.value.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.accent_green));
            holder.icon.setImageTintList(ContextCompat.getColorStateList(holder.itemView.getContext(), R.color.accent_green));
        } else {
            String progress = target > 1 ? String.format(Locale.getDefault(), " · %d/%d", p.progress, target) : "";
            holder.text2.setText(p.challenge.getDescription() + progress);
            holder.value.setText("+" + p.challenge.getRewardXp() + " XP");
            holder.value.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.primary));
            holder.icon.setImageTintList(ContextCompat.getColorStateList(holder.itemView.getContext(), R.color.primary));
        }
    }

    private static int iconFor(String id) {
        switch (id) {
            case "chal_quick_shower": return R.drawable.ic_shower;
            case "chal_hydrate": return R.drawable.ic_glass;
            case "chal_tip": return R.drawable.ic_bulb;
            case "chal_ai": return R.drawable.ic_chip;
            default: return R.drawable.ic_flag;
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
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
