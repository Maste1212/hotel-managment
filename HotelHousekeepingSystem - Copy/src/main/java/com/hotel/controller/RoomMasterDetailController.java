package com.hotel.controller;

import com.hotel.model.Room;
import com.hotel.service.RoomService;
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

public class RoomMasterDetailController {

    @FXML private TextField searchField;
    @FXML private Pagination pagination;
    @FXML private ComboBox<Integer> pageSizeCombo;
    @FXML private Label statusLabel;

    @FXML private TableView<Room> roomTable;
    @FXML private TableColumn<Room, Integer> idColumn;
    @FXML private TableColumn<Room, String> roomNumberColumn;
    @FXML private TableColumn<Room, String> statusColumn;
    @FXML private TableColumn<Room, String> roomTypeColumn;
    @FXML private TableColumn<Room, Integer> floorColumn;
    @FXML private TableColumn<Room, Number> priceColumn;
    @FXML private TableColumn<Room, Number> maxOccupancyColumn;
    @FXML private TableColumn<Room, String> conditionColumn;
    @FXML private TableColumn<Room, String> accessibleColumn;
    @FXML private TableColumn<Room, String> bedTypeColumn;
    @FXML private TableColumn<Room, String> occupancyColumn;
    @FXML private TableColumn<Room, String> assignedStaffColumn;
    @FXML private TableColumn<Room, String> lastCleanedColumn;
    @FXML private TableColumn<Room, Void> actionsColumn;

    @FXML private VBox detailPane;
    @FXML private GridPane detailGrid;
    @FXML private TextField detailRoomNumber;
    @FXML private ComboBox<String> detailRoomType;
    @FXML private TextField detailFloor;
    @FXML private ComboBox<String> detailStatus;
    @FXML private ComboBox<String> detailOccupancy;
    @FXML private ComboBox<String> detailBedType;
    @FXML private ComboBox<String> detailView;
    @FXML private TextField detailPrice;
    @FXML private TextField detailAssignedStaff;
    @FXML private TextField detailMaxOccupancy;
    @FXML private TextField detailRoomSize;
    @FXML private ComboBox<String> detailCondition;
    @FXML private TextArea detailAmenities;
    @FXML private CheckBox checkSmoking;
    @FXML private CheckBox checkAccessible;

    private ObservableList<Room> masterData = FXCollections.observableArrayList();
    private FilteredList<Room> filteredData;
    private int rowsPerPage = 10;
    private Room currentEditingRoom = null;
    private boolean isCreatingNew = false;

