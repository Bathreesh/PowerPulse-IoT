package com.example.PowerPulse.model;

import java.time.LocalDateTime;

public class EnergyData {
    private double voltage;
    private double current;
    private double power;
    private String status;
    private LocalDateTime timestamp;

    public EnergyData() {
        this.timestamp = LocalDateTime.now();
        this.status = "NORMAL";
    }

    public EnergyData(double voltage, double current, double power) {
        this.voltage = voltage;
        this.current = current;
        this.power = power;
        this.timestamp = LocalDateTime.now();
        this.status = power > 1000 ? "ALERT" : "NORMAL";
    }

    public double getVoltage() {
        return voltage;
    }

    public void setVoltage(double voltage) {
        this.voltage = voltage;
    }

    public double getCurrent() {
        return current;
    }

    public void setCurrent(double current) {
        this.current = current;
    }

    public double getPower() {
        return power;
    }

    public void setPower(double power) {
        this.power = power;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
