package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.model.TopicMasteryData;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.Random;

/**
 * Parent class of every screen: theme, optional title, a soft sky background and an "effects layer".
 * Concepts: abstract class, abstract method, inheritance, overriding, constructor.
 * Each subclass overrides buildContent() to give its own content (and may override
 * isKidTheme() and onLeave()).
 *
 * Layers (back to front):  sky bubbles  ->  root (the real screen)  ->  effectsLayer (confetti, banners)
 */
public abstract class BaseScreen {

    protected final MainApp app;
    protected final BorderPane root = new BorderPane();
    protected final Pane effectsLayer = new Pane();
    private final String title;

    public BaseScreen(MainApp app, String title) {
        this.app = app;
        this.title = title;
    }

    /** Builds the whole screen. Calls the subclass's buildContent() (overriding). */
    public Parent createView() {
        if (title != null) {
            Label titleLabel = makeLabel(title, "title");
            BorderPane.setAlignment(titleLabel, Pos.CENTER);
            BorderPane.setMargin(titleLabel, new Insets(0, 0, 12, 0));
            root.setTop(titleLabel);
        }
        root.setCenter(buildContent());
        root.setPadding(new Insets(22, 36, 22, 36));

        effectsLayer.setMouseTransparent(true); // clicks go through to the screen below
        StackPane stack = new StackPane();
        if (isKidTheme()) {
            stack.getStyleClass().add("kid-theme");
            stack.getChildren().add(makeSky());
        } else {
            stack.getStyleClass().add("parent-theme");
        }
        stack.getChildren().addAll(root, effectsLayer);
        return stack;
    }

    /** Every screen MUST provide its own content. */
    protected abstract Node buildContent();

    /** Kid screens use the bright sky theme. The parent dashboard overrides this to return false. */
    protected boolean isKidTheme() {
        return true;
    }

    /** Called when we leave the screen. Screens with timers override it to stop them. */
    public void onLeave() {
    }

    // ----- small helpers shared by all screens -----

    protected Label makeLabel(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        label.setWrapText(true);
        return label;
    }

    protected Button makeButton(String text, String styleClass) {
        Button button = new Button(text);
        button.getStyleClass().add(styleClass);
        return button;
    }

    /** One row of a BKT skill map: topic name, coloured bar, percent and status. Used by Home and Dashboard. */
    protected HBox makeMasteryRow(TopicMasteryData topic) {
        Label name = makeLabel(topic.getTopic(), "insight");
        name.setMinWidth(110);
        name.setWrapText(false);

        ProgressBar bar = new ProgressBar(topic.getPercent() / 100.0);
        bar.setPrefWidth(130);
        bar.getStyleClass().add("meter");
        if (topic.getAttempts() == 0) {
            bar.getStyleClass().add("level-none");
        } else if (topic.getPercent() >= 80) {
            bar.getStyleClass().add("level-strong");
        } else if (topic.getPercent() >= 50) {
            bar.getStyleClass().add("level-developing");
        } else {
            bar.getStyleClass().add("level-support");
        }

        Label value = makeLabel(topic.getAttempts() == 0 ? topic.getStatus()
                : topic.getPercent() + "%  " + topic.getStatus(), "small-text");
        value.setWrapText(false);
        value.setMinWidth(Region.USE_PREF_SIZE); // never cut the text off with "..."
        HBox row = new HBox(10, name, bar, value);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** A few big, soft, still bubbles. Calm on purpose: moving backgrounds distract. */
    private Pane makeSky() {
        Pane sky = new Pane();
        sky.setMouseTransparent(true);
        Random random = new Random(42); // same "seed" = the bubbles are always in the same place
        for (int i = 0; i < 9; i++) {
            Circle bubble = new Circle(40 + random.nextDouble() * 90, Color.WHITE);
            bubble.setOpacity(0.25 + random.nextDouble() * 0.3);
            bubble.setLayoutX(random.nextDouble() * 1300);
            bubble.setLayoutY(random.nextDouble() * 850);
            sky.getChildren().add(bubble);
        }
        return sky;
    }
}
