package ru.sut.loopcounter.generator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ru.sut.loopcounter.algorithm.CycleFinder;
import ru.sut.loopcounter.model.DirectedGraph;
import ru.sut.loopcounter.model.GraphParameters;

/**
 * Генератор направленного графа с заданным количеством вершин и замкнутых петель.
 *
 * <p>Порядок построения:</p>
 * <ol>
 *     <li>случайное ориентированное дерево — граф связный, но петель в нём нет;</li>
 *     <li>в случайном порядке перебираются недостающие рёбра; ребро остаётся,
 *     только если число петель растёт и не превышает цели;</li>
 *     <li>недостающие петли добираются собственными петлями вершин — каждая
 *     добавляет ровно одну петлю.</li>
 * </ol>
 * <p>Если цель не достигнута, попытка повторяется с продолжением той же
 * псевдослучайной последовательности. Одинаковое начальное значение даёт
 * одинаковый граф.</p>
 */
public final class GraphGenerator {

    /** Наибольшее количество попыток генерации. */
    static final int MAX_ATTEMPTS = 50;

    /** Наименьшая передача ребра. */
    private static final double MIN_GAIN = 0.1;

    /** Ширина диапазона передач рёбер: передачи лежат в [0,1; 0,9]. */
    private static final double GAIN_RANGE = 0.8;

    /** Журнал событий. */
    private static final Logger LOG = LogManager.getLogger(GraphGenerator.class);

    /** Подсчёт петель при добавлении рёбер. */
    private final CycleFinder cycleFinder;

    /**
     * Создаёт генератор со стандартным поиском петель.
     */
    public GraphGenerator() {
        this(new CycleFinder());
    }

    /**
     * Создаёт генератор с заданным поиском петель.
     *
     * @param cycleFinder поиск петель
     */
    public GraphGenerator(CycleFinder cycleFinder) {
        this.cycleFinder = cycleFinder;
    }

