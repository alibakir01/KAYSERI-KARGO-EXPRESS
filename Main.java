import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * ============================================================================
 *  KAYSERI KARGO EXPRESS
 *  Urban Logistics & Distribution System  -  COMP 206 Semester Project
 * ============================================================================
 *
 *  Mission: To deliver every package across Kayseri swiftly, reliably and at
 *  the lowest possible cost by applying fundamental data structures and graph
 *  algorithms to real city logistics.
 *
 *  Interactive console menu — all data structures and algorithms are
 *  accessible and controllable at runtime.
 */
public class Main {

    private static final String COMPANY = "KAYSERI KARGO EXPRESS";
    private static final String LINE    = "------------------------------------------------------------";
    private static final String DLINE   = "============================================================";

    // Shared system state — persists across all menu interactions
    private static final SinglyLinkedList masterRegistry = new SinglyLinkedList();
    private static final DoublyLinkedList intakeBuffer   = new DoublyLinkedList();
    private static final Queue            deliveryQueue  = new Queue();
    private static final Stack            deliveryVan    = new Stack();
    private static final AVLTree          addressDir     = new AVLTree();
    private static final CityGraph        cityMap        = new CityGraph();

    private static final Scanner sc = new Scanner(System.in);

    // File paths — set at startup so save helpers can reach them
    private static String PKG_FILE = "packageData.txt";
    private static String MAP_FILE = "mapData.txt";

    // -------------------------------------------------------------------------

