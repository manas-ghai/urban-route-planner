# Architecture

Urban Route Planner separates input, indexing, algorithms, and presentation so
that each part can be tested independently.

## Request flow

```mermaid
flowchart TD
    CSV["CSV network data"] --> Loader["Validated loader"]
    Loader --> Graph["Immutable adjacency lists"]
    CLI["CLI request"] --> Planner["Route planner"]
    Graph --> Planner
    Planner --> Cache["LRU route cache"]
    Planner --> Search["BFS or Dijkstra"]
    Search --> Result["Immutable route result"]
```

## Main components

### `TransitNetwork`

The network is built through a validating builder and becomes immutable after
construction. Each stop ID maps to a stop, and each stop maps to its outgoing
connections. Immutability prevents cached routes from becoming inconsistent
with a network that changes underneath them.

### `RoutePlanner`

The planner selects an algorithm based on the requested objective:

- `FASTEST` uses Dijkstra's algorithm and travel minutes as edge weights.
- `FEWEST_STOPS` uses breadth-first search and treats every connection equally.

Both algorithms retain predecessor information and reconstruct a route only
after reaching the destination.

### `IndexedMinHeap`

A normal priority queue can insert a new entry whenever a shorter distance is
found, leaving stale entries behind. This implementation instead combines a
binary heap with a key-to-index map. It can locate a stop and decrease its
priority in logarithmic time while keeping at most one heap entry per stop.

### `LruCache`

The route cache combines a hash map with a doubly linked list. The map locates a
query result, while the list records recency. A successful lookup moves its node
to the front, and an insertion beyond capacity removes the node at the back.

### `StopNameIndex`

The prefix trie stores normalized stop names one character at a time. Children
are kept in sorted maps, making autocomplete output deterministic without
sorting the entire stop collection for every query.

### `NetworkCsvLoader`

The loader accepts either file paths or readers, which keeps file-system code
out of parser tests. It verifies headers, field counts, IDs, positive travel
times, Boolean values, duplicate records, and references to unknown stops.

## Deliberate scope

This is an in-memory engine for small networks. A larger deployment would need
persistent storage, real-time service updates, geographic coordinates,
multi-criteria routing, and concurrent cache access. Those concerns are kept
outside the project so its core tradeoffs remain clear.
