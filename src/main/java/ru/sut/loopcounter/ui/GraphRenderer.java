package ru.sut.loopcounter.ui;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import ru.sut.loopcounter.model.DirectedGraph;
import ru.sut.loopcounter.model.Edge;
import ru.sut.loopcounter.model.Loop;

/**
 * Рисование направленного графа на холсте JavaFX.
 *
 * <p>Вершины располагаются по окружности. Встречные рёбра u → v и v → u
 * смещаются в разные стороны, чтобы не накладываться. Рёбра, входящие
 * хотя бы в одну найденную петлю, выделяются цветом.</p>
 */
public final class GraphRenderer {

    /** Отступ от края холста. */
    private static final double MARGIN = 40;

    /** Радиус вершины. */
    private static final double VERTEX_RADIUS = 14;

    /** Радиус окружности собственной петли. */
    private static final double SELF_LOOP_RADIUS = 9;

    /** Смещение встречных рёбер. */
    private static final double PARALLEL_OFFSET = 5;

    /** Длина стрелки. */
    private static final double ARROW_LENGTH = 10;

    /** Половина угла раствора стрелки, радианы. */
    private static final double ARROW_ANGLE = Math.toRadians(22);

    /** Цвет обычных рёбер. */
    private static final Color EDGE_COLOR = Color.GRAY;

    /** Цвет рёбер, входящих в петли. */
    private static final Color LOOP_EDGE_COLOR = Color.web("#c0392b");

    /** Цвет вершин. */
    private static final Color VERTEX_COLOR = Color.web("#1f618d");

    /**
     * Создаёт объект рисования графа.
     */
    public GraphRenderer() {
        // Дополнительная настройка не требуется.
    }

    /**
     * Строит множество ключей рёбер, входящих хотя бы в одну петлю.
     *
     * @param loops   петли графа
     * @param size    количество вершин
     * @return множество ключей {@code from * size + to}
     */
    public static Set<Integer> loopEdgeKeys(List<Loop> loops, int size) {
        return loops.stream()
                .flatMap(loop -> IntStream.range(0, loop.length())
                        .mapToObj(i -> loop.vertices().get(i) * size
                                + loop.vertices().get((i + 1) % loop.length())))
                .collect(Collectors.toSet());
    }

    /**
     * Рисует граф целиком.
     *
     * @param gc        контекст рисования
     * @param graph     граф
     * @param highlight ключи выделяемых рёбер
     * @param width     ширина холста
     * @param height    высота холста
     */
    public void draw(GraphicsContext gc, DirectedGraph graph, Set<Integer> highlight,
                     double width, double height) {
        gc.clearRect(0, 0, width, height);
        Point2D center = new Point2D(width / 2, height / 2);
        List<Point2D> positions = layout(graph.getVertexCount(), center, width, height);
        graph.edges().forEach(edge -> drawEdge(gc, graph, edge, positions, center,
                highlight.contains(edge.from() * graph.getVertexCount() + edge.to())));
        IntStream.range(0, positions.size()).forEach(v -> drawVertex(gc, v, positions.get(v)));
    }

    /**
     * Вычисляет координаты вершин на окружности.
     *
     * @param count  количество вершин
     * @param center центр холста
     * @param width  ширина холста
     * @param height высота холста
     * @return координаты вершин по порядку номеров
     */
    List<Point2D> layout(int count, Point2D center, double width, double height) {
        double radius = count == 1 ? 0 : Math.max(0, Math.min(width, height) / 2 - MARGIN);
        return IntStream.range(0, count)
                .mapToObj(i -> -Math.PI / 2 + 2 * Math.PI * i / count)
                .map(angle -> center.add(radius * Math.cos(angle), radius * Math.sin(angle)))
                .collect(Collectors.toList());
    }

