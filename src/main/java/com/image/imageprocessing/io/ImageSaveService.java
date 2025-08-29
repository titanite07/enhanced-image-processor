package com.image.imageprocessing.io;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageSaveService {
    
    public static boolean saveImage(BufferedImage image, File file, String format) {
        try {
            // Ensure the format is supported
            String[] supportedFormats = {"jpg", "jpeg", "png", "bmp", "gif"};
            boolean formatSupported = false;
            
            for (String supportedFormat : supportedFormats) {
                if (supportedFormat.equalsIgnoreCase(format)) {
                    formatSupported = true;
                    break;
                }
            }
            
            if (!formatSupported) {
                format = "png"; // Default to PNG if format not supported
            }
            
            // For JPEG, convert to RGB if needed (JPEG doesn't support transparency)
            if ("jpg".equalsIgnoreCase(format) || "jpeg".equalsIgnoreCase(format)) {
                if (image.getType() != BufferedImage.TYPE_INT_RGB) {
                    BufferedImage rgbImage = new BufferedImage(
                        image.getWidth(), 
                        image.getHeight(), 
                        BufferedImage.TYPE_INT_RGB
                    );
                    rgbImage.getGraphics().drawImage(image, 0, 0, null);
                    image = rgbImage;
                }
            }
            
            return ImageIO.write(image, format, file);
            
        } catch (IOException e) {
            System.err.println("Error saving image: " + e.getMessage());
            return false;
        }
    }
    
    public static String getFileExtension(File file) {
        String name = file.getName();
        int lastDot = name.lastIndexOf('.');
        if (lastDot != -1 && lastDot < name.length() - 1) {
            return name.substring(lastDot + 1).toLowerCase();
        }
        return "png"; // Default
    }
    
    public static File ensureFileExtension(File file, String extension) {
        String fileName = file.getName();
        if (!fileName.toLowerCase().endsWith("." + extension.toLowerCase())) {
            return new File(file.getParent(), fileName + "." + extension);
        }
        return file;
    }
}
