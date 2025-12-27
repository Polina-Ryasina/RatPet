package screens.connections;

import client.Client;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import screens.BaseScreen;
import server.Server;
import styles.Styles;

import java.io.IOException;
import java.net.Socket;

public class CreateRoomScreen extends BaseScreen {

    private StackPane main;

    @Override
    public Parent getView() {
        if (main == null) createView();
        return main;
    }

    private void createView() {
        Font.loadFont(getClass().getResourceAsStream("/fonts/PressStart2P-Regular.ttf"), 12);
        ImageView background = new ImageView(new Image(getClass().getResource("/images/rooms/main_screen_background.png").toExternalForm()));

        main = new StackPane();
        VBox box = new VBox();

        background.fitWidthProperty().bind(main.widthProperty());
        background.fitHeightProperty().bind(main.heightProperty());
        background.setPreserveRatio(false);
        box.setStyle("-fx-background-color: rgba(0,0,0,0.55); -fx-padding: 40;");

        Label title = new Label("Создать комнату");
        Styles.setRoomConnectionScreensTitleStyle(title);

        TextField portField = new TextField();
        portField.setPromptText("Введите порт");
        Styles.setTextFieldStyle(portField);
        portField.setMaxWidth(600);

        TextField nicknameField = new TextField();
        nicknameField.setPromptText("Введите свой никнейм");
        Styles.setTextFieldStyle(nicknameField);
        nicknameField.setMaxWidth(600);

        Label errorLabel = new Label("");
        Styles.setErrorStyle(errorLabel);

        Button createButton = new Button("Создать");
        Styles.setButtonStyle(createButton);
        createButton.setDisable(true);

        Button backButton = new Button("Назад");
        Styles.setButtonStyle(backButton);
        backButton.setOnAction(e -> getApp().setView(getApp().getMainScreen()));

        Runnable validate = () -> {
            String portText = portField.getText();
            String nicknameText = nicknameField.getText();

            if (!portText.matches("\\d+")) {
                errorLabel.setText("Порт должен быть числом");
                createButton.setDisable(true);
                return;
            }

            int portNumber = Integer.parseInt(portText);
            if (portNumber < 1024 || portNumber > 65535) {
                errorLabel.setText("Порт должен быть от 1024 до 65535");
                createButton.setDisable(true);
                return;
            }

            if (nicknameText.isEmpty()) {
                errorLabel.setText("Никнейм не может быть пустым");
                createButton.setDisable(true);
                return;
            }

            if (nicknameText.length() > 10) {
                errorLabel.setText("Никнейм не должен быть длиннее 10 символов");
                createButton.setDisable(true);
                return;
            }

            errorLabel.setText("");
            createButton.setDisable(false);
        };

        portField.textProperty().addListener((o,ov,nv) -> validate.run());
        nicknameField.textProperty().addListener((o,ov,nv) -> validate.run());

        createButton.setOnAction(e -> {
            int port = Integer.parseInt(portField.getText());
            String nickname = nicknameField.getText();

            try (Socket test = new Socket("127.0.0.1", port)) {
                errorLabel.setText("Порт занят!");
                return;
            } catch (IOException ignored) {}

            new Thread(() -> new Server(port).start()).start();
            try { Thread.sleep(300); } catch (InterruptedException ignored) {}

            Client client = new Client("127.0.0.1", port, nickname);
            new Thread(() -> {
                if (client.connect()) {
                    Platform.runLater(() -> {
                        getApp().setClient(client);
                        getApp().setView(getApp().getGameRoomScreen());
                    });
                    new Thread(client).start();
                }
            }).start();
        });

        box.getChildren().addAll(title, portField, nicknameField, errorLabel, createButton, backButton);
        box.setAlignment(Pos.CENTER);
        box.setSpacing(20);

        main.getChildren().addAll(background, box);
    }

}
