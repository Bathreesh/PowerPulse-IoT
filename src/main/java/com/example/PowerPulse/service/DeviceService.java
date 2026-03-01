package com.example.PowerPulse.service;

import com.example.PowerPulse.model.DeviceStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class DeviceService {

    private final DeviceStatus status = new DeviceStatus();
    private static final long HEARTBEAT_TIMEOUT_SECONDS = 10;

    public DeviceStatus getStatus() {
        checkOnlineStatus();
        status.setTimestamp(LocalDateTime.now());
        return status;
    }

    public DeviceStatus setLedBrightness(int brightness) {
        brightness = Math.max(0, Math.min(1023, brightness));
        status.setLedBrightness(brightness);
        status.setTimestamp(LocalDateTime.now());
        return status;
    }

    public DeviceStatus setBuzzerState(String state) {
        status.setBuzzerState(state.toUpperCase());
        status.setTimestamp(LocalDateTime.now());
        return status;
    }

    public void heartbeat() {
        status.setLastHeartbeat(LocalDateTime.now());
        status.setDeviceOnline(true);
    }

    private void checkOnlineStatus() {
        if (status.getLastHeartbeat() == null) {
            status.setDeviceOnline(false);
            return;
        }
        long seconds = ChronoUnit.SECONDS.between(status.getLastHeartbeat(), LocalDateTime.now());
        status.setDeviceOnline(seconds < HEARTBEAT_TIMEOUT_SECONDS);
    }
}
