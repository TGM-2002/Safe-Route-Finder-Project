package acsse.csc2a.utils;



import javafx.scene.control.Alert;
/**
 * Utility class for displaying standardized alert dialogs in the application.
 * Provides methods to create and show various types of alert messages to the user.
 */
public class AlertUtils {

	 /**
     * Displays an alert dialog with the specified message and configuration.
     *
     * @param message   The main content text to be displayed in the alert dialog.
     * @param errorType The title of the alert dialog, typically indicating the type of message
     *                  (e.g., "Error", "Warning", "Information").
     * @param alertType The type of alert to display, must match one of the predefined JavaFX
     *                  Alert.AlertType enum values (e.g., "ERROR", "WARNING", "INFORMATION", 
     *                  "CONFIRMATION").
     * @throws IllegalArgumentException If the alertType doesn't match a valid Alert.AlertType enum value.
     */
    public static void showAlert(String message, String errorType, String alertType) {
        Alert alert = new Alert(Alert.AlertType.valueOf(alertType));
        alert.setTitle(errorType);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}