import java.awt.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * PNG图片压缩工具类
 * 支持多种压缩策略来减少图片占用内存大小
 * 兼容JDK 1.8
 */
public class PngCompressor {
    
    /**
     * 压缩配置类
     */
    public static class CompressionConfig {
        private float quality = 0.8f;          // 压缩质量 (0.1-1.0)
        private boolean reduceColors = true;   // 是否减少颜色数量
        private int maxColors = 256;           // 最大颜色数
        private boolean resizeImage = false;   // 是否调整图片尺寸
        private float scaleFactor = 0.8f;      // 缩放比例
        private int maxWidth = 800;            // 最大宽度
        private int maxHeight = 600;           // 最大高度
        
        public CompressionConfig() {}
        
        // Getters and Setters
        public float getQuality() { return quality; }
        public CompressionConfig setQuality(float quality) {
            this.quality = Math.max(0.1f, Math.min(1.0f, quality));
            return this;
        }
        
        public boolean isReduceColors() { return reduceColors; }
        public CompressionConfig setReduceColors(boolean reduceColors) {
            this.reduceColors = reduceColors;
            return this;
        }
        
        public int getMaxColors() { return maxColors; }
        public CompressionConfig setMaxColors(int maxColors) {
            this.maxColors = Math.max(2, maxColors);
            return this;
        }
        
        public boolean isResizeImage() { return resizeImage; }
        public CompressionConfig setResizeImage(boolean resizeImage) {
            this.resizeImage = resizeImage;
            return this;
        }
        
        public float getScaleFactor() { return scaleFactor; }
        public CompressionConfig setScaleFactor(float scaleFactor) {
            this.scaleFactor = Math.max(0.1f, Math.min(2.0f, scaleFactor));
            return this;
        }
        
        public int getMaxWidth() { return maxWidth; }
        public CompressionConfig setMaxWidth(int maxWidth) {
            this.maxWidth = Math.max(1, maxWidth);
            return this;
        }
        
        public int getMaxHeight() { return maxHeight; }
        public CompressionConfig setMaxHeight(int maxHeight) {
            this.maxHeight = Math.max(1, maxHeight);
            return this;
        }
    }
    
    /**
     * 压缩结果类
     */
    public static class CompressionResult {
        private long originalSize;      // 原始文件大小（字节）
        private long compressedSize;    // 压缩后文件大小（字节）
        private long originalMemory;    // 原始内存占用（字节）
        private long compressedMemory;  // 压缩后内存占用（字节）
        private float compressionRatio; // 压缩比例
        private String outputPath;      // 输出文件路径
        
        public CompressionResult(long originalSize, long compressedSize, 
                               long originalMemory, long compressedMemory,
                               String outputPath) {
            this.originalSize = originalSize;
            this.compressedSize = compressedSize;
            this.originalMemory = originalMemory;
            this.compressedMemory = compressedMemory;
            this.compressionRatio = originalSize > 0 ? 
                (float) compressedSize / originalSize : 0f;
            this.outputPath = outputPath;
        }
        
        // Getters
        public long getOriginalSize() { return originalSize; }
        public long getCompressedSize() { return compressedSize; }
        public long getOriginalMemory() { return originalMemory; }
        public long getCompressedMemory() { return compressedMemory; }
        public float getCompressionRatio() { return compressionRatio; }
        public String getOutputPath() { return outputPath; }
        
        @Override
        public String toString() {
            return String.format(
                "压缩结果:\n" +
                "原始文件大小: %d 字节 (%.2f KB)\n" +
                "压缩后大小: %d 字节 (%.2f KB)\n" +
                "原始内存占用: %d 字节 (%.2f KB)\n" +
                "压缩后内存: %d 字节 (%.2f KB)\n" +
                "压缩比例: %.2f%%\n" +
                "内存节省: %.2f%%\n" +
                "输出路径: %s",
                originalSize, originalSize / 1024.0,
                compressedSize, compressedSize / 1024.0,
                originalMemory, originalMemory / 1024.0,
                compressedMemory, compressedMemory / 1024.0,
                (1 - compressionRatio) * 100,
                (1 - (float)compressedMemory / originalMemory) * 100,
                outputPath
            );
        }
    }
    
