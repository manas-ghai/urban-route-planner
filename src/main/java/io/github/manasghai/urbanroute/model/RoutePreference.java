package io.github.manasghai.urbanroute.model;

import java.util.Locale;

/** Supported route-optimization objectives. */
public enum RoutePreference {
    FASTEST("Fastest"),
    FEWEST_STOPS("Fewest-stops");

    private final String displayName;

    RoutePreference(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public static RoutePreference parse(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("route preference cannot be blank");
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "fastest", "time" -> FASTEST;
            case "fewest", "fewest-stops", "fewest_stops", "stops" -> FEWEST_STOPS;
            default -> throw new IllegalArgumentException(
                    "unknown route preference: " + value + "; use fastest or fewest-stops");
        };
    }
}
