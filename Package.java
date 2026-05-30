/**
 * Kayseri Kargo Express - Urban Logistics & Distribution System
 *
 * Package: the core data entity that flows through every data structure
 * in the system (warehouse log, intake buffer, dispatch queue/stack, routing).
 */
public class Package {
    private final String packageID;   // e.g. PKG_KYS_001
    private final String destination; // target neighborhood, e.g. Talas

    public Package(String packageID, String destination) {
        this.packageID = packageID;
        this.destination = destination;
    }

    public String getPackageID() {
        return packageID;
    }

    public String getDestination() {
        return destination;
    }

    @Override
    public String toString() {
        return "[" + packageID + " -> " + destination + "]";
    }
}
