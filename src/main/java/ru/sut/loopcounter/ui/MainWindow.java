package ru.sut.loopcounter.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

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
 * Главное окно: форма параметров слева, рисунок графа в центре, строка состояния внизу.
 *
 * <p>Окно связывает действия пользователя с сервисами. Генерация и расчёт
 * запускаются через {@link BackgroundExecutor}, а ошибки показываются в
 * диалоговых окнах и записываются в журнал.</p>
 */
public final class MainWindow {

    /** Журнал событий. */
    private static final Logger LOG = LogManager.getLogger(MainWindow.class);

    /** Основная сцена. */
    private final Stage stage;

    /** Фоновый исполнитель. */
    private final BackgroundExecutor executor;

    /** Форма параметров. */
    private final ParameterForm form = new ParameterForm();

    /** Область графа. */
    private final GraphView graphView = new GraphView();

    /** Строка состояния. */
    private final Label status = new Label("Задайте параметры и нажмите «Сгенерировать граф»");

    /** Проверка ввода. */
    private final ParameterValidator validator = new ParameterValidator();

    /** Генератор графа. */
    private final GraphGenerator generator = new GraphGenerator();

    /** Расчёт с замером времени. */
    private final TimedCalculationService calculationService = new TimedCalculationService();

    /** Форматирование длительности для строки состояния. */
    private final ResultFormatter formatter = new ResultFormatter();

    /** Текущий граф или {@code null}, если граф ещё не построен. */
    private DirectedGraph currentGraph;

    /**
     * Создаёт главное окно.
     *
     * @param stage    основная сцена
     * @param executor фоновый исполнитель
     */
    public MainWindow(Stage stage, BackgroundExecutor executor) {
        this.stage = stage;
        this.executor = executor;
        form.setOnGenerate(this::generateGraph);
        form.setOnCalculate(this::calculateLoops);
    }

    /**
     * Размещает элементы и показывает окно.
     */
    public void show() {
        BorderPane root = new BorderPane();
        root.setLeft(form.getView());
        root.setCenter(graphView.getView());
        root.setBottom(status);
        BorderPane.setMargin(status, new Insets(6, 12, 6, 12));
        stage.setTitle("Расчёт времени вычисления количества замкнутых петель графа");
        stage.setScene(new Scene(root, 1000, 640));
        stage.show();
    }

    /**
     * Проверяет ввод и запускает генерацию графа в фоне.
     */
    private void generateGraph() {
        GraphParameters parameters;
        try {
            parameters = validator.parse(form.verticesText(), form.loopsText(), form.seedText());
        } catch (InvalidParametersException exception) {
            LOG.warn("Ошибка ввода: {}", exception.getMessage());
            Dialogs.showError(stage, "Ошибка ввода", exception.getMessage());
            return;
        }
        form.showSeed(parameters.seed());
        startOperation("Генерация графа…");
        executor.submit(() -> generator.generate(parameters), this::onGraphGenerated, this::onFailure);
    }

    /**
     * Запускает расчёт петель текущего графа в фоне.
     */
    private void calculateLoops() {
        if (currentGraph == null) {
            Dialogs.showError(stage, "Нет графа", "Сначала сгенерируйте граф");
            return;
        }
        DirectedGraph graph = currentGraph;
        startOperation("Расчёт по формуле Мейсона…");
        executor.submit(() -> calculationService.calculate(graph), this::onCalculated, this::onFailure);
    }

    /**
     * Показывает построенный граф.
     *
     * @param graph построенный граф
     */
    private void onGraphGenerated(DirectedGraph graph) {
        currentGraph = graph;
        graphView.show(graph);
        finishOperation("Граф построен: " + graph.getVertexCount() + " вершин, "
                + graph.getEdgeCount() + " рёбер");
    }

    /**
     * Выделяет петли на рисунке и открывает окно результата.
     *
     * @param report отчёт о расчёте
     */
    private void onCalculated(CalculationReport report) {
        graphView.highlight(report.result().loops());
        finishOperation("Петель: " + report.result().loopCount() + ", время расчёта: "
                + formatter.formatDuration(report.durationNanos()));
        new ResultWindow().show(stage, report);
    }

    /**
     * Обрабатывает ошибку фоновой операции.
     *
     * @param exception исключение
     */
    private void onFailure(Throwable exception) {
        finishOperation("Операция не выполнена");
        if (exception instanceof GraphGenerationException) {
            LOG.warn(exception.getMessage());
            Dialogs.showError(stage, "Граф не построен", exception.getMessage());
        } else {
            LOG.error("Ошибка фоновой операции", exception);
            Dialogs.showError(stage, "Ошибка", String.valueOf(exception.getMessage()));
        }
    }

    /**
     * Переводит форму в состояние выполнения операции.
     *
     * @param message текст строки состояния
     */
    private void startOperation(String message) {
        form.setBusy(true, currentGraph != null);
        status.setText(message);
    }

    /**
     * Возвращает форму в обычное состояние.
     *
     * @param message текст строки состояния
     */
    private void finishOperation(String message) {
        form.setBusy(false, currentGraph != null);
        status.setText(message);
    }
}
