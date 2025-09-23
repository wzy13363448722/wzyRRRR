package com.example.imagecopier;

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
 * 图片复制工具类
 * 用于从resources目录下复制图片文件到项目外部目录
 * 支持开发环境和jar包环境，特别优化了Windows环境兼容性
 * 
 * 使用方法：
 * - 通用方法：ImageCopyUtils.copyImagesFromResources("source@2x", "targetFiles/tmp")
 * - Windows优化：ImageCopyUtils.copyImagesWithWindowsOptimization("source@2x", "targetFiles/tmp")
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
     * Windows环境优化的图片复制方法
     * 解决Windows环境下可能从target路径读取文件的问题
     * 
     * @param resourceFolder resources下的文件夹路径，如 "source@2x"
     * @param targetFolder 目标文件夹，如 "targetFiles/tmp"
     * @return 复制成功的文件数量
     */
    public static int copyImagesWithWindowsOptimization(String resourceFolder, String targetFolder) {
        try {
            // 创建目标目录
            String projectRoot = System.getProperty("user.dir");
            Path targetPath = Paths.get(projectRoot, targetFolder);
            Files.createDirectories(targetPath);
            
            System.out.println("=== Windows优化图片复制 ===");
            System.out.println("项目根目录: " + projectRoot);
            System.out.println("目标目录: " + targetPath.toAbsolutePath());
            System.out.println("资源文件夹: " + resourceFolder);
            System.out.println("操作系统: " + System.getProperty("os.name"));
            System.out.println("--------------------------------");
            
            // 获取所有可能的图片文件并尝试复制
            List<String> imageFiles = discoverImageFiles(resourceFolder);
            int copiedCount = 0;
            
            for (String fileName : imageFiles) {
                if (copyImageFileWithMultipleClassLoaders(resourceFolder, fileName, targetPath)) {
                    copiedCount++;
                }
            }
            
            System.out.println("Windows优化复制完成，总共复制了 " + copiedCount + " 个文件");
            return copiedCount;
            
        } catch (Exception e) {
            System.err.println("Windows优化复制过程发生错误: " + e.getMessage());
            return 0;
        }
    }

    /**
     * 发现资源文件夹中的所有图片文件
     * 使用多种策略确保在Windows环境下也能正确发现文件
     */
    private static List<String> discoverImageFiles(String resourceFolder) {
        Set<String> imageFiles = new HashSet<>();
        
        // 策略1：尝试从预定义的常见文件名列表
        String[] knownFiles = {
            "sample1.png", "sample2.jpg", "icon@2x.png", "icon.png", 
            "logo.png", "image.jpg", "photo.jpeg", "background.png",
            "button.png", "header.jpg", "footer.png", "banner.png"
        };
        
        ClassLoader[] classLoaders = getMultipleClassLoaders();
        
        for (String fileName : knownFiles) {
            String resourcePath = resourceFolder + "/" + fileName;
            for (ClassLoader classLoader : classLoaders) {
                if (classLoader != null) {
                    try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
                        if (inputStream != null) {
                            imageFiles.add(fileName);
                            System.out.println("发现图片文件: " + fileName);
                            break; // 找到就跳出ClassLoader循环
                        }
                    } catch (Exception e) {
                        // 继续尝试下一个ClassLoader
                    }
                }
            }
        }
        
        // 策略2：尝试从URL获取目录列表（开发环境）
        try {
            ClassLoader classLoader = ImageCopyUtils.class.getClassLoader();
            URL resourceUrl = classLoader.getResource(resourceFolder);
            if (resourceUrl != null && "file".equals(resourceUrl.getProtocol())) {
                String decodedPath = URLDecoder.decode(resourceUrl.getPath(), StandardCharsets.UTF_8.name());
                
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
     * 使用多个ClassLoader复制图片文件
     * 这是Windows环境的核心优化策略
     */
    private static boolean copyImageFileWithMultipleClassLoaders(String resourceFolder, String fileName, Path targetPath) {
        String resourcePath = resourceFolder + "/" + fileName;
        ClassLoader[] classLoaders = getMultipleClassLoaders();
        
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
     * 获取多个ClassLoader用于资源加载
     * Windows环境下的核心策略
     */
    private static ClassLoader[] getMultipleClassLoaders() {
        return new ClassLoader[]{
            ImageCopyUtils.class.getClassLoader(),           // 当前类加载器
            Thread.currentThread().getContextClassLoader(), // 线程上下文类加载器
            ClassLoader.getSystemClassLoader()              // 系统类加载器
        };
    }

    /**
     * 强制复制单个文件，使用多ClassLoader策略
     * 专门解决Windows环境问题
     * 
     * @param resourcePath 资源路径，如 "source@2x/icon.png"
     * @param targetFile 目标文件路径
     * @return 是否复制成功
     */
    public static boolean forceCopySingleImageFromResources(String resourcePath, Path targetFile) {
        try {
            // 确保目标目录存在
            Files.createDirectories(targetFile.getParent());
            
            ClassLoader[] classLoaders = getMultipleClassLoaders();
            
            for (int i = 0; i < classLoaders.length; i++) {
                ClassLoader classLoader = classLoaders[i];
                if (classLoader == null) continue;
                
                try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
                    if (inputStream != null) {
                        try (OutputStream outputStream = Files.newOutputStream(targetFile,
                                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                            copyStream(inputStream, outputStream);
                            System.out.println("强制复制成功: " + resourcePath + " -> " + targetFile + " (ClassLoader " + (i + 1) + ")");
                            return true;
                        }
                    }
                }
            }
            
            System.out.println("无法找到资源: " + resourcePath);
            return false;
            
        } catch (Exception e) {
            System.err.println("强制复制失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 验证资源文件是否存在（使用多ClassLoader策略）
     */
    public static boolean verifyResourceExists(String resourcePath) {
        ClassLoader[] classLoaders = getMultipleClassLoaders();
        
        for (ClassLoader classLoader : classLoaders) {
            if (classLoader == null) continue;
            
            try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
                if (inputStream != null) {
                    return true;
                }
            } catch (Exception e) {
                // 继续尝试下一个ClassLoader
            }
        }
        
        return false;
    }

    /**
     * 智能复制方法 - 自动选择最佳策略
     * 推荐使用此方法，会根据环境自动优化
     */
    public static int smartCopyImages(String resourceFolder, String targetFolder) {
        String osName = System.getProperty("os.name").toLowerCase();
        
        if (osName.contains("windows")) {
            System.out.println("检测到Windows环境，使用优化策略");
            return copyImagesWithWindowsOptimization(resourceFolder, targetFolder);
        } else {
            System.out.println("使用标准复制策略");
            try {
                copyImagesFromResources(resourceFolder, targetFolder);
                // 由于原方法没有返回值，这里尝试计算复制的文件数
                List<String> images = listImagesInResourceFolder(resourceFolder);
                return images.size();
            } catch (IOException e) {
                System.err.println("标准复制策略失败: " + e.getMessage());
                return 0;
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