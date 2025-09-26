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
 * 地图渲染相关的工具类
 * 提供坐标转换、空间计算、渲染优化等实用功能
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
     * 坐标转换工具类
     * 支持WGS84、GCJ02、BD09等坐标系之间的转换
     */
    public static class CoordinateConverter {
        
        private static final double PI = 3.1415926535897932384626;
        private static final double A = 6378245.0; // 长半轴
        private static final double EE = 0.00669342162296594323; // 偏心率平方
        
        /**
         * WGS84转GCJ02（火星坐标系）
         */
        public static Coordinate wgs84ToGcj02(Coordinate wgs84) {
            double lng = wgs84.getLongitude();
            double lat = wgs84.getLatitude();
            
            if (isOutOfChina(lng, lat)) {
                return new Coordinate(lng, lat);
            }
            
            double dLat = transformLat(lng - 105.0, lat - 35.0);
            double dLng = transformLng(lng - 105.0, lat - 35.0);
            
            double radLat = lat / 180.0 * PI;
            double magic = Math.sin(radLat);
            magic = 1 - EE * magic * magic;
            double sqrtMagic = Math.sqrt(magic);
            
            dLat = (dLat * 180.0) / ((A * (1 - EE)) / (magic * sqrtMagic) * PI);
            dLng = (dLng * 180.0) / (A / sqrtMagic * Math.cos(radLat) * PI);
            
            return new Coordinate(lng + dLng, lat + dLat);
        }
        
        /**
         * GCJ02转WGS84
         */
        public static Coordinate gcj02ToWgs84(Coordinate gcj02) {
            double lng = gcj02.getLongitude();
            double lat = gcj02.getLatitude();
            
            if (isOutOfChina(lng, lat)) {
                return new Coordinate(lng, lat);
            }
            
            double dLat = transformLat(lng - 105.0, lat - 35.0);
            double dLng = transformLng(lng - 105.0, lat - 35.0);
            
            double radLat = lat / 180.0 * PI;
            double magic = Math.sin(radLat);
            magic = 1 - EE * magic * magic;
            double sqrtMagic = Math.sqrt(magic);
            
            dLat = (dLat * 180.0) / ((A * (1 - EE)) / (magic * sqrtMagic) * PI);
            dLng = (dLng * 180.0) / (A / sqrtMagic * Math.cos(radLat) * PI);
            
            return new Coordinate(lng - dLng, lat - dLat);
        }
        
        /**
         * GCJ02转BD09（百度坐标系）
         */
        public static Coordinate gcj02ToBd09(Coordinate gcj02) {
            double z = Math.sqrt(gcj02.getLongitude() * gcj02.getLongitude() + 
                               gcj02.getLatitude() * gcj02.getLatitude()) + 0.00002 * 
                      Math.sin(gcj02.getLatitude() * PI * 3000.0 / 180.0);
            double theta = Math.atan2(gcj02.getLatitude(), gcj02.getLongitude()) + 
                          0.000003 * Math.cos(gcj02.getLongitude() * PI * 3000.0 / 180.0);
            
            double lng = z * Math.cos(theta) + 0.0065;
            double lat = z * Math.sin(theta) + 0.006;
            
            return new Coordinate(lng, lat);
        }
        
        /**
         * BD09转GCJ02
         */
        public static Coordinate bd09ToGcj02(Coordinate bd09) {
            double x = bd09.getLongitude() - 0.0065;
            double y = bd09.getLatitude() - 0.006;
            double z = Math.sqrt(x * x + y * y) - 0.00002 * Math.sin(y * PI * 3000.0 / 180.0);
            double theta = Math.atan2(y, x) - 0.000003 * Math.cos(x * PI * 3000.0 / 180.0);
            
            double lng = z * Math.cos(theta);
            double lat = z * Math.sin(theta);
            
            return new Coordinate(lng, lat);
        }
        
        private static boolean isOutOfChina(double lng, double lat) {
            return lng < 72.004 || lng > 137.8347 || lat < 0.8293 || lat > 55.8271;
        }
        
        private static double transformLat(double lng, double lat) {
            double ret = -100.0 + 2.0 * lng + 3.0 * lat + 0.2 * lat * lat + 
                        0.1 * lng * lat + 0.2 * Math.sqrt(Math.abs(lng));
            ret += (20.0 * Math.sin(6.0 * lng * PI) + 20.0 * Math.sin(2.0 * lng * PI)) * 2.0 / 3.0;
            ret += (20.0 * Math.sin(lat * PI) + 40.0 * Math.sin(lat / 3.0 * PI)) * 2.0 / 3.0;
            ret += (160.0 * Math.sin(lat / 12.0 * PI) + 320 * Math.sin(lat * PI / 30.0)) * 2.0 / 3.0;
            return ret;
        }
        
        private static double transformLng(double lng, double lat) {
            double ret = 300.0 + lng + 2.0 * lat + 0.1 * lng * lng + 
                        0.1 * lng * lat + 0.1 * Math.sqrt(Math.abs(lng));
            ret += (20.0 * Math.sin(6.0 * lng * PI) + 20.0 * Math.sin(2.0 * lng * PI)) * 2.0 / 3.0;
            ret += (20.0 * Math.sin(lng * PI) + 40.0 * Math.sin(lng / 3.0 * PI)) * 2.0 / 3.0;
            ret += (150.0 * Math.sin(lng / 12.0 * PI) + 300.0 * Math.sin(lng / 30.0 * PI)) * 2.0 / 3.0;
            return ret;
        }
    }
    
    /**
     * 空间计算工具类
     * 提供距离计算、面积计算、空间关系判断等功能
     */
    public static class SpatialCalculator {
        
        private static final double EARTH_RADIUS = 6371000; // 地球半径（米）
        
        /**
         * 计算两点间的Haversine距离
         */
        public static double calculateDistance(Coordinate point1, Coordinate point2) {
            double lat1Rad = Math.toRadians(point1.getLatitude());
            double lat2Rad = Math.toRadians(point2.getLatitude());
            double deltaLatRad = Math.toRadians(point2.getLatitude() - point1.getLatitude());
            double deltaLngRad = Math.toRadians(point2.getLongitude() - point1.getLongitude());
            
            double a = Math.sin(deltaLatRad / 2) * Math.sin(deltaLatRad / 2) +
                      Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                      Math.sin(deltaLngRad / 2) * Math.sin(deltaLngRad / 2);
            double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
            
            return EARTH_RADIUS * c;
        }
        
        /**
         * 计算道路总长度
         */
        public static double calculateRoadLength(List<Coordinate> coordinates) {
            if (coordinates.size() < 2) return 0.0;
            
            double totalLength = 0.0;
            for (int i = 1; i < coordinates.size(); i++) {
                totalLength += calculateDistance(coordinates.get(i - 1), coordinates.get(i));
            }
            return totalLength;
        }
        
        /**
         * 计算多边形面积（使用Shoelace公式）
         */
        public static double calculatePolygonArea(List<Coordinate> coordinates) {
            if (coordinates.size() < 3) return 0.0;
            
            double area = 0.0;
            int n = coordinates.size();
            
            for (int i = 0; i < n; i++) {
                int j = (i + 1) % n;
                area += coordinates.get(i).getLongitude() * coordinates.get(j).getLatitude();
                area -= coordinates.get(j).getLongitude() * coordinates.get(i).getLatitude();
            }
            
            return Math.abs(area) / 2.0 * 111000 * 111000; // 粗略转换为平方米
        }
        
        /**
         * 判断点是否在多边形内部
         */
        public static boolean isPointInPolygon(Coordinate point, List<Coordinate> polygon) {
            int n = polygon.size();
            boolean inside = false;
            
            for (int i = 0, j = n - 1; i < n; j = i++) {
                if (((polygon.get(i).getLatitude() > point.getLatitude()) != 
                     (polygon.get(j).getLatitude() > point.getLatitude())) &&
                    (point.getLongitude() < (polygon.get(j).getLongitude() - polygon.get(i).getLongitude()) * 
                     (point.getLatitude() - polygon.get(i).getLatitude()) / 
                     (polygon.get(j).getLatitude() - polygon.get(i).getLatitude()) + 
                     polygon.get(i).getLongitude())) {
                    inside = !inside;
                }
            }
            
            return inside;
        }
        
        /**
         * 计算边界框
         */
        public static BoundingBox calculateBoundingBox(List<Coordinate> coordinates) {
            if (coordinates.isEmpty()) return null;
            
            double minLng = coordinates.get(0).getLongitude();
            double maxLng = coordinates.get(0).getLongitude();
            double minLat = coordinates.get(0).getLatitude();
            double maxLat = coordinates.get(0).getLatitude();
            
            for (Coordinate coord : coordinates) {
                minLng = Math.min(minLng, coord.getLongitude());
                maxLng = Math.max(maxLng, coord.getLongitude());
                minLat = Math.min(minLat, coord.getLatitude());
                maxLat = Math.max(maxLat, coord.getLatitude());
            }
            
            return new BoundingBox(minLng, minLat, maxLng, maxLat);
        }
    }
    
    /**
     * 边界框类
     */
    public static class BoundingBox implements Serializable {
        private double minLng;
        private double minLat;
        private double maxLng;
        private double maxLat;
        
        public BoundingBox(double minLng, double minLat, double maxLng, double maxLat) {
            this.minLng = minLng;
            this.minLat = minLat;
            this.maxLng = maxLng;
            this.maxLat = maxLat;
        }
        
        public double getMinLng() { return minLng; }
        public double getMinLat() { return minLat; }
        public double getMaxLng() { return maxLng; }
        public double getMaxLat() { return maxLat; }
        
        public double getWidth() { return maxLng - minLng; }
        public double getHeight() { return maxLat - minLat; }
        
        public Coordinate getCenter() {
            return new Coordinate((minLng + maxLng) / 2, (minLat + maxLat) / 2);
        }
        
        @Override
        public String toString() {
            return "BoundingBox{" +
                    "minLng=" + minLng +
                    ", minLat=" + minLat +
                    ", maxLng=" + maxLng +
                    ", maxLat=" + maxLat +
                    '}';
        }
    }
    
    /**
     * 渲染优化工具类
     * 提供LOD（细节层次）管理、视锥剔除、批处理等功能
     */
    public static class RenderingOptimizer {
        
        /**
         * 根据缩放级别过滤道路
         */
        public static Dataset<Row> filterRoadsByZoomLevel(Dataset<Row> roadDF, int zoomLevel) {
            Dataset<Row> filteredRoads = roadDF;
            
            switch (zoomLevel) {
                case 1: // 国家级别
                    filteredRoads = roadDF.filter(roadDF.col("roadType").isin("HIGHWAY"));
                    break;
                case 2: // 省级别
                    filteredRoads = roadDF.filter(roadDF.col("roadType").isin("HIGHWAY", "NATIONAL_ROAD"));
                    break;
                case 3: // 市级别
                    filteredRoads = roadDF.filter(roadDF.col("roadType").isin("HIGHWAY", "NATIONAL_ROAD", "PROVINCIAL_ROAD"));
                    break;
                case 4: // 区级别
                    filteredRoads = roadDF.filter(roadDF.col("roadType").isin("HIGHWAY", "NATIONAL_ROAD", "PROVINCIAL_ROAD", "COUNTY_ROAD"));
                    break;
                case 5: // 街道级别
                    filteredRoads = roadDF.filter(roadDF.col("roadType").isin("HIGHWAY", "NATIONAL_ROAD", "PROVINCIAL_ROAD", "COUNTY_ROAD", "URBAN_ROAD"));
                    break;
                case 6: // 详细级别
                    // 显示所有道路
                    break;
            }
            
            return filteredRoads;
        }
        
        /**
         * 视锥剔除 - 根据视野范围过滤道路
         */
        public static Dataset<Row> frustumCulling(Dataset<Row> roadDF, BoundingBox viewBounds) {
            return roadDF.filter(
                roadDF.col("minLng").leq(viewBounds.getMaxLng())
                .and(roadDF.col("maxLng").geq(viewBounds.getMinLng()))
                .and(roadDF.col("minLat").leq(viewBounds.getMaxLat()))
                .and(roadDF.col("maxLat").geq(viewBounds.getMinLat()))
            );
        }
        
        /**
         * 道路简化 - 根据距离阈值简化道路几何
         */
        public static List<Coordinate> simplifyRoadGeometry(List<Coordinate> coordinates, double tolerance) {
            if (coordinates.size() <= 2) return coordinates;
            
            List<Coordinate> simplified = new ArrayList<>();
            simplified.add(coordinates.get(0));
            
            for (int i = 1; i < coordinates.size() - 1; i++) {
                double distance = SpatialCalculator.calculateDistance(
                    simplified.get(simplified.size() - 1), 
                    coordinates.get(i)
                );
                
                if (distance > tolerance) {
                    simplified.add(coordinates.get(i));
                }
            }
            
            simplified.add(coordinates.get(coordinates.size() - 1));
            return simplified;
        }
        
        /**
         * 批处理优化 - 将道路按区域分组进行批处理
         */
        public static Map<String, List<Road>> batchRoadsByRegion(List<Road> roads, int batchSize) {
            Map<String, List<Road>> batches = new HashMap<>();
            
            for (int i = 0; i < roads.size(); i += batchSize) {
                int endIndex = Math.min(i + batchSize, roads.size());
                List<Road> batch = roads.subList(i, endIndex);
                
                // 按城市分组
                String cityCode = batch.get(0).getCityCode();
                batches.computeIfAbsent(cityCode, k -> new ArrayList<>()).addAll(batch);
            }
            
            return batches;
        }
    }
    
    /**
     * 地图瓦片工具类
     * 提供瓦片坐标计算、瓦片生成等功能
     */
    public static class TileUtils {
        
        /**
         * 经纬度转瓦片坐标
         */
        public static TileCoordinate latLngToTile(double lat, double lng, int zoom) {
            int x = (int) Math.floor((lng + 180.0) / 360.0 * Math.pow(2, zoom));
            int y = (int) Math.floor((1.0 - Math.log(Math.tan(Math.toRadians(lat)) + 
                1.0 / Math.cos(Math.toRadians(lat))) / Math.PI) / 2.0 * Math.pow(2, zoom));
            
            return new TileCoordinate(x, y, zoom);
        }
        
        /**
         * 瓦片坐标转经纬度
         */
        public static Coordinate tileToLatLng(int x, int y, int zoom) {
            double lng = x / Math.pow(2, zoom) * 360.0 - 180.0;
            double lat = Math.atan(Math.sinh(Math.PI * (1 - 2 * y / Math.pow(2, zoom))));
            lat = Math.toDegrees(lat);
            
            return new Coordinate(lng, lat);
        }
        
        /**
         * 计算瓦片边界框
         */
        public static BoundingBox getTileBounds(int x, int y, int zoom) {
            Coordinate topLeft = tileToLatLng(x, y, zoom);
            Coordinate bottomRight = tileToLatLng(x + 1, y + 1, zoom);
            
            return new BoundingBox(
                topLeft.getLongitude(),
                bottomRight.getLatitude(),
                bottomRight.getLongitude(),
                topLeft.getLatitude()
            );
        }
    }
    
    /**
     * 瓦片坐标类
     */
    public static class TileCoordinate implements Serializable {
        private int x;
        private int y;
        private int zoom;
        
        public TileCoordinate(int x, int y, int zoom) {
            this.x = x;
            this.y = y;
            this.zoom = zoom;
        }
        
        public int getX() { return x; }
        public int getY() { return y; }
        public int getZoom() { return zoom; }
        
        @Override
        public String toString() {
            return "TileCoordinate{" +
                    "x=" + x +
                    ", y=" + y +
                    ", zoom=" + zoom +
                    '}';
        }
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