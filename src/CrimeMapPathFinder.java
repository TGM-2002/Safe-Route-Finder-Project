
import java.awt.Taskbar;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;


import javax.imageio.ImageIO;

import acsse.csc2a.ui.SplashScreen;
import acsse.csc2a.ui.WelcomeScreen;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * CrimeMapPathFinder is the main entry point of the UJ Crime Map Path Finder application.
 * 
 * <p>This class sets the application icon, taskbar icon, and launches the splash screen
 * before transitioning to the main application UI.</p>
 * 
 * @author 221090114 TRINITY
 * @author 222086329 EBEBE
 * @author 221155562 SHARON
 */
public class CrimeMapPathFinder extends Application {

    /**
     * The main starting point of the JavaFX application.
     * 
     * <p>This method sets the stage title, application icons for both the window and OS taskbar
     * (if supported), and initializes the splash screen.</p>
     *
     * @param primaryStage the primary stage for this application
     * @throws Exception if any resource files cannot be loaded or other errors occur during setup
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setTitle("Path Finder");
        primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/appicon.png")));

        if (Taskbar.isTaskbarSupported()) {
            Taskbar taskbar = Taskbar.getTaskbar();
            try {
                BufferedImage image = ImageIO.read(getClass().getResourceAsStream("/resources/appicon.png"));
                taskbar.setIconImage(image);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Show splash screen first
        SplashScreen splashScreen = new SplashScreen(primaryStage);
        splashScreen.show();
    }

    /**
     * The application’s entry point when launched from the command line.
     *
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        launch(args);  // Launch the JavaFX application
    }
}