package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.WebcamTracker;
import com.mathverse.client.logic.Attempt;
import com.mathverse.client.logic.PowerUpUnavailableException;
import com.mathverse.client.logic.QuizSession;
import com.mathverse.client.model.QuestionData;
import com.mathverse.client.model.SaveResult;
import com.mathverse.client.model.SessionResultData;
import com.mathverse.client.model.SettingsData;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.input.InputEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The game: one multiple-choice question at a time, lives, a timer bar, XP, streaks and power-ups.
 *
 * It also measures attention signals (behaviour patterns, NOT a diagnosis):
 *   - idle detection: no key/mouse input for 12 s -> gentle "Still with me?" nudge
 *   - window switching: the game window lost focus (the child went to another app)
 *   - webcam look-aways (optional MediaPipe helper, see WebcamTracker)
 *   - response time of every answer (System.currentTimeMillis())
 *   - impulsive / slow answers and time-outs (counted in QuizSession)
 *
 * Concepts: inheritance, overriding, event handling (buttons, keys, event filters),
 * timers (Timeline, PauseTransition), properties + listeners, try/catch/finally,
 * background thread + Platform.runLater.
 */
public class QuizScreen extends BaseScreen {

    private static final int IDLE_SECONDS = 12;
    private static final String[] LETTERS = {"A", "B", "C", "D"};
    private static final String[] PRAISE = {"Correct!", "Awesome!", "Nailed it!", "Brilliant!", "Super!"};

    private final QuizSession session;
    private final int secondsPerQuestion;  // 0 = no timer (parent setting)
    private final boolean useCamera;       // parent allowed it AND the child agreed
    private QuestionData question;
    private long questionShownAt;
    private boolean locked = true; // true = answers are ignored (between questions)
    private boolean saved = false;  // true once this round has been sent to the server

    private HBox heartsBox;
    private Label progressLabel;
    private Label streakLabel;
    private Label xpLabel;
    private Label topicLabel;
    private Label questionLabel;
    private Label messageLabel;
    private final Button[] optionButtons = new Button[4];
    private Button fiftyButton;
    private Button hintButton;
    private ProgressBar timerBar;

    private final DoubleProperty timeLeft = new SimpleDoubleProperty(1.0); // 1.0 = full, 0.0 = empty
    private Timeline questionTimer;
    private PauseTransition idleTimer;
    private ChangeListener<Boolean> windowFocusListener;

    private final WebcamTracker webcam = new WebcamTracker();
    private Timeline webcamCheck;
    private int lookAwaysSeen = 0;
    private int drowsySeen = 0;
    private int tooCloseSeen = 0;
    private Label cameraLabel;

    public QuizScreen(MainApp app, boolean useCamera) {
        super(app, null);
        SettingsData settings = app.getCurrentUser().getSettings();
        this.session = new QuizSession(settings.getQuestionsPerRound());
        this.secondsPerQuestion = settings.getTimerSeconds();
        this.useCamera = useCamera;
    }

