import graph.topo.TopologicalSort;
import metrics.Metrics;
import org.junit.jupiter.api.Test;

import java.util.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TopoTests {

    private boolean validOrder(int n, List<int[]> edges, List<Integer> order) {
        int[] pos = new int[n];
        for (int i=0;i<order.size();i++) pos[order.get(i)] = i;
        for (int[] e:edges) if (pos[e[0]] >= pos[e[1]]) return false;
        return true;
    }

    @Test
    void simpleDAG_validOrder() {
        int n = 5;
        List<int[]> edges = List.of(
                new int[]{0,1,1}, new int[]{0,2,1},
                new int[]{1,3,1}, new int[]{2,3,1},
                new int[]{3,4,1}
        );
        var order = TopologicalSort.kahn(n, edges, new Metrics());
        assertTrue(validOrder(n, edges, order)); // topo order must respect edges
    }

    @Test
    void multipleSources_valid() {
        int n = 4;
        List<int[]> edges = List.of(
                new int[]{0,2,1}, new int[]{1,2,1}, new int[]{2,3,1}
        );
        var order = TopologicalSort.kahn(n, edges, new Metrics());
        assertTrue(validOrder(n, edges, order)); // multiple sources handled
    }

    @Test
    void singleNode_trivialOrder() {
        var order = TopologicalSort.kahn(1, List.of(), new Metrics());
        assertTrue(order.equals(List.of(0))); // single node topo order
    }
}
