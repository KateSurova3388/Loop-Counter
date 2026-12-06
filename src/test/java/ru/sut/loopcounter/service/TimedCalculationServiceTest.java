package ru.sut.loopcounter.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import ru.sut.loopcounter.TestGraphs;
import ru.sut.loopcounter.model.CalculationReport;

/**
 * Тесты расчёта с замером времени и форматирования результата.
 */
public class TimedCalculationServiceTest {

    /** Проверяемый объект. */
    private final TimedCalculationService service = new TimedCalculationService();

    /**
     * Отчёт содержит положительную длительность, верное число петель и подтверждённый Δ.
     */
    @Test
    public void reportContainsDurationAndConfirmedDeterminant() {
        CalculationReport report = service.calculate(TestGraphs.twoDisjointLoops());
        assertTrue(report.durationNanos() > 0);
        assertEquals(2, report.result().loopCount());
        assertEquals(5, report.edgeCount());
        assertTrue(report.isDeterminantConfirmed());
    }

    /**
     * Сводка содержит количество петель и структуру определителя.
     */
    @Test
    public void summaryMentionsLoopCountAndDeterminant() {
        String summary = new ResultFormatter().summary(service.calculate(TestGraphs.twoDisjointLoops()));
        assertTrue(summary.contains("Количество замкнутых петель: 2"));
        assertTrue(summary.contains("Δ = 1 − Σ1(2) + Σ2(1)"));
    }
}