    @Override
    protected Node buildContent() {
        // ----- top bar (HUD): lives, progress, streak, XP -----
        heartsBox = new HBox(10);
        progressLabel = makeLabel("", "hud-label");
        streakLabel = makeLabel("", "hud-label");
        streakLabel.getStyleClass().add("streak-label");
        xpLabel = makeLabel("", "hud-label");
        xpLabel.getStyleClass().add("xp-label");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox hud = new HBox(30, heartsBox, spacer, progressLabel, streakLabel, xpLabel);
        hud.setAlignment(Pos.CENTER_LEFT);

        // ----- timer bar: its progress is BOUND to the timeLeft property -----
        timerBar = new ProgressBar();
        timerBar.getStyleClass().add("timer-bar");
        timerBar.setMaxWidth(Double.MAX_VALUE);
        timerBar.progressProperty().bind(timeLeft);
        timeLeft.addListener((observable, oldValue, newValue) -> updateTimerColour(newValue.doubleValue()));

        // ----- question card -----
        topicLabel = makeLabel("", "topic-chip");
        questionLabel = makeLabel("Loading...", "question-text");
        VBox card = new VBox(14, topicLabel, questionLabel);
        card.getStyleClass().add("question-card");
        card.setAlignment(Pos.CENTER);

        // ----- 4 answer buttons in a 2 x 2 grid -----
        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(18);
        for (int i = 0; i < 2; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(50);
            grid.getColumnConstraints().add(column);
        }
        for (int i = 0; i < 4; i++) {
            Button button = new Button();
            button.getStyleClass().addAll("option", "option-" + i);
            button.setMaxWidth(Double.MAX_VALUE);
            button.setFocusTraversable(false); // so Space/Enter cannot press an answer by accident
            final int index = i;               // lambdas need a (effectively) final variable
            button.setOnAction(event -> chooseOption(index));
            Effects.addHoverGrow(button);
            optionButtons[i] = button;
            grid.add(button, i % 2, i / 2);
        }

        // ----- power-ups and messages -----
        fiftyButton = makeButton("", "power-up");
        fiftyButton.setFocusTraversable(false);
        fiftyButton.setOnAction(event -> useFiftyFifty());
        hintButton = makeButton("", "power-up");
        hintButton.setFocusTraversable(false);
        hintButton.setOnAction(event -> useHint());
        messageLabel = makeLabel("", "message");
        HBox.setHgrow(messageLabel, Priority.ALWAYS);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        cameraLabel = makeLabel("Camera: off", "camera-off");
        cameraLabel.setWrapText(false);
        cameraLabel.setMinWidth(Region.USE_PREF_SIZE);
        // Leave at any time: the answers so far are saved, then back to the home screen.
        Button quitButton = makeButton("Save & quit", "ghost-button");
        quitButton.setFocusTraversable(false);
        quitButton.setOnAction(event -> {
            saveBeforeLeaving();
            app.showScreen(new HomeScreen(app));
        });
        HBox bottom = new HBox(14, fiftyButton, hintButton, messageLabel, cameraLabel, quitButton);
        bottom.setAlignment(Pos.CENTER_LEFT);

        // Keys 1-4 or A-D also answer (event handler on the whole screen).
        root.addEventHandler(KeyEvent.KEY_PRESSED, event -> handleKey(event.getCode()));

        setUpIdleDetection();
        setUpWindowFocusTracking();
        if (useCamera) {
            setUpWebcam(); // the camera is only switched on with permission
        }
        if (secondsPerQuestion == 0) {
            timerBar.setVisible(false); // parent turned the timer off
            timerBar.setManaged(false);
        }
        updateHud();
        loadNextQuestion();

        VBox content = new VBox(18, hud, timerBar, card, grid, bottom);
        content.setAlignment(Pos.TOP_CENTER);
        return content;
    }

    // ================= attention signals =================

    /** Idle detection: a 12-second timer that restarts on ANY key or mouse input. */
    private void setUpIdleDetection() {
        idleTimer = new PauseTransition(Duration.seconds(IDLE_SECONDS));
        idleTimer.setOnFinished(event -> onIdle());
        // An event FILTER on the root sees every input event before the buttons do.
        root.addEventFilter(InputEvent.ANY, event -> idleTimer.playFromStart());
        idleTimer.play();
    }

    private void onIdle() {
        if (!locked) {
            session.addIdleEvent();
            Effects.banner(effectsLayer, "Still with me?");
            showMessage("Take a breath, read the question again, and pick your answer.");
            SoundPlayer.nudge();
        }
        idleTimer.playFromStart();
    }

    /** Counts how often the game window loses focus (the child switched to another app). */
    private void setUpWindowFocusTracking() {
        windowFocusListener = (observable, wasFocused, isFocused) -> {
            if (!isFocused && !locked) {
                session.addFocusLostEvent();
            } else if (isFocused && !locked) {
                showMessage("Welcome back! Let's keep going.");
            }
        };
        app.getStage().focusedProperty().addListener(windowFocusListener);
    }

