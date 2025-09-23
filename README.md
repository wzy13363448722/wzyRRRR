# Java Resources 文件读取与图片复制解决方案

这个项目提供了完整的Java资源文件处理解决方案，包括：
- 正确读取`resources`目录下的文件（支持jar包环境）
- 将resources中的图片复制到项目外部目录
- 特别优化了Windows环境下的兼容性问题
- 解决了Windows环境下可能从target路径读取文件的问题

## 问题背景

在Java开发中，经常需要读取`src/main/resources`目录下的配置文件、数据文件等。在开发环境中，这些文件位于文件系统中，可以直接访问。但是当项目打包成jar文件后，这些资源文件被包含在jar包内部，不能再用普通的文件读取方式访问。

## 项目结构

```
resources-demo/
├── pom.xml
├── build.sh                          # 构建脚本
├── run.sh                            # 运行脚本
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── example/
│       │           ├── ResourceUtils.java      # 资源文件读取工具类
│       │           └── ResourcesDemo.java      # 演示主类
│       └── resources/
│           ├── config.properties               # 配置文件
│           ├── data.txt                       # 文本文件
│           └── json/
│               └── sample.json                # JSON文件
└── README.md
```

## 🎯 核心解决方案

### 1. 资源文件读取

#### 推荐方法：使用ClassLoader.getResourceAsStream()
```java
ClassLoader classLoader = ResourceUtils.class.getClassLoader();
try (InputStream inputStream = classLoader.getResourceAsStream("data.txt")) {
    // 读取文件内容
}
```

#### 推荐方法：使用Class.getResourceAsStream()
```java
try (InputStream inputStream = ResourceUtils.class.getResourceAsStream("/data.txt")) {
    // 注意路径需要以"/"开头
}
```

### 2. 图片复制解决方案

#### 🚀 最简单的使用方式（推荐）
```java
// 自动检测环境并选择最佳策略
int copiedCount = ResourceImageCopier.copyImages("source@2x", "targetFiles/tmp");
System.out.println("复制了 " + copiedCount + " 个文件");
```

#### 🔧 Windows环境专用方法
```java
// 专门解决Windows环境下从target路径读取文件的问题
int copiedCount = ResourceImageCopier.copyImagesWithWindowsOptimization("source@2x", "targetFiles/tmp");
```

#### 📁 复制单个文件
```java
boolean success = ResourceImageCopier.copySingleImage("source@2x/icon@2x.png", "targetFiles/tmp", "my_icon.png");
```

### 3. 错误方法（不要使用）
```java
// 这种方法在jar包中会失败！
Path path = Paths.get("src/main/resources/data.txt");
String content = Files.readString(path);
```

## 🔑 关键要点

### 资源文件读取
1. **使用ClassLoader或Class的getResourceAsStream()方法**：这是最可靠的方式
2. **资源路径不包含"src/main/resources"前缀**：直接使用相对于resources目录的路径
3. **处理InputStream**：资源以流的形式访问，需要正确关闭
4. **路径分隔符**：始终使用"/"，即使在Windows系统上
5. **Class.getResourceAsStream()需要绝对路径**：路径以"/"开头

### Windows环境特殊处理
1. **多ClassLoader策略**：使用3个不同的ClassLoader确保资源加载成功
2. **路径编码处理**：正确处理Windows特有的路径格式和URL编码
3. **智能文件发现**：结合多种策略发现resources中的图片文件
4. **环境自适应**：根据操作系统自动选择最佳复制策略

## 构建和运行

### 构建项目
```bash
./build.sh
```

### 运行演示
```bash
./run.sh
```

或者直接运行：
```bash
java -jar target/resources-demo-1.0-SNAPSHOT-shaded.jar
```

## 🎬 演示内容

运行程序将演示：

### 文件读取功能
1. 读取普通文本文件
2. 读取Properties配置文件
3. 读取JSON文件
4. 检查资源文件是否存在
5. 展示错误的读取方式

### 图片复制功能
6. 智能图片复制（自动选择最佳策略）
7. Windows优化复制方法
8. 资源文件存在性验证
9. 多ClassLoader策略演示

## Maven配置要点

1. **Maven Shade Plugin**：用于创建包含所有依赖的可执行jar
2. **资源配置**：确保resources目录下的文件被正确包含
3. **主类配置**：在Manifest中指定主类

