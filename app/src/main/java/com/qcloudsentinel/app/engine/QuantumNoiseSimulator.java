package com.qcloudsentinel.app.engine;

import java.util.Random;

public class QuantumNoiseSimulator {

    private final Random random = new Random();

    public double calculateAdjustedQber(double baseQber, int noisePercentage) {
        double noiseEffect = (noisePercentage / 100.0) * (15.0 + random.nextDouble() * 10.0);
        double total = baseQber + noiseEffect;
        return Math.min(total, 50.0);
    }

    public String applyNoiseToPayload(String payload, int noisePercentage) {
        if (noisePercentage <= 0 || payload == null || payload.isEmpty()) {
            return payload;
        }

        char[] chars = payload.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            if (random.nextInt(100) < noisePercentage) {
                chars[i] = (char) (chars[i] ^ (1 << random.nextInt(4)));
            }
        }
        return new String(chars);
    }
}