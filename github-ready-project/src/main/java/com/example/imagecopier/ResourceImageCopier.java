package com.example.imagecopier;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 统一的资源图片复制API
 * 提供简单易用的接口，自动处理跨平台兼容性
 * 特别优化了Windows环境下的资源读取问题
 * 
 * 推荐使用方法：
 * ResourceImageCopier.copyImages("source@2x", "targetFiles/tmp");
 */
public class ResourceImageCopier {

    /**
     * 复制资源图片到目标目录 - 推荐使用的方法
     * 自动检测环境并选择最佳复制策略
     * 
     * @param sourceFolder resources下的源文件夹，如 "source@2x"
     * @param targetFolder 目标文件夹，如 "targetFiles/tmp"
     * @return 复制成功的文件数量
     */
    public static int copyImages(String sourceFolder, String targetFolder) {
        return ImageCopyUtils.smartCopyImages(sourceFolder, targetFolder);
    }

    /**
     * 强制使用Windows优化策略复制图片
     * 当标准方法在Windows环境下失败时使用
     * 
     * @param sourceFolder resources下的源文件夹
     * @param targetFolder 目标文件夹
     * @return 复制成功的文件数量
     */
    public static int copyImagesWithWindowsOptimization(String sourceFolder, String targetFolder) {
        return ImageCopyUtils.copyImagesWithWindowsOptimization(sourceFolder, targetFolder);
    }

    /**
     * 复制单个图片文件
     * 
     * @param resourcePath 资源路径，如 "source@2x/icon.png"
     * @param targetFolder 目标文件夹
     * @param targetFileName 目标文件名
     * @return 是否复制成功
     */
    public static boolean copySingleImage(String resourcePath, String targetFolder, String targetFileName) {
        try {
            String projectRoot = ImageCopyUtils.getProjectRoot();
            Path targetFile = Paths.get(projectRoot, targetFolder, targetFileName);
            return ImageCopyUtils.forceCopySingleImageFromResources(resourcePath, targetFile);
        } catch (Exception e) {
            System.err.println("复制单个图片失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 验证资源图片是否存在
     * 
     * @param resourcePath 资源路径，如 "source@2x/icon.png"
     * @return 资源是否存在
     */
    public static boolean imageExists(String resourcePath) {
        return ImageCopyUtils.verifyResourceExists(resourcePath);
    }

    /**
     * 列出资源文件夹中的所有图片
     * 
     * @param sourceFolder resources下的源文件夹
     * @return 图片文件名列表
     */
    public static List<String> listImages(String sourceFolder) {
        try {
            return ImageCopyUtils.listImagesInResourceFolder(sourceFolder);
        } catch (Exception e) {
            System.err.println("列出图片文件失败: " + e.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    /**
     * 批量复制指定的图片文件
     * 
     * @param sourceFolder resources下的源文件夹
     * @param targetFolder 目标文件夹
     * @param imageFiles 要复制的图片文件名数组
     * @return 复制成功的文件数量
     */
    public static int copySpecificImages(String sourceFolder, String targetFolder, String... imageFiles) {
        int copiedCount = 0;
        
        for (String imageFile : imageFiles) {
            String resourcePath = sourceFolder + "/" + imageFile;
            if (copySingleImage(resourcePath, targetFolder, imageFile)) {
                copiedCount++;
            }
        }
        
        return copiedCount;
    }

    /**
     * 清空目标目录
     * 
     * @param targetFolder 要清空的目标文件夹
     */
    public static void clearTargetDirectory(String targetFolder) {
        try {
            ImageCopyUtils.clearTargetDirectory(targetFolder);
        } catch (Exception e) {
            System.err.println("清空目录失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前运行环境信息
     */
    public static void printEnvironmentInfo() {
        System.out.println("=== 环境信息 ===");
        System.out.println("操作系统: " + System.getProperty("os.name"));
        System.out.println("Java版本: " + System.getProperty("java.version"));
        System.out.println("项目根目录: " + ImageCopyUtils.getProjectRoot());
        System.out.println("类路径: " + System.getProperty("java.class.path"));
        System.out.println("===============");
    }

    // 便捷的静态方法，用于常见操作

    /**
     * 快速复制source@2x文件夹到targetFiles/tmp
     */
    public static int copySource2xToTmp() {
        return copyImages("source@2x", "targetFiles/tmp");
    }

    /**
     * 快速复制icons文件夹到targetFiles/icons
     */
    public static int copyIconsToTarget() {
        return copyImages("icons", "targetFiles/icons");
    }

    /**
     * 快速复制images文件夹到targetFiles/images
     */
    public static int copyImagesToTarget() {
        return copyImages("images", "targetFiles/images");
    }
}