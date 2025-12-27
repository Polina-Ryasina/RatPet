package styles;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class Styles {

    public static void setMainScreenTitleStyle(Label title) {
        title.setStyle("""
                -fx-font-family: 'Press Start 2P', monospace;
                -fx-font-size: 128px;
                -fx-font-weight: bold;
                -fx-text-fill: #dda809;
                -fx-padding: 20;
                """);
    }

    public static void setErrorStyle(Label error) {
        error.setStyle("""
                -fx-font-family: 'Press Start 2P', monospace;
                -fx-font-size: 24px;
                -fx-font-weight: bold;
                -fx-text-fill: red;
                -fx-padding: 20;
                """);
    }

    public static void setButtonStyle(Button button) {
        button.setStyle("""
                -fx-background-color: #e07d10;
                -fx-text-fill: #8d4323;
                -fx-font-family: 'Press Start 2P', monospace;
                -fx-font-size: 18px;
                -fx-font-weight: normal;
                -fx-padding: 12 24;
                -fx-background-radius: 8;
                -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 8, 0.0, 4, 4);
                """);

        button.setOnMouseEntered(e -> {
            button.setScaleX(1.05);
            button.setScaleY(1.05);
            button.setStyle("""
                    -fx-background-color: #d6730e;
                    -fx-text-fill: #8d4323;
                    -fx-font-family: 'Press Start 2P', monospace;
                    -fx-font-size: 18px;
                    -fx-font-weight: normal;
                    -fx-padding: 12 24;
                    -fx-background-radius: 8;
                    -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 10, 0.0, 4, 4);
                    """);
        });

        button.setOnMouseExited(e -> {
            button.setScaleX(1.0);
            button.setScaleY(1.0);
            setButtonStyle(button);
        });

        button.setOnMousePressed(e -> {
            button.setScaleX(0.95);
            button.setScaleY(0.95);
        });

        button.setOnMouseReleased(e -> {
            button.setScaleX(1.05);
            button.setScaleY(1.05);
        });
    }

    public static void setRoomConnectionScreensTitleStyle(Label title) {
        title.setStyle("""
                -fx-font-family: 'Press Start 2P', monospace;
                -fx-font-size: 64px;
                -fx-font-weight: bold;
                -fx-text-fill: #dda809;
                -fx-padding: 20;
                """);
    }

    public static void setTextFieldStyle(TextField textField) {
        textField.setStyle("""
            -fx-background-color: rgba(253,208,86,0.79);
            -fx-border-color: #e07d10;
            -fx-text-fill: #333;
            -fx-font-family: 'Press Start 2P', monospace;
            -fx-font-size: 16px;
            -fx-font-weight: normal;
            -fx-padding: 12 16;
            -fx-background-radius: 8;
            -fx-border-width: 3;
            -fx-border-radius: 8;
            -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 6, 0.0, 2, 2);
            -fx-prompt-text-fill: #8d4323;
            """);

        textField.setOnMouseEntered(e -> textField.setStyle("""
            -fx-background-color: rgba(253,208,86,0.79);
            -fx-border-color: #e07d10;
            -fx-text-fill: #333;
            -fx-font-family: 'Press Start 2P', monospace;
            -fx-font-size: 16px;
            -fx-font-weight: normal;
            -fx-padding: 12 16;
            -fx-background-radius: 8;
            -fx-border-width: 3;
            -fx-border-radius: 8;
            -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 8, 0.0, 2, 2);
            -fx-prompt-text-fill: #8d4323;
            """));

        textField.setOnMouseExited(e -> setTextFieldStyle(textField));

        textField.focusedProperty().addListener((obs, old, focused) -> {
            if (focused) {
                textField.setStyle("""
                    -fx-background-color: rgba(253,208,86,0.79);
                    -fx-border-color: #e07d10;
                    -fx-text-fill: #333;
                    -fx-font-family: 'Press Start 2P', monospace;
                    -fx-font-size: 16px;
                    -fx-font-weight: normal;
                    -fx-padding: 12 16;
                    -fx-background-radius: 8;
                    -fx-border-width: 3;
                    -fx-border-radius: 8;
                    -fx-effect: dropshadow(three-pass-box, rgba(224,125,16,0.4), 10, 0.0, 2, 2);
                    -fx-prompt-text-fill: #8d4323;
                    """);
            } else {
                setTextFieldStyle(textField);
            }
        });
    }

    public static void setEventLogScreenTitleStyle(Label title) {
        title.setStyle("""
                -fx-font-family: 'Press Start 2P', monospace;
                -fx-font-size: 20px;
                -fx-font-weight: bold;
                -fx-text-fill: #dda809;
                -fx-padding: 20;
                """);
    }

    public static void setEventLogScreenLogStyle(Label text) {
        text.setStyle("""
                -fx-font-family: 'Press Start 2P', monospace;
                -fx-font-size: 14px;
                -fx-text-fill: #8d4323;
                -fx-background-color: transparent;
                """);
    }

    public static void setStatsScreenItemStyle(Label text) {
        text.setStyle("""
                -fx-font-family: 'Press Start 2P', monospace;
                -fx-font-size: 16px;
                -fx-text-fill: #8d4323;
                -fx-background-color: transparent;
                """);
    }

    public static void setRoomButtonsStyle(Button button) {
        button.setPrefWidth(330);
        setButtonStyle(button);
    }
}
