package com.example.PowerPulse.service;

import com.example.PowerPulse.model.TemperatureData;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class TemperatureService {

    private final List<TemperatureData> history = Collections.synchronizedList(new ArrayList<>());
    private static final int MAX_HISTORY = 100;
    private double minRecorded = Double.MAX_VALUE;
    private double maxRecorded = Double.MIN_VALUE;

    public TemperatureData getLatest() {
        if (history.isEmpty()) {
            TemperatureData defaultData = new TemperatureData();
            defaultData.setTemperature(0);
            defaultData.setStatus("NO_DATA");
            defaultData.setSensorOnline(false);
            defaultData.setMinTemperature(0);
            defaultData.setMaxTemperature(0);
            return defaultData;
        }
        TemperatureData latest = history.get(history.size() - 1);
        latest.setMinTemperature(minRecorded);
        latest.setMaxTemperature(maxRecorded);
        return latest;
    }

    public List<TemperatureData> getHistory() {
        return new ArrayList<>(history);
    }

    public TemperatureData addReading(TemperatureData data) {
        data.updateStatus();
        data.setSensorOnline(true);

        if (data.getTemperature() < minRecorded) {
            minRecorded = data.getTemperature();
        }
        if (data.getTemperature() > maxRecorded) {
            maxRecorded = data.getTemperature();
        }
        data.setMinTemperature(minRecorded);
        data.setMaxTemperature(maxRecorded);

        history.add(data);
        if (history.size() > MAX_HISTORY) {
            history.remove(0);
        }
        return data;
    }
}
