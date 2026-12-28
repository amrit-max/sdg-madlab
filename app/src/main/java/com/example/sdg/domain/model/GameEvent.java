package com.example.sdg.domain.model;

/** Something the user did that the gamification engine reacts to. */
public class GameEvent {
    public enum Type { WATER_LOGGED, AI_LOGGED, TIP_COMPLETED }

    public final Type type;
    /** Water category ("Showering", "Drinking", ...); null for other event types. */
    public final String category;
    /** Shower length in minutes, or 0 when not applicable. */
    public final int durationMinutes;
    /** How many units the log covers, e.g. 3 glasses of water. */
    public final int quantity;

    private GameEvent(Type type, String category, int durationMinutes, int quantity) {
        this.type = type;
        this.category = category;
        this.durationMinutes = durationMinutes;
        this.quantity = Math.max(1, quantity);
    }

    public static GameEvent water(String category, int durationMinutes, int quantity) {
        return new GameEvent(Type.WATER_LOGGED, category, durationMinutes, quantity);
    }

    public static GameEvent ai() { return new GameEvent(Type.AI_LOGGED, null, 0, 1); }

    public static GameEvent tipCompleted() { return new GameEvent(Type.TIP_COMPLETED, null, 0, 1); }
}
