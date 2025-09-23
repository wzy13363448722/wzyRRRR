package com.example;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Windows环境资源复制测试类
 * 专门用于测试和解决Windows环境下从target路径读取文件的问题
 */
public class WindowsResourceTest {

    public static void main(String[] args) {
        System.out.println("=== Windows环境资源复制测试 ===\n");
        
        String resourceFolder = "source@2x";
        String targetFolder = "targetFiles/tmp";
        
        // 首先显示调试信息
        ForceResourcesCopyUtils.debugResourcePaths(resourceFolder);
        System.out.println();
        
        // 测试1：使用强制resources复制
        testForceResourcesCopy(resourceFolder, targetFolder);
        
        // 测试2：对比原来的方法
        testOriginalMethod(resourceFolder, targetFolder);
        
        // 测试3：单个文件强制复制
        testSingleFileForceCopy(resourceFolder, targetFolder);
        
        System.out.println("\n=== 测试完成 ===");
        System.out.println("如果在Windows上仍然从target路径读取，请使用ForceResourcesCopyUtils");
    }

    /**
     * 测试强制从resources复制的方法
     */
    private static void testForceResourcesCopy(String resourceFolder, String targetFolder) {
        System.out.println("1. 测试强制从resources复制:");
        System.out.println("========================================");
        
        try {
            ForceResourcesCopyUtils.forceResourcesCopy(resourceFolder, targetFolder);
            System.out.println("强制resources复制测试完成！");
            
        } catch (IOException e) {
            System.err.println("强制resources复制失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println();
    }

    /**
     * 测试原来的方法作为对比
     */
    private static void testOriginalMethod(String resourceFolder, String targetFolder) {
        System.out.println("2. 测试原来的复制方法（对比）:");
        System.out.println("========================================");
        
        try {
            // 清空目标目录以便对比
            String clearFolder = targetFolder + "_original";
            ImageCopyUtils.copyImagesFromResources(resourceFolder, clearFolder);
            System.out.println("原方法复制测试完成！");
            
        } catch (IOException e) {
            System.err.println("原方法复制失败: " + e.getMessage());
        }
        
        System.out.println();
    }

    /**
     * 测试单个文件强制复制
     */
    private static void testSingleFileForceCopy(String resourceFolder, String targetFolder) {
        System.out.println("3. 测试单个文件强制复制:");
        System.out.println("========================================");
        
        try {
            String projectRoot = System.getProperty("user.dir");
            
            // 测试复制不同的文件
            String[] testFiles = {"sample1.png", "sample2.jpg", "icon@2x.png"};
            
            for (String fileName : testFiles) {
                String resourcePath = resourceFolder + "/" + fileName;
                Path targetFile = Paths.get(projectRoot, targetFolder, "force_" + fileName);
                
                boolean success = ForceResourcesCopyUtils.forceCopySingleFile(resourcePath, targetFile);
                System.out.println("文件 " + fileName + " 复制" + (success ? "成功" : "失败"));
            }
            
        } catch (Exception e) {
            System.err.println("单个文件复制测试失败: " + e.getMessage());
        }
        
        System.out.println();
    }
}