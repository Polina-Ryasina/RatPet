package screens.dialogs;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import styles.Styles;

import static screens.BaseScreen.getApp;

public class EventLog {

    public static String eventLog = "";

    public static void showEventLog() {
                Font.loadFont(EventLog.class.getResourceAsStream("/fonts/PressStart2P-Regular.ttf"), 12);

        Stage dialogStage = new Stage();
        dialogStage.setTitle("Журнал событий");
        dialogStage.setResizable(false);
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.initOwner(getApp().getStage());

        ImageView background = new ImageView(new Image(EventLog.class.getResource("/images/event_log_background.png").toExternalForm()));
        background.setFitWidth(650);
        background.setFitHeight(800);
        background.setPreserveRatio(false);

        Label title = new Label("ЖУРНАЛ СОБЫТИЙ");
        Styles.setEventLogScreenTitleStyle(title);

        VBox logBox = new VBox();
        for (String line : eventLog.split("\n")) {
            Label logLine = new Label(line);
            Styles.setEventLogScreenLogStyle(logLine);
            logLine.setWrapText(true);
            logBox.getChildren().add(logLine);
        }

        ScrollPane scrollPane = new ScrollPane(logBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        Button closeButton = new Button("Закрыть");
        Styles.setButtonStyle(closeButton);
        closeButton.setOnAction(e -> dialogStage.close());

        VBox content = new VBox(5, title, scrollPane, closeButton);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(120, 80, 100, 80));
        content.setMaxWidth(600);
        content.setMaxHeight(800);

        StackPane main = new StackPane(background, content);

        Scene dialogScene = new Scene(main, 650, 800);
        dialogStage.setScene(dialogScene);
        dialogStage.show();
    }

    public static void addEventLog(String event) {
        eventLog += event;
    }
}
