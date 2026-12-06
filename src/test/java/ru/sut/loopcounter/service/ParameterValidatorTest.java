package ru.sut.loopcounter.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.math.BigInteger;

import org.junit.Test;

import ru.sut.loopcounter.model.GraphParameters;

/**
 * Тесты проверки ввода и допустимых диапазонов.
 */
public class ParameterValidatorTest {

    /** Проверяемый объект. */
    private final ParameterValidator validator = new ParameterValidator();

    /**
     * Корректный ввод с пробелами разбирается.
     *
     * @throws InvalidParametersException не ожидается
     */
    @Test
    public void validInputIsParsed() throws InvalidParametersException {
        GraphParameters parameters = validator.parse(" 10 ", "25", "77");
        assertEquals(new GraphParameters(10, 25, 77), parameters);
    }

    /**
     * Пустое начальное значение заменяется случайным положительным числом.
     *
     * @throws InvalidParametersException не ожидается
     */
    @Test
    public void blankSeedBecomesRandom() throws InvalidParametersException {
        assertTrue(validator.parse("5", "3", "  ").seed() > 0);
    }

    /**
     * Нечисловое значение отклоняется.
     *
     * @throws InvalidParametersException ожидается
     */
    @Test(expected = InvalidParametersException.class)
    public void textIsRejected() throws InvalidParametersException {
        validator.parse("десять", "3", "");
    }

    /**
     * Дробное значение отклоняется.
     *
     * @throws InvalidParametersException ожидается
     */
    @Test(expected = InvalidParametersException.class)
    public void fractionIsRejected() throws InvalidParametersException {
        validator.parse("5", "2.5", "");
    }

    /**
     * Отрицательное число петель отклоняется.
     *
     * @throws InvalidParametersException ожидается
     */
    @Test(expected = InvalidParametersException.class)
    public void negativeLoopsAreRejected() throws InvalidParametersException {
        validator.parse("5", "-1", "");
    }

    /**
     * Ноль вершин отклоняется.
     *
     * @throws InvalidParametersException ожидается
     */
    @Test(expected = InvalidParametersException.class)
    public void zeroVerticesAreRejected() throws InvalidParametersException {
        validator.parse("0", "0", "");
    }

    /**
     * Больше петель, чем возможно для числа вершин, — ошибка (для 3 вершин максимум 8).
     *
     * @throws InvalidParametersException ожидается
     */
    @Test(expected = InvalidParametersException.class)
    public void tooManyLoopsForVerticesAreRejected() throws InvalidParametersException {
        validator.parse("3", "9", "");
    }

    /**
     * Недостижимое сочетание (5 вершин, 70 петель допустимо, 75 — нет) отклоняется.
     *
     * @throws InvalidParametersException ожидается
     */
    @Test(expected = InvalidParametersException.class)
    public void unrealizableCombinationIsRejected() throws InvalidParametersException {
        assertTrue(LoopLimits.isRealizable(5, 70));
        validator.parse("5", "75", "");
    }

    /**
     * Слишком длинная строка отклоняется до разбора.
     *
     * @throws InvalidParametersException ожидается
     */
    @Test(expected = InvalidParametersException.class)
    public void overlongInputIsRejected() throws InvalidParametersException {
        validator.parse("1".repeat(ParameterValidator.MAX_INPUT_LENGTH + 1), "1", "");
    }

    /**
     * Переполнение int отклоняется как нечисловое значение.
     *
     * @throws InvalidParametersException ожидается
     */
    @Test(expected = InvalidParametersException.class)
    public void overflowIsRejected() throws InvalidParametersException {
        validator.parse("99999999999", "1", "");
    }

    /**
     * Теоретический максимум петель: 1, 3, 8, 24, 89, 415 для n = 1…6.
     */
    @Test
    public void theoreticalMaximumMatchesFormula() {
        long[] expected = {1, 3, 8, 24, 89, 415};
        for (int n = 1; n <= expected.length; n++) {
            assertEquals(BigInteger.valueOf(expected[n - 1]), LoopLimits.theoreticalMaxLoops(n));
        }
        assertEquals(89, LoopLimits.maxLoopsFor(5));
        assertEquals(LoopLimits.MAX_LOOPS, LoopLimits.maxLoopsFor(6));
    }
}
