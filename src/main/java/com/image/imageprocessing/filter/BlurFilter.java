package com.image.imageprocessing.filter;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

public class BlurFilter implements ImageFilter {
    private float radius;
    
    public BlurFilter(float radius) {
        this.radius = Math.max(0.1f, Math.min(radius, 10.0f)); // Clamp between 0.1 and 10
    }
    
    @Override
    public BufferedImage filter(BufferedImage originalImage) {
        int size = (int) (radius * 2) + 1;
        float weight = 1.0f / (size * size);
        float[] elements = new float[size * size];
        
        for (int i = 0; i < elements.length; i++) {
            elements[i] = weight;
        }
        
        Kernel kernel = new Kernel(size, size, elements);
        ConvolveOp convolution = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
        
        BufferedImage result = new BufferedImage(
            originalImage.getWidth(), 
            originalImage.getHeight(), 
            BufferedImage.TYPE_INT_RGB
        );
        
        convolution.filter(originalImage, result);
        return result;
    }
}
