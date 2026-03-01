package com.example.PowerPulse.model;

import java.time.LocalDateTime;

public class TemperatureData {
    private double temperature;
    private double minTemperature;
    private double maxTemperature;
    private String status;
    private boolean sensorOnline;
    private LocalDateTime timestamp;

    public TemperatureData() {
        this.timestamp = LocalDateTime.now();
        this.status = "NORMAL";
        this.sensorOnline = true;
        this.minTemperature = Double.MAX_VALUE;
        this.maxTemperature = Double.MIN_VALUE;
    }

    public TemperatureData(double temperature) {
        this.temperature = temperature;
        this.timestamp = LocalDateTime.now();
        this.sensorOnline = true;
        updateStatus();
    }

    public void updateStatus() {
        if (temperature >= 60) {
            this.status = "OVERHEAT";
        } else if (temperature >= 40) {
            this.status = "WARNING";
        } else {
            this.status = "NORMAL";
        }
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getMinTemperature() {
        return minTemperature;
    }

    public void setMinTemperature(double minTemperature) {
        this.minTemperature = minTemperature;
    }

    public double getMaxTemperature() {
        return maxTemperature;
    }

    public void setMaxTemperature(double maxTemperature) {
        this.maxTemperature = maxTemperature;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isSensorOnline() {
        return sensorOnline;
    }

    public void setSensorOnline(boolean sensorOnline) {
        this.sensorOnline = sensorOnline;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
