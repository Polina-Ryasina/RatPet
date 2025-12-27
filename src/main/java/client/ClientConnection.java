package client;

import message.Message;
import message.Type;
import models.Clothes;
import server.Server;

import java.net.Socket;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

public class ClientConnection implements Runnable {

    private final Socket socket;
    private final Server server;
    private String nickname;
    private int coins = 0;
    private BufferedReader in;
    private PrintWriter out;

    public ClientConnection(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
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
                    case CONNECT -> {
                        if (server.addPlayer(text, this)) {
                        } else {
                            close();
                            return;
                        }
                    }
                    case TO_KITCHEN_ROOM -> server.moveToKitchen();
                    case TO_WARDROBE_ROOM -> server.moveToWardrobe();
                    case TO_GAME_ROOM -> server.moveToGame();
                    case TO_BATH_ROOM -> server.moveToBath();
                    case TO_BED_ROOM -> server.moveToBed();
                    case GAME_CARD_CLICK -> server.cardClick(this, Integer.parseInt(text));
                    case GAME_START -> server.startMemoGame();
                    case RETURN_TO_RAT -> server.returnToRat();
                    case PARAMETERS_INCREASING -> {
                        String[] parts = message.getMessage().split(":");
                        if (parts.length == 2) {
                            String stat = parts[0];
                            int value = Integer.parseInt(parts[1]);
                            server.increaseParameters(stat, value, this);
                        }
                    }
                    case BUY_CLOTHES -> {
                        String[] parts = message.getMessage().split(":");
                        if (parts.length == 2) {
                            int value = Integer.parseInt(parts[1]);
                            server.buyClothes(Clothes.fromValue(parts[0]), value, this);
                        }
                    }
                    case WEAR_CLOTHES -> server.putOnClothes(Clothes.fromValue(text));
                }
            }
        } catch (IOException e) {
            System.out.println("Клиент отключился");
        } finally {
            close();
        }
    }

    public void sendMessage(String message) {
        out.println(message);
    }

    private void close() {
        try {
            in.close();
            out.close();
            socket.close();
            server.removePlayer(this);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public String getNickname() { return nickname; }

    public void setNickname(String nickname) { this.nickname = nickname; }

    public int getCoins() { return coins; }

    public void addCoins(int amount) { coins += amount; }

    public void decreaseCoins(int amount) { coins -= amount; }

}
