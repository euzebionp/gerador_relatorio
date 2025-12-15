package com.fuelreport.services;

import com.fuelreport.models.ReportData;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;

import com.itextpdf.layout.properties.UnitValue;

import java.io.File;
import java.io.IOException;


public class PdfService {



    public void exportToPdf(ReportData data, File outputFile) throws IOException {
        PdfWriter writer = new PdfWriter(outputFile);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        document.add(new Paragraph("Relatório de Abastecimento").setBold().setFontSize(18));
        
        // Summary
        document.add(new Paragraph("Resumo:"));
        document.add(new Paragraph(String.format("Total Litros: %.2f", data.getTotalLiters())));
        document.add(new Paragraph(String.format("Total KM: %.2f", data.getTotalKm())));
        document.add(new Paragraph(String.format("Média: %.2f km/L", data.getAverageConsumption())));
        document.add(new Paragraph("\n"));

        // Table
        Table table = new Table(UnitValue.createPercentArray(new float[]{2, 2, 3, 2, 2, 2}));
        table.setWidth(UnitValue.createPercentValue(100));

        // Header
        table.addHeaderCell("Placa");
        table.addHeaderCell("Frota");
        table.addHeaderCell("Combustível");
        table.addHeaderCell("Total Litros");
        table.addHeaderCell("Total Km");
        table.addHeaderCell("Média Km/L");

        // Rows
        for (com.fuelreport.models.PlateSummary s : data.getPlateSummaries()) {
             table.addCell(s.getPlate());
             table.addCell(s.getFleet());
             table.addCell(s.getFuelType());
             table.addCell(String.format("%.2f", s.getTotalLiters()));
             table.addCell(String.format("%.2f", s.getTotalKm()));
             table.addCell(String.format("%.2f", s.getAverageConsumption()));
        }

        document.add(table);
        
        document.add(new Paragraph("\n"));
        document.add(new Paragraph("Resumo por Frota").setBold().setFontSize(14));
        
        Table fleetTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}));
        fleetTable.setWidth(UnitValue.createPercentValue(50));
        fleetTable.addHeaderCell("Frota");
        fleetTable.addHeaderCell("Total Litros");
        
        for (java.util.Map.Entry<String, Double> entry : data.getFleetLiterSummary().entrySet()) {
            fleetTable.addCell(entry.getKey());
            fleetTable.addCell(String.format("%.2f", entry.getValue()));
        }
        
        document.add(fleetTable);

        document.close();
    }
}
