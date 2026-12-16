package client;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.io.IOException;
import java.util.Optional;

public class ConnectionDialog {

    public Client showAndConnect() {
        while (true) {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Подключение к серверу");
            dialog.setHeaderText("Введите параметры сервера");

            ButtonType connectBtn = new ButtonType("Подключиться", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelBtn = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
            dialog.getDialogPane().getButtonTypes().addAll(connectBtn, cancelBtn);

            TextField ipField = new TextField("127.0.0.1");
            TextField portField = new TextField("5555");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20));
            grid.add(new Label("IP-адрес:"), 0, 0);
            grid.add(ipField, 1, 0);
            grid.add(new Label("Порт:"), 0, 1);
            grid.add(portField, 1, 1);

            dialog.getDialogPane().setContent(grid);
            Optional<ButtonType> result = dialog.showAndWait();

            if (result.isEmpty() || result.get() != connectBtn) {
                return null;
            }

            try {
                String ip = ipField.getText().trim();
                int port = Integer.parseInt(portField.getText().trim());
                Client client = new Client();
                client.connect(ip, port);
                return client;
            } catch (NumberFormatException e) {
                showError("Некорректный номер порта.");
            } catch (IOException e) {
                showError("Не удалось подключиться: " + e.getMessage());
            }
        }
    }

    private void showError(String msg) {
        ButtonType okBtn = new ButtonType("ОК", ButtonBar.ButtonData.OK_DONE);
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, okBtn);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
