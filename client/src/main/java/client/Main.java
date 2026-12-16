package client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.io.InputStream;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        ConnectionDialog dialog = new ConnectionDialog();
        Client client = dialog.showAndConnect();

        if (client == null) {
            return;
        }

        HistoryDB historyDB = new HistoryDB("history.db");

        FXMLLoader loader = new FXMLLoader();
        Parent root;
        try (InputStream fxmlStream = Main.class.getResourceAsStream("/main.fxml")) {
            if (fxmlStream == null) {
                throw new IllegalStateException("Файл main.fxml не найден в ресурсах!");
            }
            root = loader.load(fxmlStream);
        }

        MainPanel controller = loader.getController();
        controller.initData(client, historyDB);

        Scene scene = new Scene(root, 950, 620);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.F1) {
                controller.onHelpClicked();
            }
        });

        primaryStage.setTitle("Моделирование алгоритмов замещения страниц");
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> client.close());
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
