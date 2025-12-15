package com.fuelreport.models;

import java.util.List;

public class ReportData {
    private List<SupplyRecord> filteredRecords;
    private double totalLiters;
    private double totalKm;
    private double averageConsumption;
    private java.util.Map<String, Double> fleetLiterSummary;
    private java.util.List<PlateSummary> plateSummaries;

    private java.time.LocalDate startDate;
    private java.time.LocalDate endDate;

    public ReportData(List<SupplyRecord> filteredRecords, double totalLiters, double totalKm, double averageConsumption, java.util.Map<String, Double> fleetLiterSummary, java.util.List<PlateSummary> plateSummaries, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        this.filteredRecords = filteredRecords;
        this.totalLiters = totalLiters;
        this.totalKm = totalKm;
        this.averageConsumption = averageConsumption;
        this.fleetLiterSummary = fleetLiterSummary;
        this.plateSummaries = plateSummaries;
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    // Legacy support
    public ReportData(List<SupplyRecord> filteredRecords, double totalLiters, double totalKm, double averageConsumption, java.util.Map<String, Double> fleetLiterSummary, java.util.List<PlateSummary> plateSummaries) {
        this(filteredRecords, totalLiters, totalKm, averageConsumption, fleetLiterSummary, plateSummaries, null, null);
    }

    public List<SupplyRecord> getFilteredRecords() {
        return filteredRecords;
    }

    public double getTotalLiters() {
        return totalLiters;
    }

    public double getTotalKm() {
        return totalKm;
    }

    public double getAverageConsumption() {
        return averageConsumption;
    }

    public java.util.Map<String, Double> getFleetLiterSummary() {
         return fleetLiterSummary;
    }

    public java.util.List<PlateSummary> getPlateSummaries() {
        return plateSummaries;
    }
    
    public java.time.LocalDate getStartDate() { return startDate; }
    public java.time.LocalDate getEndDate() { return endDate; }

}
