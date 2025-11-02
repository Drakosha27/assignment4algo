package graph.topo;

import metrics.Metrics;

import java.util.*;

public class TopologicalSort {
    public static java.util.List<Integer> kahn(int n, java.util.List<int[]> edges, Metrics m) {
        m.start();
        List<List<Integer>> adj = new ArrayList<>();
        int[] indeg = new int[n];
        for (int i=0;i<n;i++) adj.add(new ArrayList<>());
        for (int[] e : edges) {
            adj.get(e[0]).add(e[1]);
            indeg[e[1]]++;
        }
        Deque<Integer> q = new ArrayDeque<>();
        for (int i=0;i<n;i++) if (indeg[i]==0) { q.add(i); m.kahnPushes++; }
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.remove();
            m.kahnPops++;
            order.add(u);
            for (int v : adj.get(u)) {
                if (--indeg[v]==0) { q.add(v); m.kahnPushes++; }
            }
        }
        m.stop();
        return order;
    }
}
