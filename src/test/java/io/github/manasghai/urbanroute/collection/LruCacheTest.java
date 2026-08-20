package io.github.manasghai.urbanroute.collection;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LruCacheTest {
    @Test
    void evictsTheLeastRecentlyUsedEntry() {
        LruCache<String, Integer> cache = new LruCache<>(2);
        cache.put("A", 1);
        cache.put("B", 2);
        assertEquals(1, cache.get("A").orElseThrow().intValue());

        cache.put("C", 3);

        assertFalse(cache.get("B").isPresent());
        assertEquals(1, cache.get("A").orElseThrow().intValue());
        assertEquals(3, cache.get("C").orElseThrow().intValue());
    }

    @Test
    void updatingAnEntryRefreshesIt() {
        LruCache<String, Integer> cache = new LruCache<>(2);
        cache.put("A", 1);
        cache.put("B", 2);
        cache.put("A", 10);
        cache.put("C", 3);

        assertEquals(10, cache.get("A").orElseThrow().intValue());
        assertFalse(cache.get("B").isPresent());
        assertEquals(2, cache.size());
        assertEquals(2, cache.capacity());
    }

    @Test
    void clearRemovesEveryEntry() {
        LruCache<String, Integer> cache = new LruCache<>(1);
        cache.put("A", 1);
        cache.clear();

        assertEquals(0, cache.size());
        assertTrue(cache.get("A").isEmpty());
    }

    @Test
    void rejectsInvalidCapacityAndNullValues() {
        assertThrows(IllegalArgumentException.class, () -> new LruCache<>(0));
        LruCache<String, Integer> cache = new LruCache<>(1);
        assertThrows(NullPointerException.class, () -> cache.put("A", null));
    }
}
