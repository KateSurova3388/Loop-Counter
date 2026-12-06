package ru.sut.loopcounter.ui;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Pane;
import ru.sut.loopcounter.model.DirectedGraph;
import ru.sut.loopcounter.model.Loop;

/**
 * Область отображения графа: холст, который перерисовывается при изменении размеров окна.
 */
public final class GraphView {

    /** Контейнер, задающий размер холста. */
    private final Pane pane = new Pane();

    /** Холст. */
    private final Canvas canvas = new Canvas();

    /** Рисование графа. */
    private final GraphRenderer renderer = new GraphRenderer();

    /** Отображаемый граф или {@code null}. */
    private DirectedGraph graph;

    /** Ключи рёбер, выделяемых как рёбра петель. */
    private Set<Integer> highlighted = Collections.emptySet();

    /**
     * Создаёт область и связывает размер холста с размером контейнера.
     */
    public GraphView() {
        canvas.setManaged(false);
        canvas.widthProperty().bind(pane.widthProperty());
        canvas.heightProperty().bind(pane.heightProperty());
        canvas.widthProperty().addListener((observable, oldValue, newValue) -> redraw());
        canvas.heightProperty().addListener((observable, oldValue, newValue) -> redraw());
        pane.getChildren().add(canvas);
        pane.setMinSize(300, 300);
        pane.setStyle("-fx-background-color: white; -fx-border-color: #d0d0d0;");
    }

    /**
     * Возвращает узел для размещения в окне.
     *
     * @return корневой узел области
     */
    public Node getView() {
        return pane;
    }

    /**
     * Показывает новый граф без выделения петель.
     *
     * @param newGraph граф
     */
    public void show(DirectedGraph newGraph) {
        graph = newGraph;
        highlighted = Collections.emptySet();
        redraw();
    }

    /**
     * Выделяет рёбра найденных петель.
     *
     * @param loops петли текущего графа
     */
    public void highlight(List<Loop> loops) {
        if (graph != null) {
            highlighted = GraphRenderer.loopEdgeKeys(loops, graph.getVertexCount());
            redraw();
        }
    }

    /**
     * Перерисовывает граф с учётом текущего размера холста.
     */
    private void redraw() {
        if (graph != null) {
            renderer.draw(canvas.getGraphicsContext2D(), graph, highlighted,
                    canvas.getWidth(), canvas.getHeight());
        }
    }
}
