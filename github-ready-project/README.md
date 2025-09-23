# Java Resources Image Copier

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java Version](https://img.shields.io/badge/Java-11%2B-blue.svg)](https://www.oracle.com/java/)
[![Build Status](https://img.shields.io/badge/build-passing-brightgreen.svg)]()

🚀 强大的Java图片资源复制工具，专门解决从resources目录复制图片到外部目录的需求，**特别优化了Windows环境兼容性**。

## 🎯 核心特性

- 🔧 **跨平台兼容**：完美支持Windows/Linux/macOS
- 🖥️ **Windows环境优化**：解决Windows下从target路径读取文件的问题
- 🎯 **智能策略选择**：自动检测环境并选择最佳复制方法
- 🛡️ **多重保险机制**：使用多个ClassLoader确保资源加载成功
- 📁 **支持多种格式**：PNG/JPG/GIF/BMP/WebP/SVG
- 🚀 **简单易用**：一行代码完成复杂操作

## 🚀 快速开始

### Maven依赖

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>java-resources-image-copier</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 基本使用

```java
import com.example.imagecopier.ResourceImageCopier;

public class MyApp {
    public static void main(String[] args) {
        // 一行代码复制图片 - 自动选择最佳策略
        int count = ResourceImageCopier.copyImages("source@2x", "output");
        System.out.println("复制了 " + count + " 个文件");
    }
}
```

### Windows环境专用

```java
// 如果在Windows环境下遇到问题，使用优化方法
int count = ResourceImageCopier.copyImagesWithWindowsOptimization("source@2x", "output");
```

## 🎨 使用场景

### 游戏开发
```java
// 复制游戏资源
ResourceImageCopier.copyImages("game-icons", "game-data/icons");
ResourceImageCopier.copyImages("ui-elements", "game-data/ui");
```

### Web应用
```java
// 部署静态资源
ResourceImageCopier.copyImages("web-assets/logos", "webapp/static/images/logos");
```

### 桌面应用
```java
// 复制应用图标和主题
ResourceImageCopier.copyImages("themes/dark", "app-data/current-theme");
```

## 🔧 高级功能

### 复制单个文件
```java
boolean success = ResourceImageCopier.copySingleImage(
    "source@2x/icon.png", 
    "output", 
    "app_icon.png"
);
```

### 验证资源存在
```java
boolean exists = ResourceImageCopier.imageExists("source@2x/icon.png");
if (!exists) {
    System.out.println("图标文件不存在");
}
```

### 列出可用图片
```java
List<String> images = ResourceImageCopier.listImages("source@2x");
System.out.println("找到 " + images.size() + " 个图片文件");
```

### 批量复制指定文件
```java
int count = ResourceImageCopier.copySpecificImages(
    "source@2x", 
    "output",
    "icon.png", 
    "logo.png", 
    "background.jpg"
);
```

## 🖥️ Windows环境说明

本工具特别解决了Windows环境下的以下问题：
- 程序从`target/classes`路径读取文件，而不是从jar包内的resources
- 标准的`ClassLoader.getResourceAsStream()`在某些情况下失败
- 路径解析问题导致文件找不到

**解决方案**：
1. **多ClassLoader策略**：使用3个不同的ClassLoader确保资源加载成功
2. **智能路径处理**：自动处理Windows特有的路径格式和URL编码
3. **环境自适应**：根据操作系统自动选择最佳复制策略

## 📚 文档

- [详细使用示例](docs/快速使用示例.md)
- [集成指南](docs/集成指南.md)
- [GitHub集成指南](docs/GitHub集成指南.md)

## 🧪 测试

```bash
# 运行所有测试
mvn test

# 运行特定测试
mvn test -Dtest=ResourceImageCopierTest
```

## 🤝 贡献

欢迎贡献代码！请遵循以下步骤：

1. Fork 本仓库
2. 创建您的特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交您的更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开一个 Pull Request

## 📋 更新日志

### v1.0.0 (2025-09-23)
- 🎉 首次发布
- ✅ 跨平台兼容性支持
- ✅ Windows环境特别优化
- ✅ 智能策略选择
- ✅ 多ClassLoader保险机制
- ✅ 完整的API接口

## 🐛 问题报告

如果您发现bug或有功能请求，请在 [GitHub Issues](https://github.com/yourusername/java-resources-image-copier/issues) 中提交。

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## ⭐ 支持项目

如果这个项目对您有帮助，请给它一个星标 ⭐️！

---

**让Java图片资源管理变得简单高效！** 🚀