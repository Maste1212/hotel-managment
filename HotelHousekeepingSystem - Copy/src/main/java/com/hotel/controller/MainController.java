package com.hotel.controller;

import com.hotel.HotelApp;
import com.hotel.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import javafx.event.ActionEvent;
import java.io.IOException;

public class MainController {

    @FXML private StackPane contentArea;
    @FXML private javafx.scene.control.Button btnDashboard;
    @FXML private javafx.scene.control.Button btnInventory;
    @FXML private javafx.scene.control.Button btnRooms;
    @FXML private javafx.scene.control.Button btnReports;
    @FXML private javafx.scene.control.Button btnSync;
    @FXML private javafx.scene.control.Button btnRequests;
    @FXML private javafx.scene.control.Button btnServices;
    @FXML private javafx.scene.control.Button btnBooking;
    @FXML private javafx.scene.control.Button btnAdminBooking;
    @FXML private javafx.scene.control.Button btnStaffAssignments;
    @FXML private javafx.scene.control.Button btnPerformance;
    @FXML private javafx.scene.control.Button btnStaffManagement;

    @FXML private Label pageTitle;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;

    private static MainController instance;

    public static MainController getInstance() {
        return instance;
    }

    @FXML
    public void initialize() {
        instance = this;
        
        // Role-based visibility
        User user = com.hotel.service.AuthService.getCurrentUser();
        if (user != null) {
            userNameLabel.setText(user.getUsername());
            userRoleLabel.setText(user.getRole());
            
            String role = user.getRole().toUpperCase();
            
            // 1. ADMIN - Full System Access
            if ("ADMIN".equals(role)) {
                btnDashboard.setVisible(true);        btnDashboard.setManaged(true);
                btnAdminBooking.setVisible(true);      btnAdminBooking.setManaged(true);
                btnStaffManagement.setVisible(true);   btnStaffManagement.setManaged(true);
                btnInventory.setVisible(true);        btnInventory.setManaged(true);
                btnRooms.setVisible(true);            btnRooms.setManaged(true);
                btnReports.setVisible(true);          btnReports.setManaged(true);
                btnPerformance.setVisible(true);      btnPerformance.setManaged(true);
                btnRequests.setVisible(true);         btnRequests.setManaged(true);
                btnSync.setVisible(true);             btnSync.setManaged(true);
                
                // Hide Guest-only and Staff-only specific operational views
                btnServices.setVisible(false);         btnServices.setManaged(false);
                btnBooking.setVisible(false);          btnBooking.setManaged(false);
                btnStaffAssignments.setVisible(false);  btnStaffAssignments.setManaged(false);
            } 
            // 2. STAFF - Operational Access
            else if ("STAFF".equals(role)) {
                btnStaffAssignments.setVisible(true);  btnStaffAssignments.setManaged(true);
                btnRequests.setVisible(true);         btnRequests.setManaged(true);
                btnInventory.setVisible(true);        btnInventory.setManaged(true);
                btnInventory.setText("📦 My Assigned Rooms");
                
                // Hide Administrative tools
                btnDashboard.setVisible(false);       btnDashboard.setManaged(false);
                btnAdminBooking.setVisible(false);     btnAdminBooking.setManaged(false);
                btnStaffManagement.setVisible(false);  btnStaffManagement.setManaged(false);
                btnRooms.setVisible(false);           btnRooms.setManaged(false);
                btnReports.setVisible(false);         btnReports.setManaged(false);
                btnPerformance.setVisible(false);     btnPerformance.setManaged(false);
                btnSync.setVisible(false);            btnSync.setManaged(false);
                btnServices.setVisible(false);        btnServices.setManaged(false);
                btnBooking.setVisible(false);         btnBooking.setManaged(false);
            } 
            // 3. USER (Guest) - Service Access
            else {
                btnBooking.setVisible(true);          btnBooking.setManaged(true);
                btnServices.setVisible(true);         btnServices.setManaged(true);
                btnRequests.setVisible(true);         btnRequests.setManaged(true);
                
                // Hide All Management tools
                btnDashboard.setVisible(false);       btnDashboard.setManaged(false);
                btnAdminBooking.setVisible(false);     btnAdminBooking.setManaged(false);
                btnStaffManagement.setVisible(false);  btnStaffManagement.setManaged(false);
                btnInventory.setVisible(false);       btnInventory.setManaged(false);
                btnRooms.setVisible(false);           btnRooms.setManaged(false);
                btnReports.setVisible(false);         btnReports.setManaged(false);
                btnPerformance.setVisible(false);     btnPerformance.setManaged(false);
                btnSync.setVisible(false);            btnSync.setManaged(false);
                btnStaffAssignments.setVisible(false); btnStaffAssignments.setManaged(false);
            }
        }
        
        showHome();
    }

