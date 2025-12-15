package com.fuelreport.services;

import com.fuelreport.models.ReportData;
import com.fuelreport.models.PlateSummary;

import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class PdfService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM");

    public void exportToPdf(ReportData data, File outputFile) throws IOException {
        PdfWriter writer = new PdfWriter(outputFile);
        PdfDocument pdf = new PdfDocument(writer);
        pdf.setDefaultPageSize(PageSize.A4.rotate());
        Document document = new Document(pdf);
        document.setMargins(20, 20, 20, 20);

        // --- HEADER ---
        // Using a table for the header to control layout better
        Table headerTable = new Table(UnitValue.createPercentArray(new float[]{1}));
        headerTable.setWidth(UnitValue.createPercentValue(100));

        // Line 1: PREFEITURA...
        // Use a light green background if desired, or just bold. Image has a green bar.
        DeviceRgb greenBar = new DeviceRgb(200, 255, 200); // Approximation
        
        Cell line1 = new Cell().add(new Paragraph("PREFEITURA MUNICIPAL DE NOVA PONTE - MG").setBold().setFontSize(12));
        line1.setBackgroundColor(greenBar);
        line1.setBorder(null);
        headerTable.addCell(line1);
        
        // Line 2: SETOR DE TRANSPORTES
        Cell line2 = new Cell().add(new Paragraph("SETOR DE TRANSPORTES").setBold().setFontSize(10));
        line2.setBorder(null);
        headerTable.addCell(line2);

        // Line 3: RELATÓRIO...
        Cell line3 = new Cell().add(new Paragraph("RELATÓRIO DE CONSUMO DE COMBUSTÍVEL").setBold().setFontSize(10));
        line3.setBorder(null);
        headerTable.addCell(line3);
        
        // Line 4: PERÍODO and TOTAL
        Table periodTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}));
        periodTable.setWidth(UnitValue.createPercentValue(100));
        
        String startStr = data.getStartDate() != null ? data.getStartDate().format(DATE_FMT) : "__/__";
        String endStr = data.getEndDate() != null ? data.getEndDate().format(DATE_FMT) : "__/__";
        String periodText = "PERÍODO : " + startStr + " à " + endStr;
        String totalText = String.format("%.3f lts", data.getTotalLiters());
        
        Cell periodCell = new Cell().add(new Paragraph(periodText).setBold().setFontSize(10));
        periodCell.setBorder(null);
        periodCell.setBackgroundColor(new DeviceRgb(230, 230, 230)); // Light gray
        
        Cell totalCell = new Cell().add(new Paragraph(totalText).setBold().setFontSize(10).setTextAlignment(TextAlignment.RIGHT));
        totalCell.setBorder(null);
        totalCell.setBackgroundColor(new DeviceRgb(230, 230, 230));

        periodTable.addCell(periodCell);
        periodTable.addCell(totalCell);
        
        headerTable.addCell(new Cell().add(periodTable).setBorder(null));

        document.add(headerTable);
        // document.add(new Paragraph("\n")); // Space is handled by table spacing mostly

        // --- MAIN TABLE ---
        // Cols: ID, Tipo (Own), Placa, Frota, Marca, Tipo (Veh), Modelo, Combust, Secretaria, Volume
        // Widths roughly based on image
        float[] colWidths = {6, 8, 8, 5, 10, 10, 15, 10, 15, 8};
        Table table = new Table(UnitValue.createPercentArray(colWidths));
        table.setWidth(UnitValue.createPercentValue(100));
        table.setFontSize(8); 

        // Headers
        String[] headers = {"ID", "Tipo", "Placa", "Frota", "Marca", "Tipo", "Modelo", "Combust", "Secretaria", "Volume"};
        DeviceRgb headerBg = new DeviceRgb(200, 200, 200);
        
        for (String h : headers) {
            table.addHeaderCell(new Cell().add(new Paragraph(h).setBold()).setBackgroundColor(headerBg));
        }

        // Rows
        for (PlateSummary s : data.getPlateSummaries()) {
             table.addCell(checkNull(s.getId()));
             table.addCell(checkNull(s.getOwnerType()));
             table.addCell(checkNull(s.getPlate()));
             table.addCell(checkNull(s.getFleet()));
             table.addCell(checkNull(s.getBrand()));
             table.addCell(checkNull(s.getVehicleType()));
             table.addCell(checkNull(s.getModel()));
             table.addCell(checkNull(s.getFuelType()));
             table.addCell(checkNull(s.getDepartment()));
             table.addCell(String.format("%.3f", s.getTotalLiters()));
        }

        document.add(table);
        
        // Remove old summary sections as they violate "Single Model" requirement or are redundant
        
        document.close();
    }
    
    private String checkNull(String s) {
        return s == null ? "" : s;
    }
}
