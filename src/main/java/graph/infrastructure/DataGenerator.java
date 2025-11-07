package graph.infrastructure;

import java.io.*;
import java.util.Random;

public class DataGenerator {
    private Random random = new Random(42);

    public void generateAllDatasets() throws IOException {
        new File("data").mkdirs();

        generateSmallGraphs();
        generateMediumGraphs();
        generateLargeGraphs();

        System.out.println("Сгенерировано 9 тестовых datasets в папке data/");
    }

    private void generateSmallGraphs() throws IOException {
        generateDataset(8, 10, false, "data/small1_dag.json");
        generateDataset(10, 15, true, "data/small2_cyclic.json");
        generateDataset(9, 12, true, "data/small3_mixed.json");
    }

    private void generateMediumGraphs() throws IOException {
        generateDataset(15, 25, false, "data/medium1_dag.json");
        generateDataset(18, 30, true, "data/medium2_cyclic.json");
        generateDataset(20, 28, true, "data/medium3_mixed.json");
    }

    private void generateLargeGraphs() throws IOException {
        generateDataset(30, 50, false, "data/large1_dag.json");
        generateDataset(35, 65, true, "data/large2_cyclic.json");
        generateDataset(40, 80, true, "data/large3_mixed.json");
    }

    private void generateDataset(int nodes, int edges, boolean allowCycles, String filename) throws IOException {
        StringBuilder json = new StringBuilder();

        json.append("{\n");
        json.append("  \"directed\": true,\n");
        json.append("  \"n\": ").append(nodes).append(",\n");
        json.append("  \"edges\": [\n");

        int edgesGenerated = 0;
        while (edgesGenerated < edges) {
            int u = random.nextInt(nodes);
            int v = random.nextInt(nodes);

            if (!allowCycles && u >= v) continue;
            if (u == v) continue;

            int w = random.nextInt(10) + 1;

            json.append("    {\"u\": ").append(u).append(", \"v\": ").append(v).append(", \"w\": ").append(w).append("}");
            if (edgesGenerated < edges - 1) json.append(",");
            json.append("\n");

            edgesGenerated++;
        }

        json.append("  ],\n");
        json.append("  \"source\": 0,\n");
        json.append("  \"weight_model\": \"edge\"\n");
        json.append("}");

        try (FileWriter writer = new FileWriter(filename)) {
            writer.write(json.toString());
        }
    }
}