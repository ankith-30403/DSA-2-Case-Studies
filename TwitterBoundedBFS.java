import java.util.*;

/*
 * CASE STUDY: X (Twitter) - Bounded BFS Tweet Reach Prediction
 * Algorithm: Breadth First Search with depth bound and visited set
 * Source: User A, depth limit = 3
 */
public class TwitterBoundedBFS {

    static Map<String, List<String>> graph = new LinkedHashMap<>();

    static class BFSEntry {
        String node;
        int depth;

        BFSEntry(String node, int depth) {
            this.node = node;
            this.depth = depth;
        }
    }

    static void addEdge(String from, String to) {
        graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
        graph.computeIfAbsent(to, k -> new ArrayList<>());
    }

    static int boundedBFS(String source, int depthLimit) {
        Set<String> visited = new LinkedHashSet<>();
        Queue<BFSEntry> queue = new LinkedList<>();
        Map<String, List<String>> discoveryPaths = new LinkedHashMap<>();

        visited.add(source);
        queue.add(new BFSEntry(source, 0));

        System.out.println("\nBFS Traversal Log:");
        System.out.println("------------------------------------------------------------");
        System.out.printf("%-8s %-8s %-15s %-25s%n", "Node", "Depth", "Via", "Action");
        System.out.println("------------------------------------------------------------");
        System.out.printf("%-8s %-8d %-15s %-25s%n", source, 0, "SOURCE", "ENQUEUED");

        while (!queue.isEmpty()) {
            BFSEntry current = queue.poll();

            if (current.depth >= depthLimit) {
                continue;
            }

            for (String neighbour : graph.getOrDefault(current.node, new ArrayList<>())) {
                discoveryPaths.computeIfAbsent(neighbour, k -> new ArrayList<>()).add(current.node);

                if (!visited.contains(neighbour)) {
                    visited.add(neighbour);
                    queue.add(new BFSEntry(neighbour, current.depth + 1));
                    System.out.printf("%-8s %-8d %-15s %-25s%n",
                            neighbour, current.depth + 1, current.node, "ENQUEUED");
                } else {
                    System.out.printf("%-8s %-8d %-15s %-25s%n",
                            neighbour, current.depth + 1, current.node,
                            "SKIPPED - duplicate prevented");
                }
            }
        }

        System.out.println("------------------------------------------------------------");
        System.out.println("\nOverlap Audit:");
        boolean overlapFound = false;
        for (Map.Entry<String, List<String>> entry : discoveryPaths.entrySet()) {
            if (entry.getValue().size() > 1) {
                overlapFound = true;
                System.out.println("Node " + entry.getKey() + " discovered via: " + entry.getValue()
                        + " | without visited set: counted " + entry.getValue().size()
                        + " times | with visited set: counted 1 time");
            }
        }
        if (!overlapFound) {
            System.out.println("No overlapping paths detected.");
        }

        int reach = visited.size() - 1; // exclude author/source
        System.out.println("\nVisited Set: " + visited);
        System.out.println("Total nodes in visited set: " + visited.size());
        System.out.println("Unique Reach excluding author: " + reach + " users");
        return reach;
    }

    static int naiveBFS(String source, int depthLimit) {
        Queue<BFSEntry> queue = new LinkedList<>();
        queue.add(new BFSEntry(source, 0));
        int count = 0;

        while (!queue.isEmpty()) {
            BFSEntry current = queue.poll();

            if (!current.node.equals(source)) {
                count++;
            }

            if (current.depth >= depthLimit) {
                continue;
            }

            for (String neighbour : graph.getOrDefault(current.node, new ArrayList<>())) {
                queue.add(new BFSEntry(neighbour, current.depth + 1));
            }
        }
        return count;
    }

    static void buildGraph() {
        addEdge("A", "B");
        addEdge("A", "C");
        addEdge("B", "D");
        addEdge("B", "E");
        addEdge("C", "E");
        addEdge("C", "F");
        addEdge("D", "G");
        addEdge("E", "G");
        addEdge("E", "H");
        addEdge("F", "H");
        addEdge("F", "I");
    }

    static void printGraph() {
        System.out.println("\nGraph Adjacency List:");
        for (Map.Entry<String, List<String>> entry : graph.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                System.out.println(entry.getKey() + " -> " + entry.getValue());
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("X (Twitter) - Bounded BFS Tweet Reach Predictor");
        System.out.println("Author: User A | Depth Limit: 3 | SLA: 500 ms");
        System.out.println("============================================================");

        buildGraph();
        printGraph();

        System.out.println("\n============================================================");
        System.out.println("Phase 1: Bounded BFS WITH Visited Set");
        System.out.println("============================================================");

        long startTime = System.nanoTime();
        int correctReach = boundedBFS("A", 3);
        long endTime = System.nanoTime();
        long elapsedMs = (endTime - startTime) / 1_000_000;

        System.out.println("\nReach Prediction Result:");
        System.out.println("Predicted 10-min reach: " + correctReach + " unique users");
        System.out.println("Execution time: " + elapsedMs + " ms");
        System.out.println("SLA <= 500 ms: " + (elapsedMs <= 500 ? "PASSED" : "FAILED"));

        System.out.println("\n============================================================");
        System.out.println("Phase 2: Naive BFS WITHOUT Visited Set");
        System.out.println("============================================================");

        int naiveReach = naiveBFS("A", 3);
        System.out.println("Naive BFS reach count: " + naiveReach + " (INFLATED)");
        System.out.println("Correct BFS reach count: " + correctReach);
        System.out.println("Overcounting by: " + (naiveReach - correctReach) + " phantom users");

        System.out.println("\nPhase 3: Downstream Service Outputs");
        System.out.println("Ad-Pricing Engine -> Predicted impressions: " + correctReach + " x avg CTR");
        System.out.println("Trending Topic Score -> Reach weight: " + correctReach + " nodes x retweet probability");
        System.out.println("Content Amplification -> Depth-3 reachable: " + correctReach + " unique accounts");

        System.out.println("\nSimulation complete. BFS Reach Prediction delivered.");
        System.out.println("============================================================");
    }
}
