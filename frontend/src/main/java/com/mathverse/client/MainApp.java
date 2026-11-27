package com.mathverse.client;

import com.mathverse.client.model.UserInfo;
import com.mathverse.client.ui.BaseScreen;
import com.mathverse.client.ui.LoginScreen;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

/**
 * Starts the JavaFX desktop app and switches between screens.
 * Concepts: inheritance (extends Application), overriding start(), JavaFX Application Thread.
 * JavaFX calls start() on its own UI thread, the "JavaFX Application Thread".
 */
public class MainApp extends Application {

    private final ApiClient api = new ApiClient();
    private Stage stage;
    private Scene scene;
    private BaseScreen currentScreen;
    private UserInfo currentUser;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        // Load the free "Bangers" comic font so the CSS can use -fx-font-family: "Bangers".
        Font.loadFont(MainApp.class.getResourceAsStream("/fonts/Bangers-Regular.ttf"), 20);
        scene = new Scene(new StackPane(), 1120, 780);
        // Load our CSS file from src/main/resources/styles.css
        scene.getStylesheets().add(MainApp.class.getResource("/styles.css").toExternalForm());
        stage.setTitle("MathVerse Lite");
        stage.setMinWidth(1000);
        stage.setMinHeight(740);
        stage.setScene(scene);
        showScreen(new LoginScreen(this));
        stage.show();
    }

    /** Replaces the current screen. The old screen can stop its timers in onLeave(). */
    public void showScreen(BaseScreen screen) {
        if (currentScreen != null) {
            currentScreen.onLeave();
        }
        currentScreen = screen;
        scene.setRoot(screen.createView());
    }

    public void logout() {
        currentUser = null;
        showScreen(new LoginScreen(this));
    }

    public ApiClient getApi() { return api; }
    public Stage getStage() { return stage; }
    public UserInfo getCurrentUser() { return currentUser; }
    public void setCurrentUser(UserInfo currentUser) { this.currentUser = currentUser; }

    public static void main(String[] args) {
        launch(args); // starts JavaFX, which then calls start()
    }
}
