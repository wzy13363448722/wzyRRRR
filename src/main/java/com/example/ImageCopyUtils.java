package com.example;

import java.io.*;
import java.net.JarURLConnection;
import java.net.URL;
import java.nio.file.*;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 图片复制工具类
 * 用于从resources目录下复制图片文件到项目外部目录
 * 支持开发环境和jar包环境
 */
public class ImageCopyUtils {

    /**
     * 复制resources下指定文件夹的所有图片到目标目录
     * 
     * @param resourceFolder resources下的文件夹路径，如 "source@2x"
     * @param targetFolder 目标文件夹，如 "targetFiles/tmp"
     * @throws IOException 复制过程中的IO异常
     */
    public static void copyImagesFromResources(String resourceFolder, String targetFolder) throws IOException {
        // 获取项目根目录
        String projectRoot = System.getProperty("user.dir");
        Path targetPath = Paths.get(projectRoot, targetFolder);
        
        // 创建目标目录
        Files.createDirectories(targetPath);
        
        System.out.println("项目根目录: " + projectRoot);
        System.out.println("目标目录: " + targetPath.toAbsolutePath());
        System.out.println("资源文件夹: " + resourceFolder);
        System.out.println("----------------------------------------");
        
        ClassLoader classLoader = ImageCopyUtils.class.getClassLoader();
        URL resourceUrl = classLoader.getResource(resourceFolder);
        
        if (resourceUrl == null) {
            throw new IOException("资源文件夹不存在: " + resourceFolder);
        }
        
        String protocol = resourceUrl.getProtocol();
        System.out.println("资源URL协议: " + protocol);
        System.out.println("资源URL: " + resourceUrl);
        
        if ("file".equals(protocol)) {
            // 开发环境：直接从文件系统复制
            copyFromFileSystem(resourceUrl, targetPath);
        } else if ("jar".equals(protocol)) {
            // jar包环境：从jar包中复制
            copyFromJar(resourceUrl, resourceFolder, targetPath);
        } else {
            throw new IOException("不支持的资源协议: " + protocol);
        }
    }

    /**
     * 从文件系统复制文件（开发环境）
     */
    private static void copyFromFileSystem(URL resourceUrl, Path targetPath) throws IOException {
        System.out.println("从文件系统复制文件...");
        Path sourcePath = Paths.get(resourceUrl.getPath());
        
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(sourcePath)) {
            for (Path file : stream) {
                if (Files.isRegularFile(file) && isImageFile(file.getFileName().toString())) {
                    Path targetFile = targetPath.resolve(file.getFileName());
                    Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("复制文件: " + file.getFileName() + " -> " + targetFile);
                }
            }
        }
    }

    /**
     * 从jar包复制文件（生产环境）
     */
    private static void copyFromJar(URL resourceUrl, String resourceFolder, Path targetPath) throws IOException {
        System.out.println("从jar包复制文件...");
        
        try {
            JarURLConnection jarConnection = (JarURLConnection) resourceUrl.openConnection();
            JarFile jarFile = jarConnection.getJarFile();
            
            Enumeration<JarEntry> entries = jarFile.entries();
            String folderPrefix = resourceFolder + "/";
            
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName();
                
                // 检查是否在目标文件夹内且是图片文件
                if (entryName.startsWith(folderPrefix) && !entry.isDirectory()) {
                    String fileName = entryName.substring(folderPrefix.length());
                    
                    // 跳过子目录中的文件，只处理直接在目标文件夹下的文件
                    if (!fileName.contains("/") && isImageFile(fileName)) {
                        Path targetFile = targetPath.resolve(fileName);
                        
                        try (InputStream inputStream = jarFile.getInputStream(entry);
                             OutputStream outputStream = Files.newOutputStream(targetFile)) {
                            
                            copyStream(inputStream, outputStream);
                            System.out.println("复制文件: " + fileName + " -> " + targetFile);
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new IOException("从jar包复制文件失败", e);
        }
    }

    /**
     * 通用方法：复制单个资源文件
     * 
     * @param resourcePath 资源路径，如 "source@2x/icon.png"
     * @param targetFile 目标文件路径
     * @throws IOException 复制过程中的IO异常
     */
    public static void copySingleImageFromResources(String resourcePath, Path targetFile) throws IOException {
        ClassLoader classLoader = ImageCopyUtils.class.getClassLoader();
        
        try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IOException("资源文件不存在: " + resourcePath);
            }
            
            // 确保目标目录存在
            Files.createDirectories(targetFile.getParent());
            
            try (OutputStream outputStream = Files.newOutputStream(targetFile, 
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                copyStream(inputStream, outputStream);
                System.out.println("复制单个文件: " + resourcePath + " -> " + targetFile);
            }
        }
    }

    /**
     * 列出resources下指定文件夹中的所有图片文件
     */
    public static List<String> listImagesInResourceFolder(String resourceFolder) throws IOException {
        List<String> imageFiles = new ArrayList<>();
        ClassLoader classLoader = ImageCopyUtils.class.getClassLoader();
        URL resourceUrl = classLoader.getResource(resourceFolder);
        
        if (resourceUrl == null) {
            return imageFiles;
        }
        
        String protocol = resourceUrl.getProtocol();
        
        if ("file".equals(protocol)) {
            // 开发环境
            Path sourcePath = Paths.get(resourceUrl.getPath());
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(sourcePath)) {
                for (Path file : stream) {
                    if (Files.isRegularFile(file) && isImageFile(file.getFileName().toString())) {
                        imageFiles.add(file.getFileName().toString());
                    }
                }
            }
        } else if ("jar".equals(protocol)) {
            // jar包环境
            try {
                JarURLConnection jarConnection = (JarURLConnection) resourceUrl.openConnection();
                JarFile jarFile = jarConnection.getJarFile();
                
                Enumeration<JarEntry> entries = jarFile.entries();
                String folderPrefix = resourceFolder + "/";
                
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String entryName = entry.getName();
                    
                    if (entryName.startsWith(folderPrefix) && !entry.isDirectory()) {
                        String fileName = entryName.substring(folderPrefix.length());
                        if (!fileName.contains("/") && isImageFile(fileName)) {
                            imageFiles.add(fileName);
                        }
                    }
                }
            } catch (Exception e) {
                throw new IOException("列出jar包中的图片文件失败", e);
            }
        }
        
        Collections.sort(imageFiles);
        return imageFiles;
    }

    /**
     * 检查文件是否为图片文件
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
     * 清空目标目录
     */
    public static void clearTargetDirectory(String targetFolder) throws IOException {
        String projectRoot = System.getProperty("user.dir");
        Path targetPath = Paths.get(projectRoot, targetFolder);
        
        if (Files.exists(targetPath)) {
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(targetPath)) {
                for (Path file : stream) {
                    if (Files.isRegularFile(file)) {
                        Files.delete(file);
                        System.out.println("删除文件: " + file);
                    }
                }
            }
        }
    }

    /**
     * 获取项目根目录
     */
    public static String getProjectRoot() {
        return System.getProperty("user.dir");
    }
}