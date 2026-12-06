package ru.sut.loopcounter.algorithm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import ru.sut.loopcounter.model.Loop;

/**
 * Вычисление определителя графа по формуле Мейсона.
 *
 * <p>Определитель имеет вид Δ = 1 − ΣLᵢ + ΣLᵢLⱼ − ΣLᵢLⱼLₖ + …, где во
 * второй и следующих суммах участвуют только попарно некасающиеся петли.
 * Класс одновременно считает количество слагаемых каждого порядка и
 * численное значение Δ.</p>
 *
 * <p>Наборы некасающихся петель не перебираются явно: используется
 * рекурсия по наименьшей свободной вершине с запоминанием результатов
 * для каждого множества свободных вершин. Наименьшая вершина либо не
 * покрыта ни одной петлёй набора, либо покрыта ровно одной петлёй,
 * поэтому каждый набор учитывается ровно один раз.</p>
 */
public final class MasonDeterminant {

    /**
     * Создаёт объект расчёта определителя; состояние хранится в каждом вычислении отдельно.
     */
    public MasonDeterminant() {
        // Дополнительная настройка не требуется.
    }

    /**
     * Строит суммы по наборам некасающихся петель.
     *
     * @param vertexCount количество вершин графа
     * @param loops       петли графа
     * @return количества и суммы передач наборов каждого порядка
     */
    public NonTouchingSums compute(int vertexCount, List<Loop> loops) {
        return new Computation(vertexCount, loops).sumsFor(fullMask(vertexCount));
    }

    /**
     * Возвращает маску, в которой установлены биты всех вершин.
     *
     * @param vertexCount количество вершин
     * @return битовая маска множества всех вершин
     */
    private static long fullMask(int vertexCount) {
        return vertexCount == Long.SIZE ? -1L : (1L << vertexCount) - 1;
    }

    /**
     * Суммы по наборам попарно некасающихся петель, сгруппированные по размеру набора.
     *
     * <p>{@code counts[k]} — количество наборов из k петель,
     * {@code gainSums[k]} — сумма произведений передач петель этих наборов.</p>
     */
    public static final class NonTouchingSums {

        /** Количество наборов по размеру. */
        private final long[] counts;

        /** Сумма произведений передач по размеру набора. */
        private final double[] gainSums;

        /**
         * Создаёт нулевые суммы.
         *
         * @param maxOrder наибольший возможный размер набора
         */
        private NonTouchingSums(int maxOrder) {
            this.counts = new long[maxOrder + 1];
            this.gainSums = new double[maxOrder + 1];
        }

        /**
         * Создаёт суммы для пустого множества вершин: только пустой набор.
         *
         * @param maxOrder наибольший возможный размер набора
         * @return суммы с единственным пустым набором
         */
        private static NonTouchingSums emptySet(int maxOrder) {
            NonTouchingSums sums = new NonTouchingSums(maxOrder);
            sums.counts[0] = 1;
            sums.gainSums[0] = 1.0;
            return sums;
        }

        /**
         * Прибавляет суммы другого подмножества без изменения порядка.
         *
         * @param other прибавляемые суммы
         */
        private void add(NonTouchingSums other) {
            IntStream.range(0, counts.length).forEach(k -> {
                counts[k] += other.counts[k];
                gainSums[k] += other.gainSums[k];
            });
        }

        /**
         * Прибавляет суммы подмножества, дополнив каждый набор ещё одной петлёй.
         *
         * @param other    суммы для вершин, не занятых петлёй
         * @param loopGain передача добавляемой петли
         */
        private void addWithLoop(NonTouchingSums other, double loopGain) {
            IntStream.range(0, counts.length - 1).forEach(k -> {
                counts[k + 1] += other.counts[k];
                gainSums[k + 1] += loopGain * other.gainSums[k];
            });
        }

        /**
         * Возвращает копию количеств наборов.
         *
         * @return массив, где индекс — размер набора
         */
        public long[] counts() {
            return counts.clone();
        }

        /**
         * Вычисляет значение определителя Δ = Σ (−1)^k · gainSums[k].
         *
         * @return численное значение определителя графа
         */
        public double determinant() {
            return IntStream.range(0, gainSums.length)
                    .mapToDouble(k -> (k % 2 == 0 ? 1.0 : -1.0) * gainSums[k])
                    .sum();
        }
    }

    /**
     * Одно вычисление с таблицей запомненных результатов.
     */
    private static final class Computation {

        /** Петли, сгруппированные по наименьшей вершине каждой петли. */
        private final List<List<Loop>> loopsByVertex;

        /** Наибольший возможный размер набора некасающихся петель. */
        private final int maxOrder;

        /** Запомненные суммы для множеств свободных вершин. */
        private final Map<Long, NonTouchingSums> memo = new HashMap<>();

        /**
         * Распределяет петли по их наименьшим вершинам. Если наименьшая свободная
         * вершина v покрыта петлёй, целиком лежащей в свободном множестве,
         * то v — наименьшая вершина этой петли, поэтому других петель проверять не нужно.
         *
         * @param vertexCount количество вершин
         * @param loops       петли графа
         */
        private Computation(int vertexCount, List<Loop> loops) {
            this.maxOrder = vertexCount;
            this.loopsByVertex = new ArrayList<>();
            IntStream.range(0, vertexCount).forEach(vertex -> loopsByVertex.add(
                    loops.stream()
                            .filter(loop -> Long.numberOfTrailingZeros(loop.vertexMask()) == vertex)
                            .collect(Collectors.toList())));
        }

        /**
         * Возвращает суммы по наборам петель, целиком лежащих в множестве вершин.
         *
         * @param freeMask маска свободных вершин
         * @return суммы для этого множества
         */
        private NonTouchingSums sumsFor(long freeMask) {
            if (freeMask == 0) {
                return NonTouchingSums.emptySet(maxOrder);
            }
            NonTouchingSums cached = memo.get(freeMask);
            if (cached != null) {
                return cached;
            }
            NonTouchingSums sums = combine(freeMask);
            memo.put(freeMask, sums);
            return sums;
        }

        /**
         * Объединяет два случая для наименьшей свободной вершины: она не покрыта
         * петлёй или покрыта одной из подходящих петель.
         *
         * @param freeMask маска свободных вершин
         * @return суммы для этого множества
         */
        private NonTouchingSums combine(long freeMask) {
            int lowest = Long.numberOfTrailingZeros(freeMask);
            NonTouchingSums sums = new NonTouchingSums(maxOrder);
            sums.add(sumsFor(freeMask & ~(1L << lowest)));
            loopsByVertex.get(lowest).stream()
                    .filter(loop -> (loop.vertexMask() & ~freeMask) == 0)
                    .forEach(loop -> sums.addWithLoop(
                            sumsFor(freeMask & ~loop.vertexMask()), loop.gain()));
            return sums;
        }
    }
}
