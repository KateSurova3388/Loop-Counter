package ru.sut.loopcounter.algorithm;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.util.Random;

import org.junit.Test;

import ru.sut.loopcounter.TestGraphs;
import ru.sut.loopcounter.generator.GraphGenerator;
import ru.sut.loopcounter.model.DirectedGraph;
import ru.sut.loopcounter.model.GraphParameters;
import ru.sut.loopcounter.model.MasonResult;
import ru.sut.loopcounter.service.LoopLimits;

/**
 * Тесты формулы Мейсона и выделения вклада отдельных петель.
 */
public class MasonDeterminantTest {

    /** Проверяемый объект. */
    private final LoopCountCalculator calculator = new LoopCountCalculator();

    /** Контрольный расчёт det(I − A). */
    private final MatrixDeterminant matrix = new MatrixDeterminant();

    /**
     * Две некасающиеся петли: Δ = 1 − (L1 + L2) + L1·L2, петель ровно 2, а не 3.
     */
    @Test
    public void twoDisjointLoopsGiveSecondOrderTerm() {
        MasonResult result = calculator.calculate(TestGraphs.twoDisjointLoops());
        assertEquals(2, result.loopCount());
        assertEquals(1, result.countOfOrder(2));
        double first = 0.5 * 0.4;
        double second = 0.3 * 0.2;
        assertEquals(1 - (first + second) + first * second, result.determinant(), 1e-12);
    }

    /**
     * Касающиеся петли (общая вершина) не дают слагаемых второго порядка.
     */
    @Test
    public void touchingLoopsGiveNoSecondOrderTerm() {
        DirectedGraph graph = TestGraphs.of(3, 0.5, new int[]{0, 1}, new int[]{1, 0},
                new int[]{1, 2}, new int[]{2, 1});
        MasonResult result = calculator.calculate(graph);
        assertEquals(2, result.loopCount());
        assertEquals(0, result.countOfOrder(2));
    }

    /**
     * Три собственные петли: наборы 1, 3, 3, 1 — как биномиальные коэффициенты.
     */
    @Test
    public void independentSelfLoopsGiveBinomialCounts() {
        DirectedGraph graph = TestGraphs.of(3, 0.5, new int[]{0, 0}, new int[]{1, 1}, new int[]{2, 2});
        assertArrayEquals(new long[]{1, 3, 3, 1}, calculator.calculate(graph).nonTouchingCounts());
    }

    /**
     * Граф без петель: Δ = 1.
     */
    @Test
    public void acyclicGraphHasUnitDeterminant() {
        DirectedGraph graph = TestGraphs.of(3, 0.7, new int[]{0, 1}, new int[]{1, 2});
        MasonResult result = calculator.calculate(graph);
        assertEquals(0, result.loopCount());
        assertEquals(1.0, result.determinant(), 0.0);
        assertEquals("Δ = 1", result.describeDeterminant());
    }

    /**
     * На случайных графах Δ по Мейсону совпадает с det(I − A).
     */
    @Test
    public void masonDeterminantMatchesMatrixDeterminant() {
        GraphGenerator generator = new GraphGenerator();
        Random random = new Random(7);
        for (int i = 0; i < 40; i++) {
            int vertices = 2 + random.nextInt(14);
            int loops = random.nextInt(Math.min(60, LoopLimits.maxLoopsFor(vertices)) + 1);
            DirectedGraph graph = generator.generate(new GraphParameters(vertices, loops, i));
            assertEquals("граф №" + i, matrix.identityMinusAdjacency(graph),
                    calculator.calculate(graph).determinant(), 1e-9);
        }
    }
}
