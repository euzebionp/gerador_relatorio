package com.fuelreport.models;

import java.time.LocalDateTime;

public class SupplyRecord {
    private LocalDateTime date;
    private String identification;
    private String fleet;
    private String fuelType;
    private double liters;
    private double kmPrevious;
    private double kmCurrent;

    public SupplyRecord(LocalDateTime date, String identification, String fleet, String fuelType, double liters, double kmPrevious, double kmCurrent) {
        this.date = date;
        this.identification = identification;
        this.fleet = fleet;
        this.fuelType = fuelType;
        this.liters = liters;
        this.kmPrevious = kmPrevious;
        this.kmCurrent = kmCurrent;
    }

    // Getters
    public LocalDateTime getDate() { return date; }
    public String getIdentification() { return identification; }
    public String getFleet() { return fleet; }
    public String getFuelType() { return fuelType; }
    public double getLiters() { return liters; }
    public double getKmPrevious() { return kmPrevious; }
    public double getKmCurrent() { return kmCurrent; }

    // Helpers for display potentially
    public double getKmTraveled() {
        return kmCurrent - kmPrevious;
    }

    public double getConsumption() {
         if (liters == 0) return 0;
         return getKmTraveled() / liters;
    }
    
    @Override
    public String toString() {
        return "SupplyRecord{" +
                "date=" + date +
                ", fleet='" + fleet + '\'' +
                ", fuel='" + fuelType + '\'' +
                ", liters=" + liters +
                '}';
    }
}
