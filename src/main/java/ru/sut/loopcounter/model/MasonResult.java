package ru.sut.loopcounter.model;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Результат анализа графа по формуле Мейсона.
 *
 * <p>Элемент {@code nonTouchingCounts[k]} равен количеству наборов из
 * {@code k} попарно некасающихся петель. Нулевой элемент всегда равен 1
 * (пустой набор), первый — количеству отдельных петель.</p>
 *
 * @param loops             найденные петли
 * @param nonTouchingCounts количества наборов некасающихся петель по их размеру
 * @param determinant       значение определителя графа Δ
 */
public record MasonResult(List<Loop> loops, long[] nonTouchingCounts, double determinant) {

    /**
     * Создаёт результат и защищает внутренние массивы от изменения извне.
     *
     * @param loops             найденные петли
     * @param nonTouchingCounts количества наборов некасающихся петель
     * @param determinant       значение определителя графа
     */
    public MasonResult {
        loops = List.copyOf(loops);
        nonTouchingCounts = nonTouchingCounts.clone();
    }

    /**
     * Возвращает копию массива количеств наборов некасающихся петель.
     *
     * @return копия массива, индекс — размер набора
     */
    @Override
    public long[] nonTouchingCounts() {
        return nonTouchingCounts.clone();
    }

    /**
     * Возвращает количество замкнутых петель — коэффициент первого порядка Δ.
     *
     * @return количество петель графа
     */
    public long loopCount() {
        return countOfOrder(1);
    }

    /**
     * Возвращает количество наборов из {@code order} попарно некасающихся петель.
     *
     * @param order размер набора
     * @return количество наборов или 0, если таких наборов нет
     */
    public long countOfOrder(int order) {
        return order < nonTouchingCounts.length ? nonTouchingCounts[order] : 0;
    }

    /**
     * Возвращает наибольший размер набора попарно некасающихся петель.
     *
     * @return максимальный порядок слагаемых в Δ
     */
    public int maxOrder() {
        return IntStream.range(0, nonTouchingCounts.length)
                .filter(order -> nonTouchingCounts[order] > 0)
                .max()
                .orElse(0);
    }

    /**
     * Формирует символьную запись структуры определителя, например
     * «Δ = 1 − Σ(5) + Σ(2)».
     *
     * @return запись Δ с количеством слагаемых каждого порядка
     */
    public String describeDeterminant() {
        String terms = IntStream.rangeClosed(1, maxOrder())
                .mapToObj(order -> (order % 2 == 1 ? " − " : " + ")
                        + "Σ" + order + "(" + nonTouchingCounts[order] + ")")
                .collect(Collectors.joining());
        return "Δ = 1" + terms;
    }

    /**
     * Сравнивает результаты по содержимому, включая массив количеств.
     *
     * @param other другой объект
     * @return {@code true}, если результаты совпадают
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MasonResult)) {
            return false;
        }
        MasonResult that = (MasonResult) other;
        return loops.equals(that.loops)
                && Arrays.equals(nonTouchingCounts, that.nonTouchingCounts)
                && Double.compare(determinant, that.determinant) == 0;
    }

    /**
     * Вычисляет хеш-код с учётом содержимого массива.
     *
     * @return хеш-код результата
     */
    @Override
    public int hashCode() {
        return 31 * (31 * loops.hashCode() + Arrays.hashCode(nonTouchingCounts))
                + Double.hashCode(determinant);
    }

    /**
     * Возвращает краткое текстовое представление результата.
     *
     * @return строка с количеством петель и значением Δ
     */
    @Override
    public String toString() {
        return "MasonResult{loops=" + loopCount() + ", " + describeDeterminant()
                + ", value=" + determinant + "}";
    }
}