    /**
     * Optional webcam helper (MediaPipe). WebcamTracker asks the helper on a background thread;
     * this Timeline runs on the JavaFX thread twice a second and shows what it found.
     */
    private void setUpWebcam() {
        webcam.start();
        webcamCheck = new Timeline(new KeyFrame(Duration.millis(500), event -> checkWebcam()));
        webcamCheck.setCycleCount(Timeline.INDEFINITE);
        webcamCheck.play();
    }

    private void checkWebcam() {
        String state = webcam.getState();
        String text;
        String style = "camera-away";
        if (state.equals("OFF") || state.equals("NO_CAMERA")) {
            text = "Camera: off";
            style = "camera-off";
        } else if (webcam.isTooClose()) {
            text = "● Too close - sit back";
        } else if (state.equals("LOOKING")) {
            text = "● Focused";
            style = "camera-on";
        } else if (state.equals("EYES_AWAY")) {
            text = "● Eyes wandering";
        } else if (state.equals("HEAD_TURNED")) {
            text = "● Head turned";
        } else if (state.equals("EYES_CLOSED")) {
            text = "● Eyes closed";
        } else {
            text = "● No face - come back!";
        }
        cameraLabel.setText(text);
        cameraLabel.getStyleClass().removeAll("camera-on", "camera-away", "camera-off");
        cameraLabel.getStyleClass().add(style);

        // A new look-away (2+ seconds) while a question is open: count it and nudge gently.
        int total = webcam.getLookAwayEvents();
        if (total > lookAwaysSeen) {
            lookAwaysSeen = total;
            if (!locked) {
                session.addLookAwayEvent();
                Effects.banner(effectsLayer, "Eyes on the question!");
                SoundPlayer.nudge();
            }
        }
        // Eyes closed for a long time: suggest a quick stretch.
        int drowsy = webcam.getDrowsyEvents();
        if (drowsy > drowsySeen) {
            drowsySeen = drowsy;
            Effects.banner(effectsLayer, "Sleepy? Quick stretch!");
            SoundPlayer.nudge();
        }
        int tooClose = webcam.getTooCloseEvents();
        if (tooClose > tooCloseSeen) {
            tooCloseSeen = tooClose;
            showMessage("You're very close to the screen - sit back a little to protect your eyes.");
        }
    }

    // ================= questions =================

    private void loadNextQuestion() {
        question = app.getApi().getNextQuestion(session.getLevel(), app.getCurrentUser().getId());
        if (question == null) {
            questionLabel.setText("Cannot reach the server.");
            return;
        }
        topicLabel.setText(question.getTopic().toUpperCase() + "   •   LEVEL " + question.getLevel());
        questionLabel.setText(question.getText());
        for (int i = 0; i < 4; i++) {
            Button button = optionButtons[i];
            button.setText(LETTERS[i] + "     " + question.getOptions().get(i));
            button.getStyleClass().removeAll("correct", "wrong", "faded");
            button.setDisable(false);
        }
        showMessage("");
        locked = false;
        updateHud();
        Effects.pop(questionLabel);

        questionShownAt = System.currentTimeMillis(); // start timing this question
        webcam.startQuestion();                        // and start the webcam share for this question
        startQuestionTimer();
        Platform.runLater(() -> root.requestFocus());  // so the keyboard shortcuts work straight away
    }

    /** Animates timeLeft from 1 to 0 over 30 seconds; the bound timer bar follows it. */
    private void startQuestionTimer() {
        if (questionTimer != null) {
            questionTimer.stop();
        }
        if (secondsPerQuestion == 0) {
            return; // no timer
        }
        timeLeft.set(1.0);
        questionTimer = new Timeline(
                new KeyFrame(Duration.seconds(secondsPerQuestion), new KeyValue(timeLeft, 0.0)));
        questionTimer.setOnFinished(event -> onTimeUp());
        questionTimer.play();
    }

    private void updateTimerColour(double value) {
        String colour = "timer-ok";
        if (value < 0.25) {
            colour = "timer-danger";
        } else if (value < 0.5) {
            colour = "timer-warn";
        }
        if (!timerBar.getStyleClass().contains(colour)) {
            timerBar.getStyleClass().removeAll("timer-ok", "timer-warn", "timer-danger");
            timerBar.getStyleClass().add(colour);
        }
    }

