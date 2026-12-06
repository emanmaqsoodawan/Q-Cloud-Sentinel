package com.qcloudsentinel.app.engine;

public class WeatherEngine {

    public static class WeatherData {
        private String presetName;
        private int tempC;
        private int humidity;
        private int stormIndex;
        private int autoAtmosphericNoise;

        public WeatherData(String presetName, int tempC, int humidity, int stormIndex, int autoAtmosphericNoise) {
            this.presetName = presetName;
            this.tempC = tempC;
            this.humidity = humidity;
            this.stormIndex = stormIndex;
            this.autoAtmosphericNoise = autoAtmosphericNoise;
        }

        public String getPresetName() {
            return presetName;
        }

        public void setPresetName(String presetName) {
            this.presetName = presetName;
        }

        public int getTempC() {
            return tempC;
        }

        public void setTempC(int tempC) {
            this.tempC = tempC;
        }

        public int getHumidity() {
            return humidity;
        }

        public void setHumidity(int humidity) {
            this.humidity = humidity;
        }

        public int getStormIndex() {
            return stormIndex;
        }

        public void setStormIndex(int stormIndex) {
            this.stormIndex = stormIndex;
        }

        public int getAutoAtmosphericNoise() {
            return autoAtmosphericNoise;
        }

        public void setAutoAtmosphericNoise(int autoAtmosphericNoise) {
            this.autoAtmosphericNoise = autoAtmosphericNoise;
        }
    }

    public static WeatherData getPreset(String name) {
        if ("Haze/Heat".equalsIgnoreCase(name)) {
            return new WeatherData("Haze/Heat", 38, 65, 3, 8);
        } else if ("Heavy Rain".equalsIgnoreCase(name)) {
            return new WeatherData("Heavy Rain", 18, 90, 6, 16);
        } else if ("Thunderstorm".equalsIgnoreCase(name)) {
            return new WeatherData("Thunderstorm", 14, 98, 9, 28);
        } else {
            return new WeatherData("Clear Sky", 22, 45, 0, 2);
        }
    }
}