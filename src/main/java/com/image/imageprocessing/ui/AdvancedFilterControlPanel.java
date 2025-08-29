package com.image.imageprocessing.ui;

import com.image.imageprocessing.filter.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class AdvancedFilterControlPanel extends VBox {
    private ComboBox<String> filterComboBox;
    private VBox parameterSection;
    private Consumer<ImageFilter> filterChangeCallback;
    
    // Parameter controls
    private Slider blurRadiusSlider;
    private Slider brightnessSlider;
    private Slider contrastSlider;
    private Slider saturationSlider;
    private CheckBox realTimePreview;
    
    public AdvancedFilterControlPanel() {
        setupControls();
        setSpacing(15);
        setPadding(new Insets(20));
        setStyle(
            "-fx-background-color: linear-gradient(to right, #ffffff, #f8f9fa);" +
            "-fx-background-radius: 15;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 3);" +
            "-fx-border-color: #e9ecef;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 15;"
        );
    }
    
    private void setupControls() {
        // Enhanced title
        Label titleLabel = new Label("🎨 Advanced Filter Controls");
        titleLabel.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #2c3e50;"
        );
        
        // Filter selection
        HBox filterSelectionBox = new HBox(10);
        filterSelectionBox.setAlignment(Pos.CENTER_LEFT);
        
        Label filterLabel = new Label("Filter Type:");
        filterLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        filterComboBox = new ComboBox<>();
        filterComboBox.getItems().addAll(
            "Original", "Grayscale", "Sepia", "Vintage", 
            "Blur", "Brightness", "Contrast", "Saturation", "Edge Detection"
        );
        filterComboBox.setValue("Original");
        filterComboBox.setStyle("-fx-pref-width: 200;");
        filterComboBox.setOnAction(e -> updateParameterSection());
        
        filterSelectionBox.getChildren().addAll(filterLabel, filterComboBox);
        
        // Real-time preview toggle
        realTimePreview = new CheckBox("Real-time Preview");
        realTimePreview.setSelected(true);
        realTimePreview.setStyle("-fx-text-fill: #2c3e50; -fx-font-weight: bold;");
        
        // Parameter section (dynamically updated)
        parameterSection = new VBox(10);
        parameterSection.setStyle(
            "-fx-background-color: #f8f9fa;" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 15;"
        );
        
        setupParameterControls();
        updateParameterSection();
        
        getChildren().addAll(titleLabel, filterSelectionBox, realTimePreview, parameterSection);
    }
    
    private void setupParameterControls() {
        // Blur radius slider
        blurRadiusSlider = createSlider("Blur Radius:", 0.1, 10.0, 1.5, "px");
        
        // Brightness slider
        brightnessSlider = createSlider("Brightness:", -100, 100, 0, "");
        
        // Contrast slider
        contrastSlider = createSlider("Contrast:", -100, 100, 0, "");
        
        // Saturation slider
        saturationSlider = createSlider("Saturation:", 0.0, 3.0, 1.0, "x");
    }
    
    private Slider createSlider(String labelText, double min, double max, double defaultValue, String unit) {
        Slider slider = new Slider(min, max, defaultValue);
        slider.setShowTickLabels(true);
        slider.setShowTickMarks(true);
        slider.setMajorTickUnit((max - min) / 4);
        slider.setPrefWidth(250);
        
        // Add change listener for real-time updates
        slider.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (realTimePreview.isSelected() && filterChangeCallback != null) {
                filterChangeCallback.accept(getCurrentFilter());
            }
        });
        
        return slider;
    }
    
    private void updateParameterSection() {
        parameterSection.getChildren().clear();
        
        String selectedFilter = filterComboBox.getValue();
        
        Label paramLabel = new Label("🔧 Filter Parameters:");
        paramLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-font-size: 14px;");
        parameterSection.getChildren().add(paramLabel);
        
        switch (selectedFilter) {
            case "Blur":
                parameterSection.getChildren().add(createParameterRow("Blur Radius:", blurRadiusSlider, "px"));
                break;
            case "Brightness":
                parameterSection.getChildren().add(createParameterRow("Brightness:", brightnessSlider, ""));
                break;
            case "Contrast":
                parameterSection.getChildren().add(createParameterRow("Contrast:", contrastSlider, ""));
                break;
            case "Saturation":
                parameterSection.getChildren().add(createParameterRow("Saturation:", saturationSlider, "x"));
                break;
            default:
                Label noParamsLabel = new Label("No adjustable parameters for this filter");
                noParamsLabel.setStyle("-fx-text-fill: #6c757d; -fx-font-style: italic;");
                parameterSection.getChildren().add(noParamsLabel);
                break;
        }
        
        // Trigger filter update
        if (filterChangeCallback != null) {
            filterChangeCallback.accept(getCurrentFilter());
        }
    }
    
    private VBox createParameterRow(String labelText, Slider slider, String unit) {
        VBox row = new VBox(5);
        
        HBox labelRow = new HBox(10);
        labelRow.setAlignment(Pos.CENTER_LEFT);
        
        Label label = new Label(labelText);
        label.setStyle("-fx-text-fill: #2c3e50; -fx-font-weight: bold;");
        
        Label valueLabel = new Label(String.format("%.1f%s", slider.getValue(), unit));
        valueLabel.setStyle("-fx-text-fill: #6c757d;");
        
        slider.valueProperty().addListener((obs, oldVal, newVal) -> 
            valueLabel.setText(String.format("%.1f%s", newVal.doubleValue(), unit)));
        
        labelRow.getChildren().addAll(label, valueLabel);
        row.getChildren().addAll(labelRow, slider);
        
        return row;
    }
    
    public ImageFilter getCurrentFilter() {
        String selectedFilter = filterComboBox.getValue();
        
        switch (selectedFilter) {
            case "Grayscale":
                return new GreyScaleFilter();
            case "Sepia":
                return new SepiaFilter();
            case "Vintage":
                return new VintageFilter();
            case "Blur":
                return new BlurFilter((float) blurRadiusSlider.getValue());
            case "Brightness":
                return new BrightnessFilter((int) brightnessSlider.getValue());
            case "Contrast":
                return new ContrastFilter((float) contrastSlider.getValue());
            case "Saturation":
                return new SaturationFilter((float) saturationSlider.getValue());
            case "Edge Detection":
                return new EdgeDetectionFilter();
            case "Original":
            default:
                return image -> image; // Pass-through filter
        }
    }
    
    public void setFilterChangeCallback(Consumer<ImageFilter> callback) {
        this.filterChangeCallback = callback;
    }
    
    public boolean isRealTimePreviewEnabled() {
        return realTimePreview.isSelected();
    }
    
    public String getSelectedFilterName() {
        return filterComboBox.getValue();
    }
}
