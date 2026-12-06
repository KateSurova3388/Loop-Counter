package ru.sut.loopcounter;

import ru.sut.loopcounter.model.DirectedGraph;

/**
 * Небольшие графы с заранее известным числом петель для тестов.
 */
public final class TestGraphs {

    /**
     * Закрытый конструктор: класс содержит только статические методы.
     */
    private TestGraphs() {
    }

    /**
     * Строит граф по списку рёбер с одинаковой передачей.
     *
     * @param vertexCount количество вершин
     * @param gain        передача каждого ребра
     * @param edges       пары {from, to}
     * @return граф
     */
    public static DirectedGraph of(int vertexCount, double gain, int[]... edges) {
        DirectedGraph graph = new DirectedGraph(vertexCount);
        for (int[] edge : edges) {
            graph.addEdge(edge[0], edge[1], gain);
        }
        return graph;
    }

    /**
     * Строит полный орграф: все рёбра между разными вершинами и, при желании, собственные петли.
     *
     * @param vertexCount   количество вершин
     * @param withSelfLoops добавлять ли собственные петли
     * @return полный орграф
     */
    public static DirectedGraph complete(int vertexCount, boolean withSelfLoops) {
        DirectedGraph graph = new DirectedGraph(vertexCount);
        for (int from = 0; from < vertexCount; from++) {
            for (int to = 0; to < vertexCount; to++) {
                if (from != to || withSelfLoops) {
                    graph.addEdge(from, to, 0.5);
                }
            }
        }
        return graph;
    }

    /**
     * Строит два непересекающихся контура 0 → 1 → 0 и 2 → 3 → 2.
     *
     * @return граф с двумя некасающимися петлями
     */
    public static DirectedGraph twoDisjointLoops() {
        DirectedGraph graph = new DirectedGraph(4);
        graph.addEdge(0, 1, 0.5);
        graph.addEdge(1, 0, 0.4);
        graph.addEdge(2, 3, 0.3);
        graph.addEdge(3, 2, 0.2);
        graph.addEdge(1, 2, 0.9);
        return graph;
    }
}
