package graph;

import graph.application.*;
import graph.domain.*;
import graph.infrastructure.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("=== Smart City Scheduling ===\n");

            // Генерация тестовых данных
            DataGenerator generator = new DataGenerator();
            generator.generateAllDatasets();

            // Загрузка основного графа
            GraphLoader loader = new GraphLoader();
            Graph graph = loader.loadFromJson("data/tasks.json");

            System.out.println("Загружен граф: " + graph.getNodeCount() + " узлов, " +
                    graph.getAllEdges().size() + " рёбер\n");

            // 1. Поиск SCC
            System.out.println("1. ПОИСК КОМПОНЕНТ СИЛЬНОЙ СВЯЗНОСТИ:");
            SCCFinder sccFinder = new SCCFinder();
            SCCResult sccResult = sccFinder.findSCC(graph);

            System.out.println("   Найдено компонент: " + sccResult.components.size());
            for (int i = 0; i < sccResult.components.size(); i++) {
                System.out.println("   Компонента " + i + ": " + sccResult.components.get(i) +
                        " (размер: " + sccResult.components.get(i).size() + ")");
            }

            // 2. Топологическая сортировка
            System.out.println("\n2. ТОПОЛОГИЧЕСКАЯ СОРТИРОВКА:");
            TopologicalSorter topoSorter = new TopologicalSorter();
            List<Integer> topoOrder = topoSorter.topologicalSort(sccResult.condensationGraph);
            System.out.println("   Порядок компонент: " + topoOrder);

            // 3. Поиск путей
            System.out.println("\n3. ПОИСК ПУТЕЙ В DAG:");
            PathFinder pathFinder = new PathFinder();

            // Кратчайшие пути
            PathResult shortest = pathFinder.findShortestPaths(
                    sccResult.condensationGraph, 0, topoOrder);
            System.out.println("   Кратчайшие пути из компоненты 0:");
            for (int i = 0; i < shortest.distances.length; i++) {
                String dist = shortest.distances[i] == Integer.MAX_VALUE ?
                        "∞" : String.valueOf(shortest.distances[i]);
         r       System.out.println("     до " + i + ": " + dist);
            }

            // Критический путь
            PathResult critical = pathFinder.findCriticalPath(
                    sccResult.condensationGraph, topoOrder);
            System.out.println("   Критический путь: " + critical.criticalPath);
            System.out.println("   Длина критического пути: " + critical.criticalPathLength);

            System.out.println("\n=== ВЫПОЛНЕНИЕ ЗАВЕРШЕНО ===");

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}