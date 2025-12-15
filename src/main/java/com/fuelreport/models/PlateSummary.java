package com.fuelreport.models;

public class PlateSummary {
    private String plate;
    private String fleet;
    private String fuelType;
    private double totalLiters;
    private double totalKm;
    
    // Extended fields
    private String id;
    private String ownerType;
    private String brand;
    private String vehicleType;
    private String model;
    private String department;

    // Legacy support constructor
    public PlateSummary(String plate, String fleet, String fuelType, double totalLiters, double totalKm) {
        this(plate, fleet, fuelType, totalLiters, totalKm, "", "", "", "", "", "");
    }

    public PlateSummary(String plate, String fleet, String fuelType, double totalLiters, double totalKm,
                        String id, String ownerType, String brand, String vehicleType, String model, String department) {
        this.plate = plate;
        this.fleet = fleet;
        this.fuelType = fuelType;
        this.totalLiters = totalLiters;
        this.totalKm = totalKm;
        
        this.id = id != null ? id : "";
        this.ownerType = ownerType != null ? ownerType : "";
        this.brand = brand != null ? brand : "";
        this.vehicleType = vehicleType != null ? vehicleType : "";
        this.model = model != null ? model : "";
        this.department = department != null ? department : "";
    }

    public String getPlate() { return plate; }
    public String getFleet() { return fleet; }
    public String getFuelType() { return fuelType; }
    public double getTotalLiters() { return totalLiters; }
    public double getTotalKm() { return totalKm; }

    public String getId() { return id; }
    public String getOwnerType() { return ownerType; }
    public String getBrand() { return brand; }
    public String getVehicleType() { return vehicleType; }
    public String getModel() { return model; }
    public String getDepartment() { return department; }

    public double getAverageConsumption() {
        return (totalLiters > 0) ? totalKm / totalLiters : 0.0;
    }
}
