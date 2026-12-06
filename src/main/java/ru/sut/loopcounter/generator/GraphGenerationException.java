package ru.sut.loopcounter.generator;

/**
 * Ошибка генерации: за отведённое число попыток не удалось построить граф
 * с требуемым количеством петель.
 */
public class GraphGenerationException extends RuntimeException {

    /** Версия сериализации. */
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение с сообщением для пользователя.
     *
     * @param message описание причины
     */
    public GraphGenerationException(String message) {
        super(message);
    }
}
