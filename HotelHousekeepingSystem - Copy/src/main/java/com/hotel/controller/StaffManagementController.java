package com.hotel.controller;

import com.hotel.model.User;
import com.hotel.service.UserService;
import com.hotel.util.ValidationUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import com.hotel.util.UIUtil;
import java.time.LocalDate;

public class StaffManagementController {

    @FXML private TableView<User> staffTable;
    @FXML private TableColumn<User, String> empIdCol;
    @FXML private TableColumn<User, String> fullNameCol;
    @FXML private TableColumn<User, String> usernameCol;
    @FXML private TableColumn<User, String> shiftCol;
    @FXML private TableColumn<User, String> specCol;
    @FXML private TableColumn<User, Number> salaryCol;

    @FXML private TextField formFullName;
    @FXML private TextField formEmail;
    @FXML private TextField formPhone;
    @FXML private TextField formEmpId;
    @FXML private TextField formUsername;
    @FXML private PasswordField formPassword;
    @FXML private ComboBox<String> formShiftCombo;
    @FXML private ComboBox<String> formSpecCombo;
    @FXML private TextField formSalary;
    @FXML private DatePicker formJoinDate;
    @FXML private Label statusLabel;

    private ObservableList<User> staffList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        empIdCol.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        fullNameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        shiftCol.setCellValueFactory(new PropertyValueFactory<>("shift"));
        specCol.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        salaryCol.setCellValueFactory(new PropertyValueFactory<>("salary"));

        formShiftCombo.setItems(FXCollections.observableArrayList("Morning (06:00 - 14:00)", "Evening (14:00 - 22:00)", "Night (22:00 - 06:00)"));
        formSpecCombo.setItems(FXCollections.observableArrayList("Cleaning Specialist", "Maintenance Engineer", "Laundry Expert", "Hospitality Supervisor", "Security Guard"));
        
        formJoinDate.setValue(LocalDate.now());
        
        staffTable.setPlaceholder(UIUtil.createEmptyTablePlaceholder("No staff members found"));
        loadStaffData();
        setupValidationListeners();
    }

    private void setupValidationListeners() {
        TextField[] textFields = {
            formFullName, formEmail, formPhone, formEmpId, formUsername, formSalary
        };
        for (TextField tf : textFields) {
            if (tf != null) tf.textProperty().addListener((obs, oldVal, newVal) -> clearErrorStyle(tf));
        }
        if (formPassword != null) formPassword.textProperty().addListener((obs, oldVal, newVal) -> clearErrorStyle(formPassword));

        ComboBox<?>[] combos = {formShiftCombo, formSpecCombo};
        for (ComboBox<?> cb : combos) {
            if (cb != null) cb.valueProperty().addListener((obs, oldVal, newVal) -> clearErrorStyle(cb));
        }

        if (formJoinDate != null) formJoinDate.valueProperty().addListener((obs, oldVal, newVal) -> clearErrorStyle(formJoinDate));
    }

    private void clearErrorStyle(Control control) {
        control.getStyleClass().remove("field-error");
        statusLabel.setText("");
    }

    private boolean validateField(Control control, boolean condition, String errorMessage) {
        if (!condition) {
            if (!control.getStyleClass().contains("field-error")) {
                control.getStyleClass().add("field-error");
            }
            showStatus(errorMessage, true);
            control.requestFocus();
            return false;
        }
        control.getStyleClass().remove("field-error");
        return true;
    }

    private void loadStaffData() {
        staffList.setAll(UserService.getAllStaffUsers());
        staffTable.setItems(staffList);
    }

    @FXML
    private void handleCreateStaff() {
        try {
            String username = formUsername.getText();
            String password = formPassword.getText();

            // Standardized Validation
            if (!validateField(formFullName, ValidationUtil.isValidName(formFullName.getText()), "Invalid Name: Letters only.")) return;
            if (!validateField(formEmail, ValidationUtil.isValidEmail(formEmail.getText()), "Invalid Email: Please check format.")) return;
            if (!validateField(formUsername, ValidationUtil.isNotEmpty(username), "Username Required.")) return;
            if (!validateField(formPassword, ValidationUtil.isValidPassword(password), "Password Error: Must meet security requirements.")) return;
            if (!validateField(formSalary, ValidationUtil.isValidSalary(formSalary.getText()), "Invalid Salary: Must be a number.")) return;
            if (!validateField(formShiftCombo, formShiftCombo.getValue() != null, "Shift Required.")) return;

            User u = new User(
                0, username, "STAFF",
                formFullName.getText(),
                formEmail.getText(),
                formPhone.getText(),
                formEmpId.getText(),
                formShiftCombo.getValue(),
                formSpecCombo.getValue(),
                Double.parseDouble(formSalary.getText().isEmpty() ? "0.0" : formSalary.getText()),
                formJoinDate.getValue() == null ? "" : formJoinDate.getValue().toString()
            );

            if (UserService.registerStaff(u, password)) {
                showStatus("Success: Account generated for " + u.getFullName(), false);
                clearForm();
                loadStaffData();
            } else {
                showStatus("Error: Account creation failed (Username taken?).", true);
            }
        } catch (NumberFormatException e) {
            showStatus("Error: Salary must be a valid number.", true);
        }
    }

    @FXML
    private void handleDeleteStaff() {
        User selected = staffTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showStatus("Selection Required: Please select a staff member.", true);
            return;
        }

        UIUtil.showConfirmationDialog("Terminate Access", "Terminate system access for " + selected.getFullName() + "?", () -> {
            if (UserService.deleteUser(selected.getId())) {
                showStatus("Success: Employee access terminated.", false);
                loadStaffData();
            } else {
                showStatus("Error: Could not terminate access.", true);
            }
        });
    }

    private void clearForm() {
        formFullName.clear();
        formEmail.clear();
        formPhone.clear();
        formEmpId.clear();
        formUsername.clear();
        formPassword.clear();
        formSalary.clear();
        formJoinDate.setValue(LocalDate.now());
    }

    private void showStatus(String msg, boolean isError) {
        if (!isError) {
            UIUtil.showToast(msg, staffTable);
            statusLabel.setText("");
        } else {
            statusLabel.setText(msg);
            statusLabel.setStyle("-fx-text-fill: #dc2626;");
        }
    }
}
