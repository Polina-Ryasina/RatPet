package screens.connections;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import screens.BaseScreen;
import styles.Styles;

public class MainScreen extends BaseScreen {

    private StackPane main;

    @Override
    public Parent getView() {
        if (main == null) {
            createView();
        }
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

        Label titleLabel = new Label("RatPet");
        Styles.setMainScreenTitleStyle(titleLabel);

        Button createRoom = new Button("Создать комнату");
        Button connectToRoom = new Button("Присоединиться к комнате");
        Styles.setButtonStyle(createRoom);
        Styles.setButtonStyle(connectToRoom);

        createRoom.setOnAction(e -> getApp().setView(getApp().getCreateRoomScreen()));
        connectToRoom.setOnAction(e -> getApp().setView(getApp().getConnectRoomScreen()));

        box.getChildren().addAll(titleLabel, createRoom, connectToRoom);
        box.setAlignment(Pos.CENTER);
        box.setSpacing(20);

        main.getChildren().addAll(background, box);
    }
}
