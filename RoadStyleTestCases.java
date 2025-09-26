import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.functions;
import scala.Tuple2;

import java.util.*;
import java.util.stream.Collectors;

import static RoadDataModel.*;

/**
 * 道路样式设置相关的Spark测试用例
 * 包含样式配置、样式应用、样式优化和渲染测试等功能
 */
public class RoadStyleTestCases {
    
    private SparkSession spark;
    private JavaSparkContext jsc;
    
    public RoadStyleTestCases() {
        SparkConf conf = new SparkConf()
                .setAppName("RoadStyleTestCases")
                .setMaster("local[*]")
                .set("spark.serializer", "org.apache.spark.serializer.KryoSerializer")
                .set("spark.sql.adaptive.enabled", "true");
        
        this.spark = SparkSession.builder()
                .config(conf)
                .getOrCreate();
        this.jsc = JavaSparkContext.fromSparkContext(spark.sparkContext());
    }
    
    /**
     * 测试用例1：生成道路样式配置数据
     * 为不同道路类型创建对应的样式配置
     */
    public Dataset<Row> generateRoadStyleConfigurations() {
        System.out.println("=== 开始生成道路样式配置数据 ===");
        
        List<RoadStyle> styleConfigs = new ArrayList<>();
        
        // 高速公路样式
        styleConfigs.add(new RoadStyle(
            "STYLE_HIGHWAY", "高速公路样式", 6, "#FF6B35", "#FFE5E5", 
            LineStyle.SOLID, 100, true, 0.9
        ));
        
        // 国道样式
        styleConfigs.add(new RoadStyle(
            "STYLE_NATIONAL", "国道样式", 5, "#4A90E2", "#E8F4FD", 
            LineStyle.SOLID, 90, true, 0.85
        ));
        
        // 省道样式
        styleConfigs.add(new RoadStyle(
            "STYLE_PROVINCIAL", "省道样式", 4, "#7ED321", "#F0FCE8", 
            LineStyle.SOLID, 80, true, 0.8
        ));
        
        // 县道样式
        styleConfigs.add(new RoadStyle(
            "STYLE_COUNTY", "县道样式", 3, "#F5A623", "#FEF7E0", 
            LineStyle.DASHED, 70, true, 0.75
        ));
        
        // 城市道路样式
        styleConfigs.add(new RoadStyle(
            "STYLE_URBAN", "城市道路样式", 4, "#9013FE", "#F3E5F5", 
            LineStyle.SOLID, 85, true, 0.8
        ));
        
        // 小区道路样式
        styleConfigs.add(new RoadStyle(
            "STYLE_RESIDENTIAL", "小区道路样式", 2, "#50E3C2", "#E8F8F5", 
            LineStyle.DOTTED, 60, true, 0.7
        ));
        
        // 步行道样式
        styleConfigs.add(new RoadStyle(
            "STYLE_PEDESTRIAN", "步行道样式", 1, "#B8E986", "#F4FCE8", 
            LineStyle.DASH_DOT, 50, true, 0.6
        ));
        
        // 自行车道样式
        styleConfigs.add(new RoadStyle(
            "STYLE_BICYCLE", "自行车道样式", 2, "#4A4A4A", "#F5F5F5", 
            LineStyle.DOUBLE_LINE, 55, true, 0.65
        ));
        
        // 转换为DataFrame
        JavaRDD<RoadStyle> styleRDD = jsc.parallelize(styleConfigs);
        Dataset<Row> styleDF = spark.createDataFrame(styleRDD, RoadStyle.class);
        
        System.out.println("样式配置生成完成，共生成 " + styleConfigs.size() + " 种样式");
        System.out.println("样式配置预览：");
        styleDF.show(false);
        
        return styleDF;
    }
    
