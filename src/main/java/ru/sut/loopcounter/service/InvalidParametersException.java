package ru.sut.loopcounter.service;

/**
 * Ошибка ввода: значение параметра не является целым числом или вне допустимого диапазона.
 */
public class InvalidParametersException extends Exception {

    /** Версия сериализации. */
    private static final long serialVersionUID = 1L;

    /**
     * Создаёт исключение с сообщением для пользователя.
     *
     * @param message описание ошибки
     */
    public InvalidParametersException(String message) {
        super(message);
    }
}
