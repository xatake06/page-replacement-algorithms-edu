package client;

import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import protocol.*;

import java.io.File;
import java.util.Arrays;
import java.util.List;

public class MainPanel {
    @FXML private ComboBox<String> algoBox;
    @FXML private TextField seqField;
    @FXML private TextField framesField;
    @FXML private Label extraLabel;
    @FXML private TextField extraField;
    @FXML private Button saveResultBtn;

    @FXML private TableView<StepSnapshot> resultTable;
    @FXML private TableColumn<StepSnapshot, String> stepCol;
    @FXML private TableColumn<StepSnapshot, String> pageCol;
    @FXML private TableColumn<StepSnapshot, String> framesCol;
    @FXML private TableColumn<StepSnapshot, String> faultCol;
    @FXML private Label statsLabel;

    @FXML private ListView<HistoryDB.HistoryRecord> historyList;

    private Client client;
    private HistoryDB historyDB;
    private final FileManager fileManager = new FileManager();
    private ReplacementResult lastResult;

    @FXML
    public void initialize() {
        algoBox.getItems().addAll("LRU", "Clock");
        algoBox.setValue("LRU");

        stepCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().stepCount())));
        pageCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().page())));
        framesCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().frames().toString()));
        faultCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().pageFault() ? "Промах (прерывание)" : "Попадание"));
    }

    public void initData(Client client, HistoryDB historyDB) {
        this.client = client;
        this.historyDB = historyDB;
        refreshHistory();
    }

    @FXML
    private void onAlgorithmChanged() {
        if ("LRU".equals(algoBox.getValue())) {
            extraLabel.setText("Начальный порядок вызовов (LRU):");
            extraField.setText("");
        } else {
            extraLabel.setText("Начальные биты обращения (0/1):");
            extraField.setText("0, 0, 0, 0, 0");
        }
    }

    @FXML
    private void onLoadFromFileClicked() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Загрузить исходные данные");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Текстовые файлы (*.txt)", "*.txt"));

        File file = chooser.showOpenDialog(seqField.getScene().getWindow());
        if (file == null) return;

        try {
            FileManager.InputData data = fileManager.loadInput(file);
            algoBox.setValue(data.algorithm());
            onAlgorithmChanged();
            seqField.setText(data.sequence());
            framesField.setText(data.frames());
            extraField.setText(data.extra());
        } catch (Exception ex) {
            showError("Не удалось загрузить файл: " + ex.getMessage());
        }
    }

    @FXML
    private void onSaveResultClicked() {
        if (lastResult == null) {
            showError("Сначала выполните расчёт.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Сохранить результат расчёта");
        chooser.setInitialFileName("result_" + lastResult.algorithmName().toLowerCase() + ".txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Текстовые файлы (*.txt)", "*.txt"));

        File file = chooser.showSaveDialog(resultTable.getScene().getWindow());
        if (file == null) return;

        try {
            fileManager.saveResult(file, lastResult);
        } catch (Exception ex) {
            showError("Не удалось сохранить файл: " + ex.getMessage());
        }
    }

    @FXML
    private void onRunClicked() {
        try {
            List<Integer> sequence = parseIntList(seqField.getText());
            List<Integer> frames = parseIntList(framesField.getText());

            AlgorithmParams params;
            if ("LRU".equals(algoBox.getValue())) {
                List<Integer> order = parseIntList(extraField.getText());
                params = new LRUParams(order);
            } else {
                List<Boolean> bits = parseBooleanList(extraField.getText());
                params = new ClockParams(bits);
            }

            ReplacementRequest request = new ReplacementRequest(frames, sequence, params);

            Task<ReplacementResponse> task = new Task<>() {
                @Override
                protected ReplacementResponse call() throws Exception {
                    return client.sendRequest(request);
                }
            };

            task.setOnSucceeded(e -> handleResponse(task.getValue(), sequence));
            task.setOnFailed(e -> showError("Ошибка сети: " + task.getException().getMessage()));
            new Thread(task).start();

        } catch (Exception ex) {
            showError("Ошибка ввода: " + ex.getMessage());
        }
    }

    @FXML
    private void onClearHistoryClicked() {
        historyDB.clear();
        refreshHistory();
    }

    @FXML
    public void onHelpClicked() {
        ButtonType closeBtn = new ButtonType("Закрыть", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "", closeBtn);
        alert.setTitle("Инструкция по использованию");
        alert.setHeaderText("Руководство пользователя");
        alert.setContentText(
            "1. Выберите алгоритм замещения страниц (LRU или Clock).\n" +
            "2. Введите последовательность обращений к страницам через запятую (например: 1, 2, 3, 4).\n" +
            "3. Укажите начальное состояние кадров памяти (пустой кадр обозначается как -1).\n" +
            "4. Для LRU укажите начальный порядок вызовов (от недавнего к давнему), для Clock - начальные биты обращения (0 или 1).\n" +
            "5. Нажмите Рассчитать для отправки данных на сервер и просмотра пошаговой таблицы.\n" +
            "6. Вы можете загрузить исходные данные из .txt (строки: алгоритм, последовательность, кадры, доп. параметр) и сохранить результат в файл."
        );
        alert.showAndWait();
    }

    @FXML
    private void onAboutClicked() {
        ButtonType closeBtn = new ButtonType("Закрыть", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "", closeBtn);
        alert.setTitle("О программе");
        alert.setHeaderText("Клиентская часть приложения для моделирования алгоритмов замены страниц");
        alert.setContentText(
            "Описание: Программа предназначена для моделирования и анализа алгоритмов замещения страниц оперативной памяти (LRU и Clock) в клиент-серверной архитектуре.\n\n" +
            "Выполнил: студент 443 группы Филиппов Глеб Васильевич\n" +
            "Версия: " + AppConfig.getVersion()
        );
        alert.showAndWait();
    }

    private void handleResponse(ReplacementResponse response, List<Integer> sequence) {
        if (!response.success()) {
            showError("Сервер вернул ошибку: " + response.errorMessage());
            return;
        }
        ReplacementResult res = response.result();
        this.lastResult = res;
        saveResultBtn.setDisable(false);

        resultTable.getItems().setAll(res.steps());
        statsLabel.setText(String.format("Алгоритм: %s | Всего страничных прерываний: %d",
            res.algorithmName(), res.totalPageFaults()));

        historyDB.save(res.algorithmName(), sequence.toString(), res.totalPageFaults());
        refreshHistory();
    }

    private void refreshHistory() {
        historyList.getItems().setAll(historyDB.findAll());
    }

    private List<Integer> parseIntList(String text) {
        if (text == null || text.isBlank()) return List.of();
        return Arrays.stream(text.split(","))
            .map(String::trim)
            .map(Integer::parseInt)
            .toList();
    }

    private List<Boolean> parseBooleanList(String text) {
        if (text == null || text.isBlank()) return List.of();
        return Arrays.stream(text.split(","))
            .map(String::trim)
            .map(s -> {
                if ("1".equals(s) || "true".equalsIgnoreCase(s)) return true;
                if ("0".equals(s) || "false".equalsIgnoreCase(s)) return false;
                throw new IllegalArgumentException("Биты должны быть 0 или 1");
            })
            .toList();
    }

    private void showError(String msg) {
        ButtonType okBtn = new ButtonType("ОК", ButtonBar.ButtonData.OK_DONE);
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, okBtn);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
