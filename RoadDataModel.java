import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * 道路数据模型类
 * 用于地图渲染中的道路信息存储和处理
 */
public class RoadDataModel {
    
    /**
     * 道路基础信息
     */
    public static class Road implements Serializable {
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
    
    /**
     * 坐标点信息
     */
    public static class Coordinate implements Serializable {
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
    
    /**
     * 道路类型枚举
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
    
    /**
     * 道路样式配置
     */
    public static class RoadStyle implements Serializable {
        private String styleId;
        private String styleName;
        private int lineWidth;
        private String lineColor;
        private String fillColor;
        private LineStyle lineStyle;
        private int zIndex;
        private boolean isVisible;
        private double opacity;
        private String iconUrl;
        private int iconSize;
        
        public RoadStyle() {}
        
        public RoadStyle(String styleId, String styleName, int lineWidth, 
                        String lineColor, String fillColor, LineStyle lineStyle, 
                        int zIndex, boolean isVisible, double opacity) {
            this.styleId = styleId;
            this.styleName = styleName;
            this.lineWidth = lineWidth;
            this.lineColor = lineColor;
            this.fillColor = fillColor;
            this.lineStyle = lineStyle;
            this.zIndex = zIndex;
            this.isVisible = isVisible;
            this.opacity = opacity;
        }
        
        // Getters and Setters
        public String getStyleId() { return styleId; }
        public void setStyleId(String styleId) { this.styleId = styleId; }
        
        public String getStyleName() { return styleName; }
        public void setStyleName(String styleName) { this.styleName = styleName; }
        
        public int getLineWidth() { return lineWidth; }
        public void setLineWidth(int lineWidth) { this.lineWidth = lineWidth; }
        
        public String getLineColor() { return lineColor; }
        public void setLineColor(String lineColor) { this.lineColor = lineColor; }
        
        public String getFillColor() { return fillColor; }
        public void setFillColor(String fillColor) { this.fillColor = fillColor; }
        
        public LineStyle getLineStyle() { return lineStyle; }
        public void setLineStyle(LineStyle lineStyle) { this.lineStyle = lineStyle; }
        
        public int getZIndex() { return zIndex; }
        public void setZIndex(int zIndex) { this.zIndex = zIndex; }
        
        public boolean isVisible() { return isVisible; }
        public void setVisible(boolean visible) { isVisible = visible; }
        
        public double getOpacity() { return opacity; }
        public void setOpacity(double opacity) { this.opacity = opacity; }
        
        public String getIconUrl() { return iconUrl; }
        public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }
        
        public int getIconSize() { return iconSize; }
        public void setIconSize(int iconSize) { this.iconSize = iconSize; }
        
        @Override
        public String toString() {
            return "RoadStyle{" +
                    "styleId='" + styleId + '\'' +
                    ", styleName='" + styleName + '\'' +
                    ", lineWidth=" + lineWidth +
                    ", lineColor='" + lineColor + '\'' +
                    ", fillColor='" + fillColor + '\'' +
                    ", lineStyle=" + lineStyle +
                    ", zIndex=" + zIndex +
                    ", isVisible=" + isVisible +
                    ", opacity=" + opacity +
                    '}';
        }
    }
    
    /**
     * 线条样式枚举
     */
    public enum LineStyle implements Serializable {
        SOLID("实线"),
        DASHED("虚线"),
        DOTTED("点线"),
        DASH_DOT("点划线"),
        DOUBLE_LINE("双线");
        
        private final String description;
        
        LineStyle(String description) {
            this.description = description;
        }
        
        public String getDescription() { return description; }
    }
}