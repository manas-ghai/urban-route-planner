# Urban Route Planner

[![Java CI](https://github.com/manas-ghai/urban-route-planner/actions/workflows/ci.yml/badge.svg)](https://github.com/manas-ghai/urban-route-planner/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-17%2B-007396?logo=openjdk)](https://openjdk.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Urban Route Planner is a dependency-free Java command-line application for
exploring a small public-transit network. It loads stops and connections from
CSV data, finds routes under different objectives, autocompletes stop names,
and caches repeated route queries.

The project focuses on a practical question: how should a route engine organize
its data so that lookup, search, pathfinding, and repeated requests remain
efficient?

## Features

- Fastest-route search using Dijkstra's algorithm
- Fewest-stops search using breadth-first search
- Stop-name autocomplete with a prefix trie
- Repeated-query caching with an O(1) LRU cache
- Immutable adjacency-list transit network
- CSV loading with validation and quoted-field support
- A self-contained sample network and runnable CLI
- JUnit 5 tests, Maven builds, JaCoCo reports, Javadocs, and GitHub Actions

## Data structures in context

| Requirement | Structure | Reason |
| --- | --- | --- |
| Store a sparse network | Adjacency lists | Iterates only over connections that actually exist |
| Select the next closest stop | Indexed binary min-heap | Supports insertion and priority decreases in O(log V) |
| Explore by number of stops | FIFO queue | Preserves breadth-first search order |
| Autocomplete stop names | Prefix trie | Finds a prefix without scanning every stop name |
| Reuse recent results | Hash map + doubly linked list | Gives O(1) lookup, refresh, and eviction |

The heap and LRU cache are implemented from first principles. Standard Java
collections are used where they provide the clearest engineering choice.

## Quick start

Requirements: JDK 17 or newer and Maven 3.8 or newer.

```bash
mvn clean verify
java -jar target/urban-route-planner-1.0.0.jar
```

Running the application without arguments shows a short demonstration. Other
commands include:

```bash
java -jar target/urban-route-planner-1.0.0.jar stats
java -jar target/urban-route-planner-1.0.0.jar route HBR TEC fastest
java -jar target/urban-route-planner-1.0.0.jar route HBR TEC fewest-stops
java -jar target/urban-route-planner-1.0.0.jar suggest "c" 5
```

Use the same commands with your own network files:

```bash
java -jar target/urban-route-planner-1.0.0.jar \
  --network data/stops.csv data/connections.csv \
  route START_ID END_ID fastest
```

The required CSV headers are `id,name` for stops and
`from_id,to_id,minutes,line,bidirectional` for connections.

Example route comparison:

```text
Fastest route
Harbor Point -> Market Square -> Central Library -> University Gate -> Technology Park
Travel time: 16 minutes
Connections: 4

Fewest-stops route
Harbor Point -> Union Station -> Technology Park
Travel time: 18 minutes
Connections: 2
```

This illustrates an important tradeoff: the path with fewer connections is not
necessarily the path with the lowest travel time.

## Project structure

```text
src/main/java       route engine, custom collections, CSV loader, and CLI
src/main/resources  sample transit network
src/test/java       unit and integration tests
docs                 architecture and complexity notes
```

See [Architecture](docs/ARCHITECTURE.md) and
[Complexity Notes](docs/COMPLEXITY.md) for the design rationale.

## Quality checks

```bash
mvn clean verify
mvn javadoc:javadoc
open target/site/jacoco/index.html
```

The CI workflow runs the test suite on Java 17 and Java 21.

## Author

Manas Ghai

## License

Released under the [MIT License](LICENSE).
