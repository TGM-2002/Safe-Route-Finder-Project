package acsse.csc2a.ui.map;



import javafx.animation.AnimationTimer;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Bounds;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;

import acsse.csc2a.pathfinding.Node;


import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.io.File;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static acsse.csc2a.pathfinding.MapPathfinder.isGrey;
import static acsse.csc2a.pathfinding.MapPathfinder.getCrimeScore;
/**
 * MapCanvas is a custom JavaFX Canvas extension for displaying, interacting with,
 * and overlaying data on top of a base map image. It provides utility methods for
 * visualizing markers, animated markers, crime overlays, drawing lines, and exporting images.
 */
public class MapCanvas extends Canvas {

    private Image image;
    private GraphicsContext gc;
    private WritableImage outputImage;
    private double currentLineWidth;
    private Color currentStroke;
    private StrokeLineCap currentLineCap;
    private StrokeLineJoin currentLineJoin;

   private AnimationTimer startMarkerTimer;
   private AnimationTimer endMarkerTimer;



   /**
    * Constructs a MapCanvas by loading an image from the specified path.
    *
    * @param imagePath The file path to the map image.
    * @throws Exception If the image fails to load.
    */
    public MapCanvas(String imagePath) throws Exception {
    	java.io.InputStream inputStream = getClass().getResourceAsStream(imagePath);
        image = new Image(inputStream);
        setWidth(image.getWidth());
        setHeight(image.getHeight());
        gc = getGraphicsContext2D();
        gc.drawImage(image, 0, 0);
        outputImage = new WritableImage(image.getPixelReader(), (int) image.getWidth(), (int) image.getHeight());
        currentLineWidth = gc.getLineWidth();
        currentStroke = (Color) gc.getStroke();
        currentLineCap = gc.getLineCap();
        currentLineJoin = gc.getLineJoin();
    }

    /** @return The width of the loaded image. */
    public double getImgWidth() {
        return image.getWidth();
    }

    /** @return The height of the loaded image. */
    public double getImgHeight() {
        return image.getHeight();
    }

    /** @return The WritableImage representation of the base image. */
    public WritableImage getOutputImage() {
        return outputImage;
    }

    /**
     * Gets the color of a pixel at the specified (x, y) position.
     *
     * @param x X-coordinate.
     * @param y Y-coordinate.
     * @return Color at the specified pixel or TRANSPARENT if out of bounds.
     */
    public Color getPixelColor(int x, int y) {
        if (x >= 0 && y >= 0 && x < outputImage.getWidth() && y < outputImage.getHeight()) {
            return outputImage.getPixelReader().getColor(x, y);
        }
        return Color.TRANSPARENT; // Or handle out-of-bounds appropriately
    }

    /**
     * Draws a simple circular marker at the specified location.
     *
     * @param x     X-coordinate of the marker.
     * @param y     Y-coordinate of the marker.
     * @param color Color of the marker.
     */
    public void drawMarker(int x, int y, Color color) {
        gc.setFill(color);
        gc.fillOval(x - 5, y - 5, 10, 10);
    }

    /**
     * Stops any ongoing animated marker timers.
     */
    public void stopAllMarkerAnimations() {
        if (startMarkerTimer != null) {
            startMarkerTimer.stop();
            startMarkerTimer = null;
        }
        if (endMarkerTimer != null) {
            endMarkerTimer.stop();
            endMarkerTimer = null;
        }
    }


  

