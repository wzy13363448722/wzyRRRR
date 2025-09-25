# PNG图片压缩工具

这是一个用于压缩PNG格式图片并减少内存占用的Java工具类，完全兼容JDK 1.8。

## 功能特性

- ✅ **多种压缩策略**: 支持质量压缩、颜色减少、尺寸调整等多种压缩方式
- ✅ **内存占用计算**: 准确计算压缩前后的内存使用量
- ✅ **灵活配置**: 提供丰富的配置选项，满足不同压缩需求
- ✅ **JDK 1.8兼容**: 使用标准Java库，无需额外依赖
- ✅ **批量处理**: 支持批量压缩多个图片文件
- ✅ **压缩效果对比**: 提供详细的压缩前后对比信息

## 核心类说明

### PngCompressor
主要的压缩工具类，提供以下核心方法：

- `compressPng()`: 自定义配置压缩
- `quickCompress()`: 快速压缩（默认配置）
- `highCompress()`: 高压缩比压缩

### CompressionConfig
压缩配置类，支持以下配置项：

- `quality`: 压缩质量 (0.1-1.0)
- `reduceColors`: 是否减少颜色数量
- `maxColors`: 最大颜色数
- `resizeImage`: 是否调整图片尺寸
- `scaleFactor`: 缩放比例
- `maxWidth/maxHeight`: 最大宽度/高度

### CompressionResult
压缩结果类，包含：

- 原始文件大小和内存占用
- 压缩后文件大小和内存占用
- 压缩比例和内存节省比例
- 输出文件路径

## 使用方法

### 1. 快速压缩

```java
// 使用默认配置进行快速压缩
CompressionResult result = PngCompressor.quickCompress("input.png", "output.png");
System.out.println(result.toString());
```

### 2. 自定义配置压缩

```java
// 创建自定义压缩配置
CompressionConfig config = new CompressionConfig()
    .setQuality(0.8f)                    // 设置压缩质量为80%
    .setReduceColors(true)               // 启用颜色减少
    .setMaxColors(256)                   // 最大颜色数为256
    .setResizeImage(true)                // 启用尺寸调整
    .setScaleFactor(0.9f)                // 缩放到90%
    .setMaxWidth(800)                    // 最大宽度800像素
    .setMaxHeight(600);                  // 最大高度600像素

// 执行压缩
CompressionResult result = PngCompressor.compressPng("input.png", "output.png", config);
```

### 3. 高压缩比压缩

```java
// 使用高压缩比配置
CompressionResult result = PngCompressor.highCompress("input.png", "output.png");
```

### 4. 批量压缩

```java
String[] inputFiles = {"image1.png", "image2.png", "image3.png"};
CompressionConfig config = new CompressionConfig()
    .setQuality(0.7f)
    .setReduceColors(true)
    .setMaxColors(128);

for (String inputFile : inputFiles) {
    String outputFile = "compressed_" + inputFile;
    CompressionResult result = PngCompressor.compressPng(inputFile, outputFile, config);
    System.out.println("压缩完成: " + inputFile);
}
```

## 压缩策略说明

### 1. 质量压缩
通过降低颜色精度来减少文件大小，质量值越低压缩比越高。

### 2. 颜色减少
将图片的颜色数量减少到指定数量，适用于颜色变化不大的图片。

### 3. 尺寸调整
通过缩放图片尺寸来减少内存占用，支持按比例缩放和最大尺寸限制。

### 4. 内存优化
针对不同的图片类型优化内存使用，减少不必要的内存占用。

## 运行示例

编译并运行示例代码：

```bash
# 编译
javac PngCompressor.java PngCompressorExample.java

# 运行示例
java PngCompressorExample
```

## 注意事项

1. **输入文件**: 确保输入文件是有效的PNG格式图片
2. **输出路径**: 输出目录会自动创建，但需要确保有写入权限
3. **内存使用**: 大图片处理时注意JVM内存设置
4. **压缩质量**: 质量设置过低可能影响图片视觉效果
5. **颜色减少**: 适用于颜色变化不大的图片，彩色照片效果可能不佳

## 性能优化建议

- 对于大批量处理，建议增加JVM堆内存：`-Xmx2g`
- 处理超大图片时，考虑先进行尺寸调整
- 根据图片特点选择合适的压缩策略
- 可以预先测试不同配置的压缩效果

## 兼容性

- ✅ JDK 1.8+
- ✅ 标准Java库，无外部依赖
- ✅ 跨平台兼容（Windows/Linux/macOS）