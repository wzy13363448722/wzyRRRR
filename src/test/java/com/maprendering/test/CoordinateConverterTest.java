package com.maprendering.test;

import com.maprendering.converter.CoordinateConverter;
import com.maprendering.model.Coordinate;
import org.junit.Assert;
import org.junit.Test;

public class CoordinateConverterTest {

    @Test
    public void testWgs84ToGcj02_outsideChina_noChange() {
        // Paris, France
        Coordinate paris = new Coordinate(2.3522, 48.8566);
        Coordinate gcj = CoordinateConverter.wgs84ToGcj02(paris);
        Assert.assertEquals(paris.getLongitude(), gcj.getLongitude(), 1e-12);
        Assert.assertEquals(paris.getLatitude(), gcj.getLatitude(), 1e-12);
    }

    @Test
    public void testGcj02ToWgs84_outsideChina_noChange() {
        // New York, USA
        Coordinate ny = new Coordinate(-74.0060, 40.7128);
        Coordinate wgs = CoordinateConverter.gcj02ToWgs84(ny);
        Assert.assertEquals(ny.getLongitude(), wgs.getLongitude(), 1e-12);
        Assert.assertEquals(ny.getLatitude(), wgs.getLatitude(), 1e-12);
    }

    @Test
    public void testGcj02Bd09Roundtrip_smallError() {
        // Inside China (Beijing approx)
        Coordinate gcj = new Coordinate(116.40, 39.90);
        Coordinate bd = CoordinateConverter.gcj02ToBd09(gcj);
        Coordinate gcjBack = CoordinateConverter.bd09ToGcj02(bd);
        double dLng = Math.abs(gcjBack.getLongitude() - gcj.getLongitude());
        double dLat = Math.abs(gcjBack.getLatitude() - gcj.getLatitude());
        Assert.assertTrue(dLng < 1e-4);
        Assert.assertTrue(dLat < 1e-4);
    }

    @Test
    public void testWgsGcjRoundtrip_reasonable() {
        Coordinate wgs = new Coordinate(116.4074, 39.9042);
        Coordinate gcj = CoordinateConverter.wgs84ToGcj02(wgs);
        Coordinate wgsBack = CoordinateConverter.gcj02ToWgs84(gcj);
        // Expect small error due to simplified algorithm
        double dLng = Math.abs(wgsBack.getLongitude() - wgs.getLongitude());
        double dLat = Math.abs(wgsBack.getLatitude() - wgs.getLatitude());
        Assert.assertTrue(dLng < 1e-2);
        Assert.assertTrue(dLat < 1e-2);
    }
}

