package com.example.PowerPulse.service;

import com.example.PowerPulse.model.EnergyData;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class EnergyService {

    private final List<EnergyData> history = Collections.synchronizedList(new ArrayList<>());
    private static final int MAX_HISTORY = 100;
    private static final double POWER_THRESHOLD = 1000.0;

    public EnergyData getLatest() {
        if (history.isEmpty()) {
            EnergyData defaultData = new EnergyData(0, 0, 0);
            defaultData.setStatus("NO_DATA");
            return defaultData;
        }
        return history.get(history.size() - 1);
    }

    public List<EnergyData> getHistory() {
        return new ArrayList<>(history);
    }

    public EnergyData addReading(EnergyData data) {
        data.setStatus(data.getPower() > POWER_THRESHOLD ? "ALERT" : "NORMAL");
        history.add(data);
        if (history.size() > MAX_HISTORY) {
            history.remove(0);
        }
        return data;
    }
}
