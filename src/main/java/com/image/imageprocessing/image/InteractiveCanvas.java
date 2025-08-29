package com.image.imageprocessing.image;

import com.image.imageprocessing.io.ImageSaveService;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;

public class InteractiveCanvas implements ImageCanvas {
    
    private static InteractiveCanvas instance;
    private Queue<ImageData> queue = new LinkedBlockingQueue<>();
    private GraphicsContext gc;
    private Canvas canvas;
    private Stage canvasStage;
    private boolean isDrawing = false;
    private double zoomLevel = 1.0;
    private ScrollPane scrollPane;
    private Label statusLabel;
    private ProgressBar progressBar;
    private Button saveButton;
    private Button resetButton;
    private Button zoomInButton;
    private Button zoomOutButton;
    private int totalChunks = 0;
    private int processedChunks = 0;
    
    public static InteractiveCanvas getInstance() {
        if (instance == null) {
            instance = new InteractiveCanvas();
        }
        return instance;
    }
    
    public void addImageToQueue(ImageData image) {
        queue.offer(image);
        updateProgress();
    }
    
    public void setTotalChunks(int total) {
        this.totalChunks = total;
        this.processedChunks = 0;
        Platform.runLater(() -> {
            progressBar.setProgress(0);
            statusLabel.setText("📊 Processing: 0/" + totalChunks + " chunks");
        });
    }
    
    private void updateProgress() {
        processedChunks++;
        Platform.runLater(() -> {
            double progress = (double) processedChunks / totalChunks;
            progressBar.setProgress(progress);
            statusLabel.setText(String.format("📊 Processing: %d/%d chunks (%.1f%%)", 
                processedChunks, totalChunks, progress * 100));
            
            if (processedChunks >= totalChunks) {
                statusLabel.setText("✅ Processing Complete! " + totalChunks + " chunks rendered");
                saveButton.setDisable(false);
            }
        });
    }
    
