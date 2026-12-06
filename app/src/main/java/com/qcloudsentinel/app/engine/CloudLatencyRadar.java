package com.qcloudsentinel.app.engine;

import com.qcloudsentinel.app.model.CloudRegion;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class CloudLatencyRadar {

    public interface RadarCallback {
        void onRadarComplete(List<CloudRegion> regions);
    }

    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private final Random random = new Random();

    public List<CloudRegion> getDefaultRegions() {
        List<CloudRegion> regions = new ArrayList<>();
        regions.add(new CloudRegion("us-east-1", "AWS N. Virginia", "https://dynamodb.us-east-1.amazonaws.com", 45, 0, 0.0, "ONLINE", "HEALTHY"));
        regions.add(new CloudRegion("eu-west-1", "AWS Ireland", "https://dynamodb.eu-west-1.amazonaws.com", 110, 0, 0.0, "ONLINE", "HEALTHY"));
        regions.add(new CloudRegion("ap-southeast-1", "AWS Singapore", "https://dynamodb.ap-southeast-1.amazonaws.com", 220, 0, 0.0, "ONLINE", "TRIPPED"));
        regions.add(new CloudRegion("sa-east-1", "AWS São Paulo", "https://dynamodb.sa-east-1.amazonaws.com", 185, 0, 0.0, "ONLINE", "HEALTHY"));
        return regions;
    }

    public void probeRegionsAsync(List<CloudRegion> regions, int stormIndex, boolean forceOffline, RadarCallback callback) {
        if (regions == null || regions.isEmpty()) {
            regions = getDefaultRegions();
        }

        final List<CloudRegion> targetList = regions;
        executor.execute(() -> {
            CountDownLatch latch = new CountDownLatch(targetList.size());
            for (CloudRegion region : targetList) {
                executor.execute(() -> {
                    probeSingleRegion(region, stormIndex, forceOffline);
                    latch.countDown();
                });
            }
            try {
                latch.await(3, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
            }

            new QuantumProbabilityRouter().calculateWeights(targetList);

            if (callback != null) {
                callback.onRadarComplete(targetList);
            }
        });
    }

    private void probeSingleRegion(CloudRegion region, int stormIndex, boolean forceOffline) {
        long penalty = stormIndex * 12L;
        region.setWeatherPenaltyMs(penalty);

        if (forceOffline) {
            region.setLatencyMs(-1);
            region.setStatus("OFFLINE");
            region.setCircuitBreakerStatus("TRIPPED");
            return;
        }

        long start = System.currentTimeMillis();
        boolean success = false;
        try {
            URL url = new URL(region.getEndpointUrl());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(1500);
            connection.setReadTimeout(1500);
            connection.setRequestMethod("HEAD");
            int responseCode = connection.getResponseCode();
            success = (responseCode > 0);
            connection.disconnect();
        } catch (Exception e) {
            success = false;
        }

        long elapsed = System.currentTimeMillis() - start;
        long totalRtt;

        if (success) {
            region.setLatencyMs(elapsed);
            totalRtt = elapsed + penalty;
            region.setStatus(totalRtt > 220 ? "DEGRADED" : "ONLINE");
        } else {
            long simulated = getFallbackLatency(region.getRegionId());
            region.setLatencyMs(simulated);
            totalRtt = simulated + penalty;
            region.setStatus(totalRtt > 220 ? "DEGRADED" : "ONLINE");
        }

        if (totalRtt > 200 || "OFFLINE".equalsIgnoreCase(region.getStatus())) {
            region.setCircuitBreakerStatus("TRIPPED");
        } else {
            region.setCircuitBreakerStatus("HEALTHY");
        }
    }

    public void resetCircuitBreakers(List<CloudRegion> regions) {
        if (regions == null) return;
        for (CloudRegion region : regions) {
            region.setCircuitBreakerStatus("HEALTHY");
            if ("OFFLINE".equalsIgnoreCase(region.getStatus())) {
                region.setStatus("ONLINE");
                region.setLatencyMs(65);
            }
        }
        new QuantumProbabilityRouter().calculateWeights(regions);
    }

    private long getFallbackLatency(String regionId) {
        int base;
        switch (regionId) {
            case "us-east-1":
                base = 35;
                break;
            case "eu-west-1":
                base = 95;
                break;
            case "sa-east-1":
                base = 175;
                break;
            case "ap-southeast-1":
                base = 210;
                break;
            default:
                base = 120;
                break;
        }
        return base + random.nextInt(20);
    }
}