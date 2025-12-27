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
import screens.dialogs.EventLog;
import models.Rat;
import screens.BaseScreen;
import screens.dialogs.RatStats;
import styles.Styles;

public class KitchenRoomScreen extends BaseScreen {

    private StackPane main;
    ImageView ratImage;
    private Label coinsLabel;
    private int myIndex = 0;

    private StackPane foodOverlay;
    private boolean foodMenuVisible = false;

    @Override
    public Parent getView() {
        if (main == null) {
            createView();
        }
        return main;
    }

    private void createView() {
        Font font = Font.loadFont(getClass().getResourceAsStream("/fonts/PressStart2P-Regular.ttf"), 18);
        ImageView background = new ImageView(new Image(getClass().getResource("/images/rooms/kitchen_room_background.png").toExternalForm()));

        main = new StackPane();
        HBox box = new HBox();
        box.setAlignment(Pos.CENTER_RIGHT);

        background.fitWidthProperty().bind(main.widthProperty());
        background.fitHeightProperty().bind(main.heightProperty());
        background.setPreserveRatio(false);
        box.setStyle("-fx-background-color: rgba(0,0,0,0.55); -fx-padding: 40;");

        Button rightButton = new Button("->");
        Styles.setButtonStyle(rightButton);
        rightButton.setOnAction(e -> getApp().getClient().sendMessage(new Message(Type.TO_WARDROBE_ROOM, " ").toString()));

        box.getChildren().add(rightButton);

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
        Button foodButton = new Button("Еда");
        Styles.setRoomButtonsStyle(logButton);
        Styles.setRoomButtonsStyle(statsButton);
        Styles.setRoomButtonsStyle(foodButton);

        logButton.setOnAction(e -> EventLog.showEventLog());
        statsButton.setOnAction(e -> RatStats.showRatStats());
        foodButton.setOnAction(e -> toggleFoodMenu());

        actionButtons.getChildren().addAll(logButton, statsButton, foodButton);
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

    private void toggleFoodMenu() {
        if (!foodMenuVisible) {
            showFoodMenu();
        }
        foodMenuVisible = !foodMenuVisible;
    }

    private void showFoodMenu() {
        foodOverlay = new StackPane();
        foodOverlay.setStyle("-fx-background-color: rgba(0,0,0,0.8);");
        foodOverlay.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        StackPane foodBackgroundContainer = new StackPane();
        foodBackgroundContainer.setMaxSize(Double.MAX_VALUE, 350);
        StackPane.setAlignment(foodBackgroundContainer, Pos.BOTTOM_CENTER);

        ImageView background = new ImageView(new Image(getClass().getResource("/images/shops_background.png").toExternalForm()));
        background.fitWidthProperty().bind(main.widthProperty());
        background.setFitHeight(350);
        background.setPreserveRatio(false);

        Button closeButton = new Button("✕");
        Styles.setRoomButtonsStyle(closeButton);
        closeButton.setPrefSize(40, 40);
        closeButton.setOnAction(e -> hideFoodMenu());
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        StackPane.setMargin(closeButton, new Insets(15, 30, 0, 0));

        HBox buttonsContainer = new HBox(15);
        buttonsContainer.setAlignment(Pos.CENTER);
        buttonsContainer.setPadding(new Insets(0, 0, 220, 0));

        buttonsContainer.setPickOnBounds(false);

        String[] foodNames = {"Морковь", "Сыр", "Яблоко", "Хлеб"};
        int[] costs = {3, 5, 7, 9};
        int currentCoins = Integer.parseInt(coinsLabel.getText());

        for (int i = 0; i < 4; i++) {
            Button btn = new Button(foodNames[i] + " — " + costs[i]);
            Styles.setRoomButtonsStyle(btn);
            btn.setPrefWidth(250);

            if (currentCoins < costs[i]) {
                btn.setDisable(true);
                btn.setOpacity(0.5);
            }

            int newHungerLevel = 1 + i;
            btn.setOnAction(e -> {
                getApp().getClient().sendMessage(new Message(Type.PARAMETERS_INCREASING, "hunger:" + newHungerLevel).toString());
                hideFoodMenu();
            });
            buttonsContainer.getChildren().add(btn);
        }

        foodBackgroundContainer.getChildren().addAll(background, closeButton, buttonsContainer);

        foodOverlay.getChildren().add(foodBackgroundContainer);
        main.getChildren().add(foodOverlay);
        StackPane.setAlignment(foodOverlay, Pos.CENTER);
    }

    private void hideFoodMenu() {
        if (foodOverlay != null && main.getChildren().contains(foodOverlay)) {
            main.getChildren().remove(foodOverlay);
            foodOverlay = null;
        }
        foodMenuVisible = false;
    }

}