    public void showRoomManagement(String filter) {
        try {
            FXMLLoader loader = new FXMLLoader(HotelApp.class.getResource("/com/hotel/view/RoomManagement.fxml"));
            Parent view = loader.load();
            RoomMasterDetailController controller = loader.getController();
            controller.applyFilter(filter);
            
            if (contentArea != null) {
                contentArea.getChildren().setAll(view);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void showHome() {
        setPageTitle("Home / Overview");
        loadView("/com/hotel/view/Home.fxml");
    }

    @FXML
    public void showDashboard() {
        setPageTitle("Dashboard / Analytics");
        loadView("/com/hotel/view/Dashboard.fxml");
    }

    @FXML
    public void showInventory() {
        User user = com.hotel.service.AuthService.getCurrentUser();
        if (user != null && "STAFF".equalsIgnoreCase(user.getRole())) {
            showRoomManagement(user.getUsername());
        } else {
            setPageTitle("Management / Inventory");
            loadView("/com/hotel/view/InventoryManagement.fxml");
        }
    }

    @FXML
    public void showRoomManagement() {
        setPageTitle("Management / Rooms");
        loadView("/com/hotel/view/RoomManagement.fxml");
    }

    @FXML
    public void showReports() {
        setPageTitle("Reports / Maintenance");
        loadView("/com/hotel/view/Reports.fxml");
    }

    @FXML
    public void showRequests() {
        setPageTitle("Communication / Requests");
        loadView("/com/hotel/view/RequestCenter.fxml");
    }

    @FXML
    public void showDataSync() {
        setPageTitle("Settings / Data Sync");
        loadView("/com/hotel/view/ImportExport.fxml");
    }

    @FXML
    public void showAboutUs() {
        setPageTitle("Help / About Us");
        loadView("/com/hotel/view/AboutUs.fxml");
    }

    @FXML
    public void showServices() {
        setPageTitle("Guest Services / Order Menu");
        loadView("/com/hotel/view/GuestServices.fxml");
    }

    @FXML
    public void showBooking() {
        setPageTitle("Guest Services / Room Booking");
        loadView("/com/hotel/view/GuestBooking.fxml");
    }

    @FXML public void showStaffManagement() { loadView("/com/hotel/view/StaffManagement.fxml"); }
    @FXML public void showAdminBooking() { loadView("/com/hotel/view/AdminBookingManager.fxml"); }
    @FXML public void showStaffAssignments() { loadView("/com/hotel/view/StaffAssignments.fxml"); }

    @FXML
    public void showPerformance() {
        setPageTitle("Reports / Performance Dashboard");
        loadView("/com/hotel/view/PerformanceReports.fxml");
    }

    public void setPageTitle(String title) {
        if (pageTitle != null) {
            pageTitle.setText(title);
        }
    }

    @FXML
    public void handleLogout() {
        try {
            com.hotel.service.AuthService.logout();
            com.hotel.HotelApp.setRoot("view/RoleSelection");
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    private void loadView(String fxmlPath) {
        try {
            java.net.URL res = HotelApp.class.getResource(fxmlPath);
            if (res == null) {
                showErrorMessage("FXML not found: " + fxmlPath);
                return;
            }
            FXMLLoader loader = new FXMLLoader(res);
            Parent view = loader.load();
            if (contentArea != null) {
                contentArea.getChildren().setAll(view);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showErrorMessage("Error loading " + fxmlPath + ": " + e.getMessage());
        }
    }

    private void showErrorMessage(String message) {
        System.err.println(message);
        if (contentArea != null) {
            Label errorLabel = new Label(message);
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 16px; -fx-padding: 20px;");
            contentArea.getChildren().setAll(errorLabel);
        }
    }
    @FXML
    public void handleMinimize(ActionEvent event) {
        if (event.getSource() instanceof Parent) {
            com.hotel.util.WindowUtil.minimize((Parent) event.getSource());
        }
    }

    @FXML
    public void handleMaximize(ActionEvent event) {
        if (event.getSource() instanceof Parent) {
            com.hotel.util.WindowUtil.toggleMaximize((Parent) event.getSource());
        }
    }

    @FXML
    public void handleExit() {
        com.hotel.util.WindowUtil.exit();
    }
}
