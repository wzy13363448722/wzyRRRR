package com.example;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 图片复制功能演示类
 * 演示如何将resources下的图片文件复制到项目外部目录
 */
public class ImageCopyDemo {

    public static void main(String[] args) {
        System.out.println("=== 图片复制功能演示 ===\n");
        
        String resourceFolder = "source@2x";
        String targetFolder = "targetFiles/tmp";
        
        try {
            // 演示1：列出资源文件夹中的所有图片
            demonstrateListImages(resourceFolder);
            
            // 演示2：批量复制所有图片
            demonstrateBatchCopy(resourceFolder, targetFolder);
            
            // 演示3：复制单个图片
            demonstrateSingleCopy(resourceFolder, targetFolder);
            
            // 演示4：清空目标目录
            demonstrateClearDirectory(targetFolder);
            
        } catch (Exception e) {
            System.err.println("演示过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n=== 演示完成 ===");
    }

    /**
     * 演示列出资源文件夹中的图片
     */
    private static void demonstrateListImages(String resourceFolder) {
        System.out.println("1. 列出资源文件夹中的图片文件:");
        System.out.println("----------------------------------------");
        
        try {
            List<String> imageFiles = ImageCopyUtils.listImagesInResourceFolder(resourceFolder);
            
            if (imageFiles.isEmpty()) {
                System.out.println("在 " + resourceFolder + " 中没有找到图片文件");
            } else {
                System.out.println("找到 " + imageFiles.size() + " 个图片文件:");
                for (String fileName : imageFiles) {
                    System.out.println("  - " + fileName);
                }
            }
            
        } catch (IOException e) {
            System.err.println("列出图片文件失败: " + e.getMessage());
        }
        
        System.out.println();
    }

    /**
     * 演示批量复制图片
     */
    private static void demonstrateBatchCopy(String resourceFolder, String targetFolder) {
        System.out.println("2. 批量复制图片文件:");
        System.out.println("----------------------------------------");
        
        try {
            ImageCopyUtils.copyImagesFromResources(resourceFolder, targetFolder);
            System.out.println("批量复制完成！");
            
        } catch (IOException e) {
            System.err.println("批量复制失败: " + e.getMessage());
        }
        
        System.out.println();
    }

    /**
     * 演示单个文件复制
     */
    private static void demonstrateSingleCopy(String resourceFolder, String targetFolder) {
        System.out.println("3. 复制单个图片文件:");
        System.out.println("----------------------------------------");
        
        try {
            String projectRoot = ImageCopyUtils.getProjectRoot();
            
            // 复制特定文件到不同的目标位置
            String resourcePath = resourceFolder + "/sample1.png";
            Path targetFile = Paths.get(projectRoot, targetFolder, "copied_sample1.png");
            
            ImageCopyUtils.copySingleImageFromResources(resourcePath, targetFile);
            System.out.println("单个文件复制完成！");
            
        } catch (IOException e) {
            System.err.println("单个文件复制失败: " + e.getMessage());
        }
        
        System.out.println();
    }

    /**
     * 演示清空目录
     */
    private static void demonstrateClearDirectory(String targetFolder) {
        System.out.println("4. 清空目标目录:");
        System.out.println("----------------------------------------");
        
        try {
            System.out.println("清空目录: " + targetFolder);
            ImageCopyUtils.clearTargetDirectory(targetFolder);
            System.out.println("目录清空完成！");
            
        } catch (IOException e) {
            System.err.println("清空目录失败: " + e.getMessage());
        }
        
        System.out.println();
    }
}