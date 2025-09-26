package com.maprendering.calculator;

import com.maprendering.model.BoundingBox;
import com.maprendering.model.Coordinate;

import java.util.List;

/**
 * 空间计算工具类
 * 提供距离计算、面积计算、空间关系判断等功能
 */
public class SpatialCalculator {
    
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