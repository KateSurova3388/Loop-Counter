package ru.sut.loopcounter.generator;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import ru.sut.loopcounter.algorithm.CycleFinder;
import ru.sut.loopcounter.model.DirectedGraph;
import ru.sut.loopcounter.model.GraphParameters;

/**
 * Тесты генератора графов.
 */
public class GraphGeneratorTest {

    /** Проверяемый объект. */
    private final GraphGenerator generator = new GraphGenerator();

    /** Независимый подсчёт петель. */
    private final CycleFinder finder = new CycleFinder();

    /**
     * Сгенерированный граф содержит ровно заданное число петель.
     */
    @Test
    public void generatedGraphHasRequestedLoopCount() {
        int[][] cases = {{1, 0}, {1, 1}, {2, 3}, {5, 12}, {8, 6}, {12, 40}, {20, 100}, {30, 200}};
        for (int[] pair : cases) {
            DirectedGraph graph = generator.generate(new GraphParameters(pair[0], pair[1], 11));
            assertEquals("n=" + pair[0], pair[1], finder.findLoops(graph).size());
            assertEquals(pair[0], graph.getVertexCount());
        }
    }

    /**
     * Одинаковое начальное значение даёт одинаковый граф.
     */
    @Test
    public void sameSeedGivesSameGraph() {
        GraphParameters parameters = new GraphParameters(10, 15, 123);
        assertEquals(generator.generate(parameters).edges(), generator.generate(parameters).edges());
    }

    /**
     * Без петель генератор строит связное ориентированное дерево из n − 1 рёбер.
     */
    @Test
    public void zeroLoopsGivesTree() {
        DirectedGraph graph = generator.generate(new GraphParameters(9, 0, 5));
        assertEquals(8, graph.getEdgeCount());
    }

    /**
     * Невыполнимое требование приводит к понятному исключению.
     */
    @Test(expected = GraphGenerationException.class)
    public void impossibleRequestThrows() {
        generator.generate(new GraphParameters(2, 4, 1));
    }
}
