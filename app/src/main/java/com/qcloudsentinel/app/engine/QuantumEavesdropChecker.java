package com.qcloudsentinel.app.engine;

import java.util.Random;
import java.util.UUID;

public class QuantumEavesdropChecker {

    public static class QberResult {
        private final double qberPercent;
        private final boolean channelSafe;
        private final double thresholdUsed;
        private final int totalPulses;
        private final int siftedBits;
        private final int errorCount;
        private final String activeKeyId;

        public QberResult(double qberPercent, boolean channelSafe, double thresholdUsed,
                          int totalPulses, int siftedBits, int errorCount, String activeKeyId) {
            this.qberPercent = qberPercent;
            this.channelSafe = channelSafe;
            this.thresholdUsed = thresholdUsed;
            this.totalPulses = totalPulses;
            this.siftedBits = siftedBits;
            this.errorCount = errorCount;
            this.activeKeyId = activeKeyId;
        }

        public double getQberPercent() {
            return qberPercent;
        }

        public boolean isChannelSafe() {
            return channelSafe;
        }

        public double getThresholdUsed() {
            return thresholdUsed;
        }

        public int getTotalPulses() {
            return totalPulses;
        }

        public int getSiftedBits() {
            return siftedBits;
        }

        public int getErrorCount() {
            return errorCount;
        }

        public String getActiveKeyId() {
            return activeKeyId;
        }
    }

    private final Random random = new Random();

    public QberResult runCheck(boolean evePresent, int weatherAutoNoise, int manualNoise, String priority, String keyId) {
        int totalPulses = 200;
        int[] aliceBits = new int[totalPulses];
        int[] aliceBases = new int[totalPulses];
        int[] bobBases = new int[totalPulses];
        int[] bobBits = new int[totalPulses];

        int combinedNoise = Math.min(weatherAutoNoise + manualNoise, 50);

        for (int i = 0; i < totalPulses; i++) {
            aliceBits[i] = random.nextInt(2);
            aliceBases[i] = random.nextInt(2);
            bobBases[i] = random.nextInt(2);

            int photonState = aliceBits[i];
            int photonBasis = aliceBases[i];

            if (evePresent) {
                int eveBasis = random.nextInt(2);
                if (eveBasis != photonBasis) {
                    photonState = random.nextInt(2);
                    photonBasis = eveBasis;
                }
            }

            if (random.nextInt(100) < combinedNoise) {
                photonState = 1 - photonState;
            }

            if (bobBases[i] == photonBasis) {
                bobBits[i] = photonState;
            } else {
                bobBits[i] = random.nextInt(2);
            }
        }

        int siftedBits = 0;
        int errorCount = 0;

        for (int i = 0; i < totalPulses; i++) {
            if (aliceBases[i] == bobBases[i]) {
                siftedBits++;
                if (aliceBits[i] != bobBits[i]) {
                    errorCount++;
                }
            }
        }

        double qber = (siftedBits > 0) ? ((double) errorCount / siftedBits) * 100.0 : 0.0;
        double threshold = "HIGH".equalsIgnoreCase(priority) ? 8.0 : 11.0;
        boolean channelSafe = qber <= threshold;

        String currentKey = (keyId != null && !keyId.isEmpty()) ? keyId : "QK-" + UUID.randomUUID().toString().substring(0, 8);

        return new QberResult(qber, channelSafe, threshold, totalPulses, siftedBits, errorCount, currentKey);
    }
}