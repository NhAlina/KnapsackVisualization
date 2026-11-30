package com.example.knapsackvisualization.controller;
import com.example.knapsackvisualization.logic.DPKnapsackAlgorithm;
import com.example.knapsackvisualization.model.Item;
import com.example.knapsackvisualization.model.KnapsackTask;
import com.example.knapsackvisualization.model.StepState;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
public class MainController {
    @FXML private TextField capacityField;
    @FXML private TextField itemCountField;
    @FXML private Label     validationLabel;
    @FXML private Button    solveButton;

    //Таблиця предметів
    @FXML private TableView<ItemRow>            itemsTable;
    @FXML private TableColumn<ItemRow, String>  nameColumn;
    @FXML private TableColumn<ItemRow, String>  weightColumn;
    @FXML private TableColumn<ItemRow, String>  valueColumn;

    //Матриця
    @FXML private GridPane   matrixGrid;
    @FXML private ScrollPane matrixScrollPane;

    //Анімація
    @FXML private Button startButton;
    @FXML private Button pauseButton;
    @FXML private Button stepButton;
    @FXML private Button resetButton;
    @FXML private Slider speedSlider;
    @FXML private Label  speedLabel;

    //Результати
    @FXML private Label              maxValueLabel;
    @FXML private ListView<String>   chosenItemsList;
    @FXML private Label              timeLabel;
    @FXML private Label              stepCountLabel;

    //Внутрішній стан
    private List<StepState>      steps;
    private int                  currentStepIndex;
    private Timeline             timeline;
    private KnapsackTask         currentTask;
    private DPKnapsackAlgorithm  algorithm;

    private int           matrixRows;
    private int           matrixCols;
    private StackPane[][] cellPanes;

