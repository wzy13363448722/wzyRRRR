package com.example.imagecopier;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

import java.util.List;

/**
 * ResourceImageCopier的单元测试
 */
public class ResourceImageCopierTest {
    
    @Before
    public void setUp() {
        // 测试前的设置
    }
    
    @Test
    public void testImageExists_WithNonExistentFile() {
        // 测试不存在的文件
        boolean exists = ResourceImageCopier.imageExists("non-existent-file.png");
        assertFalse("不存在的文件应该返回false", exists);
    }
    
    @Test
    public void testListImages_WithEmptyFolder() {
        // 测试空文件夹或不存在的文件夹
        List<String> images = ResourceImageCopier.listImages("non-existent-folder");
        assertNotNull("返回的列表不应该为null", images);
        assertTrue("空文件夹应该返回空列表", images.isEmpty());
    }
    
    @Test
    public void testCopyImages_WithInvalidSource() {
        // 测试无效的源文件夹
        int count = ResourceImageCopier.copyImages("invalid-source", "test-output");
        assertEquals("无效源文件夹应该返回0", 0, count);
    }
    
    @Test
    public void testCopyImagesWithWindowsOptimization_WithInvalidSource() {
        // 测试Windows优化方法与无效源
        int count = ResourceImageCopier.copyImagesWithWindowsOptimization("invalid-source", "test-output");
        assertEquals("无效源文件夹应该返回0", 0, count);
    }
    
    @Test
    public void testCopySingleImage_WithInvalidFile() {
        // 测试复制不存在的单个文件
        boolean success = ResourceImageCopier.copySingleImage("invalid/file.png", "test-output", "test.png");
        assertFalse("复制不存在的文件应该返回false", success);
    }
    
    @Test
    public void testPrintEnvironmentInfo() {
        // 测试环境信息打印（不会抛出异常）
        try {
            ResourceImageCopier.printEnvironmentInfo();
            // 如果没有异常，测试通过
            assertTrue("环境信息打印应该成功", true);
        } catch (Exception e) {
            fail("环境信息打印不应该抛出异常: " + e.getMessage());
        }
    }
    
    @Test
    public void testCopySpecificImages_WithEmptyArray() {
        // 测试复制空的图片数组
        int count = ResourceImageCopier.copySpecificImages("source", "target");
        assertEquals("复制空数组应该返回0", 0, count);
    }
    
    @Test
    public void testCopySource2xToTmp() {
        // 测试快捷方法
        int count = ResourceImageCopier.copySource2xToTmp();
        assertTrue("快捷方法应该返回非负数", count >= 0);
    }
    
    // 如果您有实际的测试资源文件，可以添加更多具体的测试
    /*
    @Test
    public void testCopyImages_WithRealResources() {
        // 假设您在src/test/resources中有测试图片
        int count = ResourceImageCopier.copyImages("test-images", "target/test-output");
        assertTrue("应该复制至少1个文件", count > 0);
    }
    
    @Test
    public void testImageExists_WithRealFile() {
        // 测试真实存在的文件
        boolean exists = ResourceImageCopier.imageExists("test-images/test.png");
        assertTrue("测试图片应该存在", exists);
    }
    */
}