    public static void main(String[] args) {
        if (args.length > 0) MAP_FILE = args[0];
        if (args.length > 1) PKG_FILE = args[1];

        printBanner();
        System.out.println("Working directory  : " + new java.io.File("").getAbsolutePath());
        loadMap(MAP_FILE);
        loadPackages(PKG_FILE);

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": menuSLL();     break;
                case "2": menuDLL();     break;
                case "3": menuDispatch(); break;
                case "4": menuAVL();     break;
                case "5": menuDijkstra(); break;
                case "6": menuMST();     break;
                case "0": running = false; break;
                default:
                    System.out.println("  Invalid choice. Please try again.");
            }
        }

        System.out.println();
        System.out.println(DLINE);
        System.out.println("  " + COMPANY + " - all systems operational. Drive safe!");
        System.out.println(DLINE);
    }

    // =========================================================================
    //  MAIN MENU
    // =========================================================================

    private static void printMainMenu() {
        System.out.println();
        System.out.println(DLINE);
        System.out.println("  MAIN MENU  -  " + COMPANY);
        System.out.println(DLINE);
        System.out.println("  [1]  Master Registry      - SLL  (Audit Log)");
        System.out.println("  [2]  Intake Buffer        - DLL  (Arrival Stream)");
        System.out.println("  [3]  Dispatch             - Queue & Stack");
        System.out.println("  [4]  Address Directory    - AVL Tree");
        System.out.println("  [5]  Shortest Path        - Dijkstra");
        System.out.println("  [6]  City Network MST     - Kruskal's");
        System.out.println("  [0]  Exit");
        System.out.println(LINE);
        System.out.print("Your choice: ");
    }

    // =========================================================================
    //  [1] MASTER REGISTRY  —  SLL
    // =========================================================================

    private static void menuSLL() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println(DLINE);
            System.out.println("  [1] MASTER REGISTRY  (Singly Linked List)");
            System.out.println(DLINE);
            System.out.println("  [1]  Add package to log        (addRecord)");
            System.out.println("  [2]  Display full log          (displayLog)");
            System.out.println("  [0]  Back to main menu");
            System.out.println(LINE);
            System.out.print("Your choice: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1":
                    System.out.print("  Package ID   : ");
                    String id1 = sc.nextLine().trim();
                    System.out.print("  Destination  : ");
                    String dest1 = sc.nextLine().trim();
                    Package pkg1 = new Package(id1, dest1);
                    masterRegistry.addRecord(pkg1);
                    appendPackageToFile(pkg1);
                    System.out.println("  -> [" + id1 + " -> " + dest1 + "] added to the audit log and saved to " + PKG_FILE + ".");
                    break;
                case "2":
                    System.out.println();
                    masterRegistry.displayLog();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    // =========================================================================
    //  [2] INTAKE BUFFER  —  DLL
    // =========================================================================

    private static void menuDLL() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println(DLINE);
            System.out.println("  [2] INTAKE BUFFER  (Doubly Linked List)");
            System.out.println(DLINE);
            System.out.println("  [1]  Add package to tail       (insertAtTail)");
            System.out.println("  [2]  Display buffer");
            System.out.println("  [3]  Remove package by ID      (removePackage)");
            System.out.println("  [4]  Remove from head          (removeFromHead)");
            System.out.println("  [0]  Back to main menu");
            System.out.println(LINE);
            System.out.print("Your choice: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1":
                    System.out.print("  Package ID   : ");
                    String id2 = sc.nextLine().trim();
                    Package existing = masterRegistry.findPackage(id2);
                    String dest2;
                    boolean isNew = (existing == null);
                    if (!isNew) {
                        dest2 = existing.getDestination();
                        System.out.println("  Destination  : " + dest2 + "  (auto-filled from registry)");
                    } else {
                        System.out.print("  Destination  : ");
                        dest2 = sc.nextLine().trim();
                    }
                    Package pkg2 = new Package(id2, dest2);
                    intakeBuffer.insertAtTail(pkg2);
                    if (isNew) {
                        // brand-new package: register it and persist to file
                        masterRegistry.addRecord(pkg2);
                        appendPackageToFile(pkg2);
                        System.out.println("  -> [" + id2 + " -> " + dest2 + "] added to buffer, registry and saved to " + PKG_FILE + ".");
                    } else {
                        System.out.println("  -> [" + id2 + " -> " + dest2 + "] added to the buffer tail.");
                    }
                    break;
                case "2":
                    System.out.println();
                    intakeBuffer.display();
                    break;
                case "3":
                    System.out.print("  Package ID to remove: ");
                    String rid = sc.nextLine().trim();
                    boolean removed = intakeBuffer.removePackage(new Package(rid, ""));
                    if (removed) {
                        System.out.println("  -> " + rid + " removed from the buffer.");
                    } else {
                        System.out.println("  -> " + rid + " not found in the buffer.");
                    }
                    break;
                case "4":
                    Package head = intakeBuffer.removeFromHead();
                    if (head != null) {
                        System.out.println("  -> Removed from head: " + head);
                    } else {
                        System.out.println("  -> Buffer is empty.");
                    }
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    // =========================================================================
    //  [3] DISPATCH  —  QUEUE & STACK
    // =========================================================================

    private static void menuDispatch() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println(DLINE);
            System.out.println("  [3] DISPATCH  (Queue & Stack)");
            System.out.println(DLINE);
            System.out.println("  --- Standard Delivery Line (Queue / FIFO) ---");
            System.out.println("  [1]  Enqueue package           (enqueue)");
            System.out.println("  [2]  Dequeue package           (dequeue)");
            System.out.println("  [3]  Display queue");
            System.out.println("  --- Delivery Van (Stack / LIFO) ---");
            System.out.println("  [4]  Push package onto van     (push)");
            System.out.println("  [5]  Pop & deliver package     (pop)");
            System.out.println("  [6]  Display van contents");
            System.out.println("  --- Bulk Transfer ---");
            System.out.println("  [7]  Move entire buffer -> Queue (sorting station)");
            System.out.println("  [0]  Back to main menu");
            System.out.println(LINE);
            System.out.print("Your choice: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1":
                    System.out.print("  Package ID   : ");
                    String qid = sc.nextLine().trim();
                    System.out.print("  Destination  : ");
                    String qdest = sc.nextLine().trim();
                    deliveryQueue.enqueue(new Package(qid, qdest));
                    System.out.println("  -> " + qid + " enqueued. Queue size: " + deliveryQueue.size());
                    break;
                case "2":
                    Package dq = deliveryQueue.dequeue();
                    if (dq != null) {
                        System.out.println("  -> Dequeued (FIFO): " + dq);
                    } else {
                        System.out.println("  -> Delivery queue is empty.");
                    }
                    break;
                case "3":
                    System.out.println("  Queue size: " + deliveryQueue.size()
                            + (deliveryQueue.isEmpty() ? "  (empty)" : ""));
                    break;
                case "4":
                    System.out.print("  Package ID   : ");
                    String sid = sc.nextLine().trim();
                    System.out.print("  Destination  : ");
                    String sdest = sc.nextLine().trim();
                    deliveryVan.push(new Package(sid, sdest));
                    System.out.println("  -> " + sid + " pushed onto van. Van size: " + deliveryVan.size());
                    break;
                case "5":
                    Package popped = deliveryVan.pop();
                    if (popped != null) {
                        System.out.println("  -> [Van] Delivering (LIFO): " + popped);
                    } else {
                        System.out.println("  -> Van is empty.");
                    }
                    break;
                case "6":
                    System.out.println("  Van size: " + deliveryVan.size()
                            + (deliveryVan.isEmpty() ? "  (empty)" : ""));
                    break;
                case "7":
                    int moved = 0;
                    Package p;
                    while ((p = intakeBuffer.removeFromHead()) != null) {
                        deliveryQueue.enqueue(p);
                        System.out.println("  Enqueued: " + p);
                        moved++;
                    }
                    System.out.println("  -> " + moved + " packages moved from buffer to delivery queue.");
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    // =========================================================================
    //  [4] ADDRESS DIRECTORY  —  AVL TREE
    // =========================================================================

    private static void menuAVL() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println(DLINE);
            System.out.println("  [4] ADDRESS DIRECTORY  (AVL Tree)");
            System.out.println(DLINE);
            System.out.println("  [1]  Insert address            (insert)");
            System.out.println("  [2]  Search by neighborhood    (search)");
            System.out.println("  [3]  Display all (in-order)");
            System.out.println("  [0]  Back to main menu");
            System.out.println(LINE);
            System.out.print("Your choice: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1":
                    System.out.print("  Neighborhood : ");
                    String nb = sc.nextLine().trim();
                    System.out.print("  Customer ID  : ");
                    String cid = sc.nextLine().trim();
                    addressDir.insert(nb, cid);
                    System.out.println("  -> " + nb + " -> " + cid + " inserted into AVL tree.");
                    break;
                case "2":
                    System.out.print("  Neighborhood : ");
                    String snb = sc.nextLine().trim();
                    String result = addressDir.search(snb);
                    if (result != null) {
                        System.out.println("  -> Found: " + snb + " -> customer " + result);
                    } else {
                        System.out.println("  -> '" + snb + "' not found in the directory.");
                    }
                    break;
                case "3":
                    System.out.println();
                    addressDir.displayInOrder();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("  Invalid choice.");
            }
        }
    }

    // =========================================================================
    //  [5] SHORTEST PATH  —  DIJKSTRA
    // =========================================================================

    private static void menuDijkstra() {
        System.out.println();
        System.out.println(DLINE);
        System.out.println("  [5] SHORTEST PATH  (Dijkstra's Algorithm)");
        System.out.println(DLINE);
        System.out.print("  Source neighborhood      : ");
        String start = sc.nextLine().trim();
        System.out.print("  Destination neighborhood : ");
        String end = sc.nextLine().trim();
        System.out.println();
        cityMap.calculateShortestPath(start, end);
    }

    // =========================================================================
    //  [6] MST  —  KRUSKAL'S
    // =========================================================================

    private static void menuMST() {
        System.out.println();
        cityMap.calculateMST();
    }

    // =========================================================================
    //  STARTUP HELPERS
    // =========================================================================

    private static void printBanner() {
        System.out.println(DLINE);
        System.out.println("            " + COMPANY);
        System.out.println("     Urban Logistics & Distribution System (Kayseri)");
        System.out.println(DLINE);
        System.out.println();
    }

    /**
     * Reads mapData.txt and builds the weighted city graph.
     * Lines starting with '#' or blank lines are ignored.
     * Format: Source  Destination  Distance_KM
     */
    private static void loadMap(String fileName) {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            int edges = 0;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\s+");
                if (parts.length < 3) continue;
                cityMap.addEdge(parts[0], parts[1], Integer.parseInt(parts[2]));
                edges++;
            }
            System.out.println("City map loaded    : " + edges + " roads from " + fileName);
        } catch (IOException e) {
            System.out.println("ERROR reading map file '" + fileName + "': " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("ERROR parsing a distance value in '" + fileName + "'.");
        }
    }

    /**
     * Reads packageData.txt and feeds each package into the Master Registry,
     * the Intake Buffer, and the AVL address directory.
     * Format: PackageID  Destination
     */
    private static void loadPackages(String fileName) {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\s+");
                if (parts.length < 2) continue;
                String id   = parts[0];
                String dest = parts[1];
                Package pkg = new Package(id, dest);
                masterRegistry.addRecord(pkg);
                intakeBuffer.insertAtTail(pkg);
                addressDir.insert(dest, "CUST_" + id.substring(id.lastIndexOf('_') + 1));
                count++;
            }
        } catch (IOException e) {
            System.out.println("ERROR reading package file '" + fileName + "': " + e.getMessage());
        }
        System.out.println("Packages loaded    : " + count + " packages from " + fileName);
        System.out.println();
    }

    /**
     * appendPackageToFile - Appends a single package entry to packageData.txt
     * so that new packages survive program restarts.
     * Format: PackageID  Destination
     */
    private static void appendPackageToFile(Package pkg) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(PKG_FILE, true))) {
            bw.write(pkg.getPackageID() + " " + pkg.getDestination());
            bw.newLine();
        } catch (IOException e) {
            System.out.println("  WARNING: Could not save to " + PKG_FILE + ": " + e.getMessage());
        }
    }
}
