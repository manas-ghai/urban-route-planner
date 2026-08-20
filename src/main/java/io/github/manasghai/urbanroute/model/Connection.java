package io.github.manasghai.urbanroute.model;

/** A directed connection from one stop to another. */
public record Connection(String toStopId, int minutes, String line) {
    public Connection {
        if (toStopId == null || toStopId.isBlank()) {
            throw new IllegalArgumentException("destination stop ID cannot be blank");
        }
        if (minutes <= 0) {
            throw new IllegalArgumentException("travel time must be positive");
        }
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("line cannot be blank");
        }
        toStopId = toStopId.trim();
        line = line.trim();
    }
}
