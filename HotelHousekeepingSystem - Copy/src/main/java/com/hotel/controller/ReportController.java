package com.hotel.controller;

import com.hotel.model.CleaningLog;
import com.hotel.model.Inventory;
import com.hotel.model.InventoryLog;
import com.hotel.model.MaintenanceLog;
import com.hotel.service.CleaningService;
import com.hotel.service.InventoryService;
import com.hotel.service.MaintenanceService;
import com.hotel.service.ReportAnalyticsService;
import com.hotel.service.ExportService;
import javafx.stage.FileChooser;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class ReportController {

    @FXML private TableView<MaintenanceLog> maintenanceTable;
    @FXML private TableColumn<MaintenanceLog, Number> mIdCol;
    @FXML private TableColumn<MaintenanceLog, String> mRoomCol;
    @FXML private TableColumn<MaintenanceLog, String> mIssueCol;
    @FXML private TableColumn<MaintenanceLog, String> mStatusCol;

    @FXML private TextField mSearchField;
    @FXML private ComboBox<String> mSearchBy;
    @FXML private Pagination mPagination;
    @FXML private ComboBox<Integer> mPageSizeCombo;

    // Maintenance Add Form
    @FXML private VBox mAddForm;
    @FXML private TextField mRoomField;
    @FXML private TextField mIssueField;
    @FXML private TextField mReporterField;
    @FXML private Label mStatusLabel;

    @FXML private TableView<Inventory> inventoryTable;
    @FXML private TableColumn<Inventory, Number> iIdCol;
    @FXML private TableColumn<Inventory, String> iNameCol;
    @FXML private TableColumn<Inventory, Number> iQtyCol;
    @FXML private TableColumn<Inventory, Number> iThreshCol;

    @FXML private TextField iSearchField;
    @FXML private ComboBox<String> iSearchBy;
    @FXML private Pagination iPagination;
    @FXML private ComboBox<Integer> iPageSizeCombo;

    // Inventory Add Form
    @FXML private VBox iAddForm;
    @FXML private TextField iNameField;
    @FXML private TextField iQtyField;
    @FXML private TextField iThreshField;
    @FXML private Label iStatusLabel;

    // Staff Performance
    @FXML private TableView<CleaningLog> performanceTable;
    @FXML private TableColumn<CleaningLog, String> pRoomCol;
    @FXML private TableColumn<CleaningLog, String> pStaffCol;
    @FXML private TableColumn<CleaningLog, String> pActionCol;
    @FXML private TableColumn<CleaningLog, Number> pDurationCol;
    @FXML private TableColumn<CleaningLog, String> pTimeCol;
    @FXML private TextField pSearchField;
    @FXML private Pagination pPagination;
    @FXML private ComboBox<Integer> pPageSizeCombo;

    // Inventory Consumption
    @FXML private TableView<InventoryLog> consumptionTable;
    @FXML private TableColumn<InventoryLog, String> cItemCol;
    @FXML private TableColumn<InventoryLog, Number> cChangeCol;
    @FXML private TableColumn<InventoryLog, String> cActionCol;
    @FXML private TableColumn<InventoryLog, String> cTimeCol;
    @FXML private TextField cSearchField;
    @FXML private Pagination cPagination;
    @FXML private ComboBox<Integer> cPageSizeCombo;

    private ObservableList<MaintenanceLog> mMasterData = FXCollections.observableArrayList();
    private FilteredList<MaintenanceLog> mFilteredData;
    private SortedList<MaintenanceLog> mSortedData;
    private int mRowsPerPage = 10;

    private ObservableList<Inventory> iMasterData = FXCollections.observableArrayList();
    private FilteredList<Inventory> iFilteredData;
    private SortedList<Inventory> iSortedData;
    private int iRowsPerPage = 10;

    private ObservableList<CleaningLog> pMasterData = FXCollections.observableArrayList();
    private FilteredList<CleaningLog> pFilteredData;
    private SortedList<CleaningLog> pSortedData;
    private int pRowsPerPage = 10;

    private ObservableList<InventoryLog> cMasterData = FXCollections.observableArrayList();
    private FilteredList<InventoryLog> cFilteredData;
    private SortedList<InventoryLog> cSortedData;
    private int cRowsPerPage = 10;

    @FXML
    public void initialize() {
        mSearchBy.setItems(FXCollections.observableArrayList("All", "Room", "Issue", "Status"));
        mSearchBy.setValue("All");
        iSearchBy.setItems(FXCollections.observableArrayList("All", "Item Name"));
        iSearchBy.setValue("All");

        setupMaintenanceTable();
        setupInventoryTable();
        setupPerformanceTable();
        setupConsumptionTable();
        loadData();
    }

    private void setupMaintenanceTable() {
        mIdCol.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        mRoomCol.setCellValueFactory(cellData -> cellData.getValue().roomNumberProperty());
        mIssueCol.setCellValueFactory(cellData -> cellData.getValue().issueProperty());
        mStatusCol.setCellValueFactory(cellData -> cellData.getValue().statusProperty());

        mFilteredData = new FilteredList<>(mMasterData, p -> true);
        mSortedData = new SortedList<>(mFilteredData);
        mSortedData.comparatorProperty().bind(maintenanceTable.comparatorProperty());
        
        // Reprimand: Shared listener logic for search field and search by combo
        mSearchField.textProperty().addListener((obs, oldVal, newVal) -> updateMaintenanceFilter());
        mSearchBy.valueProperty().addListener((obs, oldVal, newVal) -> updateMaintenanceFilter());

        mPageSizeCombo.setItems(FXCollections.observableArrayList(10, 25, 50));
        mPageSizeCombo.setValue(mRowsPerPage);
        mPageSizeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                mRowsPerPage = newVal;
                updateMPagination();
            }
        });

        maintenanceTable.setRowFactory(tv -> {
            TableRow<MaintenanceLog> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    showMaintenanceEditDialog(row.getItem());
                }
            });
            return row;
        });
    }

    private void updateMaintenanceFilter() {
        String newVal = mSearchField.getText();
        String searchBy = mSearchBy.getValue();
        mFilteredData.setPredicate(log -> {
            if (newVal == null || newVal.isEmpty()) return true;
            String filter = newVal.toLowerCase();
            
            if ("Room".equals(searchBy)) return log.getRoomNumber().toLowerCase().contains(filter);
            if ("Issue".equals(searchBy)) return log.getIssue().toLowerCase().contains(filter);
            if ("Status".equals(searchBy)) return log.getStatus().toLowerCase().contains(filter);
            
            // Default "All"
            return log.getRoomNumber().toLowerCase().contains(filter) ||
                   log.getIssue().toLowerCase().contains(filter) ||
                   log.getStatus().toLowerCase().contains(filter);
        });
        updateMPagination();
    }

    private void setupInventoryTable() {
        iIdCol.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        iNameCol.setCellValueFactory(cellData -> cellData.getValue().itemNameProperty());
        iQtyCol.setCellValueFactory(cellData -> cellData.getValue().quantityProperty());
        iThreshCol.setCellValueFactory(cellData -> cellData.getValue().thresholdProperty());

        iFilteredData = new FilteredList<>(iMasterData, p -> true);
        iSortedData = new SortedList<>(iFilteredData);
        iSortedData.comparatorProperty().bind(inventoryTable.comparatorProperty());
        iSearchField.textProperty().addListener((obs, oldVal, newVal) -> updateInventoryFilter());
        iSearchBy.valueProperty().addListener((obs, oldVal, newVal) -> updateInventoryFilter());

        iPageSizeCombo.setItems(FXCollections.observableArrayList(10, 25, 50));
        iPageSizeCombo.setValue(iRowsPerPage);
        iPageSizeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                iRowsPerPage = newVal;
                updateIPagination();
            }
        });

        inventoryTable.setRowFactory(tv -> {
            TableRow<Inventory> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    showInventoryEditDialog(row.getItem());
                }
            });
            return row;
        });
    }

    private void updateInventoryFilter() {
        String newVal = iSearchField.getText();
        String searchBy = iSearchBy.getValue();
        iFilteredData.setPredicate(inv -> {
            if (newVal == null || newVal.isEmpty()) return true;
            String filter = newVal.toLowerCase();
            
            if ("Item Name".equals(searchBy)) return inv.getItemName().toLowerCase().contains(filter);
            
            return inv.getItemName().toLowerCase().contains(filter);
        });
        updateIPagination();
    }

    private void loadData() {
        mMasterData.setAll(MaintenanceService.getAllLogs());
        iMasterData.setAll(InventoryService.getAllInventory());
        pMasterData.setAll(CleaningService.getAllCleaningLogs());
        cMasterData.setAll(ReportAnalyticsService.getInventoryConsumption());
        
        updateMPagination();
        updateIPagination();
        updatePPagination();
        updateCPagination();
    }

    private void updateMPagination() {
        int pageCount = (int) Math.ceil((double) mFilteredData.size() / mRowsPerPage);
        mPagination.setPageCount(pageCount <= 0 ? 1 : pageCount);
        mPagination.setPageFactory(this::createMPage);
    }

    private Node createMPage(int pageIndex) {
        int from = pageIndex * mRowsPerPage;
        int to = Math.min(from + mRowsPerPage, mSortedData.size());
        maintenanceTable.setItems(FXCollections.observableArrayList(mSortedData.subList(from, to)));
        maintenanceTable.setVisible(true);
        maintenanceTable.setManaged(true);
        return new BorderPane(maintenanceTable);
    }

    private void updateIPagination() {
        int pageCount = (int) Math.ceil((double) iFilteredData.size() / iRowsPerPage);
        iPagination.setPageCount(pageCount <= 0 ? 1 : pageCount);
        iPagination.setPageFactory(this::createIPage);
    }

    private Node createIPage(int pageIndex) {
        int from = pageIndex * iRowsPerPage;
        int to = Math.min(from + iRowsPerPage, iSortedData.size());
        inventoryTable.setItems(FXCollections.observableArrayList(iSortedData.subList(from, to)));
        inventoryTable.setVisible(true);
        inventoryTable.setManaged(true);
        return new BorderPane(inventoryTable);
    }

    private void setupPerformanceTable() {
        pRoomCol.setCellValueFactory(d -> d.getValue().roomNumberProperty());
        pStaffCol.setCellValueFactory(d -> d.getValue().staffNameProperty());
        pActionCol.setCellValueFactory(d -> d.getValue().actionProperty());
        pDurationCol.setCellValueFactory(d -> d.getValue().durationMinutesProperty());
        pTimeCol.setCellValueFactory(d -> d.getValue().timestampProperty());

        pFilteredData = new FilteredList<>(pMasterData, p -> true);
        pSortedData = new SortedList<>(pFilteredData);
        pSortedData.comparatorProperty().bind(performanceTable.comparatorProperty());
        pSearchField.textProperty().addListener((o, old, newVal) -> {
            pFilteredData.setPredicate(log -> {
                if (newVal == null || newVal.isEmpty()) return true;
                return log.getStaffName().toLowerCase().contains(newVal.toLowerCase());
            });
            updatePPagination();
        });

        pPageSizeCombo.setItems(FXCollections.observableArrayList(10, 25, 50));
        pPageSizeCombo.setValue(pRowsPerPage);
        pPageSizeCombo.valueProperty().addListener((o, old, newVal) -> {
            if (newVal != null) { pRowsPerPage = newVal; updatePPagination(); }
        });
    }

    private void updatePPagination() {
        int count = (int) Math.ceil((double) pFilteredData.size() / pRowsPerPage);
        pPagination.setPageCount(count <= 0 ? 1 : count);
        pPagination.setPageFactory(this::createPPage);
    }

    private Node createPPage(int idx) {
        int from = idx * pRowsPerPage;
        int to = Math.min(from + pRowsPerPage, pSortedData.size());
        performanceTable.setItems(FXCollections.observableArrayList(pSortedData.subList(from, to)));
        performanceTable.setVisible(true);
        performanceTable.setManaged(true);
        return new BorderPane(performanceTable);
    }

    private void setupConsumptionTable() {
        cItemCol.setCellValueFactory(d -> d.getValue().itemNameProperty());
        cChangeCol.setCellValueFactory(d -> d.getValue().quantityChangeProperty());
        cActionCol.setCellValueFactory(d -> d.getValue().actionProperty());
        cTimeCol.setCellValueFactory(d -> d.getValue().timestampProperty());

        cFilteredData = new FilteredList<>(cMasterData, p -> true);
        cSortedData = new SortedList<>(cFilteredData);
        cSortedData.comparatorProperty().bind(consumptionTable.comparatorProperty());
        cSearchField.textProperty().addListener((o, old, newVal) -> {
            cFilteredData.setPredicate(log -> {
                if (newVal == null || newVal.isEmpty()) return true;
                return log.getItemName().toLowerCase().contains(newVal.toLowerCase());
            });
            updateCPagination();
        });

        cPageSizeCombo.setItems(FXCollections.observableArrayList(10, 25, 50));
        cPageSizeCombo.setValue(cRowsPerPage);
        cPageSizeCombo.valueProperty().addListener((o, old, newVal) -> {
            if (newVal != null) { cRowsPerPage = newVal; updateCPagination(); }
        });
    }

    private void updateCPagination() {
        int count = (int) Math.ceil((double) cFilteredData.size() / cRowsPerPage);
        cPagination.setPageCount(count <= 0 ? 1 : count);
        cPagination.setPageFactory(this::createCPage);
    }

    private Node createCPage(int idx) {
        int from = idx * cRowsPerPage;
        int to = Math.min(from + cRowsPerPage, cSortedData.size());
        consumptionTable.setItems(FXCollections.observableArrayList(cSortedData.subList(from, to)));
        consumptionTable.setVisible(true);
        consumptionTable.setManaged(true);
        return new BorderPane(consumptionTable);
    }

    @FXML public void handleShowAddMaintenance() { mAddForm.setVisible(true); mAddForm.setManaged(true); mRoomField.requestFocus(); }
    @FXML public void handleCancelMaintenance() { mAddForm.setVisible(false); mAddForm.setManaged(false); clearMaintenanceInputs(); }

    @FXML
    public void handleSaveMaintenance() {
        String room = mRoomField.getText();
        String issue = mIssueField.getText();
        if (!room.isEmpty() && !issue.isEmpty()) {
            MaintenanceService.addMaintenanceLog(room, issue, "Pending");
            showSuccess(mStatusLabel, "Maintenance record saved successfully!");
            // Refresh table and move to last page if needed
            loadData();
            // Automatically hide after a short delay or stay open for more entries? Let's hide after 1.5s
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.5));
            pause.setOnFinished(e -> handleCancelMaintenance());
            pause.play();
        }
    }

    private void clearMaintenanceInputs() { mRoomField.clear(); mIssueField.clear(); mReporterField.clear(); mStatusLabel.setText(""); }

    private void showMaintenanceEditDialog(MaintenanceLog existing) {
        Dialog<MaintenanceLog> dialog = new Dialog<>();
        dialog.setTitle("Edit Maintenance Log");
        dialog.setHeaderText("Update the maintenance information.");
        ButtonType saveBtnType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField room = new TextField(existing.getRoomNumber());
        TextField issue = new TextField(existing.getIssue());
        ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("Pending", "In-Progress", "Completed"));
        status.setValue(existing.getStatus());

        grid.add(new Label("Room:"), 0, 0); grid.add(room, 1, 0);
        grid.add(new Label("Issue:"), 0, 1); grid.add(issue, 1, 1);
        grid.add(new Label("Status:"), 0, 2); grid.add(status, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> {
            if (btn == saveBtnType) {
                if (room.getText().isEmpty() || issue.getText().isEmpty()) return null;
                return new MaintenanceLog(existing.getId(), room.getText(), issue.getText(), status.getValue());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(log -> {
            MaintenanceService.updateMaintenanceLog(log);
            loadData();
        });
    }

    @FXML
    public void handleDeleteMaintenance() {
        MaintenanceLog selected = maintenanceTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            MaintenanceService.deleteMaintenanceLog(selected.getId());
            loadData();
        }
    }

    @FXML public void handleShowAddInventory() { iAddForm.setVisible(true); iAddForm.setManaged(true); iNameField.requestFocus(); }
    @FXML public void handleCancelInventory() { iAddForm.setVisible(false); iAddForm.setManaged(false); clearInventoryInputs(); }

    @FXML
    public void handleSaveInventory() {
        String name = iNameField.getText();
        String qtyStr = iQtyField.getText();
        String threshStr = iThreshField.getText();
        if (!name.isEmpty() && !qtyStr.isEmpty()) {
            try {
                int q = Integer.parseInt(qtyStr);
                int t = threshStr.isEmpty() ? 0 : Integer.parseInt(threshStr);
                // Providing defaults for new fields in ReportController
                InventoryService.addInventory(name, q, t, "Other", "Consumable", "", "Short term", false, false, "pcs", 0.0);
                showSuccess(iStatusLabel, "Inventory item added!");
                loadData();
                javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.5));
                pause.setOnFinished(e -> handleCancelInventory());
                pause.play();
            } catch (NumberFormatException e) {
                iStatusLabel.setText("Numbers only for Qty/Threshold!");
                iStatusLabel.setStyle("-fx-text-fill: #dc2626;");
            }
        }
    }

    private void clearInventoryInputs() { iNameField.clear(); iQtyField.clear(); iThreshField.clear(); iStatusLabel.setText(""); }

    private void showInventoryEditDialog(Inventory existing) {
        Dialog<Inventory> dialog = new Dialog<>();
        dialog.setTitle("Edit Inventory");
        dialog.setHeaderText("Update item details.");
        ButtonType saveBtnType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField name = new TextField(existing.getItemName());
        TextField qty = new TextField(String.valueOf(existing.getQuantity()));
        TextField thresh = new TextField(String.valueOf(existing.getThreshold()));

        grid.add(new Label("Item Name:"), 0, 0); grid.add(name, 1, 0);
        grid.add(new Label("Qty:"), 0, 1); grid.add(qty, 1, 1);
        grid.add(new Label("Threshold:"), 0, 2); grid.add(thresh, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(btn -> {
            if (btn == saveBtnType) {
                try {
                    int q = Integer.parseInt(qty.getText());
                    int t = Integer.parseInt(thresh.getText());
                    if (name.getText().isEmpty()) return null;
                    return new Inventory(existing.getId(), name.getText(), q, t, 
                            existing.getCategory(), existing.getType(), existing.getUsage(), 
                            existing.getLifespan(), existing.isRepairable(), existing.isRebuildable(), 
                            existing.getUnit(), existing.getPrice());
                } catch (NumberFormatException e) { return null; }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(inv -> {
            InventoryService.updateInventory(inv);
            loadData();
        });
    }

    @FXML
    public void handleDeleteInventory() {
        Inventory selected = inventoryTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            InventoryService.deleteInventory(selected.getId());
            loadData();
        }
    }

    private void showSuccess(Label label, String msg) {
        label.setText(msg);
        label.setStyle("-fx-text-fill: #16a34a;");
    }

    @FXML
    public void handleExportCleaningExcel() {
        File file = chooseSaveFile("Export Cleaning Schedule", "Excel Files", "*.xlsx", "Cleaning_Schedule_" + getTimestamp() + ".xlsx");
        if (file != null) {
            try {
                ExportService.exportRoomsToExcel(file.getAbsolutePath());
                showAlert("Success", "Cleaning Schedule exported to: " + file.getName());
            } catch (Exception e) {
                showAlert("Error", "Export failed: " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleExportMaintenancePDF() {
        File file = chooseSaveFile("Export Compliance Report", "PDF Files", "*.pdf", "Compliance_Report_" + getTimestamp() + ".pdf");
        if (file != null) {
            try {
                ExportService.exportComplianceToPDF(file.getAbsolutePath());
                showAlert("Success", "Compliance Report exported to: " + file.getName());
            } catch (Exception e) {
                showAlert("Error", "Export failed: " + e.getMessage());
            }
        }
    }

    @FXML
    public void handleExportInventoryWord() {
        File file = chooseSaveFile("Export Inventory Order", "Word Files", "*.docx", "Inventory_Order_" + getTimestamp() + ".docx");
        if (file != null) {
            try {
                ExportService.exportInventoryOrderToWord(file.getAbsolutePath());
                showAlert("Success", "Inventory Order exported to: " + file.getName());
            } catch (Exception e) {
                showAlert("Error", "Export failed: " + e.getMessage());
            }
        }
    }

    private File chooseSaveFile(String title, String filterName, String filterExt, String initialFileName) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterName, filterExt));
        fileChooser.setInitialFileName(initialFileName);
        
        File defaultDir = new File(System.getProperty("user.home") + File.separator + "Documents");
        if (defaultDir.exists()) {
            fileChooser.setInitialDirectory(defaultDir);
        }
        
        return fileChooser.showSaveDialog(null);
    }

    private String getTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