    private void handleKey(KeyCode code) {
        if (code == KeyCode.DIGIT1 || code == KeyCode.NUMPAD1 || code == KeyCode.A) {
            chooseOption(0);
        } else if (code == KeyCode.DIGIT2 || code == KeyCode.NUMPAD2 || code == KeyCode.B) {
            chooseOption(1);
        } else if (code == KeyCode.DIGIT3 || code == KeyCode.NUMPAD3 || code == KeyCode.C) {
            chooseOption(2);
        } else if (code == KeyCode.DIGIT4 || code == KeyCode.NUMPAD4 || code == KeyCode.D) {
            chooseOption(3);
        }
    }

    // ================= answering =================

    private void chooseOption(int index) {
        if (locked || question == null || optionButtons[index].isDisabled()) {
            return;
        }
        locked = true;
        questionTimer.stop();
        long responseTime = System.currentTimeMillis() - questionShownAt;
        boolean correct = index == question.getCorrectIndex();
        Attempt attempt = session.recordAnswer(question.getTopic(), correct, responseTime,
                webcam.getQuestionLookingPercent());

        Button chosen = optionButtons[index];
        if (correct) {
            chosen.getStyleClass().add("correct");
            Effects.pop(chosen);
            Effects.floatingText(effectsLayer, chosen, "+" + session.getLastXpGained() + " XP");
            SoundPlayer.correct();
            String message = PRAISE[session.getAnsweredCount() % PRAISE.length];
            if (session.getStreak() >= 3) {
                message += "  " + session.getStreak() + " in a row - XP x" + session.getMultiplier() + "!";
            }
            if (session.getStreak() == 3 || session.getStreak() == 6 || session.getStreak() == 10) {
                Effects.confetti(effectsLayer);
            }
            showMessage(message);
        } else {
            chosen.getStyleClass().add("wrong");
            optionButtons[question.getCorrectIndex()].getStyleClass().add("correct");
            Effects.shake(chosen);
            SoundPlayer.wrong();
            String message = "Not quite - the answer is " + question.getCorrectAnswer() + ".";
            if (attempt.isImpulsive()) {
                message += " Tip: read all four options first.";
            }
            showMessage(message);
        }
        finishQuestion();
    }

    private void onTimeUp() {
        if (locked) {
            return;
        }
        locked = true;
        session.recordTimeout(question.getTopic(), secondsPerQuestion * 1000L, webcam.getQuestionLookingPercent());
        optionButtons[question.getCorrectIndex()].getStyleClass().add("correct");
        SoundPlayer.wrong();
        showMessage("Time's up! The answer is " + question.getCorrectAnswer() + ".");
        finishQuestion();
    }

    /** Shared by answering and time-out: update the HUD, show level changes, then move on. */
    private void finishQuestion() {
        for (Button button : optionButtons) {
            button.setDisable(true);
        }
        updateHud();
        if (session.getLastLevelChange() > 0) {
            Effects.banner(effectsLayer, "LEVEL UP!");
            SoundPlayer.levelUp();
        } else if (session.getLastLevelChange() < 0) {
            showMessage(messageLabel.getText() + " Let's try some easier ones.");
        }

        PauseTransition pause = new PauseTransition(Duration.seconds(1.8));
        pause.setOnFinished(event -> {
            if (session.isFinished()) {
                finishRound();
            } else {
                loadNextQuestion();
            }
        });
        pause.play();
    }

    // ================= power-ups =================

