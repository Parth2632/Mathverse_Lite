package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.logic.QuizSession;
import com.mathverse.client.model.BadgeInfo;
import com.mathverse.client.model.UserInfo;
import javafx.animation.ScaleTransition;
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

/**
 * The student's home screen: rank, XP progress, badge collection and a big PLAY button.
 * Concepts: inheritance, overriding, collections (looping over the badges), animations.
 */
public class HomeScreen extends BaseScreen {

    private ScaleTransition playPulse;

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
        playButton.setOnAction(event -> app.showScreen(new QuizScreen(app)));
        playPulse = Effects.pulse(playButton);
        Label rules = makeLabel(QuizSession.QUESTIONS_PER_ROUND + " questions  •  " + QuizSession.START_LIVES
                + " lives  •  1 x 50-50  •  2 x Hint  •  keys 1-4 work too", "small-text");
        VBox playBox = new VBox(14, playButton, rules);
        playBox.setAlignment(Pos.CENTER);

        HBox top = new HBox(40, rankCard, playBox);
        top.setAlignment(Pos.CENTER);

        // ----- badges -----
        FlowPane badgeGrid = new FlowPane(14, 14);
        badgeGrid.setAlignment(Pos.CENTER);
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

        VBox content = new VBox(22, top, badgeTitle, badgeGrid, bottom);
        content.setAlignment(Pos.CENTER);
        return content;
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
