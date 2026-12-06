package ru.sut.loopcounter.ui;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import ru.sut.loopcounter.model.CalculationReport;
import ru.sut.loopcounter.model.MasonResult;
import ru.sut.loopcounter.service.ResultFormatter;

/**
 * Окно результата: количество петель, структура Δ, контроль и длительность расчёта.
 */
public final class ResultWindow {

    /** Наибольшее количество петель в списке окна. */
    private static final int MAX_LISTED_LOOPS = 500;

    /** Отступ между элементами. */
    private static final double GAP = 8;

    /** Форматирование значений. */
    private final ResultFormatter formatter = new ResultFormatter();

    /**
     * Создаёт окно результата; само окно открывается методом show.
     */
    public ResultWindow() {
        // Дополнительная настройка не требуется.
    }

    /**
     * Открывает окно результата.
     *
     * @param owner  окно-владелец
     * @param report отчёт о расчёте
     */
    public void show(Window owner, CalculationReport report) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.setTitle("Результат расчёта");
        Button closeButton = new Button("Закрыть");
        closeButton.setOnAction(event -> stage.close());
        VBox root = new VBox(GAP, buildSummary(report), new Label("Найденные петли:"),
                buildLoopList(report.result()), closeButton);
        root.setPadding(new Insets(GAP * 2));
        stage.setScene(new Scene(root, 520, 520));
        stage.show();
    }

    /**
     * Строит таблицу итоговых значений.
     *
     * @param report отчёт о расчёте
     * @return сетка «название — значение»
     */
    private GridPane buildSummary(CalculationReport report) {
        MasonResult result = report.result();
        GridPane grid = new GridPane();
        grid.setHgap(GAP);
        grid.setVgap(GAP / 2);
        addRow(grid, 0, "Вершин / рёбер:", report.vertexCount() + " / " + report.edgeCount());
        addRow(grid, 1, "Количество замкнутых петель:", Long.toString(result.loopCount()));
        addRow(grid, 2, "Структура Δ:", result.describeDeterminant());
        addRow(grid, 3, "Наборы некасающихся петель:", formatter.joinOrders(result));
        addRow(grid, 4, "Δ по Мейсону:", String.format(Locale.ROOT, "%.10f", result.determinant()));
        addRow(grid, 5, "Контроль det(I − A):", String.format(Locale.ROOT, "%.10f — %s",
                report.checkDeterminant(), report.isDeterminantConfirmed() ? "совпадает" : "не совпадает"));
        addRow(grid, 6, "Длительность расчёта:", formatter.formatDuration(report.durationNanos()));
        return grid;
    }

    /**
     * Добавляет строку «название — значение» в сетку.
     *
     * @param grid  сетка
     * @param row   номер строки
     * @param name  название
     * @param value значение
     */
    private void addRow(GridPane grid, int row, String name, String value) {
        Label valueLabel = new Label(value);
        valueLabel.setWrapText(true);
        grid.addRow(row, new Label(name), valueLabel);
    }

    /**
     * Строит список найденных петель.
     *
     * @param result результат расчёта
     * @return список с текстовыми записями петель
     */
    private ListView<String> buildLoopList(MasonResult result) {
        List<String> lines = result.loops().stream()
                .limit(MAX_LISTED_LOOPS)
                .map(loop -> loop.describe() + String.format(Locale.ROOT, "   (L = %.4f)", loop.gain()))
                .collect(Collectors.toList());
        return new ListView<>(FXCollections.observableArrayList(lines));
    }
}
