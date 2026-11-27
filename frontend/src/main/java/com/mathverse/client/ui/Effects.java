package com.mathverse.client.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

import java.util.Random;

/**
 * Reusable animations and shapes: pop, shake, confetti, floating "+20 XP", banners, stars and hearts.
 * Concepts: static utility methods, JavaFX animations (Transitions), event handlers (setOnFinished).
 * "layer" is a transparent Pane on top of the screen where effects are drawn.
 */
public final class Effects {

    private static final Random RANDOM = new Random();
    private static final Color[] CONFETTI_COLOURS = {
        Color.web("#facc15"), Color.web("#f472b6"), Color.web("#60a5fa"),
        Color.web("#4ade80"), Color.web("#fb923c"), Color.web("#c084fc")
    };

    private Effects() {
    }

    /** Grows a node a little and back again. */
    public static void pop(Node node) {
        ScaleTransition pop = new ScaleTransition(Duration.millis(140), node);
        pop.setFromX(1);
        pop.setFromY(1);
        pop.setToX(1.12);
        pop.setToY(1.12);
        pop.setAutoReverse(true);
        pop.setCycleCount(2);
        pop.play();
    }

    /** Shakes a node left and right (used for wrong answers). */
    public static void shake(Node node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(55), node);
        shake.setFromX(0);
        shake.setByX(12);
        shake.setAutoReverse(true);
        shake.setCycleCount(6);
        shake.setOnFinished(event -> node.setTranslateX(0));
        shake.play();
    }

    /** A gentle never-ending pulse (grow and shrink). Returns the animation so the screen can stop it. */
    public static ScaleTransition pulse(Node node) {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(800), node);
        pulse.setToX(1.06);
        pulse.setToY(1.06);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();
        return pulse;
    }

    /** Makes a node grow slightly while the mouse is over it. */
    public static void addHoverGrow(Node node) {
        node.setOnMouseEntered(event -> scaleTo(node, 1.04));
        node.setOnMouseExited(event -> scaleTo(node, 1.0));
    }

    private static void scaleTo(Node node, double scale) {
        ScaleTransition grow = new ScaleTransition(Duration.millis(120), node);
        grow.setToX(scale);
        grow.setToY(scale);
        grow.play();
    }

    /** Text that floats up from a node and fades away, e.g. "+20 XP". */
    public static void floatingText(Pane layer, Node anchor, String text) {
        Bounds bounds = anchor.localToScene(anchor.getBoundsInLocal());
        Point2D point = layer.sceneToLocal(bounds.getCenterX(), bounds.getMinY());

        Label label = new Label(text);
        label.getStyleClass().add("float-text");
        label.setLayoutX(point.getX() - 45);
        label.setLayoutY(point.getY() - 10);
        layer.getChildren().add(label);

        TranslateTransition rise = new TranslateTransition(Duration.seconds(1.2), label);
        rise.setByY(-70);
        FadeTransition fade = new FadeTransition(Duration.seconds(1.2), label);
        fade.setFromValue(1);
        fade.setToValue(0);
        ParallelTransition both = new ParallelTransition(rise, fade);
        both.setOnFinished(event -> layer.getChildren().remove(label));
        both.play();
    }

    /** Big text that zooms in, waits, then fades out, e.g. "LEVEL UP!". */
    public static void banner(Pane layer, String text) {
        Label label = new Label(text);
        label.getStyleClass().add("banner");
        label.setRotate(-4); // tilted, like a comic-book "POW!"
        // Keep the label centred, even before we know its size.
        label.layoutXProperty().bind(layer.widthProperty().subtract(label.widthProperty()).divide(2));
        label.layoutYProperty().bind(layer.heightProperty().multiply(0.38));
        layer.getChildren().add(label);

        ScaleTransition zoom = new ScaleTransition(Duration.millis(250), label);
        zoom.setFromX(0.3);
        zoom.setFromY(0.3);
        zoom.setToX(1);
        zoom.setToY(1);
        FadeTransition fade = new FadeTransition(Duration.millis(400), label);
        fade.setToValue(0);
        SequentialTransition all = new SequentialTransition(zoom, new PauseTransition(Duration.millis(900)), fade);
        all.setOnFinished(event -> layer.getChildren().remove(label));
        all.play();
    }

    /** Colourful paper pieces falling from the top of the screen. */
    public static void confetti(Pane layer) {
        for (int i = 0; i < 70; i++) {
            Rectangle piece = new Rectangle(8, 14, CONFETTI_COLOURS[RANDOM.nextInt(CONFETTI_COLOURS.length)]);
            piece.setLayoutX(RANDOM.nextDouble() * layer.getWidth());
            piece.setLayoutY(-20);
            layer.getChildren().add(piece);

            Duration time = Duration.seconds(1.5 + RANDOM.nextDouble() * 1.5);
            TranslateTransition fall = new TranslateTransition(time, piece);
            fall.setByY(layer.getHeight() + 40);
            fall.setByX(RANDOM.nextDouble() * 160 - 80);
            RotateTransition spin = new RotateTransition(time, piece);
            spin.setByAngle(360 + RANDOM.nextInt(360));

            ParallelTransition both = new ParallelTransition(fall, spin);
            both.setDelay(Duration.millis(RANDOM.nextInt(400)));
            both.setOnFinished(event -> layer.getChildren().remove(piece));
            both.play();
        }
    }

    /** A 5-pointed star: 10 corners, switching between an outer and an inner radius. */
    public static Polygon star(double radius, boolean filled) {
        Polygon star = new Polygon();
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? radius : radius * 0.42;
            double angle = Math.PI / 5 * i - Math.PI / 2;
            star.getPoints().add(r * Math.cos(angle));
            star.getPoints().add(r * Math.sin(angle));
        }
        star.setFill(filled ? Color.web("#facc15") : Color.web("#2d2230"));
        star.setStroke(filled ? Color.web("#f59e0b") : Color.web("#4a3a46"));
        star.setStrokeWidth(1.5);
        return star;
    }

    /** A heart shape for lives. Wrapped in a Group so the scaling is included in its size. */
    public static Node heart(boolean full) {
        SVGPath path = new SVGPath();
        path.setContent("M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09"
                + "C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z");
        path.setFill(full ? Color.web("#f43f5e") : Color.web("#4a3a46"));
        path.setScaleX(1.4);
        path.setScaleY(1.4);
        return new Group(path);
    }
}
