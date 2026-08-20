package io.github.manasghai.urbanroute.graph;

import io.github.manasghai.urbanroute.model.Connection;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransitNetworkTest {
    @Test
    void buildsAnImmutableAdjacencyListNetwork() {
        TransitNetwork network = TransitNetwork.builder()
                .addStop("A", "Alpha")
                .addStop("B", "Beta")
                .addBidirectionalConnection("A", "B", 7, "Blue")
                .build();

        assertEquals(2, network.stopCount());
        assertEquals(2, network.connectionCount());
        assertEquals(new Connection("B", 7, "Blue"), network.connectionsFrom("A").get(0));
        assertThrows(UnsupportedOperationException.class,
                () -> network.connectionsFrom("A").add(new Connection("B", 1, "Other")));
    }

    @Test
    void validatesStopsAndConnections() {
        TransitNetwork.Builder builder = TransitNetwork.builder()
                .addStop("A", "Alpha")
                .addStop("B", "Beta");

        assertThrows(IllegalArgumentException.class, () -> builder.addStop("A", "Again"));
        assertThrows(IllegalArgumentException.class,
                () -> builder.addConnection("A", "missing", 3, "Blue"));
        assertThrows(IllegalArgumentException.class,
                () -> builder.addConnection("A", "A", 3, "Blue"));

        builder.addConnection("A", "B", 3, "Blue");
        assertThrows(IllegalArgumentException.class,
                () -> builder.addConnection("A", "B", 3, "Blue"));
    }

    @Test
    void rejectsAnEmptyNetworkAndUnknownLookups() {
        assertThrows(IllegalStateException.class, () -> TransitNetwork.builder().build());
        TransitNetwork network = TransitNetwork.builder().addStop("A", "Alpha").build();
        assertThrows(IllegalArgumentException.class, () -> network.requireStop("missing"));
        assertThrows(IllegalArgumentException.class, () -> network.connectionsFrom("missing"));
    }
}
