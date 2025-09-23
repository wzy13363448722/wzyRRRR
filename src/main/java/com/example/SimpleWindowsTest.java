package com.example;

/**
 * 简单的Windows环境测试类
 * 专门用于解决Windows环境下从target路径读取文件的问题
 */
public class SimpleWindowsTest {

    public static void main(String[] args) {
        System.out.println("=== Windows环境图片复制测试 ===\n");
        
        // 测试1：使用Windows专用工具类
        System.out.println("1. 使用Windows专用工具类:");
        System.out.println("=====================================");
        WindowsImageCopyUtils.copyImages("source@2x", "targetFiles/tmp");
        
        System.out.println("\n2. 验证资源文件存在性:");
        System.out.println("=====================================");
        String[] testFiles = {"source@2x/sample1.png", "source@2x/sample2.jpg", "source@2x/icon@2x.png"};
        for (String file : testFiles) {
            WindowsImageCopyUtils.verifyResourceExists(file);
        }
        
        System.out.println("\n3. 列出可用的图片文件:");
        System.out.println("=====================================");
        var availableImages = WindowsImageCopyUtils.listAvailableImages("source@2x");
        System.out.println("找到 " + availableImages.size() + " 个图片文件:");
        for (String image : availableImages) {
            System.out.println("  - " + image);
        }
        
        System.out.println("\n4. 单个文件复制测试:");
        System.out.println("=====================================");
        WindowsImageCopyUtils.copySingleFile("source@2x/sample1.png", "targetFiles/tmp", "windows_test.png");
        
        System.out.println("\n=== 测试完成 ===");
        System.out.println("如果复制成功，文件应该出现在项目根目录的 targetFiles/tmp 文件夹中");
    }
}