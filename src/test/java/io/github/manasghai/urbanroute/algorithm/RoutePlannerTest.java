package io.github.manasghai.urbanroute.algorithm;

import io.github.manasghai.urbanroute.graph.TransitNetwork;
import io.github.manasghai.urbanroute.model.RoutePreference;
import io.github.manasghai.urbanroute.model.RouteResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoutePlannerTest {
    @Test
    void fastestAndFewestStopsCanSelectDifferentRoutes() {
        RoutePlanner planner = new RoutePlanner(connectedNetwork());

        RouteResult fastest = planner.findRoute("A", "D", RoutePreference.FASTEST)
                .orElseThrow();
        RouteResult fewest = planner.findRoute("A", "D", RoutePreference.FEWEST_STOPS)
                .orElseThrow();

        assertEquals(List.of("A", "C", "E", "D"), stopIds(fastest));
        assertEquals(3, fastest.totalMinutes());
        assertEquals(List.of("A", "B", "D"), stopIds(fewest));
        assertEquals(4, fewest.totalMinutes());
    }

    @Test
    void handlesAZeroLengthRoute() {
        RoutePlanner planner = new RoutePlanner(connectedNetwork());
        RouteResult route = planner.findRoute("A", "A", RoutePreference.FASTEST)
                .orElseThrow();

        assertEquals(List.of("A"), stopIds(route));
        assertEquals(0, route.totalMinutes());
        assertEquals(0, route.connectionCount());
    }

    @Test
    void returnsEmptyForDisconnectedStopsAndCachesTheAnswer() {
        TransitNetwork network = TransitNetwork.builder()
                .addStop("A", "Alpha")
                .addStop("B", "Beta")
                .build();
        RoutePlanner planner = new RoutePlanner(network, 2);

        assertTrue(planner.findRoute("A", "B", RoutePreference.FASTEST).isEmpty());
        assertTrue(planner.findRoute("A", "B", RoutePreference.FASTEST).isEmpty());
        assertEquals(1, planner.cachedQueryCount());

        planner.clearCache();
        assertEquals(0, planner.cachedQueryCount());
    }

    @Test
    void rejectsUnknownStops() {
        RoutePlanner planner = new RoutePlanner(connectedNetwork());
        assertThrows(IllegalArgumentException.class,
                () -> planner.findRoute("missing", "A", RoutePreference.FASTEST));
    }

    private static TransitNetwork connectedNetwork() {
        return TransitNetwork.builder()
                .addStop("A", "Alpha")
                .addStop("B", "Beta")
                .addStop("C", "Charlie")
                .addStop("D", "Delta")
                .addStop("E", "Echo")
                .addBidirectionalConnection("A", "B", 2, "Blue")
                .addBidirectionalConnection("B", "D", 2, "Blue")
                .addBidirectionalConnection("A", "C", 1, "Red")
                .addBidirectionalConnection("C", "E", 1, "Red")
                .addBidirectionalConnection("E", "D", 1, "Red")
                .build();
    }

    private static List<String> stopIds(RouteResult result) {
        return result.stops().stream().map(stop -> stop.id()).toList();
    }
}
