package ru.sut.loopcounter.algorithm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

import ru.sut.loopcounter.TestGraphs;
import ru.sut.loopcounter.model.DirectedGraph;
import ru.sut.loopcounter.model.Loop;

/**
 * Тесты поиска элементарных петель.
 */
public class CycleFinderTest {

    /** Проверяемый объект. */
    private final CycleFinder finder = new CycleFinder();

    /**
     * В ациклическом графе петель нет.
     */
    @Test
    public void acyclicGraphHasNoLoops() {
        DirectedGraph graph = TestGraphs.of(4, 0.5, new int[]{0, 1}, new int[]{1, 2},
                new int[]{0, 2}, new int[]{2, 3});
        assertTrue(finder.findLoops(graph).isEmpty());
    }

    /**
     * Собственная петля вершины считается петлёй длины 1.
     */
    @Test
    public void selfLoopIsLoopOfLengthOne() {
        DirectedGraph graph = TestGraphs.of(2, 0.5, new int[]{1, 1}, new int[]{0, 1});
        List<Loop> loops = finder.findLoops(graph);
        assertEquals(1, loops.size());
        assertEquals(1, loops.get(0).length());
        assertEquals(List.of(1), loops.get(0).vertices());
    }

    /**
     * Треугольник даёт одну петлю, а не три (по числу стартовых вершин).
     */
    @Test
    public void triangleIsCountedOnce() {
        DirectedGraph graph = TestGraphs.of(3, 0.5, new int[]{0, 1}, new int[]{1, 2}, new int[]{2, 0});
        List<Loop> loops = finder.findLoops(graph);
        assertEquals(1, loops.size());
        assertEquals("0 → 1 → 2 → 0", loops.get(0).describe());
    }

    /**
     * Полный орграф из 3 вершин с собственными петлями: 3 + 3 + 2 = 8 петель.
     */
    @Test
    public void completeGraphOfThreeWithSelfLoops() {
        assertEquals(8, finder.findLoops(TestGraphs.complete(3, true)).size());
    }

    /**
     * Полный орграф из 4 вершин без собственных петель: 6 + 8 + 6 = 20 петель.
     */
    @Test
    public void completeGraphOfFourWithoutSelfLoops() {
        assertEquals(20, finder.findLoops(TestGraphs.complete(4, false)).size());
    }

    /**
     * Полный орграф из 5 вершин с собственными петлями: 89 петель (теоретический максимум).
     */
    @Test
    public void completeGraphOfFiveReachesTheoreticalMaximum() {
        assertEquals(89, finder.findLoops(TestGraphs.complete(5, true)).size());
    }

    /**
     * Ограниченный подсчёт останавливается на значении «предел + 1».
     */
    @Test
    public void limitedCountStopsAfterLimit() {
        DirectedGraph graph = TestGraphs.complete(5, true);
        assertEquals(11, finder.countLoops(graph, 10));
        assertEquals(89, finder.countLoops(graph, 89));
    }

    /**
     * Передача петли равна произведению передач её рёбер.
     */
    @Test
    public void loopGainIsProductOfEdgeGains() {
        DirectedGraph graph = new DirectedGraph(2);
        graph.addEdge(0, 1, 0.5);
        graph.addEdge(1, 0, 0.4);
        assertEquals(0.2, finder.findLoops(graph).get(0).gain(), 1e-12);
    }
}
