package com.hotel.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class AboutUsController {

    @FXML private Label versionLabel;

    @FXML
    public void initialize() {
        versionLabel.setText("System Version: 2.0.4 Premium");
    }

    @FXML
    private void openWebsite() {
        // Placeholder for opening system website
    }
}
