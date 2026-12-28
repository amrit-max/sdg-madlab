package com.example.sdg.domain.engine;

import java.util.Locale;

public class WaterCalculationService {

    public static final double SHOWER_FLOW_RATE_LPM = 9.0;
    public static final double BATH_LITRES = 80.0;
    public static final double TOILET_FLUSH_LITRES = 6.0;
    public static final double TAP_FLOW_RATE_LPM = 6.0;
    public static final double LAUNDRY_CYCLE_LITRES = 50.0;
    public static final double DISHWASHING_CYCLE_LITRES = 15.0;
    public static final double DRINKING_LITRES_PER_GLASS = 0.25;
    public static final double GARDEN_HOSE_LPM = 10.0;
    public static final double CAR_WASH_HOSE_LITRES = 150.0;

    /** The 11 activity types a user can log. Stored category, label, unit, litres per unit. */
    public enum Activity {
        SHOWER("Showering", "Shower", "minutes", SHOWER_FLOW_RATE_LPM),
        BATH("Bathing", "Bath", "baths", BATH_LITRES),
        TOILET("Toilet", "Toilet flush", "flushes", TOILET_FLUSH_LITRES),
        BRUSHING("Brushing", "Brushing with tap running", "minutes", TAP_FLOW_RATE_LPM),
        DISHES("Dishwashing", "Dishwashing", "loads", DISHWASHING_CYCLE_LITRES),
        COOKING("Cooking", "Cooking", "litres", 1.0),
        DRINKING("Drinking", "Drinking water", "glasses", DRINKING_LITRES_PER_GLASS),
        LAUNDRY("Laundry", "Laundry", "loads", LAUNDRY_CYCLE_LITRES),
        GARDEN("Gardening", "Garden watering", "minutes", GARDEN_HOSE_LPM),
        CAR("VehicleWashing", "Car wash (hose)", "washes", CAR_WASH_HOSE_LITRES),
        OTHER("Other", "Other", "litres", 1.0);

        public final String category;
        public final String label;
        public final String unit;
        public final double litresPerUnit;

        Activity(String category, String label, String unit, double litresPerUnit) {
            this.category = category;
            this.label = label;
            this.unit = unit;
            this.litresPerUnit = litresPerUnit;
        }

        public double litres(int quantity) { return litresPerUnit * quantity; }

        /** Short description stored with the log, e.g. "7 minute shower". */
        public String describe(int q) {
            switch (this) {
                case SHOWER: return q + " minute shower";
                case DRINKING: return q == 1 ? "1 glass of water" : q + " glasses of water";
                case LAUNDRY: return q == 1 ? "1 laundry load" : q + " laundry loads";
                case TOILET: return q == 1 ? "1 flush" : q + " flushes";
                case GARDEN: return q + " min garden watering";
                case BRUSHING: return q + " min brushing, tap on";
                default: return String.format(Locale.getDefault(), "%s · %d %s", label, q, unit);
            }
        }
    }

    public double calculateShower(int durationMinutes, int count) {
        return SHOWER_FLOW_RATE_LPM * durationMinutes * count;
    }

    public double calculateToilet(int flushCount) {
        return TOILET_FLUSH_LITRES * flushCount;
    }

    public double calculateLaundry(int loads) {
        return LAUNDRY_CYCLE_LITRES * loads;
    }

    public double calculateDishwashing(int cycles) {
        return DISHWASHING_CYCLE_LITRES * cycles;
    }

    public double calculateDrinking(int glasses) {
        return DRINKING_LITRES_PER_GLASS * glasses;
    }

    public double calculateEstimatedSavingPotential(double totalConsumptionLitres) {
        return totalConsumptionLitres * 0.20;
    }
}
