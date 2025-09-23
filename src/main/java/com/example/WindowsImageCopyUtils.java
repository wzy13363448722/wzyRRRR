package com.example;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Windows环境专用图片复制工具类
 * 解决Windows环境下可能从target路径读取文件而不是resources路径的问题
 * 
 * 使用方法：
 * WindowsImageCopyUtils.copyFromResources("source@2x", "targetFiles/tmp");
 */
public class WindowsImageCopyUtils {

    /**
     * 从resources路径复制图片到目标目录（Windows环境优化版）
     * 
     * @param resourceFolder resources下的文件夹，如 "source@2x"
     * @param targetFolder 目标文件夹，如 "targetFiles/tmp"
     * @return 复制成功的文件数量
     */
    public static int copyFromResources(String resourceFolder, String targetFolder) {
        try {
            // 创建目标目录
            String projectRoot = System.getProperty("user.dir");
            Path targetPath = Paths.get(projectRoot, targetFolder);
            Files.createDirectories(targetPath);
            
            System.out.println("=== Windows环境资源复制 ===");
            System.out.println("项目根目录: " + projectRoot);
            System.out.println("目标目录: " + targetPath.toAbsolutePath());
            System.out.println("资源文件夹: " + resourceFolder);
            System.out.println("操作系统: " + System.getProperty("os.name"));
            System.out.println("--------------------------------");
            
            // 获取所有可能的图片文件名并尝试复制
            List<String> imageFiles = getAllPossibleImageFiles(resourceFolder);
            int copiedCount = 0;
            
            for (String fileName : imageFiles) {
                if (copyImageFile(resourceFolder, fileName, targetPath)) {
                    copiedCount++;
                }
            }
            
            System.out.println("总共复制了 " + copiedCount + " 个文件");
            return copiedCount;
            
        } catch (Exception e) {
            System.err.println("复制过程发生错误: " + e.getMessage());
            return 0;
        }
    }

