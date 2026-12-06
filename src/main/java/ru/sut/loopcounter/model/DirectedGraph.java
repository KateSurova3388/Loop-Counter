package ru.sut.loopcounter.model;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Простой направленный граф сигналов на матрице смежности.
 *
 * <p>Между упорядоченной парой вершин допускается не более одного ребра;
 * разрешены собственные петли (ребро из вершины в неё же). Вершины
 * нумеруются с нуля. Количество вершин ограничено {@link #MAX_SUPPORTED_VERTICES},
 * потому что петли описываются 64-битной маской вершин.</p>
 */
public final class DirectedGraph {

    /** Наибольшее количество вершин, которое помещается в битовую маску {@code long}. */
    public static final int MAX_SUPPORTED_VERTICES = 63;

    /** Количество вершин графа. */
    private final int vertexCount;

    /** Матрица смежности: {@code adjacency[from][to]} содержит ребро или {@code null}. */
    private final Edge[][] adjacency;

    /** Текущее количество рёбер. */
    private int edgeCount;

    /**
     * Создаёт граф без рёбер.
     *
     * @param vertexCount количество вершин, от 1 до {@link #MAX_SUPPORTED_VERTICES}
     * @throws IllegalArgumentException если количество вершин вне допустимого диапазона
     */
    public DirectedGraph(int vertexCount) {
        if (vertexCount < 1 || vertexCount > MAX_SUPPORTED_VERTICES) {
            throw new IllegalArgumentException("Количество вершин должно быть от 1 до "
                    + MAX_SUPPORTED_VERTICES + ", получено: " + vertexCount);
        }
        this.vertexCount = vertexCount;
        this.adjacency = new Edge[vertexCount][vertexCount];
    }

    /**
     * Возвращает количество вершин.
     *
     * @return количество вершин
     */
    public int getVertexCount() {
        return vertexCount;
    }

    /**
     * Возвращает количество рёбер.
     *
     * @return количество рёбер
     */
    public int getEdgeCount() {
        return edgeCount;
    }

    /**
     * Добавляет ребро с заданной передачей.
     *
     * @param from начальная вершина
     * @param to   конечная вершина
     * @param gain передача ребра
     * @throws IllegalArgumentException если вершина вне диапазона или ребро уже есть
     */
    public void addEdge(int from, int to, double gain) {
        checkVertex(from);
        checkVertex(to);
        if (adjacency[from][to] != null) {
            throw new IllegalArgumentException("Ребро " + from + " → " + to + " уже существует");
        }
        adjacency[from][to] = new Edge(from, to, gain);
        edgeCount++;
    }

    /**
     * Удаляет ребро, если оно есть.
     *
     * @param from начальная вершина
     * @param to   конечная вершина
     */
    public void removeEdge(int from, int to) {
        checkVertex(from);
        checkVertex(to);
        if (adjacency[from][to] != null) {
            adjacency[from][to] = null;
            edgeCount--;
        }
    }

    /**
     * Проверяет наличие ребра.
     *
     * @param from начальная вершина
     * @param to   конечная вершина
     * @return {@code true}, если ребро есть
     */
    public boolean hasEdge(int from, int to) {
        checkVertex(from);
        checkVertex(to);
        return adjacency[from][to] != null;
    }

    /**
     * Ищет ребро между двумя вершинами.
     *
     * @param from начальная вершина
     * @param to   конечная вершина
     * @return ребро или пустой {@link Optional}
     */
    public Optional<Edge> findEdge(int from, int to) {
        checkVertex(from);
        checkVertex(to);
        return Optional.ofNullable(adjacency[from][to]);
    }

    /**
     * Возвращает передачу ребра или 0, если ребра нет.
     *
     * @param from начальная вершина
     * @param to   конечная вершина
     * @return передача ребра
     */
    public double gain(int from, int to) {
        return findEdge(from, to).map(Edge::gain).orElse(0.0);
    }

    /**
     * Возвращает список вершин, в которые ведут рёбра из заданной вершины.
     *
     * @param vertex исходная вершина
     * @return индексы последователей по возрастанию
     */
    public List<Integer> successors(int vertex) {
        checkVertex(vertex);
        return IntStream.range(0, vertexCount)
                .filter(to -> adjacency[vertex][to] != null)
                .boxed()
                .collect(Collectors.toList());
    }

    /**
     * Возвращает список вершин, из которых есть рёбра в заданную вершину.
     *
     * @param vertex конечная вершина
     * @return индексы предшественников по возрастанию
     */
    public List<Integer> predecessors(int vertex) {
        checkVertex(vertex);
        return IntStream.range(0, vertexCount)
                .filter(from -> adjacency[from][vertex] != null)
                .boxed()
                .collect(Collectors.toList());
    }

    /**
     * Возвращает все рёбра графа.
     *
     * @return список рёбер, упорядоченный по начальной и конечной вершине
     */
    public List<Edge> edges() {
        return Arrays.stream(adjacency)
                .flatMap(Arrays::stream)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * Создаёт независимую копию графа.
     *
     * @return копия графа с теми же рёбрами
     */
    public DirectedGraph copy() {
        DirectedGraph copy = new DirectedGraph(vertexCount);
        edges().forEach(edge -> copy.addEdge(edge.from(), edge.to(), edge.gain()));
        return copy;
    }

    /**
     * Проверяет, что индекс вершины лежит в допустимом диапазоне.
     *
     * @param vertex индекс вершины
     * @throws IllegalArgumentException если индекс вне диапазона
     */
    private void checkVertex(int vertex) {
        if (vertex < 0 || vertex >= vertexCount) {
            throw new IllegalArgumentException("Вершина " + vertex
                    + " вне диапазона 0.." + (vertexCount - 1));
        }
    }

    /**
     * Возвращает краткое описание графа.
     *
     * @return строка с количеством вершин и рёбер
     */
    @Override
    public String toString() {
        return "DirectedGraph{vertices=" + vertexCount + ", edges=" + edgeCount + "}";
    }
}
