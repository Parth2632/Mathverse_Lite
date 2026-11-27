package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Parent class of every screen: same calm background, big title and big fonts everywhere.
 * Concepts: abstract class, abstract method, inheritance, constructor, "template" method.
 * Each subclass only has to override buildContent() to give its own middle part.
 */
public abstract class BaseScreen {

    protected final MainApp app;
    protected final BorderPane root = new BorderPane();
    private final String title;

    public BaseScreen(MainApp app, String title) {
        this.app = app;
        this.title = title;
    }

    /** Builds the whole screen: common title on top + the subclass's content in the middle. */
    public Parent createView() {
        Label titleLabel = makeLabel(title, 34);
        titleLabel.setTextFill(Color.web("#3B5BA5"));
        BorderPane.setAlignment(titleLabel, Pos.CENTER);

        root.setTop(titleLabel);
        root.setCenter(buildContent()); // calls the subclass's version (overriding)
        root.setPadding(new Insets(30));
        // Soft, plain background = fewer distractions (ADHD-friendly).
        root.setStyle("-fx-background-color: #FFF8E7;");
        return root;
    }

    /** Every screen MUST provide its own content. */
    protected abstract Node buildContent();

    /** Called when we leave the screen. Screens with timers override it to stop them. */
    public void onLeave() {
    }

    // ----- helpers shared by all screens (big, clear UI) -----

    protected Label makeLabel(String text, int size) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, size));
        label.setWrapText(true);
        return label;
    }

    protected Button makeButton(String text) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        button.setStyle("-fx-background-color: #3B5BA5; -fx-text-fill: white; -fx-background-radius: 12;");
        button.setPadding(new Insets(10, 30, 10, 30));
        return button;
    }
}
