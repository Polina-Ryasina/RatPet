package server;

import client.ClientConnection;
import message.Message;
import message.Type;
import models.Clothes;
import models.Rat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

public class Server {

    private final int port;
    private ServerSocket serverSocket;
    private boolean running = true;

    private final List<ClientConnection> players = new ArrayList<>();
    private final Rat rat = new Rat();

    private Timer timer;

    private static final int COLS = 4;
    private static final int ROWS = 4;
    private static final int CARDS_AMOUNT = COLS * ROWS;

    private int[] cardPairs;
    private final boolean[] cardsFlipped = new boolean[CARDS_AMOUNT];
    private int firstCardIndex = -1;
    private int secondCardIndex = -1;
    private boolean isMatch = false;
    private int[] playerScores = {0, 0};
    private int firstCardPlayer = -1;
    private int currentTurnPlayer = 0;

    public Server(int port) {
        this.port = port;
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);

            timer = new Timer();
            timer.scheduleAtFixedRate(new TimerTask() {
                long hungerTime = 0;
                long happinessTime = 0;
                long cleannessTime = 0;
                long energyTime = 0;

                @Override
                public void run() {
                    hungerTime += 1000;
                    happinessTime += 1000;
                    cleannessTime += 1000;
                    energyTime += 1000;

                    if (hungerTime % 17000 == 0) {
                        rat.decreaseHungerLevel();
                    }
                    if (happinessTime % 22000 == 0) {
                        rat.decreaseHappinessLevel();
                    }
                    if (cleannessTime % 30000 == 0) {
                        rat.decreaseCleannessLevel();
                    }
                    if (energyTime % 40000 == 0) {
                        rat.decreaseEnergyLevel();
                    }
                    broadcastRatState();
                }
            }, 0, 1000);

