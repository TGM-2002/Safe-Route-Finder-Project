package acsse.csc2a.ui;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * A customizable clock display that shows the current time in a digital format.
 * The clock updates every second and can be styled with various properties like 
 * digit color, background color, and border radius.
 */
public class ClockDisplay extends StackPane {

    private HBox timeBox;
    private Text[] digits = new Text[4];
    private Text colon = new Text(":");
    private Color digitColor = Color.WHITE;
    private Color backgroundColor = Color.BLACK;
    private Color borderColor = Color.LIGHTGRAY; // Add border color
    private double digitSize = 40;
    private double clockWidth = 150; // Adjust as needed
    private double clockHeight = 50; // Adjust as needed
    private double borderRadius = 10; // Adjust as needed

    /**
     * Initializes the clock display and starts the clock.
     */
    public ClockDisplay() {
        initialize();
        startClock();
    }

    /**
     * Sets up the layout and styles for the clock display.
     */
    private void initialize() {
        this.setPrefWidth(clockWidth);
        this.setPrefHeight(clockHeight);
        this.setMaxWidth(clockWidth);
        this.setMaxHeight(clockHeight);
        this.setPadding(new Insets(5));
        this.setAlignment(Pos.CENTER);
        this.setStyle(String.format(
                "-fx-background-color: %s; " +
                "-fx-border-color: %s; " +
                "-fx-border-radius: %f; " +
                "-fx-background-radius: %f;",
                toRGBCode(backgroundColor), toRGBCode(borderColor), borderRadius, borderRadius
        ));

        timeBox = new HBox(5); // Spacing between digits
        timeBox.setAlignment(Pos.CENTER);

        for (int i = 0; i < 4; i++) {
            digits[i] = new Text("0");
            digits[i].setFont(Font.font("Verdana", FontWeight.BOLD, digitSize)); // Use Verdana Bold
            digits[i].setFill(digitColor);
            timeBox.getChildren().add(digits[i]);
            if (i == 1) {
                colon.setFont(Font.font("Verdana", FontWeight.BOLD, digitSize));
                colon.setFill(digitColor);
                timeBox.getChildren().add(colon);
            }
        }
        this.getChildren().add(timeBox);
    }

    /**
     * Starts an animation timer to update the clock every second.
     */
    private void startClock() {
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                updateTime();
            }
        };
        timer.start();
    }

    /**
     * Updates the time on the clock every second.
     */
    private void updateTime() {
        LocalTime time = LocalTime.now();
        String formattedTime = time.format(DateTimeFormatter.ofPattern("HHmm"));
        for (int i = 0; i < 4; i++) {
            digits[i].setText(String.valueOf(formattedTime.charAt(i)));
        }
        colon.setVisible(time.getSecond() % 2 == 0);
    }

    /**
     * Converts a Color object to its hexadecimal RGB string representation.
     * 
     * @param color the color to convert
     * @return the RGB string
     */
    private static String toRGBCode(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }

    // Customization methods (optional)

    /**
     * Sets the color of the digits.
     * 
     * @param color the color to set
     */
    public void setDigitColor(Color color) {
        digitColor = color;
        for (Text digit : digits) {
            digit.setFill(digitColor);
        }
        colon.setFill(digitColor);
    }

    /**
     * Sets the background color of the clock.
     * 
     * @param color the background color to set
     */
    public void setBackgroundColor(Color color) {
        backgroundColor = color;
        this.setStyle(String.format(
                "-fx-background-color: %s; " +
                "-fx-border-color: %s; " +
                "-fx-border-radius: %f; " +
                "-fx-background-radius: %f;",
                toRGBCode(backgroundColor), toRGBCode(borderColor), borderRadius, borderRadius
        ));
    }

    /**
     * Sets the border color of the clock.
     * 
     * @param color the border color to set
     */
    public void setBorderColor(Color color) {
        borderColor = color;
        this.setStyle(String.format(
                "-fx-background-color: %s; " +
                "-fx-border-color: %s; " +
                "-fx-border-radius: %f; " +
                "-fx-background-radius: %f;",
                toRGBCode(backgroundColor), toRGBCode(borderColor), borderRadius, borderRadius
        ));
    }

    /**
     * Sets the size of the digits.
     * 
     * @param size the size of the digits to set
     */
    public void setDigitSize(double size) {
        digitSize = size;
        for (Text digit : digits) {
            digit.setFont(Font.font("Verdana", FontWeight.BOLD, size));
        }
        colon.setFont(Font.font("Verdana", FontWeight.BOLD, size));
    }

    /**
     * Sets the size of the clock display.
     * 
     * @param width the width of the clock
     * @param height the height of the clock
     */
    public void setClockSize(double width, double height) {
        clockWidth = width;
        clockHeight = height;
        this.setPrefWidth(clockWidth);
        this.setPrefHeight(clockHeight);
        this.setMaxWidth(clockWidth);
        this.setMaxHeight(clockHeight);
    }

    /**
     * Sets the border radius of the clock.
     * 
     * @param radius the border radius to set
     */
    public void setBorderRadius(double radius) {
        borderRadius = radius;
        this.setStyle(String.format(
                "-fx-background-color: %s; " +
                "-fx-border-color: %s; " +
                "-fx-border-radius: %f; " +
                "-fx-background-radius: %f;",
                toRGBCode(backgroundColor), toRGBCode(borderColor), borderRadius, borderRadius
        ));
    }
}