    private final ObservableList<ItemRow> itemRows =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        algorithm = new DPKnapsackAlgorithm();
        setupTable();
        setupSpeedSlider();
        solveButton.disableProperty().bind(
                capacityField.textProperty().isEmpty()
                        .or(itemCountField.textProperty().isEmpty())
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Налаштування TableView
    // ─────────────────────────────────────────────────────────────────────────
    private void setupTable() {
        itemsTable.setEditable(true);
        itemsTable.setItems(itemRows);

        nameColumn.setCellValueFactory(
                data -> data.getValue().nameProperty());
        weightColumn.setCellValueFactory(
                data -> data.getValue().weightProperty());
        valueColumn.setCellValueFactory(
                data -> data.getValue().valueProperty());

        nameColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        weightColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        valueColumn.setCellFactory(TextFieldTableCell.forTableColumn());

        nameColumn.setOnEditCommit(
                e -> e.getRowValue().setName(e.getNewValue()));
        weightColumn.setOnEditCommit(
                e -> e.getRowValue().setWeight(e.getNewValue()));
        valueColumn.setOnEditCommit(
                e -> e.getRowValue().setValue(e.getNewValue()));
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Налаштування повзунка швидкості
    // ─────────────────────────────────────────────────────────────────────────
    private void setupSpeedSlider() {
        speedSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            speedLabel.setText((int) newVal.doubleValue() + " мс");
            if (timeline != null &&
                    timeline.getStatus() == Timeline.Status.RUNNING) {
                timeline.stop();
                startTimeline();
            }
        });
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Обробники кнопок (прив'язані через onAction у FXML)
    // ─────────────────────────────────────────────────────────────────────────
    @FXML
    private void onAddRow() {
        int n = itemRows.size() + 1;
        itemRows.add(new ItemRow("Предмет " + n, "1", "1"));
    }

    @FXML
    private void onRemoveRow() {
        ItemRow selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            itemRows.remove(selected);
        }
    }

    @FXML
    private void onRandomGenerate() {
        clearValidation();
        int n;
        try {
            n = Integer.parseInt(itemCountField.getText().trim());
            if (n <= 0 || n > 50)
                throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showError("Кількість предметів: ціле число від 1 до 50");
            return;
        }

        Random rnd = new Random();
        itemRows.clear();
        for (int i = 1; i <= n; i++) {
            int w = rnd.nextInt(9)  + 1;  // 1..9
            int v = rnd.nextInt(49) + 1;  // 1..49
            itemRows.add(new ItemRow(
                    "Предмет " + i,
                    String.valueOf(w),
                    String.valueOf(v)
            ));
        }
    }

    @FXML
    private void onSolve() {
        clearValidation();
        stopAnimation();

        int capacity;
        try {
            capacity = Integer.parseInt(capacityField.getText().trim());
            if (capacity <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showError("Місткість W: ціле додатне число (> 0)");
            return;
        }

        if (capacity > 500) {
            showError("Місткість W ≤ 500");
            return;
        }

        List<Item> items = new ArrayList<>();
        for (int i = 0; i < itemRows.size(); i++) {
            ItemRow row = itemRows.get(i);
            int w, v;

            try {
                w = Integer.parseInt(row.getWeight().trim());
                if (w <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                showError("Рядок " + (i + 1) + ": вага — ціле додатне число");
                return;
            }

            try {
                v = Integer.parseInt(row.getValue().trim());
                if (v <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                showError("Рядок " + (i + 1) + ": вартість — ціле додатне число");
                return;
            }

            String name = row.getName().trim().isEmpty()
                    ? "Предмет " + (i + 1)
                    : row.getName().trim();
            items.add(new Item(name, w, v));
        }

        if (items.isEmpty()) {
            showError("Додайте хоча б один предмет");
            return;
        }

        // ── Запуск алгоритму ──────────────────────────────────────────────────
        try {
            currentTask = new KnapsackTask(capacity, items);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return;
        }
        steps = algorithm.solve(currentTask);
        currentStepIndex = 0;

        matrixRows = currentTask.getItemCount() + 1; // n+1 рядків
        matrixCols = currentTask.getCapacity()  + 1; // W+1 стовпців

        buildMatrixGrid();
        showFinalResults();

        startButton.setDisable(false);
        pauseButton.setDisable(true);
        stepButton.setDisable(false);
        resetButton.setDisable(false);

        stepCountLabel.setText("0 / " + steps.size());
        timeLabel.setText(algorithm.getComputationTimeMs() + " мс");
    }

    @FXML private void onStart() {
        startTimeline();
        startButton.setDisable(true);
        pauseButton.setDisable(false);
    }

    @FXML private void onPause() {
        if (timeline != null) timeline.pause();
        startButton.setDisable(false);
        pauseButton.setDisable(true);
    }

    @FXML private void onStep() {
        if (timeline != null) timeline.pause();
        pauseButton.setDisable(true);
        startButton.setDisable(false);
        advanceOneStep();
    }

    @FXML private void onReset() {
        stopAnimation();
        currentStepIndex = 0;
        buildMatrixGrid(); // перебудовуємо чисту сітку
        stepCountLabel.setText("0 / " + steps.size());
        startButton.setDisable(false);
        pauseButton.setDisable(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Анімація
    // ─────────────────────────────────────────────────────────────────────────
    private void startTimeline() {
        double ms = speedSlider.getValue();

        timeline = new Timeline(
                new KeyFrame(Duration.millis(ms), event -> advanceOneStep())
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void advanceOneStep() {
        if (steps == null || currentStepIndex >= steps.size()) {
            stopAnimation();
            startButton.setDisable(true); // анімацію завершено
            return;
        }

        StepState step = steps.get(currentStepIndex);
        highlightStep(step);
        currentStepIndex++;
        stepCountLabel.setText(currentStepIndex + " / " + steps.size());
    }

    private void stopAnimation() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
        if (steps != null) {
            startButton.setDisable(false);
        }
        pauseButton.setDisable(true);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Побудова матриці (GridPane)
    // ─────────────────────────────────────────────────────────────────────────
    private void buildMatrixGrid() {
        matrixGrid.getChildren().clear();
        matrixGrid.getColumnConstraints().clear();
        matrixGrid.getRowConstraints().clear();

        cellPanes = new StackPane[matrixRows][matrixCols];
        final int CELL = 44; // розмір однієї комірки в пікселях

        //Кутовий заголовок
        matrixGrid.add(makeHeaderCell("i \\ w"), 0, 0);

        //Заголовки стовпців
        for (int w = 0; w < matrixCols; w++) {
            matrixGrid.add(makeHeaderCell(String.valueOf(w)), w + 1, 0);
        }

        //Рядки матриці
        List<Item> items = currentTask.getItsItems();

        for (int i = 0; i < matrixRows; i++) {
            String rowLabel = (i == 0)
                    ? "0 (база)"
                    : i + ": " + items.get(i - 1).getName();
            matrixGrid.add(makeHeaderCell(rowLabel), 0, i + 1);

            for (int w = 0; w < matrixCols; w++) {
                StackPane pane = makeDataCell("0");
                cellPanes[i][w] = pane;
                matrixGrid.add(pane, w + 1, i + 1);
            }
        }

        //Обмеження розмірів
        ColumnConstraints labelCol = new ColumnConstraints(110);
        matrixGrid.getColumnConstraints().add(labelCol);
        for (int c = 0; c < matrixCols; c++) {
            matrixGrid.getColumnConstraints().add(new ColumnConstraints(CELL));
        }
        RowConstraints labelRow = new RowConstraints(CELL);
        matrixGrid.getRowConstraints().add(labelRow);
        for (int r = 0; r < matrixRows; r++) {
            matrixGrid.getRowConstraints().add(new RowConstraints(CELL));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Підсвічування кроку
    // ─────────────────────────────────────────────────────────────────────────
    private void highlightStep(StepState step) {
        int si = step.getI();
        int sw = step.getW();
        int[][] matrix = step.getMatrixSnapshot();

        int itemWeight = currentTask.getItsItems().get(si - 1).getWeight();

        for (int i = 0; i < matrixRows; i++) {
            for (int w = 0; w < matrixCols; w++) {
                // Оновлюємо числове значення в комірці
                Label lbl = (Label) cellPanes[i][w].getChildren().get(0);
                lbl.setText(String.valueOf(matrix[i][w]));

                boolean isCurrent = (i == si && w == sw);
                boolean isAbove   = (i == si - 1 && w == sw);
                boolean isSource  = step.isItemTaken()
                        && (i == si - 1)
                        && (sw >= itemWeight)
                        && (w  == sw - itemWeight);
                boolean isDone    = (i < si)
                        || (i == si && w < sw);

                if (isCurrent) {
                    setCellColor(cellPanes[i][w], "#FFD700");
                } else if (isAbove || isSource) {
                    setCellColor(cellPanes[i][w], "#90EE90");
                } else if (isDone) {
                    setCellColor(cellPanes[i][w], "#ADD8E6");
                } else {
                    setCellColor(cellPanes[i][w], "#FFFFFF");
                }
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Відображення фінальних результатів
    // ─────────────────────────────────────────────────────────────────────────
    private void showFinalResults() {
        if (steps == null || steps.isEmpty()) return;
        int[][] finalMatrix = steps.get(steps.size() - 1).getMatrixSnapshot();
        int maxVal = finalMatrix[matrixRows - 1][matrixCols - 1];
        maxValueLabel.setText(String.valueOf(maxVal));

        List<Integer> chosenIdx = algorithm.traceback(currentTask, finalMatrix);
        List<Item>    items     = currentTask.getItsItems();

        ObservableList<String> resultList = FXCollections.observableArrayList();
        for (int idx : chosenIdx) {
            resultList.add(items.get(idx).toString());
        }
        chosenItemsList.setItems(resultList);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Допоміжні фабричні методи для комірок
    // ─────────────────────────────────────────────────────────────────────────
    private StackPane makeDataCell(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Monospace", FontWeight.NORMAL, 12));
        StackPane pane = new StackPane(label);
        pane.setStyle("-fx-background-color: white;" +
                "-fx-border-color: #cccccc;" +
                "-fx-border-width: 1;");
        return pane;
    }

    private StackPane makeHeaderCell(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 11));
        label.setWrapText(true);
        StackPane pane = new StackPane(label);
        pane.setStyle("-fx-background-color: #dce3ea;" +
                "-fx-border-color: #999999;" +
                "-fx-border-width: 1;");
        return pane;
    }

    private void setCellColor(StackPane pane, String hex) {
        pane.setStyle("-fx-background-color: " + hex + ";" +
                "-fx-border-color: #cccccc;" +
                "-fx-border-width: 1;");
    }

    private void showError(String msg)  { validationLabel.setText("⚠  " + msg); }
    private void clearValidation()      { validationLabel.setText(""); }

    // ─────────────────────────────────────────────────────────────────────────
    //  Внутрішній клас: модель рядка таблиці введення
    // ─────────────────────────────────────────────────────────────────────────
    public static class ItemRow {
        private final SimpleStringProperty name;
        private final SimpleStringProperty weight;
        private final SimpleStringProperty value;

        public ItemRow(String name, String weight, String value) {
            this.name   = new SimpleStringProperty(name);
            this.weight = new SimpleStringProperty(weight);
            this.value  = new SimpleStringProperty(value);
        }

        public SimpleStringProperty nameProperty()   { return name;   }
        public SimpleStringProperty weightProperty() { return weight; }
        public SimpleStringProperty valueProperty()  { return value;  }

        public String getName()   { return name.get();   }
        public String getWeight() { return weight.get(); }
        public String getValue()  { return value.get();  }

        public void setName(String v)   { name.set(v);   }
        public void setWeight(String v) { weight.set(v); }
        public void setValue(String v)  { value.set(v);  }
    }
}