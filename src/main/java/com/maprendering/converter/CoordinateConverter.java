package com.maprendering.converter;

import com.maprendering.model.Coordinate;

/**
 * 坐标转换工具类
 * 支持WGS84、GCJ02、BD09等坐标系之间的转换
 */
public class CoordinateConverter {
    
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