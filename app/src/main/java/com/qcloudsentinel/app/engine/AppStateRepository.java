package com.qcloudsentinel.app.engine;

import com.qcloudsentinel.app.model.CloudRegion;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AppStateRepository {
    private static volatile AppStateRepository INSTANCE;

    private WeatherEngine.WeatherData activeWeather;
    private List<CloudRegion> regions = new ArrayList<>();
    private int manualNoiseLevel = 5;
    private boolean eavesdropEnabled = false;
    private boolean dualRegionSplitEnabled = false;
    private boolean offlineMode = false;
    private String activePriority = "NORMAL";
    private String activeStationId = "Q-SENTINEL-NODE-01";

    private QuantumEavesdropChecker.QberResult lastQberResult;
    private String activeQuantumKeyId;
    private long keyLastRotatedTimestamp;

    private String currentPayload = "";
    private String lastGeneratedSignature = "";
    private boolean isTampered = false;

    private AppStateRepository() {
        this.activeWeather = WeatherEngine.getPreset("Clear Sky");
        CloudLatencyRadar radar = new CloudLatencyRadar();
        this.regions = radar.getDefaultRegions();
        new QuantumProbabilityRouter().calculateWeights(this.regions);

        rotateQuantumKey();
        recheckQber();
    }

    public static AppStateRepository getInstance() {
        if (INSTANCE == null) {
            synchronized (AppStateRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new AppStateRepository();
                }
            }
        }
        return INSTANCE;
    }

    public void recheckQber() {
        QuantumEavesdropChecker checker = new QuantumEavesdropChecker();
        this.lastQberResult = checker.runCheck(
                eavesdropEnabled,
                activeWeather.getAutoAtmosphericNoise(),
                manualNoiseLevel,
                activePriority,
                activeQuantumKeyId
        );
    }

    public void rotateQuantumKey() {
        this.activeQuantumKeyId = "QK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.keyLastRotatedTimestamp = System.currentTimeMillis();
        recheckQber();
    }

    public void applyVivaDemoPreset(String demoName) {
        if ("Demo 1: Clear Weather".equalsIgnoreCase(demoName) || "Clear Sky".equalsIgnoreCase(demoName)) {
            setActiveWeather(WeatherEngine.getPreset("Clear Sky"));
            setEavesdropEnabled(false);
            setManualNoiseLevel(2);
            setTampered(false);
            setActivePriority("NORMAL");
        } else if ("Demo 2: Storm + Eve Intercept".equalsIgnoreCase(demoName) || "Thunderstorm + Eve".equalsIgnoreCase(demoName)) {
            setActiveWeather(WeatherEngine.getPreset("Thunderstorm"));
            setEavesdropEnabled(true);
            setManualNoiseLevel(15);
            setTampered(false);
            setActivePriority("HIGH");
        } else if ("Demo 3: Tamper Attack Test".equalsIgnoreCase(demoName) || "Tamper Test".equalsIgnoreCase(demoName)) {
            setActiveWeather(WeatherEngine.getPreset("Clear Sky"));
            setEavesdropEnabled(false);
            setManualNoiseLevel(2);
            setTampered(true);
            setActivePriority("HIGH");
        }
        recheckQber();
    }

    public WeatherEngine.WeatherData getActiveWeather() {
        return activeWeather;
    }

    public void setActiveWeather(WeatherEngine.WeatherData activeWeather) {
        if (activeWeather != null) {
            this.activeWeather = activeWeather;
            recheckQber();
        }
    }

    public List<CloudRegion> getRegions() {
        return regions;
    }

    public void setRegions(List<CloudRegion> regions) {
        if (regions != null) {
            this.regions = regions;
        }
    }

    public int getManualNoiseLevel() {
        return manualNoiseLevel;
    }

    public void setManualNoiseLevel(int manualNoiseLevel) {
        this.manualNoiseLevel = manualNoiseLevel;
        recheckQber();
    }

    public boolean isEavesdropEnabled() {
        return eavesdropEnabled;
    }

    public void setEavesdropEnabled(boolean eavesdropEnabled) {
        this.eavesdropEnabled = eavesdropEnabled;
        recheckQber();
    }

    public boolean isDualRegionSplitEnabled() {
        return dualRegionSplitEnabled;
    }

    public void setDualRegionSplitEnabled(boolean dualRegionSplitEnabled) {
        this.dualRegionSplitEnabled = dualRegionSplitEnabled;
    }

    public boolean isOfflineMode() {
        return offlineMode;
    }

    public void setOfflineMode(boolean offlineMode) {
        this.offlineMode = offlineMode;
    }

    public String getActivePriority() {
        return activePriority;
    }

    public void setActivePriority(String activePriority) {
        this.activePriority = activePriority;
        recheckQber();
    }

    public String getActiveStationId() {
        return activeStationId;
    }

    public void setActiveStationId(String activeStationId) {
        this.activeStationId = activeStationId;
    }

    public QuantumEavesdropChecker.QberResult getLastQberResult() {
        return lastQberResult;
    }

    public String getActiveQuantumKeyId() {
        return activeQuantumKeyId;
    }

    public long getKeyLastRotatedTimestamp() {
        return keyLastRotatedTimestamp;
    }

    public String getCurrentPayload() {
        return currentPayload;
    }

    public void setCurrentPayload(String currentPayload) {
        this.currentPayload = currentPayload;
    }

    public String getLastGeneratedSignature() {
        return lastGeneratedSignature;
    }

    public void setLastGeneratedSignature(String lastGeneratedSignature) {
        this.lastGeneratedSignature = lastGeneratedSignature;
    }

    public boolean isTampered() {
        return isTampered;
    }

    public void setTampered(boolean tampered) {
        isTampered = tampered;
    }
}