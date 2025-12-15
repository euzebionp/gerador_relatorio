package com.fuelreport.services;

import com.fuelreport.models.SupplyRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

public class ExcelInputService {

    public List<SupplyRecord> loadData(Path excelPath) throws IOException {
        List<SupplyRecord> records = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(excelPath.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();
            
            if (!rowIterator.hasNext()) return records;

            // Read Header to map columns
            Row headerRow = rowIterator.next();
            java.util.Map<String, java.util.List<Integer>> colMap = new java.util.HashMap<>();
            
            for (Cell cell : headerRow) {
                String colName = getString(cell).trim();
                colMap.computeIfAbsent(colName.toLowerCase(), k -> new ArrayList<>()).add(cell.getColumnIndex());
            }

            // Identify column indices
            int idxData = getFirstIndex(colMap, "data");
            int idxIdent = getFirstIndex(colMap, "identificacao", "placa");
            int idxFleet = getFirstIndex(colMap, "frota");
            int idxFuel = getFirstIndex(colMap, "combustivel", "combust");
            int idxLiters = getFirstIndex(colMap, "litros", "qt. litros", "volume");
            int idxKmPrev = getFirstIndex(colMap, "km anterior", "km ant");
            int idxKmCurr = getFirstIndex(colMap, "km atual");
            
            // New fields indices
            int idxId = getFirstIndex(colMap, "id");
            int idxBrand = getFirstIndex(colMap, "marca");
            int idxModel = getFirstIndex(colMap, "modelo");
            int idxDept = getFirstIndex(colMap, "secretaria");
            
            // Handle duplicate "Tipo"
            List<Integer> typeIndices = colMap.getOrDefault("tipo", new ArrayList<>());
            int idxOwnerType = (typeIndices.size() > 0) ? typeIndices.get(0) : -1;
            int idxVehicleType = (typeIndices.size() > 1) ? typeIndices.get(1) : -1;

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                try {
                    LocalDateTime date = (idxData != -1) ? getLocalDateTime(row.getCell(idxData)) : null;
                    String identification = (idxIdent != -1) ? getString(row.getCell(idxIdent)) : "";
                    String fleet = (idxFleet != -1) ? getString(row.getCell(idxFleet)) : "";
                    String fuel = (idxFuel != -1) ? getString(row.getCell(idxFuel)) : "";
                    double liters = (idxLiters != -1) ? getDouble(row.getCell(idxLiters)) : 0.0;
                    double kmPrev = (idxKmPrev != -1) ? getDouble(row.getCell(idxKmPrev)) : 0.0;
                    double kmCurr = (idxKmCurr != -1) ? getDouble(row.getCell(idxKmCurr)) : 0.0;

                    String id = (idxId != -1) ? getString(row.getCell(idxId)) : "";
                    String ownerType = (idxOwnerType != -1) ? getString(row.getCell(idxOwnerType)) : "";
                    String brand = (idxBrand != -1) ? getString(row.getCell(idxBrand)) : "";
                    String vehicleType = (idxVehicleType != -1) ? getString(row.getCell(idxVehicleType)) : "";
                    String model = (idxModel != -1) ? getString(row.getCell(idxModel)) : "";
                    String department = (idxDept != -1) ? getString(row.getCell(idxDept)) : "";

                    // If critical data is missing, checking if it's a valid row?
                    // For now, if date is present or identification is present, we consider it valid.
                    // But if usage assumes date is mandatory??
                    // The old code checked if date != null.
                    
                    if (date != null || !identification.isEmpty()) {
                         records.add(new SupplyRecord(date, identification, fleet, fuel, liters, kmPrev, kmCurr,
                                 id, ownerType, brand, vehicleType, model, department));
                    }
                } catch (Exception e) {
                    System.err.println("Skipping Excel row " + row.getRowNum() + ": " + e.getMessage());
                }
            }
        }
        return records;
    }
    
    private int getFirstIndex(java.util.Map<String, java.util.List<Integer>> map, String... keys) {
        for (String key : keys) {
            if (map.containsKey(key)) {
                return map.get(key).get(0);
            }
        }
        return -1;
    }

    private LocalDateTime getLocalDateTime(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            Date date = cell.getDateCellValue();
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        }
        return null; // Simplified
    }
    
    private final DataFormatter formatter = new DataFormatter();

    private String getString(Cell cell) {
        if (cell == null) return "";
        return formatter.formatCellValue(cell);
    }
    
    private double getDouble(Cell cell) {
        if (cell == null) return 0.0;
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        } else if (cell.getCellType() == CellType.STRING) {
            try {
                String val = cell.getStringCellValue().replace(",", "."); 
                return Double.parseDouble(val);
            } catch (NumberFormatException e) {
                return 0.0;
            }
        }
        return 0.0;
    }
}
