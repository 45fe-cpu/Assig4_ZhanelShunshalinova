package graph.infrastructure;

import graph.domain.Graph;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class GraphLoader {

    public Graph loadFromJson(String filePath) throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(filePath)));

        int n = extractIntValue(content, "n");
        boolean directed = content.contains("\"directed\": true");

        Graph graph = new Graph(n, directed);

        String edgesSection = extractSection(content, "edges");
        if (edgesSection != null) {
            String[] edges = edgesSection.split("\\},\\s*\\{");
            for (String edgeStr : edges) {
                int u = extractIntFromString(edgeStr, "u");
                int v = extractIntFromString(edgeStr, "v");
                int w = extractIntFromString(edgeStr, "w");
                graph.addEdge(u, v, w);
            }
        }

        return graph;
    }

    private int extractIntValue(String json, String key) {
        String pattern = "\"" + key + "\":\\s*(\\d+)";
        java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = r.matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    private String extractSection(String json, String key) {
        String pattern = "\"" + key + "\":\\s*\\[([^\\]]+)\\]";
        java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = r.matcher(json);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }

    private int extractIntFromString(String str, String key) {
        String pattern = "\"" + key + "\":\\s*(\\d+)";
        java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = r.matcher(str);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }
}