package com.maprendering.model;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * 道路基础信息类
 * 用于地图渲染中的道路信息存储和处理
 */
public class Road implements Serializable {
    private String roadId;
    private String roadName;
    private RoadType roadType;
    private List<Coordinate> coordinates;
    private double length;
    private int laneCount;
    private boolean isOneWay;
    private String cityCode;
    private int speedLimit;
    private long timestamp;
    
    public Road() {}
    
    public Road(String roadId, String roadName, RoadType roadType, 
               List<Coordinate> coordinates, double length, int laneCount, 
               boolean isOneWay, String cityCode, int speedLimit) {
        this.roadId = roadId;
        this.roadName = roadName;
        this.roadType = roadType;
        this.coordinates = coordinates;
        this.length = length;
        this.laneCount = laneCount;
        this.isOneWay = isOneWay;
        this.cityCode = cityCode;
        this.speedLimit = speedLimit;
        this.timestamp = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public String getRoadId() { return roadId; }
    public void setRoadId(String roadId) { this.roadId = roadId; }
    
    public String getRoadName() { return roadName; }
    public void setRoadName(String roadName) { this.roadName = roadName; }
    
    public RoadType getRoadType() { return roadType; }
    public void setRoadType(RoadType roadType) { this.roadType = roadType; }
    
    public List<Coordinate> getCoordinates() { return coordinates; }
    public void setCoordinates(List<Coordinate> coordinates) { this.coordinates = coordinates; }
    
    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }
    
    public int getLaneCount() { return laneCount; }
    public void setLaneCount(int laneCount) { this.laneCount = laneCount; }
    
    public boolean isOneWay() { return isOneWay; }
    public void setOneWay(boolean oneWay) { isOneWay = oneWay; }
    
    public String getCityCode() { return cityCode; }
    public void setCityCode(String cityCode) { this.cityCode = cityCode; }
    
    public int getSpeedLimit() { return speedLimit; }
    public void setSpeedLimit(int speedLimit) { this.speedLimit = speedLimit; }
    
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Road road = (Road) o;
        return Objects.equals(roadId, road.roadId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(roadId);
    }
    
    @Override
    public String toString() {
        return "Road{" +
                "roadId='" + roadId + '\'' +
                ", roadName='" + roadName + '\'' +
                ", roadType=" + roadType +
                ", length=" + length +
                ", laneCount=" + laneCount +
                ", isOneWay=" + isOneWay +
                ", cityCode='" + cityCode + '\'' +
                ", speedLimit=" + speedLimit +
                '}';
    }
}