    /**
     * 测试用例2：道路与样式匹配测试
     * 根据道路类型自动匹配对应的样式配置
     */
    public Dataset<Row> matchRoadsWithStyles(Dataset<Row> roadDF, Dataset<Row> styleDF) {
        System.out.println("=== 开始道路与样式匹配测试 ===");
        
        // 创建道路类型到样式ID的映射
        Map<String, String> roadTypeToStyleMap = new HashMap<>();
        roadTypeToStyleMap.put("HIGHWAY", "STYLE_HIGHWAY");
        roadTypeToStyleMap.put("NATIONAL_ROAD", "STYLE_NATIONAL");
        roadTypeToStyleMap.put("PROVINCIAL_ROAD", "STYLE_PROVINCIAL");
        roadTypeToStyleMap.put("COUNTY_ROAD", "STYLE_COUNTY");
        roadTypeToStyleMap.put("URBAN_ROAD", "STYLE_URBAN");
        roadTypeToStyleMap.put("RESIDENTIAL_ROAD", "STYLE_RESIDENTIAL");
        roadTypeToStyleMap.put("PEDESTRIAN_WALK", "STYLE_PEDESTRIAN");
        roadTypeToStyleMap.put("BICYCLE_LANE", "STYLE_BICYCLE");
        
        // 为道路添加样式ID
        Dataset<Row> roadsWithStyle = roadDF.withColumn("styleId", 
            functions.when(roadDF.col("roadType").equalTo("HIGHWAY"), "STYLE_HIGHWAY")
            .when(roadDF.col("roadType").equalTo("NATIONAL_ROAD"), "STYLE_NATIONAL")
            .when(roadDF.col("roadType").equalTo("PROVINCIAL_ROAD"), "STYLE_PROVINCIAL")
            .when(roadDF.col("roadType").equalTo("COUNTY_ROAD"), "STYLE_COUNTY")
            .when(roadDF.col("roadType").equalTo("URBAN_ROAD"), "STYLE_URBAN")
            .when(roadDF.col("roadType").equalTo("RESIDENTIAL_ROAD"), "STYLE_RESIDENTIAL")
            .when(roadDF.col("roadType").equalTo("PEDESTRIAN_WALK"), "STYLE_PEDESTRIAN")
            .when(roadDF.col("roadType").equalTo("BICYCLE_LANE"), "STYLE_BICYCLE")
            .otherwise("STYLE_DEFAULT")
        );
        
        // 关联样式详细信息
        Dataset<Row> roadsWithFullStyle = roadsWithStyle.join(styleDF, "styleId");
        
        System.out.println("道路样式匹配完成");
        System.out.println("匹配结果预览：");
        roadsWithFullStyle.select("roadId", "roadName", "roadType", "styleId", "styleName", "lineColor", "lineWidth")
                          .show(10, false);
        
        // 统计各样式使用情况
        System.out.println("各样式使用统计：");
        roadsWithFullStyle.groupBy("styleId", "styleName")
                          .count()
                          .orderBy(functions.desc("count"))
                          .show();
        
        return roadsWithFullStyle;
    }
    
