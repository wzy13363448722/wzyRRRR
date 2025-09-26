import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructField;
import org.apache.spark.sql.types.StructType;
import scala.Tuple2;

import java.util.*;
import java.util.stream.Collectors;

import static RoadDataModel.*;

/**
 * 道路构建相关的Spark测试用例
 * 包含道路数据生成、处理、分析和验证等功能
 */
public class RoadConstructionTestCases {
    
    private SparkSession spark;
    private JavaSparkContext jsc;
    
    public RoadConstructionTestCases() {
        SparkConf conf = new SparkConf()
                .setAppName("RoadConstructionTestCases")
                .setMaster("local[*]")
                .set("spark.serializer", "org.apache.spark.serializer.KryoSerializer")
                .set("spark.sql.adaptive.enabled", "true")
                .set("spark.sql.adaptive.coalescePartitions.enabled", "true");
        
        this.spark = SparkSession.builder()
                .config(conf)
                .getOrCreate();
        this.jsc = JavaSparkContext.fromSparkContext(spark.sparkContext());
    }
    
    /**
     * 测试用例1：生成模拟道路数据
     * 创建不同城市、不同类型的道路数据用于测试
     */
    public Dataset<Row> generateMockRoadData(int roadCount) {
        System.out.println("=== 开始生成模拟道路数据，数量: " + roadCount + " ===");
        
        List<Road> mockRoads = new ArrayList<>();
        String[] cities = {"110000", "310000", "440100", "500000", "330100"}; // 北京、上海、广州、重庆、杭州
        RoadType[] roadTypes = RoadType.values();
        String[] roadNames = {"中山路", "解放路", "人民路", "建设路", "和平路", "胜利路", "光明路", "友谊路"};
        
        Random random = new Random(42); // 固定种子确保可重复性
        
        for (int i = 0; i < roadCount; i++) {
            String cityCode = cities[random.nextInt(cities.length)];
            RoadType roadType = roadTypes[random.nextInt(roadTypes.length)];
            String roadName = roadNames[random.nextInt(roadNames.length)] + (i % 100);
            
            // 生成道路坐标点（模拟真实道路轨迹）
            List<Coordinate> coordinates = generateRoadCoordinates(cityCode, random);
            
            // 计算道路长度
            double length = calculateRoadLength(coordinates);
            
            // 根据道路类型设置车道数
            int laneCount = getLaneCountByRoadType(roadType, random);
            
            // 设置是否单行道
            boolean isOneWay = random.nextDouble() < 0.3; // 30%概率为单行道
            
            // 设置限速
            int speedLimit = roadType.getDefaultSpeedLimit() + random.nextInt(20) - 10;
            speedLimit = Math.max(20, Math.min(120, speedLimit)); // 限制在20-120之间
            
            Road road = new Road(
                "ROAD_" + String.format("%06d", i),
                roadName,
                roadType,
                coordinates,
                length,
                laneCount,
                isOneWay,
                cityCode,
                speedLimit
            );
            
            mockRoads.add(road);
        }
        
        // 转换为DataFrame
        JavaRDD<Road> roadRDD = jsc.parallelize(mockRoads);
        Dataset<Row> roadDF = spark.createDataFrame(roadRDD, Road.class);
        
        System.out.println("道路数据生成完成，共生成 " + roadCount + " 条道路");
        System.out.println("数据预览：");
        roadDF.show(5, false);
        
        return roadDF;
    }
    
