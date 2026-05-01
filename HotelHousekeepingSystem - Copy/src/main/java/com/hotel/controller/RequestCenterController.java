package com.hotel.controller;

import com.hotel.model.StaffRequest;
import com.hotel.model.User;
import com.hotel.service.AuthService;
import com.hotel.service.StaffRequestService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import com.hotel.util.UIUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RequestCenterController {

    @FXML private TableView<StaffRequest> requestTable;
    @FXML private TableColumn<StaffRequest, Number> idCol;
    @FXML private TableColumn<StaffRequest, String> staffCol;
    @FXML private TableColumn<StaffRequest, String> directionCol;
    @FXML private TableColumn<StaffRequest, String> categoryCol;
    @FXML private TableColumn<StaffRequest, String> statusCol;
    @FXML private TableColumn<StaffRequest, String> dateCol;

    @FXML private Label roleLabel;
    @FXML private VBox interactionPane;
    @FXML private Label interactionTitle;
    @FXML private VBox displayArea;
    @FXML private Label senderLabel;
    @FXML private TextArea messageDisplay;
    @FXML private Label recipientLabel;
    @FXML private TextArea responseDisplay;

    @FXML private VBox submitForm;
    @FXML private javafx.scene.layout.HBox recipientSelectionBox;
    @FXML private ComboBox<String> recipientCombo;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private TextArea messageInput;

    @FXML private VBox responseForm;
    @FXML private TextArea responseInput;
    
    @FXML private VBox feedbackForm;
    @FXML private ComboBox<String> ratingCombo;
    @FXML private TextArea feedbackInput;
    
    @FXML private TextField searchField;
    @FXML private ComboBox<Integer> pageSizeCombo;
    @FXML private Pagination pagination;
    
    @FXML private Label statusMessage;

    private ObservableList<StaffRequest> masterData = FXCollections.observableArrayList();
    private FilteredList<StaffRequest> filteredData;
    private int rowsPerPage = 10;
    private User currentUser;

    @FXML
    public void initialize() {
        currentUser = AuthService.getCurrentUser();
        if (currentUser == null) return;

        roleLabel.setText("Active Role: " + currentUser.getRole());
        setupTable();
        requestTable.setPlaceholder(UIUtil.createEmptyTablePlaceholder("No messages or requests found"));
        loadData();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            updateFilter(newVal);
        });

        pageSizeCombo.setItems(FXCollections.observableArrayList(10, 20, 50));
        pageSizeCombo.setValue(rowsPerPage);
        pageSizeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                rowsPerPage = newVal;
                updatePagination();
            }
        });

        requestTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showDetails(newVal);
            }
        });

        categoryCombo.setItems(FXCollections.observableArrayList("General", "Supplies", "Maintenance", "Help", "Urgent"));
        categoryCombo.setValue("General");
        
        ratingCombo.setItems(FXCollections.observableArrayList("1", "2", "3", "4", "5"));
        ratingCombo.setValue("5");
    }

    private void setupTable() {
        idCol.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        staffCol.setCellValueFactory(cellData -> cellData.getValue().staffNameProperty());
        categoryCol.setCellValueFactory(cellData -> cellData.getValue().categoryProperty());
        statusCol.setCellValueFactory(cellData -> cellData.getValue().statusProperty());
        dateCol.setCellValueFactory(cellData -> cellData.getValue().createdAtProperty());
        
        directionCol.setCellValueFactory(cellData -> {
            StaffRequest req = cellData.getValue();
            String sender = req.getSenderRole() == null ? "UNKNOWN" : req.getSenderRole();
            String recipient = req.getRecipientRole() == null ? "UNKNOWN" : req.getRecipientRole();
            return new javafx.beans.property.SimpleStringProperty(sender + " \u2192 " + recipient);
        });

        filteredData = new FilteredList<>(masterData, p -> true);
    }

    private void setupUI() {
        String role = currentUser.getRole().toUpperCase();
        
        if ("ADMIN".equals(role)) {
            submitForm.setVisible(true); submitForm.setManaged(true);
            recipientSelectionBox.setVisible(true); recipientSelectionBox.setManaged(true);
            recipientCombo.setItems(FXCollections.observableArrayList("STAFF")); // Admin only talks to Staff
            recipientCombo.setValue("STAFF");
            recipientCombo.setDisable(true); // Lock it
            interactionTitle.setText("Admin Command Center");
        } else if ("STAFF".equals(role)) {
            submitForm.setVisible(true); submitForm.setManaged(true);
            recipientSelectionBox.setVisible(true); recipientSelectionBox.setManaged(true);
            recipientCombo.setItems(FXCollections.observableArrayList("ADMIN", "USER"));
            recipientCombo.setValue("ADMIN");
            interactionTitle.setText("Staff Communication Hub");
        } else {
            // GUEST (USER)
            submitForm.setVisible(true); submitForm.setManaged(true);
            recipientSelectionBox.setVisible(true); recipientSelectionBox.setManaged(true);
            recipientCombo.setItems(FXCollections.observableArrayList("STAFF")); // Guest only talks to Staff
            recipientCombo.setValue("STAFF");
            recipientCombo.setDisable(true); // Lock it
            interactionTitle.setText("Guest Request Hub");
        }
        
        responseForm.setVisible(false);
        responseForm.setManaged(false);
    }

    @FXML
    public void loadData() {
        String role = currentUser.getRole().toUpperCase();
        java.util.LinkedHashSet<StaffRequest> itemsSet = new java.util.LinkedHashSet<>();

        if ("ADMIN".equals(role)) {
            itemsSet.addAll(StaffRequestService.getRequestsForRecipient("ADMIN")); 
            itemsSet.addAll(StaffRequestService.getRequestsBySender(currentUser.getUsername(), "ADMIN"));
        } else if ("STAFF".equals(role)) {
            itemsSet.addAll(StaffRequestService.getRequestsForRecipient("STAFF"));
            itemsSet.addAll(StaffRequestService.getRequestsBySender(currentUser.getUsername(), "STAFF"));
        } else {
            itemsSet.addAll(StaffRequestService.getRequestsBySender(currentUser.getUsername(), "USER"));
            itemsSet.addAll(StaffRequestService.getRequestsForRecipient("USER"));
        }
        
        masterData.setAll(itemsSet);
        updatePagination();
        setupUI(); // Refresh UI layout for role
    }

    private void updateFilter(String query) {
        filteredData.setPredicate(req -> {
            if (query == null || query.isEmpty()) return true;
            String lowerCaseFilter = query.toLowerCase();
            if (req.getStaffName().toLowerCase().contains(lowerCaseFilter)) return true;
            if (req.getMessage().toLowerCase().contains(lowerCaseFilter)) return true;
            if (req.getCategory().toLowerCase().contains(lowerCaseFilter)) return true;
            if (req.getStatus().toLowerCase().contains(lowerCaseFilter)) return true;
            return false;
        });
        updatePagination();
    }

    private void updatePagination() {
        int pageCount = (int) Math.ceil((double) filteredData.size() / rowsPerPage);
        pagination.setPageCount(pageCount <= 0 ? 1 : pageCount);
        pagination.setPageFactory(this::createPage);
    }

    private Node createPage(int pageIndex) {
        int fromIndex = pageIndex * rowsPerPage;
        int toIndex = Math.min(fromIndex + rowsPerPage, filteredData.size());
        
        if (fromIndex >= filteredData.size()) return new BorderPane(requestTable);

        SortedList<StaffRequest> sortedData = new SortedList<>(FXCollections.observableArrayList(filteredData.subList(fromIndex, toIndex)));
        sortedData.comparatorProperty().bind(requestTable.comparatorProperty());
        requestTable.setItems(sortedData);
        
        return new BorderPane(requestTable);
    }

    private void showDetails(StaffRequest request) {
        displayArea.setVisible(true);
        displayArea.setManaged(true);
        
        senderLabel.setText(request.getSenderRole() + " Message (" + request.getStaffName() + "):");
        messageDisplay.setText(request.getMessage());
        
        String response = request.getAdminResponse();
        recipientLabel.setText(request.getRecipientRole() + " Response:");
        
        if (response == null || response.isEmpty()) {
            responseDisplay.setText("Awaiting handling...");
            responseDisplay.setOpacity(0.5);
        } else {
            String handledInfo = (request.getHandledBy() != null && !request.getHandledBy().isEmpty()) 
                                 ? "\n(Handled by: " + request.getHandledBy() + ")" : "";
            responseDisplay.setText(response + handledInfo);
            responseDisplay.setOpacity(1.0);
        }

        // Display existing Feedback if present
        if (request.getRating() > 0) {
            String feedbackTxt = "\n--- GUEST FEEDBACK ---\nRating: " + request.getRating() + " stars\nSuggestion: " + request.getFeedback();
            responseDisplay.appendText(feedbackTxt);
        }

        // Determine if current user is the recipient (and thus can respond)
        String myRole = currentUser.getRole().toUpperCase();
        boolean isRecipient = myRole.equals(request.getRecipientRole());

        if (isRecipient && !"Resolved".equalsIgnoreCase(request.getStatus())) {
            interactionTitle.setText("Respond to " + request.getSenderRole());
            responseForm.setVisible(true);
            responseForm.setManaged(true);
            submitForm.setVisible(false);
            submitForm.setManaged(false);
            responseInput.setText(response == null ? "" : response);
            feedbackForm.setVisible(false);
            feedbackForm.setManaged(false);
        } else if ("USER".equals(myRole) && "Resolved".equalsIgnoreCase(request.getStatus()) && request.getRating() == 0) {
            // Guest can leave feedback on resolved requests that haven't been rated yet
            interactionTitle.setText("Rate Our Service");
            responseForm.setVisible(false);
            responseForm.setManaged(false);
            submitForm.setVisible(false);
            submitForm.setManaged(false);
            feedbackForm.setVisible(true);
            feedbackForm.setManaged(true);
        } else {
            responseForm.setVisible(false);
            responseForm.setManaged(false);
            feedbackForm.setVisible(false);
            feedbackForm.setManaged(false);
        }
    }

    @FXML
    public void handleSubmit() {
        String recipient = recipientCombo.getValue();
        String category = categoryCombo.getValue();
        String msg = messageInput.getText();

        if (msg == null || msg.trim().isEmpty()) {
            showStatus("Please enter a message.", true);
            return;
        }

        StaffRequestService.submitRequest(
            currentUser.getUsername(), 
            currentUser.getRole().toUpperCase(), 
            recipient, 
            category, 
            msg
        );
        
        messageInput.clear();
        showStatus("Message sent to " + recipient + "!", false);
        loadData();
    }

    @FXML
    public void handleAccept() {
        StaffRequest selected = requestTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        
        StaffRequestService.updateResponse(selected.getId(), responseInput.getText(), "In-Progress", currentUser.getUsername());
        showStatus("Request Accepted!", false);
        loadData();
    }

    @FXML
    public void handleReply() {
        StaffRequest selected = requestTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String response = responseInput.getText();
        if (response == null || response.trim().isEmpty()) {
            showStatus("Please enter a response message.", true);
            return;
        }

        StaffRequestService.updateResponse(selected.getId(), response, "Replied", currentUser.getUsername());
        showStatus("Response sent!", false);
        loadData();
    }

    @FXML
    public void handleResolve() {
        StaffRequest selected = requestTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String response = responseInput.getText();
        if (response == null || response.trim().isEmpty()) {
            response = "Problem resolved.";
        }

        StaffRequestService.updateResponse(selected.getId(), response, "Resolved", currentUser.getUsername());
        showStatus("Marked as Resolved!", false);
        loadData();
    }

    @FXML
    public void handleSubmitFeedback() {
        StaffRequest selected = requestTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String rawVal = ratingCombo.getValue();
        if (rawVal == null) rawVal = "5";
        int rating = Integer.parseInt(rawVal);
        String feedback = feedbackInput.getText();

        StaffRequestService.submitFeedback(selected.getId(), feedback, rating);
        showStatus("Thank you for your feedback!", false);
        
        feedbackForm.setVisible(false);
        feedbackForm.setManaged(false);
        loadData();
    }

    private void showStatus(String msg, boolean isError) {
        if (!isError) {
            UIUtil.showToast(msg, requestTable);
            statusMessage.setText("");
        } else {
            statusMessage.setText(msg);
            statusMessage.setStyle("-fx-text-fill: #dc2626;");
            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(3));
            pause.setOnFinished(e -> statusMessage.setText(""));
            pause.play();
        }
    }
}
