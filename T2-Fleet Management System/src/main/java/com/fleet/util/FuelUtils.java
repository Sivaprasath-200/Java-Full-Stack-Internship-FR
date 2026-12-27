package com.fleet.util;

import com.fleet.model.FuelRecord;
import java.util.Comparator;
import java.util.List;

public final class FuelUtils {

    private FuelUtils() {
    }

    /**
     * Calculates fuel efficiency in km/L from a list of fuel records for a single vehicle.
     */
    public static double calculateFuelEfficiency(List<FuelRecord> records) {
        if (records == null || records.size() < 2) {
            return 0.0;
        }
        List<FuelRecord> sorted = records.stream()
                .sorted(Comparator.comparingDouble(FuelRecord::getOdometerReading))
                .toList();

        double minOdometer = sorted.get(0).getOdometerReading();
        double maxOdometer = sorted.get(sorted.size() - 1).getOdometerReading();
        double distance = maxOdometer - minOdometer;
        if (distance <= 0) {
            return 0.0;
        }

        double totalFuel = 0.0;
        for (int i = 1; i < sorted.size(); i++) {
            totalFuel += sorted.get(i).getFuelAmount();
        }
        if (totalFuel <= 0) {
            return 0.0;
        }
        return Math.round((distance / totalFuel) * 100.0) / 100.0;
    }

    /**
     * Estimates fuel cost for a given distance (km) assuming average consumption (km/L) and price per liter.
     */
    public static double estimateRouteFuelCost(double distanceKm, double avgKmPerLiter, double pricePerLiter) {
        if (distanceKm <= 0 || avgKmPerLiter <= 0 || pricePerLiter <= 0) {
            return 0.0;
        }
        double litersNeeded = distanceKm / avgKmPerLiter;
        return Math.round((litersNeeded * pricePerLiter) * 100.0) / 100.0;
    }
}
