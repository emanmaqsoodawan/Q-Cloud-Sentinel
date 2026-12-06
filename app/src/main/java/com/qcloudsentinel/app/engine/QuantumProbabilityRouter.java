package com.qcloudsentinel.app.engine;

import com.qcloudsentinel.app.model.CloudRegion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class QuantumProbabilityRouter {

    private final Random random = new Random();

    public void calculateWeights(List<CloudRegion> regions) {
        if (regions == null || regions.isEmpty()) {
            return;
        }

        double totalInverse = 0.0;
        List<Double> inverseWeights = new ArrayList<>();

        for (CloudRegion region : regions) {
            boolean isTripped = "TRIPPED".equalsIgnoreCase(region.getCircuitBreakerStatus());
            boolean isOffline = "OFFLINE".equalsIgnoreCase(region.getStatus());
            long totalLat = region.getTotalLatencyMs();

            if (isTripped || isOffline || totalLat <= 0) {
                inverseWeights.add(0.0);
            } else {
                double inv = 1.0 / (totalLat + 1.0);
                inverseWeights.add(inv);
                totalInverse += inv;
            }
        }

        for (int i = 0; i < regions.size(); i++) {
            CloudRegion region = regions.get(i);
            if (totalInverse > 0.0) {
                double weightPercent = (inverseWeights.get(i) / totalInverse) * 100.0;
                region.setProbabilityWeight(weightPercent);
            } else {
                region.setProbabilityWeight(0.0);
            }
        }
    }

    public CloudRegion selectOptimalRegion(List<CloudRegion> regions) {
        if (regions == null || regions.isEmpty()) {
            return null;
        }

        calculateWeights(regions);

        double totalWeight = 0.0;
        List<CloudRegion> healthy = new ArrayList<>();
        for (CloudRegion region : regions) {
            if (!"OFFLINE".equalsIgnoreCase(region.getStatus()) &&
                !"TRIPPED".equalsIgnoreCase(region.getCircuitBreakerStatus()) &&
                region.getProbabilityWeight() > 0) {
                healthy.add(region);
                totalWeight += region.getProbabilityWeight();
            }
        }

        if (healthy.isEmpty()) {
            return regions.get(0);
        }

        double randVal = random.nextDouble() * totalWeight;
        double cumulative = 0.0;

        for (CloudRegion region : healthy) {
            cumulative += region.getProbabilityWeight();
            if (randVal <= cumulative) {
                return region;
            }
        }

        return healthy.get(0);
    }

    public CloudRegion selectSecondaryRegion(List<CloudRegion> regions, String primaryRegionId) {
        if (regions == null || regions.size() < 2) {
            return null;
        }

        CloudRegion bestSecondary = null;
        double maxWeight = -1.0;

        for (CloudRegion region : regions) {
            if (primaryRegionId != null && primaryRegionId.equalsIgnoreCase(region.getRegionId())) {
                continue;
            }
            if (!"OFFLINE".equalsIgnoreCase(region.getStatus()) &&
                !"TRIPPED".equalsIgnoreCase(region.getCircuitBreakerStatus()) &&
                region.getProbabilityWeight() > maxWeight) {
                maxWeight = region.getProbabilityWeight();
                bestSecondary = region;
            }
        }

        return bestSecondary;
    }
}