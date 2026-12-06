package ru.sut.loopcounter.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ru.sut.loopcounter.algorithm.LoopCountCalculator;
import ru.sut.loopcounter.algorithm.MatrixDeterminant;
import ru.sut.loopcounter.model.CalculationReport;
import ru.sut.loopcounter.model.DirectedGraph;
import ru.sut.loopcounter.model.MasonResult;

/**
 * Расчёт количества петель с замером длительности.
 *
 * <p>Таймер {@link System#nanoTime()} охватывает только вызов
 * {@link LoopCountCalculator#calculate(DirectedGraph)}: поиск петель и
 * построение Δ. Генерация графа, контрольный det(I − A), логирование и
 * вывод в интерфейс в замер не входят.</p>
 */
public final class TimedCalculationService {

    /** Журнал событий. */
    private static final Logger LOG = LogManager.getLogger(TimedCalculationService.class);

    /** Расчёт по формуле Мейсона. */
    private final LoopCountCalculator calculator;

    /** Контрольный расчёт определителя. */
    private final MatrixDeterminant matrixDeterminant;

    /**
     * Создаёт сервис со стандартными компонентами.
     */
    public TimedCalculationService() {
        this(new LoopCountCalculator(), new MatrixDeterminant());
    }

    /**
     * Создаёт сервис с заданными компонентами.
     *
     * @param calculator        расчёт по формуле Мейсона
     * @param matrixDeterminant контрольный расчёт определителя
     */
    public TimedCalculationService(LoopCountCalculator calculator, MatrixDeterminant matrixDeterminant) {
        this.calculator = calculator;
        this.matrixDeterminant = matrixDeterminant;
    }

    /**
     * Выполняет расчёт, замеряет его длительность и записывает итог в журнал.
     *
     * @param graph анализируемый граф
     * @return результат, длительность и контрольное значение Δ
     */
    public CalculationReport calculate(DirectedGraph graph) {
        CalculationReport report = measure(graph);
        logReport(report);
        return report;
    }

    /**
     * Выполняет расчёт и замеряет его длительность без записи в журнал.
     * Используется в серии замеров, где журнал исказил бы картину.
     *
     * @param graph анализируемый граф
     * @return результат, длительность и контрольное значение Δ
     */
    public CalculationReport measure(DirectedGraph graph) {
        long start = System.nanoTime();
        MasonResult result = calculator.calculate(graph);
        long duration = System.nanoTime() - start;
        double check = matrixDeterminant.identityMinusAdjacency(graph);
        return new CalculationReport(result, duration, check,
                graph.getVertexCount(), graph.getEdgeCount());
    }

    /**
     * Записывает итоги расчёта в журнал.
     *
     * @param report отчёт о расчёте
     */
    private void logReport(CalculationReport report) {
        LOG.info("Петель: {}, {}, время: {} нс", report.result().loopCount(),
                report.result().describeDeterminant(), report.durationNanos());
        if (!report.isDeterminantConfirmed()) {
            LOG.warn("Δ по Мейсону ({}) не совпал с det(I − A) ({})",
                    report.result().determinant(), report.checkDeterminant());
        }
    }
}
