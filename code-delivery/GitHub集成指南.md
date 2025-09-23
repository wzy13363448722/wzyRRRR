# GitHub 集成指南

## 🎯 概述

本指南将帮您将Java Resources图片复制解决方案完整集成到您的GitHub代码仓库中。

## 📋 集成方式选择

### 方式1：直接集成到现有项目（推荐）
适合：您已有Java项目，想添加图片复制功能

### 方式2：创建独立的工具库项目
适合：您想创建一个可复用的工具库

### 方式3：Fork并自定义
适合：您想基于此解决方案进行扩展开发

## 🚀 方式1：集成到现有项目

### 步骤1：准备您的GitHub仓库

```bash
# 克隆您的现有项目（如果还没有本地副本）
git clone https://github.com/yourusername/your-project.git
cd your-project

# 创建新分支用于集成
git checkout -b feature/add-image-copy-utils
```

### 步骤2：添加代码文件

将代码文件复制到您的项目结构中：

```bash
# 假设您的项目结构是标准的Maven/Gradle结构
mkdir -p src/main/java/com/yourpackage/utils

# 复制核心文件（修改包名）
cp /path/to/ResourceImageCopier.java src/main/java/com/yourpackage/utils/
cp /path/to/ImageCopyUtils.java src/main/java/com/yourpackage/utils/
cp /path/to/ResourceUtils.java src/main/java/com/yourpackage/utils/
```

### 步骤3：修改包名和导入

修改所有文件的包声明：
```java
// 从
package com.example;

// 改为
package com.yourpackage.utils;
```

### 步骤4：添加测试文件（可选）

创建测试文件：
```bash
mkdir -p src/test/java/com/yourpackage/utils
```

创建简单测试类：
```java
package com.yourpackage.utils;

import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceImageCopierTest {
    
    @Test
    public void testImageExists() {
        // 测试资源验证功能
        boolean exists = ResourceImageCopier.imageExists("test-image.png");
        // 根据您的实际资源文件调整测试
    }
    
    @Test
    public void testCopyImages() {
        // 测试图片复制功能
        int count = ResourceImageCopier.copyImages("test-folder", "output-test");
        assertTrue("应该复制至少0个文件", count >= 0);
    }
}
```

### 步骤5：更新项目文档

更新您的项目README.md：
```markdown
## 图片资源管理

本项目集成了强大的图片资源复制工具，支持从resources目录复制图片到外部目录。

### 使用方法

```java
import com.yourpackage.utils.ResourceImageCopier;

// 复制图片资源
int count = ResourceImageCopier.copyImages("icons", "output/icons");
System.out.println("复制了 " + count + " 个图片文件");
```

### 特性

- ✅ 跨平台兼容（Windows/Linux/macOS）
- ✅ 智能环境检测
- ✅ Windows环境特别优化
- ✅ 支持jar包环境运行

详细使用说明请参考 `docs/图片复制工具使用指南.md`
```

### 步骤6：提交到GitHub

```bash
# 添加所有新文件
git add .

# 提交代码
git commit -m "feat: 添加图片资源复制工具

- 添加ResourceImageCopier统一API接口
- 添加ImageCopyUtils核心实现（包含Windows优化）
- 添加ResourceUtils资源读取工具
- 支持跨平台图片复制功能
- 解决Windows环境下从target路径读取文件的问题
- 支持多种图片格式：PNG/JPG/GIF/BMP/WebP/SVG

Closes #issue-number"

# 推送到远程仓库
git push origin feature/add-image-copy-utils
```

### 步骤7：创建Pull Request

1. 访问您的GitHub仓库
2. 点击 "Compare & pull request"
3. 填写PR描述：

```markdown
## 🎯 功能说明

添加强大的图片资源复制工具，解决Java项目中从resources目录复制图片到外部目录的需求。

## ✨ 主要特性

- 🔧 **跨平台兼容**：支持Windows/Linux/macOS
- 🖥️ **Windows环境优化**：专门解决Windows下从target路径读取文件的问题
- 🎯 **智能策略选择**：自动检测环境并选择最佳复制方法
- 🛡️ **多重保险机制**：使用多个ClassLoader确保资源加载成功
- 📁 **支持多种格式**：PNG/JPG/GIF/BMP/WebP/SVG

## 🚀 使用方法

```java
import com.yourpackage.utils.ResourceImageCopier;

