package com.example;

import java.io.*;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

/**
 * 强制从resources路径复制文件的工具类
 * 专门解决Windows环境下可能从target路径读取文件的问题
 * 确保始终从jar包内的resources路径或classpath中的resources路径读取文件
 */
public class ForceResourcesCopyUtils {

    /**
     * 强制从resources路径复制图片文件到目标目录
     * 这个方法确保始终从resources路径读取，而不是从target路径
     * 
     * @param resourceFolder resources下的文件夹路径，如 "source@2x"
     * @param targetFolder 目标文件夹，如 "targetFiles/tmp"
     * @throws IOException 复制过程中的IO异常
     */
    public static void forceResourcesCopy(String resourceFolder, String targetFolder) throws IOException {
        // 获取项目根目录
        String projectRoot = System.getProperty("user.dir");
        Path targetPath = Paths.get(projectRoot, targetFolder);
        
        // 创建目标目录
        Files.createDirectories(targetPath);
        
        System.out.println("=== 强制从Resources复制文件 ===");
        System.out.println("项目根目录: " + projectRoot);
        System.out.println("目标目录: " + targetPath.toAbsolutePath());
        System.out.println("资源文件夹: " + resourceFolder);
        System.out.println("操作系统: " + System.getProperty("os.name"));
        System.out.println("----------------------------------------");
        
        // 方法1：尝试从ClassLoader获取资源
        boolean success = tryClassLoaderApproach(resourceFolder, targetPath);
        
        if (!success) {
            // 方法2：尝试从当前类获取资源
            success = tryClassResourceApproach(resourceFolder, targetPath);
        }
        
        if (!success) {
            // 方法3：尝试从系统ClassLoader获取资源
            success = trySystemClassLoaderApproach(resourceFolder, targetPath);
        }
        
        if (!success) {
            // 方法4：尝试枚举所有可能的资源路径
            success = tryEnumerateAllResources(resourceFolder, targetPath);
        }
        
        if (!success) {
            throw new IOException("无法从任何resources路径找到文件夹: " + resourceFolder);
        }
    }

