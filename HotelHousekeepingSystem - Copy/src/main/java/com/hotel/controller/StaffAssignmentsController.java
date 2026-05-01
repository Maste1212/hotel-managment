package com.hotel.controller;

import com.hotel.model.Booking;
import com.hotel.model.User;
import com.hotel.service.AuthService;
import com.hotel.service.BookingService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

import java.util.List;

public class StaffAssignmentsController {

    @FXML private TableView<Booking> assignmentTable;
    @FXML private TableColumn<Booking, String> roomCol;
    @FXML private TableColumn<Booking, String> guestCol;
    @FXML private TableColumn<Booking, String> addressCol;
    @FXML private TableColumn<Booking, String> phoneCol;
    @FXML private TableColumn<Booking, String> checkInCol;
    @FXML private TableColumn<Booking, String> statusCol;

    @FXML private HBox detailBox;
    @FXML private Label detailedAddress;
    @FXML private Label statusLabel;

    private User currentStaff;
    private ObservableList<Booking> assignmentData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        currentStaff = AuthService.getCurrentUser();
        setupColumns();
        loadData();

        assignmentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                detailBox.setVisible(true);
                detailBox.setManaged(true);
                detailedAddress.setText(newV.getGuestAddress());
            } else {
                detailBox.setVisible(false);
                detailBox.setManaged(false);
            }
        });
    }

    private void setupColumns() {
        roomCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getRoomNumber()));
        guestCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getGuestName()));
        addressCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getGuestAddress()));
        phoneCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
            d.getValue().getGuestPhone() == null ? "N/A" : d.getValue().getGuestPhone()
        ));
        checkInCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getCheckIn().toString()));
        statusCol.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getStatus()));
    }

    @FXML
    private void handleRefresh() {
        loadData();
        statusLabel.setText("Assignments updated.");
    }

    private void loadData() {
        if (currentStaff == null) return;
        List<Booking> list = BookingService.getBookingsByStaff(currentStaff.getUsername());
        assignmentData.setAll(list);
        assignmentTable.setItems(assignmentData);
    }
}
