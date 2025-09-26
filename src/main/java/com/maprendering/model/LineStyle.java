package com.maprendering.model;

import java.io.Serializable;

/**
 * 线条样式枚举
 * 定义不同的线条绘制样式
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