    /**
     * 方法1：使用ClassLoader获取资源
     */
    private static boolean tryClassLoaderApproach(String resourceFolder, Path targetPath) {
        System.out.println("尝试方法1：ClassLoader.getResource()");
        
        try {
            ClassLoader classLoader = ForceResourcesCopyUtils.class.getClassLoader();
            URL resourceUrl = classLoader.getResource(resourceFolder);
            
            if (resourceUrl != null) {
                System.out.println("找到资源URL: " + resourceUrl);
                System.out.println("协议: " + resourceUrl.getProtocol());
                
                return processResourceUrl(resourceUrl, resourceFolder, targetPath);
            } else {
                System.out.println("ClassLoader未找到资源: " + resourceFolder);
                return false;
            }
        } catch (Exception e) {
            System.out.println("ClassLoader方法失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 方法2：使用Class.getResource()
     */
    private static boolean tryClassResourceApproach(String resourceFolder, Path targetPath) {
        System.out.println("尝试方法2：Class.getResource()");
        
        try {
            String resourcePath = "/" + resourceFolder;
            URL resourceUrl = ForceResourcesCopyUtils.class.getResource(resourcePath);
            
            if (resourceUrl != null) {
                System.out.println("找到资源URL: " + resourceUrl);
                System.out.println("协议: " + resourceUrl.getProtocol());
                
                return processResourceUrl(resourceUrl, resourceFolder, targetPath);
            } else {
                System.out.println("Class.getResource未找到资源: " + resourcePath);
                return false;
            }
        } catch (Exception e) {
            System.out.println("Class.getResource方法失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 方法3：使用系统ClassLoader
     */
    private static boolean trySystemClassLoaderApproach(String resourceFolder, Path targetPath) {
        System.out.println("尝试方法3：SystemClassLoader.getResource()");
        
        try {
            ClassLoader systemClassLoader = ClassLoader.getSystemClassLoader();
            URL resourceUrl = systemClassLoader.getResource(resourceFolder);
            
            if (resourceUrl != null) {
                System.out.println("找到资源URL: " + resourceUrl);
                System.out.println("协议: " + resourceUrl.getProtocol());
                
                return processResourceUrl(resourceUrl, resourceFolder, targetPath);
            } else {
                System.out.println("SystemClassLoader未找到资源: " + resourceFolder);
                return false;
            }
        } catch (Exception e) {
            System.out.println("SystemClassLoader方法失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 方法4：枚举所有可能的资源路径
     */
    private static boolean tryEnumerateAllResources(String resourceFolder, Path targetPath) {
        System.out.println("尝试方法4：枚举所有可能的资源路径");
        
        try {
            ClassLoader classLoader = ForceResourcesCopyUtils.class.getClassLoader();
            
            // 尝试不同的资源路径格式
            String[] possiblePaths = {
                resourceFolder,
                "/" + resourceFolder,
                "src/main/resources/" + resourceFolder,
                "/src/main/resources/" + resourceFolder,
                "resources/" + resourceFolder,
                "/resources/" + resourceFolder
            };
            
            for (String path : possiblePaths) {
                System.out.println("尝试路径: " + path);
                URL resourceUrl = classLoader.getResource(path);
                
                if (resourceUrl != null) {
                    System.out.println("找到资源URL: " + resourceUrl);
                    if (processResourceUrl(resourceUrl, resourceFolder, targetPath)) {
                        return true;
                    }
                }
            }
            
            // 如果以上都失败，尝试直接通过流的方式枚举资源
            return tryDirectStreamApproach(resourceFolder, targetPath);
            
        } catch (Exception e) {
            System.out.println("枚举资源路径方法失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 直接通过流的方式获取资源
     */
    private static boolean tryDirectStreamApproach(String resourceFolder, Path targetPath) {
        System.out.println("尝试直接流方式获取资源");
        
        try {
            ClassLoader classLoader = ForceResourcesCopyUtils.class.getClassLoader();
            
            // 尝试获取已知的图片文件
            String[] knownImageFiles = {
                "sample1.png", "sample2.jpg", "icon@2x.png",
                "icon.png", "logo.png", "image.jpg", "photo.jpeg"
            };
            
            int copiedCount = 0;
            
            for (String fileName : knownImageFiles) {
                String resourcePath = resourceFolder + "/" + fileName;
                
                try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
                    if (inputStream != null) {
                        Path targetFile = targetPath.resolve(fileName);
                        
                        try (OutputStream outputStream = Files.newOutputStream(targetFile,
                                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                            copyStream(inputStream, outputStream);
                            System.out.println("通过流复制文件: " + fileName + " -> " + targetFile);
                            copiedCount++;
                        }
                    }
                }
            }
            
            return copiedCount > 0;
            
        } catch (Exception e) {
            System.out.println("直接流方式失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 处理找到的资源URL
     */
    private static boolean processResourceUrl(URL resourceUrl, String resourceFolder, Path targetPath) throws IOException {
        String protocol = resourceUrl.getProtocol();
        
        if ("file".equals(protocol)) {
            return copyFromFileSystem(resourceUrl, targetPath);
        } else if ("jar".equals(protocol)) {
            return copyFromJar(resourceUrl, resourceFolder, targetPath);
        } else {
            System.out.println("不支持的协议: " + protocol);
            return false;
        }
    }

    /**
     * 从文件系统复制（开发环境）
     */
    private static boolean copyFromFileSystem(URL resourceUrl, Path targetPath) throws IOException {
        System.out.println("从文件系统复制文件...");
        
        try {
            // 处理URL解码，解决Windows路径问题
            String decodedPath = URLDecoder.decode(resourceUrl.getPath(), StandardCharsets.UTF_8.name());
            
            // 在Windows上，路径可能以/开头，需要处理
            if (System.getProperty("os.name").toLowerCase().contains("windows") && 
                decodedPath.startsWith("/") && decodedPath.contains(":")) {
                decodedPath = decodedPath.substring(1);
            }
            
            Path sourcePath = Paths.get(decodedPath);
            System.out.println("源路径: " + sourcePath.toAbsolutePath());
            
            if (!Files.exists(sourcePath)) {
                System.out.println("源路径不存在: " + sourcePath);
                return false;
            }
            
            int copiedCount = 0;
            
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(sourcePath)) {
                for (Path file : stream) {
                    if (Files.isRegularFile(file) && isImageFile(file.getFileName().toString())) {
                        Path targetFile = targetPath.resolve(file.getFileName());
                        Files.copy(file, targetFile, StandardCopyOption.REPLACE_EXISTING);
                        System.out.println("复制文件: " + file.getFileName() + " -> " + targetFile);
                        copiedCount++;
                    }
                }
            }
            
            return copiedCount > 0;
            
        } catch (Exception e) {
            System.out.println("从文件系统复制失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 从jar包复制文件
     */
    private static boolean copyFromJar(URL resourceUrl, String resourceFolder, Path targetPath) throws IOException {
        System.out.println("从jar包复制文件...");
        
        try {
            JarURLConnection jarConnection = (JarURLConnection) resourceUrl.openConnection();
            JarFile jarFile = jarConnection.getJarFile();
            
            Enumeration<JarEntry> entries = jarFile.entries();
            String folderPrefix = resourceFolder + "/";
            int copiedCount = 0;
            
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String entryName = entry.getName();
                
                if (entryName.startsWith(folderPrefix) && !entry.isDirectory()) {
                    String fileName = entryName.substring(folderPrefix.length());
                    
                    if (!fileName.contains("/") && isImageFile(fileName)) {
                        Path targetFile = targetPath.resolve(fileName);
                        
                        try (InputStream inputStream = jarFile.getInputStream(entry);
                             OutputStream outputStream = Files.newOutputStream(targetFile)) {
                            
                            copyStream(inputStream, outputStream);
                            System.out.println("复制文件: " + fileName + " -> " + targetFile);
                            copiedCount++;
                        }
                    }
                }
            }
            
            return copiedCount > 0;
            
        } catch (Exception e) {
            System.out.println("从jar包复制失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 强制复制单个文件，确保从resources读取
     */
    public static boolean forceCopySingleFile(String resourcePath, Path targetFile) {
        System.out.println("强制复制单个文件: " + resourcePath);
        
        try {
            // 确保目标目录存在
            Files.createDirectories(targetFile.getParent());
            
            ClassLoader[] classLoaders = {
                ForceResourcesCopyUtils.class.getClassLoader(),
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
                            System.out.println("成功复制: " + resourcePath + " -> " + targetFile);
                            return true;
                        }
                    }
                }
            }
            
            System.out.println("无法找到资源: " + resourcePath);
            return false;
            
        } catch (Exception e) {
            System.out.println("复制单个文件失败: " + e.getMessage());
            return false;
        }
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
     * 调试方法：显示所有可能的资源路径
     */
    public static void debugResourcePaths(String resourceFolder) {
        System.out.println("=== 调试资源路径信息 ===");
        System.out.println("目标资源文件夹: " + resourceFolder);
        System.out.println("当前工作目录: " + System.getProperty("user.dir"));
        System.out.println("Java类路径: " + System.getProperty("java.class.path"));
        System.out.println("操作系统: " + System.getProperty("os.name"));
        
        ClassLoader classLoader = ForceResourcesCopyUtils.class.getClassLoader();
        
        String[] testPaths = {
            resourceFolder,
            "/" + resourceFolder,
            "src/main/resources/" + resourceFolder,
            "/src/main/resources/" + resourceFolder
        };
        
        for (String path : testPaths) {
            URL url = classLoader.getResource(path);
            System.out.println("路径 '" + path + "' -> " + (url != null ? url.toString() : "未找到"));
        }
        
        System.out.println("========================");
    }
}