    /**
     * 测试用例2：道路数据质量检查和清洗
     * 检查道路数据的完整性、有效性和一致性
     */
    public Dataset<Row> validateAndCleanRoadData(Dataset<Row> roadDF) {
        System.out.println("=== 开始道路数据质量检查和清洗 ===");
        
        long originalCount = roadDF.count();
        System.out.println("原始数据量: " + originalCount);
        
        // 1. 检查必填字段
        Dataset<Row> validRoads = roadDF.filter(
            roadDF.col("roadId").isNotNull()
                .and(roadDF.col("roadName").isNotNull())
                .and(roadDF.col("roadType").isNotNull())
                .and(roadDF.col("cityCode").isNotNull())
        );
        
        // 2. 检查坐标数据有效性
        validRoads = validRoads.filter(
            roadDF.col("coordinates").isNotNull()
        );
        
        // 3. 检查数值范围合理性
        validRoads = validRoads.filter(
            roadDF.col("length").gt(0)
                .and(roadDF.col("laneCount").gt(0))
                .and(roadDF.col("laneCount").leq(8))
                .and(roadDF.col("speedLimit").gt(0))
                .and(roadDF.col("speedLimit").leq(150))
        );
        
        // 4. 去重处理
        validRoads = validRoads.dropDuplicates("roadId");
        
        // 5. 数据标准化
        Dataset<Row> cleanedRoads = validRoads.select(
            roadDF.col("roadId"),
            roadDF.col("roadName"),
            roadDF.col("roadType"),
            roadDF.col("coordinates"),
            roadDF.col("length"),
            roadDF.col("laneCount"),
            roadDF.col("isOneWay"),
            roadDF.col("cityCode"),
            roadDF.col("speedLimit"),
            roadDF.col("timestamp")
        );
        
        long cleanedCount = cleanedRoads.count();
        System.out.println("清洗后数据量: " + cleanedCount);
        System.out.println("数据质量: " + String.format("%.2f%%", (double)cleanedCount / originalCount * 100));
        
        // 6. 数据质量报告
        generateDataQualityReport(cleanedRoads);
        
        return cleanedRoads;
    }
    
    /**
     * 测试用例3：按城市和道路类型分组统计
     * 分析不同城市和道路类型的分布情况
     */
    public void analyzeRoadDistribution(Dataset<Row> roadDF) {
        System.out.println("=== 开始道路分布分析 ===");
        
        // 按城市统计
        System.out.println("按城市统计道路数量：");
        roadDF.groupBy("cityCode")
              .count()
              .orderBy(org.apache.spark.sql.functions.desc("count"))
              .show();
        
        // 按道路类型统计
        System.out.println("按道路类型统计：");
        roadDF.groupBy("roadType")
              .count()
              .orderBy(org.apache.spark.sql.functions.desc("count"))
              .show();
        
        // 按城市和道路类型交叉统计
        System.out.println("按城市和道路类型交叉统计：");
        roadDF.groupBy("cityCode", "roadType")
              .count()
              .orderBy("cityCode", "roadType")
              .show(20, false);
        
        // 统计平均道路长度
        System.out.println("各城市平均道路长度：");
        roadDF.groupBy("cityCode")
              .agg(org.apache.spark.sql.functions.avg("length").alias("avg_length"),
                   org.apache.spark.sql.functions.max("length").alias("max_length"),
                   org.apache.spark.sql.functions.min("length").alias("min_length"))
              .orderBy(org.apache.spark.sql.functions.desc("avg_length"))
              .show();
        
        // 统计车道数分布
        System.out.println("车道数分布：");
        roadDF.groupBy("laneCount")
              .count()
              .orderBy("laneCount")
              .show();
    }
    
    /**
     * 测试用例4：道路网络连通性分析
     * 分析道路之间的连接关系和网络拓扑
     */
    public void analyzeRoadConnectivity(Dataset<Row> roadDF) {
        System.out.println("=== 开始道路网络连通性分析 ===");
        
        // 提取道路端点坐标
        Dataset<Row> roadEndpoints = roadDF.select(
            roadDF.col("roadId"),
            roadDF.col("coordinates"),
            roadDF.col("cityCode")
        );
        
        // 计算道路连接点（简化版本，实际应该基于坐标距离计算）
        JavaRDD<Row> roadRDD = roadEndpoints.toJavaRDD();
        
        // 按城市分组分析
        Map<String, Long> cityRoadCounts = roadRDD.collectAsMap().entrySet().stream()
            .collect(Collectors.groupingBy(
                entry -> entry.getValue().getString(2), // cityCode
                Collectors.counting()
            ));
        
        System.out.println("各城市道路数量：");
        cityRoadCounts.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .forEach(entry -> System.out.println(entry.getKey() + ": " + entry.getValue()));
        
        // 分析单行道比例
        System.out.println("单行道统计：");
        roadDF.groupBy("cityCode")
              .agg(
                  org.apache.spark.sql.functions.count("*").alias("total_roads"),
                  org.apache.spark.sql.functions.sum(
                      org.apache.spark.sql.functions.when(roadDF.col("isOneWay"), 1).otherwise(0)
                  ).alias("one_way_roads")
              )
              .withColumn("one_way_ratio", 
                  org.apache.spark.sql.functions.col("one_way_roads").divide(org.apache.spark.sql.functions.col("total_roads")))
              .orderBy(org.apache.spark.sql.functions.desc("one_way_ratio"))
              .show();
    }
    
