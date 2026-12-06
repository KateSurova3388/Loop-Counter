package ru.sut.loopcounter;

import java.util.Arrays;

import javafx.application.Application;
import ru.sut.loopcounter.cli.BenchmarkRunner;
import ru.sut.loopcounter.cli.ConsoleRunner;
import ru.sut.loopcounter.ui.LoopCounterApp;

/**
 * Точка входа приложения.
 *
 * <p>Класс не наследует {@link Application}: так JavaFX корректно
 * запускается из «толстого» JAR без настройки модулей. Без аргументов
 * открывается графический интерфейс, с ключом {@code --cli} — консольный
 * расчёт, с ключом {@code --bench} — серия замеров.</p>
 */
public final class Launcher {

    /** Ключ консольного режима. */
    private static final String CLI_KEY = "--cli";

    /** Ключ серии замеров. */
    private static final String BENCH_KEY = "--bench";

    /**
     * Закрытый конструктор: экземпляры не создаются.
     */
    private Launcher() {
    }

    /**
     * Выбирает режим работы по первому аргументу.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        if (args.length > 0 && CLI_KEY.equals(args[0])) {
            String[] rest = Arrays.copyOfRange(args, 1, args.length);
            System.exit(new ConsoleRunner(System.out).run(rest));
        } else if (args.length > 0 && BENCH_KEY.equals(args[0])) {
            System.exit(new BenchmarkRunner(System.out).run());
        } else {
            Application.launch(LoopCounterApp.class, args);
        }
    }
}
