import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.functions;

import java.util.*;
import java.util.stream.Collectors;

import static RoadDataModel.*;

/**
 * 复杂场景的综合测试用例
 * 包含大规模数据处理、多城市渲染、性能压力测试等复杂场景
 */
public class ComprehensiveMapRenderingTests {
    
    private SparkSession spark;
    private JavaSparkContext jsc;
    
    public ComprehensiveMapRenderingTests() {
        SparkConf conf = new SparkConf()
                .setAppName("ComprehensiveMapRenderingTests")
                .setMaster("local[*]")
                .set("spark.serializer", "org.apache.spark.serializer.KryoSerializer")
                .set("spark.sql.adaptive.enabled", "true")
                .set("spark.sql.adaptive.coalescePartitions.enabled", "true")
                .set("spark.sql.adaptive.skewJoin.enabled", "true");
        
        this.spark = SparkSession.builder()
                .config(conf)
                .getOrCreate();
        this.jsc = JavaSparkContext.fromSparkContext(spark.sparkContext());
    }
    
    /**
     * 测试用例1：大规模城市道路网络构建
     * 模拟真实城市规模的道路网络数据生成和处理
     */
    public void testLargeScaleCityRoadNetwork() {
        System.out.println("=== 开始大规模城市道路网络构建测试 ===");
        
        // 生成多个城市的道路网络
        String[] cities = {"110000", "310000", "440100", "500000", "330100", "370100", "320100"};
        String[] cityNames = {"北京", "上海", "广州", "重庆", "杭州", "济南", "南京"};
        
        List<Road> allRoads = new ArrayList<>();
        Random random = new Random(42);
        
        for (int cityIndex = 0; cityIndex < cities.length; cityIndex++) {
            String cityCode = cities[cityIndex];
            String cityName = cityNames[cityIndex];
            
            System.out.println("生成 " + cityName + " 道路网络...");
            
            // 每个城市生成不同数量的道路
            int roadCount = 5000 + random.nextInt(10000);
            List<Road> cityRoads = generateCityRoadNetwork(cityCode, cityName, roadCount, random);
            allRoads.addAll(cityRoads);
            
            System.out.println(cityName + " 生成完成，道路数量: " + cityRoads.size());
        }
        
        System.out.println("总道路数量: " + allRoads.size());
        
        // 转换为DataFrame并进行分析
        JavaRDD<Road> roadRDD = jsc.parallelize(allRoads);
        Dataset<Row> roadDF = spark.createDataFrame(roadRDD, Road.class);
        
        // 按城市统计
        System.out.println("各城市道路统计：");
        roadDF.groupBy("cityCode")
              .count()
              .orderBy(functions.desc("count"))
              .show();
        
        // 按道路类型统计
        System.out.println("道路类型分布：");
        roadDF.groupBy("roadType")
              .count()
              .orderBy(functions.desc("count"))
              .show();
        
        // 性能测试
        long startTime = System.currentTimeMillis();
        
        // 复杂查询：找出每个城市最长的道路
        Dataset<Row> longestRoads = roadDF.groupBy("cityCode")
            .agg(functions.max("length").alias("max_length"))
            .join(roadDF, "cityCode")
            .filter(roadDF.col("length").equalTo(functions.col("max_length")))
            .select("cityCode", "roadId", "roadName", "length");
        
        longestRoads.show(false);
        
        long endTime = System.currentTimeMillis();
        System.out.println("复杂查询耗时: " + (endTime - startTime) + "ms");
    }
    
    /**
     * 测试用例2：多层级地图渲染性能测试
     * 测试不同缩放级别下的渲染性能
     */
    public void testMultiLevelRenderingPerformance() {
        System.out.println("=== 开始多层级地图渲染性能测试 ===");
        
        // 生成测试数据
        Dataset<Row> roadData = generateLargeScaleTestData(50000);
        
        // 测试不同缩放级别的性能
        for (int zoomLevel = 1; zoomLevel <= 10; zoomLevel++) {
            System.out.println("测试缩放级别: " + zoomLevel);
            
            long startTime = System.currentTimeMillis();
            
            // 根据缩放级别过滤道路
            Dataset<Row> filteredRoads = filterRoadsByZoomLevel(roadData, zoomLevel);
            
            // 应用样式
            Dataset<Row> styledRoads = applyStylesToRoads(filteredRoads);
            
            // 触发计算
            long roadCount = styledRoads.count();
            
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            
            System.out.println("缩放级别 " + zoomLevel + ": " + roadCount + " 条道路, 耗时: " + duration + "ms");
            
            // 内存使用情况
            long memoryUsed = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
            System.out.println("内存使用: " + (memoryUsed / 1024 / 1024) + "MB");
        }
    }
    
