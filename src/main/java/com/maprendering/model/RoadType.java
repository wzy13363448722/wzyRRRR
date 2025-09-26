package com.maprendering.model;

import java.io.Serializable;

/**
 * 道路类型枚举
 * 定义不同类型的道路及其属性
 */
public enum RoadType implements Serializable {
    HIGHWAY("高速公路", 1, 120),
    NATIONAL_ROAD("国道", 2, 80),
    PROVINCIAL_ROAD("省道", 3, 60),
    COUNTY_ROAD("县道", 4, 40),
    URBAN_ROAD("城市道路", 5, 50),
    RESIDENTIAL_ROAD("小区道路", 6, 30),
    PEDESTRIAN_WALK("步行道", 7, 5),
    BICYCLE_LANE("自行车道", 8, 15);
    
    private final String description;
    private final int priority;
    private final int defaultSpeedLimit;
    
    RoadType(String description, int priority, int defaultSpeedLimit) {
        this.description = description;
        this.priority = priority;
        this.defaultSpeedLimit = defaultSpeedLimit;
    }
    
    public String getDescription() { return description; }
    public int getPriority() { return priority; }
    public int getDefaultSpeedLimit() { return defaultSpeedLimit; }
}