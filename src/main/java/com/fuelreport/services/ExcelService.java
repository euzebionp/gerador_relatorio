package com.fuelreport.services;

import com.fuelreport.models.ReportData;
import com.fuelreport.models.PlateSummary;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.util.CellRangeAddress;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;

public class ExcelService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public void exportReport(ReportData data, File templateFile, File outputFile) throws IOException {
        // Copy template to output first
        Files.copy(templateFile.toPath(), outputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

        try (FileInputStream fis = new FileInputStream(outputFile);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            
            // Create Styles
            CellStyle boldStyle = workbook.createCellStyle();
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            boldStyle.setFont(boldFont);
            
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.cloneStyleFrom(boldStyle);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            
            CellStyle dateHeaderStyle = workbook.createCellStyle();
            dateHeaderStyle.cloneStyleFrom(boldStyle);
            dateHeaderStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex()); // Approximation
            dateHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            int rowIndex = 0;

            // --- HEADER ---
            // Line 1: PREFEITURA
            Row row1 = getOrCreateRow(sheet, rowIndex++);
            createCell(row1, 0, "PREFEITURA MUNICIPAL DE NOVA PONTE - MG", boldStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 9)); // Merge across columns

            // Line 2: SETOR
            Row row2 = getOrCreateRow(sheet, rowIndex++);
            createCell(row2, 0, "SETOR DE TRANSPORTES", boldStyle);
             sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 9));

            // Line 3: RELATORIO
            Row row3 = getOrCreateRow(sheet, rowIndex++);
            createCell(row3, 0, "RELATÓRIO DE CONSUMO DE COMBUSTÍVEL", boldStyle);
             sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, 9));

            // Line 4: PERIODO
            Row row4 = getOrCreateRow(sheet, rowIndex++);
            String startStr = data.getStartDate() != null ? data.getStartDate().format(DATE_FMT) : "__/__/__";
            String endStr = data.getEndDate() != null ? data.getEndDate().format(DATE_FMT) : "__/__/__";
            String totalStr = String.format("%.3f lts", data.getTotalLiters());
            
            createCell(row4, 0, "PERÍODO : " + startStr + " à " + endStr, boldStyle);
            createCell(row4, 8, totalStr, boldStyle); // Place total further right
            // Maybe merge period part?
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 4));

            rowIndex++; // Gap

            // --- TABLE HEADER ---
            Row headerRow = getOrCreateRow(sheet, rowIndex++);
            String[] headers = {"ID", "Tipo", "Placa", "Frota", "Marca", "Tipo", "Modelo", "Combust", "Secretaria", "Volume"};
            for (int i = 0; i < headers.length; i++) {
                createCell(headerRow, i, headers[i], headerStyle);
            }

            // --- DATA ROWS ---
            for (PlateSummary s : data.getPlateSummaries()) {
                Row row = getOrCreateRow(sheet, rowIndex++);
                createCell(row, 0, checkNull(s.getId()));
                createCell(row, 1, checkNull(s.getOwnerType()));
                createCell(row, 2, checkNull(s.getPlate()));
                createCell(row, 3, checkNull(s.getFleet()));
                createCell(row, 4, checkNull(s.getBrand()));
                createCell(row, 5, checkNull(s.getVehicleType()));
                createCell(row, 6, checkNull(s.getModel()));
                createCell(row, 7, checkNull(s.getFuelType()));
                createCell(row, 8, checkNull(s.getDepartment()));
                createCell(row, 9, s.getTotalLiters()); // Numeric
            }
            
            // Auto size columns (optional, can be slow)
            for(int i=0; i<headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                workbook.write(fos);
            }
        }
    }

    private Row getOrCreateRow(Sheet sheet, int index) {
        Row row = sheet.getRow(index);
        return row != null ? row : sheet.createRow(index);
    }

    private void createCell(Row row, int column, Object value) {
        createCell(row, column, value, null);
    }

    private void createCell(Row row, int column, Object value, CellStyle style) {
        Cell cell = row.createCell(column);
        if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else {
            cell.setCellValue(value.toString());
        }
        if (style != null) {
            cell.setCellStyle(style);
        }
    }
    
    private String checkNull(String s) {
        return s == null ? "" : s;
    }
}
