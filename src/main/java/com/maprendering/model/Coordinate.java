package com.maprendering.model;

import java.io.Serializable;

/**
 * 坐标点信息类
 * 用于存储地理坐标信息
 */
public class Coordinate implements Serializable {
    private double longitude;
    private double latitude;
    private double altitude;
    
    public Coordinate() {}
    
    public Coordinate(double longitude, double latitude) {
        this.longitude = longitude;
        this.latitude = latitude;
        this.altitude = 0.0;
    }
    
    public Coordinate(double longitude, double latitude, double altitude) {
        this.longitude = longitude;
        this.latitude = latitude;
        this.altitude = altitude;
    }
    
    // Getters and Setters
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    
    public double getAltitude() { return altitude; }
    public void setAltitude(double altitude) { this.altitude = altitude; }
    
    @Override
    public String toString() {
        return "Coordinate{" +
                "longitude=" + longitude +
                ", latitude=" + latitude +
                ", altitude=" + altitude +
                '}';
    }
}