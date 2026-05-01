package com.hotel.controller;

import com.hotel.model.Inventory;
import com.hotel.service.InventoryService;
import javafx.animation.PauseTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import com.hotel.util.UIUtil;
import java.util.List;

public class InventoryManagementController {

    @FXML private TableView<Inventory> inventoryTable;
    @FXML private TableColumn<Inventory, String> skuColumn;
    @FXML private TableColumn<Inventory, String> itemNameColumn;
    @FXML private TableColumn<Inventory, String> categoryColumn;
    @FXML private TableColumn<Inventory, Number> quantityColumn;
    @FXML private TableColumn<Inventory, Number> thresholdColumn;
    @FXML private TableColumn<Inventory, String> unitColumn;
    @FXML private TableColumn<Inventory, Number> priceColumn;
    @FXML private TableColumn<Inventory, String> locationColumn;
    @FXML private TableColumn<Inventory, String> supplierColumn;
    @FXML private TableColumn<Inventory, String> expiryColumn;
    @FXML private TableColumn<Inventory, String> hazardousColumn;
    @FXML private TableColumn<Inventory, Void> actionsColumn;

    @FXML private TextField searchField;
    @FXML private Pagination pagination;
    @FXML private ComboBox<Integer> pageSizeCombo;

    @FXML private VBox detailPane;
    @FXML private GridPane detailGrid;
    
    // Form Fields
    @FXML private TextField detailSku;
    @FXML private TextField detailItemName;
    @FXML private ComboBox<String> detailCategory;
    @FXML private TextField detailUnit;
    @FXML private TextField detailQuantity;
    @FXML private TextField detailThreshold;
    @FXML private TextField detailPrice;
    @FXML private TextField detailSupplier;
    @FXML private TextField detailLocation;
    @FXML private TextField detailLeadTime;
    @FXML private TextField detailExpiry;
    @FXML private CheckBox checkHazardous;
    @FXML private CheckBox checkRepairable;
    @FXML private CheckBox checkRebuildable;
    @FXML private TextArea detailUsage;
    
    @FXML private Label statusLabel;
    @FXML private Button btnSave;

    private ObservableList<Inventory> masterData = FXCollections.observableArrayList();
    private FilteredList<Inventory> filteredData;
    private int rowsPerPage = 15;
    private boolean isCreatingNew = false;
    private Inventory currentEditingItem;