    /**
     * Рисует одно ребро нужного вида.
     *
     * @param gc          контекст рисования
     * @param graph       граф
     * @param edge        ребро
     * @param positions   координаты вершин
     * @param center      центр холста
     * @param inLoop      входит ли ребро в петлю
     */
    private void drawEdge(GraphicsContext gc, DirectedGraph graph, Edge edge, List<Point2D> positions,
                          Point2D center, boolean inLoop) {
        gc.setStroke(inLoop ? LOOP_EDGE_COLOR : EDGE_COLOR);
        gc.setFill(inLoop ? LOOP_EDGE_COLOR : EDGE_COLOR);
        gc.setLineWidth(inLoop ? 2.0 : 1.2);
        if (edge.isSelfLoop()) {
            drawSelfLoop(gc, positions.get(edge.from()), center);
        } else {
            boolean paired = graph.hasEdge(edge.to(), edge.from());
            drawArrow(gc, positions.get(edge.from()), positions.get(edge.to()), paired);
        }
    }

    /**
     * Рисует прямое ребро со стрелкой.
     *
     * @param gc      контекст рисования
     * @param from    начало
     * @param to      конец
     * @param shifted смещать ли линию из-за встречного ребра
     */
    private void drawArrow(GraphicsContext gc, Point2D from, Point2D to, boolean shifted) {
        Point2D direction = to.subtract(from).normalize();
        Point2D normal = new Point2D(-direction.getY(), direction.getX())
                .multiply(shifted ? PARALLEL_OFFSET : 0);
        Point2D start = from.add(direction.multiply(VERTEX_RADIUS)).add(normal);
        Point2D end = to.subtract(direction.multiply(VERTEX_RADIUS)).add(normal);
        gc.strokeLine(start.getX(), start.getY(), end.getX(), end.getY());
        drawArrowHead(gc, end, direction);
    }

    /**
     * Рисует треугольный наконечник стрелки.
     *
     * @param gc        контекст рисования
     * @param tip       острие
     * @param direction единичный вектор направления ребра
     */
    private void drawArrowHead(GraphicsContext gc, Point2D tip, Point2D direction) {
        Point2D left = tip.subtract(rotate(direction, ARROW_ANGLE).multiply(ARROW_LENGTH));
        Point2D right = tip.subtract(rotate(direction, -ARROW_ANGLE).multiply(ARROW_LENGTH));
        gc.fillPolygon(new double[]{tip.getX(), left.getX(), right.getX()},
                new double[]{tip.getY(), left.getY(), right.getY()}, 3);
    }

    /**
     * Рисует собственную петлю снаружи вершины.
     *
     * @param gc     контекст рисования
     * @param vertex координаты вершины
     * @param center центр холста
     */
    private void drawSelfLoop(GraphicsContext gc, Point2D vertex, Point2D center) {
        Point2D outward = vertex.distance(center) < 1 ? new Point2D(0, -1)
                : vertex.subtract(center).normalize();
        Point2D loopCenter = vertex.add(outward.multiply(VERTEX_RADIUS + SELF_LOOP_RADIUS * 0.6));
        gc.strokeOval(loopCenter.getX() - SELF_LOOP_RADIUS, loopCenter.getY() - SELF_LOOP_RADIUS,
                2 * SELF_LOOP_RADIUS, 2 * SELF_LOOP_RADIUS);
    }

    /**
     * Рисует вершину с номером.
     *
     * @param gc       контекст рисования
     * @param index    номер вершины
     * @param position координаты
     */
    private void drawVertex(GraphicsContext gc, int index, Point2D position) {
        gc.setFill(VERTEX_COLOR);
        gc.fillOval(position.getX() - VERTEX_RADIUS, position.getY() - VERTEX_RADIUS,
                2 * VERTEX_RADIUS, 2 * VERTEX_RADIUS);
        gc.setFill(Color.WHITE);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(Integer.toString(index), position.getX(), position.getY());
    }

    /**
     * Поворачивает вектор на заданный угол.
     *
     * @param vector вектор
     * @param angle  угол, радианы
     * @return повёрнутый вектор
     */
    private Point2D rotate(Point2D vector, double angle) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new Point2D(vector.getX() * cos - vector.getY() * sin,
                vector.getX() * sin + vector.getY() * cos);
    }
}
