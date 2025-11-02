package model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import graph.dagsp.DAGSP;
import graph.scc.TarjanSCC;
import graph.topo.TopologicalSort;
import metrics.Metrics;
import utils.JsonIO;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) throws Exception {
        File dataDir = new File("data");
        File outDir = new File("out");
        outDir.mkdirs();
        File[] files = dataDir.listFiles((dir,name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            System.out.println("No datasets in ./data");
            return;
        }
        ObjectMapper M = new ObjectMapper();

        for (File f : files) {
            System.out.println("Processing " + f.getName());
            Graph g = JsonIO.readGraph(f);

            // 1) SCC
            Metrics mScc = new Metrics();
            TarjanSCC tarjan = new TarjanSCC(g, mScc);
            var comps = tarjan.run();
            int[] compId = tarjan.getCompId();
            int nComp = tarjan.getCompCount();
            List<Integer> sizes = comps.stream().map(List::size).collect(Collectors.toList());

            // 1b) Condensation DAG (min weight among cross-edges)
            var cond = tarjan.buildCondensationMinEdge();
            var condEdges = cond.edges;

            // 2) Topological order of condensation DAG
            Metrics mTopo = new Metrics();
            List<Integer> topoComp = TopologicalSort.kahn(cond.nComp, condEdges, mTopo);

            // Derived order of original vertices (components in topo order; vertices sorted asc inside)
            List<Integer> topoVertices = new ArrayList<>();
            for (int c : topoComp) {
                List<Integer> nodes = new ArrayList<>();
                for (int v = 0; v < g.n; v++) if (compId[v] == c) nodes.add(v);
                Collections.sort(nodes);
                topoVertices.addAll(nodes);
            }

            // 3) DAG shortest & longest
            boolean originalIsDAG = (nComp == g.n);
            List<int[]> dagEdges;
            int dagN;
            int source;
            if (originalIsDAG) {
                dagN = g.n;
                dagEdges = g.edges.stream().map(e -> new int[]{e.u, e.v, e.w}).collect(Collectors.toList());
                source = g.source != null ? g.source : 0;
            } else {
                dagN = cond.nComp;
                dagEdges = condEdges;
                source = (g.source != null) ? compId[g.source] : 0;
            }

            List<Integer> topoForDag;
            if (originalIsDAG) {
                Metrics tmp = new Metrics();
                topoForDag = TopologicalSort.kahn(dagN, dagEdges, tmp);
            } else {
                topoForDag = topoComp;
            }

            Metrics mShort = new Metrics();
            var shortest = DAGSP.shortestSingleSource(dagN, dagEdges, topoForDag, source, mShort);

            Metrics mLong = new Metrics();
            var longest = DAGSP.longestPath(dagN, dagEdges, topoForDag, source, mLong);

            // build output JSON
            ObjectNode root = M.createObjectNode();

            ObjectNode sccJson = JsonIO.sccResult(comps, sizes);
            sccJson.put("timeNs", mScc.elapsedNs);
            sccJson.put("dfsVisits", mScc.dfsVisits);
            sccJson.put("dfsEdgeChecks", mScc.dfsEdgeChecks);
            root.set("scc", sccJson);

            ObjectNode condJson = JsonIO.condensationResult(cond.nComp, cond.edges);
            root.set("condensation", condJson);

            ObjectNode topoJson = JsonIO.topoResult(topoComp, topoVertices);
            topoJson.put("timeNs", mTopo.elapsedNs);
            topoJson.put("kahnPushes", mTopo.kahnPushes);
            topoJson.put("kahnPops", mTopo.kahnPops);
            root.set("topo", topoJson);

            int criticalLen = longest.dist.getOrDefault(longest.target, 0);
            ObjectNode dagspJson = JsonIO.dagspResult(
                    shortest.dist, shortest.path,
                    criticalLen, longest.path);
            dagspJson.put("timeShortestNs", mShort.elapsedNs);
            dagspJson.put("relaxationsShortest", mShort.relaxations);
            dagspJson.put("timeLongestNs", mLong.elapsedNs);
            dagspJson.put("relaxationsLongest", mLong.relaxations);
            dagspJson.put("dagNodes", dagN);
            dagspJson.put("originalIsDAG", originalIsDAG);
            root.set("dagsp", dagspJson);

            String base = f.getName().replaceFirst("\\.json$","");
            File outF = new File(outDir, base + "_results.json");
            JsonIO.writeJson(outF, root);
            System.out.println(" -> wrote " + outF.getPath());
        }
    }
}
