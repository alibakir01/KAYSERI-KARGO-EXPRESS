/**
 * Kayseri Kargo Express - Standard Delivery line (Queue, FIFO).
 *
 * The first package to reach the sorting station is the first one moved to the
 * loading dock. Implemented manually with linked nodes (front + rear pointers)
 * so that both enqueue and dequeue are O(1).
 */
public class Queue {

    private static class Node {
        Package data;
        Node next;

        Node(Package data) {
            this.data = data;
        }
    }

    private Node front; // remove from here
    private Node rear;  // add here
    private int size;

    public Queue() {
        front = null;
        rear = null;
        size = 0;
    }

    /**
     * enqueue - Adds a package to the BACK of the line.
     * Time complexity: O(1).
     */
    public void enqueue(Package pkg) {
        Node node = new Node(pkg);
        if (rear == null) {
            front = node;
            rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }

    /**
     * dequeue - Removes and returns the package at the FRONT of the line.
     * Time complexity: O(1).
     */
    public Package dequeue() {
        if (front == null) {
            return null;
        }
        Package data = front.data;
        front = front.next;
        if (front == null) {
            rear = null; // queue became empty
        }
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
