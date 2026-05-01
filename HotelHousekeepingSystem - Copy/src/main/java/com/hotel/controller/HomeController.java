package com.hotel.controller;

import com.hotel.model.Room;
import com.hotel.service.RoomService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HomeController {

    @FXML private Label welcomeLabel;
    @FXML private Label timeLabel;
    
    @FXML private Label totalRoomsLabel;
    @FXML private Label occupiedLabel;
    @FXML private Label cleaningLabel;
    @FXML private Label maintenanceLabel;
    
    @FXML private javafx.scene.layout.HBox statsContainer;
    @FXML private javafx.scene.layout.HBox activityContainer;

    @FXML
    public void initialize() {
        // Date and Time Logic
        LocalDateTime now = LocalDateTime.now();
        int hour = now.getHour();
        String greeting;
        
        if (hour < 12) greeting = "Good Morning";
        else if (hour < 17) greeting = "Good Afternoon";
        else greeting = "Good Evening";
        
        com.hotel.model.User user = com.hotel.service.AuthService.getCurrentUser();
        String name = (user != null) ? user.getUsername() : "User";
        String role = (user != null) ? user.getRole().toUpperCase() : "USER";
        
        welcomeLabel.setText(greeting + ", " + name);
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy");
        timeLabel.setText(now.format(dtf));

        // Visibility Logic: Hide management info from non-admins
        if (!"ADMIN".equals(role)) {
            if (statsContainer != null) {
                statsContainer.setVisible(false);
                statsContainer.setManaged(false);
            }
            if (activityContainer != null) {
                activityContainer.setVisible(false);
                activityContainer.setManaged(false);
            }
        }

        // Stats Logic: Only run for admin
        if ("ADMIN".equals(role)) {
            javafx.application.Platform.runLater(this::updateStats);
        }
    }

    private void updateStats() {
        List<Room> rooms = RoomService.getAllRooms();
        
        long total = rooms.size();
        long occupied = rooms.stream().filter(r -> "Occupied".equals(r.getOccupancy())).count();
        long cleaning = rooms.stream().filter(r -> "Dirty".equals(r.getStatus())).count();
        long maintenance = rooms.stream().filter(r -> "Maintenance".equals(r.getStatus())).count();

        totalRoomsLabel.setText(String.valueOf(total));
        occupiedLabel.setText(String.valueOf(occupied));
        cleaningLabel.setText(String.valueOf(cleaning));
        maintenanceLabel.setText(String.valueOf(maintenance));
    }

    @FXML
    private void handleStatTotal() {
        MainController.getInstance().showRoomManagement("");
    }

    @FXML
    private void handleStatOccupied() {
        MainController.getInstance().showRoomManagement("Occupied");
    }

    @FXML
    private void handleStatCleaning() {
        MainController.getInstance().showRoomManagement("Dirty");
    }

    @FXML
    private void handleStatMaintenance() {
        MainController.getInstance().showRoomManagement("Maintenance");
    }

    @FXML
    private void handleQuickStats() {
        MainController.getInstance().showDashboard();
    }

    @FXML
    private void handleNewTask() {
        MainController.getInstance().showRoomManagement("");
    }
}
