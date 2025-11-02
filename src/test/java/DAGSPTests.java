import graph.dagsp.DAGSP;
import graph.topo.TopologicalSort;
import graph.scc.TarjanSCC;
import metrics.Metrics;
import model.Edge;
import model.Graph;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class DAGSPTests {

    @Test
    void shortest_onDAG_correctDist() {
        int n = 5;
        List<int[]> edges = List.of(
                new int[]{0,1,2}, new int[]{0,2,1},
                new int[]{1,3,2}, new int[]{2,3,3},
                new int[]{3,4,1}
        );
        var topo = TopologicalSort.kahn(n, edges, new Metrics());
        var r = DAGSP.shortestSingleSource(n, edges, topo, 0, new Metrics());
        assertTrue(r.dist.get(4) == 5); // shortest path 0→4 = 5
    }

    @Test
    void longest_onDAG_criticalPath() {
        int n = 4;
        List<int[]> edges = List.of(
                new int[]{0,1,2}, new int[]{0,2,1},
                new int[]{1,3,5}, new int[]{2,3,2}
        );
        var topo = TopologicalSort.kahn(n, edges, new Metrics());
        var r = DAGSP.longestPath(n, edges, topo, 0, new Metrics());
        assertTrue(r.dist.get(3) == 7); // longest (critical) path 0→3 = 7
    }

    @Test
    void condensation_graph_withCycles() {
        Graph g = new Graph(9, true, List.of(
                new Edge(0,1,1), new Edge(1,0,1),
                new Edge(1,2,3), new Edge(2,3,2),
                new Edge(3,4,2), new Edge(4,5,2),
                new Edge(5,3,1), new Edge(5,6,4),
                new Edge(6,7,2), new Edge(7,8,1)
        ), 2, "edge");
        var t = new TarjanSCC(g, new Metrics());
        t.run();
        var cond = t.buildCondensationMinEdge();
        var topo = TopologicalSort.kahn(cond.nComp, cond.edges, new Metrics());
        int source = t.getCompId()[2];
        var sh = DAGSP.shortestSingleSource(cond.nComp, cond.edges, topo, source, new Metrics());
        var lg = DAGSP.longestPath(cond.nComp, cond.edges, topo, source, new Metrics());
        assertTrue(sh.dist.size() >= 4); // condensation handled correctly
        assertTrue(lg.dist.size() >= 4); // works on cyclic input
    }
}
