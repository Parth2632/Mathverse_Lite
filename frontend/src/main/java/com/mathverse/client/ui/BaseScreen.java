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
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;



/**
 * Parent class of every screen: theme, optional title, a comic halftone background and an "effects layer".
 * Concepts: abstract class, abstract method, inheritance, overriding, constructor.
 * Each subclass overrides buildContent() to give its own content (and may override
 * isKidTheme() and onLeave()).
 *
 * Layers (back to front):  halftone dots ->  root (the real screen)  ->  effectsLayer (confetti, banners)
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
        // Top bar: title in the middle, and (when someone is logged in) who it is + Log out in the corners.
        StackPane topBar = new StackPane();
        if (title != null) {
            Label titleLabel = makeLabel(title, "title");
            topBar.getChildren().add(titleLabel);
        }
        if (app.getCurrentUser() != null) {
            Label who = makeLabel("Signed in as " + app.getCurrentUser().getUsername(), "small-text");
            StackPane.setAlignment(who, Pos.TOP_LEFT);
            Button logout = makeButton("Log out", "ghost-button");
            logout.setOnAction(event -> app.logout()); // MainApp saves an unfinished round first
            StackPane.setAlignment(logout, Pos.TOP_RIGHT);
            topBar.getChildren().addAll(who, logout);
        }
        if (!topBar.getChildren().isEmpty()) {
            BorderPane.setMargin(topBar, new Insets(0, 0, 12, 0));
            root.setTop(topBar);
        }
        root.setCenter(buildContent());
        root.setPadding(new Insets(22, 36, 22, 36));

        effectsLayer.setMouseTransparent(true); // clicks go through to the screen below
        StackPane stack = new StackPane();
        if (isKidTheme()) {
            stack.getStyleClass().add("kid-theme");
            stack.getChildren().add(makeHalftone());
        } else {
            stack.getStyleClass().add("parent-theme");
        }
        stack.getChildren().addAll(root, effectsLayer);
        return stack;
    }

    /** Every screen MUST provide its own content. */
    protected abstract Node buildContent();

    /** Kid screens use the comic theme with halftone dots. The parent dashboard overrides this to return false. */
    protected boolean isKidTheme() {
        return true;
    }

    /** Called when we leave the screen. Screens with timers override it to stop them. */
    public void onLeave() {
    }

    /**
     * Called before the player leaves in the middle of something (Log out, closing the window).
     * Most screens have nothing to save; QuizScreen overrides it to save the unfinished round.
     */
    public void saveBeforeLeaving() {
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

    /**
     * Comic-book "halftone" dots, drawn once on a Canvas (much faster than thousands of Circle nodes).
     * Still on purpose: moving backgrounds distract.
     */
    private Pane makeHalftone() {
        Canvas canvas = new Canvas(1920, 1200);
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Color.web("#ffffff", 0.045));
        for (int y = 0; y < 1200; y += 18) {
            for (int x = (y / 18) % 2 * 9; x < 1920; x += 18) { // every other row is shifted
                g.fillOval(x, y, 3, 3);
            }
        }
        Pane holder = new Pane(canvas); // a Pane so the big canvas does not force the window size
        holder.setMouseTransparent(true);
        return holder;
    }
}
