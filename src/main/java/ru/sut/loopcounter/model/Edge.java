package ru.sut.loopcounter.model;

/**
 * Направленное ребро графа сигналов.
 *
 * <p>Передача (вес) ребра нужна для численного значения определителя графа
 * по формуле Мейсона; на количество петель она не влияет.</p>
 *
 * @param from индекс начальной вершины
 * @param to   индекс конечной вершины
 * @param gain передача ребра
 */
public record Edge(int from, int to, double gain) {

    /**
     * Проверяет, является ли ребро собственной петлёй вершины.
     *
     * @return {@code true}, если начало и конец ребра совпадают
     */
    public boolean isSelfLoop() {
        return from == to;
    }
}
