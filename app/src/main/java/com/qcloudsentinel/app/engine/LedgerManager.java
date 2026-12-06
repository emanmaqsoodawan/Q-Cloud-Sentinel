package com.qcloudsentinel.app.engine;

import com.qcloudsentinel.app.model.TransmissionRecord;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

public class LedgerManager {

    public static final String GENESIS_HASH = "0000000000000000000000000000000000000000000000000000000000000000";

    public static class ValidationResult {
        private final boolean valid;
        private final int totalChecked;
        private final long brokenId;
        private final String message;

        public ValidationResult(boolean valid, int totalChecked, long brokenId, String message) {
            this.valid = valid;
            this.totalChecked = totalChecked;
            this.brokenId = brokenId;
            this.message = message;
        }

        public boolean isValid() {
            return valid;
        }

        public int getTotalChecked() {
            return totalChecked;
        }

        public long getBrokenId() {
            return brokenId;
        }

        public String getMessage() {
            return message;
        }
    }

    public String computeRecordHash(String prevHash, long id, String payloadText, String region, String status, long timestamp) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String raw = (prevHash != null ? prevHash : GENESIS_HASH) + "|" + id + "|" + payloadText + "|" + region + "|" + status + "|" + timestamp;
            byte[] hashBytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    sb.append('0');
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return "HASH_ERROR";
        }
    }

    public ValidationResult verifyLedgerChain(List<TransmissionRecord> records) {
        if (records == null || records.isEmpty()) {
            return new ValidationResult(true, 0, -1, "Ledger is empty. Cryptographic continuity verified.");
        }

        String expectedPrevHash = GENESIS_HASH;

        for (int i = 0; i < records.size(); i++) {
            TransmissionRecord record = records.get(i);
            String actualPrev = record.getPrevHash();

            if (actualPrev == null || !actualPrev.equalsIgnoreCase(expectedPrevHash)) {
                return new ValidationResult(false, records.size(), record.getId(),
                        "CHAIN BROKEN at Record #" + record.getId() + "! PrevHash mismatch.");
            }

            String recomputedHash = computeRecordHash(
                    actualPrev, record.getId(), record.getPayloadText(),
                    record.getSelectedRegion(), record.getSyncStatus(), record.getTimestamp()
            );

            if (record.getCurrentHash() == null || !record.getCurrentHash().equalsIgnoreCase(recomputedHash)) {
                return new ValidationResult(false, records.size(), record.getId(),
                        "CHAIN BROKEN at Record #" + record.getId() + "! Content Hash mismatch.");
            }

            expectedPrevHash = record.getCurrentHash();
        }

        return new ValidationResult(true, records.size(), -1,
                "LEDGER VALID: Hash-chain continuity verified across all " + records.size() + " audit records.");
    }
}