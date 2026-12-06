package com.qcloudsentinel.app.engine;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class NetworkHttpSender {

    public static class HttpResponse {
        private final int statusCode;
        private final boolean success;
        private final String message;

        public HttpResponse(int statusCode, boolean success, String message) {
            this.statusCode = statusCode;
            this.success = success;
            this.message = message;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }

    public interface HttpCallback {
        void onResponse(HttpResponse response);
    }

    public static void postPayloadAsync(String jsonPayload, HttpCallback callback) {
        new Thread(() -> {
            HttpResponse result = postPayloadSync(jsonPayload);
            if (callback != null) {
                callback.onResponse(result);
            }
        }).start();
    }

    public static HttpResponse postPayloadSync(String jsonPayload) {
        try {
            URL url = new URL("https://httpbin.org/post");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);
            conn.setDoOutput(true);

            byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(input, 0, input.length);
            }

            int code = conn.getResponseCode();
            StringBuilder responseText = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(
                    code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream(), StandardCharsets.UTF_8))) {
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    responseText.append(responseLine.trim());
                }
            }
            conn.disconnect();

            boolean isSuccess = code >= 200 && code < 300;
            String msg = isSuccess ? "HTTP POST " + code + " OK (httpbin.org)" : "HTTP POST Error " + code;
            return new HttpResponse(code, isSuccess, msg);
        } catch (Exception e) {
            return new HttpResponse(0, false, "Offline/Fallback: " + e.getLocalizedMessage());
        }
    }
}