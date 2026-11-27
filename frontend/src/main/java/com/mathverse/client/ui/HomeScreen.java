package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.logic.QuizSession;
import com.mathverse.client.model.BadgeInfo;
import com.mathverse.client.model.SettingsData;
import com.mathverse.client.model.TopicMasteryData;
import com.mathverse.client.model.UserInfo;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

import java.util.List;

/**
 * The student's home screen: rank, XP progress, badges, BKT skill map and a big PLAY button.
 * Concepts: inheritance, overriding, collections, animations, background thread + Platform.runLater.
 */
public class HomeScreen extends BaseScreen {

    private ScaleTransition playPulse;
    private VBox skillRows;

    public HomeScreen(MainApp app) {
        super(app, "Hi, " + app.getCurrentUser().getUsername() + "!");
    }

    @Override
    protected Node buildContent() {
        UserInfo user = app.getCurrentUser();

        // ----- rank and XP -----
        Label rankLabel = makeLabel(user.getRank(), "big-number");
        Label xpText;
        if (user.getNextRankXp() == null) {
            xpText = makeLabel(user.getXp() + " XP - top rank reached!", "subtitle");
        } else {
            xpText = makeLabel(user.getXp() + " / " + user.getNextRankXp() + " XP to the next rank", "subtitle");
        }
        ProgressBar xpBar = new ProgressBar(user.getRankProgress());
        xpBar.getStyleClass().add("xp-bar");
        xpBar.setPrefWidth(420);
        VBox rankCard = new VBox(8, makeLabel("YOUR RANK", "small-text"), rankLabel, xpBar, xpText);
        rankCard.getStyleClass().add("card");
        rankCard.setAlignment(Pos.CENTER);

        // ----- play -----
        Button playButton = makeButton("PLAY", "big-button");
        playButton.getStyleClass().add("play-button");
        playButton.setOnAction(event -> app.startRound()); // asks about the camera first, if allowed
        playPulse = Effects.pulse(playButton);
        SettingsData settings = user.getSettings();
        String timer = settings.getTimerSeconds() == 0 ? "no timer" : settings.getTimerSeconds() + " s each";
        Label rules = makeLabel(settings.getQuestionsPerRound() + " questions  •  " + QuizSession.START_LIVES
                + " lives  •  " + timer + "  •  keys 1-4 work too", "small-text");
        // Tell the child honestly whether the focus camera may be used.
        Label camera = makeLabel(settings.isCameraAllowed()
                ? "Focus camera: allowed by your parent (you'll be asked before each round)"
                : "Focus camera: off", "small-text");
        VBox playBox = new VBox(10, playButton, rules, camera);
        playBox.setAlignment(Pos.CENTER);

        HBox top = new HBox(40, rankCard, playBox);
        top.setAlignment(Pos.CENTER);

        // ----- badges -----
        FlowPane badgeGrid = new FlowPane(12, 12);
        badgeGrid.setAlignment(Pos.CENTER);
        badgeGrid.setPrefWrapLength(640); // 4 badges per row
        int unlockedCount = 0;
        for (BadgeInfo badge : user.getBadges()) {
            badgeGrid.getChildren().add(makeBadgeTile(badge));
            if (badge.isUnlocked()) {
                unlockedCount++;
            }
        }
        Label badgeTitle = makeLabel("Badges  " + unlockedCount + " / " + user.getBadges().size(), "section-title");

        // ----- bottom bar -----
        Button soundButton = makeButton(soundText(), "ghost-button");
        soundButton.setOnAction(event -> {
            SoundPlayer.setEnabled(!SoundPlayer.isEnabled());
            soundButton.setText(soundText());
        });
        Button logoutButton = makeButton("Log out", "ghost-button");
        logoutButton.setOnAction(event -> app.logout());
        HBox bottom = new HBox(14, soundButton, logoutButton);
        bottom.setAlignment(Pos.CENTER);

        VBox badgeBox = new VBox(12, badgeTitle, badgeGrid);
        badgeBox.setAlignment(Pos.TOP_CENTER);

        // ----- skill map (BKT mastery), loaded from the server in the background -----
        skillRows = new VBox(9, makeLabel("Loading...", "small-text"));
        VBox skillCard = new VBox(10, makeLabel("Skill map", "section-title"),
                makeLabel("How well you know each topic. Weak topics come up more often.", "small-text"), skillRows);
        skillCard.getStyleClass().add("card");
        skillCard.setMinWidth(430);
        loadSkillMap();

        HBox middle = new HBox(24, badgeBox, skillCard);
        middle.setAlignment(Pos.TOP_CENTER);

        VBox content = new VBox(20, top, middle, bottom);
        content.setAlignment(Pos.CENTER);
        return content;
    }

    private void loadSkillMap() {
        Long studentId = app.getCurrentUser().getId();
        Thread loader = new Thread(() -> {
            List<TopicMasteryData> mastery = app.getApi().getMastery(studentId);
            // Back on the JavaFX thread to change the screen.
            Platform.runLater(() -> {
                skillRows.getChildren().clear();
                if (mastery == null) {
                    skillRows.getChildren().add(makeLabel("Could not load the skill map.", "small-text"));
                    return;
                }
                for (TopicMasteryData topic : mastery) {
                    skillRows.getChildren().add(makeMasteryRow(topic));
                }
            });
        });
        loader.setDaemon(true);
        loader.start();
    }

    private VBox makeBadgeTile(BadgeInfo badge) {
        Label description = makeLabel(badge.getDescription(), "small-text");
        description.setTextAlignment(TextAlignment.CENTER);
        VBox tile = new VBox(6, Effects.star(18, badge.isUnlocked()),
                makeLabel(badge.getTitle(), "badge-title"), description);
        tile.setAlignment(Pos.TOP_CENTER);
        tile.getStyleClass().add("badge-tile");
        if (!badge.isUnlocked()) {
            tile.getStyleClass().add("badge-locked");
        }
        Tooltip.install(tile, new Tooltip(badge.getDescription()));
        return tile;
    }

    private String soundText() {
        return SoundPlayer.isEnabled() ? "Sound: ON" : "Sound: OFF";
    }

    @Override
    public void onLeave() {
        playPulse.stop();
    }
}
