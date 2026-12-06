package com.qcloudsentinel.app.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "transmission_records")
public class TransmissionRecord {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private String payloadText;
    private int rawBytes;
    private int gzipBytes;
    private boolean isGzipUsed;
    private double estimatedCost;
    private String selectedRegion;
    private boolean dualRegionSplit;
    private String secondaryRegion;
    private double qberPercent;
    private boolean channelSafe;
    private boolean integrityValid;
    private boolean tampered;
    private String priority;
    private String weatherPreset;
    private int httpStatus;
    private String syncStatus;
    private String decisionReason;
    private String currentHash;
    private String prevHash;
    private long timestamp;

    public TransmissionRecord(String payloadText, int rawBytes, int gzipBytes, boolean isGzipUsed,
                              double estimatedCost, String selectedRegion, boolean dualRegionSplit,
                              String secondaryRegion, double qberPercent, boolean channelSafe,
                              boolean integrityValid, boolean tampered, String priority,
                              String weatherPreset, int httpStatus, String syncStatus,
                              String decisionReason, String currentHash, String prevHash, long timestamp) {
        this.payloadText = payloadText;
        this.rawBytes = rawBytes;
        this.gzipBytes = gzipBytes;
        this.isGzipUsed = isGzipUsed;
        this.estimatedCost = estimatedCost;
        this.selectedRegion = selectedRegion;
        this.dualRegionSplit = dualRegionSplit;
        this.secondaryRegion = secondaryRegion;
        this.qberPercent = qberPercent;
        this.channelSafe = channelSafe;
        this.integrityValid = integrityValid;
        this.tampered = tampered;
        this.priority = priority;
        this.weatherPreset = weatherPreset;
        this.httpStatus = httpStatus;
        this.syncStatus = syncStatus;
        this.decisionReason = decisionReason;
        this.currentHash = currentHash;
        this.prevHash = prevHash;
        this.timestamp = timestamp;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPayloadText() {
        return payloadText;
    }

    public void setPayloadText(String payloadText) {
        this.payloadText = payloadText;
    }

    public int getRawBytes() {
        return rawBytes;
    }

    public void setRawBytes(int rawBytes) {
        this.rawBytes = rawBytes;
    }

    public int getGzipBytes() {
        return gzipBytes;
    }

    public void setGzipBytes(int gzipBytes) {
        this.gzipBytes = gzipBytes;
    }

    public boolean isGzipUsed() {
        return isGzipUsed;
    }

    public void setGzipUsed(boolean gzipUsed) {
        isGzipUsed = gzipUsed;
    }

    public double getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(double estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public String getSelectedRegion() {
        return selectedRegion;
    }

    public void setSelectedRegion(String selectedRegion) {
        this.selectedRegion = selectedRegion;
    }

    public boolean isDualRegionSplit() {
        return dualRegionSplit;
    }

    public void setDualRegionSplit(boolean dualRegionSplit) {
        this.dualRegionSplit = dualRegionSplit;
    }

    public String getSecondaryRegion() {
        return secondaryRegion;
    }

    public void setSecondaryRegion(String secondaryRegion) {
        this.secondaryRegion = secondaryRegion;
    }

    public double getQberPercent() {
        return qberPercent;
    }

    public void setQberPercent(double qberPercent) {
        this.qberPercent = qberPercent;
    }

    public boolean isChannelSafe() {
        return channelSafe;
    }

    public void setChannelSafe(boolean channelSafe) {
        this.channelSafe = channelSafe;
    }

    public boolean isIntegrityValid() {
        return integrityValid;
    }

    public void setIntegrityValid(boolean integrityValid) {
        this.integrityValid = integrityValid;
    }

    public boolean isTampered() {
        return tampered;
    }

    public void setTampered(boolean tampered) {
        this.tampered = tampered;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getWeatherPreset() {
        return weatherPreset;
    }

    public void setWeatherPreset(String weatherPreset) {
        this.weatherPreset = weatherPreset;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(int httpStatus) {
        this.httpStatus = httpStatus;
    }

    public String getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public void setDecisionReason(String decisionReason) {
        this.decisionReason = decisionReason;
    }

    public String getCurrentHash() {
        return currentHash;
    }

    public void setCurrentHash(String currentHash) {
        this.currentHash = currentHash;
    }

    public String getPrevHash() {
        return prevHash;
    }

    public void setPrevHash(String prevHash) {
        this.prevHash = prevHash;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}