package io.github.manasghai.urbanroute.collection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * A binary min-heap that keeps the array index of every key.
 *
 * <p>The position map makes priority decreases O(log n) instead of requiring
 * a linear scan to locate the key. Keys must have stable {@code equals} and
 * {@code hashCode} implementations while stored in the heap.</p>
 *
 * @param <K> key type
 */
public final class IndexedMinHeap<K> {
    private final List<Node<K>> heap = new ArrayList<>();
    private final Map<K, Integer> positions = new HashMap<>();
    private long nextSequence;

    /** An immutable key-priority pair removed from the heap. */
    public record Entry<K>(K key, long priority) {
        public Entry {
            Objects.requireNonNull(key, "key");
            if (priority < 0) {
                throw new IllegalArgumentException("priority cannot be negative");
            }
        }
    }

    private static final class Node<K> {
        private final K key;
        private final long sequence;
        private long priority;

        private Node(K key, long priority, long sequence) {
            this.key = key;
            this.priority = priority;
            this.sequence = sequence;
        }
    }

    /**
     * Adds a new key.
     *
     * @throws IllegalArgumentException when the key is already present or the
     *                                  priority is negative
     */
    public void add(K key, long priority) {
        Objects.requireNonNull(key, "key");
        requireNonNegative(priority);
        if (positions.containsKey(key)) {
            throw new IllegalArgumentException("key is already present: " + key);
        }

        Node<K> node = new Node<>(key, priority, nextSequence++);
        heap.add(node);
        int index = heap.size() - 1;
        positions.put(key, index);
        bubbleUp(index);
    }

    /**
     * Adds a missing key or decreases the priority of an existing key.
     * A priority greater than or equal to the current priority has no effect.
     */
    public void addOrDecrease(K key, long priority) {
        Objects.requireNonNull(key, "key");
        requireNonNegative(priority);
        Integer index = positions.get(key);
        if (index == null) {
            add(key, priority);
        } else if (priority < heap.get(index).priority) {
            decreasePriority(key, priority);
        }
    }

    /**
     * Decreases the priority of an existing key.
     *
     * @throws NoSuchElementException if the key is absent
     * @throws IllegalArgumentException if the new priority is greater than the
     *                                  current priority
     */
    public void decreasePriority(K key, long newPriority) {
        Objects.requireNonNull(key, "key");
        requireNonNegative(newPriority);
        Integer index = positions.get(key);
        if (index == null) {
            throw new NoSuchElementException("key is not present: " + key);
        }

        Node<K> node = heap.get(index);
        if (newPriority > node.priority) {
            throw new IllegalArgumentException("new priority must not increase the current priority");
        }
        if (newPriority == node.priority) {
            return;
        }

        node.priority = newPriority;
        bubbleUp(index);
    }

    /** Removes and returns the entry with minimum priority. */
    public Entry<K> removeMin() {
        if (heap.isEmpty()) {
            throw new NoSuchElementException("heap is empty");
        }

        Node<K> minimum = heap.get(0);
        Node<K> last = heap.remove(heap.size() - 1);
        positions.remove(minimum.key);

        if (!heap.isEmpty()) {
            heap.set(0, last);
            positions.put(last.key, 0);
            sinkDown(0);
        }

        return new Entry<>(minimum.key, minimum.priority);
    }

    public boolean contains(K key) {
        return positions.containsKey(Objects.requireNonNull(key, "key"));
    }

    public int size() {
        return heap.size();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    private void bubbleUp(int startIndex) {
        int index = startIndex;
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (compare(heap.get(index), heap.get(parent)) >= 0) {
                return;
            }
            swap(index, parent);
            index = parent;
        }
    }

    private void sinkDown(int startIndex) {
        int index = startIndex;
        while (true) {
            int left = 2 * index + 1;
            if (left >= heap.size()) {
                return;
            }

            int right = left + 1;
            int smallerChild = left;
            if (right < heap.size() && compare(heap.get(right), heap.get(left)) < 0) {
                smallerChild = right;
            }

            if (compare(heap.get(index), heap.get(smallerChild)) <= 0) {
                return;
            }
            swap(index, smallerChild);
            index = smallerChild;
        }
    }

    private int compare(Node<K> first, Node<K> second) {
        int priorityComparison = Long.compare(first.priority, second.priority);
        return priorityComparison != 0
                ? priorityComparison
                : Long.compare(first.sequence, second.sequence);
    }

    private void swap(int firstIndex, int secondIndex) {
        Node<K> first = heap.get(firstIndex);
        Node<K> second = heap.get(secondIndex);
        heap.set(firstIndex, second);
        heap.set(secondIndex, first);
        positions.put(first.key, secondIndex);
        positions.put(second.key, firstIndex);
    }

    private static void requireNonNegative(long priority) {
        if (priority < 0) {
            throw new IllegalArgumentException("priority cannot be negative");
        }
    }
}
