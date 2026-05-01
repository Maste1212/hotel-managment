package com.hotel.controller;

import com.hotel.model.User;
import com.hotel.service.AuthService;
import com.hotel.service.StaffRequestService;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.util.Duration;

import javafx.scene.layout.FlowPane;
import javafx.scene.control.Button;
import javafx.util.Duration;
import java.util.List;

public class GuestServicesController {

    @FXML private Label statusLabel;
    @FXML private FlowPane roomGrid;

    private User currentUser;
    private String selectedRoomNumber = null;

    @FXML
    public void initialize() {
        currentUser = AuthService.getCurrentUser();
        refreshRoomBoard();
    }

    private void refreshRoomBoard() {
        roomGrid.getChildren().clear();
        List<com.hotel.model.Room> rooms = com.hotel.service.RoomService.getAllRooms();
        
        for (com.hotel.model.Room room : rooms) {
            Button btn = new Button(room.getRoomNumber());
            btn.setPrefSize(70, 70);
            
            boolean isFree = "Clean".equalsIgnoreCase(room.getStatus()) && "Unoccupied".equalsIgnoreCase(room.getOccupancy());
            
            String color = isFree ? "#22c55e" : "#94a3b8"; // Green if free, Gray if occupied
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 8;");
            
            btn.setOnAction(e -> {
                selectedRoomNumber = room.getRoomNumber();
                showSuccess("Target Room: " + selectedRoomNumber + " selected for orders.");
                // Highlight selected
                roomGrid.getChildren().forEach(n -> n.setOpacity(0.6));
                btn.setOpacity(1.0);
                btn.setStyle(btn.getStyle() + "-fx-border-color: #3b82f6; -fx-border-width: 3; -fx-border-radius: 8;");
            });
            
            roomGrid.getChildren().add(btn);
        }
    }

    @FXML
    private void handleCleaning() {
        submitServiceRequest("General", "Requesting a thorough room cleaning service.");
    }

    @FXML
    private void handleLaundry() {
        submitServiceRequest("Supplies", "Requesting express laundry laundry and ironing service.");
    }

    @FXML
    private void handleTowels() {
        submitServiceRequest("Supplies", "Requesting extra fresh towels and face cloths.");
    }

    @FXML
    private void handleToiletries() {
        submitServiceRequest("Supplies", "Requesting a refill of essential toiletries (Soap, Shampoo, etc.).");
    }

    @FXML
    private void handleMaintenance() {
        submitServiceRequest("Maintenance", "Checking for maintenance needs (Repair/Fix request).");
    }

    @FXML
    private void handleHelp() {
        // Redirect to full request center for custom messages
        MainController.getInstance().showRequests();
    }

    private void submitServiceRequest(String category, String message) {
        if (currentUser == null) return;
        
        String finalMessage = message;
        if (selectedRoomNumber != null) {
            finalMessage = "[ROOM " + selectedRoomNumber + "] " + message;
        }

        StaffRequestService.submitRequest(
            currentUser.getUsername(),
            "USER",
            "STAFF",
            category,
            finalMessage
        );

        showSuccess("Order placed successfully for Room " + (selectedRoomNumber != null ? selectedRoomNumber : "N/A") + "!");
    }

    private void showSuccess(String msg) {
        statusLabel.setText(msg);
        PauseTransition pause = new PauseTransition(Duration.seconds(4));
        pause.setOnFinished(e -> statusLabel.setText(""));
        pause.play();
    }
}