    public void initialize(Stage primaryStage) {
        this.canvasStage = primaryStage;
        
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #2c3e50;");
        
        // Create control panel
        HBox controlPanel = createControlPanel();
        root.setTop(controlPanel);
        
        // Create canvas with scroll pane
        canvas = new Canvas(1920, 1080);
        this.gc = canvas.getGraphicsContext2D();
        this.gc.setFill(javafx.scene.paint.Color.BLACK);
        this.gc.fillRect(0, 0, 1920, 1080);
        
        scrollPane = new ScrollPane(canvas);
        scrollPane.setFitToWidth(false);
        scrollPane.setFitToHeight(false);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        
        // Add zoom functionality
        canvas.setOnScroll(event -> {
            double deltaY = event.getDeltaY();
            if (event.isControlDown()) {
                if (deltaY > 0) {
                    zoomIn();
                } else {
                    zoomOut();
                }
                event.consume();
            }
        });
        
        StackPane canvasContainer = new StackPane(scrollPane);
        root.setCenter(canvasContainer);
        
        // Status bar
        HBox statusBar = createStatusBar();
        root.setBottom(statusBar);
        
        // Start animation timer
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!isDrawing && !queue.isEmpty()) {
                    isDrawing = true;
                    drawNextImage();
                }
            }
        }.start();
        
        Scene scene = new Scene(root, 1200, 800);
        canvasStage.setScene(scene);
        canvasStage.setTitle("🎨 Interactive Processing Canvas - Enhanced View");
        canvasStage.show();
    }
    
    private HBox createControlPanel() {
        HBox controlPanel = new HBox(15);
        controlPanel.setPadding(new Insets(10));
        controlPanel.setAlignment(Pos.CENTER_LEFT);
        controlPanel.setStyle("-fx-background-color: #34495e; -fx-border-color: #2c3e50; -fx-border-width: 0 0 2 0;");
        
        // Title
        Label titleLabel = new Label("🖼️ Processing Canvas");
        titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Zoom controls
        zoomInButton = new Button("🔍+");
        zoomInButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;");
        zoomInButton.setOnAction(e -> zoomIn());
        
        zoomOutButton = new Button("🔍-");
        zoomOutButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 12px;");
        zoomOutButton.setOnAction(e -> zoomOut());
        
        Label zoomLabel = new Label("Zoom: 100%");
        zoomLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
        zoomLabel.setId("zoomLabel");
        
        // Reset button
        resetButton = new Button("🔄 Reset View");
        resetButton.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 12px;");
        resetButton.setOnAction(e -> resetView());
        
        // Save button
        saveButton = new Button("💾 Save Image");
        saveButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");
        saveButton.setDisable(true);
        saveButton.setOnAction(e -> saveCanvas());
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
        
        controlPanel.getChildren().addAll(
            titleLabel, new Separator(), 
            zoomInButton, zoomOutButton, zoomLabel, new Separator(),
            resetButton, new Separator(),
            spacer, saveButton
        );
        
        return controlPanel;
    }
    
    private HBox createStatusBar() {
        HBox statusBar = new HBox(15);
        statusBar.setPadding(new Insets(8));
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.setStyle("-fx-background-color: #34495e; -fx-border-color: #2c3e50; -fx-border-width: 2 0 0 0;");
        
        statusLabel = new Label("⏳ Waiting for processing to start...");
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
        
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(200);
        progressBar.setStyle("-fx-accent: #3498db;");
        
        statusBar.getChildren().addAll(statusLabel, progressBar);
        
        return statusBar;
    }
    
    private void zoomIn() {
        zoomLevel = Math.min(zoomLevel * 1.2, 5.0);
        updateZoom();
    }
    
    private void zoomOut() {
        zoomLevel = Math.max(zoomLevel / 1.2, 0.1);
        updateZoom();
    }
    
    private void updateZoom() {
        canvas.setScaleX(zoomLevel);
        canvas.setScaleY(zoomLevel);
        
        // Update zoom label
        Label zoomLabel = (Label) canvasStage.getScene().lookup("#zoomLabel");
        if (zoomLabel != null) {
            zoomLabel.setText(String.format("Zoom: %.0f%%", zoomLevel * 100));
        }
    }
    
    private void resetView() {
        zoomLevel = 1.0;
        updateZoom();
        scrollPane.setHvalue(0.5);
        scrollPane.setVvalue(0.5);
    }
    
    private void saveCanvas() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Processed Image");
        
        // Set extension filters
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("PNG Files", "*.png"),
            new FileChooser.ExtensionFilter("JPEG Files", "*.jpg", "*.jpeg"),
            new FileChooser.ExtensionFilter("BMP Files", "*.bmp"),
            new FileChooser.ExtensionFilter("All Image Files", "*.png", "*.jpg", "*.jpeg", "*.bmp")
        );
        
        // Set default file name
        fileChooser.setInitialFileName("processed_image.png");
        
        // Set initial directory
        File userHome = new File(System.getProperty("user.home"));
        File picturesDir = new File(userHome, "Pictures");
        if (picturesDir.exists()) {
            fileChooser.setInitialDirectory(picturesDir);
        }
        
        File file = fileChooser.showSaveDialog(canvasStage);
        
        if (file != null) {
            try {
                // Capture canvas content
                WritableImage writableImage = new WritableImage((int)canvas.getWidth(), (int)canvas.getHeight());
                canvas.snapshot(null, writableImage);
                
                // Convert to BufferedImage
                BufferedImage bufferedImage = SwingFXUtils.fromFXImage(writableImage, null);
                
                // Get file extension
                String extension = ImageSaveService.getFileExtension(file);
                file = ImageSaveService.ensureFileExtension(file, extension);
                
                // Save the image
                boolean success = ImageSaveService.saveImage(bufferedImage, file, extension);
                
                if (success) {
                    statusLabel.setText("✅ Image saved successfully: " + file.getName());
                    showAlert("Save Successful", "Image saved to: " + file.getAbsolutePath());
                } else {
                    statusLabel.setText("❌ Failed to save image");
                    showAlert("Save Failed", "Could not save the image. Please try again.");
                }
                
            } catch (Exception e) {
                statusLabel.setText("❌ Error saving image: " + e.getMessage());
                showAlert("Save Error", "An error occurred while saving: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private void drawNextImage() {
        ImageData imageData = queue.poll();
        if (imageData != null) {
            Platform.runLater(() -> {
                this.gc.drawImage(SwingFXUtils.toFXImage(imageData.getImage(), null),
                        imageData.getI(), imageData.getJ(), imageData.getX(), imageData.getY());
                
                isDrawing = false;
            });
        } else {
            isDrawing = false;
        }
    }
    
    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}
