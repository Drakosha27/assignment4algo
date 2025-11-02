import graph.scc.TarjanSCC;
import metrics.Metrics;
import model.Edge;
import model.Graph;
import org.junit.jupiter.api.Test;

import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class SCCTests {

    @Test
    void singleNode_oneSCC() {
        Graph g = new Graph(1, true, List.of(), 0, "edge");
        TarjanSCC t = new TarjanSCC(g, new Metrics());
        var comps = t.run();
        assertTrue(t.getCompCount() == 1);
        assertTrue(comps.get(0).size() == 1);
    }

    @Test
    void simpleCycle_oneSCC() {
        Graph g = new Graph(3, true, List.of(
                new Edge(0,1,1), new Edge(1,2,1), new Edge(2,0,1)
        ), 0, "edge");
        TarjanSCC t = new TarjanSCC(g, new Metrics());
        var comps = t.run();
        assertTrue(t.getCompCount() == 1);
        assertTrue(comps.get(0).containsAll(List.of(0,1,2)));
    }

    @Test
    void condensation_minEdgeWeight() {
        Graph g = new Graph(4, true, List.of(
                new Edge(0,1,1), new Edge(1,0,1),
                new Edge(2,3,1), new Edge(3,2,1),
                new Edge(0,2,7), new Edge(1,3,2)
        ), 0, "edge");
        TarjanSCC t = new TarjanSCC(g, new Metrics());
        t.run();
        var cond = t.buildCondensationMinEdge();
        assertTrue(cond.nComp == 2);
        assertTrue(cond.edges.size() == 1);
        assertTrue(cond.edges.get(0)[2] == 2);
    }
}
