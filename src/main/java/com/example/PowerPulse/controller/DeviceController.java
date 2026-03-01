package com.example.PowerPulse.controller;

import com.example.PowerPulse.model.DeviceStatus;
import com.example.PowerPulse.service.DeviceService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/device")
@CrossOrigin(origins = "*")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping("/status")
    public DeviceStatus getStatus() {
        return deviceService.getStatus();
    }

    @PostMapping("/led")
    public DeviceStatus setLed(@RequestBody Map<String, Integer> payload) {
        int brightness = payload.getOrDefault("brightness", 0);
        return deviceService.setLedBrightness(brightness);
    }

    @PostMapping("/buzzer")
    public DeviceStatus setBuzzer(@RequestBody Map<String, String> payload) {
        String state = payload.getOrDefault("state", "OFF");
        return deviceService.setBuzzerState(state);
    }

    @PostMapping("/heartbeat")
    public Map<String, String> heartbeat() {
        deviceService.heartbeat();
        return Map.of("status", "ok");
    }
}
