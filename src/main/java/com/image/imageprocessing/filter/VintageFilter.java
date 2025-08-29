package com.image.imageprocessing.filter;

import java.awt.image.BufferedImage;

public class VintageFilter implements ImageFilter {
    
    @Override
    public BufferedImage filter(BufferedImage originalImage) {
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        
        BufferedImage vintageImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = originalImage.getRGB(x, y);
                
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                
                // Apply vintage effect (warm tones, reduced contrast)
                int newR = Math.min(255, (int)(r * 0.9 + g * 0.1 + 40));
                int newG = Math.min(255, (int)(r * 0.2 + g * 0.8 + 20));
                int newB = Math.min(255, (int)(r * 0.1 + g * 0.1 + b * 0.6 + 10));
                
                // Add a subtle vignette effect by darkening edges
                float centerX = width / 2.0f;
                float centerY = height / 2.0f;
                float maxDistance = (float) Math.sqrt(centerX * centerX + centerY * centerY);
                float distance = (float) Math.sqrt((x - centerX) * (x - centerX) + (y - centerY) * (y - centerY));
                float vignette = 1.0f - (distance / maxDistance) * 0.3f;
                
                newR = Math.max(0, Math.min(255, (int)(newR * vignette)));
                newG = Math.max(0, Math.min(255, (int)(newG * vignette)));
                newB = Math.max(0, Math.min(255, (int)(newB * vignette)));
                
                int newRgb = (newR << 16) | (newG << 8) | newB;
                vintageImage.setRGB(x, y, newRgb);
            }
        }
        
        return vintageImage;
    }
}
