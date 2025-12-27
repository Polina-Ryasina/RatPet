package screens.rooms;

import client.Client;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import message.Message;
import message.Type;
import screens.BaseScreen;
import styles.Styles;

import java.util.Arrays;

public class MemoGameScreen extends BaseScreen {

    private static final int COLS = 4;
    private static final int ROWS = 4;
    private static final int CARDS_AMOUNT = COLS * ROWS;

    private static final int padding = 12;
    private static final double cardSize = 160;
    private static final double totalWidth = COLS * cardSize + (COLS - 1) * padding;
    private static final double totalHeight = ROWS * cardSize + (ROWS - 1) * padding;

    private static final double margin = 0.1 * Math.max(totalWidth, totalHeight);
    private static final double canvasWidth = totalWidth + 2 * margin;
    private static final double canvasHeight = totalHeight + 2 * margin;

    private StackPane main;
    private Canvas canvas;
    private Text[] playerScores;
    private final boolean[] cardsFlipped = new boolean[CARDS_AMOUNT];
    private Text currentNickname;

    private Image[] ratImages;
    private final int[] cardValues = new int[CARDS_AMOUNT];
    private final String[] playerNicknames = {"Игрок 1", "Игрок 2"};

    @Override
    public Parent getView() {
        if (main == null) {
            createView();
        }
        return main;
    }

    private void createView() {
        Font font = Font.loadFont(getClass().getResourceAsStream("/fonts/PressStart2P-Regular.ttf"), 18);
        ImageView background = new ImageView(new Image(getClass().getResource("/images/rooms/game_background.png").toExternalForm()));
        loadRatImages();

        main = new StackPane();
        background.fitWidthProperty().bind(main.widthProperty());
        background.fitHeightProperty().bind(main.heightProperty());
        background.setPreserveRatio(false);

        VBox scoreBox = new VBox(5);
        scoreBox.setAlignment(Pos.CENTER_LEFT);
        scoreBox.setPadding(new Insets(0, 0, 0, 50));

        playerScores = new Text[2];
        for (int i = 0; i < 2; i++) {
            playerScores[i] = new Text("Игрок " + (i+1) + ": 0");
            playerScores[i].setFill(Color.WHITE);
            playerScores[i].setFont(font);
            scoreBox.getChildren().add(playerScores[i]);
        }

        VBox turnBox = new VBox(8);
        turnBox.setAlignment(Pos.CENTER_RIGHT);
        turnBox.setPadding(new Insets(0, 50, 0, 0));

        Text currentTurn = new Text("Ходит:");
        currentTurn.setFill(Color.WHITE);
        currentTurn.setFont(font);
        currentNickname = new Text("Игрок 1");
        currentNickname.setFill(Color.WHITE);
        currentNickname.setFont(font);
        currentTurn.setTextAlignment(TextAlignment.CENTER);
        currentNickname.setTextAlignment(TextAlignment.CENTER);
        turnBox.getChildren().addAll(currentTurn, currentNickname);

        canvas = new Canvas(canvasWidth, canvasHeight);
        canvas.setOnMouseClicked(e -> handleCardClick(e.getX(), e.getY()));

        StackPane canvasContainer = new StackPane(canvas);
        canvasContainer.setPrefSize(canvasWidth, canvasHeight);
        StackPane.setAlignment(canvasContainer, Pos.CENTER);

        main.getChildren().addAll(background, scoreBox, turnBox, canvasContainer);

        resetGame();
        drawGame();
    }

    private void loadRatImages() {
        String[] ratNames = {
                "dirty_rat", "happy_rat", "hungry_rat", "sad_rat", "sleepy_rat",
                "dirty_rat_in_hat", "happy_rat_in_skirt", "sad_rat_in_sock",
                "hungry_rat_in_tshirt", "sleepy_rat_in_skirt", "happy_rat_in_sock", "hungry_rat_in_hat"
        };

        ratImages = new Image[ratNames.length];
        for (int i = 0; i < ratNames.length; i++) {
            ratImages[i] = new Image(getClass().getResource("/images/rats/" + ratNames[i] + ".png").toExternalForm());
        }
    }

    public void setPlayerNicknames(String nickname1, String nickname2) {
        playerNicknames[0] = nickname1;
        playerNicknames[1] = nickname2;

        if (playerScores != null) {
            playerScores[0].setText(playerNicknames[0] + ": 0");
            playerScores[1].setText(playerNicknames[1] + ": 0");
        }
    }

    private void handleCardClick(double mouseX, double mouseY) {
        Client client = getApp().getClient();
        if (client == null) return;

        double offsetX = (canvas.getWidth() - totalWidth) / 2;
        double offsetY = (canvas.getHeight() - totalHeight) / 2;

        int col = (int)((mouseX - offsetX) / (cardSize + padding));
        int row = (int)((mouseY - offsetY) / (cardSize + padding));
        int index = row * COLS + col;

        if (index >= 0 && index < CARDS_AMOUNT) {
            client.sendMessage(new Message(Type.GAME_CARD_CLICK, String.valueOf(index)).toString());
        }
    }

