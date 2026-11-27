package com.mathverse.client;

import com.mathverse.client.model.SettingsData;
import com.mathverse.client.model.UserInfo;
import com.mathverse.client.ui.QuizScreen;
import com.mathverse.client.ui.BaseScreen;
import com.mathverse.client.ui.LoginScreen;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.Optional;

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
        // Closing the window in the middle of a round: save what was played so far.
        stage.setOnCloseRequest(event -> {
            if (currentScreen != null) {
                currentScreen.saveBeforeLeaving();
            }
        });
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

    /**
     * Starts a new round. First fetches the parent's newest settings. If the parent allowed the
     * webcam, the CHILD is asked too (consent from both). The camera is only used if both said yes.
     */
    public void startRound() {
        SettingsData latest = api.getSettings(currentUser.getId());
        if (latest != null) {
            currentUser.setSettings(latest);
        }
        boolean useCamera = false;
        if (currentUser.getSettings().isCameraAllowed()) {
            ButtonType yes = new ButtonType("OK, use the camera", ButtonBar.ButtonData.YES);
            ButtonType no = new ButtonType("Play without camera", ButtonBar.ButtonData.NO);
            Alert ask = new Alert(Alert.AlertType.CONFIRMATION,
                    "Your parent turned on the focus camera. During the round it only checks if you are "
                            + "looking at the screen. No video is recorded or saved, and the camera "
                            + "switches off when the round ends.", yes, no);
            ask.setTitle("Focus camera");
            ask.setHeaderText("Can the focus camera watch this round?");
            Optional<ButtonType> answer = ask.showAndWait(); // Optional = "maybe there is an answer"
            useCamera = answer.isPresent() && answer.get() == yes;
        }
        showScreen(new QuizScreen(this, useCamera));
    }

    public void logout() {
        if (currentScreen != null) {
            currentScreen.saveBeforeLeaving(); // e.g. an unfinished round is saved, not lost
        }
        currentUser = null;
        showScreen(new LoginScreen(this));
    }

    public ApiClient getApi() { return api; }
    public BaseScreen getCurrentScreen() { return currentScreen; }
    public Stage getStage() { return stage; }
    public UserInfo getCurrentUser() { return currentUser; }
    public void setCurrentUser(UserInfo currentUser) { this.currentUser = currentUser; }

    public static void main(String[] args) {
        launch(args); // starts JavaFX, which then calls start()
    }
}
