package screens.rooms;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import message.Message;
import message.Type;
import models.Clock;
import screens.dialogs.EventLog;
import models.Rat;
import screens.BaseScreen;
import screens.dialogs.RatStats;
import styles.Styles;
import java.util.Timer;

public class BedRoomScreen extends BaseScreen {

    private StackPane main;
    private Clock clock;
    private StackPane overlay;

    ImageView ratImage;
    private Label coinsLabel;
    private int myIndex = 0;

    @Override
    public Parent getView() {
        if (main == null) {
            createView();
        }
        return main;
    }

    private void createView() {
        Font font = Font.loadFont(getClass().getResourceAsStream("/fonts/PressStart2P-Regular.ttf"), 18);
        ImageView background = new ImageView(new Image(getClass().getResource("/images/rooms/bed_room_background.png").toExternalForm()));

        main = new StackPane();
        HBox box = new HBox();
        box.setAlignment(Pos.CENTER_LEFT);

        background.fitWidthProperty().bind(main.widthProperty());
        background.fitHeightProperty().bind(main.heightProperty());
        background.setPreserveRatio(false);
        box.setStyle("-fx-background-color: rgba(0,0,0,0.55); -fx-padding: 40;");

        Button leftButton = new Button("<-");
        Styles.setButtonStyle(leftButton);
        leftButton.setOnAction(e -> getApp().getClient().sendMessage(new Message(Type.TO_BATH_ROOM, " ").toString()));

        box.getChildren().addAll(leftButton);

        Rat rat = getApp().getRat();
        ratImage = new ImageView(new Image(getClass().getResource("/images/rats/" + rat.getRatPath()).toExternalForm()));
        ratImage.setFitWidth(700);
        ratImage.setFitHeight(700);
        ratImage.setPreserveRatio(true);
        StackPane.setAlignment(ratImage, Pos.CENTER);

        ImageView moneyBoxImage = new ImageView(new Image(getClass().getResource("/images/money_box.png").toExternalForm()));
        moneyBoxImage.setFitHeight(60);
        moneyBoxImage.setFitWidth(300);
        moneyBoxImage.setPreserveRatio(true);

        coinsLabel = new Label("0");
        coinsLabel.setFont(font);
        coinsLabel.setTextFill(Color.valueOf("#8D4323"));

        StackPane moneyBoxContainer = new StackPane(moneyBoxImage, coinsLabel);
        StackPane.setAlignment(moneyBoxImage, Pos.CENTER_LEFT);
        StackPane.setAlignment(coinsLabel, Pos.CENTER_LEFT);
        coinsLabel.setPadding(new Insets(0, 0, 0,  20));

        AnchorPane moneyAnchor = new AnchorPane();
        AnchorPane.setTopAnchor(moneyBoxContainer, 20.0);
        AnchorPane.setLeftAnchor(moneyBoxContainer, 20.0);
        moneyAnchor.getChildren().add(moneyBoxContainer);
        moneyAnchor.setPickOnBounds(false);

        VBox actionButtons = new VBox(5);
        actionButtons.setPickOnBounds(false);
        actionButtons.setAlignment(Pos.TOP_RIGHT);
        actionButtons.setPadding(new Insets(8, 8, 0, 0));

        Button logButton = new Button("Журнал событий");
        Button statsButton = new Button("Статистика");
        Button sleepButton = new Button("Сон");
        Styles.setRoomButtonsStyle(logButton);
        Styles.setRoomButtonsStyle(statsButton);
        Styles.setRoomButtonsStyle(sleepButton);

        sleepButton.setOnAction(e -> getApp().getClient().sendMessage(new Message(Type.PARAMETERS_INCREASING, "energy:5").toString()));
        logButton.setOnAction(e -> EventLog.showEventLog());
        statsButton.setOnAction(e -> RatStats.showRatStats());

        actionButtons.getChildren().addAll(logButton, statsButton, sleepButton);
        main.getChildren().addAll(background, box, moneyAnchor, ratImage, actionButtons);
    }

    public void setMyPlayerIndex(int index) {
        this.myIndex = index;
    }

    public void updateRatImage() {
        if (ratImage != null) {
            Rat rat = getApp().getRat();
            ratImage.setImage(new Image(getClass().getResource("/images/rats/" + rat.getRatPath()).toExternalForm()));
        }
    }

    public void updateCoins(int playerIndex, int coins) {
        if (coinsLabel != null && playerIndex == myIndex) {
            coinsLabel.setText(String.valueOf(coins));
        }
    }

    public void startClock() {
        if (overlay == null || !main.getChildren().contains(overlay)) {

            overlay = new StackPane();
            overlay.setStyle("-fx-background-color: rgb(0,0,0);");
            overlay.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

            clock = new Clock(750, 750);
            clock.setStyle("-fx-background-radius: 25; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 15, 0, 0, 5);");

            overlay.getChildren().add(clock);
            StackPane.setAlignment(clock, Pos.CENTER);
            main.getChildren().add(overlay);
            StackPane.setAlignment(overlay, Pos.CENTER);
        }
    }

    public void hideClock() {
        if (overlay != null && main.getChildren().contains(overlay)) {
            main.getChildren().remove(overlay);
            overlay = null;
            clock = null;
        }
    }

}
