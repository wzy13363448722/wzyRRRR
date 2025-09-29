package com.maprendering.test;

import com.maprendering.model.BoundingBox;
import com.maprendering.model.Coordinate;
import com.maprendering.model.TileCoordinate;
import com.maprendering.utils.TileUtils;
import org.junit.Assert;
import org.junit.Test;

public class TileUtilsTest {

    @Test
    public void testLatLngToTile_basic() {
        // Beijing approx at multiple zooms should produce monotonic tile indices
        double lat = 39.9042;
        double lng = 116.4074;
        TileCoordinate z5 = TileUtils.latLngToTile(lat, lng, 5);
        TileCoordinate z10 = TileUtils.latLngToTile(lat, lng, 10);
        Assert.assertTrue(z10.getX() >= z5.getX() * 2);
        Assert.assertTrue(z10.getY() >= z5.getY() * 2);
    }

    @Test
    public void testTileToLatLng_roundTripApprox() {
        int x = 109;
        int y = 49;
        int zoom = 7;
        Coordinate c = TileUtils.tileToLatLng(x, y, zoom);
        TileCoordinate t = TileUtils.latLngToTile(c.getLatitude(), c.getLongitude(), zoom);
        Assert.assertEquals(x, t.getX());
        Assert.assertEquals(y, t.getY());
    }

    @Test
    public void testGetTileBounds_containsCorners() {
        int x = 109;
        int y = 49;
        int zoom = 7;
        BoundingBox bb = TileUtils.getTileBounds(x, y, zoom);
        Coordinate tl = TileUtils.tileToLatLng(x, y, zoom);
        Coordinate br = TileUtils.tileToLatLng(x + 1, y + 1, zoom);
        Assert.assertEquals(tl.getLongitude(), bb.getMinLng(), 1e-9);
        Assert.assertEquals(br.getLatitude(), bb.getMinLat(), 1e-9);
        Assert.assertEquals(br.getLongitude(), bb.getMaxLng(), 1e-9);
        Assert.assertEquals(tl.getLatitude(), bb.getMaxLat(), 1e-9);
    }
}

