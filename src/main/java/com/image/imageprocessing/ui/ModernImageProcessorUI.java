package com.image.imageprocessing.ui;

import com.image.imageprocessing.filter.BlurFilter;
import com.image.imageprocessing.filter.BrightnessFilter;
import com.image.imageprocessing.filter.ContrastFilter;
import com.image.imageprocessing.filter.EdgeDetectionFilter;
import com.image.imageprocessing.filter.GreyScaleFilter;
import com.image.imageprocessing.filter.ImageFilter;
import com.image.imageprocessing.filter.SaturationFilter;
import com.image.imageprocessing.filter.SepiaFilter;
import com.image.imageprocessing.filter.VintageFilter;
import com.image.imageprocessing.image.DrawMultipleImagesOnCanvas;
import com.image.imageprocessing.image.InteractiveCanvas;
import com.image.imageprocessing.io.FileImageIO;
import com.image.imageprocessing.io.ImageReadInf;
import com.image.imageprocessing.processor.ImageProcessor;
import com.image.imageprocessing.service.BatchProcessor;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.awt.image.BufferedImage;
import java.io.File;

public class ModernImageProcessorUI {
    
    private Stage primaryStage;
    private DrawMultipleImagesOnCanvas canvas;
    private ImageProcessor processor;
    private BufferedImage currentImage;
    private Label statusLabel;
    private Button processButton;
    private ComboBox<String> filterComboBox;
    private Slider chunkSizeSlider;
    private ProgressBar progressBar;
    private ImageView previewImageView;
    
    // Enhanced features
    private AdvancedFilterControlPanel advancedFilterPanel;
    private RealTimePreview realTimePreview;
    private Button batchProcessButton;
    private TabPane mainTabPane;
    
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.canvas = DrawMultipleImagesOnCanvas.getInstance();
        this.processor = new ImageProcessor();
        
        System.out.println("🎨 Initializing Modern UI Components...");
        
        setupUI();
        
        // Ensure the stage is properly configured and visible
        primaryStage.centerOnScreen();
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(800);
        
        System.out.println("🖥️ Showing main window...");
        primaryStage.show();
        primaryStage.toFront();
        primaryStage.requestFocus();
        
