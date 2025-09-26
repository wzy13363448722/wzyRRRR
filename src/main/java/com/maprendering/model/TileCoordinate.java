package com.maprendering.model;

import java.io.Serializable;

/**
 * 瓦片坐标类
 * 用于表示地图瓦片的坐标信息
 */
public class TileCoordinate implements Serializable {
    private int x;
    private int y;
    private int zoom;
    
    public TileCoordinate(int x, int y, int zoom) {
        this.x = x;
        this.y = y;
        this.zoom = zoom;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getZoom() { return zoom; }
    
    @Override
    public String toString() {
        return "TileCoordinate{" +
                "x=" + x +
                ", y=" + y +
                ", zoom=" + zoom +
                '}';
    }
}