    @FXML
    public void initialize() {
        setupTable();
        inventoryTable.setPlaceholder(UIUtil.createEmptyTablePlaceholder("No inventory items found"));
        loadData();
        
        detailCategory.setItems(FXCollections.observableArrayList("Linens", "Cleaning Supplies", "Toiletries", "Maintenance", "Furniture", "Electronics", "F&B", "Other"));

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            updateFilter(newVal);
        });

        pageSizeCombo.setItems(FXCollections.observableArrayList(10, 15, 25, 50));
        pageSizeCombo.setValue(rowsPerPage);
        pageSizeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                rowsPerPage = newVal;
                updatePagination();
            }
        });

        inventoryTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                showDetail(newSelection);
            }
        });
    }

    private void setupTable() {
        skuColumn.setCellValueFactory(cellData -> cellData.getValue().skuProperty());
        itemNameColumn.setCellValueFactory(cellData -> cellData.getValue().itemNameProperty());
        categoryColumn.setCellValueFactory(cellData -> cellData.getValue().categoryProperty());
        quantityColumn.setCellValueFactory(cellData -> cellData.getValue().quantityProperty());
        thresholdColumn.setCellValueFactory(cellData -> cellData.getValue().thresholdProperty());
        unitColumn.setCellValueFactory(cellData -> cellData.getValue().unitProperty());
        priceColumn.setCellValueFactory(cellData -> cellData.getValue().priceProperty());
        locationColumn.setCellValueFactory(cellData -> cellData.getValue().locationProperty());
        supplierColumn.setCellValueFactory(cellData -> cellData.getValue().supplierProperty());
        expiryColumn.setCellValueFactory(cellData -> cellData.getValue().expiryDateProperty());
        
        hazardousColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().isHazardous() ? "⚠️ Yes" : "No"));

        // Low Stock Highlighting
        quantityColumn.setCellFactory(column -> new TableCell<Inventory, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    Inventory inv = getTableView().getItems().get(getIndex());
                    if (item.intValue() <= inv.getThreshold()) {
                        setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-background-color: #fee2e2;");
                    } else {
                        setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                    }
                }
            }
        });

        // Actions Column
        actionsColumn.setCellFactory(column -> new TableCell<Inventory, Void>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox pane = new HBox(5, editBtn, deleteBtn);

            {
                editBtn.getStyleClass().add("button-primary");
                editBtn.setStyle("-fx-padding: 3 8; -fx-font-size: 11px;");
                deleteBtn.getStyleClass().add("button-secondary");
                deleteBtn.setStyle("-fx-padding: 3 8; -fx-font-size: 11px;");
                pane.setAlignment(Pos.CENTER);

                editBtn.setOnAction(e -> {
                    Inventory item = getTableView().getItems().get(getIndex());
                    showDetail(item);
                });

                deleteBtn.setOnAction(e -> {
                    Inventory item = getTableView().getItems().get(getIndex());
                    handleDeleteSpecific(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        filteredData = new FilteredList<>(masterData, p -> true);
    }

    private void loadData() {
        List<Inventory> items = InventoryService.getAllInventory();
        masterData.setAll(items);
        updatePagination();
    }

    private void updateFilter(String query) {
        filteredData.setPredicate(item -> {
            if (query == null || query.isEmpty()) return true;
            String lowerCaseFilter = query.toLowerCase();
            return item.getItemName().toLowerCase().contains(lowerCaseFilter) || 
                   item.getSku().toLowerCase().contains(lowerCaseFilter) ||
                   item.getCategory().toLowerCase().contains(lowerCaseFilter);
        });
        updatePagination();
    }

    private void updatePagination() {
        int pageCount = (int) Math.ceil((double) filteredData.size() / rowsPerPage);
        pagination.setPageCount(pageCount <= 0 ? 1 : pageCount);
        pagination.setPageFactory(this::createPage);
    }

    private Node createPage(int pageIndex) {
        int fromIndex = pageIndex * rowsPerPage;
        int toIndex = Math.min(fromIndex + rowsPerPage, filteredData.size());
        
        SortedList<Inventory> sortedData = new SortedList<>(FXCollections.observableArrayList(filteredData.subList(fromIndex, toIndex)));
        sortedData.comparatorProperty().bind(inventoryTable.comparatorProperty());
        inventoryTable.setItems(sortedData);
        inventoryTable.setVisible(true);
        inventoryTable.setManaged(true);
        
        return new BorderPane(inventoryTable);
    }

    @FXML
    private void handleExport() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Export International Inventory Hub");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Excel Files", "*.xlsx"));
        fileChooser.setInitialFileName("Inventory_Global_" + java.time.LocalDate.now() + ".xlsx");
        
        java.io.File file = fileChooser.showSaveDialog(inventoryTable.getScene().getWindow());
        if (file != null) {
            try {
                com.hotel.service.ExportService.exportInventoryToExcel(file.getAbsolutePath());
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Export Success");
                alert.setHeaderText(null);
                alert.setContentText("Global inventory has been exported successfully.");
                alert.showAndWait();
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Export Error");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        }
    }

    @FXML
    private void handleAdd() {
        inventoryTable.getSelectionModel().clearSelection();
        isCreatingNew = true;
        currentEditingItem = new Inventory(0, "", 0, 0, "", "", "", "", false, false, "", 0.0);
        
        detailPane.setVisible(true);
        detailPane.setManaged(true);
        detailGrid.setDisable(false);
        
        clearForm();
        statusLabel.setText("");
        detailSku.requestFocus();
    }

    private void clearForm() {
        detailSku.clear();
        detailItemName.clear();
        detailCategory.setValue(null);
        detailUnit.clear();
        detailQuantity.clear();
        detailThreshold.clear();
        detailPrice.clear();
        detailSupplier.clear();
        detailLocation.clear();
        detailLeadTime.clear();
        detailExpiry.clear();
        checkHazardous.setSelected(false);
        checkRepairable.setSelected(false);
        checkRebuildable.setSelected(false);
        detailUsage.clear();
    }

    @FXML
    private void handleDelete() {
        Inventory selected = inventoryTable.getSelectionModel().getSelectedItem();
        handleDeleteSpecific(selected);
    }

    private void handleDeleteSpecific(Inventory item) {
        if (item != null) {
            UIUtil.showConfirmationDialog("International Inventory Control", "Decommission " + item.getItemName() + "?\nThis action will remove the item from the global database.", () -> {
                InventoryService.deleteInventory(item.getId());
                loadData();
                handleCancelDetail();
                UIUtil.showToast("Item decommissioned.", detailPane.getParent());
            });
        }
    }

    @FXML
    private void handleCancelDetail() {
        detailPane.setVisible(false);
        detailPane.setManaged(false);
        inventoryTable.getSelectionModel().clearSelection();
    }

    private void showDetail(Inventory item) {
        isCreatingNew = false;
        currentEditingItem = item;
        
        detailPane.setVisible(true);
        detailPane.setManaged(true);
        detailGrid.setDisable(false);
        
        detailSku.setText(item.getSku());
        detailItemName.setText(item.getItemName());
        detailCategory.setValue(item.getCategory());
        detailUnit.setText(item.getUnit());
        detailQuantity.setText(String.valueOf(item.getQuantity()));
        detailThreshold.setText(String.valueOf(item.getThreshold()));
        detailPrice.setText(String.valueOf(item.getPrice()));
        detailSupplier.setText(item.getSupplier());
        detailLocation.setText(item.getLocation());
        detailLeadTime.setText(String.valueOf(item.getLeadTime()));
        detailExpiry.setText(item.getExpiryDate());
        checkHazardous.setSelected(item.isHazardous());
        checkRepairable.setSelected(item.isRepairable());
        checkRebuildable.setSelected(item.isRebuildable());
        detailUsage.setText(item.getUsage());
        
        statusLabel.setText("");
    }

    @FXML
    private void handleSave() {
        try {
            String sku = detailSku.getText();
            String name = detailItemName.getText();
            String category = detailCategory.getValue() != null ? detailCategory.getValue() : "";
            String unit = detailUnit.getText();
            int qty = Integer.parseInt(detailQuantity.getText());
            int thresh = Integer.parseInt(detailThreshold.getText());
            double price = detailPrice.getText().isEmpty() ? 0.0 : Double.parseDouble(detailPrice.getText());
            String supplier = detailSupplier.getText();
            String location = detailLocation.getText();
            int leadTime = detailLeadTime.getText().isEmpty() ? 0 : Integer.parseInt(detailLeadTime.getText());
            String expiry = detailExpiry.getText();
            boolean hazardous = checkHazardous.isSelected();
            boolean repairable = checkRepairable.isSelected();
            boolean rebuildable = checkRebuildable.isSelected();
            String usage = detailUsage.getText();
            
            if (name.isEmpty() || sku.isEmpty()) {
                statusLabel.setText("SKU and Name are required.");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            if (isCreatingNew) {
                Inventory newItem = new Inventory(0, name, qty, thresh, category, "General", usage, "Medium", repairable, rebuildable, unit, price, sku, supplier, expiry, location, 1, leadTime, hazardous);
                InventoryService.addInventory(newItem);
                UIUtil.showToast("Item logged in global hub!", detailPane.getParent());
            } else {
                currentEditingItem.setSku(sku);
                currentEditingItem.setItemName(name);
                currentEditingItem.setCategory(category);
                currentEditingItem.setUnit(unit);
                currentEditingItem.setQuantity(qty);
                currentEditingItem.setThreshold(thresh);
                currentEditingItem.setPrice(price);
                currentEditingItem.setSupplier(supplier);
                currentEditingItem.setLocation(location);
                currentEditingItem.setLeadTime(leadTime);
                currentEditingItem.setExpiryDate(expiry);
                currentEditingItem.setHazardous(hazardous);
                currentEditingItem.setRepairable(repairable);
                currentEditingItem.setRebuildable(rebuildable);
                currentEditingItem.setUsage(usage);
                
                InventoryService.updateInventory(currentEditingItem);
                UIUtil.showToast("Specs updated successfully!", detailPane.getParent());
            }
            
            statusLabel.setText("");
            loadData();
            
            PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
            pause.setOnFinished(e -> handleCancelDetail());
            pause.play();
            
        } catch (NumberFormatException e) {
            statusLabel.setText("Check numeric values (Qty, Price, Days).");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }
}
