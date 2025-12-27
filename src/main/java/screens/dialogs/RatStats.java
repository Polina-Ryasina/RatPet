package screens.dialogs;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import styles.Styles;

import static screens.BaseScreen.getApp;

public class RatStats {

    public static void showRatStats() {
        Stage stage = new Stage();
        stage.setTitle("Статус крысы");
        stage.setResizable(false);
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(getApp().getStage());

        ImageView background = new ImageView(new Image(RatStats.class.getResource("/images/rat_stats_background.png").toExternalForm()));
        background.setFitWidth(500);
        background.setFitHeight(500);
        background.setPreserveRatio(false);

        VBox stats = new VBox(15);
        stats.setAlignment(Pos.CENTER);
        stats.setPadding(new Insets(50, 30, 30, 30));

        HBox hungerRow = createStatRow("Сытость", getApp().getRat().getHungerLevel(), "hunger");
        stats.getChildren().add(hungerRow);

        HBox happinessRow = createStatRow("Счастье", getApp().getRat().getHappinessLevel(), "happiness");
        stats.getChildren().add(happinessRow);

        HBox cleannessRow = createStatRow("Чистота", getApp().getRat().getCleannessLevel(), "cleanness");
        stats.getChildren().add(cleannessRow);

        HBox energyRow = createStatRow("Энергия", getApp().getRat().getEnergyLevel(), "energy");
        stats.getChildren().add(energyRow);

        Button closeButton = new Button("Закрыть");
        Styles.setButtonStyle(closeButton);
        closeButton.setOnAction(e -> stage.close());

        VBox content = new VBox(40, stats, closeButton);
        content.setAlignment(Pos.TOP_CENTER);
        content.setPadding(new Insets(20));

        StackPane main = new StackPane(background, content);
        main.setPrefSize(500, 500);

        Scene scene = new Scene(main, 500, 400);
        stage.setScene(scene);
        stage.show();
    }

    private static HBox createStatRow(String labelText, int level, String path_part) {
        Label label = new Label(labelText);
        Styles.setStatsScreenItemStyle(label);
        HBox.setHgrow(label, Priority.NEVER);

        HBox iconsBox = new HBox(5);
        iconsBox.setAlignment(Pos.CENTER_RIGHT);

        for (int i = 1; i <= 5; i++) {
            ImageView icon = new ImageView();
            icon.setFitWidth(36);
            icon.setFitHeight(36);

            if (i <= level) {
                icon.setImage(new Image(RatStats.class.getResource("/images/stats/" + path_part + "_full.png").toExternalForm()));
            } else {
                icon.setImage(new Image(RatStats.class.getResource("/images/stats/" + path_part + "_low.png").toExternalForm()));
            }
            iconsBox.getChildren().add(icon);
        }

        HBox row = new HBox(80, label, iconsBox);
        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

}
