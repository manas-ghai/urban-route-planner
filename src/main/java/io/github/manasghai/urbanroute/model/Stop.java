package io.github.manasghai.urbanroute.model;

/** A transit stop identified by a stable short ID. */
public record Stop(String id, String name) {
    public Stop {
        id = requireNonBlank(id, "id");
        name = requireNonBlank(name, "name");
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank");
        }
        return value.trim();
    }
}
