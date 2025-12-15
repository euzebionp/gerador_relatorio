package com.fuelreport.models;

import java.time.LocalDateTime;

public class SupplyRecord {
    private LocalDateTime date;
    private String identification; // Placa (usually)
    private String fleet;
    private String fuelType;
    private double liters;
    private double kmPrevious;
    private double kmCurrent;
    
    // New fields for extended layout
    private String id;
    private String ownerType; // Tipo (Proprio/Terceiro/etc)
    private String brand; // Marca
    private String vehicleType; // Tipo de veiculo (Carro, Caminhao, etc)
    private String model; // Modelo
    private String department; // Secretaria

    public SupplyRecord(LocalDateTime date, String identification, String fleet, String fuelType, double liters, double kmPrevious, double kmCurrent,
                        String id, String ownerType, String brand, String vehicleType, String model, String department) {
        this.date = date;
        this.identification = identification;
        this.fleet = fleet;
        this.fuelType = fuelType;
        this.liters = liters;
        this.kmPrevious = kmPrevious;
        this.kmCurrent = kmCurrent;
        
        this.id = id != null ? id : "";
        this.ownerType = ownerType != null ? ownerType : "";
        this.brand = brand != null ? brand : "";
        this.vehicleType = vehicleType != null ? vehicleType : "";
        this.model = model != null ? model : "";
        this.department = department != null ? department : "";
    }
    
    // Legacy constructor compatibility (sets new fields to empty)
    public SupplyRecord(LocalDateTime date, String identification, String fleet, String fuelType, double liters, double kmPrevious, double kmCurrent) {
        this(date, identification, fleet, fuelType, liters, kmPrevious, kmCurrent, "", "", "", "", "", "");
    }

    // Getters
    public LocalDateTime getDate() { return date; }
    public String getIdentification() { return identification; }
    public String getFleet() { return fleet; }
    public String getFuelType() { return fuelType; }
    public double getLiters() { return liters; }
    public double getKmPrevious() { return kmPrevious; }
    public double getKmCurrent() { return kmCurrent; }

    public String getId() { return id; }
    public String getOwnerType() { return ownerType; }
    public String getBrand() { return brand; }
    public String getVehicleType() { return vehicleType; }
    public String getModel() { return model; }
    public String getDepartment() { return department; }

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
