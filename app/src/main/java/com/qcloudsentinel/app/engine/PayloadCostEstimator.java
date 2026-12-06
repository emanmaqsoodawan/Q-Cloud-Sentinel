package com.qcloudsentinel.app.engine;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

public class PayloadCostEstimator {

    public static class ByteMetrics {
        private final int rawBytes;
        private final int gzipBytes;
        private final boolean gzipUsed;
        private final String note;

        public ByteMetrics(int rawBytes, int gzipBytes, boolean gzipUsed, String note) {
            this.rawBytes = rawBytes;
            this.gzipBytes = gzipBytes;
            this.gzipUsed = gzipUsed;
            this.note = note;
        }

        public int getRawBytes() {
            return rawBytes;
        }

        public int getGzipBytes() {
            return gzipBytes;
        }

        public boolean isGzipUsed() {
            return gzipUsed;
        }

        public String getNote() {
            return note;
        }

        public int getEffectiveBytes() {
            return gzipUsed ? gzipBytes : rawBytes;
        }
    }

    public String generateStructuredTelemetryJson(String stationId, String weather, int tempC, int humidity, int stormIndex, String priority) {
        try {
            JSONObject json = new JSONObject();
            json.put("stationId", stationId != null ? stationId : "Q-SENTINEL-NODE-01");
            json.put("timestamp", System.currentTimeMillis());
            json.put("weather", weather != null ? weather : "Clear Sky");
            json.put("tempC", tempC);
            json.put("humidity", humidity);
            json.put("stormIndex", stormIndex);
            json.put("priority", priority != null ? priority : "NORMAL");
            return json.toString(2);
        } catch (Exception e) {
            return "{\"stationId\":\"Q-SENTINEL-NODE-01\",\"weather\":\"Clear Sky\"}";
        }
    }

    public ByteMetrics calculateByteMetrics(String payload) {
        if (payload == null) {
            return new ByteMetrics(0, 0, false, "Empty payload");
        }
        int raw = payload.getBytes(StandardCharsets.UTF_8).length;
        int gzip = computeGzipSize(payload);

        if (gzip > 0 && gzip < raw) {
            int saved = raw - gzip;
            double percent = (saved / (double) raw) * 100.0;
            String note = String.format("GZIP applied (Saved %d B / %.1f%%)", saved, percent);
            return new ByteMetrics(raw, gzip, true, note);
        } else {
            String note = "Raw payload used (GZIP header overhead exceeds payload size)";
            return new ByteMetrics(raw, gzip, false, note);
        }
    }

    private int computeGzipSize(String payload) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             GZIPOutputStream gzos = new GZIPOutputStream(baos)) {
            gzos.write(payload.getBytes(StandardCharsets.UTF_8));
            gzos.finish();
            return baos.toByteArray().length;
        } catch (IOException e) {
            return 0;
        }
    }

    public int getBatteryPercent(Context context) {
        if (context == null) {
            return 100;
        }
        try {
            BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            if (bm != null) {
                int level = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (level > 0) {
                    return level;
                }
            }
            IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent batteryStatus = context.registerReceiver(null, filter);
            if (batteryStatus != null) {
                int level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
                if (level >= 0 && scale > 0) {
                    return (int) ((level / (float) scale) * 100);
                }
            }
        } catch (Exception ignored) {
        }
        return 100;
    }

    public double calculateEstimatedCost(int effectiveBytes) {
        double kb = effectiveBytes / 1024.0;
        double baseRatePerKb = 0.00005;
        double baseOverhead = 0.00010;
        return (kb * baseRatePerKb) + baseOverhead;
    }
}