package ru.sut.loopcounter.service;

import java.util.concurrent.ThreadLocalRandom;

import ru.sut.loopcounter.model.GraphParameters;

/**
 * Разбор и проверка параметров, введённых пользователем.
 *
 * <p>Все значения приходят строками из формы или командной строки. Строка
 * обрезается, длина ограничивается, затем выполняется разбор целого числа
 * и проверка диапазона. Допустимое число петель зависит от числа вершин.</p>
 */
public final class ParameterValidator {

    /** Наибольшая длина вводимой строки — защита от заведомо некорректного ввода. */
    static final int MAX_INPUT_LENGTH = 20;

    /**
     * Создаёт объект проверки параметров.
     */
    public ParameterValidator() {
        // Дополнительная настройка не требуется.
    }

    /**
     * Разбирает и проверяет параметры генерации.
     *
     * @param verticesText текст поля «количество вершин»
     * @param loopsText    текст поля «количество петель»
     * @param seedText     текст поля «начальное значение»; пустое — случайное
     * @return проверенные параметры
     * @throws InvalidParametersException если хотя бы одно значение недопустимо
     */
    public GraphParameters parse(String verticesText, String loopsText, String seedText)
            throws InvalidParametersException {
        int vertices = parseInt(verticesText, "Количество вершин");
        checkRange(vertices, LoopLimits.MIN_VERTICES, LoopLimits.MAX_VERTICES, "Количество вершин");
        int loops = parseInt(loopsText, "Количество петель");
        checkRange(loops, LoopLimits.MIN_LOOPS, LoopLimits.maxLoopsFor(vertices),
                "Количество петель при " + vertices + " вершинах");
        checkRealizable(vertices, loops);
        return new GraphParameters(vertices, loops, parseSeed(seedText));
    }

    /**
     * Разбирает целое число.
     *
     * @param text      исходная строка
     * @param fieldName название поля для сообщения об ошибке
     * @return число
     * @throws InvalidParametersException если строка пуста, слишком длинна или не число
     */
    private int parseInt(String text, String fieldName) throws InvalidParametersException {
        String value = normalize(text, fieldName);
        if (value.isEmpty()) {
            throw new InvalidParametersException(fieldName + ": значение не задано");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new InvalidParametersException(fieldName + ": «" + value + "» не является целым числом");
        }
    }

    /**
     * Разбирает начальное значение генератора; пустая строка означает случайное значение.
     *
     * @param text исходная строка
     * @return начальное значение
     * @throws InvalidParametersException если строка не пуста и не является числом
     */
    private long parseSeed(String text) throws InvalidParametersException {
        String value = normalize(text, "Начальное значение");
        if (value.isEmpty()) {
            return ThreadLocalRandom.current().nextLong(1, Integer.MAX_VALUE);
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            throw new InvalidParametersException("Начальное значение: «" + value
                    + "» не является целым числом");
        }
    }

    /**
     * Обрезает пробелы и проверяет длину строки.
     *
     * @param text      исходная строка, может быть {@code null}
     * @param fieldName название поля
     * @return обрезанная строка
     * @throws InvalidParametersException если строка длиннее допустимого
     */
    private String normalize(String text, String fieldName) throws InvalidParametersException {
        String value = text == null ? "" : text.strip();
        if (value.length() > MAX_INPUT_LENGTH) {
            throw new InvalidParametersException(fieldName + ": слишком длинное значение");
        }
        return value;
    }

    /**
     * Отклоняет сочетания, для которых графа не существует.
     *
     * @param vertices количество вершин
     * @param loops    количество петель
     * @throws InvalidParametersException если граф с такими параметрами невозможен
     */
    private void checkRealizable(int vertices, int loops) throws InvalidParametersException {
        if (!LoopLimits.isRealizable(vertices, loops)) {
            throw new InvalidParametersException("Графа из " + vertices + " вершин ровно с " + loops
                    + " петлями не существует (для 5 вершин недостижимы 63–67 и 74–83 петли)");
        }
    }

    /**
     * Проверяет, что значение лежит в отрезке.
     *
     * @param value     значение
     * @param min       нижняя граница
     * @param max       верхняя граница
     * @param fieldName название поля
     * @throws InvalidParametersException если значение вне отрезка
     */
    private void checkRange(int value, int min, int max, String fieldName)
            throws InvalidParametersException {
        if (value < min || value > max) {
            throw new InvalidParametersException(fieldName + ": допустимо от " + min
                    + " до " + max + ", введено " + value);
        }
    }
}
