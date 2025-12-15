package com.fuelreport;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileInputStream;
import java.io.File;

public class HeaderInspector {
    public static void main(String[] args) {
        File file = new File("relatorio combustivel_dies_0412.xlsx");
        if (!file.exists()) {
            System.out.println("File not found: " + file.getAbsolutePath());
            return;
        }

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            Row row = sheet.getRow(0);
            if (row == null) {
                System.out.println("Row 0 is empty");
                return;
            }

            System.out.println("Header Columns:");
            for (Cell cell : row) {
                 System.out.print("[" + cell.getColumnIndex() + ": " + cell.toString() + "] ");
            }
            System.out.println();
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