    /**
     * 测试用例3：动态样式调整测试
     * 根据道路属性动态调整样式参数
     */
    public Dataset<Row> applyDynamicStyleAdjustments(Dataset<Row> roadsWithStyle) {
        System.out.println("=== 开始动态样式调整测试 ===");
        
        // 根据车道数调整线宽
        Dataset<Row> adjustedRoads = roadsWithStyle.withColumn("adjustedLineWidth",
            functions.when(roadsWithStyle.col("laneCount").leq(2), roadsWithStyle.col("lineWidth"))
            .when(roadsWithStyle.col("laneCount").leq(4), roadsWithStyle.col("lineWidth").multiply(1.2))
            .when(roadsWithStyle.col("laneCount").leq(6), roadsWithStyle.col("lineWidth").multiply(1.5))
            .otherwise(roadsWithStyle.col("lineWidth").multiply(2.0))
        );
        
        // 根据限速调整颜色透明度
        adjustedRoads = adjustedRoads.withColumn("adjustedOpacity",
            functions.when(adjustedRoads.col("speedLimit").leq(30), 0.5)
            .when(adjustedRoads.col("speedLimit").leq(60), 0.7)
            .when(adjustedRoads.col("speedLimit").leq(90), 0.8)
            .otherwise(0.9)
        );
        
        // 根据道路长度调整Z-Index（长道路显示在上层）
        adjustedRoads = adjustedRoads.withColumn("adjustedZIndex",
            functions.when(adjustedRoads.col("length").leq(1000), adjustedRoads.col("zIndex"))
            .when(adjustedRoads.col("length").leq(5000), adjustedRoads.col("zIndex").plus(10))
            .when(adjustedRoads.col("length").leq(10000), adjustedRoads.col("zIndex").plus(20))
            .otherwise(adjustedRoads.col("zIndex").plus(30))
        );
        
        // 根据是否单行道调整线条样式
        adjustedRoads = adjustedRoads.withColumn("adjustedLineStyle",
            functions.when(adjustedRoads.col("isOneWay"), "DASHED")
            .otherwise(adjustedRoads.col("lineStyle"))
        );
        
        System.out.println("动态样式调整完成");
        System.out.println("调整结果预览：");
        adjustedRoads.select("roadId", "roadName", "laneCount", "speedLimit", "length", 
                           "adjustedLineWidth", "adjustedOpacity", "adjustedZIndex", "adjustedLineStyle")
                    .show(10, false);
        
        // 分析调整效果
        analyzeStyleAdjustments(adjustedRoads);
        
        return adjustedRoads;
    }
    
    /**
     * 测试用例4：样式性能优化测试
     * 测试样式渲染的性能和内存使用情况
     */
    public void testStyleRenderingPerformance(Dataset<Row> styledRoads, int testIterations) {
        System.out.println("=== 开始样式渲染性能测试 ===");
        System.out.println("测试迭代次数: " + testIterations);
        
        long totalTime = 0;
        long totalMemory = 0;
        
        for (int i = 0; i < testIterations; i++) {
            long startTime = System.currentTimeMillis();
            long startMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
            
            // 模拟样式渲染操作
            Dataset<Row> renderedRoads = simulateStyleRendering(styledRoads);
            
            // 触发计算
            long roadCount = renderedRoads.count();
            
            long endTime = System.currentTimeMillis();
            long endMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
            
            long iterationTime = endTime - startTime;
            long iterationMemory = endMemory - startMemory;
            
            totalTime += iterationTime;
            totalMemory += iterationMemory;
            
            System.out.println("迭代 " + (i + 1) + ": 耗时=" + iterationTime + "ms, 内存=" + 
                             (iterationMemory / 1024 / 1024) + "MB, 道路数=" + roadCount);
        }
        
        double avgTime = (double) totalTime / testIterations;
        double avgMemory = (double) totalMemory / testIterations / 1024 / 1024;
        
        System.out.println("性能测试结果：");
        System.out.println("平均渲染时间: " + String.format("%.2f", avgTime) + "ms");
        System.out.println("平均内存使用: " + String.format("%.2f", avgMemory) + "MB");
        System.out.println("渲染速度: " + String.format("%.2f", 1000.0 / avgTime) + " 次/秒");
    }
    
    /**
     * 测试用例5：样式冲突检测和解决
     * 检测样式配置中的冲突并提供解决方案
     */
    public void detectAndResolveStyleConflicts(Dataset<Row> styledRoads) {
        System.out.println("=== 开始样式冲突检测和解决 ===");
        
        // 检测Z-Index冲突
        System.out.println("检测Z-Index冲突：");
        Dataset<Row> zIndexConflicts = styledRoads.groupBy("adjustedZIndex")
            .count()
            .filter(functions.col("count").gt(1))
            .orderBy(functions.desc("count"));
        
        if (zIndexConflicts.count() > 0) {
            System.out.println("发现Z-Index冲突：");
            zIndexConflicts.show();
            
            // 解决Z-Index冲突
            Dataset<Row> resolvedRoads = resolveZIndexConflicts(styledRoads);
            System.out.println("Z-Index冲突解决完成");
        } else {
            System.out.println("未发现Z-Index冲突");
        }
        
        // 检测颜色冲突
        System.out.println("检测颜色冲突：");
        Dataset<Row> colorConflicts = styledRoads.groupBy("lineColor", "adjustedOpacity")
            .count()
            .filter(functions.col("count").gt(1))
            .orderBy(functions.desc("count"));
        
        if (colorConflicts.count() > 0) {
            System.out.println("发现颜色冲突：");
            colorConflicts.show();
        } else {
            System.out.println("未发现颜色冲突");
        }
        
        // 检测样式一致性
        System.out.println("检测样式一致性：");
        checkStyleConsistency(styledRoads);
    }
    
