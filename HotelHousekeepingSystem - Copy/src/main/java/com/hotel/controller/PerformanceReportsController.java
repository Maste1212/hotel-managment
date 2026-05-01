package com.hotel.controller;

import com.hotel.model.StaffRequest;
import com.hotel.service.StaffRequestService;
import com.hotel.service.UserActivityService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.hotel.util.UIUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class PerformanceReportsController {

    @FXML private Label dailyUserLabel;
    @FXML private Label avgRatingLabel;
    @FXML private Label resolvedCountLabel;

    @FXML private ComboBox<String> periodCombo;
    @FXML private TextField staffFilterField;

    @FXML private TableView<StaffRequest> performanceTable;
    @FXML private TableColumn<StaffRequest, String> dateCol;
    @FXML private TableColumn<StaffRequest, String> guestCol;
    @FXML private TableColumn<StaffRequest, String> orderCol;
    @FXML private TableColumn<StaffRequest, String> staffCol;
    @FXML private TableColumn<StaffRequest, Number> ratingCol;
    @FXML private TableColumn<StaffRequest, String> feedbackCol;

    private ObservableList<StaffRequest> masterList = FXCollections.observableArrayList();
    private FilteredList<StaffRequest> filteredData;

    @FXML
    public void initialize() {
        setupTable();
        periodCombo.setItems(FXCollections.observableArrayList("Today", "Last 7 Days", "This Month", "All Time (5 Years)"));
        periodCombo.setValue("Today");
        
        performanceTable.setPlaceholder(UIUtil.createEmptyTablePlaceholder("No performance records found"));

        loadData();

        staffFilterField.textProperty().addListener((obs, oldVal, newVal) -> {
            applyFilters();
        });
    }

    private void setupTable() {
        dateCol.setCellValueFactory(data -> data.getValue().createdAtProperty());
        guestCol.setCellValueFactory(data -> data.getValue().staffNameProperty());
        orderCol.setCellValueFactory(data -> data.getValue().messageProperty());
        staffCol.setCellValueFactory(data -> data.getValue().handledByProperty());
        ratingCol.setCellValueFactory(data -> data.getValue().ratingProperty());
        feedbackCol.setCellValueFactory(data -> data.getValue().feedbackProperty());
    }

    @FXML
    public void loadData() {
        // 1. Load Aggregate Stats (Daily)
        dailyUserLabel.setText(String.valueOf(UserActivityService.getDailyUserCount()));

        // 2. Load Table records
        List<StaffRequest> allRequests = StaffRequestService.getAllRequests();
        
        // Filter by role (Only user orders are typically "serviced" by staff and rated)
        List<StaffRequest> filteredByContext = allRequests.stream()
            .filter(r -> "USER".equals(r.getSenderRole()))
            .collect(Collectors.toList());

        // Period Filtering logic
        String period = periodCombo.getValue();
        LocalDateTime threshold = LocalDateTime.now();
        final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        List<StaffRequest> periodFiltered = filteredByContext.stream().filter(r -> {
            if ("All Time (5 Years)".equals(period)) return true;
            
            try {
                LocalDateTime reqDate = LocalDateTime.parse(r.getCreatedAt(), formatter);
                if ("Today".equals(period)) {
                    return reqDate.toLocalDate().isEqual(LocalDate.now());
                } else if ("Last 7 Days".equals(period)) {
                    return reqDate.isAfter(LocalDateTime.now().minusDays(7));
                } else if ("This Month".equals(period)) {
                    return reqDate.getMonth() == LocalDate.now().getMonth() && reqDate.getYear() == LocalDate.now().getYear();
                }
            } catch (Exception e) {
                return true; // Fallback if date parsing fails
            }
            return true;
        }).collect(Collectors.toList());

        masterList.setAll(periodFiltered);
        filteredData = new FilteredList<>(masterList, p -> true);
        performanceTable.setItems(filteredData);

        // 3. Late stats calculation based on Period
        updateStats(periodFiltered);
        applyFilters();
    }

    private void updateStats(List<StaffRequest> list) {
        long resolved = list.stream().filter(r -> "Resolved".equalsIgnoreCase(r.getStatus())).count();
        resolvedCountLabel.setText(String.valueOf(resolved));

        double avg = list.stream()
            .filter(r -> r.getRating() > 0)
            .mapToInt(StaffRequest::getRating)
            .average()
            .orElse(0.0);
        avgRatingLabel.setText(String.format("%.1f", avg));
    }

    private void applyFilters() {
        if (filteredData == null) return;
        String filter = staffFilterField.getText();

        filteredData.setPredicate(request -> {
            if (filter == null || filter.isEmpty()) return true;
            String lowerFilter = filter.toLowerCase();
            
            String handledBy = request.getHandledBy();
            if (handledBy != null && handledBy.toLowerCase().contains(lowerFilter)) {
                return true;
            }
            return false;
        });
    }
}