    /**
     * 压缩PNG图片
     * 
     * @param inputPath 输入图片路径
     * @param outputPath 输出图片路径
     * @param config 压缩配置
     * @return 压缩结果
     * @throws IOException 如果文件操作失败
     */
    public static CompressionResult compressPng(String inputPath, String outputPath, 
                                               CompressionConfig config) throws IOException {
        
        // 获取原始文件大小
        Path inputFile = Paths.get(inputPath);
        long originalFileSize = Files.size(inputFile);
        
        // 读取原始图片
        BufferedImage originalImage = ImageIO.read(inputFile.toFile());
        if (originalImage == null) {
            throw new IOException("无法读取图片文件: " + inputPath);
        }
        
        // 计算原始图片内存占用
        long originalMemory = calculateImageMemory(originalImage);
        
        // 执行压缩处理
        BufferedImage compressedImage = processImage(originalImage, config);
        
        // 计算压缩后图片内存占用
        long compressedMemory = calculateImageMemory(compressedImage);
        
        // 保存压缩后的图片
        File outputFile = new File(outputPath);
        // 确保输出目录存在
        outputFile.getParentFile().mkdirs();
        
        // 使用PNG编码器保存
        ImageIO.write(compressedImage, "png", outputFile);
        
        // 获取压缩后文件大小
        long compressedFileSize = Files.size(Paths.get(outputPath));
        
        return new CompressionResult(originalFileSize, compressedFileSize,
                                   originalMemory, compressedMemory, outputPath);
    }
    
    /**
     * 处理图片压缩
     */
    private static BufferedImage processImage(BufferedImage originalImage, CompressionConfig config) {
        BufferedImage processedImage = originalImage;
        
        // 1. 调整图片尺寸
        if (config.isResizeImage()) {
            processedImage = resizeImage(processedImage, config);
        }
        
        // 2. 减少颜色数量
        if (config.isReduceColors()) {
            processedImage = reduceColors(processedImage, config);
        }
        
        // 3. 应用质量压缩
        if (config.getQuality() < 1.0f) {
            processedImage = applyQualityCompression(processedImage, config);
        }
        
        return processedImage;
    }
    
    /**
     * 调整图片尺寸
     */
    private static BufferedImage resizeImage(BufferedImage original, CompressionConfig config) {
        int originalWidth = original.getWidth();
        int originalHeight = original.getHeight();
        
        int newWidth = originalWidth;
        int newHeight = originalHeight;
        
        // 根据缩放比例调整
        if (config.getScaleFactor() != 1.0f) {
            newWidth = (int) (originalWidth * config.getScaleFactor());
            newHeight = (int) (originalHeight * config.getScaleFactor());
        }
        
        // 根据最大尺寸限制调整
        if (newWidth > config.getMaxWidth() || newHeight > config.getMaxHeight()) {
            float scaleX = (float) config.getMaxWidth() / newWidth;
            float scaleY = (float) config.getMaxHeight() / newHeight;
            float scale = Math.min(scaleX, scaleY);
            
            newWidth = (int) (newWidth * scale);
            newHeight = (int) (newHeight * scale);
        }
        
        // 确保尺寸有效
        newWidth = Math.max(1, newWidth);
        newHeight = Math.max(1, newHeight);
        
        if (newWidth == originalWidth && newHeight == originalHeight) {
            return original;
        }
        
        // 创建缩放后的图片
        BufferedImage resized = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resized.createGraphics();
        
        // 设置渲染提示以获得更好的质量
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.drawImage(original, 0, 0, newWidth, newHeight, null);
        g2d.dispose();
        
        return resized;
    }
    
