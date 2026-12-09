package com.blockhire.desktop;

import com.blockhire.desktop.ui.auth.LoginView;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryStage;
    private static final String STYLESHEET = "/css/theme.css";

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("BlockHire - University Placement Management");
        // Kept at exactly the floor this phase specifies — the app must
        // remain fully usable at this size, not just launchable at it.
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(750);

        setRoot(new LoginView().build());
        primaryStage.show();
    }

    /** Swaps the visible screen. Every view's build() returns a Parent passed here. */
    public static void setRoot(Parent root) {
        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(root, 1366, 820);
            attachStylesheet(scene);
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
    }

    private static void attachStylesheet(Scene scene) {
        String css = MainApp.class.getResource(STYLESHEET).toExternalForm();
        if (!scene.getStylesheets().contains(css)) {
            scene.getStylesheets().add(css);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}