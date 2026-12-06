package ru.sut.loopcounter.algorithm;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import ru.sut.loopcounter.model.DirectedGraph;
import ru.sut.loopcounter.model.Loop;

/**
 * Поиск всех элементарных замкнутых петель (контуров) направленного графа.
 *
 * <p>Реализован алгоритм Д. Джонсона (1975): петли перебираются от
 * вершины с наименьшим номером, а множества блокировки не дают повторно
 * обходить тупиковые пути. Каждая петля находится ровно один раз —
 * с началом в своей наименьшей вершине. Собственная петля вершины
 * считается петлёй длины 1.</p>
 *
 * <p>Поиск можно ограничить сверху: генератор графов использует это,
 * чтобы не перечислять лишние петли после превышения нужного числа.</p>
 */
public final class CycleFinder {

    /**
     * Создаёт объект поиска петель; состояние хранится в каждом запуске отдельно.
     */
    public CycleFinder() {
        // Дополнительная настройка не требуется.
    }

    /**
     * Находит все петли графа.
     *
     * @param graph анализируемый граф
     * @return список петель в порядке обнаружения
     */
    public List<Loop> findLoops(DirectedGraph graph) {
        return new Search(graph, Integer.MAX_VALUE).run();
    }

    /**
     * Считает петли, прекращая поиск после превышения предела.
     *
     * @param graph анализируемый граф
     * @param limit предел; если петель больше, возвращается {@code limit + 1}
     * @return количество петель, но не больше {@code limit + 1}
     */
    public int countLoops(DirectedGraph graph, int limit) {
        return new Search(graph, limit).run().size();
    }

    /**
     * Состояние одного запуска алгоритма Джонсона.
     */
    private static final class Search {

        /** Анализируемый граф. */
        private final DirectedGraph graph;

        /** Списки последователей, построенные один раз на весь поиск. */
        private final int[][] successors;

        /** Списки предшественников, построенные один раз на весь поиск. */
        private final int[][] predecessors;

        /** Предел количества петель, после которого поиск прекращается. */
        private final int limit;

        /** Найденные петли. */
        private final List<Loop> loops = new ArrayList<>();

        /** Текущий путь от стартовой вершины. */
        private final Deque<Integer> path = new ArrayDeque<>();

        /** Признак блокировки вершины. */
        private final boolean[] blocked;

        /** Множества B(v): вершины, разблокируемые вместе с v. */
        private final List<Set<Integer>> blockedBy;

        /** Вершины компоненты сильной связности текущей стартовой вершины. */
        private boolean[] component;

        /** Текущая стартовая вершина. */
        private int start;

        /**
         * Готовит структуры данных для поиска.
         *
         * @param graph анализируемый граф
         * @param limit предел количества петель
         */
        private Search(DirectedGraph graph, int limit) {
            this.graph = graph;
            this.limit = limit;
            int vertexCount = graph.getVertexCount();
            this.successors = IntStream.range(0, vertexCount)
                    .mapToObj(vertex -> toArray(graph.successors(vertex)))
                    .toArray(int[][]::new);
            this.predecessors = IntStream.range(0, vertexCount)
                    .mapToObj(vertex -> toArray(graph.predecessors(vertex)))
                    .toArray(int[][]::new);
            this.blocked = new boolean[vertexCount];
            this.blockedBy = new ArrayList<>();
            IntStream.range(0, vertexCount).forEach(vertex -> blockedBy.add(new HashSet<>()));
        }

        /**
         * Перебирает стартовые вершины по возрастанию номера.
         *
         * @return найденные петли
         */
        private List<Loop> run() {
            for (start = 0; start < graph.getVertexCount() && !limitExceeded(); start++) {
                component = componentOfStart();
                resetBlocking();
                findCircuits(start);
            }
            return loops;
        }