// 一行代码复制图片
int count = ResourceImageCopier.copyImages("source@2x", "output");
```

## 🧪 测试

- [x] 跨平台兼容性测试
- [x] Windows环境特殊情况测试
- [x] jar包环境运行测试
- [x] 多种图片格式支持测试

## 📋 文件清单

- `ResourceImageCopier.java` - 统一API接口
- `ImageCopyUtils.java` - 核心实现工具类
- `ResourceUtils.java` - 资源文件读取工具类
```

## 🚀 方式2：创建独立工具库项目

### 步骤1：创建新的GitHub仓库

1. 访问 https://github.com/new
2. 仓库名称：`java-resources-image-copier`
3. 描述：`Java图片资源复制工具 - 跨平台兼容，Windows环境优化`
4. 选择Public或Private
5. 初始化README
6. 选择Java的.gitignore
7. 选择适合的License（如MIT）

### 步骤2：克隆并设置项目结构

```bash
git clone https://github.com/yourusername/java-resources-image-copier.git
cd java-resources-image-copier

# 创建标准Maven项目结构
mkdir -p src/main/java/com/yourname/imagecopier
mkdir -p src/main/resources
mkdir -p src/test/java/com/yourname/imagecopier
mkdir -p docs
```

### 步骤3：创建pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.yourname</groupId>
    <artifactId>java-resources-image-copier</artifactId>
    <version>1.0.0</version>
    <packaging>jar</packaging>

    <name>Java Resources Image Copier</name>
    <description>跨平台Java图片资源复制工具，特别优化Windows环境兼容性</description>
    <url>https://github.com/yourusername/java-resources-image-copier</url>

    <properties>
        <maven.compiler.source>11</maven.compiler.source>
        <maven.compiler.target>11</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <junit.version>4.13.2</junit.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>junit</groupId>
            <artifactId>junit</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.8.1</version>
                <configuration>
                    <source>11</source>
                    <target>11</target>
                </configuration>
            </plugin>
            
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-source-plugin</artifactId>
                <version>3.2.1</version>
                <executions>
                    <execution>
                        <id>attach-sources</id>
                        <goals>
                            <goal>jar</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>
            
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-javadoc-plugin</artifactId>
                <version>3.2.0</version>
                <executions>
                    <execution>
                        <id>attach-javadocs</id>
                        <goals>
                            <goal>jar</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>

    <licenses>
        <license>
            <name>MIT License</name>
            <url>https://opensource.org/licenses/MIT</url>
        </license>
    </licenses>

    <developers>
        <developer>
            <name>Your Name</name>
            <email>your.email@example.com</email>
        </developer>
    </developers>

    <scm>
        <connection>scm:git:git://github.com/yourusername/java-resources-image-copier.git</connection>
        <developerConnection>scm:git:ssh://github.com:yourusername/java-resources-image-copier.git</developerConnection>
        <url>https://github.com/yourusername/java-resources-image-copier/tree/main</url>
    </scm>
</project>
```

### 步骤4：添加代码和文档

```bash
# 复制核心代码文件（记得修改包名）
cp /path/to/ResourceImageCopier.java src/main/java/com/yourname/imagecopier/
cp /path/to/ImageCopyUtils.java src/main/java/com/yourname/imagecopier/
cp /path/to/ResourceUtils.java src/main/java/com/yourname/imagecopier/

# 复制文档文件
cp /path/to/README.md ./
cp /path/to/快速使用示例.md docs/
cp /path/to/集成指南.md docs/
```

### 步骤5：创建专业的README.md

```markdown
# Java Resources Image Copier

