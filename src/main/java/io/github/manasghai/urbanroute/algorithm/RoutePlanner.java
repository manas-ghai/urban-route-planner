package io.github.manasghai.urbanroute.algorithm;

import io.github.manasghai.urbanroute.collection.IndexedMinHeap;
import io.github.manasghai.urbanroute.collection.LruCache;
import io.github.manasghai.urbanroute.graph.TransitNetwork;
import io.github.manasghai.urbanroute.model.Connection;
import io.github.manasghai.urbanroute.model.RoutePreference;
import io.github.manasghai.urbanroute.model.RouteResult;
import io.github.manasghai.urbanroute.model.Stop;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

/** Finds routes in an immutable transit network and caches recent queries. */
public final class RoutePlanner {
    private static final int DEFAULT_CACHE_CAPACITY = 64;

    private final TransitNetwork network;
    private final LruCache<RouteQuery, Optional<RouteResult>> cache;

    private record RouteQuery(String fromId, String toId, RoutePreference preference) {
    }

    private record PreviousStep(String stopId, int minutes) {
    }

    public RoutePlanner(TransitNetwork network) {
        this(network, DEFAULT_CACHE_CAPACITY);
    }

    public RoutePlanner(TransitNetwork network, int cacheCapacity) {
        this.network = Objects.requireNonNull(network, "network");
        this.cache = new LruCache<>(cacheCapacity);
    }

    /**
     * Finds a route under the requested objective.
     *
     * @return an empty optional when both stops exist but no path connects them
     */
    public Optional<RouteResult> findRoute(
            String fromId, String toId, RoutePreference preference) {
        network.requireStop(fromId);
        network.requireStop(toId);
        Objects.requireNonNull(preference, "preference");

        RouteQuery query = new RouteQuery(fromId, toId, preference);
        Optional<Optional<RouteResult>> cached = cache.get(query);
        if (cached.isPresent()) {
            return cached.get();
        }

        Optional<RouteResult> result = switch (preference) {
            case FASTEST -> findFastestRoute(fromId, toId);
            case FEWEST_STOPS -> findFewestStopsRoute(fromId, toId);
        };
        cache.put(query, result);
        return result;
    }

    public int cachedQueryCount() {
        return cache.size();
    }

    public void clearCache() {
        cache.clear();
    }

    private Optional<RouteResult> findFastestRoute(String fromId, String toId) {
        if (fromId.equals(toId)) {
            return Optional.of(singleStopResult(fromId, RoutePreference.FASTEST));
        }

        Map<String, Long> distances = new HashMap<>();
        Map<String, PreviousStep> previous = new HashMap<>();
        IndexedMinHeap<String> frontier = new IndexedMinHeap<>();

        distances.put(fromId, 0L);
        frontier.add(fromId, 0L);

        while (!frontier.isEmpty()) {
            IndexedMinHeap.Entry<String> current = frontier.removeMin();
            if (current.key().equals(toId)) {
                return Optional.of(reconstruct(
                        fromId, toId, previous, RoutePreference.FASTEST));
            }

            for (Connection connection : network.connectionsFrom(current.key())) {
                long candidateDistance = Math.addExact(current.priority(), connection.minutes());
                long knownDistance = distances.getOrDefault(
                        connection.toStopId(), Long.MAX_VALUE);

                if (candidateDistance < knownDistance) {
                    distances.put(connection.toStopId(), candidateDistance);
                    previous.put(connection.toStopId(),
                            new PreviousStep(current.key(), connection.minutes()));
                    frontier.addOrDecrease(connection.toStopId(), candidateDistance);
                }
            }
        }

        return Optional.empty();
    }

    private Optional<RouteResult> findFewestStopsRoute(String fromId, String toId) {
        if (fromId.equals(toId)) {
            return Optional.of(singleStopResult(fromId, RoutePreference.FEWEST_STOPS));
        }

        Queue<String> frontier = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        Map<String, PreviousStep> previous = new HashMap<>();

        frontier.add(fromId);
        visited.add(fromId);

        while (!frontier.isEmpty()) {
            String current = frontier.remove();
            for (Connection connection : network.connectionsFrom(current)) {
                String next = connection.toStopId();
                if (!visited.add(next)) {
                    continue;
                }
                previous.put(next, new PreviousStep(current, connection.minutes()));
                if (next.equals(toId)) {
                    return Optional.of(reconstruct(
                            fromId, toId, previous, RoutePreference.FEWEST_STOPS));
                }
                frontier.add(next);
            }
        }

        return Optional.empty();
    }

    private RouteResult reconstruct(
            String fromId,
            String toId,
            Map<String, PreviousStep> previous,
            RoutePreference preference) {
        Deque<Stop> path = new ArrayDeque<>();
        long totalMinutes = 0L;
        String current = toId;
        path.addFirst(network.requireStop(current));

        while (!current.equals(fromId)) {
            PreviousStep step = previous.get(current);
            if (step == null) {
                throw new IllegalStateException("route predecessor chain is incomplete");
            }
            totalMinutes = Math.addExact(totalMinutes, step.minutes());
            current = step.stopId();
            path.addFirst(network.requireStop(current));
        }

        return new RouteResult(new ArrayList<>(path), totalMinutes, preference);
    }

    private RouteResult singleStopResult(String stopId, RoutePreference preference) {
        return new RouteResult(java.util.List.of(network.requireStop(stopId)), 0L, preference);
    }
}
