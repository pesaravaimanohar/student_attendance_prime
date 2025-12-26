package com.college.portal.util;

import org.springframework.stereotype.Component;

/**
 * Utility class for location/distance calculations
 * Uses Haversine formula for GPS distance calculation
 */
@Component
public class LocationUtil {

    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * Calculate distance between two GPS coordinates using Haversine formula
     * Returns distance in kilometers
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * Check if location is within allowed radius
     * @param expectedLat Expected latitude
     * @param expectedLon Expected longitude
     * @param actualLat Actual latitude
     * @param actualLon Actual longitude
     * @param allowedRadiusMeters Allowed radius in meters
     * @return true if within radius
     */
    public boolean isWithinRadius(double expectedLat, double expectedLon, 
                                   double actualLat, double actualLon, 
                                   double allowedRadiusMeters) {
        double distanceKm = calculateDistance(expectedLat, expectedLon, actualLat, actualLon);
        double distanceMeters = distanceKm * 1000;
        return distanceMeters <= allowedRadiusMeters;
    }
}

