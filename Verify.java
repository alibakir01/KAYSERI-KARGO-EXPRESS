import java.util.*;
public class Verify {
  public static void main(String[] a) throws Exception {
    // capture Main's stdout
    java.io.ByteArrayOutputStream bo=new java.io.ByteArrayOutputStream();
    java.io.PrintStream old=System.out;
    System.setOut(new java.io.PrintStream(bo));
    Main.main(new String[]{"mapData.txt","packageData.txt"});
    System.setOut(old);
    String out=bo.toString();
    // count MST edges and recompute sum from printed lines
    int mstEdges=0,sum=0,total=-1;
    boolean inMst=false;
    for(String line:out.split("\n")){
      if(line.contains("MINIMUM SPANNING")) inMst=true;
      if(inMst && line.contains("-->")){
        mstEdges++;
        java.util.regex.Matcher m=java.util.regex.Pattern.compile("-- (\\d+) -->").matcher(line);
        if(m.find()) sum+=Integer.parseInt(m.group(1));
      }
      if(inMst && line.contains("network length")){
        total=Integer.parseInt(line.replaceAll("\\D+",""));
        inMst=false;
      }
    }
    // expected nodes
    Set<String> nodes=new HashSet<>(Arrays.asList("Meydan","Alpaslan","Talas","Erkilet","Belsin","Anbar","Ildem","Mimsin"));
    boolean spanning=(mstEdges==nodes.size()-1);
    boolean sumMatches=(sum==total);
    boolean mstOptimal=(total==50);
    boolean dij1=out.contains("Meydan -> Mimsin")&&out.contains("Total : 19 km");
    boolean dij2=out.contains("Meydan -> Anbar")&&out.contains("Total : 15 km");
    System.out.println("RESULT nodes="+nodes.size()+" mstEdges="+mstEdges+" printedSum="+sum+" reportedTotal="+total
      +" spanning="+spanning+" sumMatches="+sumMatches+" mstOptimal="+mstOptimal+" dijkstraMimsin19="+dij1+" dijkstraAnbar15="+dij2
      +" ALL_PASS="+(spanning&&sumMatches&&mstOptimal&&dij1&&dij2));
  }
}