    /**
     * 获取所有可能的图片文件名
     * 这个方法会尝试多种方式来发现resources中的图片文件
     */
    private static List<String> getAllPossibleImageFiles(String resourceFolder) {
        Set<String> imageFiles = new HashSet<>();
        
        // 方法1：尝试从已知文件列表
        String[] knownFiles = {
            "sample1.png", "sample2.jpg", "icon@2x.png", "icon.png", 
            "logo.png", "image.jpg", "photo.jpeg", "background.png",
            "button.png", "header.jpg", "footer.png"
        };
        
        ClassLoader classLoader = WindowsImageCopyUtils.class.getClassLoader();
        
        for (String fileName : knownFiles) {
            String resourcePath = resourceFolder + "/" + fileName;
            if (classLoader.getResourceAsStream(resourcePath) != null) {
                imageFiles.add(fileName);
                System.out.println("发现图片文件: " + fileName);
            }
        }
        
        // 方法2：尝试从URL获取目录列表（如果可能）
        try {
            java.net.URL resourceUrl = classLoader.getResource(resourceFolder);
            if (resourceUrl != null && "file".equals(resourceUrl.getProtocol())) {
                String decodedPath = java.net.URLDecoder.decode(resourceUrl.getPath(), "UTF-8");
                
                // Windows路径处理
                if (System.getProperty("os.name").toLowerCase().contains("windows") && 
                    decodedPath.startsWith("/") && decodedPath.contains(":")) {
                    decodedPath = decodedPath.substring(1);
                }
                
                Path sourcePath = Paths.get(decodedPath);
                if (Files.exists(sourcePath) && Files.isDirectory(sourcePath)) {
                    try (DirectoryStream<Path> stream = Files.newDirectoryStream(sourcePath)) {
                        for (Path file : stream) {
                            if (Files.isRegularFile(file)) {
                                String fileName = file.getFileName().toString();
                                if (isImageFile(fileName)) {
                                    imageFiles.add(fileName);
                                    System.out.println("从目录发现图片文件: " + fileName);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("无法从目录列表获取文件: " + e.getMessage());
        }
        
        return new ArrayList<>(imageFiles);
    }

    /**
     * 复制单个图片文件
     */
    private static boolean copyImageFile(String resourceFolder, String fileName, Path targetPath) {
        String resourcePath = resourceFolder + "/" + fileName;
        
        // 尝试多个ClassLoader
        ClassLoader[] classLoaders = {
            WindowsImageCopyUtils.class.getClassLoader(),
            Thread.currentThread().getContextClassLoader(),
            ClassLoader.getSystemClassLoader()
        };
        
        for (int i = 0; i < classLoaders.length; i++) {
            ClassLoader classLoader = classLoaders[i];
            if (classLoader == null) continue;
            
            try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
                if (inputStream != null) {
                    Path targetFile = targetPath.resolve(fileName);
                    
                    try (OutputStream outputStream = Files.newOutputStream(targetFile,
                            StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                        
                        copyStream(inputStream, outputStream);
                        System.out.println("复制成功: " + fileName + " (使用ClassLoader " + (i + 1) + ")");
                        return true;
                    }
                }
            } catch (Exception e) {
                System.out.println("ClassLoader " + (i + 1) + " 复制 " + fileName + " 失败: " + e.getMessage());
            }
        }
        
        System.out.println("无法复制文件: " + fileName);
        return false;
    }

    /**
     * 复制指定的单个文件
     */
    public static boolean copySingleFile(String resourcePath, String targetFolder, String targetFileName) {
        try {
            String projectRoot = System.getProperty("user.dir");
            Path targetPath = Paths.get(projectRoot, targetFolder);
            Files.createDirectories(targetPath);
            
            Path targetFile = targetPath.resolve(targetFileName);
            
            ClassLoader[] classLoaders = {
                WindowsImageCopyUtils.class.getClassLoader(),
                Thread.currentThread().getContextClassLoader(),
                ClassLoader.getSystemClassLoader()
            };
            
            for (ClassLoader classLoader : classLoaders) {
                if (classLoader == null) continue;
                
                try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
                    if (inputStream != null) {
                        try (OutputStream outputStream = Files.newOutputStream(targetFile,
                                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                            
                            copyStream(inputStream, outputStream);
                            System.out.println("单个文件复制成功: " + resourcePath + " -> " + targetFile);
                            return true;
                        }
                    }
                }
            }
            
            System.out.println("无法找到资源文件: " + resourcePath);
            return false;
            
        } catch (Exception e) {
            System.err.println("单个文件复制失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 验证资源文件是否存在
     */
    public static boolean verifyResourceExists(String resourcePath) {
        ClassLoader[] classLoaders = {
            WindowsImageCopyUtils.class.getClassLoader(),
            Thread.currentThread().getContextClassLoader(),
            ClassLoader.getSystemClassLoader()
        };
        
        for (ClassLoader classLoader : classLoaders) {
            if (classLoader == null) continue;
            
            try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
                if (inputStream != null) {
                    System.out.println("资源文件存在: " + resourcePath);
                    return true;
                }
            } catch (Exception e) {
                // 继续尝试下一个ClassLoader
            }
        }
        
        System.out.println("资源文件不存在: " + resourcePath);
        return false;
    }

    /**
     * 列出指定资源文件夹中的所有可用图片
     */
    public static List<String> listAvailableImages(String resourceFolder) {
        List<String> availableImages = new ArrayList<>();
        
        String[] possibleFiles = {
            "sample1.png", "sample2.jpg", "icon@2x.png", "icon.png", 
            "logo.png", "image.jpg", "photo.jpeg", "background.png"
        };
        
        for (String fileName : possibleFiles) {
            String resourcePath = resourceFolder + "/" + fileName;
            if (verifyResourceExists(resourcePath)) {
                availableImages.add(fileName);
            }
        }
        
        return availableImages;
    }

    /**
     * 检查是否为图片文件
     */
    private static boolean isImageFile(String fileName) {
        if (fileName == null) return false;
        
        String lowerName = fileName.toLowerCase();
        return lowerName.endsWith(".png") || 
               lowerName.endsWith(".jpg") || 
               lowerName.endsWith(".jpeg") || 
               lowerName.endsWith(".gif") || 
               lowerName.endsWith(".bmp") || 
               lowerName.endsWith(".webp") || 
               lowerName.endsWith(".svg");
    }

    /**
     * 复制输入流到输出流
     */
    private static void copyStream(InputStream inputStream, OutputStream outputStream) throws IOException {
        byte[] buffer = new byte[8192];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }
    }

    /**
     * 简化的使用方法 - 推荐在Windows环境使用
     */
    public static void copyImages(String sourceFolder, String targetFolder) {
        System.out.println("开始复制图片...");
        int count = copyFromResources(sourceFolder, targetFolder);
        
        if (count > 0) {
            System.out.println("复制完成！共复制 " + count + " 个图片文件");
        } else {
            System.out.println("没有复制任何文件，请检查资源路径是否正确");
        }
    }
}