# Complexity Notes

Let:

- `V` be the number of stops.
- `E` be the number of directed connections.
- `L` be the length of a stop name.
- `P` be the length of an autocomplete prefix.
- `R` be the number of characters traversed while collecting suggestions.

| Operation | Time | Additional space |
| --- | ---: | ---: |
| Build adjacency-list network | O(V + E) | O(V + E) |
| Look up a stop by ID | O(1) average | O(1) |
| Fastest route with Dijkstra | O((V + E) log V) | O(V) |
| Fewest-stops route with BFS | O(V + E) | O(V) |
| Add one name to the trie | O(L) | O(L) worst case |
| Autocomplete | O(P + R) | O(P) recursion depth |
| LRU cache lookup or update | O(1) average | O(1) per entry |
| Heap insertion or priority decrease | O(log V) | O(1) |
| Remove minimum from heap | O(log V) | O(1) |

## Why the objectives need different algorithms

Breadth-first search minimizes the number of connections only when every edge
has equal cost. Transit times are unequal, so minimizing time requires a
weighted shortest-path algorithm. Because all sample travel times are positive,
Dijkstra's algorithm is appropriate.

For example, the bundled network offers these routes from Harbor Point to
Technology Park:

- Four connections totaling 16 minutes
- Two connections totaling 18 minutes

Neither route dominates the other. The correct answer depends on whether the
passenger values elapsed time or the number of stops.

## Representation tradeoffs

An adjacency matrix would make an individual edge lookup constant time but
would consume O(V^2) memory and force neighbor scans across all stops. Transit
networks are typically sparse, so adjacency lists keep memory proportional to
the connections that exist and let graph searches visit actual neighbors.

The indexed heap uses extra O(V) map storage to support efficient priority
decreases. This avoids duplicate queue entries and keeps its invariant visible,
at the cost of more bookkeeping than Java's general-purpose `PriorityQueue`.
