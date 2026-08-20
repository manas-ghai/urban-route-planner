package io.github.manasghai.urbanroute.collection;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IndexedMinHeapTest {
    @Test
    void removesEntriesByPriorityAndBreaksTiesByInsertionOrder() {
        IndexedMinHeap<String> heap = new IndexedMinHeap<>();
        heap.add("later", 8);
        heap.add("first-tie", 3);
        heap.add("second-tie", 3);

        assertEquals("first-tie", heap.removeMin().key());
        assertEquals("second-tie", heap.removeMin().key());
        assertEquals("later", heap.removeMin().key());
        assertTrue(heap.isEmpty());
    }

    @Test
    void decreasingPriorityRestoresTheHeapInvariant() {
        IndexedMinHeap<String> heap = new IndexedMinHeap<>();
        heap.add("A", 10);
        heap.add("B", 5);
        heap.add("C", 7);

        heap.decreasePriority("A", 2);

        assertEquals(new IndexedMinHeap.Entry<>("A", 2), heap.removeMin());
        assertFalse(heap.contains("A"));
        assertEquals(2, heap.size());
    }

    @Test
    void addOrDecreaseDoesNotIncreaseAnExistingPriority() {
        IndexedMinHeap<String> heap = new IndexedMinHeap<>();
        heap.addOrDecrease("A", 4);
        heap.addOrDecrease("A", 9);
        heap.addOrDecrease("A", 1);

        assertEquals(1, heap.removeMin().priority());
    }

    @Test
    void rejectsInvalidOperations() {
        IndexedMinHeap<String> heap = new IndexedMinHeap<>();
        heap.add("A", 2);

        assertThrows(IllegalArgumentException.class, () -> heap.add("A", 3));
        assertThrows(IllegalArgumentException.class, () -> heap.decreasePriority("A", 4));
        assertThrows(NoSuchElementException.class, () -> heap.decreasePriority("missing", 1));
        assertThrows(IllegalArgumentException.class, () -> heap.add("negative", -1));

        heap.removeMin();
        assertThrows(NoSuchElementException.class, heap::removeMin);
    }
}
