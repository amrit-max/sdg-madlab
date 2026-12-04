package com.example.sdg.ui.main.challenges;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sdg.data.local.entity.ChallengeEntity;
import java.util.ArrayList;
import java.util.List;

public class ChallengesAdapter extends RecyclerView.Adapter<ChallengesAdapter.ViewHolder> {
    private List<ChallengeEntity> challenges = new ArrayList<>();
    private final OnChallengeClickListener listener;

    public interface OnChallengeClickListener {
        void onClaimReward(ChallengeEntity challenge);
    }

    public ChallengesAdapter(OnChallengeClickListener listener) {
        this.listener = listener;
    }

    public void setChallenges(List<ChallengeEntity> challenges) {
        this.challenges = challenges;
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
        ChallengeEntity challenge = challenges.get(position);
        holder.text1.setText(challenge.getTitle() + " (+" + challenge.getRewardXp() + " XP)");
        holder.text2.setText(challenge.getDescription());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClaimReward(challenge);
        });
    }

    @Override
    public int getItemCount() {
        return challenges.size();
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
