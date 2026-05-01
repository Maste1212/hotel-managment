package com.hotel.util;

import com.hotel.HotelApp;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Window;
import javafx.util.Duration;

import java.net.URL;

public class UIUtil {

    /**
     * Shows a modern, floating Toast notification.
     * @param message The message to display.
     * @param ownerNode Any node currently active in the scene (to anchor the popup).
     */
    public static void showToast(String message, Node ownerNode) {
        if (ownerNode == null || ownerNode.getScene() == null || ownerNode.getScene().getWindow() == null) {
            return; // Cannot anchor toast
        }
        
        Platform.runLater(() -> {
            Window window = ownerNode.getScene().getWindow();
            
            Popup popup = new Popup();
            popup.setAutoFix(true);
            popup.setHideOnEscape(true);
            
            Label label = new Label(message);
            label.getStyleClass().add("toast-notification");
            
            popup.getContent().add(label);
            
            // Show at bottom center of the window
            popup.setOnShown(e -> {
                popup.setX(window.getX() + window.getWidth() / 2 - popup.getWidth() / 2);
                popup.setY(window.getY() + window.getHeight() - 100);
            });
            
            popup.show(window);
            
            // Fade out after 3 seconds
            Timeline timeline = new Timeline();
            KeyFrame keyFrame = new KeyFrame(
                Duration.seconds(3),
                new KeyValue(popup.opacityProperty(), 0)
            );
            timeline.getKeyFrames().add(keyFrame);
            timeline.setOnFinished(e -> popup.hide());
            timeline.play();
        });
    }

    /**
     * Shows a styled Confirmation Dialog.
     * @param title Dialog Title
     * @param content Dialog Message
     * @param onConfirm Action to execute if OK is clicked
     */
    public static void showConfirmationDialog(String title, String content, Runnable onConfirm) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            
            // Apply application CSS to standard dialog
            DialogPane dialogPane = alert.getDialogPane();
            URL cssUrl = HotelApp.class.getResource("/com/hotel/view/css/application.css");
            if (cssUrl != null) {
                dialogPane.getStylesheets().add(cssUrl.toExternalForm());
                dialogPane.getStyleClass().add("custom-dialog");
            }
            
            alert.showAndWait().ifPresent(type -> {
                if (type == ButtonType.OK && onConfirm != null) {
                    onConfirm.run();
                }
            });
        });
    }

    /**
     * Creates a placeholder graphic for empty tables.
     * @param message The message to display
     * @return A styled VBox containing the message
     */
    public static Node createEmptyTablePlaceholder(String message) {
        VBox placeholder = new VBox(10);
        placeholder.setAlignment(Pos.CENTER);
        
        Label icon = new Label("📭");
        icon.setStyle("-fx-font-size: 36px; -fx-text-fill: #94a3b8;");
        
        Label text = new Label(message);
        text.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b; -fx-font-weight: bold;");
        
        placeholder.getChildren().addAll(icon, text);
        return placeholder;
    }
    
    /**
     * Creates a loading overlay with a spinner.
     * @return A StackPane that covers the underlying content with a semi-transparent background and a spinner.
     */
    public static StackPane createLoadingOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(255, 255, 255, 0.7);");
        
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setMaxSize(50, 50);
        
        overlay.getChildren().add(spinner);
        return overlay;
    }
}