    private void useFiftyFifty() {
        if (locked) {
            return;
        }
        try {
            session.useFiftyFifty(); // may throw PowerUpUnavailableException
            List<Integer> wrongIndexes = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                if (i != question.getCorrectIndex()) {
                    wrongIndexes.add(i);
                }
            }
            Collections.shuffle(wrongIndexes);
            for (int i = 0; i < 2; i++) {
                Button button = optionButtons[wrongIndexes.get(i)];
                button.setDisable(true);
                button.getStyleClass().add("faded");
            }
            SoundPlayer.powerUp();
        } catch (PowerUpUnavailableException e) {
            showMessage(e.getMessage());
            Effects.shake(fiftyButton);
        } finally {
            updateHud(); // runs in both cases: refresh the power-up counters
        }
    }

    private void useHint() {
        if (locked) {
            return;
        }
        try {
            session.useHint();
            showMessage("Hint: " + question.getHint() + "  (half XP)");
            SoundPlayer.powerUp();
        } catch (PowerUpUnavailableException e) {
            showMessage(e.getMessage());
            Effects.shake(hintButton);
        } finally {
            updateHud();
        }
    }

    // ================= end of the round =================

    /** Stops everything and packs the answers so far (plus webcam values) into a result. */
    private SessionResultData collectResult() {
        stopTimers();
        if (webcam.isEverConnected()) {
            session.setWebcamResults(webcam.getTooCloseEvents(), webcam.getLookingPercent(), webcam.getBlinks(),
                    webcam.getYawns(), webcam.getDrowsyEvents(), webcam.getRestlessness());
        }
        return session.toResult(app.getCurrentUser().getId());
    }

    /**
     * The player leaves in the middle of the round (Save & quit, Log out, or closing the window).
     * Whatever was answered is saved as a "left early" round, so XP, BKT mastery and attention data
     * are not lost. Runs on the JavaFX thread and waits for the server, because we are about to leave.
     */
    @Override
    public void saveBeforeLeaving() {
        if (saved || session.getAnsweredCount() == 0) {
            stopTimers();
            return; // already saved, or nothing answered yet
        }
        saved = true;
        SaveResult result = app.getApi().saveSession(collectResult());
        if (result != null && result.getUser() != null) {
            app.setCurrentUser(result.getUser()); // new XP / badges for the home screen
        }
    }

    private void finishRound() {
        saved = true; // so leaving while it is saving does not save the round twice
        SessionResultData result = collectResult();
        questionLabel.setText("Saving your score...");

        // Network calls can be slow, so we do them on a BACKGROUND thread to keep the UI smooth.
        Thread saver = new Thread(() -> {
            SaveResult savedResult = app.getApi().saveSession(result);
            // Back to the JavaFX thread: only this thread may change the screen,
            // and only if the player is still on this screen (they may have logged out meanwhile).
            Platform.runLater(() -> {
                if (app.getCurrentScreen() == this) {
                    app.showScreen(new ResultScreen(app, session, savedResult));
                }
            });
        });
        saver.setDaemon(true); // do not keep the app alive if the window is closed
        saver.start();
    }

    private void updateHud() {
        heartsBox.getChildren().clear();
        for (int i = 0; i < QuizSession.START_LIVES; i++) {
            heartsBox.getChildren().add(Effects.heart(i < session.getLives()));
        }
        // While a question is open it is number answered+1; after answering we keep showing the same number.
        int number = locked ? session.getAnsweredCount() : session.getAnsweredCount() + 1;
        number = Math.max(1, Math.min(number, session.getQuestionsPerRound()));
        progressLabel.setText("Question " + number + " / " + session.getQuestionsPerRound());
        streakLabel.setText("Streak " + session.getStreak()
                + (session.getMultiplier() > 1 ? "  (x" + session.getMultiplier() + ")" : ""));
        xpLabel.setText(session.getXp() + " XP");
        fiftyButton.setText("50-50  (" + session.getFiftyFiftyLeft() + ")");
        hintButton.setText("Hint  (" + session.getHintsLeft() + ")");
    }

    private void showMessage(String text) {
        messageLabel.setText(text);
    }

    private void stopTimers() {
        if (questionTimer != null) {
            questionTimer.stop();
        }
        idleTimer.stop();
        if (useCamera) {
            webcamCheck.stop();
            webcam.stop(); // tells the helper to switch the camera off
        }
        app.getStage().focusedProperty().removeListener(windowFocusListener);
    }

    @Override
    public void onLeave() {
        stopTimers();
    }
}
