package io.github.manasghai.urbanroute.search;

import io.github.manasghai.urbanroute.model.Stop;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/** Case-insensitive prefix index for transit-stop names. */
public final class StopNameIndex {
    private static final Comparator<Stop> STOP_ORDER = Comparator
            .comparing(Stop::name, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(Stop::id);

    private final Node root = new Node();
    private final Set<String> indexedStopIds = new HashSet<>();

    private static final class Node {
        private final NavigableMap<Character, Node> children = new TreeMap<>();
        private final List<Stop> terminalStops = new ArrayList<>();
    }

    public static StopNameIndex from(Collection<Stop> stops) {
        Objects.requireNonNull(stops, "stops");
        StopNameIndex index = new StopNameIndex();
        stops.forEach(index::add);
        return index;
    }

    public void add(Stop stop) {
        Objects.requireNonNull(stop, "stop");
        if (!indexedStopIds.add(stop.id())) {
            throw new IllegalArgumentException("stop ID is already indexed: " + stop.id());
        }

        Node current = root;
        for (char character : normalize(stop.name()).toCharArray()) {
            current = current.children.computeIfAbsent(character, ignored -> new Node());
        }
        current.terminalStops.add(stop);
        current.terminalStops.sort(STOP_ORDER);
    }

    /**
     * Returns at most {@code limit} alphabetically ordered stops whose names
     * begin with the supplied prefix.
     */
    public List<Stop> suggest(String prefix, int limit) {
        Objects.requireNonNull(prefix, "prefix");
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }

        Node current = root;
        for (char character : normalize(prefix).toCharArray()) {
            current = current.children.get(character);
            if (current == null) {
                return List.of();
            }
        }

        List<Stop> results = new ArrayList<>(Math.min(limit, indexedStopIds.size()));
        collect(current, limit, results);
        return List.copyOf(results);
    }

    public int size() {
        return indexedStopIds.size();
    }

    private void collect(Node node, int limit, List<Stop> results) {
        for (Stop stop : node.terminalStops) {
            if (results.size() == limit) {
                return;
            }
            results.add(stop);
        }

        for (Node child : node.children.values()) {
            if (results.size() == limit) {
                return;
            }
            collect(child, limit, results);
        }
    }

    private static String normalize(String value) {
        return value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
