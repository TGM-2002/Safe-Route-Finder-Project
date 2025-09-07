package acsse.csc2a.ui;


import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SplashScreen {

    private Stage primaryStage;
    private Scene scene;

    public SplashScreen(Stage primaryStage) {
        this.primaryStage = primaryStage;
        initialize();
    }

    private void initialize() {
        // Create root layout
       // StackPane layout = new StackPane();
       // layout.getStyleClass().add("splash-layout");  // Add your CSS class for splash styling

        // Load the logo image
        VBox layout = new VBox(20); // spacing of 20 between label and image
        layout.getStyleClass().add("splash-layout");  // Add your CSS class for splash styling
        layout.setAlignment(Pos.CENTER); // Center everything in the VBox

        // Create and style the label
        Label txtLabel = new Label("UJ's Safe Route Finder");
        txtLabel.getStyleClass().add("splash-title");  // Apply the CSS class

        // Load the logo image
        ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("/resources/appicon.png")));
        logo.setFitWidth(400); // Adjust size as needed
        logo.setPreserveRatio(true);

        // Add label and logo to the VBox
        layout.getChildren().addAll(txtLabel, logo);

        scene = new Scene(layout, 800, 800);
        scene.getStylesheets().add(getClass().getResource("/Styling/splash.css").toExternalForm());

        // Set up fade-in and fade-out animation
     // Fade in transition for splash layout
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), layout);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        // Fade out transition after display delay
        FadeTransition fadeOut = new FadeTransition(Duration.millis(800), layout);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setDelay(Duration.seconds(2));  // Show logo for 2 seconds before fading

        // Once fade out completes, launch WelcomeScreen
        fadeOut.setOnFinished(event -> {
            WelcomeScreen welcomeScreen = new WelcomeScreen(primaryStage);
            welcomeScreen.show();
        });

        // Chain transitions smoothly
        fadeIn.setOnFinished(event -> {
            fadeOut.play();
        });

        // Start fade-in
        fadeIn.play();

    }

    public void show() {
        primaryStage.setScene(scene);
        primaryStage.setTitle("Loading...");
        primaryStage.show();
    }
}