    /**
     * 测试用例5：道路性能优化测试
     * 测试大数据量下的道路数据处理性能
     */
    public void performanceTest(int dataSize) {
        System.out.println("=== 开始道路数据处理性能测试 ===");
        System.out.println("测试数据量: " + dataSize);
        
        long startTime = System.currentTimeMillis();
        
        // 生成测试数据
        Dataset<Row> testData = generateMockRoadData(dataSize);
        long generateTime = System.currentTimeMillis();
        System.out.println("数据生成耗时: " + (generateTime - startTime) + "ms");
        
        // 数据清洗
        Dataset<Row> cleanedData = validateAndCleanRoadData(testData);
        long cleanTime = System.currentTimeMillis();
        System.out.println("数据清洗耗时: " + (cleanTime - generateTime) + "ms");
        
        // 复杂查询测试
        long queryStart = System.currentTimeMillis();
        
        // 查询长度超过平均值的道路
        double avgLength = cleanedData.select(org.apache.spark.sql.functions.avg("length")).first().getDouble(0);
        Dataset<Row> longRoads = cleanedData.filter(cleanedData.col("length").gt(avgLength));
        long longRoadsCount = longRoads.count();
        
        // 查询高速路且车道数>=4的道路
        Dataset<Row> highwayRoads = cleanedData.filter(
            cleanedData.col("roadType").equalTo("HIGHWAY")
                .and(cleanedData.col("laneCount").geq(4))
        );
        long highwayCount = highwayRoads.count();
        
        long queryTime = System.currentTimeMillis();
        System.out.println("复杂查询耗时: " + (queryTime - queryStart) + "ms");
        System.out.println("长道路数量: " + longRoadsCount);
        System.out.println("高速公路数量: " + highwayCount);
        
        // 聚合统计测试
        long aggStart = System.currentTimeMillis();
        cleanedData.groupBy("cityCode", "roadType")
                  .agg(
                      org.apache.spark.sql.functions.count("*").alias("count"),
                      org.apache.spark.sql.functions.avg("length").alias("avg_length"),
                      org.apache.spark.sql.functions.avg("speedLimit").alias("avg_speed")
                  )
                  .collect(); // 触发计算
        long aggTime = System.currentTimeMillis();
        System.out.println("聚合统计耗时: " + (aggTime - aggStart) + "ms");
        
        long totalTime = System.currentTimeMillis();
        System.out.println("总耗时: " + (totalTime - startTime) + "ms");
        System.out.println("处理速度: " + String.format("%.2f", dataSize * 1000.0 / (totalTime - startTime)) + " 条/秒");
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 生成道路坐标点
     */
    private List<Coordinate> generateRoadCoordinates(String cityCode, Random random) {
        List<Coordinate> coordinates = new ArrayList<>();
        
        // 根据城市设置基础坐标范围
        double baseLon, baseLat;
        switch (cityCode) {
            case "110000": // 北京
                baseLon = 116.4074;
                baseLat = 39.9042;
                break;
            case "310000": // 上海
                baseLon = 121.4737;
                baseLat = 31.2304;
                break;
            case "440100": // 广州
                baseLon = 113.2644;
                baseLat = 23.1291;
                break;
            case "500000": // 重庆
                baseLon = 106.5516;
                baseLat = 29.5630;
                break;
            case "330100": // 杭州
                baseLon = 120.1551;
                baseLat = 30.2741;
                break;
            default:
                baseLon = 116.4074;
                baseLat = 39.9042;
        }
        
        // 生成3-10个坐标点
        int pointCount = 3 + random.nextInt(8);
        for (int i = 0; i < pointCount; i++) {
            double lon = baseLon + (random.nextDouble() - 0.5) * 0.1; // ±0.05度范围
            double lat = baseLat + (random.nextDouble() - 0.5) * 0.1;
            double alt = random.nextDouble() * 100; // 0-100米海拔
            coordinates.add(new Coordinate(lon, lat, alt));
        }
        
        return coordinates;
    }
    
    /**
     * 计算道路长度（简化版本，实际应该基于坐标计算）
     */
    private double calculateRoadLength(List<Coordinate> coordinates) {
        if (coordinates.size() < 2) return 0.0;
        
        double totalLength = 0.0;
        for (int i = 1; i < coordinates.size(); i++) {
            Coordinate prev = coordinates.get(i - 1);
            Coordinate curr = coordinates.get(i);
            
            // 简化的距离计算（实际应该使用Haversine公式）
            double dx = curr.getLongitude() - prev.getLongitude();
            double dy = curr.getLatitude() - prev.getLatitude();
            double distance = Math.sqrt(dx * dx + dy * dy) * 111000; // 粗略转换为米
            totalLength += distance;
        }
        
        return totalLength;
    }
    
    /**
     * 根据道路类型获取车道数
     */
    private int getLaneCountByRoadType(RoadType roadType, Random random) {
        switch (roadType) {
            case HIGHWAY:
                return 4 + random.nextInt(4); // 4-7车道
            case NATIONAL_ROAD:
                return 2 + random.nextInt(3); // 2-4车道
            case PROVINCIAL_ROAD:
                return 2 + random.nextInt(2); // 2-3车道
            case URBAN_ROAD:
                return 2 + random.nextInt(4); // 2-5车道
            case COUNTY_ROAD:
                return 1 + random.nextInt(2); // 1-2车道
            case RESIDENTIAL_ROAD:
                return 1 + random.nextInt(2); // 1-2车道
            case PEDESTRIAN_WALK:
            case BICYCLE_LANE:
                return 1; // 1车道
            default:
                return 2;
        }
    }
    
    /**
     * 生成数据质量报告
     */
    private void generateDataQualityReport(Dataset<Row> roadDF) {
        System.out.println("=== 数据质量报告 ===");
        
        long totalCount = roadDF.count();
        System.out.println("总数据量: " + totalCount);
        
        // 空值统计
        System.out.println("空值统计:");
        String[] columns = {"roadId", "roadName", "roadType", "cityCode", "length", "laneCount", "speedLimit"};
        for (String col : columns) {
            long nullCount = roadDF.filter(roadDF.col(col).isNull()).count();
            System.out.println("  " + col + ": " + nullCount + " (" + String.format("%.2f%%", (double)nullCount / totalCount * 100) + ")");
        }
        
        // 数值范围统计
        System.out.println("数值范围统计:");
        roadDF.select(
            org.apache.spark.sql.functions.min("length").alias("min_length"),
            org.apache.spark.sql.functions.max("length").alias("max_length"),
            org.apache.spark.sql.functions.avg("length").alias("avg_length"),
            org.apache.spark.sql.functions.min("laneCount").alias("min_lanes"),
            org.apache.spark.sql.functions.max("laneCount").alias("max_lanes"),
            org.apache.spark.sql.functions.avg("laneCount").alias("avg_lanes")
        ).show();
        
        System.out.println("数据质量报告生成完成");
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
        RoadConstructionTestCases testCases = new RoadConstructionTestCases();
        
        try {
            // 测试1: 生成模拟数据
            Dataset<Row> roadData = testCases.generateMockRoadData(1000);
            
            // 测试2: 数据清洗
            Dataset<Row> cleanedData = testCases.validateAndCleanRoadData(roadData);
            
            // 测试3: 分布分析
            testCases.analyzeRoadDistribution(cleanedData);
            
            // 测试4: 连通性分析
            testCases.analyzeRoadConnectivity(cleanedData);
            
            // 测试5: 性能测试
            testCases.performanceTest(5000);
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            testCases.close();
        }
    }
}