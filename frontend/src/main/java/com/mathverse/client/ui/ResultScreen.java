package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.logic.QuizSession;
import com.mathverse.client.model.SaveResult;
import com.mathverse.client.model.UserInfo;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;

/**
 * Shown after each round: stars, XP, rank progress, focus power, new badges,
 * and a 10-second stretch break with a moving stick figure (short active breaks help children refocus).
 * Concepts: inheritance, constructor with super(), animations (Timeline, Sequential/ScaleTransition),
 * overriding onLeave() to stop the timers.
 */
public class ResultScreen extends BaseScreen {

    private static final int BREAK_SECONDS = 10;
    private static final String[] MOVES = {"Reach up high!", "Arms out like a plane!", "Hands on shoulders - roll them!"};
    private static final Color FIGURE_COLOUR = Color.web("#2563eb");

    private final QuizSession session;
    private final SaveResult result; // null if saving failed
    private int secondsLeft = BREAK_SECONDS;
    private Timeline countdown;
    private ScaleTransition bounce;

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
        Label heading = makeLabel("Stretch break!", "section-title");

        // A stick figure that shows each move. It bounces gently so the child copies it.
        StackPane figureHolder = new StackPane(makeStickFigure(0));
        figureHolder.setPrefSize(150, 150);
        Label moveLabel = makeLabel(MOVES[0], "subtitle");
        bounce = new ScaleTransition(Duration.millis(600), figureHolder);
        bounce.setToX(1.05);
        bounce.setToY(1.05);
        bounce.setAutoReverse(true);
        bounce.setCycleCount(Animation.INDEFINITE);
        bounce.play();

        Label countdownLabel = makeLabel(String.valueOf(secondsLeft), "big-number");

        Button playAgain = makeButton("Play again", "big-button");
        playAgain.setOnAction(event -> app.showScreen(new QuizScreen(app)));
        Button home = makeButton("Home", "ghost-button");
        home.setOnAction(event -> app.showScreen(new HomeScreen(app)));
        VBox buttons = new VBox(12, playAgain, home);
        buttons.setAlignment(Pos.CENTER);
        buttons.setVisible(false); // shown when the break is over

        // Timeline: run the KeyFrame once every second, BREAK_SECONDS times.
        // Every 4 seconds the next move is shown (moves 0, 1, 2).
        countdown = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            secondsLeft--;
            countdownLabel.setText(String.valueOf(secondsLeft));
            int move = Math.min(MOVES.length - 1, (BREAK_SECONDS - secondsLeft) / 4);
            if (!moveLabel.getText().equals(MOVES[move])) {
                moveLabel.setText(MOVES[move]);
                figureHolder.getChildren().setAll(makeStickFigure(move));
            }
        }));
        countdown.setCycleCount(BREAK_SECONDS);
        countdown.setOnFinished(event -> {
            countdownLabel.setText("Ready!");
            moveLabel.setText("Great stretching!");
            bounce.stop();
            buttons.setVisible(true);
            Effects.pop(buttons);
        });
        countdown.play();

        VBox card = new VBox(14, heading, makeLabel("Stand up and copy the moves.", "small-text"),
                figureHolder, moveLabel, countdownLabel, buttons);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(340);
        return card;
    }

    /** Draws a stick figure from a circle and lines. move 0 = arms up, 1 = arms out, 2 = hands on shoulders. */
    private Group makeStickFigure(int move) {
        Group figure = new Group();
        figure.getChildren().add(new Circle(60, 20, 15, FIGURE_COLOUR));      // head
        figure.getChildren().add(limb(60, 36, 60, 92));                       // body
        figure.getChildren().add(limb(60, 92, 40, 140));                      // left leg
        figure.getChildren().add(limb(60, 92, 80, 140));                      // right leg
        if (move == 0) {                                                      // reach up high
            figure.getChildren().add(limb(60, 46, 22, 0));
            figure.getChildren().add(limb(60, 46, 98, 0));
        } else if (move == 1) {                                               // arms out like a plane
            figure.getChildren().add(limb(60, 50, 6, 50));
            figure.getChildren().add(limb(60, 50, 114, 50));
        } else {                                                              // hands on shoulders
            figure.getChildren().add(limb(60, 50, 30, 66));
            figure.getChildren().add(limb(30, 66, 46, 44));
            figure.getChildren().add(limb(60, 50, 90, 66));
            figure.getChildren().add(limb(90, 66, 74, 44));
        }
        return figure;
    }

    private Line limb(double x1, double y1, double x2, double y2) {
        Line line = new Line(x1, y1, x2, y2);
        line.setStroke(FIGURE_COLOUR);
        line.setStrokeWidth(8);
        line.setStrokeLineCap(StrokeLineCap.ROUND);
        return line;
    }

    @Override
    public void onLeave() {
        countdown.stop();
        bounce.stop();
    }
}
