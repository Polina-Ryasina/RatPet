package client;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import message.Message;
import message.Type;
import models.Clothes;
import models.Rat;
import screens.rooms.MemoGameScreen;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import static screens.BaseScreen.getApp;

public class Client implements Runnable {

    private final String ip;
    private final int port;
    private final String nickname;

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public Client(String ip, int port, String nickname) {
        this.ip = ip;
        this.port = port;
        this.nickname = nickname;
    }

    public boolean connect() {
        try {
            socket = new Socket(ip, port);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            sendMessage(new Message(Type.CONNECT, nickname).toString());
            return true;
        } catch (IOException e) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Ошибка подключения");
                alert.setHeaderText(null);
                alert.setContentText("Сервер не найден или недоступен: " + ip + "/" + port);
                alert.showAndWait();
            });
            return false;
        }
    }

    public void disconnect() {
        try {
            in.close();
            out.close();
            socket.close();
        } catch (IOException ignored) {
        }
    }

    public void sendMessage(String message) {
        out.println(message);
    }

    @Override
    public void run() {
        String messageIn;
        try {
            while ((messageIn = in.readLine()) != null) {

                Message message = Message.fromString(messageIn);
                Type type = message.getType();
                String text = message.getMessage();

                switch (type) {
                    case SERVER_SHUTDOWN -> Platform.runLater(() -> getApp().setView(getApp().getMainScreen()));
                    case UNABLE_TO_CONNECT -> Platform.runLater(() -> {
                        Alert alert = new Alert(Alert.AlertType.WARNING);
                        alert.setTitle("Невозможно подключиться");
                        alert.setHeaderText(null);
                        alert.setContentText(text);
                        alert.showAndWait();
                        getApp().setView(getApp().getMainScreen());
                    });
                    case TO_KITCHEN_ROOM -> Platform.runLater(() -> getApp().setView(getApp().getKitchenRoomScreen()));
                    case TO_WARDROBE_ROOM -> Platform.runLater(() -> getApp().setView(getApp().getWardrobeRoomScreen()));
                    case TO_GAME_ROOM -> Platform.runLater(() -> getApp().setView(getApp().getGameRoomScreen()));
                    case TO_BATH_ROOM -> Platform.runLater(() -> getApp().setView(getApp().getBathRoomScreen()));
                    case TO_BED_ROOM -> Platform.runLater(() -> getApp().setView(getApp().getBedRoomScreen()));
                    case RAT_STATE -> Platform.runLater(() -> {
                        String[] parts = text.split(";");
                        if (parts.length == 6) {
                            Rat rat = getApp().getRat();
                            rat.setHungerLevel(Integer.parseInt(parts[0]));
                            rat.setHappinessLevel(Integer.parseInt(parts[1]));
                            rat.setCleannessLevel(Integer.parseInt(parts[2]));
                            rat.setEnergyLevel(Integer.parseInt(parts[3]));
                            rat.setClothes(Clothes.fromValue(parts[4]));

                            if (!parts[5].isEmpty()) {
                                rat.getClothesList().clear();
                                String[] boughtClothesValues = parts[5].split(",");
                                for (String clothValue : boughtClothesValues) {
                                    Clothes cloth = Clothes.fromValue(clothValue.trim());
                                    rat.getClothesList().add(cloth);
                                }
                            }

                            getApp().getKitchenRoomScreen().updateRatImage();
                            getApp().getWardrobeRoomScreen().updateRatImage();
                            getApp().getGameRoomScreen().updateRatImage();
                            getApp().getBathRoomScreen().updateRatImage();
                            getApp().getBedRoomScreen().updateRatImage();
                        }
                    });
                    case GAME_START -> Platform.runLater(() -> {
                        String[] parts = text.split(";");
                        MemoGameScreen screen = getApp().getMemoGameScreen();
                        screen.getView();
                        if (parts.length == 2) {
                            screen.setPlayerNicknames(parts[0], parts[1]);
                        }
                        getApp().setView(screen);
                    });
                    case GAME_STATE -> Platform.runLater(() -> getApp().getMemoGameScreen().updateGameState(text));
                    case GAME_SCORE -> {
                        String[] parts = text.split(":");
                        if (parts.length == 2) {
                            int playerIndex = Integer.parseInt(parts[0]);
                            int score = Integer.parseInt(parts[1]);
                            Platform.runLater(() -> getApp().getMemoGameScreen().updateScore(playerIndex, score));
                        } else {
                            System.err.println("Invalid GAME_SCORE format: " + text);
                        }
                    }
                    case GAME_CURRENT_TURN -> Platform.runLater(() -> getApp().getMemoGameScreen().updateCurrentTurn(Integer.parseInt(text)));
                    case GAME_END -> Platform.runLater(() -> getApp().getMemoGameScreen().showWinDialog(text));
                    case RETURN_TO_RAT -> Platform.runLater(() -> {
                        getApp().setView(getApp().getGameRoomScreen());
                        getApp().resetMemoGameScreen();
                    });
                    case PLAYERS -> Platform.runLater(() -> {
                        String[] nicknames = text.split(";");
                        int playerCount = 0;
                        for (String nickname : nicknames) {
                            if (!nickname.trim().isEmpty()) playerCount++;
                        }
                        getApp().getGameRoomScreen().setGameButtonEnabled(playerCount >= 2);

                        for (int i = 0; i < nicknames.length; i++) {
                            if (nicknames[i].trim().equals(nickname)) {
                                getApp().getGameRoomScreen().setMyPlayerIndex(i);
                                getApp().getBedRoomScreen().setMyPlayerIndex(i);
                                getApp().getBathRoomScreen().setMyPlayerIndex(i);
                                getApp().getWardrobeRoomScreen().setMyPlayerIndex(i);
                                getApp().getKitchenRoomScreen().setMyPlayerIndex(i);
                                break;
                            }
                        }
                    });
                    case PLAYER_COINS -> {
                        String[] parts = text.split(":");
                        if (parts.length == 2) {
                            int playerIndex = Integer.parseInt(parts[0]);
                            int coins = Integer.parseInt(parts[1]);
                            Platform.runLater(() -> {
                                getApp().getGameRoomScreen().updateCoins(playerIndex, coins);
                                getApp().getKitchenRoomScreen().updateCoins(playerIndex, coins);
                                getApp().getWardrobeRoomScreen().updateCoins(playerIndex, coins);
                                getApp().getBathRoomScreen().updateCoins(playerIndex, coins);
                                getApp().getBedRoomScreen().updateCoins(playerIndex, coins);
                            });
                        }
                    }
                    case TO_SLEEP -> Platform.runLater(() -> getApp().getBedRoomScreen().startClock());
                    case END_SLEEP -> Platform.runLater(() -> getApp().getBedRoomScreen().hideClock());
                    case TO_BATH -> Platform.runLater(() -> getApp().getBathRoomScreen().startBath());
                    case END_BATH -> Platform.runLater(() -> getApp().getBathRoomScreen().endBath());
                }
            }
        } catch (IOException ignored) {
        } finally {
            Platform.runLater(() -> getApp().setView(getApp().getMainScreen()));
            disconnect();
        }
    }
}

