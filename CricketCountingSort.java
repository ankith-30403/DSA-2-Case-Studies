/*
 * CASE STUDY: Cricket Scoring Service using Counting Sort
 * Course Outcome: CO-5
 *
 * Problem:
 * Sort cricket ball-by-ball delivery records in chronological order using
 * composite key: (overNumber, ballNumber).
 *
 * Algorithm:
 * Stable Counting Sort is applied in LSD style:
 * 1. Sort by ball number first
 * 2. Sort by over number next
 *
 * Time Complexity: O(n + k)
 * Space Complexity: O(n + k)
 */

import java.util.Arrays;

public class CricketCountingSort {

    // Delivery class stores over number and ball number
    static class Delivery {
        int overNumber;
        int ballNumber;

        Delivery(int overNumber, int ballNumber) {
            this.overNumber = overNumber;
            this.ballNumber = ballNumber;
        }

        @Override
        public String toString() {
            return "(" + overNumber + "," + ballNumber + ")";
        }
    }

    // Stable counting sort by ball number
    static Delivery[] countingSortByBall(Delivery[] deliveries, int maxBall) {
        int n = deliveries.length;
        Delivery[] output = new Delivery[n];
        int[] count = new int[maxBall + 1];

        // Count ball number frequency
        for (Delivery d : deliveries) {
            count[d.ballNumber]++;
        }

        // Prefix sum: count[i] stores final position range
        for (int i = 1; i <= maxBall; i++) {
            count[i] += count[i - 1];
        }

        // Reverse traversal preserves stability
        for (int i = n - 1; i >= 0; i--) {
            Delivery d = deliveries[i];
            output[count[d.ballNumber] - 1] = d;
            count[d.ballNumber]--;
        }

        return output;
    }

    // Stable counting sort by over number
    static Delivery[] countingSortByOver(Delivery[] deliveries, int maxOver) {
        int n = deliveries.length;
        Delivery[] output = new Delivery[n];
        int[] count = new int[maxOver + 1];

        // Count over number frequency
        for (Delivery d : deliveries) {
            count[d.overNumber]++;
        }

        // Prefix sum
        for (int i = 1; i <= maxOver; i++) {
            count[i] += count[i - 1];
        }

        // Reverse traversal preserves stability
        for (int i = n - 1; i >= 0; i--) {
            Delivery d = deliveries[i];
            output[count[d.overNumber] - 1] = d;
            count[d.overNumber]--;
        }

        return output;
    }

    // Composite-key sorting: first ball, then over
    static Delivery[] sortDeliveries(Delivery[] deliveries, int maxOver, int maxBall) {
        Delivery[] sortedByBall = countingSortByBall(deliveries, maxBall);
        return countingSortByOver(sortedByBall, maxOver);
    }

    static void printDeliveries(String title, Delivery[] deliveries) {
        System.out.println(title);
        for (Delivery d : deliveries) {
            System.out.print(d + " ");
        }
        System.out.println("\n");
    }

    public static void main(String[] args) {
        Delivery[] deliveries = {
            new Delivery(2, 4),
            new Delivery(1, 1),
            new Delivery(3, 6),
            new Delivery(1, 5),
            new Delivery(2, 2),
            new Delivery(3, 1),
            new Delivery(1, 3),
            new Delivery(2, 6),
            new Delivery(3, 4),
            new Delivery(1, 2)
        };

        int maxOver = 3;
        int maxBall = 6;

        System.out.println("==============================================");
        System.out.println(" Cricket Scoring Service using Counting Sort");
        System.out.println(" Composite Key: (Over Number, Ball Number)");
        System.out.println("==============================================\n");

        printDeliveries("Unsorted Deliveries:", deliveries);

        Delivery[] sorted = sortDeliveries(deliveries, maxOver, maxBall);

        printDeliveries("Sorted Deliveries:", sorted);

        System.out.println("Time Complexity:");
        System.out.println("Counting Sort      : O(n + k)");
        System.out.println("Two passes         : Ball number first, Over number second");
        System.out.println("Total Complexity   : O(n + k) for small fixed ranges\n");

        System.out.println("SLA Analysis:");
        System.out.println("Total Deliveries   : " + deliveries.length);
        System.out.println("Number of Overs    : " + maxOver);
        System.out.println("Maximum Ball Number: " + maxBall);
        System.out.println("Sorting Passes     : 2");
    }
}
