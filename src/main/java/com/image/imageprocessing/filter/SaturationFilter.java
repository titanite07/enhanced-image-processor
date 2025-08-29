package com.image.imageprocessing.filter;

import java.awt.image.BufferedImage;

public class SaturationFilter implements ImageFilter {
    private float saturation;
    
    public SaturationFilter(float saturation) {
        this.saturation = Math.max(0.0f, Math.min(saturation, 3.0f)); // Clamp between 0 and 3
    }
    
    @Override
    public BufferedImage filter(BufferedImage originalImage) {
        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        
        BufferedImage saturatedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = originalImage.getRGB(x, y);
                
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                
                // Convert to HSV
                float[] hsv = rgbToHsv(r, g, b);
                
                // Adjust saturation
                hsv[1] = Math.max(0.0f, Math.min(1.0f, hsv[1] * saturation));
                
                // Convert back to RGB
                int[] newRgb = hsvToRgb(hsv[0], hsv[1], hsv[2]);
                
                int newRgbValue = (newRgb[0] << 16) | (newRgb[1] << 8) | newRgb[2];
                saturatedImage.setRGB(x, y, newRgbValue);
            }
        }
        
        return saturatedImage;
    }
    
    private float[] rgbToHsv(int r, int g, int b) {
        float rf = r / 255.0f;
        float gf = g / 255.0f;
        float bf = b / 255.0f;
        
        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float delta = max - min;
        
        float h = 0, s = 0, v = max;
        
        if (delta != 0) {
            s = delta / max;
            
            if (max == rf) {
                h = ((gf - bf) / delta) % 6;
            } else if (max == gf) {
                h = (bf - rf) / delta + 2;
            } else {
                h = (rf - gf) / delta + 4;
            }
            h *= 60;
            if (h < 0) h += 360;
        }
        
        return new float[]{h, s, v};
    }
    
    private int[] hsvToRgb(float h, float s, float v) {
        float c = v * s;
        float x = c * (1 - Math.abs((h / 60) % 2 - 1));
        float m = v - c;
        
        float rf = 0, gf = 0, bf = 0;
        
        if (h >= 0 && h < 60) {
            rf = c; gf = x; bf = 0;
        } else if (h >= 60 && h < 120) {
            rf = x; gf = c; bf = 0;
        } else if (h >= 120 && h < 180) {
            rf = 0; gf = c; bf = x;
        } else if (h >= 180 && h < 240) {
            rf = 0; gf = x; bf = c;
        } else if (h >= 240 && h < 300) {
            rf = x; gf = 0; bf = c;
        } else if (h >= 300 && h < 360) {
            rf = c; gf = 0; bf = x;
        }
        
        int r = Math.round((rf + m) * 255);
        int g = Math.round((gf + m) * 255);
        int b = Math.round((bf + m) * 255);
        
        return new int[]{
            Math.max(0, Math.min(255, r)),
            Math.max(0, Math.min(255, g)),
            Math.max(0, Math.min(255, b))
        };
    }
}
