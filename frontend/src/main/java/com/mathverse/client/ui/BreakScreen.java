package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.logic.QuizSession;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.util.Duration;

/**
 * Shown after each session: stars for the score and a 10-second break countdown.
 * Short breaks help children with ADHD stay focused.
 * Concepts: inheritance, constructor with super(), timers (Timeline), overriding onLeave().
 */
public class BreakScreen extends BaseScreen {

    private static final int BREAK_SECONDS = 10;

    private final QuizSession session;
    private final boolean saved;
    private int secondsLeft = BREAK_SECONDS;
    private Label countdownLabel;
    private Timeline countdown;

    public BreakScreen(MainApp app, QuizSession session, boolean saved) {
        super(app, "Great work!");
        this.session = session;
        this.saved = saved;
    }

    @Override
    protected Node buildContent() {
        int score = session.getScore();
        int total = QuizSession.QUESTIONS_PER_SESSION;

        Label scoreLabel = makeLabel("You got " + score + " out of " + total + "!", 36);

        // One star per question: gold if correct, grey otherwise.
        HBox stars = new HBox(8);
        stars.setAlignment(Pos.CENTER);
        for (int i = 0; i < total; i++) {
            stars.getChildren().add(makeStar(i < score));
        }

        countdownLabel = makeLabel("", 26);
        countdownLabel.setTextFill(Color.web("#3B5BA5"));
        updateCountdownText();

        Button playAgain = makeButton("Play again");
        playAgain.setOnAction(event -> app.showScreen(new QuizScreen(app)));
        Button logout = makeButton("Log out");
        logout.setOnAction(event -> app.logout());
        HBox buttons = new HBox(20, playAgain, logout);
        buttons.setAlignment(Pos.CENTER);
        buttons.setVisible(false); // appear when the break is over

        VBox content = new VBox(30, scoreLabel, stars, countdownLabel, buttons);
        if (!saved) {
            content.getChildren().add(makeLabel("(Result could not be saved.)", 16));
        }
        content.setAlignment(Pos.CENTER);

        // Timeline: run the KeyFrame once every second, BREAK_SECONDS times.
        countdown = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            secondsLeft--;
            updateCountdownText();
        }));
        countdown.setCycleCount(BREAK_SECONDS);
        countdown.setOnFinished(event -> {
            countdownLabel.setText("Break over! Ready for more?");
            buttons.setVisible(true);
        });
        countdown.play();

        return content;
    }

    private void updateCountdownText() {
        countdownLabel.setText("Break time: stretch your arms and look out of the window... " + secondsLeft);
    }

    /** Draws a 5-pointed star: 10 corners, switching between an outer and an inner radius. */
    private Polygon makeStar(boolean filled) {
        Polygon star = new Polygon();
        for (int i = 0; i < 10; i++) {
            double radius = (i % 2 == 0) ? 24 : 10;
            double angle = Math.PI / 5 * i - Math.PI / 2;
            star.getPoints().add(radius * Math.cos(angle));
            star.getPoints().add(radius * Math.sin(angle));
        }
        star.setFill(filled ? Color.GOLD : Color.LIGHTGRAY);
        star.setStroke(Color.DARKGOLDENROD);
        return star;
    }

    @Override
    public void onLeave() {
        countdown.stop();
    }
}
