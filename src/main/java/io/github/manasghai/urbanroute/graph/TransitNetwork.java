package io.github.manasghai.urbanroute.graph;

import io.github.manasghai.urbanroute.model.Connection;
import io.github.manasghai.urbanroute.model.Stop;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * An immutable directed transit network stored as adjacency lists.
 * Use {@link Builder} to validate and construct an instance.
 */
public final class TransitNetwork {
    private final Map<String, Stop> stops;
    private final Map<String, List<Connection>> adjacency;
    private final int connectionCount;

    private TransitNetwork(Builder builder) {
        this.stops = Collections.unmodifiableMap(new LinkedHashMap<>(builder.stops));

        Map<String, List<Connection>> adjacencyCopy = new LinkedHashMap<>();
        builder.adjacency.forEach((stopId, connections) ->
                adjacencyCopy.put(stopId, List.copyOf(connections)));
        this.adjacency = Collections.unmodifiableMap(adjacencyCopy);
        this.connectionCount = builder.connectionCount;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Optional<Stop> stop(String id) {
        return Optional.ofNullable(stops.get(Objects.requireNonNull(id, "id")));
    }

    public Stop requireStop(String id) {
        return stop(id).orElseThrow(() -> new IllegalArgumentException("unknown stop ID: " + id));
    }

    public Collection<Stop> stops() {
        return stops.values();
    }

    public List<Connection> connectionsFrom(String stopId) {
        requireStop(stopId);
        return adjacency.get(stopId);
    }

    public int stopCount() {
        return stops.size();
    }

    /** Returns the number of directed connections in the network. */
    public int connectionCount() {
        return connectionCount;
    }

    /** Validating builder for immutable transit networks. */
    public static final class Builder {
        private final Map<String, Stop> stops = new LinkedHashMap<>();
        private final Map<String, List<Connection>> adjacency = new LinkedHashMap<>();
        private int connectionCount;

        private Builder() {
        }

        public Builder addStop(String id, String name) {
            return addStop(new Stop(id, name));
        }

        public Builder addStop(Stop stop) {
            Objects.requireNonNull(stop, "stop");
            if (stops.putIfAbsent(stop.id(), stop) != null) {
                throw new IllegalArgumentException("duplicate stop ID: " + stop.id());
            }
            adjacency.put(stop.id(), new ArrayList<>());
            return this;
        }

        public Builder addConnection(String fromId, String toId, int minutes, String line) {
            requireKnownStop(fromId);
            requireKnownStop(toId);
            if (fromId.equals(toId)) {
                throw new IllegalArgumentException("a connection cannot point to the same stop");
            }

            Connection connection = new Connection(toId, minutes, line);
            List<Connection> connections = adjacency.get(fromId);
            if (connections.contains(connection)) {
                throw new IllegalArgumentException(
                        "duplicate connection from " + fromId + " to " + toId + " on " + line);
            }
            connections.add(connection);
            connectionCount++;
            return this;
        }

        public Builder addBidirectionalConnection(
                String firstId, String secondId, int minutes, String line) {
            addConnection(firstId, secondId, minutes, line);
            addConnection(secondId, firstId, minutes, line);
            return this;
        }

        public TransitNetwork build() {
            if (stops.isEmpty()) {
                throw new IllegalStateException("a transit network must contain at least one stop");
            }
            return new TransitNetwork(this);
        }

        private void requireKnownStop(String id) {
            if (id == null || !stops.containsKey(id)) {
                throw new IllegalArgumentException("unknown stop ID: " + id);
            }
        }
    }
}
