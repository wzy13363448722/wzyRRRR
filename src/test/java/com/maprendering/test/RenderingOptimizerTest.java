package com.maprendering.test;

import com.maprendering.calculator.SpatialCalculator;
import com.maprendering.model.Coordinate;
import com.maprendering.model.Road;
import com.maprendering.model.RoadType;
import com.maprendering.optimizer.RenderingOptimizer;
import org.junit.Assert;
import org.junit.Test;

import java.util.*;

public class RenderingOptimizerTest {

    @Test
    public void testSimplifyRoadGeometry_returnsEndpoints() {
        List<Coordinate> coords = new ArrayList<>();
        coords.add(new Coordinate(116.0, 39.0));
        for (int i = 1; i < 9; i++) {
            coords.add(new Coordinate(116.0 + i * 0.001, 39.0 + i * 0.001));
        }
        coords.add(new Coordinate(116.01, 39.01));

        List<Coordinate> simplified = RenderingOptimizer.simplifyRoadGeometry(coords, 50.0);
        Assert.assertEquals(coords.get(0).getLongitude(), simplified.get(0).getLongitude(), 1e-12);
        Assert.assertEquals(coords.get(0).getLatitude(), simplified.get(0).getLatitude(), 1e-12);
        Assert.assertEquals(coords.get(coords.size() - 1).getLongitude(), simplified.get(simplified.size() - 1).getLongitude(), 1e-12);
        Assert.assertEquals(coords.get(coords.size() - 1).getLatitude(), simplified.get(simplified.size() - 1).getLatitude(), 1e-12);
        Assert.assertTrue(simplified.size() <= coords.size());
    }

    @Test
    public void testSimplifyRoadGeometry_toleranceBehavior() {
        List<Coordinate> coords = Arrays.asList(
                new Coordinate(0, 0),
                new Coordinate(0.0001, 0.0001),
                new Coordinate(0.0002, 0.0002),
                new Coordinate(0.01, 0.01)
        );
        double d = SpatialCalculator.calculateDistance(coords.get(0), coords.get(1));
        List<Coordinate> simplifiedTight = RenderingOptimizer.simplifyRoadGeometry(coords, d / 2);
        List<Coordinate> simplifiedLoose = RenderingOptimizer.simplifyRoadGeometry(coords, d * 10);
        Assert.assertTrue(simplifiedTight.size() >= simplifiedLoose.size());
    }

    @Test
    public void testBatchRoadsByRegion_groupsByCity() {
        List<Road> roads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            roads.add(buildRoad("110000", i));
        }
        for (int i = 10; i < 20; i++) {
            roads.add(buildRoad("310000", i));
        }

        Map<String, List<Road>> batches = RenderingOptimizer.batchRoadsByRegion(roads, 3);
        Assert.assertTrue(batches.containsKey("110000"));
        Assert.assertTrue(batches.containsKey("310000"));
        int sum = batches.values().stream().mapToInt(List::size).sum();
        Assert.assertEquals(roads.size(), sum);
    }

    @Test
    public void testBatchRoadsByRegion_respectsBatchSizeWhileMergingByCity() {
        List<Road> roads = new ArrayList<>();
        // Create alternating city groups to ensure batching happens several times
        for (int i = 0; i < 30; i++) {
            String city = (i % 2 == 0) ? "110000" : "310000";
            roads.add(buildRoad(city, i));
        }
        Map<String, List<Road>> batches = RenderingOptimizer.batchRoadsByRegion(roads, 5);
        Assert.assertEquals(2, batches.keySet().size());
        Assert.assertEquals(15, batches.get("110000").size());
        Assert.assertEquals(15, batches.get("310000").size());
    }

    private Road buildRoad(String city, int index) {
        List<Coordinate> coords = Arrays.asList(
                new Coordinate(116.0 + index * 1e-5, 39.0 + index * 1e-5),
                new Coordinate(116.001 + index * 1e-5, 39.001 + index * 1e-5)
        );
        return new Road(
                "R" + index,
                "Road" + index,
                RoadType.HIGHWAY,
                coords,
                SpatialCalculator.calculateRoadLength(coords),
                2,
                false,
                city,
                RoadType.HIGHWAY.getDefaultSpeedLimit()
        );
    }
}

