/**
 * Kayseri Kargo Express - The Intake Buffer (Doubly Linked List).
 *
 * Packages arrive one by one in a stream as trucks are unloaded; the total
 * count is unknown in advance. A DLL is ideal: with a tail pointer, appending
 * a newly arrived package is O(1), and the prev pointers let us unlink any
 * node safely without re-traversing the list.
 */
public class DoublyLinkedList {

    /** Internal node with both next and prev pointers. */
    private static class Node {
        Package data;
        Node next;
        Node prev;

        Node(Package data) {
            this.data = data;
            this.next = null;
            this.prev = null;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public DoublyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * insertAtTail - Quickly add a newly arrived package to the end of the
     * buffer using the tail pointer.
     * Time complexity: O(1).
     */
    public void insertAtTail(Package pkg) {
        Node node = new Node(pkg);
        if (tail == null) {       // empty buffer
            head = node;
            tail = node;
        } else {
            tail.next = node;
            node.prev = tail;
            tail = node;
        }
        size++;
    }

    /**
     * removeFromHead - Removes the front package so it can be moved to the
     * dispatch preparation area. Returns the removed package (or null).
     * Time complexity: O(1).
     */
    public Package removeFromHead() {
        if (head == null) {
            return null;
        }
        Node removed = head;
        head = head.next;
        if (head != null) {
            head.prev = null;
        } else {                  // list became empty
            tail = null;
        }
        removed.next = null;
        size--;
        return removed.data;
    }

    /**
     * removePackage - Removes a specific package (matched by ID) from the
     * buffer, safely relinking neighbours without breaking the chain.
     * Time complexity: O(n) to locate, O(1) to unlink.
     */
    public boolean removePackage(Package pkg) {
        Node current = head;
        while (current != null) {
            if (current.data.getPackageID().equals(pkg.getPackageID())) {
                if (current.prev != null) {
                    current.prev.next = current.next;
                } else {
                    head = current.next; // removing the head
                }
                if (current.next != null) {
                    current.next.prev = current.prev;
                } else {
                    tail = current.prev; // removing the tail
                }
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /** Traverses and prints the current contents of the buffer. */
    public void display() {
        System.out.println("=== INTAKE BUFFER (Doubly Linked List) ===");
        if (head == null) {
            System.out.println("  (buffer empty)");
            return;
        }
        Node current = head;
        while (current != null) {
            System.out.print("  " + current.data);
            if (current.next != null) System.out.print(" <-> ");
            current = current.next;
        }
        System.out.println("\nBuffer size: " + size);
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}
