package com.hotel.util;

import javafx.scene.Node;
import javafx.stage.Stage;

public class WindowUtil {

    public static void minimize(Node node) {
        Stage stage = (Stage) node.getScene().getWindow();
        stage.setIconified(true);
    }

    public static void toggleMaximize(Node node) {
        Stage stage = (Stage) node.getScene().getWindow();
        stage.setMaximized(!stage.isMaximized());
    }

    public static void exit() {
        System.exit(0);
    }
}
