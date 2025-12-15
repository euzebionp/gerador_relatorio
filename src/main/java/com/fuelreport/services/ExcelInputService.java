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
            
            Sheet sheet = workbook.getSheetAt(0); // Assume data is in first sheet
            Iterator<Row> rowIterator = sheet.iterator();
            
            // Skip header (assume row 0 is header)
            if (rowIterator.hasNext()) rowIterator.next();
            
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                try {
                    // Assume fixed column order matching CSV:
                    // 0: Data, 1: Identificacao, 2: Frota, 3: Combustivel, 4: Litros, 5: KmAnt, 6: KmAtual
                    
                    LocalDateTime date = getLocalDateTime(row.getCell(0));
                    String identification = getString(row.getCell(1));
                    String fleet = getString(row.getCell(2));
                    String fuel = getString(row.getCell(3));
                    double liters = getDouble(row.getCell(4));
                    double kmPrev = getDouble(row.getCell(5));
                    double kmCurr = getDouble(row.getCell(6));
                    
                    if (date != null) {
                         records.add(new SupplyRecord(date, identification, fleet, fuel, liters, kmPrev, kmCurr));
                    }
                } catch (Exception e) {
                    // Log or skip malformed row
                    System.err.println("Skipping Excel row " + row.getRowNum() + ": " + e.getMessage());
                }
            }
        }
        return records;
    }

    private LocalDateTime getLocalDateTime(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            Date date = cell.getDateCellValue();
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        }
        // Fallback text parsing if needed? For now assume valid dates in Excel type.
        return null;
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
                String val = cell.getStringCellValue().replace(",", "."); // Handle PT-BR comma
                return Double.parseDouble(val);
            } catch (NumberFormatException e) {
                return 0.0;
            }
        }
        return 0.0;
    }
}
