package com.example.PowerPulse.model;

import java.time.LocalDateTime;

public class DeviceStatus {
    private int ledBrightness;
    private String buzzerState;
    private boolean deviceOnline;
    private LocalDateTime timestamp;
    private LocalDateTime lastHeartbeat;

    public DeviceStatus() {
        this.ledBrightness = 0;
        this.buzzerState = "OFF";
        this.deviceOnline = false;
        this.timestamp = LocalDateTime.now();
    }

    public int getLedBrightness() {
        return ledBrightness;
    }

    public void setLedBrightness(int ledBrightness) {
        this.ledBrightness = ledBrightness;
    }

    public String getBuzzerState() {
        return buzzerState;
    }

    public void setBuzzerState(String buzzerState) {
        this.buzzerState = buzzerState;
    }

    public boolean isDeviceOnline() {
        return deviceOnline;
    }

    public void setDeviceOnline(boolean deviceOnline) {
        this.deviceOnline = deviceOnline;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public LocalDateTime getLastHeartbeat() {
        return lastHeartbeat;
    }

    public void setLastHeartbeat(LocalDateTime lastHeartbeat) {
        this.lastHeartbeat = lastHeartbeat;
    }
}
