package ru.sut.loopcounter.ui;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import javafx.concurrent.Task;

/**
 * Запуск длительных операций вне потока JavaFX.
 *
 * <p>Генерация и расчёт выполняются в отдельном потоке-демоне, поэтому
 * окно остаётся отзывчивым. Обработчики результата и ошибки вызываются
 * уже в потоке JavaFX и могут менять элементы интерфейса.</p>
 */
public final class BackgroundExecutor {

    /** Однопоточный исполнитель: операции выполняются по очереди. */
    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "loop-counter-worker");
        thread.setDaemon(true);
        return thread;
    });

    /**
     * Создаёт исполнитель с одним фоновым потоком-демоном.
     */
    public BackgroundExecutor() {
        // Дополнительная настройка не требуется.
    }

    /**
     * Выполняет работу в фоне.
     *
     * @param work      вычисление
     * @param onSuccess обработчик результата (поток JavaFX)
     * @param onFailure обработчик исключения (поток JavaFX)
     * @param <T>       тип результата
     */
    public <T> void submit(Callable<T> work, Consumer<T> onSuccess, Consumer<Throwable> onFailure) {
        Task<T> task = new Task<>() {
            /**
             * Выполняет переданное вычисление в фоновом потоке.
             *
             * @return результат вычисления
             * @throws Exception исключение вычисления
             */
            @Override
            protected T call() throws Exception {
                return work.call();
            }
        };
        task.setOnSucceeded(event -> onSuccess.accept(task.getValue()));
        task.setOnFailed(event -> onFailure.accept(task.getException()));
        executor.submit(task);
    }

    /**
     * Останавливает исполнитель.
     */
    public void shutdown() {
        executor.shutdownNow();
    }
}
