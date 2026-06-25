import java.util.*;

public class BMTCBellmanFord {

    static class Edge {
        int source, destination, weight;

        Edge(int source, int destination, int weight) {
            this.source = source;
            this.destination = destination;
            this.weight = weight;
        }
    }

    static void bellmanFord(List<Edge> edges, int vertices, int source, String[] hubs) {
        int[] distance = new int[vertices];
        Arrays.fill(distance, Integer.MAX_VALUE);
        distance[source] = 0;

        for (int i = 1; i < vertices; i++) {
            for (Edge edge : edges) {
                if (distance[edge.source] != Integer.MAX_VALUE &&
                    distance[edge.source] + edge.weight < distance[edge.destination]) {
                    distance[edge.destination] = distance[edge.source] + edge.weight;
                }
            }
        }

        for (Edge edge : edges) {
            if (distance[edge.source] != Integer.MAX_VALUE &&
                distance[edge.source] + edge.weight < distance[edge.destination]) {
                System.out.println("Negative cycle detected!");
                return;
            }
        }

        System.out.println("Shortest distance from MJC:");
        for (int i = 0; i < vertices; i++) {
            System.out.println(hubs[i] + " -> " + distance[i]);
        }
    }

    public static void main(String[] args) {
        String[] hubs = {"MJC", "KEM", "JAY", "KOR", "WHF", "HBR", "MRT"};
        int vertices = hubs.length;

        List<Edge> edges = new ArrayList<>();

        edges.add(new Edge(0, 1, 8));   // MJC to KEM
        edges.add(new Edge(0, 2, 5));   // MJC to JAY
        edges.add(new Edge(1, 3, 7));   // KEM to KOR
        edges.add(new Edge(2, 3, 4));   // JAY to KOR
        edges.add(new Edge(3, 4, 6));   // KOR to WHF
        edges.add(new Edge(4, 6, -3));  // WHF to MRT
        edges.add(new Edge(6, 4, 5));   // MRT to WHF
        edges.add(new Edge(2, 5, 10));  // JAY to HBR
        edges.add(new Edge(5, 6, 2));   // HBR to MRT
        edges.add(new Edge(1, 5, 7));   // KEM to HBR
        edges.add(new Edge(3, 6, 8));   // KOR to MRT

        bellmanFord(edges, vertices, 0, hubs);
    }
}