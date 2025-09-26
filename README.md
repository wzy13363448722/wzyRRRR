# 地图渲染测试用例项目

这是一个基于Apache Spark的地图渲染相关测试用例项目，专门用于数据侧的地图渲染业务开发和测试。

## 项目概述

本项目提供了完整的地图渲染测试框架，包含：
- 道路数据模型定义
- 道路构建和样式设置测试用例
- 地图渲染工具类
- 复杂场景的综合测试

## 项目结构

```
src/
├── main/java/com/maprendering/
│   ├── model/                      # 数据模型包
│   │   ├── Road.java              # 道路基础信息类
│   │   ├── Coordinate.java        # 坐标点信息类
│   │   ├── RoadType.java          # 道路类型枚举
│   │   ├── RoadStyle.java         # 道路样式配置类
│   │   ├── LineStyle.java         # 线条样式枚举
│   │   ├── BoundingBox.java       # 边界框类
│   │   └── TileCoordinate.java    # 瓦片坐标类
│   ├── converter/                  # 坐标转换包
│   │   └── CoordinateConverter.java # 坐标转换工具类
│   ├── calculator/                 # 空间计算包
│   │   └── SpatialCalculator.java # 空间计算工具类
│   ├── optimizer/                  # 渲染优化包
│   │   └── RenderingOptimizer.java # 渲染优化工具类
│   └── utils/                      # 通用工具包
│       └── TileUtils.java         # 瓦片工具类
├── test/java/com/maprendering/test/ # 测试用例包
│   ├── RoadConstructionTestCases.java # 道路构建测试用例
│   ├── RoadStyleTestCases.java    # 道路样式设置测试用例
│   ├── MapRenderingUtils.java     # 地图渲染工具类测试
│   └── ComprehensiveMapRenderingTests.java # 综合测试用例
├── pom.xml                         # Maven配置文件
└── README.md                       # 项目说明文档
```

## 功能特性

### 1. 数据模型包 (com.maprendering.model)
- **Road.java**: 道路基础信息，包含ID、名称、类型、坐标、长度等
- **RoadStyle.java**: 道路样式配置，包含线宽、颜色、透明度等
- **Coordinate.java**: 坐标点信息，支持经纬度和海拔
- **RoadType.java**: 道路类型定义（高速公路、国道、省道等）
- **LineStyle.java**: 线条样式枚举（实线、虚线、点线等）
- **BoundingBox.java**: 边界框类，用于表示地理区域范围
- **TileCoordinate.java**: 瓦片坐标类，用于地图瓦片坐标表示

### 2. 道路构建测试用例 (RoadConstructionTestCases.java)
- 模拟道路数据生成
- 道路数据质量检查和清洗
- 按城市和道路类型分组统计
- 道路网络连通性分析
- 道路性能优化测试

### 3. 道路样式设置测试用例 (RoadStyleTestCases.java)
- 道路样式配置生成
- 道路与样式匹配测试
- 动态样式调整测试
- 样式性能优化测试
- 样式冲突检测和解决
- 多层级样式渲染测试

### 4. 工具类包
- **com.maprendering.converter.CoordinateConverter**: 支持WGS84、GCJ02、BD09坐标系转换
- **com.maprendering.calculator.SpatialCalculator**: 距离计算、面积计算、空间关系判断
- **com.maprendering.optimizer.RenderingOptimizer**: LOD管理、视锥剔除、批处理
- **com.maprendering.utils.TileUtils**: 瓦片坐标计算、瓦片生成

### 5. 综合测试用例 (ComprehensiveMapRenderingTests.java)
- 大规模城市道路网络构建
- 多层级地图渲染性能测试
- 道路网络拓扑分析
- 大数据量压力测试
- 内存优化和缓存策略测试

## 技术栈

- **Java 1.8**: 主要开发语言
- **Apache Spark 2.4.8**: 大数据处理框架
- **Maven**: 项目构建工具
- **JUnit**: 单元测试框架

## 环境要求

- JDK 1.8+
- Maven 3.6+
- Apache Spark 2.4.8
- 内存: 建议8GB+

## 快速开始

### 1. 克隆项目
```bash
git clone <repository-url>
cd map-rendering-tests
```

### 2. 编译项目
```bash
mvn clean compile
```

### 3. 运行测试
```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=RoadConstructionTestCases
mvn test -Dtest=RoadStyleTestCases
mvn test -Dtest=ComprehensiveMapRenderingTests
```

### 4. 打包项目
```bash
mvn clean package
```

## 使用示例

### 生成道路数据
```java
RoadConstructionTestCases roadTests = new RoadConstructionTestCases();
Dataset<Row> roadData = roadTests.generateMockRoadData(1000);
```

### 应用道路样式
```java
RoadStyleTestCases styleTests = new RoadStyleTestCases();
Dataset<Row> styleData = styleTests.generateRoadStyleConfigurations();
Dataset<Row> styledRoads = styleTests.matchRoadsWithStyles(roadData, styleData);
```

### 坐标转换
```java
import com.maprendering.model.Coordinate;
import com.maprendering.converter.CoordinateConverter;

Coordinate wgs84 = new Coordinate(116.4074, 39.9042);
Coordinate gcj02 = CoordinateConverter.wgs84ToGcj02(wgs84);
```

### 空间计算
```java
import com.maprendering.calculator.SpatialCalculator;

double distance = SpatialCalculator.calculateDistance(point1, point2);
double area = SpatialCalculator.calculatePolygonArea(coordinates);
```

## 性能优化

### 1. Spark配置优化
```java
SparkConf conf = new SparkConf()
    .set("spark.sql.adaptive.enabled", "true")
    .set("spark.sql.adaptive.coalescePartitions.enabled", "true")
    .set("spark.sql.adaptive.skewJoin.enabled", "true");
```

### 2. 内存管理
- 使用Kryo序列化器
- 合理设置executor内存
- 启用动态分区合并

### 3. 缓存策略
- 对频繁使用的DataFrame进行缓存
- 根据数据访问模式选择合适的存储级别

## 测试数据

项目包含多种测试数据生成方法：
- 模拟城市道路网络
- 不同道路类型的样式配置
- 大规模压力测试数据
- 多城市道路网络数据

## 扩展开发

### 添加新的道路类型
1. 在`RoadType`枚举中添加新类型
2. 更新样式配置生成逻辑
3. 添加对应的测试用例

### 添加新的坐标系统
1. 在`CoordinateConverter`类中添加转换方法
2. 更新坐标转换测试用例

### 添加新的渲染优化策略
1. 在`RenderingOptimizer`类中添加新方法
2. 更新性能测试用例

## 注意事项

1. **内存使用**: 大规模数据处理时注意内存使用情况
2. **数据质量**: 确保输入数据的完整性和有效性
3. **性能监控**: 定期监控处理性能和资源使用情况
4. **错误处理**: 添加适当的异常处理和错误恢复机制

## 贡献指南

1. Fork项目
2. 创建功能分支
3. 提交更改
4. 创建Pull Request

## 许可证

本项目采用MIT许可证，详见LICENSE文件。

## 联系方式

如有问题或建议，请通过以下方式联系：
- 邮箱: [your-email@example.com]
- 项目Issues: [GitHub Issues链接]

---

**注意**: 本项目仅用于测试和学习目的，生产环境使用前请进行充分测试和优化。