    /**
     * Draws two pulsating animated markers with ETA label between two points.
     *
     * @param startX           X-coordinate of start marker.
     * @param startY           Y-coordinate of start marker.
     * @param endX             X-coordinate of end marker.
     * @param endY             Y-coordinate of end marker.
     * @param startMarkerImage Image used for start marker.
     * @param endMarkerImage   Image used for end marker.
     */
    public void drawMarkerPulsate(
            int startX, int startY,
            int endX, int endY,
            Image startMarkerImage,
            Image endMarkerImage) {

        final double baseScale = 0.035;
        final double pulseAmplitude = 0.01;
        final double pulseDuration = 1.0;

        final double startImageWidth = startMarkerImage.getWidth();
        final double startImageHeight = startMarkerImage.getHeight();
        final double endImageWidth = endMarkerImage.getWidth();
        final double endImageHeight = endMarkerImage.getHeight();
        final double maxStartSize = Math.max(startImageWidth, startImageHeight) * (baseScale + pulseAmplitude);
        final double maxEndSize = Math.max(endImageWidth, endImageHeight) * (baseScale + pulseAmplitude);

        // Stop existing timers before starting new ones
        stopAllMarkerAnimations();
        GaussianBlur blur = new GaussianBlur(0);
        gc.setEffect(blur);

        // Start marker animation
        startMarkerTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double time = System.nanoTime() / 1e9;
                double pulsePhase = (time % pulseDuration) / pulseDuration;
                double scalePulse = baseScale + pulseAmplitude * Math.sin(2 * Math.PI * pulsePhase);
                double drawWidth = startImageWidth * scalePulse;
                double drawHeight = startImageHeight * scalePulse;

                // Clear marker area
                gc.clearRect(startX - maxStartSize / 2, startY - maxStartSize / 2, maxStartSize, maxStartSize);

                // OPTIONAL: Draw glow manually (before the image) — avoid global blur
                gc.save();
                gc.setGlobalAlpha(0.5); // Transparent glow
                gc.setFill(Color.CYAN);
                gc.fillOval(startX - drawWidth / 2, startY - drawHeight / 2, drawWidth, drawHeight);
                gc.restore();

                // Draw the actual marker image (without effect)
                gc.drawImage(startMarkerImage, startX - drawWidth / 2, startY - drawHeight / 2, drawWidth, drawHeight);
            }
        };
        startMarkerTimer.start();

        // End marker animation
        endMarkerTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double time = System.nanoTime() / 1e9;
                double pulsePhase = (time % pulseDuration) / pulseDuration;
                double scalePulse = baseScale + pulseAmplitude * Math.sin(2 * Math.PI * pulsePhase);
                double drawWidth = endImageWidth * scalePulse;
                double drawHeight = endImageHeight * scalePulse;

                // Clear marker area
                gc.clearRect(endX - maxEndSize / 2, endY - maxEndSize / 2, maxEndSize, maxEndSize);

                // OPTIONAL: Draw glow manually
                gc.save();
                gc.setGlobalAlpha(0.5); // Transparent glow
                gc.setFill(Color.CYAN);
                gc.fillOval(endX - drawWidth / 2, endY - drawHeight / 2, drawWidth, drawHeight);
                gc.restore();

                // Draw the actual marker image (without effect)
                gc.drawImage(endMarkerImage, endX - drawWidth / 2, endY - drawHeight / 2, drawWidth, drawHeight);
             // Draw ETA text above the marker
             // Set font and label
                gc.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
                gc.setTextAlign(TextAlignment.CENTER);
                gc.setTextBaseline(VPos.CENTER);

                String etaLabel ="🚶 " +calculateETA(startX, startY, endX, endY);
                double labelPaddingX = 8;
                double labelPaddingY = 4;

                // Measure text
                Text tempText = new Text(etaLabel);
                tempText.setFont(gc.getFont());
                new Scene(new Group(tempText)); // Required to get accurate bounds
                Bounds bounds = tempText.getLayoutBounds();
                double labelWidth = bounds.getWidth() + labelPaddingX * 2;
                double labelHeight = bounds.getHeight() + labelPaddingY * 2;

                // Background rectangle position
                double rectX = endX - labelWidth / 2;
                double rectY = endY - drawHeight / 2 - labelHeight - 5;

                // Draw semi-transparent background
                gc.setFill(Color.rgb(255, 255, 255, 0.85)); // translucent white
                gc.fillRoundRect(rectX, rectY, labelWidth, labelHeight, 10, 10);

                // Optional: add border
                gc.setStroke(Color.LIGHTGRAY);
                gc.strokeRoundRect(rectX, rectY, labelWidth, labelHeight, 10, 10);

                // Draw the ETA text over it
                gc.setFill(Color.web("#202124")); // Dark gray for contrast
                gc.fillText(etaLabel, endX, rectY + labelHeight / 2);

            }
        };
        endMarkerTimer.start();
    }
    
    /**
     * Calculates estimated time of arrival (ETA) based on human walking speed.
     *
     * @param startX X-coordinate of start point.
     * @param startY Y-coordinate of start point.
     * @param endX   X-coordinate of destination.
     * @param endY   Y-coordinate of destination.
     * @return String representing ETA in "HH:mm:ss" format.
     */
    public static String calculateETA(int startX, int startY, int endX, int endY) {
        // Human walking speed in meters per second (approx 1.4 m/s)
        double speed = 1.4;

        // Calculate the Euclidean distance between the start and end points
        double distance = Math.sqrt(Math.pow(endX - startX, 2) + Math.pow(endY - startY, 2));

        // Calculate time in seconds based on the speed
        double timeInSeconds = distance / speed;

        // Get the current time using LocalTime
        LocalTime currentTime = LocalTime.now();

        // Add the estimated time to the current time
        LocalTime etaTime = currentTime.plusSeconds((long) timeInSeconds);

        // Format the ETA as a string
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        return etaTime.format(formatter);
    }


    /**
     * Redraws the base map image, clearing any overlays.
     */
    public void redrawBaseMap() {
        gc.clearRect(0, 0, getWidth(), getHeight());
        gc.drawImage(image, 0, 0);
    }
    /**
     * Overlays a color on map areas that exceed a specified crime threshold.
     *
     * @param threshold Crime score threshold for highlighting.
     */
    public void overlayCrime(double threshold) {
        PixelReader reader = outputImage.getPixelReader();
        gc.clearRect(0, 0, getWidth(), getHeight()); // Clear the canvas
        gc.drawImage(image, 0, 0); // Redraw the base map
       

        for (int x = 0; x < outputImage.getWidth(); x++) {
            for (int y = 0; y < outputImage.getHeight(); y++) {
                Color c = reader.getColor(x, y);
                
                if (isGrey(c)) {
                    double score = getCrimeScore(c);
                    //System.out.println(score);
                    if (score > threshold) {
                    	//System.out.println(score);
                        gc.setFill(Color.rgb(100, 255, 218)); // Teal with 20% opacity
                        gc.fillRect(x, y, 1, 1);
                    }
                }
            }
        }
    }

    /**
     * Draws a stroked line between two points.
     *
     * @param x1 Starting X-coordinate.
     * @param y1 Starting Y-coordinate.
     * @param x2 Ending X-coordinate.
     * @param y2 Ending Y-coordinate.
     */
    public void strokeLine(double x1, double y1, double x2, double y2) {
        gc.strokeLine(x1, y1, x2, y2);
    }

    /**
     * Sets the line width for future strokes.
     *
     * @param lineWidth Desired line width.
     */
    public void setLineWidth(double lineWidth) {
        currentLineWidth = gc.getLineWidth();
        gc.setLineWidth(lineWidth);
    }

    /** Restores the previously saved line width. */
    public void restoreLineWidth() {
        gc.setLineWidth(currentLineWidth);
    }

    /**
     * Sets the stroke color for future drawing operations.
     *
     * @param color Desired stroke color.
     */
    public void setStroke(Color color) {
        currentStroke = (Color) gc.getStroke();
        gc.setStroke(color);
    }

    /** Restores the previously saved stroke color. */
    public void restoreStroke() {
        gc.setStroke(currentStroke);
    }

    /**
     * Sets the line cap style for future strokes.
     *
     * @param cap Desired line cap style.
     */
    public void setLineCap(StrokeLineCap cap) {
        currentLineCap = gc.getLineCap();
        gc.setLineCap(cap);
    }

    /** Restores the previously saved line cap style. */
    public void restoreLineCap() {
        gc.setLineCap(currentLineCap);
    }

    /**
     * Sets the line join style for future strokes.
     *
     * @param join Desired line join style.
     */
    public void setLineJoin(StrokeLineJoin join) {
        currentLineJoin = gc.getLineJoin();
        gc.setLineJoin(join);
    }

    /** Restores the previously saved line join style. */
    public void restoreLineJoin() {
        gc.setLineJoin(currentLineJoin);
    }

    /**
     * Exports the current canvas image to a PNG file chosen via file dialog.
     *
     * @param stage The current Stage for displaying the file dialog.
     */
    public void export(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Canvas Image");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PNG Files", "*.png")
        );

        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            WritableImage snapshot = snapshot(null, null);
            BufferedImage bufferedImage = SwingFXUtils.fromFXImage(snapshot, null);
            try {
                ImageIO.write(bufferedImage, "png", file);
                System.out.println("Saved to: " + file.getAbsolutePath());
            } catch (IOException ex) {
                System.err.println("Error saving image: " + ex.getMessage());
            }
        }
    }
    /**
     * Displays location markers and labels for points exceeding a given crime score.
     *
     * @param locationMap Map of location names to Node objects containing location data.
     * @param threshold   Crime score threshold for displaying locations.
     */
    public void showLocationInfo(Map<String, Node> locationMap, double threshold) {
        gc.clearRect(0, 0, getWidth(), getHeight());
        gc.drawImage(image, 0, 0);

        locationMap.forEach((name, node) -> {
            if (node.getCrimeScore() > threshold) {
                // 1. Teal Circles with Subtle Glow
            	Color circleColor = Color.rgb(178, 34, 34, 0.3); // Deep red (firebrick) with 30% opacity
                gc.setFill(circleColor);
                gc.fillOval(node.x - 5, node.y - 5, 10, 10);

                // Add a subtle glow effect (DropShadow)
                DropShadow glow = new DropShadow();
                glow.setColor(Color.rgb(100, 255, 218, 0.6)); // Brighter teal
                glow.setRadius(5);
                glow.setSpread(0.5);
                gc.setEffect(glow);
                gc.fillOval(node.x - 5, node.y - 5, 10, 10); // Redraw with glow
                gc.setEffect(null); // Clear the effect

                // 2. Light Text with Shadow
                Color textColor = Color.rgb(204, 214, 246, 0.8); // Light grayish-blue (CCD6F6) with opacity
                gc.setFill(textColor);
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12)); // Match UI font
                gc.fillText(name, node.x + 10, node.y - 10);

                // Add a subtle shadow to the text
                DropShadow textShadow = new DropShadow();
                textShadow.setColor(Color.rgb(0, 0, 0, 0.5)); // Dark shadow
                textShadow.setRadius(3);
                textShadow.setOffsetX(1);
                textShadow.setOffsetY(1);
                gc.setEffect(textShadow);
                gc.fillText(name, node.x + 10, node.y - 10); // Redraw with shadow
                gc.setEffect(null); // Clear the effect
            }
        });
    }
}