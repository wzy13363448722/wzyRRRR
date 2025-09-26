package com.maprendering.utils;

import com.maprendering.model.BoundingBox;
import com.maprendering.model.Coordinate;
import com.maprendering.model.TileCoordinate;

/**
 * 地图瓦片工具类
 * 提供瓦片坐标计算、瓦片生成等功能
 */
public class TileUtils {
    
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