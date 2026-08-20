package io.github.manasghai.urbanroute.io;

import io.github.manasghai.urbanroute.graph.TransitNetwork;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Loads and validates a transit network from a pair of CSV sources. */
public final class NetworkCsvLoader {
    private static final List<String> STOP_HEADER = List.of("id", "name");
    private static final List<String> CONNECTION_HEADER = List.of(
            "from_id", "to_id", "minutes", "line", "bidirectional");

    public TransitNetwork load(Path stopsPath, Path connectionsPath) throws IOException {
        Objects.requireNonNull(stopsPath, "stopsPath");
        Objects.requireNonNull(connectionsPath, "connectionsPath");
        try (Reader stopsReader = Files.newBufferedReader(stopsPath, StandardCharsets.UTF_8);
             Reader connectionsReader = Files.newBufferedReader(
                     connectionsPath, StandardCharsets.UTF_8)) {
            return load(stopsReader, connectionsReader);
        }
    }

    public TransitNetwork load(Reader stopsReader, Reader connectionsReader) throws IOException {
        Objects.requireNonNull(stopsReader, "stopsReader");
        Objects.requireNonNull(connectionsReader, "connectionsReader");

        TransitNetwork.Builder builder = TransitNetwork.builder();
        readStops(new BufferedReader(stopsReader), builder);
        readConnections(new BufferedReader(connectionsReader), builder);
        try {
            return builder.build();
        } catch (IllegalStateException exception) {
            throw new NetworkFormatException("invalid network: " + exception.getMessage(), exception);
        }
    }

    private void readStops(BufferedReader reader, TransitNetwork.Builder builder) throws IOException {
        boolean headerSeen = false;
        int lineNumber = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (shouldSkip(line)) {
                continue;
            }

            List<String> fields = parse(line, "stops.csv", lineNumber);
            if (!headerSeen) {
                requireHeader(fields, STOP_HEADER, "stops.csv", lineNumber);
                headerSeen = true;
                continue;
            }
            requireFieldCount(fields, 2, "stops.csv", lineNumber);

            try {
                builder.addStop(fields.get(0), fields.get(1));
            } catch (IllegalArgumentException exception) {
                throw invalidRow("stops.csv", lineNumber, exception);
            }
        }

        if (!headerSeen) {
            throw new NetworkFormatException("stops.csv does not contain a header");
        }
    }

    private void readConnections(BufferedReader reader, TransitNetwork.Builder builder)
            throws IOException {
        boolean headerSeen = false;
        int lineNumber = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (shouldSkip(line)) {
                continue;
            }

            List<String> fields = parse(line, "connections.csv", lineNumber);
            if (!headerSeen) {
                requireHeader(fields, CONNECTION_HEADER, "connections.csv", lineNumber);
                headerSeen = true;
                continue;
            }
            requireFieldCount(fields, 5, "connections.csv", lineNumber);

            try {
                int minutes = parseMinutes(fields.get(2));
                boolean bidirectional = parseBoolean(fields.get(4));
                if (bidirectional) {
                    builder.addBidirectionalConnection(
                            fields.get(0), fields.get(1), minutes, fields.get(3));
                } else {
                    builder.addConnection(fields.get(0), fields.get(1), minutes, fields.get(3));
                }
            } catch (IllegalArgumentException exception) {
                throw invalidRow("connections.csv", lineNumber, exception);
            }
        }

        if (!headerSeen) {
            throw new NetworkFormatException("connections.csv does not contain a header");
        }
    }

    private static List<String> parse(String line, String source, int lineNumber) {
        try {
            return CsvLineParser.parse(line);
        } catch (IllegalArgumentException exception) {
            throw invalidRow(source, lineNumber, exception);
        }
    }

    private static void requireHeader(
            List<String> actual, List<String> expected, String source, int lineNumber) {
        List<String> normalized = actual.stream()
                .map(value -> value.toLowerCase(Locale.ROOT))
                .toList();
        if (!normalized.equals(expected)) {
            throw new NetworkFormatException(source + " line " + lineNumber
                    + " has header " + actual + "; expected " + expected);
        }
    }

    private static void requireFieldCount(
            List<String> fields, int expected, String source, int lineNumber) {
        if (fields.size() != expected) {
            throw new NetworkFormatException(source + " line " + lineNumber
                    + " has " + fields.size() + " fields; expected " + expected);
        }
    }

    private static int parseMinutes(String value) {
        try {
            int minutes = Integer.parseInt(value);
            if (minutes <= 0) {
                throw new IllegalArgumentException("minutes must be positive");
            }
            return minutes;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("minutes must be an integer: " + value, exception);
        }
    }

    private static boolean parseBoolean(String value) {
        return switch (value.toLowerCase(Locale.ROOT)) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException(
                    "bidirectional must be true or false: " + value);
        };
    }

    private static boolean shouldSkip(String line) {
        String stripped = line.strip();
        return stripped.isEmpty() || stripped.startsWith("#");
    }

    private static NetworkFormatException invalidRow(
            String source, int lineNumber, IllegalArgumentException cause) {
        return new NetworkFormatException(
                source + " line " + lineNumber + ": " + cause.getMessage(), cause);
    }
}
