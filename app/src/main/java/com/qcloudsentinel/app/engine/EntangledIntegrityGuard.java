package com.qcloudsentinel.app.engine;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EntangledIntegrityGuard {

    public String generateEntangledSignature(String payload, String region, long timestamp) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String rawInput = payload + "|" + region + "|" + timestamp + "|ENTANGLED_QUANTUM_KEY";
            byte[] hash = digest.digest(rawInput.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return "HASH_COMPROMISED";
        }
    }

    public boolean verifyIntegrity(String payload, String region, long timestamp, String expectedSignature) {
        if (expectedSignature == null || expectedSignature.isEmpty()) {
            return false;
        }
        String calculated = generateEntangledSignature(payload, region, timestamp);
        return calculated.equalsIgnoreCase(expectedSignature);
    }

    public String simulateTamper(String payload) {
        if (payload == null || payload.isEmpty()) {
            return "TAMPERED_PAYLOAD_DATA";
        }
        char[] chars = payload.toCharArray();
        if (chars[0] == 'X') {
            chars[0] = 'Y';
        } else {
            chars[0] = 'X';
        }
        return new String(chars);
    }
}