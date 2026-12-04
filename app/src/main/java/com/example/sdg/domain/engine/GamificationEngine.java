package com.example.sdg.domain.engine;

import com.example.sdg.data.local.entity.AchievementEntity;
import com.example.sdg.data.local.entity.ChallengeEntity;
import java.util.ArrayList;
import java.util.List;

public class GamificationEngine {

    public String calculateLevel(int totalXp) {
        if (totalXp >= 2001) return "Water Legend";
        if (totalXp >= 1001) return "Water Champion";
        if (totalXp >= 501) return "Water Guardian";
        if (totalXp >= 201) return "Water Explorer";
        return "Water Beginner";
    }

    public int getXpRequiredForNextLevel(int totalXp) {
        if (totalXp >= 2001) return 3000;
        if (totalXp >= 1001) return 2001;
        if (totalXp >= 501) return 1001;
        if (totalXp >= 201) return 501;
        return 201;
    }

    public List<AchievementEntity> getInitialAchievements() {
        List<AchievementEntity> list = new ArrayList<>();
        list.add(new AchievementEntity("ach_1", "First Drop", "Logged your first water activity", "ic_drop", "Log 1 water activity"));
        list.add(new AchievementEntity("ach_2", "Seven-Day Streak", "Maintained a 7-day tracking streak", "ic_fire", "7 consecutive days"));
        list.add(new AchievementEntity("ach_3", "Smart Saver", "Completed 5 conservation recommendations", "ic_shield", "Complete 5 recommendations"));
        list.add(new AchievementEntity("ach_4", "Water Guardian", "Reached Water Guardian level", "ic_guardian", "Reach 501 XP"));
        list.add(new AchievementEntity("ach_5", "AI Conscious", "Tracked and optimized AI water footprint", "ic_ai", "Log AI usage 3 times"));
        list.add(new AchievementEntity("ach_6", "Conservation Champion", "Reached Water Champion level", "ic_champion", "Reach 1001 XP"));
        return list;
    }

    public List<ChallengeEntity> getInitialChallenges() {
        List<ChallengeEntity> list = new ArrayList<>();
        list.add(new ChallengeEntity("chal_1", "Reduce Shower Duration", "Take a shower under 5 minutes today", 1, 50, "Bathroom"));
        list.add(new ChallengeEntity("chal_2", "Turn Off Tap", "Turn off tap while brushing teeth twice", 2, 30, "Bathroom"));
        list.add(new ChallengeEntity("chal_3", "Complete 3 Conservation Actions", "Complete 3 active recommendations", 3, 100, "General"));
        return list;
    }
}
