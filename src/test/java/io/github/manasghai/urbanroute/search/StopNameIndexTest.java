package io.github.manasghai.urbanroute.search;

import io.github.manasghai.urbanroute.model.Stop;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StopNameIndexTest {
    @Test
    void suggestsStopsCaseInsensitivelyInAlphabeticalOrder() {
        StopNameIndex index = StopNameIndex.from(List.of(
                new Stop("MUS", "City Museum"),
                new Stop("LIB", "Central Library"),
                new Stop("STA", "Union Station")));

        List<String> names = index.suggest("  C", 5).stream().map(Stop::name).toList();

        assertEquals(List.of("Central Library", "City Museum"), names);
        assertEquals(3, index.size());
    }

    @Test
    void appliesTheResultLimitAndHandlesMissingPrefixes() {
        StopNameIndex index = StopNameIndex.from(List.of(
                new Stop("A", "Alameda"),
                new Stop("B", "Alpine"),
                new Stop("C", "Atlas")));

        assertEquals(2, index.suggest("a", 2).size());
        assertTrue(index.suggest("z", 3).isEmpty());
    }

    @Test
    void rejectsDuplicateIdsAndInvalidLimits() {
        StopNameIndex index = new StopNameIndex();
        index.add(new Stop("A", "Alpha"));

        assertThrows(IllegalArgumentException.class,
                () -> index.add(new Stop("A", "Another Name")));
        assertThrows(IllegalArgumentException.class, () -> index.suggest("a", 0));
    }
}
