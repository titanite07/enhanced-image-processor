package com.image.imageprocessing.filter;

import java.awt.*;
import java.awt.image.BufferedImage;

public class BrightnessFilter implements ImageFilter {
    private int adjustment;
    
    public BrightnessFilter(int adjustment) {
        this.adjustment = Math.max(-100, Math.min(adjustment, 100)); // Clamp between -100 and 100
    }
    
    @Override
    public BufferedImage filter(BufferedImage originalImage) {
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        
        BufferedImage brightenedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = originalImage.getRGB(x, y);
                
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                
                // Apply brightness adjustment
                r = Math.max(0, Math.min(255, r + adjustment));
                g = Math.max(0, Math.min(255, g + adjustment));
                b = Math.max(0, Math.min(255, b + adjustment));
                
                int newRgb = new Color(r, g, b).getRGB();
                brightenedImage.setRGB(x, y, newRgb);
            }
        }
        
        return brightenedImage;
    }
}
