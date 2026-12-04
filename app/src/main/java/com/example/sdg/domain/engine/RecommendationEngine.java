package com.example.sdg.domain.engine;

import com.example.sdg.data.local.entity.RecommendationEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RecommendationEngine {

    public List<RecommendationEntity> generateInitialRecommendations(String userId) {
        List<RecommendationEntity> list = new ArrayList<>();

        list.add(new RecommendationEntity(
                UUID.randomUUID().toString(),
                userId,
                "Shorter Showers",
                "Reduce shower duration by 2 minutes to significantly lower daily consumption.",
                "Bathroom",
                30.0,
                "Easy",
                "High"
        ));

        list.add(new RecommendationEntity(
                UUID.randomUUID().toString(),
                userId,
                "Turn Off Tap While Brushing",
                "Leaving the tap running while brushing teeth wastes up to 10 litres per session.",
                "Bathroom",
                10.0,
                "Easy",
                "Medium"
        ));

        list.add(new RecommendationEntity(
                UUID.randomUUID().toString(),
                userId,
                "Run Full Laundry Loads",
                "Only run your washing machine when it is fully loaded to maximize water efficiency.",
                "Laundry",
                50.0,
                "Medium",
                "Medium"
        ));

        list.add(new RecommendationEntity(
                UUID.randomUUID().toString(),
                userId,
                "Optimize AI Prompting",
                "Combine related queries into single prompts and avoid unnecessary image generation to reduce indirect data center water usage.",
                "AI",
                15.0,
                "Easy",
                "Low"
        ));

        return list;
    }
}