        /**
         * Рекурсивно ищет петли, проходящие через вершину {@code vertex}.
         *
         * @param vertex текущая вершина пути
         * @return {@code true}, если из вершины найдена хотя бы одна петля
         */
        private boolean findCircuits(int vertex) {
            boolean found = false;
            path.addLast(vertex);
            blocked[vertex] = true;
            for (int next : successors[vertex]) {
                if (limitExceeded()) {
                    break;
                }
                if (!component[next]) {
                    continue;
                }
                if (next == start) {
                    registerLoop();
                    found = true;
                } else if (!blocked[next] && findCircuits(next)) {
                    found = true;
                }
            }
            if (found) {
                unblock(vertex);
            } else {
                rememberBlocking(vertex);
            }
            path.removeLast();
            return found;
        }

        /**
         * Записывает вершину в множества B(w) всех её последователей.
         *
         * @param vertex вершина, из которой петля не найдена
         */
        private void rememberBlocking(int vertex) {
            for (int next : successors[vertex]) {
                if (component[next]) {
                    blockedBy.get(next).add(vertex);
                }
            }
        }

        /**
         * Снимает блокировку с вершины и каскадно со связанных с ней вершин.
         *
         * @param vertex разблокируемая вершина
         */
        private void unblock(int vertex) {
            blocked[vertex] = false;
            Set<Integer> dependents = blockedBy.get(vertex);
            List<Integer> toRelease = new ArrayList<>(dependents);
            dependents.clear();
            toRelease.stream()
                    .filter(dependent -> blocked[dependent])
                    .forEach(this::unblock);
        }

        /**
         * Создаёт петлю из текущего пути и вычисляет её передачу.
         */
        private void registerLoop() {
            List<Integer> vertices = new ArrayList<>(path);
            long mask = vertices.stream().mapToLong(v -> 1L << v).reduce(0L, (a, b) -> a | b);
            double gain = IntStream.range(0, vertices.size())
                    .mapToDouble(i -> graph.gain(vertices.get(i),
                            vertices.get((i + 1) % vertices.size())))
                    .reduce(1.0, (a, b) -> a * b);
            loops.add(new Loop(vertices, mask, gain));
        }

        /**
         * Строит компоненту сильной связности стартовой вершины в подграфе
         * из вершин с номерами не меньше стартовой.
         *
         * @return признак принадлежности вершин компоненте
         */
        private boolean[] componentOfStart() {
            boolean[] forward = reachable(true);
            boolean[] backward = reachable(false);
            boolean[] result = new boolean[forward.length];
            IntStream.range(start, forward.length).forEach(v -> result[v] = forward[v] && backward[v]);
            return result;
        }

        /**
         * Находит вершины, достижимые из стартовой (или из которых достижима стартовая).
         *
         * @param forwardDirection {@code true} — по направлению рёбер, иначе против
         * @return признак достижимости для каждой вершины
         */
        private boolean[] reachable(boolean forwardDirection) {
            boolean[] visited = new boolean[graph.getVertexCount()];
            Deque<Integer> queue = new ArrayDeque<>();
            visited[start] = true;
            queue.add(start);
            while (!queue.isEmpty()) {
                int vertex = queue.poll();
                int[] neighbours = forwardDirection ? successors[vertex] : predecessors[vertex];
                IntStream.of(neighbours)
                        .filter(next -> next >= start && !visited[next])
                        .forEach(next -> {
                            visited[next] = true;
                            queue.add(next);
                        });
            }
            return visited;
        }

        /**
         * Преобразует список индексов в массив.
         *
         * @param vertices список индексов вершин
         * @return массив индексов
         */
        private static int[] toArray(List<Integer> vertices) {
            return vertices.stream().mapToInt(Integer::intValue).toArray();
        }

        /**
         * Очищает блокировки перед запуском от новой стартовой вершины.
         */
        private void resetBlocking() {
            IntStream.range(0, blocked.length).forEach(v -> {
                blocked[v] = false;
                blockedBy.get(v).clear();
            });
        }

        /**
         * Проверяет, превышен ли предел количества петель.
         *
         * @return {@code true}, если найдено больше петель, чем предел
         */
        private boolean limitExceeded() {
            return loops.size() > limit;
        }
    }
}