            while (running) {
                Socket clientSocket = serverSocket.accept();
                ClientConnection handler = new ClientConnection(clientSocket, this);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        } finally {
            stop();
        }
    }

    public void stop() {
        running = false;

        if (timer != null) {
            timer.cancel();
        }

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Закрытие сокета");
        }

        broadcast(new Message(Type.SERVER_SHUTDOWN, "").toString());
        players.clear();
        System.out.println("Сервер отключен");
    }

    public synchronized boolean addPlayer(String nickname, ClientConnection handler) {
        if (players.size() >= 2) {
            handler.sendMessage(new Message(Type.UNABLE_TO_CONNECT, "Комната заполнена").toString());
            return false;
        }
        handler.setNickname(nickname);
        players.add(handler);
        broadcastPlayersList();
        return true;
    }

    public synchronized void removePlayer(ClientConnection handler) {
        players.remove(handler);
        if (handler.getNickname() != null) {
            broadcastPlayersList();
        }
    }

    public void broadcast(String message) {
        players.forEach(client -> client.sendMessage(message));
    }

    private void broadcastPlayersList() {
        StringBuilder playersData = new StringBuilder();
        players.stream()
                .map(ClientConnection::getNickname)
                .filter(nickname -> nickname != null)
                .forEach(nickname -> playersData.append(nickname).append(";"));
        broadcast(new Message(Type.PLAYERS, playersData.toString()).toString());
    }

    private void broadcastRatState() {
        StringBuilder boughtClothesStr = new StringBuilder();
        for (Clothes cloth : rat.getClothesList()) {
            boughtClothesStr.append(cloth.getValue()).append(",");
        }
        if (!boughtClothesStr.isEmpty()) {
            boughtClothesStr.setLength(boughtClothesStr.length() - 1);
        }

        String state = String.format("%d;%d;%d;%d;%s;%s",
                rat.getHungerLevel(),
                rat.getHappinessLevel(),
                rat.getCleannessLevel(),
                rat.getEnergyLevel(),
                rat.getClothes().getValue(),
                boughtClothesStr
        );
        broadcast(new Message(Type.RAT_STATE, state).toString());
    }

    private void broadcastGameState() {
        StringBuilder state = new StringBuilder();
        for (int i = 0; i < CARDS_AMOUNT; i++) {
            state.append(cardsFlipped[i] ? "1" : "0").append(",")
                    .append(cardPairs[i]).append(";");
        }
        if (!state.isEmpty()) state.setLength(state.length() - 1);
        broadcast(new Message(Type.GAME_STATE, state.toString()).toString());
    }

    private void broadcastScore(int playerIndex, int score) {
        broadcast(new Message(Type.GAME_SCORE, playerIndex + ":" + score).toString());
    }

    private void broadcastCurrentTurn() {
        broadcast(new Message(Type.GAME_CURRENT_TURN, String.valueOf(currentTurnPlayer)).toString());
    }

    private void broadcastCoins(ClientConnection player) {
        int playerIndex = players.indexOf(player);
        player.sendMessage(new Message(Type.PLAYER_COINS, playerIndex + ":" + player.getCoins()).toString());
    }

    public void moveToKitchen() {
        broadcast(new Message(Type.TO_KITCHEN_ROOM, " ").toString());
    }

    public void moveToWardrobe() {
        broadcast(new Message(Type.TO_WARDROBE_ROOM, " ").toString());
    }

    public void moveToGame() {
        broadcast(new Message(Type.TO_GAME_ROOM, " ").toString());
    }

    public void moveToBath() {
        broadcast(new Message(Type.TO_BATH_ROOM, " ").toString());
    }

    public void moveToBed() {
        broadcast(new Message(Type.TO_BED_ROOM, " ").toString());
    }

    public void increaseParameters(String stat, int value, ClientConnection client) {
        switch (stat) {
            case "energy" -> {
                broadcast(new Message(Type.TO_SLEEP, " ").toString());
                new Timer().schedule(new TimerTask() {
                    @Override
                    public void run() {
                        rat.setEnergyLevel(value);
                        broadcast(new Message(Type.END_SLEEP, " ").toString());
                    }
                }, 10_000);

            }
            case "hunger" -> {
                int cost = getFoodCost(value);
                client.decreaseCoins(cost);
                rat.setHungerLevel(Math.min(rat.getHungerLevel() + value, 5));
                broadcastCoins(client);
            }
            case "happiness" -> rat.setHappinessLevel(value);
            case "cleanness" -> {
                broadcast(new Message(Type.TO_BATH, " ").toString());
                new Timer().schedule(new TimerTask() {
                    @Override
                    public void run() {
                        rat.setCleannessLevel(value);
                        broadcast(new Message(Type.END_BATH, " ").toString());
                    }
                }, 5_000);
            }
        }
        broadcastRatState();
    }

    private int[] shuffleCards() {
        int[] cards = new int[CARDS_AMOUNT];
        for (int i = 0; i < CARDS_AMOUNT / 2; i++) {
            cards[i * 2] = i;
            cards[i * 2 + 1] = i;
        }

        for (int i = CARDS_AMOUNT - 1; i > 0; i--) {
            int j = (int)(Math.random() * (i + 1));
            int temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
        return cards;
    }

    public void startMemoGame() {
        cardPairs = shuffleCards();
        Arrays.fill(cardsFlipped, false);
        firstCardIndex = -1;
        secondCardIndex = -1;
        firstCardPlayer = -1;
        isMatch = false;
        playerScores = new int[]{0, 0};
        currentTurnPlayer = 0;

        String nickname1 = !players.isEmpty() ? players.get(0).getNickname() : "Игрок 1";
        String nickname2 = players.size() > 1 ? players.get(1).getNickname() : "Игрок 2";
        broadcast(new Message(Type.GAME_START, nickname1 + ";" + nickname2).toString());

        broadcastGameState();
        broadcastCurrentTurn();
    }

    private boolean isGameWon() {
        for (boolean flipped : cardsFlipped) {
            if (!flipped) return false;
        }
        return true;
    }

    public synchronized void cardClick(ClientConnection sender, int cardIndex) {
        if (cardIndex < 0 || cardIndex >= CARDS_AMOUNT) return;
        if (cardsFlipped[cardIndex]) return;

        int playerIndex = players.indexOf(sender);
        if (playerIndex != currentTurnPlayer || isMatch) return;

        if (firstCardIndex == -1) {
            firstCardIndex = cardIndex;
            firstCardPlayer = playerIndex;
            cardsFlipped[cardIndex] = true;
            broadcastGameState();
        } else if (firstCardIndex != cardIndex && playerIndex == firstCardPlayer) {
            secondCardIndex = cardIndex;
            cardsFlipped[cardIndex] = true;
            isMatch = true;
            broadcastGameState();

            final int finalFirstIndex = firstCardIndex;
            final int finalSecondIndex = secondCardIndex;
            final int finalPlayerIndex = firstCardPlayer;

            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return;
                }

                synchronized (Server.this) {
                    boolean cardsMatch = (cardPairs[finalFirstIndex] == cardPairs[finalSecondIndex]);

                    if (cardsMatch) {
                        playerScores[finalPlayerIndex] = playerScores[finalPlayerIndex] + 5;
                    } else {
                        cardsFlipped[finalFirstIndex] = false;
                        cardsFlipped[finalSecondIndex] = false;
                        currentTurnPlayer = 1 - currentTurnPlayer;
                        playerScores[finalPlayerIndex] = playerScores[finalPlayerIndex] - 1;
                    }
                    broadcastScore(finalPlayerIndex, playerScores[finalPlayerIndex]);

                    firstCardIndex = -1;
                    secondCardIndex = -1;
                    firstCardPlayer = -1;
                    isMatch = false;
                    broadcastGameState();
                    broadcastCurrentTurn();

                    if (isGameWon()) {
                        if (Math.max(playerScores[0], playerScores[1]) > 0) {
                            int maxCoins = Math.max(playerScores[0], playerScores[1]);
                            if (playerScores[0] == playerScores[1]) {
                                players.get(0).addCoins(maxCoins);
                                players.get(1).addCoins(maxCoins);
                            } else {
                                ClientConnection winner = playerScores[0] > playerScores[1] ? players.get(0) : players.get(1);
                                winner.addCoins((int) Math.round(maxCoins * 1.5));
                                ClientConnection loser = playerScores[0] > playerScores[1] ? players.get(1) : players.get(0);
                                loser.addCoins(maxCoins / 2);
                            }
                            broadcastCoins(players.get(0));
                            broadcastCoins(players.get(1));
                        }
                        String winnerNickname = playerScores[0] > playerScores[1] ? players.get(0).getNickname() : (playerScores[1] > playerScores[0] ? players.get(1).getNickname() : "Ничья");
                        broadcast(new Message(Type.GAME_END, winnerNickname + ";" + playerScores[0] + ";" + playerScores[1]).toString());
                    }
                }
            }).start();
        }
    }

    public void returnToRat() {
        broadcast(new Message(Type.RETURN_TO_RAT, " ").toString());
    }

    private int getFoodCost(int value) {
        return switch (value) {
            case 1 -> 3;
            case 2 -> 5;
            case 3 -> 7;
            case 4 -> 9;
            default -> 0;
        };
    }

    public void buyClothes(Clothes cloth, int value, ClientConnection client) {
        client.decreaseCoins(value);
        rat.addClothes(cloth);
        broadcastRatState();
        broadcastCoins(client);
    }

    public void putOnClothes(Clothes cloth) {
        rat.setClothes(cloth);
        broadcastRatState();
    }
}
