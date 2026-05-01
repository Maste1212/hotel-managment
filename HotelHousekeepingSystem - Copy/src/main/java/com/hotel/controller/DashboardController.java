package com.hotel.controller;

import com.hotel.model.Room;
import com.hotel.service.CleaningService;
import com.hotel.service.RoomService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.FlowPane;
import javafx.util.Duration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardController {

    @FXML private PieChart taskCompletionChart;
    @FXML private StackedBarChart<String, Number> productivityChart;
    @FXML private FlowPane roomStatusGrid;
    @FXML private ListView<String> inventoryAlertsList;
    @FXML private Label efficiencyLabel;
    
    // Summary Stat Labels
    @FXML private Label totalRoomsLabel;
    @FXML private Label dirtyRoomsLabel;
    @FXML private Label maintenanceLabel;
    @FXML private Label lowStockLabel;

    private Timeline refreshTimeline;

    @FXML
    public void initialize() {
        // We delay the refresh slightly to ensure the view is actually visible before starting the logic
        javafx.application.Platform.runLater(() -> {
            refreshDashboard();
            setupAutoRefresh();
        });
    }

    private void setupAutoRefresh() {
        refreshTimeline = new Timeline(new KeyFrame(Duration.seconds(10), event -> {
            refreshDashboard();
        }));
        refreshTimeline.setCycleCount(Timeline.INDEFINITE);
        refreshTimeline.play();
    }

    public void refreshDashboard() {
        List<Room> allRooms = RoomService.getAllRooms();

        // 1. Populate Live Room Status Grid
        roomStatusGrid.getChildren().clear();
        for (Room room : allRooms) {
            Button btn = new Button(room.getRoomNumber() + "\n" + room.getStatus());
            btn.setPrefSize(80, 80);
            
            // Apply color based on status
            String bgColor = "#94a3b8"; // Default gray
            switch (room.getStatus().toLowerCase()) {
                case "clean": bgColor = "#22c55e"; break; // Green
                case "dirty": bgColor = "#ef4444"; break; // Red
                case "in-progress": bgColor = "#eab308"; break; // Yellow
                case "maintenance": bgColor = "#a855f7"; break; // Purple
            }
            btn.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: white; -fx-font-weight: bold;");
            roomStatusGrid.getChildren().add(btn);
        }

        // 2. Populate PieChart (Status count)
        Map<String, Long> statusCounts = allRooms.stream()
                .collect(Collectors.groupingBy(Room::getStatus, Collectors.counting()));
        
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        statusCounts.forEach((status, count) -> pieData.add(new PieChart.Data(status, count)));
        taskCompletionChart.setData(pieData);

        // 3. Populate StackedBarChart (Staff vs Room Status)
        productivityChart.getData().clear();
        Map<String, Map<String, Long>> staffStats = allRooms.stream()
                .filter(r -> r.getAssignedStaff() != null && !r.getAssignedStaff().isEmpty())
                .collect(Collectors.groupingBy(
                        Room::getAssignedStaff,
                        Collectors.groupingBy(Room::getStatus, Collectors.counting())
                ));

        for (String status : new String[]{"Clean", "Dirty", "In-Progress", "Maintenance"}) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(status);
            staffStats.forEach((staff, stats) -> {
                long count = stats.getOrDefault(status, 0L);
                if (count > 0 || staffStats.get(staff).values().stream().mapToLong(Long::longValue).sum() > 0) {
                    series.getData().add(new XYChart.Data<>(staff, count));
                }
            });
            productivityChart.getData().add(series);
        }

        // 4. Populate Inventory & Maintenance Alerts
        inventoryAlertsList.getItems().clear();
        
        // Inventory Alerts
        List<com.hotel.model.Inventory> allInventory = com.hotel.service.InventoryService.getAllInventory();
        long lowStockCount = allInventory.stream().filter(i -> i.getQuantity() <= i.getThreshold()).count();
        lowStockLabel.setText(String.valueOf(lowStockCount));

        if (allInventory.isEmpty() && lowStockCount == 0) {
            // inventoryAlertsList.getItems().add("No inventory alerts.");
        } else {
            for (com.hotel.model.Inventory item : allInventory) {
                if (item.getQuantity() <= item.getThreshold()) {
                    inventoryAlertsList.getItems().add("⚠️ Low Stock: " + item.getItemName() + " (" + item.getQuantity() + ")");
                }
            }
        }

        // Maintenance Alerts
        List<com.hotel.model.MaintenanceLog> mLogs = com.hotel.service.MaintenanceService.getAllLogs();
        long pendingMaint = mLogs.stream().filter(l -> !"Completed".equalsIgnoreCase(l.getStatus())).count();
        maintenanceLabel.setText(String.valueOf(pendingMaint));
        
        for (com.hotel.model.MaintenanceLog log : mLogs) {
            if (!"Completed".equalsIgnoreCase(log.getStatus())) {
                inventoryAlertsList.getItems().add("🔧 Maintenance: Room " + log.getRoomNumber() + " - " + log.getStatus());
            }
        }
        
        if (inventoryAlertsList.getItems().isEmpty()) {
            inventoryAlertsList.getItems().add("All systems operational. No active alerts.");
        }

        // 5. Update Stat Cards (General)
        totalRoomsLabel.setText(String.valueOf(allRooms.size()));
        long dirtyCount = allRooms.stream().filter(r -> "Dirty".equalsIgnoreCase(r.getStatus())).count();
        dirtyRoomsLabel.setText(String.valueOf(dirtyCount));

        // 6. Update Efficiency Metrics
        double avgTime = CleaningService.getAverageCleaningTime();
        efficiencyLabel.setText(String.format("Cleaning Efficiency: %.1fm", avgTime));
    }

    public void stopRefresh() {
        if (refreshTimeline != null) {
            refreshTimeline.stop();
        }
    }

    @FXML
    public void handleTotalRoomsClick() {
        MainController.getInstance().showRoomManagement();
    }

    @FXML
    public void handleDirtyRoomsClick() {
        MainController.getInstance().showRoomManagement("Dirty");
    }

    @FXML
    public void handleMaintenanceClick() {
        MainController.getInstance().showRoomManagement("Maintenance");
    }

    @FXML
    public void handleLowInventoryClick() {
        MainController.getInstance().showInventory();
    }
}
