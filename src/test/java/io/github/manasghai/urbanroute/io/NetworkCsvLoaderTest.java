package io.github.manasghai.urbanroute.io;

import io.github.manasghai.urbanroute.graph.TransitNetwork;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NetworkCsvLoaderTest {
    private static final String VALID_STOPS = """
            id,name
            A,"Alpha, North"
            B,Beta
            """;

    @Test
    void loadsQuotedStopsAndBidirectionalConnections() throws IOException {
        String connections = """
                from_id,to_id,minutes,line,bidirectional
                A,B,5,Blue,true
                """;

        TransitNetwork network = load(VALID_STOPS, connections);

        assertEquals("Alpha, North", network.requireStop("A").name());
        assertEquals(2, network.stopCount());
        assertEquals(2, network.connectionCount());
    }

    @Test
    void rejectsConnectionsToUnknownStops() {
        String connections = """
                from_id,to_id,minutes,line,bidirectional
                A,Z,5,Blue,false
                """;

        assertThrows(NetworkFormatException.class, () -> load(VALID_STOPS, connections));
    }

    @Test
    void rejectsInvalidTravelTimesAndBooleans() {
        String invalidTime = """
                from_id,to_id,minutes,line,bidirectional
                A,B,zero,Blue,false
                """;
        String invalidBoolean = """
                from_id,to_id,minutes,line,bidirectional
                A,B,5,Blue,yes
                """;

        assertThrows(NetworkFormatException.class, () -> load(VALID_STOPS, invalidTime));
        assertThrows(NetworkFormatException.class, () -> load(VALID_STOPS, invalidBoolean));
    }

    @Test
    void rejectsUnexpectedHeaders() {
        String wrongHeader = "stop_id,name\nA,Alpha\n";
        String connections = "from_id,to_id,minutes,line,bidirectional\n";

        assertThrows(NetworkFormatException.class, () -> load(wrongHeader, connections));
    }

    private static TransitNetwork load(String stops, String connections) throws IOException {
        return new NetworkCsvLoader().load(
                new StringReader(stops), new StringReader(connections));
    }
}
