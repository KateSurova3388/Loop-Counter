package ru.sut.loopcounter.service;

import java.math.BigInteger;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Допустимые значения параметров генерации.
 *
 * <p>Наибольшее число элементарных петель в графе из n вершин достигается
 * в полном орграфе с собственными петлями: для каждого подмножества из
 * k вершин существует (k − 1)! различных петель, проходящих через все
 * эти вершины, поэтому максимум равен Σ C(n, k)·(k − 1)! по k от 1 до n.</p>
 *
 * <p>Не каждое число до максимума достижимо. Полный перебор всех 2^20
 * графов на 5 вершинах показал, что графов с 63–67 и 74–83 петлями не
 * существует. Для 1–4 вершин достижимы все значения от 0 до максимума,
 * для 6–30 вершин генератор строит граф для каждого значения от 0 до 200.</p>
 */
public final class LoopLimits {

    /** Наименьшее количество вершин. */
    public static final int MIN_VERTICES = 1;

    /** Наибольшее количество вершин: при большем числе рисунок графа нечитаем. */
    public static final int MAX_VERTICES = 30;

    /** Наименьшее количество петель. */
    public static final int MIN_LOOPS = 0;

    /** Общий верхний предел количества петель, ограничивающий время генерации. */
    public static final int MAX_LOOPS = 200;

    /** Количество вершин, для которого известны недостижимые числа петель. */
    private static final int VERTICES_WITH_GAPS = 5;

    /** Числа петель, недостижимые на 5 вершинах (результат полного перебора). */
    private static final Set<Integer> UNREALIZABLE_FOR_FIVE = IntStream.concat(
                    IntStream.rangeClosed(63, 67), IntStream.rangeClosed(74, 83))
            .boxed()
            .collect(Collectors.toUnmodifiableSet());

    /**
     * Закрытый конструктор: класс содержит только статические методы.
     */
    private LoopLimits() {
    }

    /**
     * Вычисляет теоретический максимум элементарных петель в графе из n вершин.
     *
     * @param vertexCount количество вершин n ≥ 1
     * @return Σ C(n, k)·(k − 1)! по k от 1 до n
     */
    public static BigInteger theoreticalMaxLoops(int vertexCount) {
        return IntStream.rangeClosed(1, vertexCount)
                .mapToObj(k -> fallingFactorial(vertexCount, k).divide(BigInteger.valueOf(k)))
                .reduce(BigInteger.ZERO, BigInteger::add);
    }

    /**
     * Возвращает наибольшее допустимое количество петель для заданного числа вершин.
     *
     * @param vertexCount количество вершин
     * @return меньшее из {@link #MAX_LOOPS} и теоретического максимума
     */
    public static int maxLoopsFor(int vertexCount) {
        BigInteger theoretical = theoreticalMaxLoops(vertexCount);
        return theoretical.min(BigInteger.valueOf(MAX_LOOPS)).intValueExact();
    }

    /**
     * Проверяет, существует ли граф с заданными числами вершин и петель
     * в пределах допустимого диапазона.
     *
     * @param vertexCount количество вершин
     * @param loopCount   количество петель, не больше {@link #maxLoopsFor(int)}
     * @return {@code false}, если такого графа не существует
     */
    public static boolean isRealizable(int vertexCount, int loopCount) {
        return vertexCount != VERTICES_WITH_GAPS || !UNREALIZABLE_FOR_FIVE.contains(loopCount);
    }

    /**
     * Вычисляет убывающий факториал n·(n − 1)·…·(n − k + 1).
     *
     * @param n верхнее значение
     * @param k количество множителей
     * @return произведение k множителей
     */
    private static BigInteger fallingFactorial(int n, int k) {
        return IntStream.range(0, k)
                .mapToObj(i -> BigInteger.valueOf(n - i))
                .reduce(BigInteger.ONE, BigInteger::multiply);
    }
}
