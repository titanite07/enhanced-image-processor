package com.image.imageprocessing.filter;

import java.awt.*;
import java.awt.image.BufferedImage;

public class ContrastFilter implements ImageFilter {
    private float contrast;
    
    public ContrastFilter(float contrast) {
        this.contrast = Math.max(-100.0f, Math.min(contrast, 100.0f)); // Clamp between -100 and 100
    }
    
    @Override
    public BufferedImage filter(BufferedImage originalImage) {
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        
        BufferedImage contrastImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        
        // Calculate contrast factor
        float factor = (259.0f * (contrast + 255.0f)) / (255.0f * (259.0f - contrast));
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = originalImage.getRGB(x, y);
                
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                
                // Apply contrast adjustment
                r = Math.max(0, Math.min(255, Math.round(factor * (r - 128) + 128)));
                g = Math.max(0, Math.min(255, Math.round(factor * (g - 128) + 128)));
                b = Math.max(0, Math.min(255, Math.round(factor * (b - 128) + 128)));
                
                int newRgb = (r << 16) | (g << 8) | b;
                contrastImage.setRGB(x, y, newRgb);
            }
        }
        
        return contrastImage;
    }
}
