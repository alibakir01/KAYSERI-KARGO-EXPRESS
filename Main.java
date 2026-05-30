import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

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
 *  This driver runs an automatic end-to-end demonstration of the whole system:
 *    1. Loads the city map and the daily packages from the txt files.
 *    2. Logs packages in the Master Registry (SLL).
 *    3. Streams them through the Intake Buffer (DLL).
 *    4. Dispatches them via the standard Queue and loads a van via the Stack.
 *    5. Stores customer addresses in the AVL tree directory.
 *    6. Optimizes routes with Dijkstra and the city network with Prim's MST.
 */
public class Main {

    private static final String COMPANY = "KAYSERI KARGO EXPRESS";

    public static void main(String[] args) {
        // allow custom file paths, otherwise default to the bundled txt files
        String mapFile = (args.length > 0) ? args[0] : "mapData.txt";
        String pkgFile = (args.length > 1) ? args[1] : "packageData.txt";

        printBanner();

        // shared data structures for the whole pipeline
        SinglyLinkedList masterRegistry = new SinglyLinkedList();
        DoublyLinkedList intakeBuffer   = new DoublyLinkedList();
        CityGraph cityMap               = new CityGraph();
        AVLTree addressDirectory        = new AVLTree();

        // -------- 1. Load the city map --------
        loadMap(cityMap, mapFile);

        // -------- 2. Load packages into Registry + Intake Buffer --------
        int loaded = loadPackages(masterRegistry, intakeBuffer, addressDirectory, pkgFile);
        System.out.println("\nLoaded " + loaded + " packages for today's operation.\n");

        // -------- 3. Master Registry (SLL) --------
        masterRegistry.displayLog();

        // -------- 4. Intake Buffer (DLL) --------
        System.out.println();
        intakeBuffer.display();

        // demonstrate a targeted removal from the buffer
        System.out.println("\n-> Removing PKG_KYS_004 from the intake buffer (damaged label).");
        intakeBuffer.removePackage(new Package("PKG_KYS_004", ""));
        intakeBuffer.display();

        // -------- 5. Dispatch: Queue (FIFO) + Stack (LIFO) --------
        System.out.println("\n=== DISPATCH PREPARATION ===");
        Queue standardLine = new Queue();
        Stack deliveryVan   = new Stack();

        // move every remaining buffered package into the standard delivery line
        System.out.println("\n[Sorting station] Moving buffer -> Standard Delivery Queue (FIFO):");
        Package moved;
        while ((moved = intakeBuffer.removeFromHead()) != null) {
            standardLine.enqueue(moved);
            System.out.println("  enqueued " + moved);
        }

        // load the first few packages onto the van using a stack (narrow cargo)
        System.out.println("\n[Loading dock] Dequeue from line and PUSH onto the van (LIFO):");
        int vanCapacity = 4;
        for (int i = 0; i < vanCapacity && !standardLine.isEmpty(); i++) {
            Package p = standardLine.dequeue();
            deliveryVan.push(p);
            System.out.println("  loaded into van: " + p);
        }

        System.out.println("\n[On route] Driver POPs packages (last loaded comes out first):");
        while (!deliveryVan.isEmpty()) {
            System.out.println("  delivering " + deliveryVan.pop());
        }
        System.out.println("\nPackages still waiting in the standard queue: " + standardLine.size());

        // -------- 6. Address Directory (AVL) --------
        System.out.println();
        addressDirectory.displayInOrder();
        System.out.println("\n-> Lookup 'Talas': customer " + addressDirectory.search("Talas"));
        System.out.println("-> Lookup 'Erkilet': customer " + addressDirectory.search("Erkilet"));

        // -------- 7. City routing --------
        System.out.println();
        cityMap.calculateShortestPath("Meydan", "Mimsin");
        System.out.println();
        cityMap.calculateShortestPath("Meydan", "Anbar");
        System.out.println();
        cityMap.calculateMST();

        System.out.println("\n============================================================");
        System.out.println("  " + COMPANY + " - all systems operational. Drive safe!");
        System.out.println("============================================================");
    }

    /** Prints the company branding banner. */
    private static void printBanner() {
        System.out.println("============================================================");
        System.out.println("            " + COMPANY);
        System.out.println("     Urban Logistics & Distribution System (Kayseri)");
        System.out.println("============================================================\n");
    }

    /**
     * Reads mapData.txt and builds the weighted city graph.
     * Lines starting with '#' or blank lines are ignored.
     * Format per line: Source Destination Distance_KM
     */
    private static void loadMap(CityGraph graph, String fileName) {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            int edges = 0;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\s+");
                if (parts.length < 3) continue;
                String src = parts[0];
                String dest = parts[1];
                int weight = Integer.parseInt(parts[2]);
                graph.addEdge(src, dest, weight);
                edges++;
            }
            System.out.println("City map loaded: " + edges + " roads from " + fileName);
        } catch (IOException e) {
            System.out.println("ERROR reading map file '" + fileName + "': " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("ERROR parsing a distance value in '" + fileName + "'.");
        }
    }

    /**
     * Reads packageData.txt and feeds each package into the Master Registry,
     * the Intake Buffer, and the AVL address directory.
     * Format per line: PackageID Destination
     * Returns the number of packages loaded.
     */
    private static int loadPackages(SinglyLinkedList registry,
                                    DoublyLinkedList buffer,
                                    AVLTree directory,
                                    String fileName) {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\s+");
                if (parts.length < 2) continue;
                String id = parts[0];
                String dest = parts[1];

                Package pkg = new Package(id, dest);
                registry.addRecord(pkg);     // immutable audit log (SLL)
                buffer.insertAtTail(pkg);    // arrival stream (DLL)
                // register the destination neighborhood with a derived customer ID
                directory.insert(dest, "CUST_" + id.substring(id.lastIndexOf('_') + 1));
                count++;
            }
        } catch (IOException e) {
            System.out.println("ERROR reading package file '" + fileName + "': " + e.getMessage());
        }
        return count;
    }
}
