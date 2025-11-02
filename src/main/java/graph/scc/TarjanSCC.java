package graph.scc;

import metrics.Metrics;
import model.Edge;
import model.Graph;

import java.util.*;

public class TarjanSCC {
    private final Graph g;
    private final Metrics metrics;

    private int time = 0;
    private int compCount = 0;
    private final int[] disc, low, compId;
    private final boolean[] inStack;
    private final Deque<Integer> stack = new ArrayDeque<>();
    private final List<List<Integer>> components = new ArrayList<>();

    public TarjanSCC(Graph g, Metrics metrics) {
        this.g = g;
        this.metrics = metrics;
        this.disc = new int[g.n];
        this.low = new int[g.n];
        this.compId = new int[g.n];
        this.inStack = new boolean[g.n];
        Arrays.fill(disc, -1);
        Arrays.fill(low, -1);
        Arrays.fill(compId, -1);
    }

    public List<List<Integer>> run() {
        metrics.start();
        for (int v = 0; v < g.n; v++) {
            if (disc[v] == -1) dfs(v);
        }
        metrics.stop();
        return components;
    }

    private void dfs(int u) {
        metrics.dfsVisits++;
        disc[u] = low[u] = time++;
        stack.push(u);
        inStack[u] = true;
        for (Edge e : g.adj.get(u)) {
            metrics.dfsEdgeChecks++;
            int v = e.v;
            if (disc[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (inStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }
        if (low[u] == disc[u]) {
            List<Integer> comp = new ArrayList<>();
            while (true) {
                int v = stack.pop();
                inStack[v] = false;
                compId[v] = compCount;
                comp.add(v);
                if (v == u) break;
            }
            components.add(comp);
            compCount++;
        }
    }

    public int[] getCompId() { return compId; }
    public int getCompCount() { return compCount; }

    public static class Condensation {
        public final int nComp;
        public final List<int[]> edges; // (fromComp, toComp, w=minCrossWeight)
        public Condensation(int n, List<int[]> edges) {
            this.nComp = n; this.edges = edges;
        }
    }

    public Condensation buildCondensationMinEdge() {
        Map<Long,Integer> best = new HashMap<>(); // key (a<<32|b) -> min w
        for (Edge e : g.edges) {
            int a = compId[e.u], b = compId[e.v];
            if (a != b) {
                long key = (((long)a)<<32) | (b & 0xffffffffL);
                best.put(key, Math.min(best.getOrDefault(key, Integer.MAX_VALUE), e.w));
            }
        }
        List<int[]> list = new ArrayList<>();
        for (Map.Entry<Long,Integer> en : best.entrySet()) {
            int a = (int)(en.getKey()>>32);
            int b = (int)(en.getKey().longValue());
            list.add(new int[]{a,b,en.getValue()});
        }
        return new Condensation(getCompCount(), list);
    }
}
