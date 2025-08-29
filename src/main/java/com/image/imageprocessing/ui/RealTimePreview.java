package com.image.imageprocessing.ui;

import com.image.imageprocessing.filter.ImageFilter;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.awt.image.BufferedImage;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public class RealTimePreview {
    private Timeline previewTimeline;
    private final AtomicBoolean isProcessing = new AtomicBoolean(false);
    private BufferedImage currentImage;
    private ImageFilter currentFilter;
    
    public void enableRealTimePreview(ImageView previewView, BufferedImage image, ImageFilter filter) {
        this.currentImage = image;
        this.currentFilter = filter;
        
        if (previewTimeline != null) {
            previewTimeline.stop();
        }
        
        // Create a scaled-down version for real-time preview
        BufferedImage previewImage = createPreviewImage(image, 300, 200);
        
        previewTimeline = new Timeline(new KeyFrame(Duration.millis(200), e -> {
            if (!isProcessing.get() && currentFilter != null) {
                updatePreview(previewView, previewImage);
            }
        }));
        
        previewTimeline.setCycleCount(1);
        previewTimeline.play();
    }
    
    public void updateFilter(ImageFilter newFilter) {
        this.currentFilter = newFilter;
        if (previewTimeline != null) {
            previewTimeline.stop();
            previewTimeline.play();
        }
    }
    
    private void updatePreview(ImageView previewView, BufferedImage previewImage) {
        if (isProcessing.compareAndSet(false, true)) {
            CompletableFuture.supplyAsync(() -> {
                try {
                    return currentFilter.filter(previewImage);
                } catch (Exception e) {
                    System.err.println("Preview filter error: " + e.getMessage());
                    return previewImage;
                }
            }).thenAccept(filteredImage -> {
                javafx.application.Platform.runLater(() -> {
                    previewView.setImage(SwingFXUtils.toFXImage(filteredImage, null));
                    isProcessing.set(false);
                });
            });
        }
    }
    
    private BufferedImage createPreviewImage(BufferedImage original, int maxWidth, int maxHeight) {
        int originalWidth = original.getWidth();
        int originalHeight = original.getHeight();
        
        // Calculate scale to fit within preview dimensions
        double scale = Math.min((double) maxWidth / originalWidth, (double) maxHeight / originalHeight);
        
        int newWidth = (int) (originalWidth * scale);
        int newHeight = (int) (originalHeight * scale);
        
        BufferedImage preview = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2d = preview.createGraphics();
        g2d.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, 
                            java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(original, 0, 0, newWidth, newHeight, null);
        g2d.dispose();
        
        return preview;
    }
    
    public void stop() {
        if (previewTimeline != null) {
            previewTimeline.stop();
        }
    }
}