    private void drawGame() {
        if (canvas == null) return;

        GraphicsContext gc = canvas.getGraphicsContext2D();
        double innerSize = cardSize - 10;
        double offsetX = (canvas.getWidth() - totalWidth) / 2;
        double offsetY = (canvas.getHeight() - totalHeight) / 2;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {

                int index = row * COLS + col;
                double cx = offsetX + col * (cardSize + padding);
                double cy = offsetY + row * (cardSize + padding);

                gc.setFill(Color.DARKBLUE);
                gc.fillRect(cx, cy, cardSize, cardSize);
                gc.setStroke(Color.WHITE);
                gc.setLineWidth(2);
                gc.strokeRect(cx, cy, cardSize, cardSize);

                if (cardsFlipped[index] && cardValues[index] >= 0 && cardValues[index] < ratImages.length) {
                    Image ratImage = ratImages[cardValues[index]];
                    double imgSize = innerSize * 0.8;
                    double imgX = cx + 5 + (innerSize - imgSize) / 2;
                    double imgY = cy + 5 + (innerSize - imgSize) / 2;

                    gc.drawImage(ratImage, imgX, imgY, imgSize, imgSize);

                    gc.setStroke(Color.BLACK);
                    gc.setLineWidth(3);
                    gc.strokeRect(cx + 5, cy + 5, innerSize, innerSize);
                } else {
                    gc.setFill(Color.DARKBLUE);
                    gc.fillRect(cx + 5, cy + 5, innerSize, innerSize);
                }
            }
        }
    }

    private void resetGame() {
        Arrays.fill(cardsFlipped, false);
        Arrays.fill(cardValues, -1);
        playerScores[0].setText(playerNicknames[0] + ": 0");
        playerScores[1].setText(playerNicknames[1] + ": 0");
        currentNickname.setText(playerNicknames[0]);
    }

    public void updateGameState(String stateData) {
        System.out.println("STATE: " + stateData);

        if (canvas == null) return;

        String[] parts = stateData.split(";");
        if (parts.length == CARDS_AMOUNT) {
            for (int i = 0; i < CARDS_AMOUNT; i++) {
                String[] cardData = parts[i].split(",");
                if (cardData.length == 2) {
                    cardsFlipped[i] = Integer.parseInt(cardData[0]) == 1;
                    cardValues[i] = Integer.parseInt(cardData[1]);
                }
            }
            drawGame();
        }
    }

    public void updateCurrentTurn(int playerIndex) {
        currentNickname.setText(playerNicknames[playerIndex]);

        for (int i = 0; i < 2; i++) {
            if (i == playerIndex) {
                playerScores[i].setFill(Color.YELLOW);
            } else {
                playerScores[i].setFill(Color.WHITE);
            }
        }
    }

    public void updateScore(int playerIndex, int score) {
        if (playerIndex >= 0 && playerIndex < 2 && playerScores != null) {
            playerScores[playerIndex].setText(playerNicknames[playerIndex] + ": " + score);
        }
    }

    public void showWinDialog(String winnerData) {
        Font font = Font.loadFont(getClass().getResourceAsStream("/fonts/PressStart2P-Regular.ttf"), 18);

        String[] parts = winnerData.split(";");
        if (parts.length != 3) return;
        String winner = parts[0];
        int score1 = Integer.parseInt(parts[1]);
        int score2 = Integer.parseInt(parts[2]);

        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.8);");
        StackPane.setAlignment(overlay, Pos.CENTER);
        overlay.setPrefSize(canvasWidth, canvasHeight);

        StackPane winWindow = new StackPane();
        winWindow.setPrefSize(500, 500);

        ImageView background = new ImageView(new Image(getClass().getResource("/images/shops_background.png").toExternalForm()));
        background.setFitWidth(500);
        background.setFitHeight(300);
        background.setPreserveRatio(false);

        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);

        Text winText = new Text("Победитель: " + winner + "!\n\nСчёт: " + score1 + ":" + score2);
        winText.setFill(Color.valueOf("#8d4323"));
        winText.setFont(font);
        winText.setTextAlignment(TextAlignment.CENTER);

        Button back = new Button("Вернуться к крысе");
        back.setFont(font);
        Styles.setButtonStyle(back);
        back.setPrefWidth(400);
        back.setOnAction(e -> {
            getApp().getClient().sendMessage(new Message(Type.PARAMETERS_INCREASING, "happiness:5").toString());
            getApp().getClient().sendMessage(new Message(Type.RETURN_TO_RAT, " ").toString());
        });

        box.getChildren().addAll(winText, back);
        winWindow.getChildren().addAll(background, box);
        main.getChildren().addAll(overlay, winWindow);
        canvas.setDisable(true);
    }
}
