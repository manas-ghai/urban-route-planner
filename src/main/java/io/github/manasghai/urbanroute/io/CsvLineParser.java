package io.github.manasghai.urbanroute.io;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Small RFC 4180-style parser for a single CSV record. */
final class CsvLineParser {
    private CsvLineParser() {
    }

    static List<String> parse(String line) {
        Objects.requireNonNull(line, "line");
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;
        boolean quoteClosed = false;

        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);
            if (insideQuotes) {
                if (character == '"'
                        && index + 1 < line.length()
                        && line.charAt(index + 1) == '"') {
                    field.append('"');
                    index++;
                } else if (character == '"') {
                    insideQuotes = false;
                    quoteClosed = true;
                } else {
                    field.append(character);
                }
            } else if (quoteClosed) {
                if (character == ',') {
                    fields.add(field.toString().trim());
                    field.setLength(0);
                    quoteClosed = false;
                } else if (!Character.isWhitespace(character)) {
                    throw new IllegalArgumentException("unexpected character after quoted field");
                }
            } else if (character == '"') {
                if (field.toString().isBlank()) {
                    insideQuotes = true;
                    field.setLength(0);
                } else {
                    throw new IllegalArgumentException("unexpected quote in unquoted field");
                }
            } else if (character == ',') {
                fields.add(field.toString().trim());
                field.setLength(0);
            } else {
                field.append(character);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException("unterminated quoted field");
        }
        fields.add(field.toString().trim());
        return List.copyOf(fields);
    }
}
