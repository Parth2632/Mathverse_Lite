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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Polygon;
import javafx.util.Duration;

import java.io.File;

/**
 * Shown after each round: stars, XP, rank progress, focus power, new badges,
 * and a 7-second breathing break with a buddy that grows and shrinks with the breath.
 * Concepts: inheritance, constructor with super(), animations (Timeline, Sequential/ScaleTransition),
 * overriding onLeave() to stop the timers.
 */
public class ResultScreen extends BaseScreen {

    // One deep breath (7 s): in 2 s, hold 2 s, out 3 s - breathing out longest is the calming part
    private static final int IN_SECONDS = 2;
    private static final int HOLD_SECONDS = 2;
    private static final int OUT_SECONDS = 3;
    private static final int BREAK_SECONDS = IN_SECONDS + HOLD_SECONDS + OUT_SECONDS;

    private final QuizSession session;
    private final SaveResult result; // null if saving failed
    private int secondsLeft = BREAK_SECONDS;
    private Timeline countdown;
    private Timeline breathing;      // grows and shrinks the buddy with the breath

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
            rankBar.setMinWidth(360);
            card.getChildren().addAll(makeLabel("Rank: " + user.getRank() + "   (" + user.getXp() + " XP)", "subtitle"),
                    rankBar);

            // Focus power = the focus score, with what it is made of, so it is never a "magic number".
            ProgressBar focusBar = new ProgressBar(result.getFocusScore() / 100.0);
            focusBar.getStyleClass().add("xp-bar");
            focusBar.setPrefWidth(360);
            focusBar.setMinWidth(360);
            String parts = "On task " + result.getFocusOnTask() + "  •  Steady speed " + result.getFocusConsistency()
                    + "  •  Careful " + result.getFocusCareful() + "  •  Stamina " + result.getFocusStamina();
            if (result.getFocusAlertness() != null) {
                parts += "  •  Alert " + result.getFocusAlertness();
            }
            card.getChildren().addAll(
                    makeLabel("Focus power: " + result.getFocusScore() + " - " + focusMessage(result.getFocusScore()), "subtitle"),
                    focusBar,
                    makeLabel(parts, "small-text"),
                    makeLabel("Confidence: " + result.getFocusConfidence()
                            + ". A short round can't prove perfect focus, so scores stay below 100.", "small-text"));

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

    /**
     * A short 7-second breathing break: breathe in for 2 s, hold for 2 s, breathe out for 3 s.
     * The character grows while breathing in, stays big while holding, and shrinks while breathing out,
     * so the child can follow it. Slow breathing is a simple, well-known way to calm down and refocus.
     */
    private VBox buildBreakCard() {
        Label heading = makeLabel("Breathing break", "section-title");
        ImageView buddy = makeBuddyImage();
        Label stepLabel = makeLabel("Breathe in through your nose...", "subtitle");
        Label countdownLabel = makeLabel(String.valueOf(IN_SECONDS), "big-number");

        Button playAgain = makeButton("Play again", "big-button");
        playAgain.setOnAction(event -> app.startRound());
        Button home = makeButton("Home", "ghost-button");
        home.setOnAction(event -> app.showScreen(new HomeScreen(app)));
        VBox buttons = new VBox(12, playAgain, home);
        buttons.setAlignment(Pos.CENTER);
        buttons.setVisible(false); // shown when the break is over

        // The character's size follows the breath: KeyValues are animated between the KeyFrames.
        breathing = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(buddy.scaleXProperty(), 1.0), new KeyValue(buddy.scaleYProperty(), 1.0)),
                new KeyFrame(Duration.seconds(IN_SECONDS),
                        new KeyValue(buddy.scaleXProperty(), 1.12), new KeyValue(buddy.scaleYProperty(), 1.12)),
                new KeyFrame(Duration.seconds(IN_SECONDS + HOLD_SECONDS),
                        new KeyValue(buddy.scaleXProperty(), 1.12), new KeyValue(buddy.scaleYProperty(), 1.12)),
                new KeyFrame(Duration.seconds(BREAK_SECONDS),
                        new KeyValue(buddy.scaleXProperty(), 1.0), new KeyValue(buddy.scaleYProperty(), 1.0)));
        breathing.play();

        // Once a second: show which step we are in and how many seconds are left in that step.
        countdown = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            secondsLeft--;
            int elapsed = BREAK_SECONDS - secondsLeft;
            if (elapsed < IN_SECONDS) {
                stepLabel.setText("Breathe in through your nose...");
                countdownLabel.setText(String.valueOf(IN_SECONDS - elapsed));
            } else if (elapsed < IN_SECONDS + HOLD_SECONDS) {
                stepLabel.setText("Hold your breath...");
                countdownLabel.setText(String.valueOf(IN_SECONDS + HOLD_SECONDS - elapsed));
            } else {
                stepLabel.setText("Breathe out slowly through your mouth...");
                countdownLabel.setText(String.valueOf(Math.max(1, BREAK_SECONDS - elapsed)));
            }
        }));
        countdown.setCycleCount(BREAK_SECONDS);
        countdown.setOnFinished(event -> {
            stepLabel.setText("Well done! Feeling calm?");
            countdownLabel.setText("Ready!");
            buttons.setVisible(true);
            Effects.pop(buttons);
        });
        countdown.play();

        StackPane buddyHolder = new StackPane(buddy);   // fixed space: the picture grows inside it
        buddyHolder.setMinSize(240, 220);
        buddyHolder.setPrefSize(240, 220);
        VBox card = new VBox(12, heading, makeLabel("One deep breath with the buddy: in 2, hold 2, out 3.", "small-text"),
                buddyHolder, stepLabel, countdownLabel, buttons);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(380);
        return card;
    }

    /**
     * The breathing buddy. Personal pictures in frontend/custom-images/ (kept on this computer only,
     * not uploaded to GitHub) are used first: an animated breathe-buddy.gif (JavaFX plays GIFs by itself),
     * then breathe-buddy.png. Otherwise the stretching picture that comes with the project.
     */
    private ImageView makeBuddyImage() {
        File gif = new File("custom-images", "breathe-buddy.gif");
        File png = new File("custom-images", "breathe-buddy.png");
        Image picture;
        if (gif.exists()) {
            picture = new Image(gif.toURI().toString());
        } else if (png.exists()) {
            picture = new Image(png.toURI().toString());
        } else {
            picture = new Image(ResultScreen.class.getResource("/images/stretch-buddies.png").toExternalForm());
        }
        ImageView view = new ImageView(picture);
        view.setFitWidth(200);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }

    @Override
    public void onLeave() {
        countdown.stop();
        breathing.stop();
    }
}
