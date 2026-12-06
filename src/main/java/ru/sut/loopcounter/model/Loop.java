package ru.sut.loopcounter.model;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Замкнутая петля (элементарный контур) направленного графа.
 *
 * <p>Петля хранится как последовательность вершин без повторения первой
 * вершины в конце. Битовая маска вершин позволяет за одну операцию
 * проверить, касаются ли две петли друг друга.</p>
 *
 * @param vertices   вершины петли в порядке обхода
 * @param vertexMask битовая маска вершин петли
 * @param gain       передача петли — произведение передач её рёбер
 */
public record Loop(List<Integer> vertices, long vertexMask, double gain) {

    /**
     * Создаёт петлю и делает список вершин неизменяемым.
     *
     * @param vertices   вершины петли в порядке обхода
     * @param vertexMask битовая маска вершин петли
     * @param gain       передача петли
     */
    public Loop {
        vertices = List.copyOf(vertices);
    }

    /**
     * Возвращает длину петли, то есть количество её рёбер.
     *
     * @return количество рёбер петли
     */
    public int length() {
        return vertices.size();
    }

    /**
     * Проверяет, есть ли у двух петель общая вершина.
     *
     * @param other другая петля
     * @return {@code true}, если петли касаются друг друга
     */
    public boolean touches(Loop other) {
        return (vertexMask & other.vertexMask) != 0;
    }

    /**
     * Проверяет, проходит ли петля через вершину.
     *
     * @param vertex индекс вершины
     * @return {@code true}, если вершина входит в петлю
     */
    public boolean contains(int vertex) {
        return (vertexMask & (1L << vertex)) != 0;
    }

    /**
     * Формирует текстовую запись петли вида «0 → 3 → 5 → 0».
     *
     * @return описание петли для вывода пользователю
     */
    public String describe() {
        String path = vertices.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(" → "));
        return path + " → " + vertices.get(0);
    }
}
