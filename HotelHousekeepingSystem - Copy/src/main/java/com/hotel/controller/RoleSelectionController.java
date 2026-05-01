package com.hotel.controller;

import com.hotel.HotelApp;
import com.hotel.service.AuthService;
import javafx.fxml.FXML;
import java.io.IOException;

public class RoleSelectionController {

    @FXML
    public void handleAdminSelection() {
        proceedToLogin("Admin");
    }

    @FXML
    public void handleStaffSelection() {
        proceedToLogin("Staff");
    }

    @FXML
    public void handleUserSelection() {
        proceedToLogin("User");
    }

    @FXML
    public void handleMinimize(javafx.event.ActionEvent event) {
        com.hotel.util.WindowUtil.minimize((javafx.scene.Node) event.getSource());
    }

    @FXML
    public void handleMaximize(javafx.event.ActionEvent event) {
        com.hotel.util.WindowUtil.toggleMaximize((javafx.scene.Node) event.getSource());
    }

    @FXML
    public void handleExit() {
        com.hotel.util.WindowUtil.exit();
    }

    private void proceedToLogin(String role) {
        try {
            AuthService.setPendingRole(role);
            HotelApp.setRoot("view/Login");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
