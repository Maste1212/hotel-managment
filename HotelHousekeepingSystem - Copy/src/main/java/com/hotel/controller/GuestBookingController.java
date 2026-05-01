package com.hotel.controller;

import com.hotel.model.Booking;
import com.hotel.model.Room;
import com.hotel.model.User;
import com.hotel.service.AuthService;
import com.hotel.service.BookingService;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import com.hotel.util.UIUtil;
import java.time.LocalDate;
import java.util.List;

public class GuestBookingController {

    @FXML private DatePicker checkInPicker;
    @FXML private DatePicker checkOutPicker;
    @FXML private TextField addressField;
    @FXML private ComboBox<String> countryCodeCombo;
    @FXML private TextField phoneField;
    @FXML private FlowPane roomGrid;
    @FXML private Label statusLabel;

    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = AuthService.getCurrentUser();
        
        // Setup Country Codes
        countryCodeCombo.setItems(FXCollections.observableArrayList(
            "+251", "+1", "+44", "+971", "+254", "+255", "+256", "+27", "+91", "+86"
        ));
        countryCodeCombo.setValue("+251"); // Default to Ethiopia
        
        // Default dates: Today to Tomorrow
        checkInPicker.setValue(LocalDate.now());
        checkOutPicker.setValue(LocalDate.now().plusDays(2));
        
        // Listeners for auto-refresh
        checkInPicker.valueProperty().addListener((obs, oldV, newV) -> handleRefresh());
        checkOutPicker.valueProperty().addListener((obs, oldV, newV) -> handleRefresh());
        
        // Reset address field style on typing
        addressField.textProperty().addListener((obs, oldV, newV) -> {
            addressField.setStyle("");
        });

        // Reset phone field style on typing
        phoneField.textProperty().addListener((obs, oldV, newV) -> {
            phoneField.setStyle("");
        });
        
        handleRefresh();
    }

    @FXML
    private void handleRefresh() {
        LocalDate start = checkInPicker.getValue();
        LocalDate end = checkOutPicker.getValue();

        if (start == null || end == null) return;
        if (end.isBefore(start) || end.isEqual(start)) {
            showStatus("Error: Check-out must be after Check-in", true);
            roomGrid.getChildren().clear();
            return;
        }

        roomGrid.getChildren().clear();
        List<Room> available = BookingService.getAvailableRooms(start, end);
        
        if (available.isEmpty()) {
            roomGrid.getChildren().add(UIUtil.createEmptyTablePlaceholder("No rooms available for these dates."));
            return;
        }

        for (Room room : available) {
            VBox card = createRoomCard(room);
            roomGrid.getChildren().add(card);
        }
    }

    private VBox createRoomCard(Room room) {
        VBox card = new VBox(15);
        card.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        card.setPrefWidth(220);
        card.setAlignment(javafx.geometry.Pos.CENTER);

        Label icon = new Label("🛏️");
        icon.setStyle("-fx-font-size: 32px;");

        Label numLabel = new Label("Room " + room.getRoomNumber());
        numLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1e293b;");

        Label typeLabel = new Label("Premium Suite"); // Mock type
        typeLabel.setStyle("-fx-text-fill: #1d4ed8; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-color: #dbeafe; -fx-padding: 3 8; -fx-background-radius: 10;");

        Button bookBtn = new Button("Book Now");
        bookBtn.getStyleClass().add("button-primary");
        bookBtn.setMaxWidth(Double.MAX_VALUE);
        bookBtn.setOnAction(e -> handleBookRoom(room));

        card.getChildren().addAll(icon, numLabel, typeLabel, bookBtn);
        return card;
    }

    private void handleBookRoom(Room room) {
        if (currentUser == null) {
            showStatus("Error: Session expired. Please log in again.", true);
            return;
        }

        LocalDate start = checkInPicker.getValue();
        LocalDate end = checkOutPicker.getValue();
        String address = addressField.getText();
        String countryCode = countryCodeCombo.getValue();
        String mobile = phoneField.getText();

        if (address == null || address.trim().isEmpty()) {
            showStatus("Error: Please provide your address before booking.", true);
            addressField.setStyle("-fx-border-color: #ef4444; -fx-border-width: 2px; -fx-border-radius: 10px;");
            addressField.requestFocus();
            return;
        }

        if (mobile == null || mobile.trim().isEmpty() || !mobile.matches("9\\d{8}")) {
            showStatus("Error: Phone number must be 9 digits and start with 9 (e.g., 911223344).", true);
            phoneField.setStyle("-fx-border-color: #ef4444; -fx-border-width: 2px; -fx-border-radius: 10px;");
            phoneField.requestFocus();
            return;
        }

        String fullPhone = countryCode + " " + mobile;
        Booking booking = new Booking(0, room.getRoomNumber(), currentUser.getUsername(), address, fullPhone, null, start, end, "Confirmed");
        
        boolean success = BookingService.createBooking(booking);
        if (success) {
            showStatus("Booking Success: Room " + room.getRoomNumber() + " reserved!", false);
            handleRefresh(); // Update UI to remove booked room
        } else {
            showStatus("Error: Failed to process booking. Try again.", true);
        }
    }

    private void showStatus(String msg, boolean isError) {
        if (!isError) {
            UIUtil.showToast(msg, roomGrid);
            statusLabel.setText("");
        } else {
            statusLabel.setText(msg);
            statusLabel.setStyle("-fx-text-fill: #dc2626;");
            
            PauseTransition pause = new PauseTransition(Duration.seconds(5));
            pause.setOnFinished(e -> statusLabel.setText(""));
            pause.play();
        }
    }
}
