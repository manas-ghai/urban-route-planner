package io.github.manasghai.urbanroute.model;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** The immutable result of a route query. */
public record RouteResult(List<Stop> stops, long totalMinutes, RoutePreference preference) {
    public RouteResult {
        Objects.requireNonNull(stops, "stops");
        Objects.requireNonNull(preference, "preference");
        if (stops.isEmpty()) {
            throw new IllegalArgumentException("a route must contain at least one stop");
        }
        if (totalMinutes < 0) {
            throw new IllegalArgumentException("travel time cannot be negative");
        }
        stops = List.copyOf(stops);
    }

    public int connectionCount() {
        return stops.size() - 1;
    }

    public String formattedPath() {
        return stops.stream().map(Stop::name).collect(Collectors.joining(" -> "));
    }
}
