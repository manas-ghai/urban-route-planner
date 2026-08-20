package io.github.manasghai.urbanroute;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UrbanRouteApplicationTest {
    private ByteArrayOutputStream outputBytes;
    private ByteArrayOutputStream errorBytes;
    private UrbanRouteApplication application;

    @BeforeEach
    void setUp() {
        outputBytes = new ByteArrayOutputStream();
        errorBytes = new ByteArrayOutputStream();
        application = new UrbanRouteApplication(
                new PrintStream(outputBytes, true, StandardCharsets.UTF_8),
                new PrintStream(errorBytes, true, StandardCharsets.UTF_8));
    }

    @Test
    void demonstrationComparesTwoRouteObjectives() {
        assertEquals(0, application.run());

        String output = outputBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Fastest route"));
        assertTrue(output.contains("Travel time: 16 minutes"));
        assertTrue(output.contains("Fewest-stops route"));
        assertTrue(output.contains("Travel time: 18 minutes"));
    }

    @Test
    void routeAndSuggestionCommandsProduceUsefulOutput() {
        assertEquals(0, application.run("route", "HBR", "TEC", "fastest"));
        assertTrue(outputBytes.toString(StandardCharsets.UTF_8).contains("Technology Park"));

        outputBytes.reset();
        assertEquals(0, application.run("suggest", "c", "2"));
        String output = outputBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("[LIB] Central Library"));
        assertTrue(output.contains("[MUS] City Museum"));
    }

    @Test
    void invalidCommandsReturnAnErrorStatus() {
        assertEquals(1, application.run("route", "HBR"));
        assertTrue(errorBytes.toString(StandardCharsets.UTF_8).contains("Usage: route"));
    }
}
