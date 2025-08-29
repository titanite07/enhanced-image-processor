package com.image.imageprocessing;

import com.image.imageprocessing.ui.ModernImageProcessorUI;
import javafx.application.Application;
import javafx.stage.Stage;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        System.out.println("🚀 Starting Modern Image Processor Application...");
        System.out.println("📋 JavaFX Version: " + System.getProperty("javafx.version"));
        System.out.println("☕ Java Version: " + System.getProperty("java.version"));
        
        try {
            ModernImageProcessorUI modernUI = new ModernImageProcessorUI();
            modernUI.start(stage);
            System.out.println("✅ Application launched successfully!");
        } catch (Exception e) {
            System.err.println("❌ Error starting application: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}