package com.maprendering.test;

import com.maprendering.calculator.SpatialCalculator;
import com.maprendering.model.BoundingBox;
import com.maprendering.model.Coordinate;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class SpatialCalculatorTest {

    @Test
    public void testCalculateDistance_samePointIsZero() {
        Coordinate a = new Coordinate(116.4074, 39.9042);
        double d = SpatialCalculator.calculateDistance(a, a);
        Assert.assertEquals(0.0, d, 1e-6);
    }

    @Test
    public void testCalculateDistance_beijingToShanghai_reasonable() {
        Coordinate beijing = new Coordinate(116.4074, 39.9042);
        Coordinate shanghai = new Coordinate(121.4737, 31.2304);
        double d = SpatialCalculator.calculateDistance(beijing, shanghai);
        // Real-world distance ~1068 km; allow generous tolerance
        Assert.assertTrue(d > 900_000 && d < 1_200_000);
    }

    @Test
    public void testCalculateRoadLength_polylineSum() {
        List<Coordinate> coords = Arrays.asList(
                new Coordinate(0, 0),
                new Coordinate(0, 1),
                new Coordinate(1, 1)
        );
        double d1 = SpatialCalculator.calculateDistance(coords.get(0), coords.get(1));
        double d2 = SpatialCalculator.calculateDistance(coords.get(1), coords.get(2));
        double total = SpatialCalculator.calculateRoadLength(coords);
        Assert.assertEquals(d1 + d2, total, 1e-6);
    }

    @Test
    public void testCalculatePolygonArea_trianglePositive() {
        // Rough right triangle in degrees; method scales to m^2 with rough factor
        List<Coordinate> triangle = Arrays.asList(
                new Coordinate(0.0, 0.0),
                new Coordinate(1.0, 0.0),
                new Coordinate(0.0, 1.0)
        );
        double area = SpatialCalculator.calculatePolygonArea(triangle);
        Assert.assertTrue(area > 0);
    }

    @Test
    public void testIsPointInPolygon_basicSquare() {
        List<Coordinate> square = Arrays.asList(
                new Coordinate(0, 0),
                new Coordinate(2, 0),
                new Coordinate(2, 2),
                new Coordinate(0, 2)
        );
        Coordinate inside = new Coordinate(1, 1);
        Coordinate outside = new Coordinate(3, 3);
        Assert.assertTrue(SpatialCalculator.isPointInPolygon(inside, square));
        Assert.assertFalse(SpatialCalculator.isPointInPolygon(outside, square));
    }

    @Test
    public void testCalculateBoundingBox_basic() {
        List<Coordinate> pts = Arrays.asList(
                new Coordinate(1, 1),
                new Coordinate(2, 2),
                new Coordinate(-1, 3)
        );
        BoundingBox bb = SpatialCalculator.calculateBoundingBox(pts);
        Assert.assertEquals(-1.0, bb.getMinLng(), 1e-9);
        Assert.assertEquals(1.0, bb.getMinLat(), 1e-9);
        Assert.assertEquals(2.0, bb.getMaxLng(), 1e-9);
        Assert.assertEquals(3.0, bb.getMaxLat(), 1e-9);
        Assert.assertEquals(3.0, bb.getWidth(), 1e-9);
        Assert.assertEquals(2.0, bb.getHeight(), 1e-9);
    }
}

