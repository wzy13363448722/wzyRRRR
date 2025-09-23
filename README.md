# Java Resources 文件读取演示

这个项目演示了如何在Java项目中正确读取`resources`目录下的文件，特别是在打jar包后如何确保文件能够正确读取。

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

## 核心解决方案

### 1. 推荐方法：使用ClassLoader.getResourceAsStream()

```java
ClassLoader classLoader = ResourceUtils.class.getClassLoader();
try (InputStream inputStream = classLoader.getResourceAsStream("data.txt")) {
    // 读取文件内容
}
```

### 2. 推荐方法：使用Class.getResourceAsStream()

```java
try (InputStream inputStream = ResourceUtils.class.getResourceAsStream("/data.txt")) {
    // 注意路径需要以"/"开头
}
```

### 3. 错误方法（不要使用）

```java
// 这种方法在jar包中会失败！
Path path = Paths.get("src/main/resources/data.txt");
String content = Files.readString(path);
```

## 关键要点

1. **使用ClassLoader或Class的getResourceAsStream()方法**：这是最可靠的方式
2. **资源路径不包含"src/main/resources"前缀**：直接使用相对于resources目录的路径
3. **处理InputStream**：资源以流的形式访问，需要正确关闭
4. **路径分隔符**：始终使用"/"，即使在Windows系统上
5. **Class.getResourceAsStream()需要绝对路径**：路径以"/"开头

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

## 演示内容

运行程序将演示：

1. 读取普通文本文件
2. 读取Properties配置文件
3. 读取JSON文件
4. 检查资源文件是否存在
5. 展示错误的读取方式

## Maven配置要点

1. **Maven Shade Plugin**：用于创建包含所有依赖的可执行jar
2. **资源配置**：确保resources目录下的文件被正确包含
3. **主类配置**：在Manifest中指定主类

## 适用场景

- 读取配置文件（.properties, .yml, .json等）
- 读取数据文件（.txt, .csv, .xml等）
- 读取模板文件
- 读取静态资源文件

## 注意事项

1. 资源文件在jar包中是只读的，不能修改
2. 如果需要修改配置，考虑将配置文件放在jar包外部
3. 大文件建议放在外部，避免jar包过大
4. 路径区分大小写，注意文件名的准确性