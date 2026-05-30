import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Kayseri Kargo Express - City Map & Routing (Weighted Graph).
 *
 * Neighborhoods of Kayseri are vertices; roads between them are weighted,
 * undirected edges (distance in km). The graph is stored as an adjacency
 * list. It provides:
 *   - calculateShortestPath : Dijkstra's algorithm (fastest delivery route)
 *   - calculateMST          : Kruskal's algorithm (most efficient road network)
 */
public class CityGraph {

    /** A weighted edge to a neighbouring node (used in the adjacency list). */
    private static class Edge {
        String destination;
        int weight;

        Edge(String destination, int weight) {
            this.destination = destination;
            this.weight = weight;
        }
    }

    /** A full undirected edge, used when collecting all edges for Kruskal. */
    private static class FullEdge {
        String source;
        String destination;
        int weight;

        FullEdge(String source, String destination, int weight) {
            this.source = source;
            this.destination = destination;
            this.weight = weight;
        }
    }

    // adjacency list: node -> list of outgoing edges
    private final Map<String, List<Edge>> adjacency = new HashMap<>();
    // a flat list of unique undirected edges (one entry per road)
    private final List<FullEdge> edgeList = new ArrayList<>();

    /**
     * addEdge - Builds the city map by adding an undirected road of the given
     * weight between source and destination.
     * Time complexity: O(1) amortized.
     */
    public void addEdge(String source, String destination, int weight) {
        adjacency.computeIfAbsent(source, k -> new ArrayList<>())
                 .add(new Edge(destination, weight));
        adjacency.computeIfAbsent(destination, k -> new ArrayList<>())
                 .add(new Edge(source, weight)); // undirected
        edgeList.add(new FullEdge(source, destination, weight)); // one record per road
    }

    /**
     * calculateShortestPath - Dijkstra's algorithm. Finds the minimum-distance
     * route from start to end and prints the path plus total km.
     * Time complexity: O((V + E) log V) with a binary heap.
     */
    public void calculateShortestPath(String start, String end) {
        System.out.println("=== SHORTEST PATH (Dijkstra): " + start + " -> " + end + " ===");
        if (!adjacency.containsKey(start) || !adjacency.containsKey(end)) {
            System.out.println("  One of the neighborhoods is not on the map.");
            return;
        }

        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        for (String node : adjacency.keySet()) {
            dist.put(node, Integer.MAX_VALUE);
        }
        dist.put(start, 0);

        // min-heap of (node, distanceSoFar). We store the distance INSIDE the
        // entry instead of reading a mutable map, so the heap order stays valid
        // even when a node's tentative distance is later improved.
        PriorityQueue<NodeDist> pq =
                new PriorityQueue<>((a, b) -> Integer.compare(a.dist, b.dist));
        pq.add(new NodeDist(start, 0));

        while (!pq.isEmpty()) {
            NodeDist cur = pq.poll();
            String u = cur.node;
            // lazy deletion: skip stale entries that were superseded
            if (cur.dist > dist.get(u)) continue;
            if (u.equals(end)) break;
            for (Edge e : adjacency.get(u)) {
                int newDist = dist.get(u) + e.weight;
                if (newDist < dist.get(e.destination)) {
                    dist.put(e.destination, newDist);
                    previous.put(e.destination, u);
                    pq.add(new NodeDist(e.destination, newDist));
                }
            }
        }

        if (dist.get(end) == Integer.MAX_VALUE) {
            System.out.println("  No route exists between " + start + " and " + end + ".");
            return;
        }

        // rebuild path by walking the 'previous' map backwards
        List<String> path = new ArrayList<>();
        for (String at = end; at != null; at = previous.get(at)) {
            path.add(0, at);
        }
        System.out.println("  Route : " + String.join(" -> ", path));
        System.out.println("  Total : " + dist.get(end) + " km");
    }

    /**
     * calculateMST - Kruskal's algorithm. Sorts every road by length and adds
     * the cheapest road that does not form a cycle (using a Union-Find /
     * Disjoint Set structure) until all neighborhoods are connected. This is
     * the most efficient infrastructure network for the city.
     * Time complexity: O(E log E) for the sort, near O(E) for the unions.
     */
    public void calculateMST() {
        System.out.println("=== MINIMUM SPANNING TREE (Kruskal's) ===");
        if (adjacency.isEmpty()) {
            System.out.println("  Map is empty.");
            return;
        }

        // 1. Sort all roads ascending by weight (manual selection sort to keep
        //    the algorithm transparent and dependency-free).
        List<FullEdge> sorted = new ArrayList<>(edgeList);
        for (int i = 0; i < sorted.size() - 1; i++) {
            int min = i;
            for (int j = i + 1; j < sorted.size(); j++) {
                if (sorted.get(j).weight < sorted.get(min).weight) {
                    min = j;
                }
            }
            FullEdge tmp = sorted.get(i);
            sorted.set(i, sorted.get(min));
            sorted.set(min, tmp);
        }

        // 2. Union-Find over all neighborhoods.
        Map<String, String> parent = new HashMap<>();
        for (String node : adjacency.keySet()) {
            parent.put(node, node); // each node starts in its own set
        }

        int totalWeight = 0;
        int edgesUsed = 0;
        int targetEdges = adjacency.size() - 1;

        // 3. Greedily add the next cheapest road that connects two components.
        for (FullEdge e : sorted) {
            if (edgesUsed == targetEdges) break;
            String rootA = find(parent, e.source);
            String rootB = find(parent, e.destination);
            if (!rootA.equals(rootB)) {        // no cycle -> safe to add
                parent.put(rootA, rootB);      // union the two sets
                totalWeight += e.weight;
                edgesUsed++;
                System.out.println("  " + e.source + " -- " + e.weight + " --> " + e.destination);
            }
        }
        System.out.println("  Total network length: " + totalWeight + " km");
    }

    /** Union-Find "find" with path compression. */
    private String find(Map<String, String> parent, String node) {
        String root = node;
        while (!parent.get(root).equals(root)) {
            root = parent.get(root);
        }
        // path compression: point everything on the path straight at the root
        String current = node;
        while (!current.equals(root)) {
            String next = parent.get(current);
            parent.put(current, root);
            current = next;
        }
        return root;
    }

    /** Helper for Dijkstra's heap: a node with its tentative distance. */
    private static class NodeDist {
        String node;
        int dist;

        NodeDist(String node, int dist) {
            this.node = node;
            this.dist = dist;
        }
    }
}
