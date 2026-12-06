package ru.sut.loopcounter.algorithm;

import java.util.List;

import ru.sut.loopcounter.model.DirectedGraph;
import ru.sut.loopcounter.model.Loop;
import ru.sut.loopcounter.model.MasonResult;

/**
 * Расчёт количества замкнутых петель графа по формуле Мейсона.
 *
 * <p>Сначала по рёбрам графа находятся все элементарные петли, затем
 * строится определитель Δ. Количество петель — это количество слагаемых
 * первого порядка в Δ (сумма ΣLᵢ); произведения некасающихся петель
 * относятся к слагаемым второго и более высоких порядков и в число
 * петель не входят.</p>
 */
public final class LoopCountCalculator {

    /** Поиск петель. */
    private final CycleFinder cycleFinder;

    /** Построение определителя Мейсона. */
    private final MasonDeterminant masonDeterminant;

    /**
     * Создаёт калькулятор со стандартными компонентами.
     */
    public LoopCountCalculator() {
        this(new CycleFinder(), new MasonDeterminant());
    }

    /**
     * Создаёт калькулятор с заданными компонентами.
     *
     * @param cycleFinder      поиск петель
     * @param masonDeterminant построение определителя
     */
    public LoopCountCalculator(CycleFinder cycleFinder, MasonDeterminant masonDeterminant) {
        this.cycleFinder = cycleFinder;
        this.masonDeterminant = masonDeterminant;
    }

    /**
     * Выполняет расчёт для графа.
     *
     * @param graph анализируемый граф
     * @return петли, количества наборов некасающихся петель и значение Δ
     */
    public MasonResult calculate(DirectedGraph graph) {
        List<Loop> loops = cycleFinder.findLoops(graph);
        MasonDeterminant.NonTouchingSums sums = masonDeterminant.compute(graph.getVertexCount(), loops);
        return new MasonResult(loops, sums.counts(), sums.determinant());
    }
}
