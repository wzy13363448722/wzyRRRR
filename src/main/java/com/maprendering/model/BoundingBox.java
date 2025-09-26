package com.maprendering.model;

import java.io.Serializable;

/**
 * 边界框类
 * 用于表示地理区域的边界范围
 */
public class BoundingBox implements Serializable {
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