        // Force focus and visibility
        Platform.runLater(() -> {
            primaryStage.setIconified(false);
            primaryStage.toFront();
            primaryStage.requestFocus();
            System.out.println("✅ UI should now be visible and focused!");
        });
    }
    
    private void setupUI() {
        // Initialize enhanced components
        advancedFilterPanel = new AdvancedFilterControlPanel();
        realTimePreview = new RealTimePreview();
        
        // Create main layout with modern styling
        BorderPane mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(15));
        mainLayout.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #f8f9fa, #e9ecef);" +
            "-fx-font-family: 'Segoe UI', Arial, sans-serif;"
        );
        
        // Create tabbed interface
        mainTabPane = new TabPane();
        mainTabPane.setStyle("-fx-background-color: transparent;");
        
        // Quick Processing Tab
        Tab quickTab = new Tab("🚀 Quick Processing");
        quickTab.setClosable(false);
        VBox quickContent = createQuickProcessingTab();
        quickTab.setContent(quickContent);
        
        // Advanced Features Tab
        Tab advancedTab = new Tab("🎨 Advanced Filters");
        advancedTab.setClosable(false);
        HBox advancedContent = createAdvancedTab();
        advancedTab.setContent(advancedContent);
        
        // Batch Processing Tab
        Tab batchTab = new Tab("📦 Batch Processing");
        batchTab.setClosable(false);
        VBox batchContent = createBatchProcessingTab();
        batchTab.setContent(batchContent);
        
        mainTabPane.getTabs().addAll(quickTab, advancedTab, batchTab);
        mainLayout.setCenter(mainTabPane);
        
        // Bottom section - Status
        HBox statusSection = createStatusSection();
        mainLayout.setBottom(statusSection);
        
        // Create scene with enhanced styling
        Scene scene = new Scene(mainLayout, 1600, 1000);
        scene.getStylesheets().add("data:text/css," +
            ".button { -fx-background-radius: 8; -fx-padding: 10 20; }" +
            ".label { -fx-text-fill: #343a40; }" +
            ".combo-box { -fx-background-radius: 6; }" +
            ".tab-pane .tab-header-area { -fx-padding: 10; }" +
            ".tab { -fx-background-radius: 8 8 0 0; -fx-padding: 8 16; }"
        );
        
        primaryStage.setTitle("🎨 Advanced Image Processor - Professional Edition v3.0");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.setMaximized(false);
        
        // Setup filter change callback for real-time preview
        advancedFilterPanel.setFilterChangeCallback(filter -> {
            if (currentImage != null && advancedFilterPanel.isRealTimePreviewEnabled()) {
                realTimePreview.updateFilter(filter);
            }
        });
        
        // Ensure proper display
        System.out.println("✅ Enhanced Modern UI Setup Complete - Professional Edition Ready!");
    }
    
    private VBox createControlPanel() {
        VBox controlPanel = new VBox(20);
        controlPanel.setPadding(new Insets(25));
        controlPanel.setStyle(
            "-fx-background-color: linear-gradient(to right, #ffffff, #f8f9fa);" +
            "-fx-background-radius: 15;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 3);" +
            "-fx-border-color: #e9ecef;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 15;"
        );
        
        // Enhanced Title with icon
        Label titleLabel = new Label("🖼️ Advanced Image Processing Studio");
        titleLabel.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: linear-gradient(to right, #2c3e50, #3498db);" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 2, 0, 0, 1);"
        );
        
        // Modern file selection section
        HBox fileSection = new HBox(15);
        fileSection.setAlignment(Pos.CENTER_LEFT);
        fileSection.setPadding(new Insets(10));
        fileSection.setStyle(
            "-fx-background-color: #f8f9fa;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 15;"
        );
        
        Button selectFileButton = new Button("📁 Browse Images");
        selectFileButton.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #3498db, #2980b9);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 25;" +
            "-fx-background-radius: 8;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 2);" +
            "-fx-cursor: hand;"
        );
        selectFileButton.setOnAction(e -> selectImageFile());
        
        // Hover effect for button
        selectFileButton.setOnMouseEntered(e -> 
            selectFileButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #3cb0fd, #2980b9);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 25;" +
                "-fx-background-radius: 8;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 6, 0, 0, 3);" +
                "-fx-cursor: hand;"
            )
        );
        selectFileButton.setOnMouseExited(e -> 
            selectFileButton.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #3498db, #2980b9);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 25;" +
                "-fx-background-radius: 8;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 2);" +
                "-fx-cursor: hand;"
            )
        );
        
        Label selectedFileLabel = new Label("🔍 No image selected - Click browse to get started");
        selectedFileLabel.setStyle(
            "-fx-text-fill: #6c757d;" +
            "-fx-font-size: 14px;" +
            "-fx-font-style: italic;"
        );
        
        fileSection.getChildren().addAll(selectFileButton, selectedFileLabel);
        
        // Enhanced filter selection
        HBox filterSection = new HBox(15);
        filterSection.setAlignment(Pos.CENTER_LEFT);
        filterSection.setPadding(new Insets(10));
        filterSection.setStyle(
            "-fx-background-color: #f1f3f4;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 15;"
        );
        
        Label filterLabel = new Label("🎭 Choose Filter:");
        filterLabel.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #2c3e50;" +
            "-fx-font-size: 16px;"
        );
        
        filterComboBox = new ComboBox<>();
        filterComboBox.getItems().addAll(
            "Original", "Grayscale", "Sepia", "Blur", "Brightness", "Edge Detection"
        );
        filterComboBox.setValue("Grayscale");
        filterComboBox.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-pref-width: 200;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 8 12;"
        );
        
        filterSection.getChildren().addAll(filterLabel, filterComboBox);
        
        // Enhanced processing options
        HBox optionsSection = new HBox(25);
        optionsSection.setAlignment(Pos.CENTER_LEFT);
        optionsSection.setPadding(new Insets(10));
        optionsSection.setStyle(
            "-fx-background-color: #e8f4f8;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 15;"
        );
        
        // Enhanced chunk size slider
        VBox chunkSizeSection = new VBox(8);
        Label chunkLabel = new Label("⚙️ Processing Chunk Size:");
        chunkLabel.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #2c3e50;" +
            "-fx-font-size: 14px;"
        );
        
        chunkSizeSlider = new Slider(5, 50, 10);
        chunkSizeSlider.setShowTickLabels(true);
        chunkSizeSlider.setShowTickMarks(true);
        chunkSizeSlider.setMajorTickUnit(15);
        chunkSizeSlider.setMinorTickCount(2);
        chunkSizeSlider.setPrefWidth(250);
        chunkSizeSlider.setStyle(
            "-fx-control-inner-background: #ffffff;" +
            "-fx-accent: #3498db;"
        );
        
        Label chunkValueLabel = new Label("10px chunks");
        chunkValueLabel.setStyle(
            "-fx-text-fill: #6c757d;" +
            "-fx-font-size: 12px;" +
            "-fx-font-style: italic;"
        );
        chunkSizeSlider.valueProperty().addListener((obs, old, val) -> 
            chunkValueLabel.setText(String.format("%.0fpx chunks", val.doubleValue())));
        
        chunkSizeSection.getChildren().addAll(chunkLabel, chunkSizeSlider, chunkValueLabel);
        optionsSection.getChildren().addAll(chunkSizeSection);
        
        // Enhanced process button with modern styling
        processButton = new Button("🚀 Start Processing");
        processButton.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #27ae60, #229954);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 15 35;" +
            "-fx-background-radius: 10;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);" +
            "-fx-cursor: hand;"
        );
        processButton.setDisable(true);
        processButton.setOnAction(e -> processCurrentImage());
        
        // Add hover effects for process button
        processButton.setOnMouseEntered(e -> {
            if (!processButton.isDisabled()) {
                processButton.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #2ecc71, #27ae60);" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 18px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 15 35;" +
                    "-fx-background-radius: 10;" +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 7, 0, 0, 3);" +
                    "-fx-cursor: hand;"
                );
            }
        });
        processButton.setOnMouseExited(e -> {
            if (!processButton.isDisabled()) {
                processButton.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #27ae60, #229954);" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 18px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 15 35;" +
                    "-fx-background-radius: 10;" +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);" +
                    "-fx-cursor: hand;"
                );
            }
        });
        
        controlPanel.getChildren().addAll(titleLabel, fileSection, filterSection, optionsSection, processButton);
        
        return controlPanel;
    }
    
    private VBox createQuickProcessingTab() {
        VBox quickTab = new VBox(20);
        quickTab.setPadding(new Insets(20));
        
        // Title
        Label titleLabel = new Label("🚀 Quick Image Processing");
        titleLabel.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #2c3e50;"
        );
        
        // Create simplified version of control panel
        VBox controlPanel = createControlPanel();
        
        // Create preview section
        HBox centerSection = createCenterSection();
        
        quickTab.getChildren().addAll(titleLabel, controlPanel, centerSection);
        return quickTab;
    }
    
    private HBox createAdvancedTab() {
        HBox advancedTab = new HBox(20);
        advancedTab.setPadding(new Insets(20));
        
        // Left side - Advanced filter controls
        VBox leftPanel = new VBox(15);
        leftPanel.setPrefWidth(400);
        
        Label titleLabel = new Label("🎨 Advanced Filter Controls");
        titleLabel.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #2c3e50;"
        );
        
        leftPanel.getChildren().addAll(titleLabel, advancedFilterPanel);
        
        // Right side - Enhanced preview with real-time updates
        VBox rightPanel = new VBox(15);
        rightPanel.setPrefWidth(600);
        
        Label previewLabel = new Label("🔍 Real-time Preview");
        previewLabel.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #2c3e50;"
        );
        
        // Enhanced preview image view
        ImageView enhancedPreviewView = new ImageView();
        enhancedPreviewView.setFitWidth(500);
        enhancedPreviewView.setFitHeight(400);
        enhancedPreviewView.setPreserveRatio(true);
        enhancedPreviewView.setStyle(
            "-fx-background-color: #f8f9fa;" +
            "-fx-border-color: #dee2e6;" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 10;"
        );
        
        // Process button for advanced tab
        Button advancedProcessButton = new Button("🎨 Apply Advanced Filter");
        advancedProcessButton.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #9b59b6, #8e44ad);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 25;" +
            "-fx-background-radius: 8;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 4, 0, 0, 2);"
        );
        advancedProcessButton.setDisable(true);
        advancedProcessButton.setOnAction(e -> processWithAdvancedFilter(enhancedPreviewView));
        
        rightPanel.getChildren().addAll(previewLabel, enhancedPreviewView, advancedProcessButton);
        
        advancedTab.getChildren().addAll(leftPanel, rightPanel);
        return advancedTab;
    }
    
    private VBox createBatchProcessingTab() {
        VBox batchTab = new VBox(20);
        batchTab.setPadding(new Insets(20));
        
        Label titleLabel = new Label("📦 Batch Processing");
        titleLabel.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #2c3e50;"
        );
        
        // File selection for batch
        HBox fileSelectionBox = new HBox(15);
        fileSelectionBox.setAlignment(Pos.CENTER_LEFT);
        
        Button selectFilesButton = new Button("📁 Select Multiple Images");
        selectFilesButton.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #e67e22, #d35400);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20;" +
            "-fx-background-radius: 6;"
        );
        selectFilesButton.setOnAction(e -> selectBatchFiles());
        
        Label selectedFilesLabel = new Label("No files selected");
        selectedFilesLabel.setStyle("-fx-text-fill: #6c757d;");
        
        fileSelectionBox.getChildren().addAll(selectFilesButton, selectedFilesLabel);
        
        // Output directory selection
        HBox outputDirBox = new HBox(15);
        outputDirBox.setAlignment(Pos.CENTER_LEFT);
        
        Button selectOutputButton = new Button("📂 Select Output Directory");
        selectOutputButton.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #3498db, #2980b9);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20;" +
            "-fx-background-radius: 6;"
        );
        selectOutputButton.setOnAction(e -> selectOutputDirectory());
        
        Label outputDirLabel = new Label("No output directory selected");
        outputDirLabel.setStyle("-fx-text-fill: #6c757d;");
        
        outputDirBox.getChildren().addAll(selectOutputButton, outputDirLabel);
        
        // Format selection
        HBox formatBox = new HBox(15);
        formatBox.setAlignment(Pos.CENTER_LEFT);
        
        Label formatLabel = new Label("Output Format:");
        formatLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        ComboBox<String> formatComboBox = new ComboBox<>();
        formatComboBox.getItems().addAll("PNG", "JPG", "BMP", "GIF");
        formatComboBox.setValue("PNG");
        
        formatBox.getChildren().addAll(formatLabel, formatComboBox);
        
        // Batch process button
        batchProcessButton = new Button("🚀 Start Batch Processing");
        batchProcessButton.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #27ae60, #229954);" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 15 30;" +
            "-fx-background-radius: 8;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);"
        );
        batchProcessButton.setDisable(true);
        batchProcessButton.setOnAction(e -> startBatchProcessing(formatComboBox.getValue()));
        
        batchTab.getChildren().addAll(
            titleLabel, fileSelectionBox, outputDirBox, formatBox, batchProcessButton
        );
        
        return batchTab;
    }
    
    private HBox createCenterSection() {
        HBox centerSection = new HBox(20);
        centerSection.setPadding(new Insets(20, 0, 20, 0));
        centerSection.setAlignment(Pos.CENTER);
        
        // Preview section
        VBox previewSection = new VBox(10);
        previewSection.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        
        Label previewLabel = new Label("🔍 Original Preview");
        previewLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        previewImageView = new ImageView();
        previewImageView.setFitWidth(300);
        previewImageView.setFitHeight(300);
        previewImageView.setPreserveRatio(true);
        previewImageView.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 5;");
        
        Label previewPlaceholder = new Label("Select an image to preview");
        previewPlaceholder.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 14px;");
        
        StackPane previewContainer = new StackPane();
        previewContainer.setPrefSize(300, 300);
        previewContainer.setStyle("-fx-background-color: #ecf0f1; -fx-background-radius: 5; -fx-border-color: #bdc3c7; -fx-border-radius: 5; -fx-border-width: 2; -fx-border-style: dashed;");
        previewContainer.getChildren().addAll(previewImageView, previewPlaceholder);
        
        previewSection.getChildren().addAll(previewLabel, previewContainer);
        
        // Canvas section placeholder
        VBox canvasSection = new VBox(10);
        canvasSection.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 20; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        
        Label canvasLabel = new Label("🎨 Processed Output");
        canvasLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Label canvasPlaceholder = new Label("Processing canvas will appear here\n(Opens in new window)");
        canvasPlaceholder.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 14px; -fx-text-alignment: center;");
        
        StackPane canvasContainer = new StackPane();
        canvasContainer.setPrefSize(400, 300);
        canvasContainer.setStyle("-fx-background-color: #2c3e50; -fx-background-radius: 5; -fx-border-color: #34495e; -fx-border-radius: 5; -fx-border-width: 2;");
        canvasContainer.getChildren().add(canvasPlaceholder);
        
        canvasSection.getChildren().addAll(canvasLabel, canvasContainer);
        
        centerSection.getChildren().addAll(previewSection, canvasSection);
        
        return centerSection;
    }
    
    private HBox createStatusSection() {
        HBox statusSection = new HBox(20);
        statusSection.setPadding(new Insets(10));
        statusSection.setAlignment(Pos.CENTER_LEFT);
        statusSection.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        
        statusLabel = new Label("📋 Status: Ready to process images");
        statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(200);
        progressBar.setStyle("-fx-accent: #3498db;");
        progressBar.setVisible(false);
        
        statusSection.getChildren().addAll(statusLabel, progressBar);
        
        return statusSection;
    }
    
    private void selectImageFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Image File");
        
        // Set extension filters
        FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter(
            "Image Files", "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif", "*.tiff", "*.webp"
        );
        fileChooser.getExtensionFilters().add(imageFilter);
        
        // Set initial directory to user's pictures folder
        File userHome = new File(System.getProperty("user.home"));
        File picturesDir = new File(userHome, "Pictures");
        if (picturesDir.exists()) {
            fileChooser.setInitialDirectory(picturesDir);
        }
        
        File selectedFile = fileChooser.showOpenDialog(primaryStage);
        
        if (selectedFile != null) {
            loadImage(selectedFile);
        }
    }
    
    private void loadImage(File imageFile) {
        try {
            // Load for JavaFX preview
            Image fxImage = new Image(imageFile.toURI().toString());
            previewImageView.setImage(fxImage);
            
            // Load for processing
            ImageReadInf imageIO = new FileImageIO();
            currentImage = imageIO.readImage(imageFile.getAbsolutePath());
            
            if (currentImage != null) {
                processButton.setDisable(false);
                statusLabel.setText("📋 Status: Image loaded - " + imageFile.getName() + 
                    " (" + currentImage.getWidth() + "x" + currentImage.getHeight() + ")");
                statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
            } else {
                statusLabel.setText("❌ Error: Could not load image");
                statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            }
            
        } catch (Exception e) {
            statusLabel.setText("❌ Error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            e.printStackTrace();
        }
    }
    
    private void processCurrentImage() {
        if (currentImage == null) {
            showAlert("No Image", "Please select an image first.");
            return;
        }
        
        try {
            // Show progress
            progressBar.setVisible(true);
            progressBar.setProgress(-1); // Indeterminate
            statusLabel.setText("🔄 Processing image...");
            statusLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
            processButton.setDisable(true);
            
            // Process in background thread
            Thread processingThread = new Thread(() -> {
                try {
                    // Create new stage for enhanced canvas
                    Platform.runLater(() -> {
                        Stage canvasStage = new Stage();
                        InteractiveCanvas interactiveCanvas = InteractiveCanvas.getInstance();
                        interactiveCanvas.initialize(canvasStage);
                        
                        // Calculate total chunks for progress tracking
                        int chunkSize = (int) chunkSizeSlider.getValue();
                        int totalChunks = (currentImage.getWidth() / chunkSize) * (currentImage.getHeight() / chunkSize);
                        interactiveCanvas.setTotalChunks(totalChunks);
                    });
                    
                    // Small delay to let canvas initialize
                    Thread.sleep(500);
                    
                    // Get selected filter
                    ImageFilter filter = getSelectedFilter();
                    int chunkSize = (int) chunkSizeSlider.getValue();
                    
                    // Process image with enhanced canvas
                    InteractiveCanvas interactiveCanvas = InteractiveCanvas.getInstance();
                    processor.processImage(currentImage, chunkSize, filter, interactiveCanvas);
                    
                    // Update UI on completion
                    Platform.runLater(() -> {
                        progressBar.setVisible(false);
                        statusLabel.setText("✅ Processing complete! Check the enhanced canvas window.");
                        statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                        processButton.setDisable(false);
                    });
                    
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        progressBar.setVisible(false);
                        statusLabel.setText("❌ Processing failed: " + e.getMessage());
                        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        processButton.setDisable(false);
                    });
                    e.printStackTrace();
                }
            });
            
            processingThread.setDaemon(true);
            processingThread.start();
            
        } catch (Exception e) {
            statusLabel.setText("❌ Error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            progressBar.setVisible(false);
            processButton.setDisable(false);
        }
    }
    
    private ImageFilter getSelectedFilter() {
        String selectedFilter = filterComboBox.getValue();
        switch (selectedFilter) {
            case "Grayscale":
                return new GreyScaleFilter();
            case "Blur":
                return new BlurFilter(1.5f); // Default blur radius
            case "Sepia":
                return new SepiaFilter();
            case "Brightness":
                return new BrightnessFilter(20); // Default brightness increase
            case "Edge Detection":
                return new EdgeDetectionFilter();
            case "Original":
                return image -> image; // Pass-through filter
            default:
                return new GreyScaleFilter(); // Default
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    // Enhanced methods for new features
    private void processWithAdvancedFilter(ImageView previewView) {
        if (currentImage == null) {
            showAlert("No Image", "Please select an image first.");
            return;
        }
        
        try {
            ImageFilter filter = advancedFilterPanel.getCurrentFilter();
            
            // Update status
            statusLabel.setText("🔄 Applying advanced filter: " + advancedFilterPanel.getSelectedFilterName());
            statusLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
            
            // Process in background
            Thread processingThread = new Thread(() -> {
                try {
                    BufferedImage processedImage = filter.filter(currentImage);
                    
                    Platform.runLater(() -> {
                        // Update preview
                        javafx.embed.swing.SwingFXUtils.toFXImage(processedImage, null);
                        
                        // Create interactive canvas
                        Stage canvasStage = new Stage();
                        InteractiveCanvas interactiveCanvas = InteractiveCanvas.getInstance();
                        interactiveCanvas.initialize(canvasStage);
                        
                        // Add processed image to canvas
                        com.image.imageprocessing.image.ImageData imageData = 
                            new com.image.imageprocessing.image.ImageData(processedImage, 0, 0, 0, 0);
                        interactiveCanvas.addImageToQueue(imageData);
                        
                        statusLabel.setText("✅ Advanced filter applied successfully!");
                        statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    });
                    
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        statusLabel.setText("❌ Error applying filter: " + e.getMessage());
                        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    });
                }
            });
            
            processingThread.start();
            
        } catch (Exception e) {
            showAlert("Processing Error", "Failed to apply filter: " + e.getMessage());
        }
    }
    
    private java.util.List<File> selectedBatchFiles = new java.util.ArrayList<>();
    private File outputDirectory;
    
    private void selectBatchFiles() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Images for Batch Processing");
        
        FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter(
            "Image Files", "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif", "*.tiff"
        );
        fileChooser.getExtensionFilters().add(imageFilter);
        
        java.util.List<File> files = fileChooser.showOpenMultipleDialog(primaryStage);
        if (files != null && !files.isEmpty()) {
            selectedBatchFiles = files;
            statusLabel.setText("📁 Selected " + files.size() + " files for batch processing");
            updateBatchProcessButtonState();
        }
    }
    
    private void selectOutputDirectory() {
        javafx.stage.DirectoryChooser directoryChooser = new javafx.stage.DirectoryChooser();
        directoryChooser.setTitle("Select Output Directory");
        
        File directory = directoryChooser.showDialog(primaryStage);
        if (directory != null) {
            outputDirectory = directory;
            statusLabel.setText("📂 Output directory: " + directory.getAbsolutePath());
            updateBatchProcessButtonState();
        }
    }
    
    private void updateBatchProcessButtonState() {
        boolean canProcess = !selectedBatchFiles.isEmpty() && outputDirectory != null;
        batchProcessButton.setDisable(!canProcess);
    }
    
    private void startBatchProcessing(String outputFormat) {
        if (selectedBatchFiles.isEmpty() || outputDirectory == null) {
            showAlert("Batch Processing", "Please select files and output directory first.");
            return;
        }
        
        // Get current filter from advanced panel
        ImageFilter filter = advancedFilterPanel.getCurrentFilter();
        
        // Create batch processor
        BatchProcessor batchProcessor = new BatchProcessor();
        
        // Update UI
        batchProcessButton.setDisable(true);
        progressBar.setVisible(true);
        progressBar.setProgress(0);
        
        // Start batch processing
        batchProcessor.processBatch(
            selectedBatchFiles,
            filter,
            outputDirectory,
            outputFormat,
            progressBar,
            message -> Platform.runLater(() -> {
                statusLabel.setText(message);
                statusLabel.setStyle("-fx-text-fill: #2980b9; -fx-font-weight: bold;");
            })
        ).thenAccept(result -> {
            Platform.runLater(() -> {
                progressBar.setVisible(false);
                batchProcessButton.setDisable(false);
                
                if (result.isSuccessful()) {
                    showAlert("Batch Processing Complete", 
                        String.format("Successfully processed %d images!\nOutput saved to: %s",
                            result.getSuccessfulCount(), outputDirectory.getAbsolutePath()));
                } else {
                    showAlert("Batch Processing Completed with Errors",
                        String.format("Processed: %d\nSuccessful: %d\nFailed: %d\n\nCheck console for error details.",
                            result.getTotalProcessed(), result.getSuccessfulCount(), result.getFailedCount()));
                }
            });
        }).exceptionally(throwable -> {
            Platform.runLater(() -> {
                progressBar.setVisible(false);
                batchProcessButton.setDisable(false);
                showAlert("Batch Processing Error", "Batch processing failed: " + throwable.getMessage());
            });
            return null;
        });
    }
}
