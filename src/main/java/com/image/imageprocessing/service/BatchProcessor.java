package com.image.imageprocessing.service;

import com.image.imageprocessing.filter.ImageFilter;
import com.image.imageprocessing.io.FileImageIO;
import com.image.imageprocessing.io.ImageReadInf;
import javafx.application.Platform;
import javafx.scene.control.ProgressBar;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class BatchProcessor {
    private final ExecutorService executorService;
    private final ImageReadInf imageReader;
    
    public BatchProcessor() {
        this.executorService = Executors.newFixedThreadPool(
            Math.max(1, Runtime.getRuntime().availableProcessors() - 1)
        );
        this.imageReader = new FileImageIO();
    }
    
    public CompletableFuture<BatchResult> processBatch(
            List<File> imageFiles,
            ImageFilter filter,
            File outputDirectory,
            String outputFormat,
            ProgressBar progressBar,
            Consumer<String> statusCallback) {
        
        return CompletableFuture.supplyAsync(() -> {
            BatchResult result = new BatchResult();
            AtomicInteger processed = new AtomicInteger(0);
            AtomicInteger successful = new AtomicInteger(0);
            AtomicInteger failed = new AtomicInteger(0);
            
            int totalFiles = imageFiles.size();
            
            Platform.runLater(() -> {
                progressBar.setProgress(0);
                statusCallback.accept("Starting batch processing...");
            });
            
            try {
                // Ensure output directory exists
                if (!outputDirectory.exists()) {
                    outputDirectory.mkdirs();
                }
                
                // Process each image
                for (File imageFile : imageFiles) {
                    try {
                        Platform.runLater(() -> 
                            statusCallback.accept("Processing: " + imageFile.getName()));
                        
                        // Read image
                        BufferedImage originalImage = imageReader.readImage(imageFile.getAbsolutePath());
                        if (originalImage == null) {
                            throw new RuntimeException("Failed to read image: " + imageFile.getName());
                        }
                        
                        // Apply filter
                        BufferedImage processedImage = filter.filter(originalImage);
                        
                        // Generate output filename
                        String baseName = getBaseName(imageFile.getName());
                        String outputFileName = baseName + "_processed." + outputFormat.toLowerCase();
                        File outputFile = new File(outputDirectory, outputFileName);
                        
                        // Save processed image
                        boolean saved = saveImage(processedImage, outputFile, outputFormat);
                        if (!saved) {
                            throw new RuntimeException("Failed to save image: " + outputFileName);
                        }
                        
                        successful.incrementAndGet();
                        result.addSuccessfulFile(outputFile);
                        
                    } catch (Exception e) {
                        failed.incrementAndGet();
                        result.addFailedFile(imageFile, e.getMessage());
                        System.err.println("Error processing " + imageFile.getName() + ": " + e.getMessage());
                    }
                    
                    int currentProcessed = processed.incrementAndGet();
                    double progress = (double) currentProcessed / totalFiles;
                    
                    Platform.runLater(() -> {
                        progressBar.setProgress(progress);
                        statusCallback.accept(String.format(
                            "Processed %d/%d files (Success: %d, Failed: %d)",
                            currentProcessed, totalFiles, successful.get(), failed.get()
                        ));
                    });
                }
                
                result.setTotalProcessed(processed.get());
                result.setSuccessfulCount(successful.get());
                result.setFailedCount(failed.get());
                
                Platform.runLater(() -> {
                    progressBar.setProgress(1.0);
                    statusCallback.accept(String.format(
                        "Batch processing complete! Success: %d, Failed: %d",
                        successful.get(), failed.get()
                    ));
                });
                
            } catch (Exception e) {
                Platform.runLater(() -> 
                    statusCallback.accept("Batch processing failed: " + e.getMessage()));
                throw new RuntimeException("Batch processing failed", e);
            }
            
            return result;
        }, executorService);
    }
    
    private String getBaseName(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(0, lastDotIndex) : fileName;
    }
    
    private boolean saveImage(BufferedImage image, File outputFile, String format) {
        try {
            javax.imageio.ImageIO.write(image, format, outputFile);
            return true;
        } catch (Exception e) {
            System.err.println("Error saving image: " + e.getMessage());
            return false;
        }
    }
    
    public void shutdown() {
        executorService.shutdown();
    }
    
    public static class BatchResult {
        private int totalProcessed = 0;
        private int successfulCount = 0;
        private int failedCount = 0;
        private final java.util.List<File> successfulFiles = new java.util.ArrayList<>();
        private final java.util.List<String> errorMessages = new java.util.ArrayList<>();
        
        public void addSuccessfulFile(File file) {
            successfulFiles.add(file);
        }
        
        public void addFailedFile(File file, String error) {
            errorMessages.add(file.getName() + ": " + error);
        }
        
        // Getters and setters
        public int getTotalProcessed() { return totalProcessed; }
        public void setTotalProcessed(int totalProcessed) { this.totalProcessed = totalProcessed; }
        
        public int getSuccessfulCount() { return successfulCount; }
        public void setSuccessfulCount(int successfulCount) { this.successfulCount = successfulCount; }
        
        public int getFailedCount() { return failedCount; }
        public void setFailedCount(int failedCount) { this.failedCount = failedCount; }
        
        public List<File> getSuccessfulFiles() { return successfulFiles; }
        public List<String> getErrorMessages() { return errorMessages; }
        
        public boolean isSuccessful() { return failedCount == 0; }
        public double getSuccessRate() { 
            return totalProcessed > 0 ? (double) successfulCount / totalProcessed : 0.0; 
        }
    }
}