    @FXML
    public void initialize() {
        setupTable();
        roomTable.setPlaceholder(UIUtil.createEmptyTablePlaceholder("No rooms found"));
        loadData();
        setupFormOptions();
        
        searchField.textProperty().addListener((obs, oldVal, newVal) -> updateFilter(newVal));

        pageSizeCombo.setItems(FXCollections.observableArrayList(10, 25, 50));
        pageSizeCombo.setValue(rowsPerPage);
        pageSizeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                rowsPerPage = newVal;
                updatePagination();
            }
        });
    }

    private void setupTable() {
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        roomNumberColumn.setCellValueFactory(cellData -> cellData.getValue().roomNumberProperty());
        statusColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());
        roomTypeColumn.setCellValueFactory(cellData -> cellData.getValue().roomTypeProperty());
        floorColumn.setCellValueFactory(cellData -> cellData.getValue().floorProperty().asObject());
        priceColumn.setCellValueFactory(cellData -> cellData.getValue().priceProperty());
        maxOccupancyColumn.setCellValueFactory(cellData -> cellData.getValue().maxOccupancyProperty());
        conditionColumn.setCellValueFactory(cellData -> cellData.getValue().conditionProperty());
        bedTypeColumn.setCellValueFactory(cellData -> cellData.getValue().bedTypeProperty());
        occupancyColumn.setCellValueFactory(cellData -> cellData.getValue().occupancyProperty());
        assignedStaffColumn.setCellValueFactory(cellData -> cellData.getValue().assignedStaffProperty());
        lastCleanedColumn.setCellValueFactory(cellData -> cellData.getValue().lastCleanedProperty());
        
        accessibleColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().isAccessible() ? "♿ Yes" : "No"));

        // Status coloring
        statusColumn.setCellFactory(column -> new TableCell<Room, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null); setStyle("");
                } else {
                    setText(item);
                    if ("Clean".equalsIgnoreCase(item)) setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                    else if ("Dirty".equalsIgnoreCase(item)) setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                    else if ("Maintenance".equalsIgnoreCase(item)) setStyle("-fx-text-fill: #f59e0b; -fx-font-weight: bold;");
                    else setStyle("-fx-text-fill: #3b82f6; -fx-font-weight: bold;");
                }
            }
        });

        // Actions Column
        actionsColumn.setCellFactory(column -> new TableCell<Room, Void>() {
            private final Button editBtn = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox pane = new HBox(5, editBtn, deleteBtn);
            {
                editBtn.getStyleClass().add("button-primary");
                editBtn.setStyle("-fx-padding: 3 8; -fx-font-size: 11px;");
                deleteBtn.getStyleClass().add("button-secondary");
                deleteBtn.setStyle("-fx-padding: 3 8; -fx-font-size: 11px;");
                pane.setAlignment(Pos.CENTER);
                editBtn.setOnAction(e -> showRoomDetails(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> handleDeleteSpecific(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        filteredData = new FilteredList<>(masterData, p -> true);
    }

    private void setupFormOptions() {
        detailStatus.setItems(FXCollections.observableArrayList("Clean", "Dirty", "In-Progress", "Maintenance"));
        detailOccupancy.setItems(FXCollections.observableArrayList("Occupied", "Unoccupied"));
        detailRoomType.setItems(FXCollections.observableArrayList("Standard", "Deluxe", "Suite", "Executive", "Family", "Presidential Suite"));
        detailBedType.setItems(FXCollections.observableArrayList("Single", "Twin", "Queen", "King", "Double-Double", "Triple"));
        detailView.setItems(FXCollections.observableArrayList("City", "Sea", "Garden", "Pool", "None", "Mountains"));
        detailCondition.setItems(FXCollections.observableArrayList("Excellent", "Good", "Fair", "Needs Maintenance", "Renovating"));
    }

    private void loadData() {
        masterData.setAll(RoomService.getAllRooms());
        updatePagination();
    }

    private void updateFilter(String query) {
        filteredData.setPredicate(room -> {
            if (query == null || query.isEmpty()) return true;
            String lower = query.toLowerCase();
            return room.getRoomNumber().toLowerCase().contains(lower) 
                || room.getStatus().toLowerCase().contains(lower)
                || room.getRoomType().toLowerCase().contains(lower);
        });
        updatePagination();
    }

    private void updatePagination() {
        int pageCount = (int) Math.ceil((double) filteredData.size() / rowsPerPage);
        pagination.setPageCount(pageCount == 0 ? 1 : pageCount);
        pagination.setPageFactory(this::createPage);
    }

    private Node createPage(int pageIndex) {
        int from = pageIndex * rowsPerPage;
        int to = Math.min(from + rowsPerPage, filteredData.size());
        SortedList<Room> sorted = new SortedList<>(FXCollections.observableArrayList(filteredData.subList(from, to)));
        sorted.comparatorProperty().bind(roomTable.comparatorProperty());
        roomTable.setItems(sorted);
        roomTable.setVisible(true); roomTable.setManaged(true);
        return new BorderPane(roomTable);
    }

    private void showRoomDetails(Room room) {
        currentEditingRoom = room;
        isCreatingNew = false;
        
        detailRoomNumber.setText(room.getRoomNumber());
        detailRoomType.setValue(room.getRoomType());
        detailFloor.setText(String.valueOf(room.getFloor()));
        detailStatus.setValue(room.getStatus());
        detailOccupancy.setValue(room.getOccupancy());
        detailBedType.setValue(room.getBedType());
        detailView.setValue(room.getView());
        detailPrice.setText(String.valueOf(room.getPrice()));
        detailAssignedStaff.setText(room.getAssignedStaff());
        detailMaxOccupancy.setText(String.valueOf(room.getMaxOccupancy()));
        detailRoomSize.setText(room.getRoomSize());
        detailCondition.setValue(room.getCondition());
        detailAmenities.setText(room.getAmenities());
        checkSmoking.setSelected(room.isSmoking());
        checkAccessible.setSelected(room.isAccessible());
        
        detailPane.setVisible(true); detailPane.setManaged(true);
        detailGrid.setDisable(false); statusLabel.setText("");
    }

    @FXML
    private void handleCancelDetail() {
        detailPane.setVisible(false); detailPane.setManaged(false);
        roomTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleAdd() {
        roomTable.getSelectionModel().clearSelection();
        isCreatingNew = true;
        currentEditingRoom = new Room(0, "", "Maintenance", "Unoccupied", "", "Standard", 1, "Queen", "None", false, 0.0, "", "", 2, "", false, "Excellent");
        
        detailPane.setVisible(true); detailPane.setManaged(true);
        detailGrid.setDisable(false);
        
        detailRoomNumber.clear(); detailPrice.clear(); detailAssignedStaff.clear();
        detailMaxOccupancy.setText("2"); detailRoomSize.clear(); detailAmenities.clear();
        detailRoomType.setValue("Standard"); detailStatus.setValue("Maintenance");
        detailOccupancy.setValue("Unoccupied"); detailBedType.setValue("Queen");
        detailView.setValue("None"); detailCondition.setValue("Excellent");
        checkSmoking.setSelected(false); checkAccessible.setSelected(false);
        
        statusLabel.setText(""); detailRoomNumber.requestFocus();
    }

    @FXML
    private void handleDelete() {
        handleDeleteSpecific(roomTable.getSelectionModel().getSelectedItem());
    }

    private void handleDeleteSpecific(Room room) {
        if (room != null) {
            UIUtil.showConfirmationDialog("Delete Room", "Are you sure you want to delete Room " + room.getRoomNumber() + "?\nThis action cannot be undone.", () -> {
                RoomService.deleteRoom(room.getId());
                loadData(); 
                handleCancelDetail();
                UIUtil.showToast("Room deleted successfully.", detailPane.getParent());
            });
        }
    }

    @FXML
    private void handleSave() {
        try {
            if (detailRoomNumber.getText().isEmpty()) {
                statusLabel.setText("Room number is required.");
                statusLabel.setStyle("-fx-text-fill: red;"); return;
            }

            currentEditingRoom.setRoomNumber(detailRoomNumber.getText());
            currentEditingRoom.setRoomType(detailRoomType.getValue());
            currentEditingRoom.setFloor(Integer.parseInt(detailFloor.getText()));
            currentEditingRoom.setStatus(detailStatus.getValue());
            currentEditingRoom.setOccupancy(detailOccupancy.getValue());
            currentEditingRoom.setBedType(detailBedType.getValue());
            currentEditingRoom.setView(detailView.getValue());
            currentEditingRoom.setPrice(Double.parseDouble(detailPrice.getText()));
            currentEditingRoom.setAssignedStaff(detailAssignedStaff.getText());
            currentEditingRoom.setMaxOccupancy(Integer.parseInt(detailMaxOccupancy.getText()));
            currentEditingRoom.setRoomSize(detailRoomSize.getText());
            currentEditingRoom.setCondition(detailCondition.getValue());
            currentEditingRoom.setAmenities(detailAmenities.getText());
            currentEditingRoom.setSmoking(checkSmoking.isSelected());
            currentEditingRoom.setAccessible(checkAccessible.isSelected());

            if (isCreatingNew) RoomService.addRoom(currentEditingRoom);
            else RoomService.updateRoom(currentEditingRoom);
            
            UIUtil.showToast("Global standards updated successfully!", detailPane.getParent());
            statusLabel.setText("");
            loadData();
            
            PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
            pause.setOnFinished(e -> handleCancelDetail());
            pause.play();
            
        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid number format in numeric fields.");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    public void applyFilter(String filterValue) {
        if (searchField != null) {
            searchField.setText(filterValue);
        }
    }
}
