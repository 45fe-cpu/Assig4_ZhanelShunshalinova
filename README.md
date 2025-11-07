1. Overview
   This project implements a complete graph-processing pipeline required for the Smart City Scheduling assignment:
   Strongly Connected Components (Tarjan)
   Condensation graph construction
   Topological sorting (Kahn)
   Single-source shortest paths on DAG (DP)
   Longest / Critical path detection
   Execution metrics and instrumentation
   Clean Architecture–oriented modular structure
   All algorithms are implemented from scratch, without external graph libraries.
2. Architecture
   The project follows a layered, clean-architecture layout:
   graph/
   domain/          # Core entities (Graph, Edge, PathResult, SCCResult)
   usecase/         # Algorithms: SCC, topo, shortest/longest paths
   adapter/         # GraphLoader — JSON → Graph
   infrastructure/  # DataGenerator — synthetic datasets
   common/          # Metrics (instrumentation)
   app/             # Main entry point
   Dependencies flow strictly inward:
   app → adapter/infrastructure → usecase → domain
   domain has no outward dependencies
   This ensures testability, separation of concerns, and a stable design.
3. Weight Model
   The project uses the edge-based weight model:
   Each edge has an integer weight w.
   The JSON dataset includes:
   "weight_model": "edge"
   DAG shortest paths use classic DP over topological order.
   Longest paths are computed via weight inversion.
4. Input Format (JSON)
   Example (tasks.json):
   {
   "directed": true,
   "n": 8,
   "edges": [
   {"u": 0, "v": 1, "w": 3},
   {"u": 1, "v": 2, "w": 2},
   {"u": 2, "v": 3, "w": 4},
   {"u": 3, "v": 1, "w": 1},
   {"u": 4, "v": 5, "w": 2},
   {"u": 5, "v": 6, "w": 5},
   {"u": 6, "v": 7, "w": 1}
   ],
   "source": 4,
   "weight_model": "edge"
   }
   Used fields:
   source — entry point for shortest path
   edges — weighted adjacency list
   Graph may contain cycles; SCC compression handles them.
5. Algorithms Implemented
   5.1 SCC — Tarjan
   Recursive Tarjan algorithm
   Tracks:
   DFS calls
   edge traversals
   Produces:
   list of SCCs
   condensation DAG
   5.2 Topological Sorting — Kahn
   Applied to condensation DAG
   Tracks:
   queue operations (push/pop)
   Produces:
   component order
   expanded order of original tasks (required by assignment)
   5.3 DAG Shortest Paths (DP)
   Classic DP on topological order
   Predecessor tracking
   Path reconstruction method included
   5.4 Longest / Critical Path
   Uses weight inversion
   Computes the maximum path over all possible sources
   Reconstructs one critical path
6. Metrics Collected
   Instrumentation is handled via a unified Metrics class.
   Collected metrics:
   Algorithm	Metrics
   Tarjan	DFS visits, edge scans
   Kahn	Queue operations
   Shortest paths	Edge relaxations, edge scans
   All	Execution time (ns)
   Metrics are printed at the end of execution.
7. Output Example
1. STRONGLY CONNECTED COMPONENTS:
   Components found: 3
   Component 0: [1,2,3]
   Component 1: [0]
   Component 2: [4,5,6,7]

2. TOPOLOGICAL ORDER OF CONDENSATION DAG:
   Component order: [1,0,2]
   Derived task order: [0,1,2,3,4,5,6,7]

3. SHORTEST PATHS FROM COMPONENT 2:
   to 2: 0
   to 1: 2
   to 0: 4
   Path: [2 → 1 → 0]

CRITICAL PATH:
Components: [1, 0, 2]
Length: 10

METRICS:
SCC: dfs=8, edges=12
Topo: queue ops=7
Paths: relaxations=5, edges=9
8. Running the Project
   IntelliJ IDEA
   Open the project folder.
   Ensure JDK 17+ is installed.
   Run:
   graph.app.Main
   Maven (optional)
   mvn compile
   mvn exec:java -Dexec.mainClass="graph.app.Main"
9. Synthetic Dataset Generation
   The project includes an automated dataset generator.
   It produces 9 datasets:
   Small: 3 graphs (DAG, cyclic, mixed)
   Medium: 3 graphs
   Large: 3 graphs
   All files appear under /data.
   Each dataset includes:
   number of nodes n
   edges
   weight model
   source node
   Used for performance profiling and metrics comparison.
10. Testing
    JUnit tests included cover:
    SCC on cyclic and acyclic graphs
    Topological sorter on multiple-source DAG
    Shortest path correctness on small deterministic cases
    Critical path bounds
    Tests are located in:
    src/test/java/graph/...
11. Conclusion
    This project provides a complete, efficient, and cleanly architected solution for:
    collapsing cycles (SCC),
    extracting a DAG structure,
    deterministically ordering tasks,
    computing shortest/longest paths,
    profiling execution through metrics.