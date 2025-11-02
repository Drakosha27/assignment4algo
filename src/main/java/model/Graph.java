package model;

import java.util.*;

public class Graph {
    public final int n;
    public final boolean directed;
    public final java.util.List<Edge> edges;
    public final java.util.List<java.util.List<Edge>> adj;
    public final Integer source;
    public final String weightModel;

    public Graph(int n, boolean directed, java.util.List<Edge> edges, Integer source, String weightModel) {
        this.n = n;
        this.directed = directed;
        this.edges = edges;
        this.source = source;
        this.weightModel = weightModel;
        this.adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (Edge e : edges) {
            adj.get(e.u).add(e);
        }
    }
}
