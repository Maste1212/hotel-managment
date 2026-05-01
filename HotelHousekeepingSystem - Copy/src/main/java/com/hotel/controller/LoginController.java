package com.hotel.controller;

import com.hotel.HotelApp;
import com.hotel.model.User;
import com.hotel.service.AuthService;
import com.hotel.service.UserService;
import com.hotel.service.DatabaseService;
import com.hotel.service.EmailService;
import com.hotel.service.UserActivityService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import com.hotel.util.ValidationUtil;
import javafx.beans.value.ChangeListener;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    
    @FXML private Label mainTitle;
    @FXML private Label mainSubtitle;
    @FXML private Label togglePrefix;
    @FXML private Hyperlink toggleLink;
    @FXML private Button actionButton;
    @FXML private CheckBox rememberMeCheckbox;
    
    @FXML private VBox loginFieldsContainer;
    @FXML private VBox confirmPasswordGroup;
    @FXML private TextField passwordTextField;
    @FXML private Button togglePasswordBtn;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField confirmPasswordTextField;
    @FXML private Button toggleConfirmBtn;
    @FXML private VBox passwordHintBox;
    @FXML private VBox guestFieldsContainer;
    @FXML private HBox registrationLinkBox;

    // Guest Fields
    @FXML private TextField guestFullName;
    @FXML private ComboBox<String> guestIdType;
    @FXML private TextField guestIdNumber;
    @FXML private ComboBox<String> guestNationality;
    @FXML private TextField guestEmail;
    @FXML private TextField guestAddress;
    @FXML private ComboBox<String> guestCountryCode;
    @FXML private TextField guestPhone;
    @FXML private DatePicker guestDate;

    private boolean isLoginMode = true;
    private String selectedRole;
    
    // Preferences keys
    private static final String PREF_USER = "remember_user";
    private static final String PREF_PASS = "remember_pass";
    private static final String PREF_ROLE = "remember_role";
    private static final String PREF_REMEMBER = "remember_enable";

    @FXML
    public void initialize() {
        errorLabel.setManaged(false);
        selectedRole = AuthService.getPendingRole();
        if (selectedRole == null) selectedRole = "User"; // Fallback
        
        // Sync Password Fields (Masked vs Plain)
        passwordField.textProperty().bindBidirectional(passwordTextField.textProperty());
        confirmPasswordField.textProperty().bindBidirectional(confirmPasswordTextField.textProperty());

        setupMode();
        setupOptions();
        loadPreferences();
        setupValidationListeners();
    }

    private void setupValidationListeners() {
        // Reset styles when user types
        Control[] controls = {
            usernameField, guestFullName, guestEmail, guestIdNumber, guestAddress, guestPhone, 
            passwordField, passwordTextField, confirmPasswordField, confirmPasswordTextField
        };
        for (Control c : controls) {
            if (c instanceof TextField) {
                ((TextField) c).textProperty().addListener((obs, oldVal, newVal) -> clearErrorStyles());
            }
        }

        ComboBox<?>[] combos = {guestIdType, guestNationality, guestCountryCode};
        for (ComboBox<?> cb : combos) {
            if (cb != null) cb.valueProperty().addListener((obs, oldVal, newVal) -> clearErrorStyles());
        }

        if (guestDate != null) guestDate.valueProperty().addListener((obs, oldVal, newVal) -> clearErrorStyles());
    }

    private void clearErrorStyles() {
        Control[] allControls = {
            usernameField, guestFullName, guestEmail, guestIdNumber, guestAddress, guestPhone, 
            passwordField, passwordTextField, confirmPasswordField, confirmPasswordTextField,
            guestIdType, guestNationality, guestCountryCode, guestDate
        };
        for (Control c : allControls) {
            if (c != null) c.getStyleClass().remove("field-error");
        }
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void clearErrorStyle(Control control) {
        if (control != null) control.getStyleClass().remove("field-error");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private boolean validateField(Control control, boolean condition, String errorMessage) {
        if (!condition) {
            if (!control.getStyleClass().contains("field-error")) {
                control.getStyleClass().add("field-error");
            }
            showError(errorMessage);
            control.requestFocus();
            return false;
        }
        control.getStyleClass().remove("field-error");
        return true;
    }

    private void setupOptions() {
        if (guestIdType != null) {
            guestIdType.setItems(javafx.collections.FXCollections.observableArrayList(
                "Passport", "National ID", "Driver's License", "Social Security", "Other"
            ));
            guestIdType.setValue("Passport");
        }
        
        if (guestNationality != null) {
            guestNationality.setItems(javafx.collections.FXCollections.observableArrayList(
                "Ethiopia", "USA", "UK", "Germany", "France", "China", "India", "Kenya", "Sudan", "Other"
            ));
            guestNationality.setValue("Ethiopia");
        }

        if (guestCountryCode != null) {
            guestCountryCode.setItems(javafx.collections.FXCollections.observableArrayList(
                "+251", "+1", "+44", "+971", "+254", "+255", "+256", "+27", "+91", "+86"
            ));
            guestCountryCode.setValue("+251");
        }
    }

    private void setupMode() {
        if ("User".equalsIgnoreCase(selectedRole)) {
            // Guest Entry Mode
            mainTitle.setText("Guest Admission");
            mainSubtitle.setText("Please provide your identity details");
            loginFieldsContainer.setVisible(false);
            loginFieldsContainer.setManaged(false);
            guestFieldsContainer.setVisible(true);
            guestFieldsContainer.setManaged(true);
            registrationLinkBox.setVisible(false);
            registrationLinkBox.setManaged(false);
            actionButton.setText("Complete Admission & Enter");

            // Auto-fill date
            guestDate.setValue(LocalDate.now());

        } else if ("Admin".equalsIgnoreCase(selectedRole) || "Staff".equalsIgnoreCase(selectedRole)) {
            // Admin or Staff Login — registration NOT allowed
            mainTitle.setText("Sign In");
            mainSubtitle.setText(selectedRole + " Login");
            loginFieldsContainer.setVisible(true);
            loginFieldsContainer.setManaged(true);
            guestFieldsContainer.setVisible(false);
            guestFieldsContainer.setManaged(false);
            registrationLinkBox.setVisible(false);   // hidden for Admin and Staff
            registrationLinkBox.setManaged(false);
            actionButton.setText("Sign In");

        } else {
            // Staff / other roles — registration allowed
            mainTitle.setText("Sign In");
            mainSubtitle.setText(selectedRole + " Login");
            loginFieldsContainer.setVisible(true);
            loginFieldsContainer.setManaged(true);
            guestFieldsContainer.setVisible(false);
            guestFieldsContainer.setManaged(false);
            registrationLinkBox.setVisible(true);
            registrationLinkBox.setManaged(true);
            actionButton.setText("Sign In");
        }
    }

    private void loadPreferences() {
        if ("User".equalsIgnoreCase(selectedRole)) return; // No prefs for guests

        java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userNodeForPackage(LoginController.class);
        boolean remember = prefs.getBoolean(PREF_REMEMBER, false);
        
        if (remember) {
            String savedRole = prefs.get(PREF_ROLE, "");
            if (selectedRole.equalsIgnoreCase(savedRole)) {
                usernameField.setText(prefs.get(PREF_USER, ""));
                passwordField.setText(prefs.get(PREF_PASS, ""));
                rememberMeCheckbox.setSelected(true);
            }
        }
    }

    private void savePreferences(String user, String pass, String role) {
        java.util.prefs.Preferences prefs = java.util.prefs.Preferences.userNodeForPackage(LoginController.class);
        if (rememberMeCheckbox.isSelected()) {
            prefs.putBoolean(PREF_REMEMBER, true);
            prefs.put(PREF_USER, user);
            prefs.put(PREF_PASS, pass);
            prefs.put(PREF_ROLE, role);
        } else {
            prefs.putBoolean(PREF_REMEMBER, false);
            prefs.remove(PREF_USER);
            prefs.remove(PREF_PASS);
            prefs.remove(PREF_ROLE);
        }
    }

    @FXML
    public void handleAction() {
        if ("User".equalsIgnoreCase(selectedRole)) {
            handleGuestEntry();
        } else if (isLoginMode) {
            handleLogin();
        } else {
            handleRegister();
        }
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Input Required: Please enter your username and password.");
            return;
        }

        User user = UserService.authenticate(username, password);
        if (user != null) {
            // Strictly check if the account was created for the Role selected on the first screen
            if (!user.getRole().equalsIgnoreCase(selectedRole)) {
                showError("Role Mismatch: This account is registered as " + user.getRole() + ", not " + selectedRole + ".");
                return;
            }
            
            savePreferences(username, password, user.getRole());
            UserActivityService.logLogin(username, user.getRole());
            try {
                AuthService.setCurrentUser(user);
                HotelApp.setRoot("view/MainLayout");
            } catch (IOException e) {
                e.printStackTrace();
                showError("System Error: Navigation to dashboard failed.");
            }
        } else {
            showError("Access Denied: Invalid username or password. Please try again.");
        }
    }

    private void handleRegister() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        
        if (username.length() < 3) {
            showError("Invalid Username: Must be at least 3 characters.");
            return;
        }

        if (password == null || password.isEmpty()) {
            showError("Password Required: Please enter a secure password.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Password Mismatch: The passwords you entered do not match.");
            return;
        }

        if (!ValidationUtil.isValidPassword(password)) {
            validateField(passwordField, false, "Security Alert: Password must be 6-20 chars and include upper, lower, number, and symbol.");
            return;
        }

        if ("ADMIN".equalsIgnoreCase(selectedRole) || "STAFF".equalsIgnoreCase(selectedRole)) {
            showError("Security Policy: New accounts for " + selectedRole + " must be created by an Administrator.");
            return;
        }

        boolean success = UserService.registerUser(username, password, selectedRole);
        if (success) {
            toggleMode();
            showStatus("Registration successful! You can now sign in.", false);
        } else {
            showError("Registration failed: That username is already taken.");
        }
    }

    private void handleGuestEntry() {
        String name = guestFullName.getText();
        String email = guestEmail.getText();
        String idType = guestIdType.getValue();
        String idNum = guestIdNumber.getText();
        String nationality = guestNationality.getValue();
        String address = guestAddress.getText();
        String countryCode = guestCountryCode.getValue();
        String mobile = guestPhone.getText();
        LocalDate date = guestDate.getValue();

        // STANDARDIZED VALIDATION with Visual Feedback
        if (!validateField(guestFullName, ValidationUtil.isValidName(name), "Invalid Name: Please enter letters only (2-50 chars).")) return;
        if (!validateField(guestEmail, ValidationUtil.isValidEmail(email), "Invalid Email: Please enter a valid email address.")) return;
        if (!validateField(guestIdNumber, ValidationUtil.isValidId(idNum), "Invalid ID: Alphanumeric characters only (min 4 chars).")) return;
        if (!validateField(guestAddress, ValidationUtil.isNotEmpty(address), "Input Required: Please provide your Address.")) return;
        if (!validateField(guestPhone, ValidationUtil.isValidPhone(countryCode, mobile), "Invalid Phone: Please enter a valid number for " + countryCode + ".")) return;
        if (!validateField(guestDate, date != null, "Input Required: Please select a Check-in Date.")) return;

        String fullPhone = countryCode + " " + mobile;

        // Save to Database
        String sql = "INSERT INTO guest_registry (full_name, id_type, identification, email, nationality, guest_address, guest_phone, admission_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseService.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, idType);
            pstmt.setString(3, idNum);
            pstmt.setString(4, email);
            pstmt.setString(5, nationality);
            pstmt.setString(6, address);
            pstmt.setString(7, fullPhone);
            pstmt.setString(8, date.toString());
            pstmt.executeUpdate();
            
            // Trigger Welcome Email in background
            EmailService.sendWelcomeEmail(email, name);
            
            // Create a temporary User session for the guest
            User guestUser = new User(0, name, "USER");
            AuthService.setCurrentUser(guestUser);
            UserActivityService.logLogin(name, "USER");
            
            HotelApp.setRoot("view/MainLayout");
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            showError("Entry failed. Please check connection.");
        }
    }

    @FXML
    public void handleBackTransition() {
        try {
            HotelApp.setRoot("view/RoleSelection");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void toggleMode() {
        isLoginMode = !isLoginMode;
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        if (isLoginMode) {
            mainTitle.setText("Sign In");
            mainSubtitle.setText(selectedRole + " Login");
            actionButton.setText("Sign In");
            togglePrefix.setText("Don't have an account?");
            toggleLink.setText("Create one");
            confirmPasswordGroup.setVisible(false);
            confirmPasswordGroup.setManaged(false);
            passwordHintBox.setVisible(false);
            passwordHintBox.setManaged(false);
        } else {
            mainTitle.setText("Register Account");
            mainSubtitle.setText("Join as " + selectedRole);
            actionButton.setText("Create Account");
            togglePrefix.setText("Already have an account?");
            toggleLink.setText("Login instead");
            confirmPasswordGroup.setVisible(true);
            confirmPasswordGroup.setManaged(true);
            passwordHintBox.setVisible(true);
            passwordHintBox.setManaged(true);
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: 500;");
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void showStatus(String message, boolean isError) {
        errorLabel.setText(message);
        errorLabel.setStyle(isError ? "-fx-text-fill: #ef4444;" : "-fx-text-fill: #16a34a;");
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
    @FXML
    public void togglePasswordVisibility() {
        if (passwordField.isVisible()) {
            passwordField.setVisible(false);
            passwordTextField.setVisible(true);
            togglePasswordBtn.setText("🚫"); // Icon for 'hide'
        } else {
            passwordField.setVisible(true);
            passwordTextField.setVisible(false);
            togglePasswordBtn.setText("👁"); // Icon for 'show'
        }
    }

    @FXML
    public void toggleConfirmVisibility() {
        if (confirmPasswordField.isVisible()) {
            confirmPasswordField.setVisible(false);
            confirmPasswordTextField.setVisible(true);
            toggleConfirmBtn.setText("🚫");
        } else {
            confirmPasswordField.setVisible(true);
            confirmPasswordTextField.setVisible(false);
            toggleConfirmBtn.setText("👁");
        }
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
}
