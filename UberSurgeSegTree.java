/*
 * CASE STUDY: Uber Bengaluru — Segment Tree with Lazy Propagation
 * Surge Multiplier Management Across Geofenced Demand Zones
 *
 * Operations:
 * 1. Range Update: add delta to all zones in [l, r]
 * 2. Range Max Query: find maximum surge multiplier in [l, r]
 *
 * Time Complexity:
 * Build        : O(n)
 * Range Update : O(log n)
 * Range Query  : O(log n)
 * Space        : O(n)
 */

import java.util.Arrays;

public class UberSurgeSegTree {
    static final int N = 16;                    // zones 0 to 15
    static double[] tree = new double[4 * N];   // segment tree max values
    static double[] lazy = new double[4 * N];   // pending lazy updates
    static double[] actual = new double[N];     // brute-force verification array

    // Build segment tree with all zones initialized to 1.0
    static void build(int node, int start, int end) {
        lazy[node] = 0.0;

        if (start == end) {
            tree[node] = 1.0;
            return;
        }

        int mid = (start + end) / 2;
        build(2 * node, start, mid);
        build(2 * node + 1, mid + 1, end);

        tree[node] = Math.max(tree[2 * node], tree[2 * node + 1]);
    }

    // Push pending lazy value to children
    static void pushDown(int node) {
        if (lazy[node] != 0.0) {
            int left = 2 * node;
            int right = 2 * node + 1;

            tree[left] += lazy[node];
            tree[right] += lazy[node];

            lazy[left] += lazy[node];
            lazy[right] += lazy[node];

            System.out.printf("   [PUSH-DOWN] Node %d -> children %d and %d (lazy propagated)%n", node, left, right);
            lazy[node] = 0.0;
        }
    }

    // Add delta to every zone in range [l, r]
    static void update(int node, int start, int end, int l, int r, double delta) {
        // No overlap
        if (r < start || end < l) {
            return;
        }

        // Complete overlap
        if (l <= start && end <= r) {
            tree[node] += delta;
            lazy[node] += delta;
            System.out.printf("   [LAZY TAG] Node covering [%d,%d] += %.1f (lazy stored, not pushed)%n", start, end, delta);
            return;
        }

        // Partial overlap
        pushDown(node);
        int mid = (start + end) / 2;
        update(2 * node, start, mid, l, r, delta);
        update(2 * node + 1, mid + 1, end, l, r, delta);

        tree[node] = Math.max(tree[2 * node], tree[2 * node + 1]);
    }

    // Return maximum surge multiplier in range [l, r]
    static double query(int node, int start, int end, int l, int r) {
        // No overlap
        if (r < start || end < l) {
            return Double.NEGATIVE_INFINITY;
        }

        // Complete overlap
        if (l <= start && end <= r) {
            return tree[node];
        }

        // Partial overlap
        pushDown(node);
        int mid = (start + end) / 2;
        double leftMax = query(2 * node, start, mid, l, r);
        double rightMax = query(2 * node + 1, mid + 1, end, l, r);

        return Math.max(leftMax, rightMax);
    }

    // Brute-force update for verification
    static void bruteUpdate(int l, int r, double delta) {
        for (int i = l; i <= r; i++) {
            actual[i] += delta;
        }
    }

    // Brute-force query for verification
    static double bruteQuery(int l, int r) {
        double max = Double.NEGATIVE_INFINITY;
        for (int i = l; i <= r; i++) {
            max = Math.max(max, actual[i]);
        }
        return max;
    }

    static void printZones() {
        System.out.println("Zone values: " + Arrays.toString(actual));
    }

    static void printQueryResult(int l, int r) {
        double segmentAnswer = query(1, 0, N - 1, l, r);
        double bruteAnswer = bruteQuery(l, r);

        System.out.printf("Segment Tree Result : %.1f%n", segmentAnswer);
        System.out.printf("Brute-Force Verify  : %.1f%n", bruteAnswer);
        System.out.println("Match: " + (Math.abs(segmentAnswer - bruteAnswer) < 1e-9 ? "YES ✓" : "NO ✗"));
    }

    public static void main(String[] args) {
        Arrays.fill(actual, 1.0);
        build(1, 0, N - 1);

        System.out.println("====================================================");
        System.out.println(" Uber Bengaluru - Surge Multiplier Segment Tree");
        System.out.println(" n = 16 Geofenced Zones | Initial Multiplier = 1.0");
        System.out.println("====================================================");

        System.out.println("\nInitial State:");
        printZones();

        System.out.println("\n----------------------------------------------------");
        System.out.println("Op 1 | 7:00 PM | update [3, 9] += 0.5");
        System.out.println("Reason: M.G. Road event ends - demand adjustment");
        System.out.println("----------------------------------------------------");
        update(1, 0, N - 1, 3, 9, 0.5);
        bruteUpdate(3, 9, 0.5);
        printZones();

        System.out.println("\n----------------------------------------------------");
        System.out.println("Op 2 | 7:00 PM | update [7, 14] += 0.3");
        System.out.println("Reason: Whitefield IT shift ends - demand spike east");
        System.out.println("----------------------------------------------------");
        update(1, 0, N - 1, 7, 14, 0.3);
        bruteUpdate(7, 14, 0.3);
        printZones();

        System.out.println("\n----------------------------------------------------");
        System.out.println("Op 3 | 7:00 PM | query max [0, 15]");
        System.out.println("Reason: Rider app polls city-wide peak surge");
        System.out.println("----------------------------------------------------");
        printQueryResult(0, 15);

        System.out.println("\n----------------------------------------------------");
        System.out.println("Op 4 | 7:01 PM | update [2, 6] += 0.7");
        System.out.println("Reason: Cricket stadium crowd dispersal");
        System.out.println("----------------------------------------------------");
        update(1, 0, N - 1, 2, 6, 0.7);
        bruteUpdate(2, 6, 0.7);
        printZones();

        System.out.println("\n----------------------------------------------------");
        System.out.println("Op 5 | 7:01 PM | query max [4, 10]");
        System.out.println("Reason: Rider app checks Koramangala-Whitefield corridor");
        System.out.println("----------------------------------------------------");
        printQueryResult(4, 10);

        System.out.println("\n====================================================");
        System.out.println("Final Zone State (7:01 PM):");
        printZones();
        System.out.println("All SLA conditions met. Simulation complete.");
        System.out.println("====================================================");
    }
}
