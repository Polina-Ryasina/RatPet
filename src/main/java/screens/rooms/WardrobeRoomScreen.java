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
import models.Clothes;
import screens.dialogs.EventLog;
import models.Rat;
import screens.BaseScreen;
import screens.dialogs.RatStats;
import styles.Styles;

public class WardrobeRoomScreen extends BaseScreen {

    private StackPane main;
    ImageView ratImage;
    private Label coinsLabel;
    private int myIndex = 0;

    private StackPane clothesOverlay;
    private boolean clothesShopVisible = false;
    private boolean clothesMenuVisible = false;

    @Override
    public Parent getView() {
        if (main == null) {
            createView();
        }
        return main;
    }

    private void createView() {
        Font font = Font.loadFont(getClass().getResourceAsStream("/fonts/PressStart2P-Regular.ttf"), 18);
        ImageView background = new ImageView(new Image(getClass().getResource("/images/rooms/wardrobe_room_background.png").toExternalForm()));

        main = new StackPane();
        HBox box = new HBox();
        box.setAlignment(Pos.CENTER);

        background.fitWidthProperty().bind(main.widthProperty());
        background.fitHeightProperty().bind(main.heightProperty());
        background.setPreserveRatio(false);
        box.setStyle("-fx-background-color: rgba(0,0,0,0.55); -fx-padding: 40;");

        Button rightButton = new Button("->");
        Styles.setButtonStyle(rightButton);
        Button leftButton = new Button("<-");
        Styles.setButtonStyle(leftButton);
        rightButton.setOnAction(e -> getApp().getClient().sendMessage(new Message(Type.TO_GAME_ROOM, " ").toString()));
        leftButton.setOnAction(e -> getApp().getClient().sendMessage(new Message(Type.TO_KITCHEN_ROOM, " ").toString()));

        box.getChildren().addAll(leftButton, rightButton);
        box.setSpacing(1250);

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
        Button buyClothesButton = new Button("Купить одежду");
        Button putOnClothesButton = new Button("Надеть одежду");
        Styles.setRoomButtonsStyle(logButton);
        Styles.setRoomButtonsStyle(statsButton);
        Styles.setRoomButtonsStyle(buyClothesButton);
        Styles.setRoomButtonsStyle(putOnClothesButton);

        logButton.setOnAction(e -> EventLog.showEventLog());
        statsButton.setOnAction(e -> RatStats.showRatStats());
        buyClothesButton.setOnAction(e -> toggleClothesShop());
        putOnClothesButton.setOnAction(e -> toggleClothesMenu());

        actionButtons.getChildren().addAll(logButton, statsButton, buyClothesButton, putOnClothesButton);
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

    private void toggleClothesShop() {
        if (!clothesShopVisible) {
            showClothesShop();
        }
        clothesShopVisible = !clothesShopVisible;
    }

    private void toggleClothesMenu() {
        if (!clothesMenuVisible) {
            showClothesMenu();
        }
        clothesMenuVisible = !clothesMenuVisible;
    }

    private void showClothesShop() {
        Rat rat = getApp().getRat();
        int currentCoins = Integer.parseInt(coinsLabel.getText());
        boolean allClothesBought = rat.getClothesList().contains(Clothes.SOCK) &&
                rat.getClothesList().contains(Clothes.SKIRT) &&
                rat.getClothesList().contains(Clothes.TSHIRT) &&
                rat.getClothesList().contains(Clothes.HAT);

        clothesOverlay = new StackPane();
        clothesOverlay.setStyle("-fx-background-color: rgba(0,0,0,0.8);");
        clothesOverlay.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        StackPane clothesBackgroundContainer = new StackPane();
        clothesBackgroundContainer.setMaxSize(Double.MAX_VALUE, 350);
        StackPane.setAlignment(clothesBackgroundContainer, Pos.BOTTOM_CENTER);

        ImageView background = new ImageView(new Image(getClass().getResource("/images/shops_background.png").toExternalForm()));
        background.fitWidthProperty().bind(main.widthProperty());
        background.setFitHeight(350);
        background.setPreserveRatio(false);

        Button closeButton = new Button("✕");
        Styles.setRoomButtonsStyle(closeButton);
        closeButton.setPrefSize(40, 40);
        closeButton.setOnAction(e -> hideClothesShop());
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        StackPane.setMargin(closeButton, new Insets(15, 30, 0, 0));

        HBox buttonsContainer = new HBox(15);
        buttonsContainer.setAlignment(Pos.CENTER);
        buttonsContainer.setPadding(new Insets(0, 0, 220, 0));

        buttonsContainer.setPickOnBounds(false);

        if (allClothesBought) {
            Label allBoughtLabel = new Label("Вся одежда куплена!");
            Styles.setStatsScreenItemStyle(allBoughtLabel);
            buttonsContainer.getChildren().add(allBoughtLabel);
        } else {
            Clothes[] clothes = {Clothes.SOCK, Clothes.SKIRT, Clothes.TSHIRT, Clothes.HAT};
            String[] clothesNames = {"Носок", "Юбка", "Футболка", "Шляпа"};
            int[] costs = {17, 27, 24, 20};

            for (int i = 0; i < 4; i++) {
                Button btn = new Button(clothesNames[i] + " — " + costs[i]);
                Styles.setRoomButtonsStyle(btn);
                btn.setPrefWidth(300);

                final Clothes cloth = clothes[i];
                final int cost = costs[i];

                if (rat.getClothesList().contains(cloth) || currentCoins < cost) {
                    btn.setDisable(true);
                    btn.setOpacity(0.5);
                }

                btn.setOnAction(e -> {
                    getApp().getClient().sendMessage(new Message(Type.BUY_CLOTHES, cloth.getValue() + ":" + cost).toString());
                    hideClothesShop();
                });
                buttonsContainer.getChildren().add(btn);
            }
        }

        clothesBackgroundContainer.getChildren().addAll(background, closeButton, buttonsContainer);

        clothesOverlay.getChildren().add(clothesBackgroundContainer);
        main.getChildren().add(clothesOverlay);
        StackPane.setAlignment(clothesOverlay, Pos.CENTER);
    }

    private void hideClothesShop() {
        if (clothesOverlay != null && main.getChildren().contains(clothesOverlay)) {
            main.getChildren().remove(clothesOverlay);
            clothesOverlay = null;
        }
        clothesShopVisible = false;
    }

    private void showClothesMenu() {
        Rat rat = getApp().getRat();

        clothesOverlay = new StackPane();
        clothesOverlay.setStyle("-fx-background-color: rgba(0,0,0,0.8);");
        clothesOverlay.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        StackPane clothesBackgroundContainer = new StackPane();
        clothesBackgroundContainer.setMaxSize(Double.MAX_VALUE, 350);
        StackPane.setAlignment(clothesBackgroundContainer, Pos.BOTTOM_CENTER);

        ImageView background = new ImageView(new Image(getClass().getResource("/images/shops_background.png").toExternalForm()));
        background.fitWidthProperty().bind(main.widthProperty());
        background.setFitHeight(350);
        background.setPreserveRatio(false);

        Button closeButton = new Button("✕");
        Styles.setRoomButtonsStyle(closeButton);
        closeButton.setPrefSize(40, 40);
        closeButton.setOnAction(e -> hideClothesMenu());
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        StackPane.setMargin(closeButton, new Insets(15, 30, 0, 0));

        HBox buttonsContainer = new HBox(15);
        buttonsContainer.setAlignment(Pos.CENTER);
        buttonsContainer.setPadding(new Insets(0, 0, 220, 0));

        buttonsContainer.setPickOnBounds(false);

        if (rat.getClothesList().size() < 2) {
            Label allBoughtLabel = new Label("Одежда еще не куплена!");
            Styles.setStatsScreenItemStyle(allBoughtLabel);
            buttonsContainer.getChildren().add(allBoughtLabel);
        } else {
            Clothes[] clothes = {Clothes.SOCK, Clothes.SKIRT, Clothes.TSHIRT, Clothes.HAT, Clothes.NONE};
            String[] clothesNames = {"Носок", "Юбка", "Футболка", "Шляпа", "Ничего"};

            for (int i = 0; i < 5; i++) {
                Button btn = new Button(clothesNames[i]);
                Styles.setRoomButtonsStyle(btn);
                btn.setPrefWidth(200);

                final Clothes cloth = clothes[i];

                if (rat.getClothes() == cloth || !rat.getClothesList().contains(cloth)) {
                    btn.setDisable(true);
                    btn.setOpacity(0.5);
                }

                btn.setOnAction(e -> {
                    getApp().getClient().sendMessage(new Message(Type.WEAR_CLOTHES, cloth.getValue()).toString());
                    hideClothesMenu();
                });
                buttonsContainer.getChildren().add(btn);
            }
        }

        clothesBackgroundContainer.getChildren().addAll(background, closeButton, buttonsContainer);

        clothesOverlay.getChildren().add(clothesBackgroundContainer);
        main.getChildren().add(clothesOverlay);
        StackPane.setAlignment(clothesOverlay, Pos.CENTER);
    }

    private void hideClothesMenu() {
        if (clothesOverlay != null && main.getChildren().contains(clothesOverlay)) {
            main.getChildren().remove(clothesOverlay);
            clothesOverlay = null;
        }
        clothesShopVisible = false;
    }

}
