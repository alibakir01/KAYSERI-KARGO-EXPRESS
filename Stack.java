/**
 * Kayseri Kargo Express - Truck Loading (Stack, LIFO).
 *
 * Simulates a delivery van with a narrow cargo space: the last package loaded
 * is the first one the driver grabs at the first stop. Implemented manually
 * with linked nodes so push and pop are both O(1).
 */
public class Stack {

    private static class Node {
        Package data;
        Node next;

        Node(Package data) {
            this.data = data;
        }
    }

    private Node top; // most recently loaded package
    private int size;

    public Stack() {
        top = null;
        size = 0;
    }

    /**
     * push - Loads a package into the van (placed on top).
     * Time complexity: O(1).
     */
    public void push(Package pkg) {
        Node node = new Node(pkg);
        node.next = top;
        top = node;
        size++;
    }

    /**
     * pop - Unloads the most recently loaded package.
     * Time complexity: O(1).
     */
    public Package pop() {
        if (top == null) {
            return null;
        }
        Package data = top.data;
        top = top.next;
        size--;
        return data;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}
