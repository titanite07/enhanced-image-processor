package com.image.imageprocessing.filter;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

public class EdgeDetectionFilter implements ImageFilter {
    
    @Override
    public BufferedImage filter(BufferedImage originalImage) {
        // Sobel edge detection kernel
        float[] sobelX = {
            -1, 0, 1,
            -2, 0, 2,
            -1, 0, 1
        };
        
        float[] sobelY = {
            -1, -2, -1,
             0,  0,  0,
             1,  2,  1
        };
        
        Kernel kernelX = new Kernel(3, 3, sobelX);
        Kernel kernelY = new Kernel(3, 3, sobelY);
        
        ConvolveOp convolutionX = new ConvolveOp(kernelX, ConvolveOp.EDGE_NO_OP, null);
        ConvolveOp convolutionY = new ConvolveOp(kernelY, ConvolveOp.EDGE_NO_OP, null);
        
        BufferedImage tempX = new BufferedImage(
            originalImage.getWidth(), 
            originalImage.getHeight(), 
            BufferedImage.TYPE_INT_RGB
        );
        
        BufferedImage tempY = new BufferedImage(
            originalImage.getWidth(), 
            originalImage.getHeight(), 
            BufferedImage.TYPE_INT_RGB
        );
        
        convolutionX.filter(originalImage, tempX);
        convolutionY.filter(originalImage, tempY);
        
        // Combine X and Y gradients
        BufferedImage result = new BufferedImage(
            originalImage.getWidth(), 
            originalImage.getHeight(), 
            BufferedImage.TYPE_INT_RGB
        );
        
        for (int y = 0; y < originalImage.getHeight(); y++) {
            for (int x = 0; x < originalImage.getWidth(); x++) {
                int rgbX = tempX.getRGB(x, y);
                int rgbY = tempY.getRGB(x, y);
                
                int rX = (rgbX >> 16) & 0xFF;
                int gX = (rgbX >> 8) & 0xFF;
                int bX = rgbX & 0xFF;
                
                int rY = (rgbY >> 16) & 0xFF;
                int gY = (rgbY >> 8) & 0xFF;
                int bY = rgbY & 0xFF;
                
                // Calculate magnitude
                int r = (int) Math.sqrt(rX * rX + rY * rY);
                int g = (int) Math.sqrt(gX * gX + gY * gY);
                int b = (int) Math.sqrt(bX * bX + bY * bY);
                
                r = Math.min(255, r);
                g = Math.min(255, g);
                b = Math.min(255, b);
                
                int newRgb = new Color(r, g, b).getRGB();
                result.setRGB(x, y, newRgb);
            }
        }
        
        return result;
    }
}
