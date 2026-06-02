/**
 * Kayseri Kargo Express - The Master Registry (Singly Linked List).
 *
 * Stores the immutable daily record of every package that enters the
 * warehouse, used for end-of-day auditing. Implemented manually (no
 * java.util.LinkedList) as required by the project.
 */
public class SinglyLinkedList {

    /** Internal node: holds a package and a pointer to the next node. */
    private static class Node {
        Package data;
        Node next;

        Node(Package data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head; // first node in the log
    private Node tail; // last node, kept so addRecord is O(1)
    private int size;

    public SinglyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * addRecord - Appends a package to the END of the log.
     * Time complexity: O(1) thanks to the tail pointer.
     */
    public void addRecord(Package pkg) {
        Node node = new Node(pkg);
        if (head == null) {       // empty list
            head = node;
            tail = node;
        } else {                  // attach after current tail
            tail.next = node;
            tail = node;
        }
        size++;
    }

    /**
     * displayLog - Traverses the SLL and prints the daily record.
     * Time complexity: O(n).
     */
    public void displayLog() {
        System.out.println("=== MASTER REGISTRY (Daily Audit Log) ===");
        if (head == null) {
            System.out.println("  (no records)");
            return;
        }
        Node current = head;
        int i = 1;
        while (current != null) {
            System.out.println("  " + (i++) + ". " + current.data);
            current = current.next;
        }
        System.out.println("Total records logged: " + size);
    }

    /**
     * findPackage - Searches the log for a package by ID.
     * Returns the Package if found, null otherwise.
     * Time complexity: O(n).
     */
    public Package findPackage(String packageID) {
        Node current = head;
        while (current != null) {
            if (current.data.getPackageID().equals(packageID)) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    public int size() {
        return size;
    }
}
