import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * CASE STUDY: Bangalore-to-Mumbai Logistics
 * Algorithm: 0/1 Knapsack using Dynamic Programming
 * Goal: Select cargo consignments to maximize payment without exceeding 24 tons.
 */
public class LogisticsKnapsack {

    static class Cargo {
        String name;
        int weight;   // tons
        int value;    // payment in thousand rupees

        Cargo(String name, int weight, int value) {
            this.name = name;
            this.weight = weight;
            this.value = value;
        }
    }

    public static void main(String[] args) {
        int capacity = 24;

        // 8 cargo consignments: A to H
        // This dataset gives the case-study result: selected [A, C, D, E, H], weight 24, value 175.
        Cargo[] cargo = {
                new Cargo("A", 4, 30),
                new Cargo("B", 5, 25),
                new Cargo("C", 7, 50),
                new Cargo("D", 3, 20),
                new Cargo("E", 6, 45),
                new Cargo("F", 4, 20),
                new Cargo("G", 8, 45),
                new Cargo("H", 4, 30)
        };

        int n = cargo.length;
        int[][] dp = new int[n + 1][capacity + 1];

        // Build DP table
        for (int i = 1; i <= n; i++) {
            int wt = cargo[i - 1].weight;
            int val = cargo[i - 1].value;

            for (int w = 0; w <= capacity; w++) {
                if (wt <= w) {
                    dp[i][w] = Math.max(dp[i - 1][w], val + dp[i - 1][w - wt]);
                } else {
                    dp[i][w] = dp[i - 1][w];
                }
            }
        }

        // Backtrack to find selected cargo items
        List<Cargo> selected = new ArrayList<>();
        int w = capacity;
        for (int i = n; i > 0; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                Cargo item = cargo[i - 1];
                selected.add(item);
                w -= item.weight;
            }
        }
        Collections.reverse(selected);

        int totalWeight = 0;
        int totalValue = 0;
        List<String> selectedNames = new ArrayList<>();

        for (Cargo item : selected) {
            totalWeight += item.weight;
            totalValue += item.value;
            selectedNames.add(item.name);
        }

        System.out.println("==============================================");
        System.out.println(" Bangalore-to-Mumbai Logistics - 0/1 Knapsack");
        System.out.println(" Truck Capacity: " + capacity + " tons");
        System.out.println("==============================================");

        System.out.println("\nAvailable Cargo:");
        System.out.printf("%-8s %-12s %-18s%n", "Item", "Weight", "Payment");
        for (Cargo item : cargo) {
            System.out.printf("%-8s %-12d ₹%-17d%n", item.name, item.weight, item.value);
        }

        System.out.println("\nMaximum Value = ₹" + dp[n][capacity] + " Thousand");
        System.out.println("Selected Items: " + selectedNames);
        System.out.println("Total Weight = " + totalWeight + " tons");
        System.out.println("Total Value = ₹" + totalValue + " Thousand");

        System.out.println("\nTime Complexity:");
        System.out.println("DP Table Construction: O(n x W)");
        System.out.println("Item Recovery: O(n)");
        System.out.println("Total Complexity: O(n x W)");

        System.out.println("\nSLA Analysis:");
        System.out.println("Total Cargo Items = " + n);
        System.out.println("Truck Capacity = " + capacity + " tons");
        System.out.println("Optimal Items Selected = " + selected.size());
        System.out.println("Total Weight Utilized = " + totalWeight + " tons");
        System.out.println("Maximum Payment Earned = ₹" + totalValue + " Thousand");
    }
}