    /**
     * 测试用例3：道路网络拓扑分析
     * 分析道路之间的连接关系和网络特征
     */
    public void testRoadNetworkTopologyAnalysis() {
        System.out.println("=== 开始道路网络拓扑分析测试 ===");
        
        // 生成道路网络数据
        Dataset<Row> roadData = generateNetworkTestData(10000);
        
        // 分析道路密度
        System.out.println("道路密度分析：");
        roadData.groupBy("cityCode")
               .agg(
                   functions.count("*").alias("road_count"),
                   functions.avg("length").alias("avg_length"),
                   functions.sum("length").alias("total_length")
               )
               .withColumn("density", functions.col("road_count").divide(1000)) // 假设每1000平方公里
               .orderBy(functions.desc("density"))
               .show();
        
        // 分析道路类型分布
        System.out.println("道路类型分布分析：");
        roadData.groupBy("cityCode", "roadType")
               .count()
               .groupBy("cityCode")
               .pivot("roadType")
               .agg(functions.first("count"))
               .na.fill(0)
               .show();
        
        // 分析单行道比例
        System.out.println("单行道比例分析：");
        roadData.groupBy("cityCode")
               .agg(
                   functions.count("*").alias("total_roads"),
                   functions.sum(functions.when(roadData.col("isOneWay"), 1).otherwise(0)).alias("one_way_roads")
               )
               .withColumn("one_way_ratio", functions.col("one_way_roads").divide(functions.col("total_roads")))
               .orderBy(functions.desc("one_way_ratio"))
               .show();
    }
    
    /**
     * 测试用例4：大数据量压力测试
     * 测试系统在处理超大数据量时的性能表现
     */
    public void testBigDataStressTest() {
        System.out.println("=== 开始大数据量压力测试 ===");
        
        int[] dataSizes = {10000, 50000, 100000, 200000};
        
        for (int size : dataSizes) {
            System.out.println("测试数据量: " + size);
            
            long startTime = System.currentTimeMillis();
            
            // 生成数据
            Dataset<Row> testData = generateLargeScaleTestData(size);
            long generateTime = System.currentTimeMillis();
            System.out.println("数据生成耗时: " + (generateTime - startTime) + "ms");
            
            // 数据清洗
            Dataset<Row> cleanedData = cleanRoadData(testData);
            long cleanTime = System.currentTimeMillis();
            System.out.println("数据清洗耗时: " + (cleanTime - generateTime) + "ms");
            
            // 复杂聚合查询
            Dataset<Row> aggregatedData = performComplexAggregations(cleanedData);
            long aggTime = System.currentTimeMillis();
            System.out.println("聚合查询耗时: " + (aggTime - cleanTime) + "ms");
            
            // 样式应用
            Dataset<Row> styledData = applyStylesToRoads(aggregatedData);
            long styleTime = System.currentTimeMillis();
            System.out.println("样式应用耗时: " + (styleTime - aggTime) + "ms");
            
            // 触发计算
            long resultCount = styledData.count();
            long endTime = System.currentTimeMillis();
            
            long totalTime = endTime - startTime;
            double throughput = size * 1000.0 / totalTime;
            
            System.out.println("总耗时: " + totalTime + "ms");
            System.out.println("处理速度: " + String.format("%.2f", throughput) + " 条/秒");
            System.out.println("结果数量: " + resultCount);
            System.out.println("---");
        }
    }
    
