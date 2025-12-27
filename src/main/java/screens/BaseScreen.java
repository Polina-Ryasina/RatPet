package screens;

import javafx.scene.Parent;

public abstract class BaseScreen {

    private static BasicApplication app;

    public static BasicApplication getApp() {
        return app;
    }

    public static void setApp(BasicApplication app) {
        BaseScreen.app = app;
    }

    public abstract Parent getView();
}
