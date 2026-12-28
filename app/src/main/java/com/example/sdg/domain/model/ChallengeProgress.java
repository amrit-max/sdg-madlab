package com.example.sdg.domain.model;

import com.example.sdg.data.local.entity.ChallengeEntity;

/** A daily challenge together with today's progress. */
public class ChallengeProgress {
    public final ChallengeEntity challenge;
    public final int progress;
    public final boolean completed;

    public ChallengeProgress(ChallengeEntity challenge, int progress, boolean completed) {
        this.challenge = challenge;
        this.progress = progress;
        this.completed = completed;
    }
}