    /**
     * 测试用例6：多层级样式渲染测试
     * 测试不同缩放级别下的样式渲染效果
     */
    public void testMultiLevelStyleRendering(Dataset<Row> styledRoads) {
        System.out.println("=== 开始多层级样式渲染测试 ===");
        
        // 定义不同的缩放级别
        Map<String, Integer> zoomLevels = new HashMap<>();
        zoomLevels.put("城市级", 1);
        zoomLevels.put("区域级", 2);
        zoomLevels.put("街道级", 3);
        zoomLevels.put("详细级", 4);
        
        for (Map.Entry<String, Integer> entry : zoomLevels.entrySet()) {
            String levelName = entry.getKey();
            int zoomLevel = entry.getValue();
            
            System.out.println("测试缩放级别: " + levelName + " (级别" + zoomLevel + ")");
            
            // 根据缩放级别过滤和调整样式
            Dataset<Row> levelRoads = applyZoomLevelStyles(styledRoads, zoomLevel);
            
            // 统计该级别下的道路数量
            long roadCount = levelRoads.count();
            System.out.println("该级别道路数量: " + roadCount);
            
            // 分析样式分布
            levelRoads.groupBy("styleId")
                    .count()
                    .orderBy(functions.desc("count"))
                    .show(5, false);
        }
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 模拟样式渲染操作
     */
    private Dataset<Row> simulateStyleRendering(Dataset<Row> styledRoads) {
        return styledRoads.select(
            styledRoads.col("roadId"),
            styledRoads.col("roadName"),
            styledRoads.col("roadType"),
            styledRoads.col("styleId"),
            styledRoads.col("adjustedLineWidth"),
            styledRoads.col("adjustedOpacity"),
            styledRoads.col("adjustedZIndex"),
            styledRoads.col("adjustedLineStyle"),
            styledRoads.col("lineColor"),
            styledRoads.col("fillColor")
        ).filter(styledRoads.col("isVisible").equalTo(true));
    }
    
    /**
     * 解决Z-Index冲突
     */
    private Dataset<Row> resolveZIndexConflicts(Dataset<Row> styledRoads) {
        // 为相同Z-Index的道路添加微调
        return styledRoads.withColumn("resolvedZIndex",
            styledRoads.col("adjustedZIndex").plus(
                functions.row_number().over(
                    org.apache.spark.sql.expressions.Window.partitionBy("adjustedZIndex")
                    .orderBy("roadId")
                ).minus(1)
            )
        );
    }
    
    /**
     * 检查样式一致性
     */
    private void checkStyleConsistency(Dataset<Row> styledRoads) {
        // 检查同类型道路的样式是否一致
        System.out.println("同类型道路样式一致性检查：");
        
        Dataset<Row> consistencyCheck = styledRoads.groupBy("roadType", "styleId")
            .count()
            .groupBy("roadType")
            .agg(functions.count("styleId").alias("style_count"))
            .filter(functions.col("style_count").gt(1));
        
        if (consistencyCheck.count() > 0) {
            System.out.println("发现样式不一致的道路类型：");
            consistencyCheck.show();
        } else {
            System.out.println("所有道路类型样式一致");
        }
    }
    
    /**
     * 应用缩放级别样式
     */
    private Dataset<Row> applyZoomLevelStyles(Dataset<Row> styledRoads, int zoomLevel) {
        Dataset<Row> filteredRoads = styledRoads;
        
        // 根据缩放级别过滤道路
        switch (zoomLevel) {
            case 1: // 城市级 - 只显示主要道路
                filteredRoads = styledRoads.filter(
                    styledRoads.col("roadType").isin("HIGHWAY", "NATIONAL_ROAD", "PROVINCIAL_ROAD")
                );
                break;
            case 2: // 区域级 - 显示主要和次要道路
                filteredRoads = styledRoads.filter(
                    styledRoads.col("roadType").isin("HIGHWAY", "NATIONAL_ROAD", "PROVINCIAL_ROAD", "COUNTY_ROAD")
                );
                break;
            case 3: // 街道级 - 显示大部分道路
                filteredRoads = styledRoads.filter(
                    styledRoads.col("roadType").isin("HIGHWAY", "NATIONAL_ROAD", "PROVINCIAL_ROAD", 
                                                   "COUNTY_ROAD", "URBAN_ROAD")
                );
                break;
            case 4: // 详细级 - 显示所有道路
                // 不过滤，显示所有道路
                break;
        }
        
        // 根据缩放级别调整样式参数
        return filteredRoads.withColumn("zoomAdjustedWidth",
            filteredRoads.col("adjustedLineWidth").multiply(zoomLevel * 0.5)
        ).withColumn("zoomAdjustedOpacity",
            functions.when(functions.col("adjustedOpacity").multiply(zoomLevel * 0.2).gt(1.0), 1.0)
            .otherwise(filteredRoads.col("adjustedOpacity").multiply(zoomLevel * 0.2))
        );
    }
    
    /**
     * 分析样式调整效果
     */
    private void analyzeStyleAdjustments(Dataset<Row> adjustedRoads) {
        System.out.println("=== 样式调整效果分析 ===");
        
        // 线宽调整统计
        System.out.println("线宽调整统计：");
        adjustedRoads.groupBy("laneCount")
            .agg(
                functions.avg("adjustedLineWidth").alias("avg_adjusted_width"),
                functions.min("adjustedLineWidth").alias("min_width"),
                functions.max("adjustedLineWidth").alias("max_width")
            )
            .orderBy("laneCount")
            .show();
        
        // 透明度调整统计
        System.out.println("透明度调整统计：");
        adjustedRoads.groupBy("speedLimit")
            .agg(
                functions.avg("adjustedOpacity").alias("avg_opacity"),
                functions.count("*").alias("road_count")
            )
            .orderBy("speedLimit")
            .show();
        
        // Z-Index分布
        System.out.println("Z-Index分布：");
        adjustedRoads.groupBy("adjustedZIndex")
            .count()
            .orderBy("adjustedZIndex")
            .show(10, false);
    }
    
    /**
     * 关闭Spark资源
     */
    public void close() {
        if (jsc != null) {
            jsc.close();
        }
        if (spark != null) {
            spark.close();
        }
    }
    
    /**
     * 主测试方法
     */
    public static void main(String[] args) {
        RoadStyleTestCases styleTestCases = new RoadStyleTestCases();
        RoadConstructionTestCases roadTestCases = new RoadConstructionTestCases();
        
        try {
            // 生成基础数据
            Dataset<Row> roadData = roadTestCases.generateMockRoadData(1000);
            Dataset<Row> styleData = styleTestCases.generateRoadStyleConfigurations();
            
            // 测试样式匹配
            Dataset<Row> styledRoads = styleTestCases.matchRoadsWithStyles(roadData, styleData);
            
            // 测试动态样式调整
            Dataset<Row> adjustedRoads = styleTestCases.applyDynamicStyleAdjustments(styledRoads);
            
            // 测试样式冲突检测
            styleTestCases.detectAndResolveStyleConflicts(adjustedRoads);
            
            // 测试多层级渲染
            styleTestCases.testMultiLevelStyleRendering(adjustedRoads);
            
            // 测试渲染性能
            styleTestCases.testStyleRenderingPerformance(adjustedRoads, 5);
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            styleTestCases.close();
            roadTestCases.close();
        }
    }
}