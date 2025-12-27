package screens;

import client.Client;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import models.Rat;
import screens.connections.ConnectRoomScreen;
import screens.connections.CreateRoomScreen;
import screens.connections.MainScreen;
import screens.rooms.*;

public class BasicApplication extends Application {

    private Stage stage;
    private Client client;
    private final Rat rat = new Rat();

    private MainScreen mainScreen;
    private ConnectRoomScreen connectRoomScreen;
    private CreateRoomScreen createRoomScreen;
    private GameRoomScreen gameRoomScreen;
    private BathRoomScreen bathRoomScreen;
    private BedRoomScreen bedRoomScreen;
    private KitchenRoomScreen kitchenRoomScreen;
    private WardrobeRoomScreen wardrobeRoomScreen;
    private MemoGameScreen memoGameScreen;

    private BorderPane borderPane;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("RatPet");
        stage.setOnCloseRequest(event -> {
            if (client != null) client.disconnect();
            Platform.exit();
            System.exit(0);
        });

        BaseScreen.setApp(this);

        mainScreen = new MainScreen();
        connectRoomScreen = new ConnectRoomScreen();
        createRoomScreen = new CreateRoomScreen();
        gameRoomScreen = new GameRoomScreen();
        bathRoomScreen = new BathRoomScreen();
        bedRoomScreen = new BedRoomScreen();
        kitchenRoomScreen = new KitchenRoomScreen();
        wardrobeRoomScreen = new WardrobeRoomScreen();
        memoGameScreen = new MemoGameScreen();

        gameRoomScreen.getView();
        bathRoomScreen.getView();
        bedRoomScreen.getView();
        kitchenRoomScreen.getView();
        wardrobeRoomScreen.getView();

        borderPane = new BorderPane();

        Scene scene = new Scene(borderPane);
        stage.setScene(scene);
        stage.show();
        setView(mainScreen);
    }

    public Stage getStage() {
        return stage;
    }

    public void setClient(Client client) { this.client = client; }

    public Client getClient() { return client; }

    public Rat getRat() { return rat; }

    public void setView(BaseScreen view) { borderPane.setCenter(view.getView()); }

    public MainScreen getMainScreen() { return mainScreen; }

    public ConnectRoomScreen getConnectRoomScreen() { return connectRoomScreen; }

    public CreateRoomScreen getCreateRoomScreen() { return createRoomScreen; }

    public GameRoomScreen getGameRoomScreen() { return gameRoomScreen; }

    public BathRoomScreen getBathRoomScreen() { return bathRoomScreen; }

    public BedRoomScreen getBedRoomScreen() { return bedRoomScreen; }

    public KitchenRoomScreen getKitchenRoomScreen() { return kitchenRoomScreen; }

    public WardrobeRoomScreen getWardrobeRoomScreen() { return wardrobeRoomScreen; }

    public MemoGameScreen getMemoGameScreen() { return memoGameScreen; }

    public void resetMemoGameScreen() {
        memoGameScreen = new MemoGameScreen();
    }
}
