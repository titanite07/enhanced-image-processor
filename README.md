# 🎨 Enhanced Image Processing Application

A professional-grade image processing application built with JavaFX, featuring advanced filters, real-time preview, and batch processing capabilities.

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![JavaFX](https://img.shields.io/badge/JavaFX-17.0.6-blue?style=for-the-badge&logo=java)
![Maven](https://img.shields.io/badge/Maven-3.9+-green?style=for-the-badge&logo=apache-maven)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

## ✨ Features

### 🎛️ **9 Professional Filters**
- **Basic Filters**: Blur, Brightness, Edge Detection, Sepia, Grayscale
- **Advanced Filters**: Contrast, Saturation, Vintage Effects
- **Mathematical Precision**: HSV color space manipulation, contrast algorithms

### 🖥️ **Modern Tabbed Interface**
- **Quick Processing**: Streamlined workflow for basic operations
- **Advanced Filters**: Professional parameter controls with real-time preview
- **Batch Processing**: Multi-file processing with progress tracking

### ⚡ **Real-Time Preview System**
- **Live Updates**: See filter effects immediately as you adjust parameters
- **Non-blocking Processing**: Background computation using CompletableFuture
- **Optimized Performance**: Scaled preview images for smooth interaction

### 🎛️ **Professional Filter Controls**
- **Parameter Sliders**: Precise control over filter intensity
- **Dynamic UI**: Controls adapt based on selected filter type
- **Real-time Feedback**: Instant visual feedback while adjusting parameters

### 📦 **Batch Processing Service**
- **Multi-file Processing**: Process multiple images simultaneously
- **Progress Tracking**: Real-time progress updates with detailed reporting
- **Error Handling**: Comprehensive error reporting and recovery
- **Multi-threading**: Background processing doesn't block the UI

## 🚀 Getting Started

### Prerequisites
- Java 21 or higher
- Maven 3.9+
- JavaFX 17.0.6 (included in dependencies)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/titanite07/enhanced-image-processor.git
   cd enhanced-image-processor
   ```

2. **Build the application**
   ```bash
   mvn clean compile
   ```

3. **Run the application**
   ```bash
   mvn javafx:run
   ```

## 🎯 Usage

### Quick Processing Tab
1. Click "Select Image" to load an image
2. Choose from 9 available filters
3. Apply the filter instantly
4. Save or continue processing

### Advanced Filters Tab
1. Load an image
2. Select an advanced filter (Contrast/Saturation/Vintage)
3. Use parameter sliders to fine-tune the effect
4. Watch the real-time preview update
5. Apply when satisfied with the result

### Batch Processing Tab
1. Click "Select Files" to choose multiple images
2. Select output directory
3. Choose filter and parameters
4. Start batch processing
5. Monitor progress and results

## 🏗️ Architecture

### Core Components

- **Filter System**: Modular filter architecture with `ImageFilter` interface
- **Real-time Preview**: `RealTimePreview.java` with Timeline-based updates
- **Advanced Controls**: `AdvancedFilterControlPanel.java` with dynamic parameter sliders
- **Batch Processing**: `BatchProcessor.java` with multi-threaded execution
- **Modern UI**: `ModernImageProcessorUI.java` with tabbed interface

### Filter Implementations

| Filter | Description | Parameters |
|--------|-------------|------------|
| **ContrastFilter** | Mathematical contrast adjustment | Factor (0.0 - 3.0) |
| **SaturationFilter** | HSV-based color saturation | Saturation (0.0 - 2.0) |
| **VintageFilter** | Artistic vintage effect with vignette | Intensity (0.0 - 1.0) |
| **BlurFilter** | Gaussian blur effect | Radius |
| **BrightnessFilter** | Linear brightness adjustment | Brightness |
| **EdgeDetectionFilter** | Sobel edge detection | Threshold |
| **SepiaFilter** | Classic sepia tone effect | - |
| **GreyScaleFilter** | Luminance-based grayscale | - |

## 🔧 Technical Features

### Multi-threading
- **Background Processing**: Non-blocking filter application
- **Batch Processing**: Parallel execution for multiple files
- **UI Responsiveness**: Platform.runLater for thread-safe UI updates

### Performance Optimization
- **Scaled Previews**: Efficient preview generation
- **Memory Management**: Proper BufferedImage handling
- **Async Processing**: CompletableFuture for long-running operations

### Error Handling
- **Comprehensive Validation**: Input validation and error recovery
- **User Feedback**: Clear error messages and status updates
- **Robust Processing**: Exception handling throughout the pipeline

## 📁 Project Structure

```
src/main/java/com/image/imageprocessing/
├── filter/                 # Filter implementations
│   ├── ImageFilter.java   # Base filter interface
│   ├── ContrastFilter.java
│   ├── SaturationFilter.java
│   ├── VintageFilter.java
│   └── ...                # Other filters
├── ui/                    # User interface components
│   ├── ModernImageProcessorUI.java
│   ├── AdvancedFilterControlPanel.java
│   └── RealTimePreview.java
├── service/               # Business services
│   └── BatchProcessor.java
├── io/                    # I/O operations
├── image/                 # Image data models
└── processor/             # Core processing logic
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- JavaFX team for the excellent UI framework
- Maven for dependency management
- Java community for inspiration and best practices

## 📞 Contact

- **Developer**: Your Name
- **GitHub**: [@titanite07](https://github.com/titanite07)
- **Repository**: [enhanced-image-processor](https://github.com/titanite07/enhanced-image-processor)

---

⭐ **Star this repository if you found it helpful!** ⭐
