package ru.sut.loopcounter.ui;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import ru.sut.loopcounter.service.LoopLimits;

/**
 * Форма параметров генерации: число вершин, число петель, начальное значение
 * и кнопки «Сгенерировать граф» и «Рассчитать петли».
 */
public final class ParameterForm {

    /** Отступ между элементами формы. */
    private static final double GAP = 8;

    /** Корневой контейнер формы. */
    private final GridPane grid = new GridPane();

    /** Поле количества вершин. */
    private final TextField verticesField = new TextField("8");

    /** Поле количества петель. */
    private final TextField loopsField = new TextField("6");

    /** Поле начального значения генератора. */
    private final TextField seedField = new TextField();

    /** Подсказка о допустимом диапазоне петель. */
    private final Label loopsHint = new Label();

    /** Кнопка генерации графа. */
    private final Button generateButton = new Button("Сгенерировать граф");

    /** Кнопка расчёта петель. */
    private final Button calculateButton = new Button("Рассчитать петли");

    /** Индикатор выполнения фоновой операции. */
    private final ProgressIndicator progress = new ProgressIndicator();

    /**
     * Создаёт форму и размещает элементы.
     */
    public ParameterForm() {
        configureFields();
        layoutControls();
        updateLoopsHint();
        verticesField.textProperty().addListener((observable, oldText, newText) -> updateLoopsHint());
    }

    /**
     * Возвращает корневой узел формы для размещения в окне.
     *
     * @return узел формы
     */
    public Node getView() {
        return grid;
    }

    /**
     * Задаёт действие кнопки «Сгенерировать граф».
     *
     * @param action действие
     */
    public void setOnGenerate(Runnable action) {
        generateButton.setOnAction(event -> action.run());
    }

    /**
     * Задаёт действие кнопки «Рассчитать петли».
     *
     * @param action действие
     */
    public void setOnCalculate(Runnable action) {
        calculateButton.setOnAction(event -> action.run());
    }

    /**
     * Возвращает текст поля количества вершин.
     *
     * @return введённый текст
     */
    public String verticesText() {
        return verticesField.getText();
    }

    /**
     * Возвращает текст поля количества петель.
     *
     * @return введённый текст
     */
    public String loopsText() {
        return loopsField.getText();
    }

    /**
     * Возвращает текст поля начального значения.
     *
     * @return введённый текст
     */
    public String seedText() {
        return seedField.getText();
    }

    /**
     * Показывает использованное начальное значение, чтобы граф можно было повторить.
     *
     * @param seed начальное значение
     */
    public void showSeed(long seed) {
        seedField.setText(Long.toString(seed));
    }

    /**
     * Блокирует форму на время фоновой операции.
     *
     * @param busy {@code true}, пока операция выполняется
     * @param graphReady {@code true}, если граф уже построен
     */
    public void setBusy(boolean busy, boolean graphReady) {
        progress.setVisible(busy);
        generateButton.setDisable(busy);
        calculateButton.setDisable(busy || !graphReady);
        verticesField.setDisable(busy);
        loopsField.setDisable(busy);
        seedField.setDisable(busy);
    }

    /**
     * Настраивает подсказки полей и начальное состояние кнопок.
     */
    private void configureFields() {
        verticesField.setPromptText(LoopLimits.MIN_VERTICES + "–" + LoopLimits.MAX_VERTICES);
        seedField.setPromptText("пусто — случайно");
        progress.setVisible(false);
        progress.setPrefSize(24, 24);
        calculateButton.setDisable(true);
        generateButton.setDefaultButton(true);
    }

    /**
     * Размещает элементы формы по сетке.
     */
    private void layoutControls() {
        grid.setHgap(GAP);
        grid.setVgap(GAP);
        grid.setPadding(new Insets(GAP * 2));
        grid.addRow(0, new Label("Количество вершин:"), verticesField);
        grid.addRow(1, new Label("Количество петель:"), loopsField);
        grid.add(loopsHint, 1, 2);
        grid.addRow(3, new Label("Начальное значение (seed):"), seedField);
        grid.addRow(4, generateButton, calculateButton);
        grid.add(progress, 1, 5);
    }

    /**
     * Обновляет подсказку с допустимым количеством петель для введённого числа вершин.
     */
    private void updateLoopsHint() {
        try {
            int vertices = Integer.parseInt(verticesField.getText().strip());
            if (vertices >= LoopLimits.MIN_VERTICES && vertices <= LoopLimits.MAX_VERTICES) {
                loopsHint.setText("допустимо петель: " + LoopLimits.MIN_LOOPS + "–"
                        + LoopLimits.maxLoopsFor(vertices));
                return;
            }
        } catch (NumberFormatException exception) {
            // Подсказка ниже сообщает о неверном числе вершин; ошибка ввода
            // будет показана полностью при нажатии кнопки.
        }
        loopsHint.setText("вершин должно быть " + LoopLimits.MIN_VERTICES + "–" + LoopLimits.MAX_VERTICES);
    }
}
