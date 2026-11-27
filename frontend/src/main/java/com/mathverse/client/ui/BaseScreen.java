package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.Random;

/**
 * Parent class of every screen: theme, optional title, a starry background and an "effects layer".
 * Concepts: abstract class, abstract method, inheritance, overriding, constructor.
 * Each subclass overrides buildContent() to give its own content (and may override
 * isKidTheme() and onLeave()).
 *
 * Layers (back to front):  starry sky  ->  root (the real screen)  ->  effectsLayer (confetti, banners)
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
            stack.getChildren().add(makeStarrySky());
        } else {
            stack.getStyleClass().add("parent-theme");
        }
        stack.getChildren().addAll(root, effectsLayer);
        return stack;
    }

    /** Every screen MUST provide its own content. */
    protected abstract Node buildContent();

    /** Kid screens use the space theme. The parent dashboard overrides this to return false. */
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

    /** A few faint, still stars. Calm on purpose: moving backgrounds distract. */
    private Pane makeStarrySky() {
        Pane sky = new Pane();
        sky.setMouseTransparent(true);
        Random random = new Random(42); // same "seed" = the stars are always in the same place
        for (int i = 0; i < 45; i++) {
            Circle star = new Circle(0.6 + random.nextDouble() * 1.6, Color.WHITE);
            star.setOpacity(0.2 + random.nextDouble() * 0.5);
            star.setLayoutX(random.nextDouble() * 1600);
            star.setLayoutY(random.nextDouble() * 1000);
            sky.getChildren().add(star);
        }
        return sky;
    }
}
