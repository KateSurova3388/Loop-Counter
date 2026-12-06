package ru.sut.loopcounter.cli;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

import ru.sut.loopcounter.generator.GraphGenerator;
import ru.sut.loopcounter.model.CalculationReport;
import ru.sut.loopcounter.model.DirectedGraph;
import ru.sut.loopcounter.model.GraphParameters;
import ru.sut.loopcounter.service.TimedCalculationService;

/**
 * Серия замеров: {@code java -jar loop-counter-all.jar --bench}.
 *
 * <p>Для каждой пары «вершины — петли» строится граф с фиксированным
 * начальным значением, выполняется прогрев JIT-компилятора, затем
 * расчёт повторяется заданное число раз. В таблицу выводятся первое
 * («холодное») время, медиана и минимум.</p>
 */
public final class BenchmarkRunner {

    /** Пары {вершины, петли} для серии замеров. */
    private static final List<int[]> CASES = List.of(
            new int[]{5, 5}, new int[]{10, 10}, new int[]{10, 50}, new int[]{15, 50},
            new int[]{20, 20}, new int[]{20, 100}, new int[]{20, 200}, new int[]{30, 50},
            new int[]{30, 100}, new int[]{30, 200});

    /** Начальное значение генератора для повторяемости. */
    private static final long SEED = 2025L;

    /** Количество прогревочных запусков. */
    private static final int WARM_UP_RUNS = 200;

    /** Количество замеряемых запусков. */
    private static final int MEASURED_RUNS = 101;

    /** Наносекунд в микросекунде. */
    private static final double NANOS_PER_MICRO = 1000.0;

    /** Генератор графа. */
    private final GraphGenerator generator = new GraphGenerator();

    /** Расчёт с замером времени. */
    private final TimedCalculationService service = new TimedCalculationService();

    /** Поток вывода. */
    private final PrintStream out;

    /**
     * Создаёт серию замеров с выводом в заданный поток.
     *
     * @param out поток вывода
     */
    public BenchmarkRunner(PrintStream out) {
        this.out = out;
    }

    /**
     * Выполняет все замеры и печатает таблицу.
     *
     * @return код завершения процесса
     */
    public int run() {
        out.println("Java " + Runtime.version() + ", прогрев " + WARM_UP_RUNS
                + ", замеров " + MEASURED_RUNS + ", seed " + SEED);
        out.println(" n  |  m  | рёбер |  Σ2   |  Σ3   | макс.порядок "
                + "| Δ=det | первый, мкс | медиана, мкс | мин, мкс");
        CASES.forEach(this::measureCase);
        return ConsoleRunner.EXIT_OK;
    }

    /**
     * Замеряет один набор параметров и печатает строку таблицы.
     *
     * @param pair пара {вершины, петли}
     */
    private void measureCase(int[] pair) {
        DirectedGraph graph = generator.generate(new GraphParameters(pair[0], pair[1], SEED));
        CalculationReport first = service.measure(graph);
        IntStream.range(0, WARM_UP_RUNS).forEach(i -> service.measure(graph));
        long[] durations = IntStream.range(0, MEASURED_RUNS)
                .mapToLong(i -> service.measure(graph).durationNanos())
                .sorted()
                .toArray();
        out.printf("%3d | %3d | %5d | %5d | %5d | %12d | %5s | %11.1f | %12.1f | %8.1f%n",
                pair[0], pair[1], graph.getEdgeCount(),
                first.result().countOfOrder(2), first.result().countOfOrder(3),
                first.result().maxOrder(), first.isDeterminantConfirmed() ? "да" : "нет",
                first.durationNanos() / NANOS_PER_MICRO,
                median(durations) / NANOS_PER_MICRO,
                LongStream.of(durations).min().orElse(0) / NANOS_PER_MICRO);
    }

    /**
     * Возвращает медиану отсортированного массива.
     *
     * @param sorted отсортированные значения
     * @return медиана
     */
    private double median(long[] sorted) {
        int middle = sorted.length / 2;
        return sorted.length % 2 == 1 ? sorted[middle]
                : Arrays.stream(sorted, middle - 1, middle + 1).average().orElse(0);
    }
}
