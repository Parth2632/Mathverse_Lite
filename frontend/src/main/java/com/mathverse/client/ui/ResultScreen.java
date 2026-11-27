package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.logic.QuizSession;
import com.mathverse.client.model.SaveResult;
import com.mathverse.client.model.UserInfo;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.util.Duration;

/**
 * Shown after each round: stars, XP, rank progress, focus power, new badges,
 * and a 10-second guided breathing break (short breaks help children with ADHD refocus).
 * Concepts: inheritance, constructor with super(), animations (Timeline, Sequential/ScaleTransition),
 * overriding onLeave() to stop the timers.
 */
public class ResultScreen extends BaseScreen {

    private static final int BREAK_SECONDS = 10;

    private final QuizSession session;
    private final SaveResult result; // null if saving failed
    private int secondsLeft = BREAK_SECONDS;
    private Timeline countdown;
    private Timeline breathing;

    public ResultScreen(MainApp app, QuizSession session, SaveResult result) {
        super(app, session.getLives() > 0 ? "Round complete!" : "Out of lives - good try!");
        this.session = session;
        this.result = result;
        if (result != null && result.getUser() != null) {
            app.setCurrentUser(result.getUser()); // keep the new XP, rank and badges
        }
    }

    @Override
    protected Node buildContent() {
        HBox content = new HBox(30, buildResultsCard(), buildBreakCard());
        content.setAlignment(Pos.CENTER);
        return content;
    }

    private VBox buildResultsCard() {
        // ----- 0 to 3 stars, popping in one after another -----
        int accuracy = session.getAccuracyPercent();
        int starCount = 0;
        if (accuracy >= 90) {
            starCount = 3;
        } else if (accuracy >= 70) {
            starCount = 2;
        } else if (accuracy >= 40) {
            starCount = 1;
        }
        HBox stars = new HBox(16);
        stars.setAlignment(Pos.CENTER);
        SequentialTransition starAnimation = new SequentialTransition();
        for (int i = 0; i < 3; i++) {
            Polygon star = Effects.star(38, i < starCount);
            star.setScaleX(0);
            star.setScaleY(0);
            stars.getChildren().add(star);
            ScaleTransition grow = new ScaleTransition(Duration.millis(260), star);
            grow.setToX(1);
            grow.setToY(1);
            starAnimation.getChildren().add(grow);
        }
        starAnimation.play();

        Label score = makeLabel(session.getScore() + " / " + session.getAnsweredCount() + " correct", "section-title");
        VBox card = new VBox(14, stars, score);

        if (result == null) {
            card.getChildren().add(makeLabel("Your score could not be saved (server not reachable).", "error-text"));
        } else {
            Label xp = makeLabel("+" + result.getXpEarned() + " XP", "big-number");
            card.getChildren().add(xp);

            UserInfo user = result.getUser();
            ProgressBar rankBar = new ProgressBar(user.getRankProgress());
            rankBar.getStyleClass().add("xp-bar");
            rankBar.setPrefWidth(360);
            card.getChildren().addAll(makeLabel("Rank: " + user.getRank() + "   (" + user.getXp() + " XP)", "subtitle"),
                    rankBar);

            // Focus power = the focus score, shown in a friendly way.
            ProgressBar focusBar = new ProgressBar(result.getFocusScore() / 100.0);
            focusBar.getStyleClass().add("xp-bar");
            focusBar.setPrefWidth(360);
            card.getChildren().addAll(
                    makeLabel("Focus power: " + result.getFocusScore() + " - " + focusMessage(result.getFocusScore()), "subtitle"),
                    focusBar);

            if (!result.getNewBadges().isEmpty()) {
                FlowPane badges = new FlowPane(10, 10);
                badges.setAlignment(Pos.CENTER);
                for (String title : result.getNewBadges()) {
                    HBox badge = new HBox(8, Effects.star(12, true), makeLabel(title, "badge-title"));
                    badge.setAlignment(Pos.CENTER);
                    badge.getStyleClass().add("badge-chip");
                    badges.getChildren().add(badge);
                }
                card.getChildren().addAll(makeLabel("New badge unlocked!", "section-title"), badges);
            }
            celebrateLater(result);
        }
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(520);
        return card;
    }

    /** Confetti and sounds a moment after the screen appears (so the layer has its size). */
    private void celebrateLater(SaveResult saved) {
        PauseTransition wait = new PauseTransition(Duration.millis(600));
        wait.setOnFinished(event -> {
            if (saved.isRankedUp()) {
                Effects.banner(effectsLayer, "RANK UP!");
                Effects.confetti(effectsLayer);
                SoundPlayer.levelUp();
            } else if (!saved.getNewBadges().isEmpty()) {
                Effects.confetti(effectsLayer);
                SoundPlayer.badge();
            } else if (session.getAccuracyPercent() >= 70) {
                Effects.confetti(effectsLayer);
            }
        });
        wait.play();
    }

    private String focusMessage(int focus) {
        if (focus >= 85) {
            return "super focused!";
        } else if (focus >= 60) {
            return "good focus!";
        }
        return "it grows with practice!";
    }

    private VBox buildBreakCard() {
        Label heading = makeLabel("Brain break", "section-title");

        // A circle that slowly grows (breathe in) and shrinks (breathe out).
        Circle bubble = new Circle(46, Color.web("#a78bfa", 0.75));
        bubble.setStroke(Color.web("#ddd6fe"));
        bubble.setStrokeWidth(3);
        Label breatheLabel = makeLabel("Breathe in...", "subtitle");
        breathing = new Timeline(
                new KeyFrame(Duration.ZERO, event -> breatheLabel.setText("Breathe in..."),
                        new KeyValue(bubble.scaleXProperty(), 1.0), new KeyValue(bubble.scaleYProperty(), 1.0)),
                new KeyFrame(Duration.seconds(4), event -> breatheLabel.setText("Breathe out..."),
                        new KeyValue(bubble.scaleXProperty(), 1.6), new KeyValue(bubble.scaleYProperty(), 1.6)),
                new KeyFrame(Duration.seconds(8),
                        new KeyValue(bubble.scaleXProperty(), 1.0), new KeyValue(bubble.scaleYProperty(), 1.0)));
        breathing.setCycleCount(Animation.INDEFINITE);
        breathing.play();

        Label countdownLabel = makeLabel(String.valueOf(secondsLeft), "big-number");

        Button playAgain = makeButton("Play again", "big-button");
        playAgain.setOnAction(event -> app.showScreen(new QuizScreen(app)));
        Button home = makeButton("Home", "ghost-button");
        home.setOnAction(event -> app.showScreen(new HomeScreen(app)));
        VBox buttons = new VBox(12, playAgain, home);
        buttons.setAlignment(Pos.CENTER);
        buttons.setVisible(false); // shown when the break is over

        // Timeline: run the KeyFrame once every second, BREAK_SECONDS times.
        countdown = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            secondsLeft--;
            countdownLabel.setText(String.valueOf(secondsLeft));
        }));
        countdown.setCycleCount(BREAK_SECONDS);
        countdown.setOnFinished(event -> {
            countdownLabel.setText("Ready!");
            buttons.setVisible(true);
            Effects.pop(buttons);
        });
        countdown.play();

        VBox card = new VBox(18, heading, makeLabel("Stretch, look away from the screen, and breathe with the bubble.",
                "small-text"), bubble, breatheLabel, countdownLabel, buttons);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(340);
        return card;
    }

    @Override
    public void onLeave() {
        countdown.stop();
        breathing.stop();
    }
}