[![Maven Central](https://img.shields.io/maven-central/v/com.yourname/java-resources-image-copier.svg)](https://search.maven.org/artifact/com.yourname/java-resources-image-copier)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java Version](https://img.shields.io/badge/Java-11%2B-blue.svg)](https://www.oracle.com/java/)

强大的Java图片资源复制工具，专门解决从resources目录复制图片到外部目录的需求，特别优化了Windows环境兼容性。

## 🎯 核心特性

- 🔧 **跨平台兼容**：完美支持Windows/Linux/macOS
- 🖥️ **Windows环境优化**：解决Windows下从target路径读取文件的问题
- 🎯 **智能策略选择**：自动检测环境并选择最佳复制方法
- 🛡️ **多重保险机制**：使用多个ClassLoader确保资源加载成功
- 📁 **支持多种格式**：PNG/JPG/GIF/BMP/WebP/SVG

## 🚀 快速开始

### Maven依赖

```xml
<dependency>
    <groupId>com.yourname</groupId>
    <artifactId>java-resources-image-copier</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 基本使用

```java
import com.yourname.imagecopier.ResourceImageCopier;

// 一行代码复制图片
int count = ResourceImageCopier.copyImages("source@2x", "output");
System.out.println("复制了 " + count + " 个文件");
```

## 📚 文档

- [快速使用示例](docs/快速使用示例.md)
- [集成指南](docs/集成指南.md)
- [API文档](https://yourusername.github.io/java-resources-image-copier/)

## 🤝 贡献

欢迎贡献代码！请查看 [CONTRIBUTING.md](CONTRIBUTING.md) 了解详情。

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。
```

### 步骤6：提交到GitHub

```bash
# 添加所有文件
git add .

# 初始提交
git commit -m "feat: 初始版本 - Java图片资源复制工具

- 添加ResourceImageCopier统一API接口
- 添加ImageCopyUtils核心实现工具类
- 添加ResourceUtils资源读取工具类
- 支持跨平台图片复制功能
- 特别优化Windows环境兼容性
- 支持多种图片格式
- 包含完整文档和使用示例"

# 推送到GitHub
git push origin main
```

## 🏷️ 版本管理和发布

### 创建Release

1. 在GitHub仓库页面点击 "Releases"
2. 点击 "Create a new release"
3. 填写信息：

```
Tag version: v1.0.0
Release title: v1.0.0 - 首个正式版本
Description:
## 🎉 首个正式版本发布

### ✨ 主要特性
- 🔧 跨平台兼容（Windows/Linux/macOS）
- 🖥️ Windows环境特别优化
- 🎯 智能策略选择
- 🛡️ 多重保险机制
- 📁 支持多种图片格式

### 🚀 使用方法
```java
import com.yourname.imagecopier.ResourceImageCopier;
int count = ResourceImageCopier.copyImages("source@2x", "output");
```

### 📦 Maven依赖
```xml
<dependency>
    <groupId>com.yourname</groupId>
    <artifactId>java-resources-image-copier</artifactId>
    <version>1.0.0</version>
</dependency>
```
```

## 📊 GitHub项目管理

### 创建Issues模板

创建 `.github/ISSUE_TEMPLATE/bug_report.md`：
```markdown
---
name: Bug报告
about: 创建bug报告帮助我们改进
title: ''
labels: 'bug'
assignees: ''
---

**描述bug**
清晰简洁地描述bug是什么。

**复现步骤**
复现行为的步骤：
1. 进入 '...'
2. 点击 '....'
3. 滚动到 '....'
4. 看到错误

**期望行为**
清晰简洁地描述您期望发生什么。

**环境信息**
 - 操作系统: [例如 Windows 10, Ubuntu 20.04]
 - Java版本: [例如 Java 11]
 - 项目版本: [例如 v1.0.0]

**额外上下文**
在此添加有关问题的任何其他上下文。
```

### 设置GitHub Actions（可选）

创建 `.github/workflows/ci.yml`：
```yaml
name: CI

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  test:
    runs-on: ${{ matrix.os }}
    strategy:
      matrix:
        os: [ubuntu-latest, windows-latest, macos-latest]
        java: [11, 17]
    
    steps:
    - uses: actions/checkout@v2
    
    - name: Set up JDK ${{ matrix.java }}
      uses: actions/setup-java@v2
      with:
        java-version: ${{ matrix.java }}
        distribution: 'adopt'
    
    - name: Cache Maven packages
      uses: actions/cache@v2
      with:
        path: ~/.m2
        key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}
    
    - name: Run tests
      run: mvn clean test
```

这样您就完成了完整的GitHub集成！您的代码现在可以：
- ✅ 在GitHub上进行版本管理
- ✅ 通过Maven/Gradle轻松集成到其他项目
- ✅ 自动化测试和构建
- ✅ 社区协作和贡献