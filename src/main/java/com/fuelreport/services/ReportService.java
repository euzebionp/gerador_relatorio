package com.fuelreport.services;

import com.fuelreport.models.ReportData;
import com.fuelreport.models.SupplyRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ReportService {

    public ReportData generateReport(List<SupplyRecord> allRecords, LocalDate startDate, LocalDate endDate, String fuelType, String fleetFilter) {
        List<SupplyRecord> filtered = allRecords.stream()
                .filter(r -> {
                    // Date Filter
                    LocalDate recordDate = r.getDate().toLocalDate();
                    boolean dateMatch = (startDate == null || !recordDate.isBefore(startDate)) &&
                                        (endDate == null || !recordDate.isAfter(endDate));
                    
                    // Fuel Filter
                    boolean fuelMatch = fuelType == null || fuelType.isEmpty() || r.getFuelType().toLowerCase().contains(fuelType.toLowerCase());

                    // Fleet Filter
                    boolean fleetMatch = fleetFilter == null || fleetFilter.isEmpty() || r.getFleet().equalsIgnoreCase(fleetFilter);

                    return dateMatch && fuelMatch && fleetMatch;
                })
                .collect(Collectors.toList());

        double totalLiters = 0;
        double totalKm = 0;

        for (SupplyRecord r : filtered) {
            totalLiters += r.getLiters();
            totalKm += r.getKmTraveled();
        }

        double avgConsumption = (totalLiters > 0) ? totalKm / totalLiters : 0.0;

        java.util.Map<String, Double> fleetSummary = filtered.stream()
            .collect(Collectors.groupingBy(SupplyRecord::getFleet, Collectors.summingDouble(SupplyRecord::getLiters)));

        java.util.Map<String, com.fuelreport.models.PlateSummary> summaryMap = new java.util.HashMap<>();
        
        for (SupplyRecord r : filtered) {
            String plate = r.getIdentification();
            String fleet = r.getFleet();
            // Create a composite key or just nested map? Composite key string is easiest.
            String key = plate + "||" + fleet; 
            
            summaryMap.compute(key, (k, v) -> {
                if (v == null) {
                    return new com.fuelreport.models.PlateSummary(
                        plate, 
                        fleet, 
                        r.getFuelType(), 
                        r.getLiters(), 
                        r.getKmTraveled(),
                        r.getId(),
                        r.getOwnerType(),
                        r.getBrand(),
                        r.getVehicleType(),
                        r.getModel(),
                        r.getDepartment()
                    );
                } else {
                    return new com.fuelreport.models.PlateSummary(
                        plate,
                        fleet,
                        v.getFuelType(), 
                        v.getTotalLiters() + r.getLiters(),
                        v.getTotalKm() + r.getKmTraveled(),
                        // Keep existing metadata or update if empty? First record wins for now.
                        v.getId(),
                        v.getOwnerType(),
                        v.getBrand(),
                        v.getVehicleType(),
                        v.getModel(),
                        v.getDepartment()
                    );
                }
            });
        }
        
        java.util.List<com.fuelreport.models.PlateSummary> plateSummaries = new java.util.ArrayList<>(summaryMap.values());
        plateSummaries.sort(java.util.Comparator.comparing(com.fuelreport.models.PlateSummary::getPlate));

        return new ReportData(filtered, totalLiters, totalKm, avgConsumption, fleetSummary, plateSummaries, startDate, endDate);
    }
}
