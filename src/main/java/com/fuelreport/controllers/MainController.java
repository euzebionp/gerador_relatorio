package com.fuelreport.controllers;

import com.fuelreport.models.ReportData;
import com.fuelreport.models.SupplyRecord;
import com.fuelreport.services.CsvService;
import com.fuelreport.services.ExcelInputService;
import com.fuelreport.services.ExcelService;
import com.fuelreport.services.PdfService;
import com.fuelreport.services.ReportService;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private ComboBox<String> fuelComboBox;
    @FXML private TextField fleetFilterField;
    @FXML private Label statusLabel;
    
    @FXML private TableView<SupplyRecord> recordsTable;
    @FXML private TableColumn<SupplyRecord, String> colDate;
    @FXML private TableColumn<SupplyRecord, String> colIdentification;
    @FXML private TableColumn<SupplyRecord, String> colFleet;
    @FXML private TableColumn<SupplyRecord, String> colFuel;
    @FXML private TableColumn<SupplyRecord, Double> colLiters;
    @FXML private TableColumn<SupplyRecord, Double> colKmPrev;
    @FXML private TableColumn<SupplyRecord, Double> colKmCurr;
    @FXML private TableColumn<SupplyRecord, Double> colDiffKm;

    @FXML private Label totalLitersLabel;
    @FXML private Label totalKmLabel;
    @FXML private Label avgConsumptionLabel;
    
    @FXML private Button btnExportExcel;
    @FXML private Button btnExportPdf;

    private final CsvService csvService = new CsvService();
    private final ExcelInputService excelInputService = new com.fuelreport.services.ExcelInputService();
    private final ReportService reportService = new ReportService();
    private final ExcelService excelService = new ExcelService();
    private final PdfService pdfService = new PdfService();
    private List<SupplyRecord> allRecords;
    private ReportData currentReportData;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        fuelComboBox.setItems(FXCollections.observableArrayList("DIESEL", "GASOLINA"));
        
        loadInitialData(); 
    }
    
    private void setupTable() {
        colDate.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDate().format(DATE_FMT)));
        colIdentification.setCellValueFactory(new PropertyValueFactory<>("identification"));
        colFleet.setCellValueFactory(new PropertyValueFactory<>("fleet"));
        colFuel.setCellValueFactory(new PropertyValueFactory<>("fuelType"));
        colLiters.setCellValueFactory(new PropertyValueFactory<>("liters"));
        colKmPrev.setCellValueFactory(new PropertyValueFactory<>("kmPrevious"));
        colKmCurr.setCellValueFactory(new PropertyValueFactory<>("kmCurrent"));
        
        colDiffKm.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getKmTraveled()).asObject());
    }


    private void loadInitialData() {
        File defaultFile = new File("visaoCompletaAbastecimento.csv");
        if (defaultFile.exists()) {
            loadDataFromFile(defaultFile);
        } else {
            statusLabel.setText("Arquivo padrão não encontrado. Por favor carregar manualmente.");
        }
    }
    
    private void loadDataFromFile(File file) {
        try {
            if (file.getName().toLowerCase().endsWith(".csv")) {
                allRecords = csvService.loadData(file.toPath());
            } else if (file.getName().toLowerCase().endsWith(".xlsx")) {
                allRecords = excelInputService.loadData(file.toPath());
            } else {
                statusLabel.setText("Formato não suportado: " + file.getName());
                return;
            }
            statusLabel.setText("Dados carregados: " + allRecords.size() + " registros de " + file.getName());
            
            // Auto refresh table if filter is active, or clear filter? Let's just show all.
            recordsTable.setItems(FXCollections.observableArrayList(allRecords));
            
        } catch (Exception e) {
            statusLabel.setText("Erro ao carregar arquivo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLoadFile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecionar Arquivo de Dados");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Planilhas", "*.csv", "*.xlsx"),
                new FileChooser.ExtensionFilter("Todos", "*.*")
        );
        File file = fileChooser.showOpenDialog(getWindow());
        if (file != null) {
            loadDataFromFile(file);
        }
    }

    @FXML
    private void handleGenerateReport(ActionEvent event) {
        if (allRecords == null) {
            statusLabel.setText("Nenhum dado carregado.");
            return;
        }

        currentReportData = reportService.generateReport(
                allRecords,
                startDatePicker.getValue(),
                endDatePicker.getValue(),
                fuelComboBox.getValue(),
                fleetFilterField.getText()
        );

        // Update UI
        recordsTable.setItems(FXCollections.observableArrayList(currentReportData.getFilteredRecords()));
        
        totalLitersLabel.setText(String.format("%.2f", currentReportData.getTotalLiters()));
        totalKmLabel.setText(String.format("%.2f", currentReportData.getTotalKm()));
        avgConsumptionLabel.setText(String.format("%.2f km/L", currentReportData.getAverageConsumption()));
        
        btnExportExcel.setDisable(false);
        btnExportPdf.setDisable(false);
        
        statusLabel.setText("Relatório gerado com " + currentReportData.getFilteredRecords().size() + " registros.");
    }

    @FXML
    private void handleClearFilters(ActionEvent event) {
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
        fuelComboBox.setValue(null);
        fleetFilterField.setText("");
        handleGenerateReport(event);
    }

    @FXML
    private void handleExportExcel(ActionEvent event) {
        if (currentReportData == null) return;

        // Determine template
        String fuel = fuelComboBox.getValue();
        File template = null;
        String fileName = "relatorio.xlsx";
        
        if (fuel != null && fuel.toUpperCase().contains("DIESEL")) {
             template = new File("relatorio combustivel_dies_0412.xlsx");
             fileName = "relatorio_diesel.xlsx";
        } else if (fuel != null && fuel.toUpperCase().contains("GASOLINA")) {
             template = new File("relatorio combustivel_gas_2511.xlsx");
             fileName = "relatorio_gasolina.xlsx";
        } else {
             // Fallback default or error?
             // Use either one? 
             statusLabel.setText("Selecione um tipo de combustível para escolher o template correto.");
             return;
        }
        
        if (!template.exists()) {
            statusLabel.setText("Template não encontrado: " + template.getName());
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar Relatório Excel");
        fileChooser.setInitialFileName(fileName);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel Files", "*.xlsx"));
        File dest = fileChooser.showSaveDialog(getWindow());

        if (dest != null) {
            try {
                excelService.exportReport(currentReportData, template, dest);
                statusLabel.setText("Exportado para Excel com sucesso.");
            } catch (Exception e) {
                statusLabel.setText("Erro ao exportar Excel: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleExportPdf(ActionEvent event) {
        if (currentReportData == null) return;

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar Relatório PDF");
        fileChooser.setInitialFileName("relatorio.pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files", "*.pdf"));
        File dest = fileChooser.showSaveDialog(getWindow());

        if (dest != null) {
            try {
                pdfService.exportToPdf(currentReportData, dest);
                statusLabel.setText("Exportado para PDF com sucesso.");
            } catch (Exception e) {
                statusLabel.setText("Erro ao exportar PDF: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private Stage getWindow() {
        return (Stage) recordsTable.getScene().getWindow();
    }
}
