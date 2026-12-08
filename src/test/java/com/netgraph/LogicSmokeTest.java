package com.netgraph;
import com.netgraph.logic.*;
import java.util.*;
public class LogicSmokeTest {
  static void check(boolean c, String m){ if(!c) throw new AssertionError(m); System.out.println("ok  "+m); }
  public static void main(String[] a){
    // lineales
    for (LinearStructure.Kind k : LinearStructure.Kind.values()) {
      LinearStructure s = new LinearStructure(k);
      for (LinearStructure.Op op : s.operations()) { String m = s.execute(op, op.needsValue ? "x"+op.name : null); }
      System.out.println(k+" -> "+s.items());
    }
    LinearStructure st = new LinearStructure(LinearStructure.Kind.PILA_ARREGLO);
    LinearStructure.Op push = st.operations().get(0);
    String last=""; for(int i=0;i<9;i++) last=st.execute(push,""+i);
    check(last.startsWith("Desbordamiento"), "ArrayStack overflow: "+last);
    check(st.items().size()==8 && st.items().get(0).equals("7"), "top first");
    LinearStructure q = new LinearStructure(LinearStructure.Kind.COLA_ARREGLO);
    for(int i=0;i<9;i++) last=q.execute(q.operations().get(0),""+i);
    check(last.startsWith("Desbordamiento"), "ArrayQueue overflow");
    // arboles
    for (TreeLab.Kind k : TreeLab.Kind.values()) {
      TreeLab t = new TreeLab(k);
      for (int v : new int[]{50,30,70,20,40,60,80,10,5,1}) t.insert(v);
      check(t.size()==10, k+" size");
      check(t.traversal("inorden").equals(List.of(1,5,10,20,30,40,50,60,70,80)), k+" inorden "+t.traversal("inorden"));
      System.out.println("   pre="+t.traversal("preorden")+" niv="+t.traversal("por niveles")+" h="+t.height());
      check(!t.insert(50), k+" dup"); check(t.search(40), k+" search"); check(t.remove(40)&&!t.search(40), k+" remove"); check(!t.remove(999), k+" rm miss");
      TreeLab.Node n = t.snapshot(); check(n!=null, k+" snapshot");
      t.clear(); check(t.size()==0 && t.snapshot()==null && t.height()==-1, k+" clear");
    }
    TreeLab avl = new TreeLab(TreeLab.Kind.AVL); for(int i=1;i<=63;i++) avl.insert(i);
    check(avl.height()==5, "AVL height balanced "+avl.height());
    TreeLab bst = new TreeLab(TreeLab.Kind.BST); for(int i=1;i<=20;i++) bst.insert(i);
    check(bst.height()==19, "BST degenerate");
    TreeLab rb = new TreeLab(TreeLab.Kind.RB); for(int i=1;i<=15;i++) rb.insert(i);
    check(rb.snapshot().red==false, "RB root black"); 
    boolean anyRed=false; Deque<TreeLab.Node> dq=new ArrayDeque<>(); dq.add(rb.snapshot()); while(!dq.isEmpty()){var x=dq.poll(); anyRed|=x.red; if(x.left!=null)dq.add(x.left); if(x.right!=null)dq.add(x.right);} check(anyRed,"RB has red nodes");
    // grafos
    GraphLab g = new GraphLab(false);
    for (String v : "ABCDEFG".split("")) g.addVertex(v);
    String[][] es={{"A","B","4"},{"A","C","2"},{"B","C","1"},{"B","D","5"},{"C","D","8"},{"C","E","10"},{"D","E","2"},{"D","F","6"},{"E","F","3"}};
    for(String[] e: es) g.addEdge(e[0],e[1],Integer.parseInt(e[2]));
    GraphLab.Result r = g.run(GraphLab.Algorithm.BFS,"A",null); System.out.println(r.summary+" tree="+r.edges.size()); check(r.order.size()==6,"BFS reach 6");
    r = g.run(GraphLab.Algorithm.DFS,"A",null); System.out.println(r.summary); check(r.order.size()==6 && r.edges.size()==5,"DFS");
    r = g.run(GraphLab.Algorithm.DIJKSTRA,"A","F"); System.out.println(r.summary); check(r.labels.get("F").equals("13") && r.labels.get("G").equals("inf"),"Dijkstra F=13, G inf");
    r = g.run(GraphLab.Algorithm.DIJKSTRA,"A",null); System.out.println(r.summary+" edges="+r.edges.size()); check(r.edges.size()==5,"sp tree 5");
    r = g.run(GraphLab.Algorithm.MST,null,null); System.out.println(r.summary); check(r.summary.contains("peso total 13"),"MST 13");
    check(g.run(GraphLab.Algorithm.TOPO,null,null).summary.contains("DIRIGIDO"),"topo needs directed");
    g.setDirected(true); check(g.numEdges()==9 && g.numVertices()==7,"rebuild directed");
    GraphLab d = new GraphLab(true); for(String v:"ABCD".split("")) d.addVertex(v); d.addEdge("A","B",1); d.addEdge("B","C",1); d.addEdge("A","D",1); d.addEdge("D","C",1);
    r = d.run(GraphLab.Algorithm.TOPO,null,null); System.out.println(r.summary); check(r.order.size()==4,"topo 4");
    d.addEdge("C","A",1); r = d.run(GraphLab.Algorithm.TOPO,null,null); System.out.println(r.summary); check(r.summary.contains("ciclo"),"cycle detected");
    r = d.run(GraphLab.Algorithm.DIJKSTRA,"A","C"); System.out.println(r.summary);
    d.removeVertex("D"); check(d.numVertices()==3 && d.numEdges()==3,"removeVertex "+d.numEdges());
    // sort
    int[] in = SortLab.generate(30, SortLab.Pattern.ALEATORIO, 1);
    for (SortLab.Algorithm al : SortLab.Algorithm.values()) { SortLab.Result res = SortLab.trace(al,in); int[] s=in.clone(); Arrays.sort(s); check(Arrays.equals(s,res.sorted)&&res.frames.size()>1, al+" sorted, frames="+res.frames.size()+" cmp="+res.comparisons); }
    double[] ms = SortLab.benchmark(2000); System.out.println(Arrays.toString(ms));
    // search
    int[] sorted = new int[50]; for(int i=0;i<50;i++) sorted[i]=2*i+1;
    check(SearchLab.binary(sorted,31).index==15 && SearchLab.binary(sorted,31).libraryAgrees,"binary found");
    check(SearchLab.binary(sorted,32).index==-1 && SearchLab.binary(sorted,32).libraryAgrees,"binary miss");
    check(SearchLab.linear(sorted,7).index==3,"linear");
    RecursionLab.factorial(5).forEach(System.out::println); RecursionLab.fibonacci(30).forEach(System.out::println); RecursionLab.arraySum(new int[]{1,2,3,4,5}).forEach(System.out::println);
  }
}
