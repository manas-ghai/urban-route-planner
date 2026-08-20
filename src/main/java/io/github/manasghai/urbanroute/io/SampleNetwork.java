package io.github.manasghai.urbanroute.io;

import io.github.manasghai.urbanroute.graph.TransitNetwork;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/** Loads the fictional network bundled with the application. */
public final class SampleNetwork {
    private static final String STOPS_RESOURCE = "/network/stops.csv";
    private static final String CONNECTIONS_RESOURCE = "/network/connections.csv";

    private SampleNetwork() {
    }

    public static TransitNetwork load() {
        InputStream stopsStream = SampleNetwork.class.getResourceAsStream(STOPS_RESOURCE);
        InputStream connectionsStream = SampleNetwork.class.getResourceAsStream(CONNECTIONS_RESOURCE);
        if (stopsStream == null || connectionsStream == null) {
            closeIfPresent(stopsStream);
            closeIfPresent(connectionsStream);
            throw new IllegalStateException("sample network resources are missing");
        }

        try (Reader stopsReader = new InputStreamReader(stopsStream, StandardCharsets.UTF_8);
             Reader connectionsReader = new InputStreamReader(
                     connectionsStream, StandardCharsets.UTF_8)) {
            return new NetworkCsvLoader().load(stopsReader, connectionsReader);
        } catch (IOException exception) {
            throw new IllegalStateException("could not load the sample network", exception);
        }
    }

    private static void closeIfPresent(InputStream stream) {
        if (stream == null) {
            return;
        }
        try {
            stream.close();
        } catch (IOException ignored) {
            // The primary failure is the missing companion resource.
        }
    }
}
