package com.example.PowerPulse.controller;

import com.example.PowerPulse.model.EnergyData;
import com.example.PowerPulse.service.EnergyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/energy")
@CrossOrigin(origins = "*")
public class EnergyController {

    private final EnergyService energyService;

    public EnergyController(EnergyService energyService) {
        this.energyService = energyService;
    }

    @GetMapping("/latest")
    public EnergyData getLatest() {
        return energyService.getLatest();
    }

    @GetMapping("/history")
    public List<EnergyData> getHistory() {
        return energyService.getHistory();
    }

    @PostMapping("/data")
    public EnergyData addReading(@RequestBody EnergyData data) {
        return energyService.addReading(data);
    }
}
