package ru.sut.loopcounter.ui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * JavaFX-приложение: создаёт главное окно и перехватывает необработанные исключения.
 */
public final class LoopCounterApp extends Application {

    /** Журнал событий. */
    private static final Logger LOG = LogManager.getLogger(LoopCounterApp.class);

    /** Фоновый исполнитель длительных операций. */
    private final BackgroundExecutor executor = new BackgroundExecutor();

    /** Главное окно. */
    private MainWindow mainWindow;

    /**
     * Создаёт приложение; вызывается платформой JavaFX.
     */
    public LoopCounterApp() {
        // Дополнительная настройка не требуется.
    }

    /**
     * Открывает главное окно.
     *
     * @param stage основная сцена, созданная JavaFX
     */
    @Override
    public void start(Stage stage) {
        installUncaughtExceptionHandler(stage);
        mainWindow = new MainWindow(stage, executor);
        mainWindow.show();
        LOG.info("Графический интерфейс запущен");
    }

    /**
     * Останавливает фоновый исполнитель при закрытии приложения.
     */
    @Override
    public void stop() {
        executor.shutdown();
        LOG.info("Приложение закрыто");
    }

    /**
     * Перехватывает необработанные исключения: записывает их в журнал и
     * показывает сообщение вместо аварийного завершения.
     *
     * @param stage окно-владелец сообщения
     */
    private void installUncaughtExceptionHandler(Stage stage) {
        Thread.setDefaultUncaughtExceptionHandler((thread, exception) -> {
            LOG.error("Необработанное исключение в потоке {}", thread.getName(), exception);
            Platform.runLater(() -> Dialogs.showError(stage, "Непредвиденная ошибка",
                    String.valueOf(exception.getMessage())));
        });
    }
}
