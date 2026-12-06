package ru.sut.loopcounter.cli;

import java.io.PrintStream;
import java.util.Arrays;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ru.sut.loopcounter.generator.GraphGenerationException;
import ru.sut.loopcounter.generator.GraphGenerator;
import ru.sut.loopcounter.model.CalculationReport;
import ru.sut.loopcounter.model.DirectedGraph;
import ru.sut.loopcounter.model.GraphParameters;
import ru.sut.loopcounter.service.InvalidParametersException;
import ru.sut.loopcounter.service.ParameterValidator;
import ru.sut.loopcounter.service.ResultFormatter;
import ru.sut.loopcounter.service.TimedCalculationService;

/**
 * Консольный режим: {@code java -jar loop-counter-all.jar --cli <вершины> <петли> [seed]}.
 *
 * <p>Использует те же сервисы, что и графический интерфейс, и нужен для
 * проверки JAR без графической среды и для повторяемых экспериментов.</p>
 */
public final class ConsoleRunner {

    /** Код завершения при успехе. */
    public static final int EXIT_OK = 0;

    /** Код завершения при непредвиденной ошибке. */
    public static final int EXIT_UNEXPECTED = 1;

    /** Код завершения при ошибочном вводе. */
    public static final int EXIT_INVALID_INPUT = 2;

    /** Код завершения, если граф не удалось построить. */
    public static final int EXIT_GENERATION_FAILED = 3;

    /** Сколько петель выводить списком. */
    private static final int LOOPS_TO_PRINT = 20;

    /** Журнал событий. */
    private static final Logger LOG = LogManager.getLogger(ConsoleRunner.class);

    /** Проверка параметров. */
    private final ParameterValidator validator = new ParameterValidator();

    /** Генератор графа. */
    private final GraphGenerator generator = new GraphGenerator();

    /** Расчёт с замером времени. */
    private final TimedCalculationService calculationService = new TimedCalculationService();

    /** Форматирование результата. */
    private final ResultFormatter formatter = new ResultFormatter();

    /** Поток вывода. */
    private final PrintStream out;

    /**
     * Создаёт консольный режим с выводом в заданный поток.
     *
     * @param out поток вывода
     */
    public ConsoleRunner(PrintStream out) {
        this.out = out;
    }

    /**
     * Выполняет генерацию и расчёт по аргументам командной строки.
     *
     * @param args аргументы после ключа {@code --cli}
     * @return код завершения процесса
     */
    public int run(String[] args) {
        try {
            GraphParameters parameters = parseArguments(args);
            DirectedGraph graph = generator.generate(parameters);
            printGraph(graph, parameters);
            printReport(calculationService.calculate(graph));
            return EXIT_OK;
        } catch (InvalidParametersException exception) {
            return fail("Ошибка ввода: " + exception.getMessage(), EXIT_INVALID_INPUT);
        } catch (GraphGenerationException exception) {
            return fail("Ошибка генерации: " + exception.getMessage(), EXIT_GENERATION_FAILED);
        } catch (RuntimeException exception) {
            LOG.error("Непредвиденная ошибка консольного режима", exception);
            return fail("Непредвиденная ошибка: " + exception.getMessage(), EXIT_UNEXPECTED);
        }
    }

    /**
     * Разбирает аргументы командной строки.
     *
     * @param args аргументы: вершины, петли и необязательное начальное значение
     * @return проверенные параметры
     * @throws InvalidParametersException если аргументов мало или они некорректны
     */
    private GraphParameters parseArguments(String[] args) throws InvalidParametersException {
        if (args.length < 2 || args.length > 3) {
            throw new InvalidParametersException("ожидается: --cli <вершины> <петли> [seed], получено "
                    + Arrays.toString(args));
        }
        String seed = args.length == 3 ? args[2] : "";
        return validator.parse(args[0], args[1], seed);
    }

    /**
     * Выводит параметры и рёбра графа.
     *
     * @param graph      граф
     * @param parameters параметры генерации
     */
    private void printGraph(DirectedGraph graph, GraphParameters parameters) {
        out.println("Параметры: вершин = " + parameters.vertexCount() + ", петель = "
                + parameters.loopCount() + ", seed = " + parameters.seed());
        out.println("Рёбра (" + graph.getEdgeCount() + "):");
        graph.edges().forEach(edge -> out.printf("  %d → %d  (передача %.2f)%n",
                edge.from(), edge.to(), edge.gain()));
    }

    /**
     * Выводит найденные петли и сводку расчёта.
     *
     * @param report отчёт о расчёте
     */
    private void printReport(CalculationReport report) {
        out.println("Петли (первые " + LOOPS_TO_PRINT + "):");
        report.result().loops().stream()
                .limit(LOOPS_TO_PRINT)
                .forEach(loop -> out.println("  " + loop.describe()));
        out.println(formatter.summary(report));
    }

    /**
     * Сообщает об ошибке и возвращает код завершения.
     *
     * @param message  сообщение
     * @param exitCode код завершения
     * @return переданный код завершения
     */
    private int fail(String message, int exitCode) {
        out.println(message);
        LOG.warn(message);
        return exitCode;
    }
}
