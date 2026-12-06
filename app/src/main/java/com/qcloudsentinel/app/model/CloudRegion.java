package com.qcloudsentinel.app.model;

public class CloudRegion {
    private String regionId;
    private String regionName;
    private String endpointUrl;
    private long latencyMs;
    private long weatherPenaltyMs;
    private double probabilityWeight;
    private String status;
    private String circuitBreakerStatus;

    public CloudRegion(String regionId, String regionName, String endpointUrl, long latencyMs,
                       long weatherPenaltyMs, double probabilityWeight, String status, String circuitBreakerStatus) {
        this.regionId = regionId;
        this.regionName = regionName;
        this.endpointUrl = endpointUrl;
        this.latencyMs = latencyMs;
        this.weatherPenaltyMs = weatherPenaltyMs;
        this.probabilityWeight = probabilityWeight;
        this.status = status;
        this.circuitBreakerStatus = circuitBreakerStatus;
    }

    public String getRegionId() {
        return regionId;
    }

    public void setRegionId(String regionId) {
        this.regionId = regionId;
    }

    public String getRegionName() {
        return regionName;
    }

    public void setRegionName(String regionName) {
        this.regionName = regionName;
    }

    public String getEndpointUrl() {
        return endpointUrl;
    }

    public void setEndpointUrl(String endpointUrl) {
        this.endpointUrl = endpointUrl;
    }

    public long getLatencyMs() {
        return latencyMs;
    }

    public void setLatencyMs(long latencyMs) {
        this.latencyMs = latencyMs;
    }

    public long getWeatherPenaltyMs() {
        return weatherPenaltyMs;
    }

    public void setWeatherPenaltyMs(long weatherPenaltyMs) {
        this.weatherPenaltyMs = weatherPenaltyMs;
    }

    public double getProbabilityWeight() {
        return probabilityWeight;
    }

    public void setProbabilityWeight(double probabilityWeight) {
        this.probabilityWeight = probabilityWeight;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCircuitBreakerStatus() {
        return circuitBreakerStatus;
    }

    public void setCircuitBreakerStatus(String circuitBreakerStatus) {
        this.circuitBreakerStatus = circuitBreakerStatus;
    }

    public long getTotalLatencyMs() {
        return latencyMs + weatherPenaltyMs;
    }
}