package com.example.PowerPulse.controller;

import com.example.PowerPulse.model.TemperatureData;
import com.example.PowerPulse.service.TemperatureService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/temperature")
@CrossOrigin(origins = "*")
public class TemperatureController {

    private final TemperatureService temperatureService;

    public TemperatureController(TemperatureService temperatureService) {
        this.temperatureService = temperatureService;
    }

    @GetMapping("/latest")
    public TemperatureData getLatest() {
        return temperatureService.getLatest();
    }

    @GetMapping("/history")
    public List<TemperatureData> getHistory() {
        return temperatureService.getHistory();
    }

    @PostMapping("/data")
    public TemperatureData addReading(@RequestBody TemperatureData data) {
        return temperatureService.addReading(data);
    }
}
