package com.example.sdg.domain.engine;

public class WaterCalculationService {

    public static final double SHOWER_FLOW_RATE_LPM = 9.0;
    public static final double TOILET_FLUSH_LITRES = 6.0;
    public static final double LAUNDRY_CYCLE_LITRES = 50.0;
    public static final double DISHWASHING_CYCLE_LITRES = 15.0;
    public static final double DRINKING_LITRES_PER_GLASS = 0.25;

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
