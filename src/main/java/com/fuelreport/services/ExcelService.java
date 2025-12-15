package com.fuelreport.services;

import com.fuelreport.models.ReportData;

import org.apache.poi.ss.usermodel.*;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;


public class ExcelService {



    public void exportReport(ReportData data, File templateFile, File outputFile) throws IOException {
        // Copy template to output first
        Files.copy(templateFile.toPath(), outputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        try (FileInputStream fis = new FileInputStream(outputFile);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            int rowIndex = getLastNonEmptyRow(sheet) + 2; // Append after last row + gap

            // Header for new data
            Row headerRow = sheet.createRow(rowIndex++);
            createCell(headerRow, 0, "Placa");
            createCell(headerRow, 1, "Frota");
            createCell(headerRow, 2, "Combustível");
            createCell(headerRow, 3, "Total Litros");
            createCell(headerRow, 4, "Total KM");
            createCell(headerRow, 5, "Média Km/L");

            // Data Rows (Aggregated)
            for (com.fuelreport.models.PlateSummary s : data.getPlateSummaries()) {
                Row row = sheet.createRow(rowIndex++);
                createCell(row, 0, s.getPlate());
                createCell(row, 1, s.getFleet());
                createCell(row, 2, s.getFuelType());
                createCell(row, 3, s.getTotalLiters());
                createCell(row, 4, s.getTotalKm());
                createCell(row, 5, s.getAverageConsumption());
            }
            
            // Summary (General)
            rowIndex += 2;
            Row sumRowHeader = sheet.createRow(rowIndex++);
            createCell(sumRowHeader, 0, "Resumo:");
            
            Row sumRow1 = sheet.createRow(rowIndex++);
            createCell(sumRow1, 0, "Total Litros:");
            createCell(sumRow1, 1, data.getTotalLiters());
            
            Row sumRow2 = sheet.createRow(rowIndex++);
            createCell(sumRow2, 0, "Total KM:");
            createCell(sumRow2, 1, data.getTotalKm());
            
            Row sumRow3 = sheet.createRow(rowIndex++);
            createCell(sumRow3, 0, "Média:");
            createCell(sumRow3, 1, data.getAverageConsumption());

            // Fleet Summary (Append to same sheet)
            rowIndex += 2;
            Row fleetTitleRow = sheet.createRow(rowIndex++);
            createCell(fleetTitleRow, 0, "Resumo por Frota");
            
            Row fHeader = sheet.createRow(rowIndex++);
            createCell(fHeader, 0, "Frota");
            createCell(fHeader, 1, "Total Litros");
            
            for (java.util.Map.Entry<String, Double> entry : data.getFleetLiterSummary().entrySet()) {
                Row r = sheet.createRow(rowIndex++);
                createCell(r, 0, entry.getKey());
                createCell(r, 1, entry.getValue());
            }

            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                workbook.write(fos);
            }
        }
    }

    private void createCell(Row row, int column, Object value) {
        Cell cell = row.createCell(column);
        if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else {
            cell.setCellValue(value.toString());
        }
    }
    
    // Naïve approach to find last row
    private int getLastNonEmptyRow(Sheet sheet) {
        return sheet.getLastRowNum();
    }
}
