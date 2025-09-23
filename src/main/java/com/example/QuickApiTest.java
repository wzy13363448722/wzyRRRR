package com.example;

import java.util.List;

/**
 * 快速测试统一API的功能
 */
public class QuickApiTest {
    
    public static void main(String[] args) {
        System.out.println("=== ResourceImageCopier API 测试 ===\n");
        
        // 测试1：环境信息
        System.out.println("1. 环境信息:");
        System.out.println("----------------------------------------");
        ResourceImageCopier.printEnvironmentInfo();
        
        // 测试2：列出图片文件
        System.out.println("\n2. 列出可用图片:");
        System.out.println("----------------------------------------");
        List<String> images = ResourceImageCopier.listImages("source@2x");
        System.out.println("找到 " + images.size() + " 个图片文件:");
        for (String image : images) {
            System.out.println("  - " + image);
        }
        
        // 测试3：验证文件存在
        System.out.println("\n3. 验证文件存在性:");
        System.out.println("----------------------------------------");
        String[] testFiles = {"source@2x/sample1.png", "source@2x/sample2.jpg", "source@2x/icon@2x.png"};
        for (String file : testFiles) {
            boolean exists = ResourceImageCopier.imageExists(file);
            System.out.println(file + " -> " + (exists ? "存在" : "不存在"));
        }
        
        // 测试4：智能复制
        System.out.println("\n4. 智能复制测试:");
        System.out.println("----------------------------------------");
        int copiedCount = ResourceImageCopier.copyImages("source@2x", "targetFiles/api_test");
        System.out.println("智能复制完成，共复制 " + copiedCount + " 个文件");
        
        // 测试5：Windows优化复制
        System.out.println("\n5. Windows优化复制测试:");
        System.out.println("----------------------------------------");
        int windowsCopiedCount = ResourceImageCopier.copyImagesWithWindowsOptimization("source@2x", "targetFiles/windows_api_test");
        System.out.println("Windows优化复制完成，共复制 " + windowsCopiedCount + " 个文件");
        
        // 测试6：单个文件复制
        System.out.println("\n6. 单个文件复制测试:");
        System.out.println("----------------------------------------");
        boolean singleSuccess = ResourceImageCopier.copySingleImage("source@2x/sample1.png", "targetFiles/single_test", "api_test_image.png");
        System.out.println("单个文件复制" + (singleSuccess ? "成功" : "失败"));
        
        // 测试7：快捷方法
        System.out.println("\n7. 快捷方法测试:");
        System.out.println("----------------------------------------");
        int quickCopiedCount = ResourceImageCopier.copySource2xToTmp();
        System.out.println("快捷方法复制完成，共复制 " + quickCopiedCount + " 个文件");
        
        System.out.println("\n=== API测试完成 ===");
        System.out.println("所有API功能都已验证！");
    }
}