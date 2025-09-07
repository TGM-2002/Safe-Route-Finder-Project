package acsse.csc2a.ui;




import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import main.User;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import acsse.csc2a.datastructures.ArrayList;

/**
 * This class represents a login screen for user authentication.
 * It provides functionality for both login and sign-up modes.
 */
public class LoginScreen {

    private Stage primaryStage;
    private Scene scene;
    private final InputStream inputStream = getClass().getResourceAsStream("/database/student.dat");
    private boolean isLoginMode = true; // Start in login mode

    /**
     * Constructor for the LoginScreen.
     * 
     * @param primaryStage the primary stage for the application
     */
    public LoginScreen(Stage primaryStage) {
        this.primaryStage = primaryStage;
        initialize();
    }

    /**
     * Initializes the UI components and event handlers for the login screen.
     */
    private void initialize() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("auth-root");

        VBox authForm = new VBox(20);
        authForm.setAlignment(Pos.CENTER);
        authForm.setPadding(new Insets(30));
        authForm.getStyleClass().add("auth-form");

        Label titleLabel = new Label("Login");
        titleLabel.getStyleClass().add("auth-title");

        Label emailLabel = new Label("Email");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.getStyleClass().add("input-field");

        // Real-time email validation
        Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
        emailField.textProperty().addListener((obs, oldText, newText) -> {
            if (!EMAIL_PATTERN.matcher(newText).matches()) {
                emailField.setStyle("-fx-border-color: red;");
                emailField.setTooltip(new Tooltip("Please enter a valid email address"));
            } else {
                emailField.setStyle("-fx-border-color: green;");
                emailField.setTooltip(null);
            }
        });

        Label usernameLabel = new Label("Username");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.getStyleClass().add("input-field");

        Label passwordLabel = new Label("Password");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.getStyleClass().add("input-field");

        Button authButton = new Button("Login");
        authButton.getStyleClass().add("auth-button");

        Button toggleAuthModeButton = new Button("Sign Up");
        toggleAuthModeButton.getStyleClass().add("auth-toggle-button");

        HBox toggleContainer = new HBox();
        toggleContainer.setAlignment(Pos.CENTER_RIGHT);
        toggleContainer.getChildren().add(toggleAuthModeButton);

        // Initially hide email field (for login)
        emailLabel.setManaged(false);
        emailLabel.setVisible(false);
        emailField.setManaged(false);
        emailField.setVisible(false);

        authForm.getChildren().addAll(
            titleLabel,
            emailLabel, emailField,
            usernameLabel, usernameField,
            passwordLabel, passwordField,
            authButton,
            toggleContainer
        );

        root.setCenter(authForm);

        scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/Styling/styleLogin.css").toExternalForm());

        // Key event listener for the Enter key
        scene.setOnKeyPressed(event -> {
            if (event.getCode().equals(javafx.scene.input.KeyCode.ENTER)) {
                // Trigger the button's action when Enter is pressed
                authButton.fire();
            }
        });

        // Toggle logic for switching between login and sign-up modes
        toggleAuthModeButton.setOnAction(e -> {
            isLoginMode = !isLoginMode;
            if (isLoginMode) {
                titleLabel.setText("Login");
                authButton.setText("Login");
                toggleAuthModeButton.setText("Sign Up");

                // Hide email field
                emailLabel.setManaged(false);
                emailLabel.setVisible(false);
                emailField.setManaged(false);
                emailField.setVisible(false);
            } else {
                titleLabel.setText("Sign Up");
                authButton.setText("Sign Up");
                toggleAuthModeButton.setText("Login");

                // Show email field
                emailLabel.setManaged(true);
                emailLabel.setVisible(true);
                emailField.setManaged(true);
                emailField.setVisible(true);
            }
        });

        // Auth button logic for login or sign-up
        authButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            String email = emailField.getText().trim();

            if (username.isEmpty() || password.isEmpty() || (!isLoginMode && email.isEmpty())) {
                showAlert(AlertType.ERROR, "Input Error", "Please fill in all required fields.");
                return;
            }

            if (!isLoginMode && !EMAIL_PATTERN.matcher(email).matches()) {
                showAlert(AlertType.ERROR, "Invalid Email", "Please enter a valid email address.");
                return;
            }

