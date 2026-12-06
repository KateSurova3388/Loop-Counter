package ru.sut.loopcounter.service;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import ru.sut.loopcounter.model.CalculationReport;
import ru.sut.loopcounter.model.MasonResult;

/**
 * Форматирование результатов для вывода в окне и в консоли.
 * Один и тот же текст используют графический и консольный режимы.
 */
public final class ResultFormatter {

    /** Наносекунд в миллисекунде. */
    private static final double NANOS_PER_MILLI = 1_000_000.0;

    /**
     * Создаёт объект форматирования результатов.
     */
    public ResultFormatter() {
        // Дополнительная настройка не требуется.
    }

    /**
     * Форматирует длительность в миллисекундах и наносекундах.
     *
     * @param nanos длительность в наносекундах
     * @return строка вида «1,234 мс (1 234 000 нс)»
     */
    public String formatDuration(long nanos) {
        return String.format(Locale.forLanguageTag("ru"), "%.3f мс (%,d нс)",
                nanos / NANOS_PER_MILLI, nanos);
    }

    /**
     * Форматирует количества наборов некасающихся петель по порядкам.
     *
     * @param result результат расчёта
     * @return строки вида «порядок 2: 3 набора»
     */
    public List<String> formatOrders(MasonResult result) {
        return IntStream.rangeClosed(1, result.maxOrder())
                .mapToObj(order -> "порядок " + order + ": " + result.countOfOrder(order))
                .collect(Collectors.toList());
    }

    /**
     * Объединяет количества наборов по порядкам в одну строку.
     *
     * @param result результат расчёта
     * @return строка с порядками через «; » или «нет», если петель нет
     */
    public String joinOrders(MasonResult result) {
        List<String> orders = formatOrders(result);
        return orders.isEmpty() ? "нет" : String.join("; ", orders);
    }

    /**
     * Формирует текстовую сводку расчёта.
     *
     * @param report отчёт о расчёте
     * @return многострочный текст
     */
    public String summary(CalculationReport report) {
        MasonResult result = report.result();
        return String.join(System.lineSeparator(),
                "Вершин: " + report.vertexCount() + ", рёбер: " + report.edgeCount(),
                "Количество замкнутых петель: " + result.loopCount(),
                "Структура определителя: " + result.describeDeterminant(),
                "Наборы некасающихся петель: " + joinOrders(result),
                String.format(Locale.ROOT, "Δ по Мейсону = %.10f", result.determinant()),
                String.format(Locale.ROOT, "det(I − A)  = %.10f (%s)", report.checkDeterminant(),
                        report.isDeterminantConfirmed() ? "совпадает" : "НЕ совпадает"),
                "Длительность расчёта: " + formatDuration(report.durationNanos()));
    }
}