    /**
     * Строит граф по параметрам.
     *
     * @param parameters количество вершин, петель и начальное значение
     * @return граф, содержащий ровно заданное количество петель
     * @throws GraphGenerationException если граф не удалось построить
     */
    public DirectedGraph generate(GraphParameters parameters) {
        Random random = new Random(parameters.seed());
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            Optional<DirectedGraph> graph = tryGenerate(parameters, random);
            if (graph.isPresent()) {
                LOG.info("Граф построен с попытки {}: {} вершин, {} рёбер, {} петель",
                        attempt, parameters.vertexCount(), graph.get().getEdgeCount(),
                        parameters.loopCount());
                return graph.get();
            }
            LOG.debug("Попытка {} не дала {} петель, повтор", attempt, parameters.loopCount());
        }
        throw new GraphGenerationException("Не удалось построить граф с " + parameters.vertexCount()
                + " вершинами и " + parameters.loopCount() + " петлями за " + MAX_ATTEMPTS
                + " попыток. Уменьшите число петель или увеличьте число вершин.");
    }

    /**
     * Выполняет одну попытку построения.
     *
     * @param parameters параметры генерации
     * @param random     источник случайных чисел
     * @return граф или пустой результат, если цель не достигнута
     */
    private Optional<DirectedGraph> tryGenerate(GraphParameters parameters, Random random) {
        DirectedGraph graph = new DirectedGraph(parameters.vertexCount());
        addRandomTree(graph, random);
        int plannedSelfLoops = planSelfLoops(parameters, random);
        int loops = addLoopEdges(graph, parameters.loopCount() - plannedSelfLoops, random);
        int missing = parameters.loopCount() - loops;
        if (missing > parameters.vertexCount()) {
            return Optional.empty();
        }
        addSelfLoops(graph, missing, random);
        return Optional.of(graph);
    }

    /**
     * Добавляет случайное ориентированное дерево: каждая вершина, кроме корня,
     * получает ребро от одной из ранее добавленных вершин.
     *
     * @param graph  граф без рёбер
     * @param random источник случайных чисел
     */
    private void addRandomTree(DirectedGraph graph, Random random) {
        List<Integer> order = shuffledVertices(graph.getVertexCount(), random);
        IntStream.range(1, order.size()).forEach(position -> {
            int parent = order.get(random.nextInt(position));
            graph.addEdge(parent, order.get(position), randomGain(random));
        });
    }

    /**
     * Выбирает, сколько петель отдать собственным петлям вершин.
     * Не больше трети от меньшего из чисел вершин и петель.
     *
     * @param parameters параметры генерации
     * @param random     источник случайных чисел
     * @return запланированное количество собственных петель
     */
    private int planSelfLoops(GraphParameters parameters, Random random) {
        int bound = Math.min(parameters.vertexCount(), parameters.loopCount()) / 3;
        return random.nextInt(bound + 1);
    }

    /**
     * Добавляет рёбра между разными вершинами, пока число петель не станет равно цели
     * или пока очередной проход по кандидатам не перестанет давать прирост.
     *
     * @param graph  граф
     * @param target целевое количество петель
     * @param random источник случайных чисел
     * @return достигнутое количество петель
     */
    private int addLoopEdges(DirectedGraph graph, int target, Random random) {
        List<int[]> candidates = missingEdges(graph);
        Collections.shuffle(candidates, random);
        int loops = 0;
        int previous = -1;
        while (loops < target && loops != previous) {
            previous = loops;
            loops = passOverCandidates(graph, candidates, loops, target, random);
        }
        return loops;
    }

    /**
     * Один проход по кандидатам: ребро сохраняется, если число петель выросло,
     * но не превысило цель.
     *
     * @param graph      граф
     * @param candidates пары вершин {from, to}
     * @param loops      текущее количество петель
     * @param target     целевое количество петель
     * @param random     источник случайных чисел
     * @return количество петель после прохода
     */
    private int passOverCandidates(DirectedGraph graph, List<int[]> candidates, int loops,
                                   int target, Random random) {
        int current = loops;
        for (int[] pair : candidates) {
            if (current == target) {
                break;
            }
            if (graph.hasEdge(pair[0], pair[1])) {
                continue;
            }
            graph.addEdge(pair[0], pair[1], randomGain(random));
            int counted = cycleFinder.countLoops(graph, target);
            if (counted > current && counted <= target) {
                current = counted;
            } else {
                graph.removeEdge(pair[0], pair[1]);
            }
        }
        return current;
    }

    /**
     * Добавляет собственные петли случайно выбранным вершинам без петли.
     *
     * @param graph  граф
     * @param count  количество добавляемых петель
     * @param random источник случайных чисел
     */
    private void addSelfLoops(DirectedGraph graph, int count, Random random) {
        shuffledVertices(graph.getVertexCount(), random).stream()
                .filter(vertex -> !graph.hasEdge(vertex, vertex))
                .limit(count)
                .forEach(vertex -> graph.addEdge(vertex, vertex, randomGain(random)));
    }

    /**
     * Перечисляет пары разных вершин, между которыми ещё нет ребра.
     *
     * @param graph граф
     * @return список пар {from, to}
     */
    private List<int[]> missingEdges(DirectedGraph graph) {
        int size = graph.getVertexCount();
        return IntStream.range(0, size).boxed()
                .flatMap(from -> IntStream.range(0, size)
                        .filter(to -> to != from && !graph.hasEdge(from, to))
                        .mapToObj(to -> new int[]{from, to}))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Возвращает номера вершин в случайном порядке.
     *
     * @param vertexCount количество вершин
     * @param random      источник случайных чисел
     * @return перемешанный список номеров
     */
    private List<Integer> shuffledVertices(int vertexCount, Random random) {
        List<Integer> vertices = IntStream.range(0, vertexCount).boxed()
                .collect(Collectors.toCollection(ArrayList::new));
        Collections.shuffle(vertices, random);
        return vertices;
    }

    /**
     * Выбирает случайную передачу ребра с точностью до сотых.
     *
     * @param random источник случайных чисел
     * @return передача в диапазоне [0,1; 0,9]
     */
    private double randomGain(Random random) {
        return Math.round((MIN_GAIN + GAIN_RANGE * random.nextDouble()) * 100) / 100.0;
    }
}
