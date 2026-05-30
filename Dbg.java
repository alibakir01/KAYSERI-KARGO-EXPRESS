public class Dbg {
  public static void main(String[] a){
    CityGraph g = new CityGraph();
    g.addEdge("Meydan","Alpaslan",4);
    g.addEdge("Meydan","Talas",8);
    g.addEdge("Meydan","Erkilet",10);
    g.addEdge("Meydan","Belsin",12);
    g.addEdge("Alpaslan","Talas",5);
    g.addEdge("Alpaslan","Erkilet",9);
    g.addEdge("Alpaslan","Ildem",12);
    g.addEdge("Talas","Mimsin",11);
    g.addEdge("Belsin","Anbar",3);
    g.addEdge("Belsin","Erkilet",14);
    g.addEdge("Ildem","Mimsin",6);
    g.calculateMST();
  }
}
