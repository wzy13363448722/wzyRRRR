package com.maprendering.test;

import com.maprendering.calculator.SpatialCalculator;
import com.maprendering.converter.CoordinateConverter;
import com.maprendering.model.*;
import com.maprendering.optimizer.RenderingOptimizer;
import com.maprendering.utils.TileUtils;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;

import java.util.*;

/**
 * 地图渲染相关的工具类测试
 * 提供坐标转换、空间计算、渲染优化等实用功能的测试
 */
public class MapRenderingUtils {
    
    private SparkSession spark;
    private JavaSparkContext jsc;
    
    public MapRenderingUtils() {
        SparkConf conf = new SparkConf()
                .setAppName("MapRenderingUtils")
                .setMaster("local[*]")
                .set("spark.serializer", "org.apache.spark.serializer.KryoSerializer");
        
        this.spark = SparkSession.builder()
                .config(conf)
                .getOrCreate();
        this.jsc = JavaSparkContext.fromSparkContext(spark.sparkContext());
    }
    
    /**
     * 测试用例：坐标转换测试
     */
    public void testCoordinateConversion() {
        System.out.println("=== 开始坐标转换测试 ===");
        
        // 测试WGS84转GCJ02
        Coordinate wgs84 = new Coordinate(116.4074, 39.9042); // 北京天安门
        Coordinate gcj02 = CoordinateConverter.wgs84ToGcj02(wgs84);
        System.out.println("WGS84: " + wgs84);
        System.out.println("GCJ02: " + gcj02);
        
        // 测试GCJ02转BD09
        Coordinate bd09 = CoordinateConverter.gcj02ToBd09(gcj02);
        System.out.println("BD09: " + bd09);
        
        // 测试反向转换
        Coordinate backToGcj02 = CoordinateConverter.bd09ToGcj02(bd09);
        Coordinate backToWgs84 = CoordinateConverter.gcj02ToWgs84(backToGcj02);
        System.out.println("反向转换WGS84: " + backToWgs84);
        
        // 计算转换误差
        double error = SpatialCalculator.calculateDistance(wgs84, backToWgs84);
        System.out.println("转换误差: " + String.format("%.2f", error) + " 米");
    }
    
    /**
     * 测试用例：空间计算测试
     */
    public void testSpatialCalculations() {
        System.out.println("=== 开始空间计算测试 ===");
        
        // 测试距离计算
        Coordinate beijing = new Coordinate(116.4074, 39.9042);
        Coordinate shanghai = new Coordinate(121.4737, 31.2304);
        double distance = SpatialCalculator.calculateDistance(beijing, shanghai);
        System.out.println("北京到上海距离: " + String.format("%.2f", distance / 1000) + " 公里");
        
        // 测试道路长度计算
        List<Coordinate> roadCoords = Arrays.asList(
            new Coordinate(116.4074, 39.9042),
            new Coordinate(116.4084, 39.9052),
            new Coordinate(116.4094, 39.9062)
        );
        double roadLength = SpatialCalculator.calculateRoadLength(roadCoords);
        System.out.println("道路长度: " + String.format("%.2f", roadLength) + " 米");
        
        // 测试边界框计算
        BoundingBox bbox = SpatialCalculator.calculateBoundingBox(roadCoords);
        System.out.println("边界框: " + bbox);
        System.out.println("中心点: " + bbox.getCenter());
    }
    
    /**
     * 测试用例：渲染优化测试
     */
    public void testRenderingOptimization() {
        System.out.println("=== 开始渲染优化测试 ===");
        
        // 生成测试数据
        List<Road> testRoads = generateTestRoads(1000);
        
        // 测试LOD过滤
        Dataset<Row> roadDF = spark.createDataFrame(jsc.parallelize(testRoads), Road.class);
        
        for (int zoomLevel = 1; zoomLevel <= 6; zoomLevel++) {
            Dataset<Row> filtered = RenderingOptimizer.filterRoadsByZoomLevel(roadDF, zoomLevel);
            long count = filtered.count();
            System.out.println("缩放级别 " + zoomLevel + " 道路数量: " + count);
        }
        
        // 测试道路简化
        List<Coordinate> complexRoad = generateComplexRoad();
        List<Coordinate> simplified = RenderingOptimizer.simplifyRoadGeometry(complexRoad, 10.0);
        System.out.println("原始点数: " + complexRoad.size() + ", 简化后点数: " + simplified.size());
        
        // 测试批处理
        Map<String, List<Road>> batches = RenderingOptimizer.batchRoadsByRegion(testRoads, 100);
        System.out.println("批处理结果: " + batches.size() + " 个批次");
        batches.forEach((city, roads) -> 
            System.out.println("城市 " + city + ": " + roads.size() + " 条道路"));
    }
    
    /**
     * 测试用例：瓦片系统测试
     */
    public void testTileSystem() {
        System.out.println("=== 开始瓦片系统测试 ===");
        
        // 测试经纬度转瓦片坐标
        Coordinate beijing = new Coordinate(116.4074, 39.9042);
        for (int zoom = 1; zoom <= 10; zoom++) {
            TileCoordinate tile = TileUtils.latLngToTile(beijing.getLatitude(), beijing.getLongitude(), zoom);
            System.out.println("缩放级别 " + zoom + ": " + tile);
        }
        
        // 测试瓦片边界框
        TileCoordinate tile = new TileCoordinate(109, 49, 7);
        BoundingBox bounds = TileUtils.getTileBounds(tile.getX(), tile.getY(), tile.getZoom());
        System.out.println("瓦片 " + tile + " 边界框: " + bounds);
        
        // 测试反向转换
        Coordinate center = TileUtils.tileToLatLng(tile.getX(), tile.getY(), tile.getZoom());
        System.out.println("瓦片中心点: " + center);
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 生成测试道路数据
     */
    private List<Road> generateTestRoads(int count) {
        List<Road> roads = new ArrayList<>();
        Random random = new Random(42);
        String[] cities = {"110000", "310000", "440100"};
        RoadType[] types = RoadType.values();
        
        for (int i = 0; i < count; i++) {
            String city = cities[random.nextInt(cities.length)];
            RoadType type = types[random.nextInt(types.length)];
            
            List<Coordinate> coords = new ArrayList<>();
            for (int j = 0; j < 3 + random.nextInt(5); j++) {
                double lng = 116 + random.nextDouble() * 0.1;
                double lat = 39 + random.nextDouble() * 0.1;
                coords.add(new Coordinate(lng, lat));
            }
            
            Road road = new Road(
                "ROAD_" + i,
                "测试道路" + i,
                type,
                coords,
                SpatialCalculator.calculateRoadLength(coords),
                2 + random.nextInt(4),
                random.nextBoolean(),
                city,
                type.getDefaultSpeedLimit()
            );
            
            roads.add(road);
        }
        
        return roads;
    }
    
    /**
     * 生成复杂道路几何
     */
    private List<Coordinate> generateComplexRoad() {
        List<Coordinate> coords = new ArrayList<>();
        Random random = new Random(42);
        
        for (int i = 0; i < 100; i++) {
            double lng = 116.4 + i * 0.001 + random.nextGaussian() * 0.0001;
            double lat = 39.9 + i * 0.001 + random.nextGaussian() * 0.0001;
            coords.add(new Coordinate(lng, lat));
        }
        
        return coords;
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
        MapRenderingUtils utils = new MapRenderingUtils();
        
        try {
            // 运行所有测试
            utils.testCoordinateConversion();
            utils.testSpatialCalculations();
            utils.testRenderingOptimization();
            utils.testTileSystem();
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            utils.close();
        }
    }
}