package acsse.csc2a.ui;



import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class WelcomeScreen {

    private Stage primaryStage;
    private Scene scene;
    
    private VBox layout;

    public WelcomeScreen(Stage primaryStage) {
    	
        this.primaryStage = primaryStage;
        //initialize();
       initializeFuture();
    }

   
    private void initializeFuture() {
        layout = new VBox(20);
        layout.getStyleClass().add("welcome-layout"); // Apply layout style

        Label title = new Label("Welcome to UJ's Trusted Members Safe Route Finder!");
        title.getStyleClass().add("welcome-title"); // Apply title style

        Label subtitle = new Label("Navigate safely to your destination.");
        subtitle.getStyleClass().add("welcome-subtitle"); // Apply subtitle style

        Button startBtn = new Button("Get Started");
        startBtn.getStyleClass().add("welcome-button"); // Apply button style
        startBtn.setOnAction(e -> {
        	LoginScreen authScreen = new LoginScreen(primaryStage);
        	authScreen.show();
            fadeOutAnimation(authScreen.getScene(), "Crime-Aware Pathfinder");
        });

        layout.getChildren().addAll(title, subtitle, startBtn);

        scene = new Scene(layout, 900, 800);
        // Assuming you have a way to access the stylesheet
        scene.getStylesheets().add(getClass().getResource("/Styling/styleWelcome.css").toExternalForm());
    }

    public void show() {
        primaryStage.setScene(scene);
        primaryStage.setTitle("Safe Route Finder");
        primaryStage.show();
        
     // Fade-in transition when the welcome screen is shown
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), layout);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();
    }

    private void fadeOutAnimation(Scene nextScene, String title) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), primaryStage.getScene().getRoot());
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        fadeOut.setOnFinished(event -> {
            primaryStage.setScene(nextScene);
            primaryStage.setTitle(title);

            // Prepare new scene for animation
            nextScene.getRoot().setOpacity(0);
            nextScene.getRoot().setScaleX(0.9);
            nextScene.getRoot().setScaleY(0.9);

            // Fade in + scale up
            FadeTransition fadeIn = new FadeTransition(Duration.millis(400), nextScene.getRoot());
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);

            ScaleTransition scaleIn = new ScaleTransition(Duration.millis(400), nextScene.getRoot());
            scaleIn.setFromX(0.9);
            scaleIn.setToX(1.0);
            scaleIn.setFromY(0.9);
            scaleIn.setToY(1.0);

            // Combine fade and scale
            SequentialTransition transition = new SequentialTransition();
            transition.getChildren().addAll(fadeIn, scaleIn);
            transition.play();
        });

        fadeOut.play();
    }
}