package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.logic.Attempt;
import com.mathverse.client.logic.InvalidAnswerException;
import com.mathverse.client.logic.QuizSession;
import com.mathverse.client.model.QuestionData;
import com.mathverse.client.model.SessionResultData;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.InputEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;

/**
 * One question at a time, big font, instant green/red feedback and a streak counter.
 * Also collects the attention signals (behavioural proxies, NOT a diagnosis):
 *   - idle detection: no key/mouse input for 15 s -> gentle "Still with me?" message
 *   - response time per question (System.currentTimeMillis())
 *   - rushed answers and possible distraction (see QuizSession / Attempt)
 * Concepts: inheritance, overriding, event handling, timers (PauseTransition),
 * try/catch/finally with a custom exception, background thread + Platform.runLater.
 */
public class QuizScreen extends BaseScreen {

    private static final int IDLE_SECONDS = 15;
    private static final String CARD_STYLE = "-fx-background-radius: 20; -fx-background-color: ";

    private final QuizSession session = new QuizSession();
    private QuestionData currentQuestion;
    private long questionShownAt;
    private boolean waitingForNext = false;

    private VBox card;
    private Label progressLabel;
    private Label streakLabel;
    private Label questionLabel;
    private Label feedbackLabel;
    private TextField answerField;
    private Button checkButton;
    private PauseTransition idleTimer;

    public QuizScreen(MainApp app) {
        super(app, "Practice time");
    }

    @Override
    protected Node buildContent() {
        progressLabel = makeLabel("", 20);
        streakLabel = makeLabel("", 20);
        streakLabel.setTextFill(Color.DARKORANGE);
        HBox topBar = new HBox(40, progressLabel, streakLabel);
        topBar.setAlignment(Pos.CENTER);

        questionLabel = makeLabel("", 64);

        answerField = new TextField();
        answerField.setFont(Font.font(36));
        answerField.setMaxWidth(220);
        answerField.setAlignment(Pos.CENTER);

        checkButton = makeButton("Check");
        checkButton.setOnAction(event -> submitAnswer());
        answerField.setOnAction(event -> submitAnswer()); // Enter key also submits

        feedbackLabel = makeLabel("", 26);

        card = new VBox(25, questionLabel, answerField, checkButton, feedbackLabel);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));
        card.setStyle(CARD_STYLE + "white;");

        setUpIdleDetection();
        loadNextQuestion();

        VBox content = new VBox(25, topBar, card);
        content.setAlignment(Pos.CENTER);
        return content;
    }

    /** Idle detection: a 15-second timer that restarts on ANY key or mouse input. */
    private void setUpIdleDetection() {
        idleTimer = new PauseTransition(Duration.seconds(IDLE_SECONDS));
        idleTimer.setOnFinished(event -> onIdle());

        // An event FILTER on the root sees every input event before the controls do.
        root.addEventFilter(InputEvent.ANY, event -> idleTimer.playFromStart());
        idleTimer.play();
    }

    private void onIdle() {
        session.addIdleEvent();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Hello!");
        alert.setHeaderText("Still with me?");
        alert.setContentText("Take a deep breath and have a go at this one. You can do it!");
        // show() not showAndWait(): JavaFX does not allow waiting inside an animation callback.
        alert.setOnHidden(event -> idleTimer.playFromStart());
        alert.show();
    }

    private void loadNextQuestion() {
        currentQuestion = app.getApi().getNextQuestion(session.getLevel());
        if (currentQuestion == null) {
            questionLabel.setText("Server not reachable");
            return;
        }
        questionLabel.setText(currentQuestion.getText());
        answerField.clear();
        answerField.setDisable(false);
        checkButton.setDisable(false);
        feedbackLabel.setText("");
        card.setStyle(CARD_STYLE + "white;");
        progressLabel.setText("Question " + session.getQuestionNumber() + " of " + QuizSession.QUESTIONS_PER_SESSION
                + "   |   Level " + session.getLevel());
        streakLabel.setText("Streak: " + session.getStreak());

        // The text field may not be on screen yet, so ask JavaFX to focus it a moment later.
        Platform.runLater(() -> answerField.requestFocus());
        questionShownAt = System.currentTimeMillis(); // start timing this question
    }

    private void submitAnswer() {
        if (currentQuestion == null || waitingForNext) {
            return;
        }
        try {
            int typed = QuizSession.parseAnswer(answerField.getText()); // may throw
            long responseTime = System.currentTimeMillis() - questionShownAt;
            int levelBefore = session.getLevel();

            Attempt attempt = session.recordAnswer(typed == currentQuestion.getAnswer(), responseTime);
            showFeedback(attempt, levelBefore);
            goToNextAfterPause();
        } catch (InvalidAnswerException e) {
            feedbackLabel.setText(e.getMessage());
            feedbackLabel.setTextFill(Color.DARKORANGE);
        } finally {
            // Runs whether or not there was an error: keep the cursor in the answer box.
            answerField.requestFocus();
        }
    }

    private void showFeedback(Attempt attempt, int levelBefore) {
        String message;
        if (attempt.isCorrect()) {
            message = "Correct! Well done!";
            feedbackLabel.setTextFill(Color.GREEN);
            card.setStyle(CARD_STYLE + "#C8F7C5;"); // instant green
        } else {
            message = "Not quite. The answer is " + currentQuestion.getAnswer() + ".";
            feedbackLabel.setTextFill(Color.CRIMSON);
            card.setStyle(CARD_STYLE + "#F9C6C6;"); // instant red
        }
        if (attempt.isRushed()) {
            message += "\nSlow down a little and check your answer.";
        } else if (session.wasLastPossibleDistraction()) {
            message += "\nThat one took a while - that's okay!";
        }
        if (session.getLevel() > levelBefore) {
            message += "\nLevel up!";
        }
        feedbackLabel.setText(message);
        streakLabel.setText("Streak: " + session.getStreak());
    }

    /** Wait 1.5 s so the child can see the feedback, then show the next question. */
    private void goToNextAfterPause() {
        waitingForNext = true;
        answerField.setDisable(true);
        checkButton.setDisable(true);

        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(event -> {
            waitingForNext = false;
            if (session.isFinished()) {
                finishSession();
            } else {
                loadNextQuestion();
            }
        });
        pause.play();
    }

    private void finishSession() {
        idleTimer.stop();
        questionLabel.setText("Saving...");
        SessionResultData result = session.toResult(app.getCurrentUser().getId());

        // Network calls can be slow, so we do them on a BACKGROUND thread to keep the UI responsive.
        Thread saver = new Thread(() -> {
            boolean saved = app.getApi().saveSession(result);
            // Back on the JavaFX thread: only this thread may change the screen.
            Platform.runLater(() -> app.showScreen(new BreakScreen(app, session, saved)));
        });
        saver.setDaemon(true); // do not keep the app alive if the window is closed
        saver.start();
    }

    @Override
    public void onLeave() {
        idleTimer.stop();
    }
}
