package com.hotel.controller;

import com.hotel.model.Booking;
import com.hotel.model.Room;
import com.hotel.service.BookingService;
import com.hotel.service.RoomService;
import com.hotel.service.UserService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import com.hotel.util.UIUtil;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class AdminBookingController {

    @FXML private TableView<Booking> bookingTable;
    @FXML private TableColumn<Booking, String> vipCol;
    @FXML private TableColumn<Booking, String> guestCol;
    @FXML private TableColumn<Booking, String> nationalityCol;
    @FXML private TableColumn<Booking, String> roomCol;
    @FXML private TableColumn<Booking, String> paxCol;
    @FXML private TableColumn<Booking, String> emailCol;
    @FXML private TableColumn<Booking, String> phoneCol;
    @FXML private TableColumn<Booking, String> idNumCol;
    @FXML private TableColumn<Booking, String> checkInCol;
    @FXML private TableColumn<Booking, String> checkOutCol;
    @FXML private TableColumn<Booking, Number> amountCol;
    @FXML private TableColumn<Booking, String> statusCol;
    @FXML private TableColumn<Booking, String> staffCol;

    @FXML private VBox assignmentPanel;
    @FXML private VBox detailsPanel;
    @FXML private ComboBox<String> staffCombo;
    @FXML private TextArea requestsText;
    @FXML private Label statusLabel;

    // Direct Entry Form Fields
    @FXML private VBox detailFormPane;
    @FXML private TextField formGuestName;
    @FXML private TextField formEmail;
    @FXML private TextField formPhone;
    @FXML private TextField formNationality;
    @FXML private TextField formIdNum;
    @FXML private ComboBox<String> formRoomCombo;
    @FXML private DatePicker formCheckIn;
    @FXML private DatePicker formCheckOut;
    @FXML private TextField formAdults;
    @FXML private TextField formChildren;
    @FXML private TextField formAmount;
    @FXML private CheckBox formVipCheck;
    @FXML private TextArea formRequests;
    @FXML private Label formStatusLabel;

    private ObservableList<Booking> bookingData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupColumns();
        bookingTable.setPlaceholder(UIUtil.createEmptyTablePlaceholder("No reservations found"));
        loadData();
        loadStaff();

        bookingTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                assignmentPanel.setVisible(true);
                assignmentPanel.setManaged(true);
                detailsPanel.setVisible(true);
                detailsPanel.setManaged(true);
                
                staffCombo.setValue(newV.getAssignedStaff());
                requestsText.setText(newV.getSpecialRequests() == null || newV.getSpecialRequests().isEmpty() ? 
                                    "No special requests logged." : newV.getSpecialRequests());
            } else {
                assignmentPanel.setVisible(false);
                assignmentPanel.setManaged(false);
                detailsPanel.setVisible(false);
                detailsPanel.setManaged(false);
            }
        });

        // Set default dates
        formCheckIn.setValue(LocalDate.now());
        formCheckOut.setValue(LocalDate.now().plusDays(1));
    }

    private void setupColumns() {
        vipCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isVipStatus() ? "⭐ VIP" : ""));
        guestCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGuestName()));
        nationalityCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNationality()));
        roomCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRoomNumber()));
        paxCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAdults() + "A / " + d.getValue().getChildren() + "C"));
        emailCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGuestEmail()));
        phoneCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGuestPhone()));
        idNumCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getIdNumber()));
        checkInCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCheckIn().toString()));
        checkOutCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCheckOut().toString()));
        amountCol.setCellValueFactory(d -> new javafx.beans.property.SimpleDoubleProperty(d.getValue().getTotalAmount()));
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        staffCol.setCellValueFactory(d -> new SimpleStringProperty(
            d.getValue().getAssignedStaff() == null ? "Not Assigned" : d.getValue().getAssignedStaff()
        ));

        statusCol.setCellFactory(column -> new TableCell<Booking, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("Confirmed".equalsIgnoreCase(item)) setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                    else if ("Pending".equalsIgnoreCase(item)) setStyle("-fx-text-fill: #eab308; -fx-font-weight: bold;");
                    else setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
                }
            }
        });
    }

    @FXML
    private void handleRefresh() {
        loadData();
        UIUtil.showToast("Hub refreshed.", bookingTable);
        statusLabel.setText("");
    }

    @FXML
    private void handleAdd() {
        detailFormPane.setVisible(true);
        detailFormPane.setManaged(true);
        clearForm();
        loadAvailableRooms();
    }

    @FXML
    private void handleDelete() {
        Booking selected = bookingTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Please select an entry to delete.");
            statusLabel.setStyle("-fx-text-fill: #ef4444;");
            return;
        }

        UIUtil.showConfirmationDialog("Delete Reservation", "Delete reservation for " + selected.getGuestName() + "?", () -> {
            if (BookingService.deleteBooking(selected.getId())) {
                UIUtil.showToast("Entry deleted successfully.", bookingTable);
                statusLabel.setText("");
                loadData();
            } else {
                statusLabel.setText("Failed to delete entry.");
                statusLabel.setStyle("-fx-text-fill: #ef4444;");
            }
        });
    }

    @FXML
    private void handleSaveEntry() {
        try {
            if (formGuestName.getText().isEmpty() || formRoomCombo.getValue() == null) {
                formStatusLabel.setText("Error: Name and Room are required.");
                formStatusLabel.setStyle("-fx-text-fill: #ef4444;");
                return;
            }

            Booking b = new Booking(
                0,
                formRoomCombo.getValue(),
                formGuestName.getText(),
                "", // Address
                formPhone.getText(),
                null,
                formCheckIn.getValue(),
                formCheckOut.getValue(),
                "Confirmed",
                formEmail.getText(),
                formNationality.getText(),
                formIdNum.getText(),
                Integer.parseInt(formAdults.getText().isEmpty() ? "1" : formAdults.getText()),
                Integer.parseInt(formChildren.getText().isEmpty() ? "0" : formChildren.getText()),
                Double.parseDouble(formAmount.getText().isEmpty() ? "0.0" : formAmount.getText()),
                formRequests.getText(),
                formVipCheck.isSelected()
            );

            if (BookingService.createBooking(b)) {
                loadData();
                handleCancelForm();
                UIUtil.showToast("Manual entry registered for " + b.getGuestName(), bookingTable);
                formStatusLabel.setText("");
            } else {
                formStatusLabel.setText("Database error during registration.");
            }
        } catch (NumberFormatException e) {
            formStatusLabel.setText("Error: Numeric fields (Pax, Amount) must be valid numbers.");
            formStatusLabel.setStyle("-fx-text-fill: #ef4444;");
        }
    }

    @FXML
    private void handleCancelForm() {
        detailFormPane.setVisible(false);
        detailFormPane.setManaged(false);
    }

    private void clearForm() {
        formGuestName.clear();
        formEmail.clear();
        formPhone.clear();
        formNationality.clear();
        formIdNum.clear();
        formAdults.setText("1");
        formChildren.setText("0");
        formAmount.setText("0.0");
        formVipCheck.setSelected(false);
        formRequests.clear();
        formStatusLabel.setText("");
    }

    private void loadAvailableRooms() {
        List<Room> rooms = RoomService.getAllRooms().stream()
                .filter(r -> "Clean".equalsIgnoreCase(r.getStatus()))
                .collect(Collectors.toList());
        formRoomCombo.setItems(FXCollections.observableArrayList(
            rooms.stream().map(Room::getRoomNumber).collect(Collectors.toList())
        ));
    }

    @FXML
    private void handleAssign() {
        Booking selected = bookingTable.getSelectionModel().getSelectedItem();
        String staff = staffCombo.getValue();

        if (selected == null || staff == null || staff.isEmpty()) {
            statusLabel.setText("Please select a booking and a specialist.");
            statusLabel.setStyle("-fx-text-fill: #ef4444;");
            return;
        }

        if (BookingService.updateBookingAssignment(selected.getId(), staff)) {
            UIUtil.showToast("Staff assigned successfully!", bookingTable);
            statusLabel.setText("");
            loadData();
        }
    }

    private void loadData() {
        bookingData.setAll(BookingService.getAllBookings());
        bookingTable.setItems(bookingData);
    }

    private void loadStaff() {
        staffCombo.setItems(FXCollections.observableArrayList(UserService.getStaffUsernames()));
    }
}
