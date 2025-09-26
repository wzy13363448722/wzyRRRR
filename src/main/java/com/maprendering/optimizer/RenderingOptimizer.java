package com.maprendering.optimizer;

import com.maprendering.calculator.SpatialCalculator;
import com.maprendering.model.BoundingBox;
import com.maprendering.model.Coordinate;
import com.maprendering.model.Road;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 渲染优化工具类
 * 提供LOD（细节层次）管理、视锥剔除、批处理等功能
 */
public class RenderingOptimizer {
    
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