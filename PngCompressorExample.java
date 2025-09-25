import java.io.IOException;

/**
 * PNG图片压缩工具使用示例
 * 演示如何使用PngCompressor类进行图片压缩
 */
public class PngCompressorExample {
    
    public static void main(String[] args) {
        try {
            // 示例1: 使用默认配置进行快速压缩
            System.out.println("=== 示例1: 快速压缩 ===");
            quickCompressExample();
            
            System.out.println("\n=== 示例2: 自定义配置压缩 ===");
            customCompressExample();
            
            System.out.println("\n=== 示例3: 高压缩比压缩 ===");
            highCompressExample();
            
            System.out.println("\n=== 示例4: 批量压缩 ===");
            batchCompressExample();
            
        } catch (Exception e) {
            System.err.println("压缩过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 示例1: 快速压缩
     */
    private static void quickCompressExample() {
        try {
            String inputPath = "input.png";
            String outputPath = "output_quick.png";
            
            System.out.println("正在进行快速压缩...");
            PngCompressor.CompressionResult result = PngCompressor.quickCompress(inputPath, outputPath);
            
            System.out.println(result.toString());
            
        } catch (IOException e) {
            System.out.println("快速压缩失败: " + e.getMessage());
        }
    }
    
    /**
     * 示例2: 自定义配置压缩
     */
    private static void customCompressExample() {
        try {
            String inputPath = "input.png";
            String outputPath = "output_custom.png";
            
            // 创建自定义压缩配置
            PngCompressor.CompressionConfig config = new PngCompressor.CompressionConfig()
                .setQuality(0.8f)                    // 设置压缩质量为80%
                .setReduceColors(true)               // 启用颜色减少
                .setMaxColors(256)                   // 最大颜色数为256
                .setResizeImage(true)                // 启用尺寸调整
                .setScaleFactor(0.9f)                // 缩放到90%
                .setMaxWidth(800)                    // 最大宽度800像素
                .setMaxHeight(600);                  // 最大高度600像素
            
            System.out.println("正在进行自定义压缩...");
            PngCompressor.CompressionResult result = PngCompressor.compressPng(inputPath, outputPath, config);
            
            System.out.println(result.toString());
            
        } catch (IOException e) {
            System.out.println("自定义压缩失败: " + e.getMessage());
        }
    }
    
    /**
     * 示例3: 高压缩比压缩
     */
    private static void highCompressExample() {
        try {
            String inputPath = "input.png";
            String outputPath = "output_high.png";
            
            System.out.println("正在进行高压缩比压缩...");
            PngCompressor.CompressionResult result = PngCompressor.highCompress(inputPath, outputPath);
            
            System.out.println(result.toString());
            
        } catch (IOException e) {
            System.out.println("高压缩比压缩失败: " + e.getMessage());
        }
    }
    
    /**
     * 示例4: 批量压缩
     */
    private static void batchCompressExample() {
        String[] inputFiles = {"image1.png", "image2.png", "image3.png"};
        
        // 创建批量压缩配置
        PngCompressor.CompressionConfig config = new PngCompressor.CompressionConfig()
            .setQuality(0.7f)
            .setReduceColors(true)
            .setMaxColors(128)
            .setResizeImage(true)
            .setScaleFactor(0.8f);
        
        System.out.println("正在进行批量压缩...");
        
        for (int i = 0; i < inputFiles.length; i++) {
            try {
                String inputPath = inputFiles[i];
                String outputPath = "batch_output_" + (i + 1) + ".png";
                
                System.out.println("\n压缩文件 " + (i + 1) + ": " + inputPath);
                PngCompressor.CompressionResult result = PngCompressor.compressPng(inputPath, outputPath, config);
                
                System.out.println("压缩完成，节省内存: " + 
                    String.format("%.2f%%", (1 - (float)result.getCompressedMemory() / result.getOriginalMemory()) * 100));
                
            } catch (IOException e) {
                System.out.println("压缩文件 " + inputFiles[i] + " 失败: " + e.getMessage());
            }
        }
    }
    
    /**
     * 压缩配置对比示例
     */
    public static void compareCompressionConfigs() {
        String inputPath = "input.png";
        
        // 配置1: 质量优先
        PngCompressor.CompressionConfig qualityConfig = new PngCompressor.CompressionConfig()
            .setQuality(0.9f)
            .setReduceColors(false)
            .setResizeImage(false);
        
        // 配置2: 大小优先
        PngCompressor.CompressionConfig sizeConfig = new PngCompressor.CompressionConfig()
            .setQuality(0.5f)
            .setReduceColors(true)
            .setMaxColors(64)
            .setResizeImage(true)
            .setScaleFactor(0.7f);
        
        // 配置3: 平衡配置
        PngCompressor.CompressionConfig balancedConfig = new PngCompressor.CompressionConfig()
            .setQuality(0.7f)
            .setReduceColors(true)
            .setMaxColors(128)
            .setResizeImage(true)
            .setScaleFactor(0.8f);
        
        try {
            System.out.println("\n=== 压缩配置对比 ===");
            
            // 测试质量优先配置
            PngCompressor.CompressionResult qualityResult = 
                PngCompressor.compressPng(inputPath, "output_quality.png", qualityConfig);
            System.out.println("\n质量优先配置:");
            System.out.println("压缩比例: " + String.format("%.2f%%", (1 - qualityResult.getCompressionRatio()) * 100));
            System.out.println("内存节省: " + String.format("%.2f%%", 
                (1 - (float)qualityResult.getCompressedMemory() / qualityResult.getOriginalMemory()) * 100));
            
            // 测试大小优先配置
            PngCompressor.CompressionResult sizeResult = 
                PngCompressor.compressPng(inputPath, "output_size.png", sizeConfig);
            System.out.println("\n大小优先配置:");
            System.out.println("压缩比例: " + String.format("%.2f%%", (1 - sizeResult.getCompressionRatio()) * 100));
            System.out.println("内存节省: " + String.format("%.2f%%", 
                (1 - (float)sizeResult.getCompressedMemory() / sizeResult.getOriginalMemory()) * 100));
            
            // 测试平衡配置
            PngCompressor.CompressionResult balancedResult = 
                PngCompressor.compressPng(inputPath, "output_balanced.png", balancedConfig);
            System.out.println("\n平衡配置:");
            System.out.println("压缩比例: " + String.format("%.2f%%", (1 - balancedResult.getCompressionRatio()) * 100));
            System.out.println("内存节省: " + String.format("%.2f%%", 
                (1 - (float)balancedResult.getCompressedMemory() / balancedResult.getOriginalMemory()) * 100));
            
        } catch (IOException e) {
            System.out.println("配置对比测试失败: " + e.getMessage());
        }
    }
}