## 适用场景

- 读取配置文件（.properties, .yml, .json等）
- 读取数据文件（.txt, .csv, .xml等）
- 读取模板文件
- 读取静态资源文件

## ⚠️ 注意事项

1. 资源文件在jar包中是只读的，不能修改
2. 如果需要修改配置，考虑将配置文件放在jar包外部
3. 大文件建议放在外部，避免jar包过大
4. 路径区分大小写，注意文件名的准确性
5. Windows环境下如果标准方法失败，使用Windows优化方法

## 📚 完整API参考

### ResourceImageCopier（推荐使用）

```java
// 智能复制（推荐）
int count = ResourceImageCopier.copyImages("source@2x", "targetFiles/tmp");

// Windows优化复制
int count = ResourceImageCopier.copyImagesWithWindowsOptimization("source@2x", "targetFiles/tmp");

// 复制单个文件
boolean success = ResourceImageCopier.copySingleImage("source@2x/icon.png", "output", "icon.png");

// 验证资源存在
boolean exists = ResourceImageCopier.imageExists("source@2x/icon.png");

// 列出所有图片
List<String> images = ResourceImageCopier.listImages("source@2x");

// 复制指定文件
int count = ResourceImageCopier.copySpecificImages("source@2x", "output", "icon.png", "logo.png");

// 快捷方法
int count = ResourceImageCopier.copySource2xToTmp(); // 复制source@2x到targetFiles/tmp
```

### ImageCopyUtils（高级用户）

```java
// 标准复制
ImageCopyUtils.copyImagesFromResources("source@2x", "targetFiles/tmp");

// Windows优化复制
int count = ImageCopyUtils.copyImagesWithWindowsOptimization("source@2x", "targetFiles/tmp");

// 智能复制
int count = ImageCopyUtils.smartCopyImages("source@2x", "targetFiles/tmp");

// 强制复制单个文件
boolean success = ImageCopyUtils.forceCopySingleImageFromResources("source@2x/icon.png", targetPath);

// 验证资源存在
boolean exists = ImageCopyUtils.verifyResourceExists("source@2x/icon.png");
```

## 🖥️ Windows环境特殊说明

### 问题现象
在Windows环境下，可能遇到以下问题：
- 程序从`target/classes`路径读取文件，而不是从jar包内的resources
- 标准的`ClassLoader.getResourceAsStream()`可能失败
- 路径解析问题导致文件找不到

### 解决方案
1. **使用Windows优化方法**：
   ```java
   ResourceImageCopier.copyImagesWithWindowsOptimization("source@2x", "targetFiles/tmp");
   ```

2. **多ClassLoader策略**：
   - 当前类加载器：`ImageCopyUtils.class.getClassLoader()`
   - 线程上下文加载器：`Thread.currentThread().getContextClassLoader()`
   - 系统加载器：`ClassLoader.getSystemClassLoader()`

3. **智能路径处理**：
   - 自动处理Windows路径格式（如去除多余的"/"）
   - 正确处理URL编码问题
   - 支持特殊字符文件名（如`@2x`）

### 使用建议
- **Windows用户优先使用**：`ResourceImageCopier.copyImages()`（会自动检测环境）
- **如果仍有问题**：使用`copyImagesWithWindowsOptimization()`方法
- **调试信息**：查看控制台输出，了解使用了哪个ClassLoader

## 🔍 故障排除

### 常见问题

1. **文件找不到**
   ```java
   // 验证文件是否存在
   boolean exists = ResourceImageCopier.imageExists("source@2x/myfile.png");
   if (!exists) {
       System.out.println("文件不存在，请检查路径");
   }
   ```

2. **Windows环境问题**
   ```java
   // 使用Windows优化方法
   int count = ResourceImageCopier.copyImagesWithWindowsOptimization("source@2x", "targetFiles/tmp");
   ```

3. **权限问题**
   ```java
   // 确保目标目录可写
   String targetDir = "targetFiles/tmp";
   // 程序会自动创建目录
   ```

### 调试工具

```java
// 打印环境信息
ResourceImageCopier.printEnvironmentInfo();

// 列出可用图片
List<String> images = ResourceImageCopier.listImages("source@2x");
System.out.println("找到 " + images.size() + " 个图片文件");
```