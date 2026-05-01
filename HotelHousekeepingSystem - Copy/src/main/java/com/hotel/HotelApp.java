package com.hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import com.hotel.service.DatabaseService;
import com.hotel.service.UserService;

public class HotelApp extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {

        // Connect to SQLite and initialise all tables automatically
        try {
            System.out.println("Connecting to SQLite database...");
            DatabaseService.getConnection();
            UserService.seedDefaultAdmin();
        } catch (SQLException e) {
            System.err.println("CRITICAL: Database connection failed: " + e.getMessage());
            e.printStackTrace();
        }

        // Go straight to Role Selection screen (Application entry)
        System.out.println("Loading Role Selection View...");
        FXMLLoader fxmlLoader = new FXMLLoader(HotelApp.class.getResource("/com/hotel/view/RoleSelection.fxml"));
        scene = new Scene(fxmlLoader.load(), 1024, 768);

        stage.setTitle("Hotel Housekeeping System - Database Setup");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMaximized(true);
        stage.setMinWidth(1024);
        stage.setMinHeight(768);
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    /** Used by DbConfigController after external DB connection is established. */
    public static void launchMainApp(Stage stage) throws IOException {
        System.out.println("Database ready. Loading Role Selection View...");
        FXMLLoader loader = new FXMLLoader(HotelApp.class.getResource("/com/hotel/view/RoleSelection.fxml"));
        scene.setRoot(loader.load());
        stage.setTitle("Hotel Housekeeping System - Role Selection");
    }

    private static Parent loadFXML(String fxml) throws IOException {
        String path = fxml.startsWith("/") ? fxml : "/com/hotel/" + fxml;
        if (!path.endsWith(".fxml")) path += ".fxml";
        
        java.net.URL res = HotelApp.class.getResource(path);
        if (res == null) {
            throw new IOException("FXML file not found: " + path);
        }
        FXMLLoader fxmlLoader = new FXMLLoader(res);
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
