package io.github.manasghai.urbanroute.collection;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * A fixed-capacity least-recently-used cache.
 *
 * <p>A hash map locates entries while a doubly linked list records recency.
 * Both lookup and insertion are O(1) on average. This class is not
 * thread-safe.</p>
 */
public final class LruCache<K, V> {
    private final int capacity;
    private final Map<K, Node<K, V>> entries = new HashMap<>();
    private Node<K, V> mostRecent;
    private Node<K, V> leastRecent;

    private static final class Node<K, V> {
        private final K key;
        private V value;
        private Node<K, V> previous;
        private Node<K, V> next;

        private Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    public LruCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
    }

    /** Returns and refreshes an entry, or returns an empty optional if absent. */
    public Optional<V> get(K key) {
        Objects.requireNonNull(key, "key");
        Node<K, V> node = entries.get(key);
        if (node == null) {
            return Optional.empty();
        }
        moveToFront(node);
        return Optional.of(node.value);
    }

    /** Adds or updates an entry and evicts the least-recently-used entry if needed. */
    public void put(K key, V value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");

        Node<K, V> existing = entries.get(key);
        if (existing != null) {
            existing.value = value;
            moveToFront(existing);
            return;
        }

        Node<K, V> node = new Node<>(key, value);
        entries.put(key, node);
        addToFront(node);
        if (entries.size() > capacity) {
            evictLeastRecent();
        }
    }

    public int size() {
        return entries.size();
    }

    public int capacity() {
        return capacity;
    }

    public void clear() {
        entries.clear();
        mostRecent = null;
        leastRecent = null;
    }

    private void moveToFront(Node<K, V> node) {
        if (node == mostRecent) {
            return;
        }
        unlink(node);
        addToFront(node);
    }

    private void addToFront(Node<K, V> node) {
        node.previous = null;
        node.next = mostRecent;
        if (mostRecent != null) {
            mostRecent.previous = node;
        }
        mostRecent = node;
        if (leastRecent == null) {
            leastRecent = node;
        }
    }

    private void unlink(Node<K, V> node) {
        if (node.previous != null) {
            node.previous.next = node.next;
        }
        if (node.next != null) {
            node.next.previous = node.previous;
        }
        if (node == leastRecent) {
            leastRecent = node.previous;
        }
        if (node == mostRecent) {
            mostRecent = node.next;
        }
        node.previous = null;
        node.next = null;
    }

    private void evictLeastRecent() {
        Node<K, V> node = leastRecent;
        if (node == null) {
            throw new IllegalStateException("cache bookkeeping is inconsistent");
        }
        unlink(node);
        entries.remove(node.key);
    }
}
