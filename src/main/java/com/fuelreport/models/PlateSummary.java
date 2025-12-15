package com.fuelreport.models;

public class PlateSummary {
    private String plate;
    private String fleet;
    private String fuelType;
    private double totalLiters;
    private double totalKm;

    public PlateSummary(String plate, String fleet, String fuelType, double totalLiters, double totalKm) {
        this.plate = plate;
        this.fleet = fleet;
        this.fuelType = fuelType;
        this.totalLiters = totalLiters;
        this.totalKm = totalKm;
    }

    public String getPlate() { return plate; }
    public String getFleet() { return fleet; }
    public String getFuelType() { return fuelType; }
    public double getTotalLiters() { return totalLiters; }
    public double getTotalKm() { return totalKm; }

    public double getAverageConsumption() {
        return (totalLiters > 0) ? totalKm / totalLiters : 0.0;
    }
}
