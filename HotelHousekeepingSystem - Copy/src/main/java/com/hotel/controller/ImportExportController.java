package com.hotel.controller;

import com.hotel.service.ExportService;
import com.hotel.service.ImportService;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;

public class ImportExportController {

    @FXML private Label statusLabel;
    @FXML private javafx.scene.control.ListView<String> activityLog;

    @FXML
    public void initialize() {
        activityLog.getItems().add("System ready for data operations.");
    }

    @FXML
    public void handleExportExcel() {
        File file = chooseSaveFile("Export Cleaning Schedule to Excel", "Excel Files", "*.xlsx", "Cleaning_Schedule.xlsx");
        if (file != null) {
            try {
                ExportService.exportRoomsToExcel(file.getAbsolutePath());
                logActivity("SUCCESS: Exported Cleaning Schedule to: " + file.getName());
                showStatus("Excel Export successful!");
            } catch (Exception e) {
                showStatus("Export failed. Check logs.");
                logActivity("ERROR: Export Excel failed - " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleExportPDF() {
        File file = chooseSaveFile("Export Compliance Report to PDF", "PDF Files", "*.pdf", "Compliance_Report.pdf");
        if (file != null) {
            try {
                ExportService.exportComplianceToPDF(file.getAbsolutePath());
                logActivity("Exported Compliance Report to: " + file.getName());
                showStatus("Export successful.");
            } catch (Exception e) {
                showStatus("Export failed.");
                logActivity("ERROR: Export PDF failed - " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleExportWord() {
        File file = chooseSaveFile("Export Inventory Order to Word", "Word Files", "*.docx", "Inventory_Order.docx");
        if (file != null) {
            try {
                ExportService.exportInventoryOrderToWord(file.getAbsolutePath());
                logActivity("Exported Inventory Order to: " + file.getName());
                showStatus("Export successful.");
            } catch (Exception e) {
                showStatus("Export failed.");
                logActivity("ERROR: Export Word failed - " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleImportSupply() {
        File file = chooseCsvFile("Import Inventory Supply Data");
        if (file != null) {
            try {
                int count = ImportService.importSupplyOrders(file);
                if (count > 0) {
                    logActivity("SUCCESS: Imported " + count + " new/updated inventory items from: " + file.getName());
                    showStatus("Import successful! Go to 'Inventory' to see changes.");
                } else {
                    logActivity("WARNING: 0 items imported from: " + file.getName() + ". Check file format!");
                    showStatus("No data found. Ensure you picked an Inventory CSV.");
                }
            } catch (Exception e) {
                showStatus("Import failed.");
                logActivity("ERROR: Import failed - " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleImportStaff() {
        File file = chooseCsvFile("Import Staff Assignments");
        if (file != null) {
            try {
                int count = ImportService.importStaffAssignments(file);
                if (count > 0) {
                    logActivity("SUCCESS: Updated " + count + " staff assignments from: " + file.getName());
                    showStatus("Staff imported! Check Room Management.");
                } else {
                    logActivity("WARNING: 0 staff assignments updated from: " + file.getName() + ". Check file format!");
                    showStatus("No updates made. Ensure Room Numbers match.");
                }
            } catch (Exception e) {
                showStatus("Import failed.");
                logActivity("ERROR: Import failed - " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleImportGuest() {
        File file = chooseCsvFile("Import Guest Requests");
        if (file != null) {
            try {
                int count = ImportService.importGuestRequests(file);
                logActivity("Imported " + count + " Guest Requests from: " + file.getName());
                showStatus("Import successful.");
            } catch (Exception e) {
                showStatus("Import failed.");
                logActivity("ERROR: Import failed - " + e.getMessage());
            }
        }
    }

    private void logActivity(String message) {
        String timestamp = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
        activityLog.getItems().add(0, "[" + timestamp + "] " + message);
    }

    private File chooseCsvFile(String title) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        
        // Set default directory to Documents
        File defaultDir = new File(System.getProperty("user.home") + File.separator + "Documents");
        if (defaultDir.exists()) {
            fileChooser.setInitialDirectory(defaultDir);
        }
        
        return fileChooser.showOpenDialog(null);
    }

    private File chooseSaveFile(String title, String filterName, String filterExt, String initialFileName) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterName, filterExt));
        fileChooser.setInitialFileName(initialFileName);
        
        // Set default directory to Documents
        File defaultDir = new File(System.getProperty("user.home") + File.separator + "Documents");
        if (defaultDir.exists()) {
            fileChooser.setInitialDirectory(defaultDir);
        }
        
        return fileChooser.showSaveDialog(null);
    }

    private void showStatus(String message) {
        statusLabel.setText(message);
        PauseTransition pause = new PauseTransition(Duration.seconds(4));
        pause.setOnFinished(e -> statusLabel.setText(""));
        pause.play();
    }
}