    /**
     * 减少颜色数量
     */
    private static BufferedImage reduceColors(BufferedImage original, CompressionConfig config) {
        int maxColors = config.getMaxColors();
        
        // 创建颜色量化器
        ColorModel colorModel = new IndexColorModel(8, maxColors, 
            new int[maxColors], new int[maxColors], new int[maxColors], new int[maxColors]);
        
        // 获取图片数据
        int width = original.getWidth();
        int height = original.getHeight();
        int[] pixels = new int[width * height];
        original.getRGB(0, 0, width, height, pixels, 0, width);
        
        // 简单的颜色量化算法
        int[] quantizedPixels = new int[pixels.length];
        for (int i = 0; i < pixels.length; i++) {
            int rgb = pixels[i];
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            
            // 量化到较少的颜色级别
            int levels = (int) Math.sqrt(maxColors);
            r = (r / (256 / levels)) * (256 / levels);
            g = (g / (256 / levels)) * (256 / levels);
            b = (b / (256 / levels)) * (256 / levels);
            
            quantizedPixels[i] = (0xFF << 24) | (r << 16) | (g << 8) | b;
        }
        
        // 创建量化后的图片
        BufferedImage quantized = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        quantized.setRGB(0, 0, width, height, quantizedPixels, 0, width);
        
        return quantized;
    }
    
    /**
     * 应用质量压缩
     */
    private static BufferedImage applyQualityCompression(BufferedImage original, CompressionConfig config) {
        float quality = config.getQuality();
        
        int width = original.getWidth();
        int height = original.getHeight();
        int[] pixels = new int[width * height];
        original.getRGB(0, 0, width, height, pixels, 0, width);
        
        // 应用质量压缩（简单的像素混合）
        int[] compressedPixels = new int[pixels.length];
        for (int i = 0; i < pixels.length; i++) {
            int rgb = pixels[i];
            int a = (rgb >> 24) & 0xFF;
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            
            // 降低颜色精度
            int precision = (int) (quality * 8); // 8位精度
            if (precision < 8) {
                int mask = 0xFF << (8 - precision);
                r = r & mask;
                g = g & mask;
                b = b & mask;
            }
            
            compressedPixels[i] = (a << 24) | (r << 16) | (g << 8) | b;
        }
        
        BufferedImage compressed = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        compressed.setRGB(0, 0, width, height, compressedPixels, 0, width);
        
        return compressed;
    }
    
    /**
     * 计算图片内存占用
     */
    private static long calculateImageMemory(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int bytesPerPixel = getBytesPerPixel(image.getType());
        return (long) width * height * bytesPerPixel;
    }
    
    /**
     * 获取每像素字节数
     */
    private static int getBytesPerPixel(int imageType) {
        switch (imageType) {
            case BufferedImage.TYPE_INT_RGB:
            case BufferedImage.TYPE_INT_BGR:
                return 4;
            case BufferedImage.TYPE_3BYTE_BGR:
            case BufferedImage.TYPE_USHORT_565_RGB:
            case BufferedImage.TYPE_USHORT_555_RGB:
                return 3;
            case BufferedImage.TYPE_BYTE_GRAY:
                return 1;
            case BufferedImage.TYPE_USHORT_GRAY:
                return 2;
            case BufferedImage.TYPE_INT_ARGB:
            case BufferedImage.TYPE_INT_ARGB_PRE:
                return 4;
            case BufferedImage.TYPE_4BYTE_ABGR:
            case BufferedImage.TYPE_4BYTE_ABGR_PRE:
                return 4;
            default:
                return 4; // 默认假设4字节
        }
    }
    
    /**
     * 快速压缩方法（使用默认配置）
     */
    public static CompressionResult quickCompress(String inputPath, String outputPath) throws IOException {
        CompressionConfig config = new CompressionConfig()
            .setQuality(0.7f)
            .setReduceColors(true)
            .setMaxColors(128)
            .setResizeImage(false);
        
        return compressPng(inputPath, outputPath, config);
    }
    
    /**
     * 高压缩方法（最大压缩比）
     */
    public static CompressionResult highCompress(String inputPath, String outputPath) throws IOException {
        CompressionConfig config = new CompressionConfig()
            .setQuality(0.5f)
            .setReduceColors(true)
            .setMaxColors(64)
            .setResizeImage(true)
            .setScaleFactor(0.7f)
            .setMaxWidth(600)
            .setMaxHeight(400);
        
        return compressPng(inputPath, outputPath, config);
    }
}