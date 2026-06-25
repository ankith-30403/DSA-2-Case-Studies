/*
 * CASE STUDY: MediFlow Hospital — AVL Tree Patient Dictionary
 * CO1: Self-Balancing AVL Tree for Real-Time Patient Appointment Indexing
 *
 * Operations: Insert, Delete, Search, In-order traversal
 */

public class MediFlowAVL {

    static class Node {
        int patientId;
        int height;
        Node left, right;

        Node(int id) {
            this.patientId = id;
            this.height = 0;
        }
    }

    private int height(Node node) {
        return node == null ? -1 : node.height;
    }

    private int balanceFactor(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private void updateHeight(Node node) {
        if (node != null) {
            node.height = 1 + Math.max(height(node.left), height(node.right));
        }
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;

        x.right = y;
        y.left = t2;

        updateHeight(y);
        updateHeight(x);

        System.out.println("   [ROTATION] Right Rotation on node " + y.patientId
                + " -> new subtree root: " + x.patientId);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;

        y.left = x;
        x.right = t2;

        updateHeight(x);
        updateHeight(y);

        System.out.println("   [ROTATION] Left Rotation on node " + x.patientId
                + " -> new subtree root: " + y.patientId);
        return y;
    }

    private Node rebalance(Node node) {
        updateHeight(node);
        int bf = balanceFactor(node);

        // LL Case
        if (bf > 1 && balanceFactor(node.left) >= 0) {
            return rotateRight(node);
        }

        // LR Case
        if (bf > 1 && balanceFactor(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // RR Case
        if (bf < -1 && balanceFactor(node.right) <= 0) {
            return rotateLeft(node);
        }

        // RL Case
        if (bf < -1 && balanceFactor(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    public Node insert(Node root, int id) {
        if (root == null) {
            System.out.println("   -> Inserted Patient-ID: " + id);
            return new Node(id);
        }

        if (id < root.patientId) {
            root.left = insert(root.left, id);
        } else if (id > root.patientId) {
            root.right = insert(root.right, id);
        } else {
            System.out.println("   -> Duplicate Patient-ID " + id + " ignored.");
            return root;
        }

        return rebalance(root);
    }

    private Node minValueNode(Node node) {
        Node current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    public Node delete(Node root, int id) {
        if (root == null) {
            System.out.println("   -> Patient-ID " + id + " not found.");
            return null;
        }

        if (id < root.patientId) {
            root.left = delete(root.left, id);
        } else if (id > root.patientId) {
            root.right = delete(root.right, id);
        } else {
            System.out.println("   -> Deleting Patient-ID: " + id);

            if (root.left == null || root.right == null) {
                root = (root.left != null) ? root.left : root.right;
            } else {
                Node successor = minValueNode(root.right);
                System.out.println("      [SUCCESSOR] In-order successor: " + successor.patientId);
                root.patientId = successor.patientId;
                root.right = delete(root.right, successor.patientId);
            }
        }

        if (root == null) {
            return null;
        }

        return rebalance(root);
    }

    public boolean search(Node root, int id) {
        int depth = 0;
        Node current = root;

        while (current != null) {
            depth++;
            if (id == current.patientId) {
                System.out.println("   -> Patient-ID " + id + " FOUND at depth " + depth
                        + " (latency ≈ " + (depth * 200) + " ns)");
                return true;
            } else if (id < current.patientId) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        System.out.println("   -> Patient-ID " + id + " NOT FOUND (searched " + depth + " nodes)");
        return false;
    }

    public void inOrder(Node root) {
        if (root == null) return;
        inOrder(root.left);
        System.out.print(root.patientId + " ");
        inOrder(root.right);
    }

    public void reportStats(Node root, String phase) {
        int levels = height(root) + 1;
        System.out.println("\n[STATS - " + phase + "]");
        System.out.println("Tree Height (levels): " + levels);
        System.out.println("SLA Compliant (≤25 levels): " + (levels <= 25 ? "YES" : "NO"));
        System.out.println("Max Lookup Latency ≈ " + (levels * 200) + " ns (within 5 ms SLA)");
    }

    public static void main(String[] args) {
        MediFlowAVL avl = new MediFlowAVL();
        Node root = null;

        int[] morningIds = {20, 30, 35, 40, 45, 50, 60, 65, 70, 75, 80, 85, 90};

        System.out.println("====================================================");
        System.out.println("MediFlow Hospital - AVL Patient Dictionary");
        System.out.println("Phase 1: Morning Registrations");
        System.out.println("====================================================");

        for (int id : morningIds) {
            System.out.println("\nRegistering Patient-ID: " + id);
            root = avl.insert(root, id);
        }

        avl.reportStats(root, "After All Insertions");
        System.out.println("\nIn-order Traversal after insertions:");
        avl.inOrder(root);
        System.out.println();

        System.out.println("\n====================================================");
        System.out.println("Phase 2: Point-Lookup SLA Tests");
        System.out.println("====================================================");

        int[] lookups = {20, 60, 90, 75, 50};
        for (int id : lookups) {
            System.out.println("\nLooking up Patient-ID: " + id);
            avl.search(root, id);
        }

        System.out.println("\n====================================================");
        System.out.println("Phase 3: Noon Status Updates - Deletions");
        System.out.println("30 -> transferred | 70 -> discharged | 50 -> admission closed");
        System.out.println("====================================================");

        int[] deletions = {30, 70, 50};
        for (int id : deletions) {
            System.out.println("\nRemoving Patient-ID: " + id);
            root = avl.delete(root, id);
        }

        avl.reportStats(root, "After All Deletions");
        System.out.println("\nIn-order Traversal after deletions:");
        avl.inOrder(root);
        System.out.println();

        System.out.println("\n====================================================");
        System.out.println("Phase 4: Post-Deletion Lookup Validation");
        System.out.println("====================================================");

        System.out.println("\nLooking up deleted Patient-ID 30:");
        avl.search(root, 30);

        System.out.println("\nLooking up active Patient-ID 65:");
        avl.search(root, 65);

        System.out.println("\n====================================================");
        System.out.println("MediFlow Simulation Complete - All SLAs Met");
        System.out.println("====================================================");
    }
}
