package com.fuelreport.services;

import com.fuelreport.models.SupplyRecord;
import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CsvService {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat NUMBER_FORMAT = NumberFormat.getInstance(Locale.of("pt", "BR"));

    public List<SupplyRecord> loadData(Path csvPath) throws IOException, CsvValidationException {
        List<SupplyRecord> records = new ArrayList<>();

        try (FileReader fileReader = new FileReader(csvPath.toFile(), StandardCharsets.UTF_8);
             CSVReader csvReader = new CSVReaderBuilder(fileReader)
                     .withCSVParser(new CSVParserBuilder().withSeparator(';').build()) // Assuming semi-colon separator based on Brazil standard for CSVs usually, though standard CSV is comma. Let's check user file content again or try to detect.
                     // Looking at file content view: 1: Data;Identificacao;Frota;... -> It IS semi-colon separated.
                     .withSkipLines(1) // Header
                     .build()) {

            String[] line;
            while ((line = csvReader.readNext()) != null) {
                // Mapping: 0=Data, 1=Identif, 2=Frota, 3=Combust, 4=QtLitros, 5=KmAnt, 6=KmAtual
                if (line.length < 7) continue;

                try {
                    LocalDateTime date = LocalDateTime.parse(line[0], DATE_FORMATTER);
                    String identification = line[1];
                    String fleet = line[2];
                    String fuel = line[3];
                                        
                    double liters = parseDouble(line[4]);
                    double kmPrev = parseDouble(line[5]);
                    double kmCurr = parseDouble(line[6]);

                    records.add(new SupplyRecord(date, identification, fleet, fuel, liters, kmPrev, kmCurr));
                } catch (Exception e) {
                    System.err.println("Error parsing line: " + String.join(";", line) + " - " + e.getMessage());
                    // Continue to next line
                }
            }
        }
        return records;
    }

    private double parseDouble(String value) throws ParseException {
        if (value == null || value.trim().isEmpty()) return 0.0;
        return NUMBER_FORMAT.parse(value.trim()).doubleValue();
    }
}
