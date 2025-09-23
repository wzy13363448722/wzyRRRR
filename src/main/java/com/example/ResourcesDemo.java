package com.example;

import java.io.IOException;
import java.net.URL;
import java.util.Properties;

/**
 * 资源文件读取演示主类
 * 演示如何在Java项目中正确读取resources目录下的文件
 * 确保在打jar包后也能正常工作
 */
public class ResourcesDemo {

    public static void main(String[] args) {
        System.out.println("=== Java Resources 文件读取演示 ===\n");
        
        // 演示1：读取普通文本文件
        demonstrateTextFileReading();
        
        // 演示2：读取Properties配置文件
        demonstratePropertiesReading();
        
        // 演示3：读取JSON文件
        demonstrateJsonFileReading();
        
        // 演示4：检查资源是否存在
        demonstrateResourceExistence();
        
        // 演示5：展示错误的读取方式
        demonstrateIncorrectWay();
        
        // 演示6：图片复制功能
        demonstrateImageCopy();
        
        System.out.println("\n=== 演示完成 ===");
        System.out.println("这些方法在jar包中也能正常工作！");
    }

    /**
     * 演示读取普通文本文件
     */
    private static void demonstrateTextFileReading() {
        System.out.println("1. 读取普通文本文件 (data.txt):");
        System.out.println("----------------------------------------");
        
        try {
            // 方法1：使用ClassLoader
            String content1 = ResourceUtils.readResourceAsString("data.txt");
            System.out.println("使用ClassLoader读取:");
            System.out.println(content1);
            System.out.println();
            
            // 方法2：使用Class
            String content2 = ResourceUtils.readResourceAsStringByClass("data.txt");
            System.out.println("使用Class读取:");
            System.out.println(content2);
            System.out.println();
            
        } catch (IOException e) {
            System.err.println("读取文本文件失败: " + e.getMessage());
        }
    }

    /**
     * 演示读取Properties配置文件
     */
    private static void demonstratePropertiesReading() {
        System.out.println("2. 读取Properties配置文件 (config.properties):");
        System.out.println("----------------------------------------");
        
        try {
            Properties props = ResourceUtils.loadProperties("config.properties");
            
            System.out.println("应用名称: " + props.getProperty("app.name"));
            System.out.println("应用版本: " + props.getProperty("app.version"));
            System.out.println("数据库URL: " + props.getProperty("database.url"));
            System.out.println("数据库用户名: " + props.getProperty("database.username"));
            System.out.println();
            
        } catch (IOException e) {
            System.err.println("读取Properties文件失败: " + e.getMessage());
        }
    }

    /**
     * 演示读取JSON文件
     */
    private static void demonstrateJsonFileReading() {
        System.out.println("3. 读取JSON文件 (json/sample.json):");
        System.out.println("----------------------------------------");
        
        try {
            String jsonContent = ResourceUtils.readResourceAsString("json/sample.json");
            System.out.println("JSON内容:");
            System.out.println(jsonContent);
            System.out.println();
            
        } catch (IOException e) {
            System.err.println("读取JSON文件失败: " + e.getMessage());
        }
    }

    /**
     * 演示检查资源是否存在
     */
    private static void demonstrateResourceExistence() {
        System.out.println("4. 检查资源文件是否存在:");
        System.out.println("----------------------------------------");
        
        String[] resources = {
            "data.txt",
            "config.properties", 
            "json/sample.json",
            "nonexistent.txt"
        };
        
        for (String resource : resources) {
            boolean exists = ResourceUtils.resourceExists(resource);
            System.out.println(resource + " -> " + (exists ? "存在" : "不存在"));
            
            if (exists) {
                URL url = ResourceUtils.getResourceURL(resource);
                System.out.println("  URL: " + url);
            }
        }
        System.out.println();
    }

    /**
     * 演示错误的读取方式（仅在开发环境有效）
     */
    private static void demonstrateIncorrectWay() {
        System.out.println("5. 错误的读取方式演示:");
        System.out.println("----------------------------------------");
        System.out.println("注意：以下方法在jar包中会失败！");
        
        try {
            // 这种方法在开发环境可能工作，但在jar包中会失败
            String content = ResourceUtils.readFileDirectly("data.txt");
            System.out.println("错误方式读取成功（仅在开发环境）:");
            System.out.println(content);
        } catch (Exception e) {
            System.out.println("错误方式读取失败（这是预期的）: " + e.getMessage());
        }
        System.out.println();
    }

    /**
     * 演示图片复制功能
     */
    private static void demonstrateImageCopy() {
        System.out.println("6. 图片复制功能演示:");
        System.out.println("----------------------------------------");
        
        try {
            String resourceFolder = "source@2x";
            String targetFolder = "targetFiles/tmp";
            
            // 使用智能复制方法，自动选择最佳策略
            System.out.println("使用智能复制方法...");
            int copiedCount = ImageCopyUtils.smartCopyImages(resourceFolder, targetFolder);
            System.out.println("智能复制完成，共复制 " + copiedCount + " 个文件！");
            
            // 演示Windows优化方法
            System.out.println("\n演示Windows优化复制方法...");
            int windowsCopiedCount = ImageCopyUtils.copyImagesWithWindowsOptimization(resourceFolder, targetFolder + "_windows");
            System.out.println("Windows优化复制完成，共复制 " + windowsCopiedCount + " 个文件！");
            
            // 演示资源验证
            System.out.println("\n验证资源文件存在性...");
            String[] testFiles = {"source@2x/sample1.png", "source@2x/sample2.jpg", "source@2x/icon@2x.png"};
            for (String file : testFiles) {
                boolean exists = ImageCopyUtils.verifyResourceExists(file);
                System.out.println(file + " -> " + (exists ? "存在" : "不存在"));
            }
            
        } catch (Exception e) {
            System.err.println("图片复制失败: " + e.getMessage());
        }
        System.out.println();
    }
}