/**
 * Kayseri Kargo Express - Address Directory (AVL Tree).
 *
 * Stores neighborhood names (key) together with a customer ID (value) in a
 * self-balancing binary search tree. AVL rotations keep the height at
 * O(log n), so insert and search stay fast even with many addresses.
 */
public class AVLTree {

    /** AVL node: neighborhood key, customer value, children and height. */
    private static class Node {
        String neighborhood;
        String customerID;
        Node left;
        Node right;
        int height;

        Node(String neighborhood, String customerID) {
            this.neighborhood = neighborhood;
            this.customerID = customerID;
            this.height = 1; // a leaf has height 1
        }
    }

    private Node root;

    /* ---------- public API ---------- */

    /**
     * insert - Inserts a new address (neighborhood + customerID) into the tree.
     * Time complexity: O(log n).
     */
    public void insert(String neighborhood, String customerID) {
        root = insert(root, neighborhood, customerID);
    }

    /**
     * search - Finds the node for a neighborhood and returns its customerID,
     * or null if not found.
     * Time complexity: O(log n).
     */
    public String search(String neighborhood) {
        Node current = root;
        while (current != null) {
            int cmp = neighborhood.compareToIgnoreCase(current.neighborhood);
            if (cmp == 0) {
                return current.customerID;
            } else if (cmp < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return null;
    }

    /** Prints the directory sorted alphabetically (in-order traversal). */
    public void displayInOrder() {
        System.out.println("=== ADDRESS DIRECTORY (AVL, sorted) ===");
        if (root == null) {
            System.out.println("  (empty)");
            return;
        }
        inOrder(root);
    }

    /* ---------- internal helpers ---------- */

    private void inOrder(Node node) {
        if (node == null) return;
        inOrder(node.left);
        System.out.println("  " + node.neighborhood + " -> customer " + node.customerID);
        inOrder(node.right);
    }

    private Node insert(Node node, String neighborhood, String customerID) {
        if (node == null) {
            return new Node(neighborhood, customerID);
        }
        int cmp = neighborhood.compareToIgnoreCase(node.neighborhood);
        if (cmp < 0) {
            node.left = insert(node.left, neighborhood, customerID);
        } else if (cmp > 0) {
            node.right = insert(node.right, neighborhood, customerID);
        } else {
            node.customerID = customerID; // duplicate key: update value
            return node;
        }

        // update height and rebalance on the way back up
        node.height = 1 + Math.max(height(node.left), height(node.right));
        return balance(node);
    }

    private int height(Node node) {
        return (node == null) ? 0 : node.height;
    }

    private int balanceFactor(Node node) {
        return (node == null) ? 0 : height(node.left) - height(node.right);
    }

    /**
     * balance - Restores the AVL property for a node by applying the correct
     * single or double rotation based on its balance factor.
     */
    private Node balance(Node node) {
        int bf = balanceFactor(node);

        // Left heavy
        if (bf > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left); // Left-Right case
            }
            return rotateRight(node);              // Left-Left case
        }
        // Right heavy
        if (bf < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right); // Right-Left case
            }
            return rotateLeft(node);                  // Right-Right case
        }
        return node; // already balanced
    }

    /** rotateRight - single right rotation around the given node. */
    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;

        x.right = y;
        y.left = t2;

        y.height = 1 + Math.max(height(y.left), height(y.right));
        x.height = 1 + Math.max(height(x.left), height(x.right));
        return x; // new subtree root
    }

    /** rotateLeft - single left rotation around the given node. */
    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;

        y.left = x;
        x.right = t2;

        x.height = 1 + Math.max(height(x.left), height(x.right));
        y.height = 1 + Math.max(height(y.left), height(y.right));
        return y; // new subtree root
    }
}
