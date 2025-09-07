package acsse.csc2a.ui;



import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import acsse.csc2a.pathfinding.MapPathfinder;
import acsse.csc2a.pathfinding.Node;
import acsse.csc2a.ui.map.MapCanvas;
import acsse.csc2a.utils.AlertUtils;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.transform.Scale;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class RouteFinderScreen {

    private MapCanvas mapCanvas;
    private Node start = null, end = null;
    private boolean crimeOverlayVisible = false;
    private Slider crimeSlider;
    private CheckBox crimeAwareRouting;
    private Stage primaryStage;
    private ComboBox<String> startLocationCombo;
    private ComboBox<String> destinationCombo;
    private Map<String, Node> locationMap = new HashMap<>();
    private Scene scene;
    private ClockDisplay clockDisplay;
    private SafetyIndicator safetyIndicator;
    private final double MIN_ZOOM = 0.7; // Slightly zoomed in by default
    private final double MAX_ZOOM = 2.5;
    private Image markerEndImage;
    private Image markerStartImage;




    /**
     * Constructs a RouteFinderScreen instance.
     * 
     * @param primaryStage The primary stage for the application window.
     */
    public RouteFinderScreen(Stage primaryStage) {
        this.primaryStage = primaryStage;
        try {
        	//initializeMain();
        initializeFuture();
        } catch (Exception e) {
            e.printStackTrace();
            Label errorLabel = new Label("Error initializing Route Finder Screen.");
            StackPane errorPane = new StackPane(errorLabel);
            scene = new Scene(errorPane, 300, 100);
        }
    }

    

    /**
     * Gets the scene for the RouteFinderScreen.
     * 
     * @return The scene associated with this screen.
     */
    public Scene getScene() {
        return scene;
    }


    /**
     * Displays the RouteFinderScreen scene.
     */
    public void show() {
        primaryStage.setScene(scene);
        primaryStage.setTitle("Crime-Aware Pathfinder");
        primaryStage.show();
    }

    /**
     * Loads location data from a CSV file.
     * 
     * @param filePath The path to the file containing location data.
     * @return A list of location names.
     */
    private List<String> loadLocationsFromTextFile(String filePath) {
        List<String> locationNames = new ArrayList<>();
        InputStream inputStream = getClass().getResourceAsStream(filePath);
        try (Scanner reader = new Scanner(inputStream)) {
            String line;
            boolean isFirstLine = true;

            while (reader.hasNextLine()) {
                line = reader.nextLine();

                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String name = parts[0].trim();
                    int x = Integer.parseInt(parts[1].trim());
                    int y = Integer.parseInt(parts[2].trim());
                    double crimeScore=Double.parseDouble(parts[3]) ;
                    locationNames.add(name);
                    Node node=new Node(x, y, true);
                    node.setCrimeScore(crimeScore);
                    locationMap.put(name, node);
                } else {
                    System.err.println("Invalid location format: " + line);
                }
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        return locationNames;
    }

    /**
     * Updates the selected item in the combo box based on coordinates.
     * 
     * @param comboBox The combo box to update.
     * @param x        The x coordinate of the selected location.
     * @param y        The y coordinate of the selected location.
     */
    private void updateComboBoxSelection(ComboBox<String> comboBox, int x, int y) {
        for (Map.Entry<String, Node> entry : locationMap.entrySet()) {
            if (entry.getValue().x == x && entry.getValue().y == y) {
                comboBox.setValue(entry.getKey());
                return;
            }
        }
        comboBox.setValue(String.format("Point (%.0f, %.0f)", (double) x, (double) y)); // Fallback
    }


    /**
     * Executes the pathfinding process if both start and end locations are set.
     */
    private void runPathfinding() {
        if (start != null && end != null) {
            MapPathfinder finder = new MapPathfinder();
            MapPathfinder.PathResult result = finder.findPath(
                    mapCanvas.getOutputImage(),
                    start,
                    end,
                    crimeAwareRouting.isSelected(),
                    crimeSlider.getValue()
            );

            // Draw base map
            mapCanvas.redrawBaseMap();
            if (crimeOverlayVisible) {
				overlayCrime();
			}


            // Draw start and end markers


			try {
				InputStream markerEndStream = getClass().getResourceAsStream("/resources/mapicon.png");
				if (markerEndStream == null) throw new FileNotFoundException("Could not find resource: /resources/mapicon.png");
				markerEndImage = new Image(markerEndStream);

				InputStream markerStartStream = getClass().getResourceAsStream("/resources/mapStartIcon.png");
				if (markerStartStream == null) throw new FileNotFoundException("Could not find resource: /resources/mapStartIcon.png");
				markerStartImage = new Image(markerStartStream);

				mapCanvas.stopAllMarkerAnimations();
				  mapCanvas.drawMarkerPulsate(start.x, start.y, end.x, end.y, markerStartImage,markerEndImage); // A vibrant green-teal

			} catch (FileNotFoundException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}



            System.out.println("Start: " + start.x + ":" + start.y + ", End: " + end.x + ":" + end.y);

            // Shadow/soft outline for path (underlayer)
            mapCanvas.setLineWidth(5.0); // Make shadow thicker
            mapCanvas.setStroke(Color.rgb(50, 100, 50, 0.3)); // More opaque shadow
            mapCanvas.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
            mapCanvas.setLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
            if (result != null && result.path != null && result.path.size() > 1) {
                for (int i = 0; i < result.path.size() - 1; i++) {
                    var from = result.path.get(i);
                    var to = result.path.get(i + 1);
                    mapCanvas.strokeLine(from.x, from.y, to.x, to.y);
                }

                // Main path line (thin and professional)
                mapCanvas.setLineWidth(2.5); // Slightly thicker main line
                mapCanvas.setStroke(Color.valueOf("#64FFDA")); // Medium sea green
                for (int i = 0; i < result.path.size() - 1; i++) {
                    var from = result.path.get(i);
                    var to = result.path.get(i + 1);
                    mapCanvas.strokeLine(from.x, from.y, to.x, to.y);
                }
            }
            mapCanvas.restoreLineWidth();
            mapCanvas.restoreStroke();
            updateSafetyIndicator();
        } else {
            System.out.println("Start and/or end node not selected.");
        }
    }

    /**
     * Toggles the visibility of the crime overlay.
     */
    private void toggleCrimeOverlay() {
        mapCanvas.redrawBaseMap();
        if (crimeOverlayVisible) {
			overlayCrime();
		}
        if (start != null) {
			mapCanvas.drawMarker(start.x, start.y, Color.RED);
		}
        if (end != null) {
			mapCanvas.drawMarker(end.x, end.y, Color.BLUE);
		}
        if (start != null && end != null) {
			runPathfinding();
		}
    }

    /**
     * Overlays crime data onto the map based on the selected threshold.
     */
    private void overlayCrime() {
        double threshold = crimeSlider.getValue();

        mapCanvas.showLocationInfo(locationMap,threshold);
        //highlightHighCrimeAreas(threshold);
    }




    /**
     * Updates the safety indicator based on the current time and crime score.
     */
    private void updateSafetyIndicator() {
        LocalTime currentTime = LocalTime.now();
        double crimeScore = calculateTimeBasedCrimeScore(currentTime);
        safetyIndicator.setSafetyLevel(crimeScore);
    }

    /**
     * Calculates the crime score based on the current time.
     * 
     * @param time The current time.
     * @return The calculated crime score.
     */
    private double calculateTimeBasedCrimeScore(LocalTime time) {
        // *** IMPORTANT:  This is where you implement your crime score logic! ***
        // This is a placeholder example. Replace it with your actual algorithm.
        int hour = time.getHour();
        if (hour >= 22 || hour < 6) {
            return 8.0; // High crime risk at night
        } else if (hour >= 18 || hour < 8) {
            return 5.0; // Moderate risk in early morning/evening
        } else {
            return 2.0; // Lower risk during the day
        }
    }



    /**
     * Initializes the user interface components and event handlers.
     * 
     * @throws Exception If any initialization fails.
     */
    private void initializeFuture() throws Exception {
    	

    	    mapCanvas = new MapCanvas("/resources/map.png");
    	    Group zoomGroup = new Group(mapCanvas);
    	    StackPane canvasPane = new StackPane(zoomGroup);
    	    canvasPane.getStyleClass().add("map-container");

    	    Scale scale = new Scale(1.0, 1.0, 0, 0);
    	    zoomGroup.getTransforms().add(scale);

    	    canvasPane.setOnZoom(event -> {
    	        double zoomFactor = event.getZoomFactor();
    	        double newScaleX = scale.getX() * zoomFactor;
    	        double newScaleY = scale.getY() * zoomFactor;

    	        if (newScaleX < MIN_ZOOM || newScaleX > MAX_ZOOM) {
    	            event.consume();
    	            return;
    	        }

    	        scale.setPivotX(event.getX());
    	        scale.setPivotY(event.getY());
    	        scale.setX(newScaleX);
    	        scale.setY(newScaleY);

    	        event.consume();
    	    });

    	    Tooltip crimeTooltip = new Tooltip();
    	    Tooltip.install(mapCanvas, crimeTooltip);
    	    crimeTooltip.getStyleClass().add("crime-tooltip");

    	    mapCanvas.setOnMouseMoved(e -> {
    	        int x = (int) e.getX();
    	        int y = (int) e.getY();
    	        if (x >= 0 && y >= 0 && x < mapCanvas.getWidth() && y < mapCanvas.getHeight()) {
    	            Color c = mapCanvas.getPixelColor(x, y);
    	            if (MapPathfinder.isGrey(c)) {
    	                double score = MapPathfinder.getCrimeScore(c);
    	                crimeTooltip.setText(String.format("Crime Score: %.2f", score));
    	                crimeTooltip.show(scene.getWindow(), e.getScreenX() + 10, e.getScreenY() + 10);
    	            } else {
    	                crimeTooltip.hide();
    	            }
    	        } else {
    	            crimeTooltip.hide();
    	        }
    	    });

    	    mapCanvas.setOnMouseClicked(e -> {
    	        int x = (int) e.getX();
    	        int y = (int) e.getY();

    	        if (e.getButton() == MouseButton.PRIMARY) {
    	            start = new Node(x, y, true);
    	            mapCanvas.drawMarker(x, y, Color.valueOf("#2ecc71"));
    	            updateComboBoxSelection(startLocationCombo, x, y);
    	        } else if (e.getButton() == MouseButton.SECONDARY) {
    	            end = new Node(x, y, true);
    	            mapCanvas.drawMarker(x, y, Color.valueOf("#3498db"));
    	            updateComboBoxSelection(destinationCombo, x, y);
    	        }

    	        if (start != null && end != null) {
    	            runPathfinding();
    	            System.out.println(start.x + ":" + start.y);
    	        }
    	    });

    	    clockDisplay = new ClockDisplay();
    	    clockDisplay.setDigitColor(Color.WHITE);
    	    clockDisplay.setBackgroundColor(Color.BLACK);
    	    clockDisplay.setBorderColor(Color.LIGHTGRAY);
    	    clockDisplay.setDigitSize(30);
    	    clockDisplay.setClockSize(180, 40);
    	    clockDisplay.setBorderRadius(8);

    	    safetyIndicator = new SafetyIndicator();
    	   // safetyIndicator.setBackgroundColor(Color.valueOf("#2ecc71")); // Initial color (e.g., green)
    	    safetyIndicator.setBorderColor(Color.LIGHTGRAY);
    	    safetyIndicator.setTextColor(Color.valueOf("#64FFDA")); // Ensure teal text
    	    safetyIndicator.setTextFont(Font.font("Verdana", FontWeight.BOLD, 11));
    	    safetyIndicator.setShieldColor(Color.WHITE);
    	    safetyIndicator.setIndicatorSize(180, 40);
    	    safetyIndicator.setBorderRadius(8);


    	    Button exitButton = new Button("Exit");
    	    exitButton.getStyleClass().add("action-button");
    	    exitButton.setMinWidth(180);
    	    exitButton.setMinHeight(40); // Set the minHeight here
    	    exitButton.setOnAction(e -> {
    	        Platform.exit();
    	    });
    	    HBox topContainer = new HBox(20);
    	    topContainer.setAlignment(Pos.CENTER);
    	    topContainer.getStyleClass().add("top-container");
    	    topContainer.getChildren().addAll(clockDisplay, safetyIndicator,exitButton);

    	    Label startLabel = new Label("Start Location");
    	    startLabel.getStyleClass().add("controls-panel Label");
    	    startLocationCombo = new ComboBox<>();
    	    startLocationCombo.getItems().addAll(loadLocationsFromTextFile("/resources/locationss.txt"));
    	    startLocationCombo.setPromptText("Select start");
    	    startLocationCombo.getStyleClass().add("input-field");

    	    Label destinationLabel = new Label("Destination");
    	    destinationLabel.getStyleClass().add("controls-panel Label");
    	    destinationCombo = new ComboBox<>();
    	    destinationCombo.getItems().addAll(loadLocationsFromTextFile("/resources/locationss.txt"));
    	    destinationCombo.setPromptText("Select destination");
    	    destinationCombo.getStyleClass().add("input-field");

    	    Label sliderLabel = new Label("Crime Threshold:7");
    	    sliderLabel.getStyleClass().add("controls-panel Label");
    	    crimeSlider = new Slider(1, 10, 7);
    	    crimeSlider.setShowTickMarks(true);
    	    crimeSlider.setShowTickLabels(true);
    	    crimeSlider.setMajorTickUnit(1);
    	    crimeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
    	        sliderLabel.setText("Crime Threshold: " + String.format("%.1f", newVal.doubleValue()));
    	        if (crimeOverlayVisible) {
					toggleCrimeOverlay();
				}
    	    });

    	    Label routingOptionsLabel = new Label("Routing Options");
    	    routingOptionsLabel.getStyleClass().add("controls-panel Label");

    	    crimeAwareRouting = new CheckBox("Avoid High Crime Areas");
    	    crimeAwareRouting.getStyleClass().add("controls-panel"); // You might want a specific style for checkboxes

    	    Button toggleCrimeBtn = new Button("Show Crime Map");
    	    toggleCrimeBtn.getStyleClass().add("action-button");
    	    toggleCrimeBtn.setMinWidth(180);
    	    toggleCrimeBtn.setOnAction(e -> {
    	        crimeOverlayVisible = !crimeOverlayVisible;
    	        System.out.println(crimeSlider.getValue());
    	        toggleCrimeOverlay();
    	        toggleCrimeBtn.setText(crimeOverlayVisible ? "Hide Crime Map" : "Show Crime Map");
    	    });
    	    
    	    Button safetyTipsBtn = new Button("Safety Tips");
    	    safetyTipsBtn.getStyleClass().add("action-button");
    	    safetyTipsBtn.setMinWidth(180);
    	    safetyTipsBtn.setOnAction(e -> showSafetyTipsWindow());


    	    Button findRouteButton = new Button("Find Safe Route");
    	    findRouteButton.getStyleClass().add("action-button");
    	    findRouteButton.setMinWidth(180);
    	    findRouteButton.setOnAction(e -> {
    	        String startLocationName = startLocationCombo.getValue();
    	        String endLocationName = destinationCombo.getValue();

    	        if (startLocationName != null && endLocationName != null && startLocationName.equals(endLocationName)) {
    	            AlertUtils.showAlert("Start and End location cannot be the same", "Selection Error", "WARNING");
    	            return;
    	        }

    	        if (startLocationName != null && endLocationName != null &&
    	                locationMap.containsKey(startLocationName) && locationMap.containsKey(endLocationName)) {
    	            start = locationMap.get(startLocationName);
    	            end = locationMap.get(endLocationName);

    	            if (crimeOverlayVisible) {
						overlayCrime();
					}
    	            mapCanvas.getGraphicsContext2D().clearRect(0, 0, mapCanvas.getWidth(), mapCanvas.getHeight()); // Force clear
    	            mapCanvas.redrawBaseMap();
    	          
    				try {
    					InputStream markerEndStream = getClass().getResourceAsStream("/resources/mapicon.png");
    					if (markerEndStream == null) throw new FileNotFoundException("Could not find resource: /resources/mapicon.png");
    					markerEndImage = new Image(markerEndStream);

    					InputStream markerStartStream = getClass().getResourceAsStream("/resources/mapStartIcon.png");
    					if (markerStartStream == null) throw new FileNotFoundException("Could not find resource: /resources/mapStartIcon.png");
    					markerStartImage = new Image(markerStartStream);


    					  mapCanvas.drawMarkerPulsate(start.x, start.y, end.x, end.y, markerStartImage,markerEndImage); // A vibrant green-teal
    				} catch (FileNotFoundException x) {
    					// TODO Auto-generated catch block
    					x.printStackTrace();
    				}


    	            runPathfinding();
    	        } else {
    	            AlertUtils.showAlert("Please select both start and destination locations.", "Selection Error", "WARNING");
    	        }
    	    });

    	   
    	    // Add action for showGraphBtn

    	    Button downloadRouteBtn = new Button("Download Route");
    	    downloadRouteBtn.getStyleClass().add("action-button");
    	    downloadRouteBtn.setMinWidth(180);
    	    downloadRouteBtn.setOnAction(e -> {

    	        mapCanvas.export(primaryStage);
    	        AlertUtils.showAlert("Image has been saved ", "Map Download", "INFORMATION");
    	    });
    	    Button resetBtn = new Button("Reset");

        	resetBtn.getStyleClass().add("action-button");

        	resetBtn.setMinWidth(180);



        	resetBtn.setOnMouseClicked(e -> {

        	WelcomeScreen welcomeScreen = new WelcomeScreen(primaryStage);

        	welcomeScreen.show();

        	});




    	    VBox controlsPanel = new VBox(15);
    	    controlsPanel.setPadding(new Insets(20));
    	    controlsPanel.getStyleClass().add("controls-panel");
    	    controlsPanel.getChildren().addAll(
    	            new Label("Start Location"), startLocationCombo,
    	            new Label("Destination"), destinationCombo,
    	            sliderLabel, crimeSlider,
    	            new Label("Routing Options"),
    	            crimeAwareRouting, // Added the crimeAwareRouting CheckBox here
    	            toggleCrimeBtn,
    	            findRouteButton,
    	            downloadRouteBtn,
    	            safetyTipsBtn,
    	            resetBtn
    	    );

    	    BorderPane root = new BorderPane();
    	    root.setTop(topContainer);
    	    root.setCenter(canvasPane);
    	    root.setRight(controlsPanel);



        scene = new Scene(root, mapCanvas.getWidth() + 300, mapCanvas.getHeight() + 280);
        scene.getStylesheets().add(getClass().getResource("/Styling/styleTest.css").toExternalForm());
    }
    
    private void showSafetyTipsWindow() {
        Stage tipsStage = new Stage();
        tipsStage.setTitle("Safety Tips");
        tipsStage.initOwner(primaryStage);
        tipsStage.initModality(Modality.APPLICATION_MODAL); // Blocks map window until closed

        VBox tipsLayout = new VBox(15);
        tipsLayout.setPadding(new Insets(25));
        tipsLayout.setAlignment(Pos.CENTER);
        tipsLayout.getStyleClass().add("safety-window");

        Label title = new Label("Personal Safety Tips");
        title.getStyleClass().add("safety-title");

     // Section header labels
        Label walkingTipsTitle = new Label("🧍‍♂️Walking Tips");
        walkingTipsTitle.getStyleClass().add("safety-section-title");

        Label tip1 = new Label("• Avoid walking alone at night. Travel in groups whenever possible.");
        Label tip2 = new Label("• Stick to well-lit routes and avoid shortcuts through dark alleys.");
        Label tip3 = new Label("• Stay alert. Keep your phone and valuables out of sight.");
        Label tip4 = new Label("• If you feel unsafe, go to the nearest public area or security point.");
        Label tip5 = new Label("• Always let someone know your estimated arrival time.");
        Label tip6 = new Label("• Walk facing traffic, not with your back to it.");
        Label tip7 = new Label("• Trust your instincts — if something feels wrong, leave the area.");

        // Commuting Tips header
        Label commutingTipsTitle = new Label("🚐 Commuting Tips");
        commutingTipsTitle.getStyleClass().add("safety-section-title");

        Label tip8 = new Label("• Wait for public transport in well-populated, visible areas.");
        Label tip9 = new Label("• Board taxis or buses from known, trusted stops.");
        Label tip10 = new Label("• Avoid engaging strangers offering rides outside official points.");
        
        Label[] tips = { tip1, tip2, tip3, tip4, tip5, tip6, tip7, tip8, tip9, tip10 };
        for (Label tip : tips) {
            tip.getStyleClass().add("safety-tip");
        }

        Button closeButton = new Button("Close");
        closeButton.getStyleClass().add("action-button");
        closeButton.setOnAction(e -> tipsStage.close());

        tipsLayout.getChildren().addAll(title,walkingTipsTitle, tip1, tip2, tip3, tip4, tip5, tip6, tip7,
        	    commutingTipsTitle, tip8, tip9, tip10, closeButton);

        Scene tipsScene = new Scene(tipsLayout, 550, 600); 
        tipsScene.getStylesheets().add(getClass().getResource("/Styling/styleTest.css").toExternalForm());

        tipsStage.setScene(tipsScene);
        tipsStage.showAndWait();
    }

}