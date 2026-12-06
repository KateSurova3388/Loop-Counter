package ru.sut.loopcounter.algorithm;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Тесты вычисления определителя матрицы методом Гаусса.
 */
public class MatrixDeterminantTest {

    /** Проверяемый объект. */
    private final MatrixDeterminant matrix = new MatrixDeterminant();

    /**
     * Определитель матрицы 3×3 с перестановкой строк: 0·1 − 2·1 + 1·(−3) = −5.
     */
    @Test
    public void determinantOfKnownMatrix() {
        double[][] values = {{0, 2, 1}, {1, 1, 0}, {3, 0, 1}};
        assertEquals(-5.0, matrix.determinant(values), 1e-12);
    }

    /**
     * Вырожденная матрица имеет нулевой определитель.
     */
    @Test
    public void singularMatrixHasZeroDeterminant() {
        double[][] values = {{1, 2}, {2, 4}};
        assertEquals(0.0, matrix.determinant(values), 1e-12);
    }

    /**
     * Исходная матрица после вычисления не меняется.
     */
    @Test
    public void sourceMatrixIsNotModified() {
        double[][] values = {{2, 1}, {1, 3}};
        matrix.determinant(values);
        assertEquals(1.0, values[1][0], 0.0);
    }
}
