package ru.sut.loopcounter.algorithm;

import java.util.stream.IntStream;

import ru.sut.loopcounter.model.DirectedGraph;

/**
 * Независимая проверка определителя графа: Δ = det(I − A).
 *
 * <p>Здесь A — матрица передач графа ({@code A[i][j]} — передача ребра i → j).
 * Разложение det(I − A) по перестановкам даёт ту же сумму по наборам
 * некасающихся петель со знаком (−1)^k, что и формула Мейсона, поэтому
 * совпадение двух значений подтверждает численное значение Δ. Число петель
 * так проверить нельзя: разные наборы петель могут дать одинаковое Δ.
 * Определитель считается методом Гаусса с выбором главного элемента.</p>
 */
public final class MatrixDeterminant {

    /** Порог, ниже которого ведущий элемент считается нулевым. */
    private static final double EPSILON = 1e-12;

    /**
     * Создаёт объект контрольного расчёта определителя.
     */
    public MatrixDeterminant() {
        // Дополнительная настройка не требуется.
    }

    /**
     * Вычисляет det(I − A) для графа.
     *
     * @param graph граф сигналов
     * @return значение определителя
     */
    public double identityMinusAdjacency(DirectedGraph graph) {
        return determinant(identityMinus(graph));
    }

    /**
     * Строит матрицу I − A.
     *
     * @param graph граф сигналов
     * @return квадратная матрица порядка, равного количеству вершин
     */
    double[][] identityMinus(DirectedGraph graph) {
        int size = graph.getVertexCount();
        double[][] matrix = new double[size][size];
        IntStream.range(0, size).forEach(i -> matrix[i][i] = 1.0);
        graph.edges().forEach(edge -> matrix[edge.from()][edge.to()] -= edge.gain());
        return matrix;
    }

    /**
     * Вычисляет определитель квадратной матрицы методом Гаусса.
     * Исходная матрица не изменяется.
     *
     * @param source квадратная матрица
     * @return определитель
     */
    public double determinant(double[][] source) {
        double[][] matrix = copyOf(source);
        double result = 1.0;
        for (int column = 0; column < matrix.length; column++) {
            int pivot = pivotRow(matrix, column);
            if (Math.abs(matrix[pivot][column]) < EPSILON) {
                return 0.0;
            }
            if (pivot != column) {
                swapRows(matrix, pivot, column);
                result = -result;
            }
            result *= matrix[column][column];
            eliminateBelow(matrix, column);
        }
        return result;
    }

    /**
     * Находит строку с наибольшим по модулю элементом в столбце.
     *
     * @param matrix матрица
     * @param column номер столбца
     * @return номер строки ведущего элемента
     */
    private int pivotRow(double[][] matrix, int column) {
        return IntStream.range(column, matrix.length)
                .boxed()
                .max((a, b) -> Double.compare(Math.abs(matrix[a][column]), Math.abs(matrix[b][column])))
                .orElse(column);
    }

    /**
     * Обнуляет элементы столбца ниже диагонали.
     *
     * @param matrix матрица
     * @param column номер столбца
     */
    private void eliminateBelow(double[][] matrix, int column) {
        for (int row = column + 1; row < matrix.length; row++) {
            double factor = matrix[row][column] / matrix[column][column];
            for (int k = column; k < matrix.length; k++) {
                matrix[row][k] -= factor * matrix[column][k];
            }
        }
    }

    /**
     * Меняет местами две строки матрицы.
     *
     * @param matrix матрица
     * @param first  первая строка
     * @param second вторая строка
     */
    private void swapRows(double[][] matrix, int first, int second) {
        double[] temporary = matrix[first];
        matrix[first] = matrix[second];
        matrix[second] = temporary;
    }

    /**
     * Создаёт глубокую копию матрицы.
     *
     * @param source исходная матрица
     * @return копия
     */
    private double[][] copyOf(double[][] source) {
        return java.util.Arrays.stream(source).map(double[]::clone).toArray(double[][]::new);
    }
}
