package com.example.sdg.domain.model;

import java.util.ArrayList;
import java.util.List;

/** What changed after a {@link GameEvent}: shown to the user as a short message. */
public class GameResult {
    public int xpGained;
    public String newLevel;              // non-null only when the user levelled up
    public final List<String> completedChallenges = new ArrayList<>();
    public final List<String> unlockedBadges = new ArrayList<>();
    public boolean xpCapReached;         // logged, but today's XP limit for this action is used up

    public String message() {
        StringBuilder sb = new StringBuilder();
        if (xpGained > 0) sb.append("+").append(xpGained).append(" XP");
        else if (xpCapReached) sb.append("Logged (daily XP limit reached for this)");
        for (String c : completedChallenges) append(sb, "Challenge done: " + c);
        for (String b : unlockedBadges) append(sb, "Badge unlocked: " + b);
        if (newLevel != null) append(sb, "Level up: " + newLevel);
        return sb.toString();
    }

    private static void append(StringBuilder sb, String s) {
        if (sb.length() > 0) sb.append("\n");
        sb.append(s);
    }
}
