package io.github.manasghai.urbanroute.io;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CsvLineParserTest {
    @Test
    void parsesQuotedCommasAndEscapedQuotes() {
        assertEquals(
                List.of("A", "Central, North", "The \"Blue\" Line"),
                CsvLineParser.parse("A,\"Central, North\",\"The \"\"Blue\"\" Line\""));
    }

    @Test
    void preservesEmptyFieldsAndTrimsOuterWhitespace() {
        assertEquals(List.of("A", "", "3"), CsvLineParser.parse(" A, ,3 "));
    }

    @Test
    void rejectsMalformedQuotes() {
        assertThrows(IllegalArgumentException.class,
                () -> CsvLineParser.parse("A,\"unterminated"));
        assertThrows(IllegalArgumentException.class,
                () -> CsvLineParser.parse("A,un\"expected"));
        assertThrows(IllegalArgumentException.class,
                () -> CsvLineParser.parse("A,\"quoted\"unexpected"));
    }
}
