package com.maprendering.model;

import java.io.Serializable;

/**
 * 道路样式配置类
 * 用于定义道路的渲染样式
 */
public class RoadStyle implements Serializable {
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