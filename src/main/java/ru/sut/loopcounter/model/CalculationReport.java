package ru.sut.loopcounter.model;

/**
 * Отчёт о расчёте: результат по формуле Мейсона, длительность и контрольное значение.
 *
 * @param result          результат расчёта
 * @param durationNanos   длительность расчёта в наносекундах (только вычисление)
 * @param checkDeterminant det(I − A), вычисленный независимым методом для проверки
 * @param vertexCount     количество вершин графа
 * @param edgeCount       количество рёбер графа
 */
public record CalculationReport(MasonResult result, long durationNanos, double checkDeterminant,
                                int vertexCount, int edgeCount) {

    /** Допустимая относительная погрешность при сравнении двух значений Δ. */
    private static final double RELATIVE_TOLERANCE = 1e-9;

    /**
     * Проверяет, совпадает ли Δ по Мейсону с det(I − A) в пределах погрешности.
     *
     * @return {@code true}, если значения совпадают
     */
    public boolean isDeterminantConfirmed() {
        double difference = Math.abs(result.determinant() - checkDeterminant);
        double scale = Math.max(1.0, Math.abs(checkDeterminant));
        return difference <= RELATIVE_TOLERANCE * scale;
    }
}