    /**
     * 测试用例5：内存优化和缓存策略测试
     * 测试不同缓存策略对性能的影响
     */
    public void testMemoryOptimizationAndCaching() {
        System.out.println("=== 开始内存优化和缓存策略测试 ===");
        
        // 生成测试数据
        Dataset<Row> roadData = generateLargeScaleTestData(100000);
        
        // 测试无缓存
        System.out.println("测试无缓存性能：");
        long startTime = System.currentTimeMillis();
        
        Dataset<Row> result1 = roadData.filter(roadData.col("roadType").equalTo("HIGHWAY"))
                                     .groupBy("cityCode")
                                     .agg(functions.count("*").alias("highway_count"));
        long count1 = result1.count();
        
        long endTime = System.currentTimeMillis();
        System.out.println("无缓存耗时: " + (endTime - startTime) + "ms, 结果: " + count1);
        
        // 测试内存缓存
        System.out.println("测试内存缓存性能：");
        roadData.cache();
        
        startTime = System.currentTimeMillis();
        
        Dataset<Row> result2 = roadData.filter(roadData.col("roadType").equalTo("HIGHWAY"))
                                     .groupBy("cityCode")
                                     .agg(functions.count("*").alias("highway_count"));
        long count2 = result2.count();
        
        endTime = System.currentTimeMillis();
        System.out.println("内存缓存耗时: " + (endTime - startTime) + "ms, 结果: " + count2);
        
        // 测试磁盘缓存
        System.out.println("测试磁盘缓存性能：");
        roadData.persist(org.apache.spark.storage.StorageLevel.DISK_ONLY());
        
        startTime = System.currentTimeMillis();
        
        Dataset<Row> result3 = roadData.filter(roadData.col("roadType").equalTo("HIGHWAY"))
                                     .groupBy("cityCode")
                                     .agg(functions.count("*").alias("highway_count"));
        long count3 = result3.count();
        
        endTime = System.currentTimeMillis();
        System.out.println("磁盘缓存耗时: " + (endTime - startTime) + "ms, 结果: " + count3);
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 生成城市道路网络
     */
    private List<Road> generateCityRoadNetwork(String cityCode, String cityName, int roadCount, Random random) {
        List<Road> roads = new ArrayList<>();
        RoadType[] types = RoadType.values();
        String[] roadNames = {"中山路", "解放路", "人民路", "建设路", "和平路", "胜利路", "光明路", "友谊路"};
        
        for (int i = 0; i < roadCount; i++) {
            RoadType roadType = types[random.nextInt(types.length)];
            String roadName = roadNames[random.nextInt(roadNames.length)] + (i % 1000);
            
            List<Coordinate> coordinates = generateCityCoordinates(cityCode, random);
            double length = calculateRoadLength(coordinates);
            int laneCount = getLaneCountByRoadType(roadType, random);
            boolean isOneWay = random.nextDouble() < 0.3;
            int speedLimit = roadType.getDefaultSpeedLimit() + random.nextInt(20) - 10;
            speedLimit = Math.max(20, Math.min(120, speedLimit));
            
            Road road = new Road(
                cityCode + "_ROAD_" + String.format("%06d", i),
                roadName,
                roadType,
                coordinates,
                length,
                laneCount,
                isOneWay,
                cityCode,
                speedLimit
            );
            
            roads.add(road);
        }
        
        return roads;
    }
    
    /**
     * 生成城市坐标
     */
    private List<Coordinate> generateCityCoordinates(String cityCode, Random random) {
        List<Coordinate> coordinates = new ArrayList<>();
        
        // 根据城市设置基础坐标
        double baseLon, baseLat;
        switch (cityCode) {
            case "110000": baseLon = 116.4074; baseLat = 39.9042; break;
            case "310000": baseLon = 121.4737; baseLat = 31.2304; break;
            case "440100": baseLon = 113.2644; baseLat = 23.1291; break;
            case "500000": baseLon = 106.5516; baseLat = 29.5630; break;
            case "330100": baseLon = 120.1551; baseLat = 30.2741; break;
            case "370100": baseLon = 117.0009; baseLat = 36.6758; break;
            case "320100": baseLon = 118.7674; baseLat = 32.0415; break;
            default: baseLon = 116.4074; baseLat = 39.9042;
        }
        
        int pointCount = 3 + random.nextInt(8);
        for (int i = 0; i < pointCount; i++) {
            double lon = baseLon + (random.nextDouble() - 0.5) * 0.2;
            double lat = baseLat + (random.nextDouble() - 0.5) * 0.2;
            double alt = random.nextDouble() * 200;
            coordinates.add(new Coordinate(lon, lat, alt));
        }
        
        return coordinates;
    }
    
    /**
     * 计算道路长度
     */
    private double calculateRoadLength(List<Coordinate> coordinates) {
        if (coordinates.size() < 2) return 0.0;
        
        double totalLength = 0.0;
        for (int i = 1; i < coordinates.size(); i++) {
            Coordinate prev = coordinates.get(i - 1);
            Coordinate curr = coordinates.get(i);
            
            double dx = curr.getLongitude() - prev.getLongitude();
            double dy = curr.getLatitude() - prev.getLatitude();
            double distance = Math.sqrt(dx * dx + dy * dy) * 111000;
            totalLength += distance;
        }
        
        return totalLength;
    }
    
    /**
     * 根据道路类型获取车道数
     */
    private int getLaneCountByRoadType(RoadType roadType, Random random) {
        switch (roadType) {
            case HIGHWAY: return 4 + random.nextInt(4);
            case NATIONAL_ROAD: return 2 + random.nextInt(3);
            case PROVINCIAL_ROAD: return 2 + random.nextInt(2);
            case URBAN_ROAD: return 2 + random.nextInt(4);
            case COUNTY_ROAD: return 1 + random.nextInt(2);
            case RESIDENTIAL_ROAD: return 1 + random.nextInt(2);
            case PEDESTRIAN_WALK:
            case BICYCLE_LANE: return 1;
            default: return 2;
        }
    }
    
    /**
     * 生成大规模测试数据
     */
    private Dataset<Row> generateLargeScaleTestData(int count) {
        List<Road> roads = new ArrayList<>();
        Random random = new Random(42);
        String[] cities = {"110000", "310000", "440100", "500000", "330100"};
        RoadType[] types = RoadType.values();
        
        for (int i = 0; i < count; i++) {
            String city = cities[random.nextInt(cities.length)];
            RoadType type = types[random.nextInt(types.length)];
            
            List<Coordinate> coords = new ArrayList<>();
            for (int j = 0; j < 3 + random.nextInt(5); j++) {
                double lng = 116 + random.nextDouble() * 0.5;
                double lat = 39 + random.nextDouble() * 0.5;
                coords.add(new Coordinate(lng, lat));
            }
            
            Road road = new Road(
                "ROAD_" + i,
                "测试道路" + i,
                type,
                coords,
                calculateRoadLength(coords),
                2 + random.nextInt(4),
                random.nextBoolean(),
                city,
                type.getDefaultSpeedLimit()
            );
            
            roads.add(road);
        }
        
        JavaRDD<Road> roadRDD = jsc.parallelize(roads);
        return spark.createDataFrame(roadRDD, Road.class);
    }
    
    /**
     * 根据缩放级别过滤道路
     */
    private Dataset<Row> filterRoadsByZoomLevel(Dataset<Row> roadDF, int zoomLevel) {
        switch (zoomLevel) {
            case 1: return roadDF.filter(roadDF.col("roadType").isin("HIGHWAY"));
            case 2: return roadDF.filter(roadDF.col("roadType").isin("HIGHWAY", "NATIONAL_ROAD"));
            case 3: return roadDF.filter(roadDF.col("roadType").isin("HIGHWAY", "NATIONAL_ROAD", "PROVINCIAL_ROAD"));
            case 4: return roadDF.filter(roadDF.col("roadType").isin("HIGHWAY", "NATIONAL_ROAD", "PROVINCIAL_ROAD", "COUNTY_ROAD"));
            case 5: return roadDF.filter(roadDF.col("roadType").isin("HIGHWAY", "NATIONAL_ROAD", "PROVINCIAL_ROAD", "COUNTY_ROAD", "URBAN_ROAD"));
            default: return roadDF;
        }
    }
    
    /**
     * 应用样式到道路
     */
    private Dataset<Row> applyStylesToRoads(Dataset<Row> roadDF) {
        return roadDF.withColumn("styleId", 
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
    }
    
    /**
     * 清洗道路数据
     */
    private Dataset<Row> cleanRoadData(Dataset<Row> roadDF) {
        return roadDF.filter(
            roadDF.col("roadId").isNotNull()
                .and(roadDF.col("roadName").isNotNull())
                .and(roadDF.col("roadType").isNotNull())
                .and(roadDF.col("length").gt(0))
                .and(roadDF.col("laneCount").gt(0))
        ).dropDuplicates("roadId");
    }
    
    /**
     * 执行复杂聚合查询
     */
    private Dataset<Row> performComplexAggregations(Dataset<Row> roadDF) {
        return roadDF.groupBy("cityCode", "roadType")
                   .agg(
                       functions.count("*").alias("road_count"),
                       functions.avg("length").alias("avg_length"),
                       functions.max("length").alias("max_length"),
                       functions.min("length").alias("min_length"),
                       functions.avg("speedLimit").alias("avg_speed"),
                       functions.sum(functions.when(roadDF.col("isOneWay"), 1).otherwise(0)).alias("one_way_count")
                   );
    }
    
    /**
     * 生成网络测试数据
     */
    private Dataset<Row> generateNetworkTestData(int count) {
        return generateLargeScaleTestData(count);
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
        ComprehensiveMapRenderingTests tests = new ComprehensiveMapRenderingTests();
        
        try {
            // 运行所有综合测试
            tests.testLargeScaleCityRoadNetwork();
            tests.testMultiLevelRenderingPerformance();
            tests.testRoadNetworkTopologyAnalysis();
            tests.testBigDataStressTest();
            tests.testMemoryOptimizationAndCaching();
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            tests.close();
        }
    }
}