            if (isLoginMode) {
                if (authenticateUser(username, password)) {
                    showAlert(AlertType.INFORMATION, "Login Successful", "Welcome back, " + username + "!");
                    goToNextScreen();
                } else {
                    showAlert(AlertType.ERROR, "Login Failed", "Incorrect username or password.");
                }
            } else {
                if (registerUser(username, password, email)) {
                    showAlert(AlertType.INFORMATION, "Sign Up Successful", "Account created for " + username + "!");
                    goToNextScreen();
                } else {
                    showAlert(AlertType.ERROR, "Sign Up Failed", "Username already exists. Please choose another.");
                }
            }
        });
    }


    /**
     * Authenticates the user by checking the provided username and password against the stored user data.
     * 
     * @param username the username entered by the user
     * @param password the password entered by the user
     * @return true if the credentials match an existing user, false otherwise
     */
    private boolean authenticateUser(String username, String password) {
    	try (InputStream is = getClass().getResourceAsStream("/database/student.dat")) {
            if (is == null) {
                showAlert(AlertType.ERROR, "File Error", "User data file not found.");
                return false;
            }

            // Use ObjectInputStream to read the file
            try (ObjectInputStream ois = new ObjectInputStream(is)) {
                ArrayList<User> users = (ArrayList<User>) ois.readObject();
                for (User user : users) {
                    if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                        return true;
                    }
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            showAlert(AlertType.ERROR, "File Error", "Could not read user data.");
        }

        return false;
    }

    /**
     * Registers a new user by saving the user information (username, password, email) to the user data file.
     * 
     * @param username the username entered by the user
     * @param password the password entered by the user
     * @param email the email entered by the user
     * @return true if registration is successful, false if the username already exists
     */
    private boolean registerUser(String username, String password, String email) {
        // Use getClass().getResource() to access external resources
        InputStream inputStream = getClass().getResourceAsStream("/database/student.dat");
        File file;

        // If resource is available in the JAR, we handle that case
        if (inputStream != null) {
            // The file is inside the JAR
            try (ObjectInputStream ois = new ObjectInputStream(inputStream)) {
                ArrayList<User> users = (ArrayList<User>) ois.readObject();
                // Proceed with your usual registration logic
                return handleRegistration(users, username, password, email, inputStream, true);
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
                showAlert(AlertType.ERROR, "File Error", "Could not read user data.");
                return false;
            }
        }

        // If input stream is null, the file is external, and we use File API
        file = new File("database/student.dat");
        file.getParentFile().mkdirs(); // Ensure directory exists

        ArrayList<User> users = new ArrayList<>();

        // Load existing users if the file exists
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                users = (ArrayList<User>) ois.readObject();
            } catch (EOFException e) {
                // File is empty, initialize empty user list
                users = new ArrayList<>();
            } catch (ClassNotFoundException | IOException e) {
                e.printStackTrace();
                showAlert(AlertType.ERROR, "File Error", "Could not read user data.");
                return false;
            }
        }

        // Check for duplicate usernames
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return false; // Username already exists
            }
        }

        // Add new user and save to file
        users.add(new User(username, password, email));
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(users);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(AlertType.ERROR, "File Error", "Could not save user data.");
            return false;
        }

        return true;
    }

    // Helper function for writing to a file when inside JAR
    private boolean handleRegistration(ArrayList<User> users, String username, String password, String email, InputStream inputStream, boolean isJar) {
        // Check for duplicate usernames
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return false; // Username already exists
            }
        }

        // Add new user
        users.add(new User(username, password, email));

        // If inside JAR, the file cannot be written to directly, so we would need to extract it to a temp directory
        if (isJar) {
            // You cannot directly write to resources inside the JAR, so you need a workaround.
            // This could involve writing to a temp directory or an external location
            try {
                File tempFile = new File(System.getProperty("java.io.tmpdir"), "student.dat");
                try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tempFile))) {
                    oos.writeObject(users);
                }
            } catch (IOException e) {
                e.printStackTrace();
                showAlert(AlertType.ERROR, "File Error", "Could not save user data.");
                return false;
            }
        } else {
            // If external, proceed with the regular file write operation
            File file = new File("database/student.dat");
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(users);
            } catch (IOException e) {
                e.printStackTrace();
                showAlert(AlertType.ERROR, "File Error", "Could not save user data.");
                return false;
            }
        }

        return true;
    }


    /**
     * Displays an alert dialog with the specified type, title, and message.
     * 
     * @param alertType the type of alert (ERROR, INFORMATION, etc.)
     * @param title the title of the alert
     * @param message the message to display in the alert
     */
    private void showAlert(AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Navigates to the next screen after successful authentication or registration.
     */
    private void goToNextScreen() {
        RouteFinderScreen routeFinderScreen = new RouteFinderScreen(primaryStage);
        routeFinderScreen.show();
    }

    /**
     * Displays the login screen.
     */
    public void show() {
        primaryStage.setScene(scene);
        primaryStage.setTitle("Authentication");
        primaryStage.show();
    }

    /**
     * Gets the scene of the login screen.
     * 
     * @return the scene of the login screen
     */
    public Scene getScene() {
        return scene;
    }
}

