package graph.dagsp;

import metrics.Metrics;

import java.util.*;

public class DAGSP {
    public static class Result {
        public final Map<Integer,Integer> dist;
        public final int target;
        public final List<Integer> path;
        public Result(Map<Integer,Integer> dist, int target, List<Integer> path) {
            this.dist = dist; this.target = target; this.path = path;
        }
    }

    // edges: (u,v,w)
    public static Result shortestSingleSource(int n, List<int[]> edges, List<Integer> topo, int source, Metrics m) {
        m.start();
        List<List<int[]>> adj = new ArrayList<>();
        for (int i=0;i<n;i++) adj.add(new ArrayList<>());
        for (int[] e : edges) adj.get(e[0]).add(new int[]{e[1], e[2]});

        int INF = 1_000_000_000;
        int[] dist = new int[n];
        int[] prev = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[source] = 0;

        for (int u : topo) {
            if (dist[u] == INF) continue;
            for (int[] vw: adj.get(u)) {
                int v = vw[0], w = vw[1];
                if (dist[v] > dist[u] + w) {
                    dist[v] = dist[u] + w;
                    prev[v] = u;
                    m.relaxations++;
                }
            }
        }
        int bestV = source;
        for (int i=0;i<n;i++) if (dist[i] < INF && dist[i] >= dist[bestV]) bestV = i;
        List<Integer> path = reconstruct(prev, source, bestV);
        m.stop();
        Map<Integer,Integer> map = new LinkedHashMap<>();
        for (int i=0;i<n;i++) if (dist[i] < INF) map.put(i, dist[i]);
        return new Result(map, bestV, path);
    }

    public static Result longestPath(int n, List<int[]> edges, List<Integer> topo, int source, Metrics m) {
        m.start();
        List<List<int[]>> adj = new ArrayList<>();
        for (int i=0;i<n;i++) adj.add(new ArrayList<>());
        for (int[] e : edges) adj.get(e[0]).add(new int[]{e[1], e[2]});

        int NEG_INF = -1_000_000_000;
        int[] dp = new int[n];
        int[] prev = new int[n];
        Arrays.fill(dp, NEG_INF);
        Arrays.fill(prev, -1);
        dp[source] = 0;

        for (int u : topo) {
            if (dp[u] == NEG_INF) continue;
            for (int[] vw : adj.get(u)) {
                int v = vw[0], w = vw[1];
                if (dp[v] < dp[u] + w) {
                    dp[v] = dp[u] + w;
                    prev[v] = u;
                    m.relaxations++;
                }
            }
        }
        int bestV = source;
        for (int i=0;i<n;i++) if (dp[i] > dp[bestV]) bestV = i;
        List<Integer> path = reconstruct(prev, source, bestV);
        m.stop();
        Map<Integer,Integer> map = new LinkedHashMap<>();
        for (int i=0;i<n;i++) if (dp[i] > NEG_INF) map.put(i, dp[i]);
        return new Result(map, bestV, path);
    }

    private static List<Integer> reconstruct(int[] prev, int s, int t) {
        List<Integer> path = new ArrayList<>();
        if (s == -1 || t == -1) return path;
        int cur = t;
        while (cur != -1) {
            path.add(cur);
            if (cur == s) break;
            cur = prev[cur];
        }
        Collections.reverse(path);
        if (path.isEmpty() || path.get(0) != s) return new ArrayList<>(); // unreachable
        return path;
    }
}
