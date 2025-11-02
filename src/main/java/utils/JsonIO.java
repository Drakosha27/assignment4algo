package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import model.Edge;
import model.Graph;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class JsonIO {
    private static final ObjectMapper M = new ObjectMapper();

    public static Graph readGraph(File f) throws IOException {
        JsonNode root = M.readTree(f);
        boolean directed = root.path("directed").asBoolean(true);
        int n = root.path("n").asInt();
        ArrayNode edgesNode = (ArrayNode) root.path("edges");
        List<Edge> edges = new ArrayList<>();
        for (JsonNode e : edgesNode) {
            int u = e.path("u").asInt();
            int v = e.path("v").asInt();
            int w = e.has("w") ? e.path("w").asInt() : 1;
            edges.add(new Edge(u, v, w));
        }
        Integer source = root.has("source") ? root.path("source").asInt() : null;
        String model = root.has("weight_model") ? root.path("weight_model").asText() : "edge";
        return new Graph(n, directed, edges, source, model);
    }

    public static void writeJson(File f, ObjectNode obj) throws IOException {
        f.getParentFile().mkdirs();
        M.writerWithDefaultPrettyPrinter().writeValue(f, obj);
    }

    public static ObjectNode sccResult(List<List<Integer>> comps, List<Integer> sizes) {
        ObjectNode obj = M.createObjectNode();
        ArrayNode compsArr = M.createArrayNode();
        for (List<Integer> c : comps) {
            ArrayNode a = M.createArrayNode();
            for (int v : c) a.add(v);
            compsArr.add(a);
        }
        ArrayNode sizesArr = M.createArrayNode();
        for (int s : sizes) sizesArr.add(s);
        obj.set("components", compsArr);
        obj.set("sizes", sizesArr);
        return obj;
    }

    public static ObjectNode condensationResult(int nComp, List<int[]> edges) {
        ObjectNode obj = M.createObjectNode();
        obj.put("nComponents", nComp);
        ArrayNode arr = M.createArrayNode();
        for (int[] e : edges) {
            ObjectNode en = M.createObjectNode();
            en.put("from", e[0]);
            en.put("to", e[1]);
            en.put("w", e[2]);
            arr.add(en);
        }
        obj.set("edges", arr);
        return obj;
    }

    public static ObjectNode topoResult(List<Integer> orderComp, List<Integer> orderVertices) {
        ObjectNode obj = M.createObjectNode();
        ArrayNode oc = M.createArrayNode();
        for (int x : orderComp) oc.add(x);
        ArrayNode ov = M.createArrayNode();
        for (int x : orderVertices) ov.add(x);
        obj.set("orderComponents", oc);
        obj.set("orderVertices", ov);
        return obj;
    }

    public static ObjectNode dagspResult(
            Map<Integer, Integer> dist, List<Integer> samplePath,
            int criticalLen, List<Integer> criticalPath) {
        ObjectNode obj = M.createObjectNode();
        ObjectNode d = M.createObjectNode();
        for (Map.Entry<Integer,Integer> e : dist.entrySet())
            d.put(String.valueOf(e.getKey()), e.getValue());
        ArrayNode sp = M.createArrayNode();
        for (int v : samplePath) sp.add(v);
        ArrayNode cp = M.createArrayNode();
        for (int v : criticalPath) cp.add(v);
        obj.set("shortestDistances", d);
        obj.set("oneShortestPath", sp);
        obj.put("criticalLength", criticalLen);
        obj.set("criticalPath", cp);
        return obj;
    }
}
