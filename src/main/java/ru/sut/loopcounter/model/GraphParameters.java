package ru.sut.loopcounter.model;

/**
 * Проверенные параметры генерации графа.
 *
 * @param vertexCount количество вершин
 * @param loopCount   требуемое количество замкнутых петель
 * @param seed        начальное значение генератора случайных чисел
 */
public record GraphParameters(int vertexCount, int loopCount, long seed) {
}
