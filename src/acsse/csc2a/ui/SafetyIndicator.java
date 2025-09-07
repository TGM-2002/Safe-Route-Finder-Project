package acsse.csc2a.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.effect.DropShadow;

/**
 * The SafetyIndicator class represents a visual component that displays a safety status indicator.
 * It dynamically changes the background color and text based on a crime score, providing users
 * with information on the safety of a given area.
 */
public class SafetyIndicator extends StackPane {

    private Rectangle backgroundRect;
    private Polygon shield;
    private Text safetyText;
    private Color currentBackgroundColor = Color.valueOf("#1E293B"); // Default: Dark
    private Color shieldColor = Color.WHITE;
    private double indicatorWidth = 120;
    private double indicatorHeight = 30;
    private double borderRadius = 5;

    /**
     * Constructs a SafetyIndicator with default styling and behavior.
     */
    public SafetyIndicator() {
        initialize();
    }

    /**
     * Initializes the visual components of the SafetyIndicator, including the background, shield,
     * and safety text. It also applies a glowing effect to the indicator.
     */
    private void initialize() {
        this.setPrefWidth(indicatorWidth);
        this.setPrefHeight(indicatorHeight);
        this.setMaxWidth(indicatorWidth);
        this.setMaxHeight(indicatorHeight);
        this.setPadding(new Insets(5));
        this.setAlignment(Pos.CENTER);
        this.setStyle(String.format(
                "-fx-background-color: %s; " +
                "-fx-border-radius: %f; " +
                "-fx-background-radius: %f;",
                toRGBCode(currentBackgroundColor),
                borderRadius, borderRadius
        ));

        backgroundRect = new Rectangle(indicatorWidth, indicatorHeight);
        backgroundRect.setFill(currentBackgroundColor);
        backgroundRect.setArcWidth(borderRadius * 2);
        backgroundRect.setArcHeight(borderRadius * 2);
        backgroundRect.setVisible(false);

        shield = createShield();
        shield.setFill(shieldColor);

        safetyText = new Text("SAFE");
        safetyText.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        safetyText.setFill(Color.valueOf("#64FFDA")); // Teal text

        StackPane.setAlignment(shield, Pos.CENTER_LEFT);
        StackPane.setMargin(shield, new Insets(0, 5, 0, 5));
        StackPane.setAlignment(safetyText, Pos.CENTER_RIGHT);
        StackPane.setMargin(safetyText, new Insets(0, 5, 0, 5));

        applyGlowEffect();

        this.getChildren().addAll(backgroundRect, shield, safetyText);
    }

    /**
     * Creates a shield shape that is used in the SafetyIndicator.
     * 
     * @return A Polygon representing the shield shape.
     */
    private Polygon createShield() {
        Polygon polygon = new Polygon();
        double shieldWidth = indicatorHeight * 0.6;
        double shieldHeight = indicatorHeight * 0.6;
        polygon.getPoints().addAll(
                0.0, shieldHeight * 0.5,
                shieldWidth * 0.2, 0.0,
                shieldWidth * 0.8, 0.0,
                shieldWidth, shieldHeight * 0.5,
                shieldWidth * 0.8, shieldHeight,
                shieldWidth * 0.2, shieldHeight
        );
        return polygon;
    }

    /**
     * Applies a glowing effect to the SafetyIndicator.
     */
    private void applyGlowEffect() {
        DropShadow glow = new DropShadow();
        glow.setColor(Color.rgb(100, 255, 218, 0.7)); // Teal glow
        glow.setRadius(8);
        glow.setSpread(0.5);
        this.setEffect(glow);
    }

    /**
     * Sets the safety level of the indicator based on the crime score.
     * It updates the background color, text, and glow effect.
     * 
     * @param crimeScore The crime score used to determine the safety level.
     */
    public void setSafetyLevel(double crimeScore) {
        Color bgColor;
        String text;

        currentBackgroundColor = Color.valueOf("#1E293B"); // Default: Dark

        if (crimeScore <= 3) {
            bgColor = Color.valueOf("#80CBC4"); // A softer teal
            text = "SAFE";
        } else if (crimeScore <= 7) {
            bgColor = Color.valueOf("#F0AD4E"); // A muted orange-yellow
            text = "CAUTION";
        } else {
            bgColor = Color.valueOf("#D9534F"); // A less intense red
            text = "UNSAFE";
        }

        this.setStyle(String.format(
                "-fx-background-color: %s; " +
                "-fx-border-radius: %f; " +
                "-fx-background-radius: %f;",
                toRGBCode(bgColor),
                borderRadius, borderRadius
        ));
        backgroundRect.setFill(bgColor);
        safetyText.setText(text);
        safetyText.setFill(Color.valueOf("#12181F")); // Dark text on teal/yellow/red
        applyGlowEffect();
    }

    /**
     * Converts a Color object to an RGB hex code string.
     * 
     * @param color The color to convert.
     * @return The RGB hex code string representing the color.
     */
    private static String toRGBCode(Color color) {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }

    /**
     * Sets the background color of the SafetyIndicator.
     * 
     * @param color The new background color.
     */
    public void setBackgroundColor(Color color) {
        currentBackgroundColor = color;
        this.setStyle(String.format(
                "-fx-background-color: %s; " +
                "-fx-border-radius: %f; " +
                "-fx-background-radius: %f;",
                toRGBCode(currentBackgroundColor),
                borderRadius, borderRadius
        ));
        backgroundRect.setFill(currentBackgroundColor);
        applyGlowEffect();
    }

    /**
     * Sets the font for the safety text in the indicator.
     * 
     * @param font The new font for the safety text.
     */
    public void setBorderColor(Color color) {
    }

    public void setTextFont(Font font) {
        safetyText.setFont(font);
    }
    /**
     * Sets the color of the safety text.
     * 
     * @param color The new color for the safety text.
     */
    public void setTextColor(Color color) {
        safetyText.setFill(color);
    }

    /**
     * Sets the color of the shield.
     * 
     * @param color The new color for the shield.
     */
    public void setShieldColor(Color color) {
        shieldColor = color;
        shield.setFill(color);
    }

    /**
     * Sets the size of the SafetyIndicator.
     * 
     * @param width  The new width for the indicator.
     * @param height The new height for the indicator.
     */
    public void setIndicatorSize(double width, double height) {
        indicatorWidth = width;
        indicatorHeight = height;
        this.setPrefWidth(indicatorWidth);
        this.setPrefHeight(indicatorHeight);
        this.setMaxWidth(indicatorWidth);
        this.setMaxHeight(indicatorHeight);
        backgroundRect.setWidth(indicatorWidth);
        backgroundRect.setHeight(indicatorHeight);
        shield = createShield();
        shield.setFill(shieldColor);
        StackPane.setAlignment(shield, Pos.CENTER_LEFT);
        StackPane.setMargin(shield, new Insets(0, 5, 0, 5));
        StackPane.setAlignment(safetyText, Pos.CENTER_RIGHT);
        StackPane.setMargin(safetyText, new Insets(0, 5, 0, 5));
        applyGlowEffect();
    }

    /**
     * Sets the border radius for the SafetyIndicator's background and shield.
     * 
     * @param radius The new border radius.
     */
    public void setBorderRadius(double radius) {
        borderRadius = radius;
        this.setStyle(String.format(
                "-fx-background-color: %s; " +
                "-fx-border-radius: %f; " +
                "-fx-background-radius: %f;",
                toRGBCode(currentBackgroundColor),
                borderRadius, borderRadius
        ));
        backgroundRect.setArcWidth(radius * 2);
        backgroundRect.setArcHeight(radius * 2);
        applyGlowEffect();
    }
}