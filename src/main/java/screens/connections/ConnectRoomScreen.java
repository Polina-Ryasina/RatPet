package screens.connections;

import client.Client;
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
import styles.Styles;

public class ConnectRoomScreen extends BaseScreen {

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

        Label title = new Label("Подключиться к комнате");
        Styles.setRoomConnectionScreensTitleStyle(title);

        TextField ipField = new TextField();
        ipField.setPromptText("Введите IP-адрес комнаты");
        Styles.setTextFieldStyle(ipField);
        ipField.setMaxWidth(600);

        TextField portField = new TextField();
        portField.setPromptText("Введите порт комнаты");
        Styles.setTextFieldStyle(portField);
        portField.setMaxWidth(600);

        TextField nicknameField = new TextField();
        nicknameField.setPromptText("Введите свой никнейм");
        Styles.setTextFieldStyle(nicknameField);
        nicknameField.setMaxWidth(600);

        Label errorLabel = new Label("");
        Styles.setErrorStyle(errorLabel);

        Button connectButton = new Button("Подключиться");
        Styles.setButtonStyle(connectButton);
        connectButton.setDisable(true);

        Button backButton = new Button("Назад");
        Styles.setButtonStyle(backButton);
        backButton.setOnAction(e -> getApp().setView(getApp().getMainScreen()));

        Runnable validate = () -> {
            String ipText = ipField.getText();
            String portText = portField.getText();
            String nicknameText = nicknameField.getText();

            if (!ipText.matches("^(25[0-5]|2[0-4]\\d|1?\\d{1,2})(\\.(25[0-5]|2[0-4]\\d|1?\\d{1,2})){3}$")) {
                errorLabel.setText("Некорректный IP-адрес");
                connectButton.setDisable(true);
                return;
            }

            if (!portText.matches("\\d+")) {
                errorLabel.setText("Порт должен быть числом");
                connectButton.setDisable(true);
                return;
            }

            int portNumber = Integer.parseInt(portText);
            if (portNumber < 1024 || portNumber > 65535) {
                errorLabel.setText("Порт должен быть от 1024 до 65535");
                connectButton.setDisable(true);
                return;
            }

            if (nicknameText.isEmpty()) {
                errorLabel.setText("Никнейм не может быть пустым");
                connectButton.setDisable(true);
                return;
            }

            if (nicknameText.length() > 10) {
                errorLabel.setText("Никнейм не должен быть длиннее 10 символов");
                connectButton.setDisable(true);
                return;
            }

            errorLabel.setText("");
            connectButton.setDisable(false);
        };

        ipField.textProperty().addListener((o,ov,nv) -> validate.run());
        portField.textProperty().addListener((o,ov,nv) -> validate.run());
        nicknameField.textProperty().addListener((o,ov,nv) -> validate.run());

        connectButton.setOnAction(e -> {
            String ip = ipField.getText();
            int port = Integer.parseInt(portField.getText());
            String nick = nicknameField.getText();

            getApp().setClient(null);
            Client client = new Client(ip, port, nick);

            if (client.connect()) {
                getApp().setClient(client);
                getApp().setView(getApp().getGameRoomScreen());
                new Thread(client).start();
            }
        });

        box.getChildren().addAll(title, ipField, portField, nicknameField, errorLabel, connectButton, backButton);
        box.setAlignment(Pos.CENTER);
        box.setSpacing(20);

        main.getChildren().addAll(background, box);
    }
}
