package ru.sut.loopcounter.ui;

import javafx.scene.control.Alert;
import javafx.stage.Window;

/**
 * Стандартные диалоговые окна приложения.
 */
public final class Dialogs {

    /**
     * Закрытый конструктор: класс содержит только статические методы.
     */
    private Dialogs() {
    }

    /**
     * Показывает окно с сообщением об ошибке.
     *
     * @param owner   окно-владелец
     * @param title   заголовок
     * @param message текст сообщения
     */
    public static void showError(Window owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
