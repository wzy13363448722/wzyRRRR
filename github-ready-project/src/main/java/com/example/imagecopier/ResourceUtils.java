package com.example.imagecopier;

import java.io.*;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * 资源文件读取工具类
 * 提供多种方式读取resources目录下的文件，确保在jar包中也能正确读取
 */
public class ResourceUtils {

    /**
     * 方法1：使用ClassLoader.getResourceAsStream() - 推荐方式
     * 这是最可靠的方法，在jar包中也能正常工作
     */
    public static String readResourceAsString(String resourcePath) throws IOException {
        // 获取当前类的ClassLoader
        ClassLoader classLoader = ResourceUtils.class.getClassLoader();
        
        // 使用ClassLoader获取资源输入流
        try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new FileNotFoundException("Resource not found: " + resourcePath);
            }
            
            // 将InputStream转换为String
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    /**
     * 方法2：使用Class.getResourceAsStream()
     * 也是推荐的方法，与ClassLoader方式类似
     */
    public static String readResourceAsStringByClass(String resourcePath) throws IOException {
        // 注意：使用Class.getResourceAsStream时，路径需要以"/"开头
        if (!resourcePath.startsWith("/")) {
            resourcePath = "/" + resourcePath;
        }
        
        try (InputStream inputStream = ResourceUtils.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new FileNotFoundException("Resource not found: " + resourcePath);
            }
            
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        }
    }

    /**
     * 方法3：读取Properties文件
     * 专门用于读取.properties配置文件
     */
    public static Properties loadProperties(String propertiesPath) throws IOException {
        Properties properties = new Properties();
        ClassLoader classLoader = ResourceUtils.class.getClassLoader();
        
        try (InputStream inputStream = classLoader.getResourceAsStream(propertiesPath)) {
            if (inputStream == null) {
                throw new FileNotFoundException("Properties file not found: " + propertiesPath);
            }
            properties.load(inputStream);
        }
        
        return properties;
    }

    /**
     * 方法4：获取资源URL（谨慎使用）
     * 在jar包中可能无法正常工作，因为jar包内的资源不是文件系统中的文件
     */
    public static URL getResourceURL(String resourcePath) {
        ClassLoader classLoader = ResourceUtils.class.getClassLoader();
        return classLoader.getResource(resourcePath);
    }

    /**
     * 错误示例：直接使用文件路径读取（不推荐）
     * 这种方法在开发环境中可能工作，但在jar包中会失败
     */
    @Deprecated
    public static String readFileDirectly(String filePath) throws IOException {
        // 这种方法在jar包中会失败！
        Path path = Paths.get("src/main/resources/" + filePath);
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    /**
     * 检查资源是否存在
     */
    public static boolean resourceExists(String resourcePath) {
        ClassLoader classLoader = ResourceUtils.class.getClassLoader();
        return classLoader.getResource(resourcePath) != null;
    }

    /**
     * 获取资源的输入流，供外部使用
     */
    public static InputStream getResourceAsStream(String resourcePath) {
        ClassLoader classLoader = ResourceUtils.class.getClassLoader();
        return classLoader.getResourceAsStream(resourcePath);
    }
}