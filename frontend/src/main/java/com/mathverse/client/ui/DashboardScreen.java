package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.model.AttentionProfileData;
import com.mathverse.client.model.DashboardData;
import com.mathverse.client.model.QuestionResultData;
import com.mathverse.client.model.SessionResultData;
import com.mathverse.client.model.SettingsData;
import com.mathverse.client.model.TopicMasteryData;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Parent dashboard: one overall attention score with a combined summary, question-by-question charts,
 * summary numbers, the attention profile, a focus/accuracy chart, insights, BKT mastery and every round.
 * Concepts: inheritance, overriding (isKidTheme), TableView + LineChart with collections,
 * background thread + Platform.runLater.
 */
public class DashboardScreen extends BaseScreen {

    private Label headerLabel;
    private Label focusValue;
    private Label accuracyValue;
    private Label roundsValue;
    private Label timeValue;
    private GridPane profileGrid;
    private VBox insightsBox;
    private LineChart<String, Number> chart;
    private TableView<SessionResultData> table;
    private ScrollPane scroll;
    private VBox masteryRows;
    private Label attentionScoreLabel;
    private Label attentionLevelLabel;
    private Label summaryText;
    private Label questionTitle;
    private StackedBarChart<String, Number> timeChart;
    private LineChart<String, Number> questionChart;
    private CheckBox cameraBox;
    private ChoiceBox<Integer> roundBox;
    private ChoiceBox<String> timerBox;
    private Label settingsStatus;

    public DashboardScreen(MainApp app) {
        super(app, "Parent dashboard");
    }

    @Override
    protected boolean isKidTheme() {
        return false; // calmer theme for parents (no halftone dots)
    }

    @Override
    protected Node buildContent() {
        headerLabel = makeLabel("Loading...", "subtitle");

        // ----- summary cards -----
        focusValue = makeLabel("-", "big-number");
        accuracyValue = makeLabel("-", "big-number");
        roundsValue = makeLabel("-", "big-number");
        timeValue = makeLabel("-", "big-number");
        HBox summary = new HBox(16,
                statCard("Average focus score", focusValue),
                statCard("Average accuracy", accuracyValue),
                statCard("Rounds played", roundsValue),
                statCard("Average answer time", timeValue));

        // ----- one overall attention score + the combined summary (behaviour + webcam + BKT) -----
        attentionScoreLabel = makeLabel("-", "big-number");
        attentionScoreLabel.setStyle("-fx-font-size: 72px;");
        attentionLevelLabel = makeLabel("", "section-title");
        VBox scoreBox = new VBox(0, makeLabel("Overall attention score", "small-text"), attentionScoreLabel,
                attentionLevelLabel);
        scoreBox.setMinWidth(220);
        summaryText = makeLabel("Loading...", "insight");
        summaryText.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(summaryText, Priority.ALWAYS);
        HBox summaryRow = new HBox(24, scoreBox, summaryText);
        VBox summaryCard = new VBox(10, makeLabel("Attention summary", "section-title"), summaryRow);
        summaryCard.getStyleClass().add("card");

        // ----- settings for the child (chosen by the parent) -----
        cameraBox = new CheckBox("Allow the focus camera (MediaPipe). Your child is also asked before each round.");
        roundBox = new ChoiceBox<>();
        roundBox.getItems().addAll(5, 10, 15);
        timerBox = new ChoiceBox<>();
        timerBox.getItems().addAll("Off", "20 s", "30 s", "45 s", "60 s");
        Button saveSettings = makeButton("Save settings", "big-button");
        saveSettings.setOnAction(event -> saveSettings());
        settingsStatus = makeLabel("", "small-text");
        HBox settingsRow = new HBox(14, makeLabel("Questions per round", "insight"), roundBox,
                makeLabel("Time per question", "insight"), timerBox, saveSettings, settingsStatus);
        settingsRow.setAlignment(Pos.CENTER_LEFT);
        VBox settingsCard = new VBox(10, makeLabel("Settings", "section-title"), cameraBox, settingsRow,
                makeLabel("Turning the timer off can help children who feel stressed by time limits.", "small-text"));
        settingsCard.getStyleClass().add("card");

        // ----- one round, question by question -----
        timeChart = new StackedBarChart<>(new CategoryAxis(), new NumberAxis());
        timeChart.setTitle("Seconds per question");
        timeChart.setAnimated(false);
        timeChart.setPrefHeight(280);
        questionChart = new LineChart<>(new CategoryAxis(), new NumberAxis(0, 100, 20));
        questionChart.setTitle("Eyes on screen % and BKT mastery %");
        questionChart.setAnimated(false);
        questionChart.setPrefHeight(280);
        HBox.setHgrow(timeChart, Priority.ALWAYS);
        HBox.setHgrow(questionChart, Priority.ALWAYS);
        questionTitle = makeLabel("Question by question", "section-title");
        VBox questionCard = new VBox(8, questionTitle,
                makeLabel("Green bars = correct, red = wrong or timed out. Click a round in the table below to see it.",
                        "small-text"),
                new HBox(16, timeChart, questionChart));
        questionCard.getStyleClass().add("card");

        // ----- attention profile + chart -----
        profileGrid = new GridPane();
        profileGrid.setHgap(14);
        profileGrid.setVgap(10);
        profileGrid.setVgap(6);
        VBox profileCard = new VBox(10, makeLabel("Attention profile (last 5 rounds)", "section-title"), profileGrid);
        profileCard.getStyleClass().add("card");
        profileCard.setPrefWidth(560);

        NumberAxis yAxis = new NumberAxis(0, 100, 20);
        chart = new LineChart<>(new CategoryAxis(), yAxis);
        chart.setTitle("Focus score and accuracy per round");
        chart.setAnimated(false);
        chart.setPrefHeight(300);
        VBox chartCard = new VBox(chart);
        chartCard.getStyleClass().add("card");
        HBox.setHgrow(chartCard, Priority.ALWAYS);

        HBox middle = new HBox(16, profileCard, chartCard);

        // ----- insights -----
        insightsBox = new VBox(6);
        VBox insightsCard = new VBox(10, makeLabel("What we noticed", "section-title"), insightsBox,
                makeLabel("These are behaviour patterns during practice, not a medical assessment. "
                        + "MathVerse does not diagnose ADHD.", "small-text"));
        insightsCard.getStyleClass().add("card");
        HBox.setHgrow(insightsCard, Priority.ALWAYS);

        // ----- BKT topic mastery -----
        masteryRows = new VBox(8);
        VBox masteryCard = new VBox(10, makeLabel("Maths skills (BKT mastery)", "section-title"), masteryRows,
                makeLabel("Bayesian Knowledge Tracing estimates the chance each topic is learned.", "small-text"));
        masteryCard.getStyleClass().add("card");
        masteryCard.setMinWidth(430);
        HBox lower = new HBox(16, insightsCard, masteryCard);

        // ----- table of every round -----
        table = new TableView<>();
        addColumn("Date", "shortDate").setMinWidth(140);
        addColumn("Score", "scoreText");
        addColumn("Accuracy", "accuracyText");
        addColumn("Focus", "focusScore");
        addColumn("Avg time", "avgTimeText");
        addColumn("Idle", "idleEvents");
        addColumn("Window switches", "focusLostEvents");
        addColumn("Look-aways", "lookAwayText");
        addColumn("Eyes on screen", "lookingText");
        addColumn("Tired signs", "tiredText");
        addColumn("Restless", "restlessText");
        addColumn("Impulsive", "impulsiveAnswers");
        addColumn("Slow", "slowAnswers");
        addColumn("Time-outs", "timeouts");
        addColumn("Level", "finalLevel");
        addColumn("XP", "xpEarned");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(240);
        VBox tableCard = new VBox(10, makeLabel("All rounds", "section-title"), table);
        tableCard.getStyleClass().add("card");

        Button logout = makeButton("Log out", "big-button");
        logout.setOnAction(event -> app.logout());

        // Clicking a round in the table shows that round question by question (a listener on the selection).
        table.getSelectionModel().selectedItemProperty().addListener((observable, oldRow, newRow) -> {
            if (newRow != null) {
                loadQuestions(newRow);
            }
        });

        VBox content = new VBox(16, headerLabel, summaryCard, settingsCard, summary, questionCard, middle, lower,
                tableCard, logout);
        content.setAlignment(Pos.TOP_CENTER);
        content.setFillWidth(true);

        scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);

        loadDashboard();
        loadSettings();
        return scroll;
    }

    private VBox statCard(String title, Label value) {
        VBox card = new VBox(4, makeLabel(title, "small-text"), value);
        card.getStyleClass().add("card");
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private TableColumn<SessionResultData, Object> addColumn(String title, String property) {
        TableColumn<SessionResultData, Object> column = new TableColumn<>(title);
        // Reads the getter with that name, e.g. "focusScore" -> getFocusScore()
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        table.getColumns().add(column);
        return column;
    }

    private void loadDashboard() {
        Long studentId = app.getCurrentUser().getLinkedStudentId();
        if (studentId == null) {
            headerLabel.setText("No student is linked to this account.");
            return;
        }
        // Load on a background thread so the window does not freeze while waiting for the server.
        Thread loader = new Thread(() -> {
            DashboardData data = app.getApi().getDashboard(studentId);
            // We are NOT on the JavaFX thread here. Changing UI controls from another thread
            // is not allowed, so Platform.runLater() runs this update on the JavaFX thread.
            Platform.runLater(() -> showData(data));
        });
        loader.setDaemon(true);
        loader.start();
    }

    private void showData(DashboardData data) {
        if (data == null) {
            headerLabel.setText("Could not load the dashboard.");
            return;
        }
        headerLabel.setText(data.getStudent().getUsername() + "  •  " + data.getStudent().getRank()
                + "  •  " + data.getStudent().getXp() + " XP");

        List<SessionResultData> sessions = data.getSessions();
        table.getItems().setAll(sessions);

        // Summary numbers (simple loops over the list)
        if (!sessions.isEmpty()) {
            double focus = 0;
            double accuracy = 0;
            double time = 0;
            for (SessionResultData s : sessions) {
                focus += s.getFocusScore();
                accuracy += s.getAccuracy();
                time += s.getAvgResponseTime();
            }
            int n = sessions.size();
            focusValue.setText(String.valueOf(Math.round(focus / n)));
            accuracyValue.setText(Math.round(accuracy / n) + "%");
            timeValue.setText(Math.round(time / n / 100) / 10.0 + " s");
        }
        roundsValue.setText(String.valueOf(sessions.size()));

        // Chart: oldest round on the left, so we walk the list backwards (it is newest first).
        XYChart.Series<String, Number> focusSeries = new XYChart.Series<>();
        focusSeries.setName("Focus score");
        XYChart.Series<String, Number> accuracySeries = new XYChart.Series<>();
        accuracySeries.setName("Accuracy %");
        int roundNumber = 1;
        for (int i = sessions.size() - 1; i >= 0; i--) {
            String label = "#" + roundNumber;
            focusSeries.getData().add(new XYChart.Data<>(label, sessions.get(i).getFocusScore()));
            accuracySeries.getData().add(new XYChart.Data<>(label, sessions.get(i).getAccuracy()));
            roundNumber++;
        }
        chart.getData().clear();
        chart.getData().add(focusSeries);
        chart.getData().add(accuracySeries);

        // Attention profile
        AttentionProfileData p = data.getProfile();
        profileGrid.getChildren().clear();
        if (p == null) {
            profileGrid.add(makeLabel("No rounds yet.", "small-text"), 0, 0);
        } else {
            addProfileRow(0, "Overall focus", "Attention across the whole round", p.getFocus());
            addProfileRow(1, "Sustained attention", "Keeps accuracy up until the end", p.getSustainedAttention());
            addProfileRow(2, "Impulse control", "Avoids fast, careless answers", p.getImpulseControl());
            addProfileRow(3, "Consistency", "Steady answer speed (less 'zoning out')", p.getConsistency());
            addProfileRow(4, "Engagement", "Stays in the game, no idling or switching", p.getEngagement());
            if (p.getScreenAttention() != null) {
                // Webcam rows (only when the MediaPipe helper was used in recent rounds)
                addProfileRow(5, "Eyes on screen", "Webcam: share of time looking at the game", p.getScreenAttention());
                addProfileRow(6, "Alertness", "Webcam: few drowsy moments or yawns", p.getAlertness());
                addProfileRow(7, "Calmness", "Webcam: little fidgeting / head movement", p.getCalmness());
            } else {
                profileGrid.add(makeLabel("Webcam rows appear here when the webcam tracker is used.", "small-text"),
                        0, 5, 3, 1);
            }
        }

        insightsBox.getChildren().clear();
        for (String insight : data.getInsights()) {
            insightsBox.getChildren().add(makeLabel("•  " + insight, "insight"));
        }
        masteryRows.getChildren().clear();
        for (TopicMasteryData topic : data.getMastery()) {
            masteryRows.getChildren().add(makeMasteryRow(topic));
        }

        // Overall attention score + combined summary
        if (data.getAttentionScore() != null) {
            int score = data.getAttentionScore();
            attentionScoreLabel.setText(String.valueOf(score));
            attentionLevelLabel.setText(score >= 75 ? "Strong" : score >= 50 ? "Developing" : "Needs support");
        }
        summaryText.setText(data.getSummary());

        // The newest round, question by question
        questionTitle.setText("Question by question - latest round");
        showQuestions(data.getLatestQuestions());

        // Start at the top of the page (after JavaFX has laid out the new content).
        Platform.runLater(() -> scroll.setVvalue(0));
    }

    /** Loads the child's settings in the background and shows them in the controls. */
    private void loadSettings() {
        Long studentId = app.getCurrentUser().getLinkedStudentId();
        if (studentId == null) {
            return;
        }
        Thread loader = new Thread(() -> {
            SettingsData settings = app.getApi().getSettings(studentId);
            Platform.runLater(() -> {
                if (settings == null) {
                    settingsStatus.setText("Could not load settings.");
                    return;
                }
                cameraBox.setSelected(settings.isCameraAllowed());
                roundBox.setValue(settings.getQuestionsPerRound());
                timerBox.setValue(settings.getTimerSeconds() == 0 ? "Off" : settings.getTimerSeconds() + " s");
            });
        });
        loader.setDaemon(true);
        loader.start();
    }

    /** Sends the chosen settings to the server (PUT) on a background thread. */
    private void saveSettings() {
        Long studentId = app.getCurrentUser().getLinkedStudentId();
        if (studentId == null || roundBox.getValue() == null || timerBox.getValue() == null) {
            return;
        }
        SettingsData settings = new SettingsData();
        settings.setCameraAllowed(cameraBox.isSelected());
        settings.setQuestionsPerRound(roundBox.getValue());
        String timer = timerBox.getValue();
        settings.setTimerSeconds(timer.equals("Off") ? 0 : Integer.parseInt(timer.replace(" s", "")));

        settingsStatus.setText("Saving...");
        Thread saver = new Thread(() -> {
            boolean saved = app.getApi().saveSettings(studentId, settings);
            Platform.runLater(() -> settingsStatus.setText(saved ? "Saved! Used from the next round."
                    : "Could not save the settings."));
        });
        saver.setDaemon(true);
        saver.start();
    }

    /** Loads the questions of the round the parent clicked, on a background thread. */
    private void loadQuestions(SessionResultData round) {
        questionTitle.setText("Question by question - round of " + round.getShortDate());
        Thread loader = new Thread(() -> {
            List<QuestionResultData> questions = app.getApi().getQuestions(round.getId());
            Platform.runLater(() -> showQuestions(questions));
        });
        loader.setDaemon(true);
        loader.start();
    }

    /**
     * Fills the two per-question charts.
     * Bar chart: seconds per question, in the "correct" series or the "wrong" series (so the colour shows it).
     * Line chart: webcam eyes-on-screen % (if the camera was used) and BKT mastery % after each answer.
     */
    private void showQuestions(List<QuestionResultData> questions) {
        timeChart.getData().clear();
        questionChart.getData().clear();
        if (questions == null || questions.isEmpty()) {
            questionTitle.setText(questionTitle.getText() + "  (no question data for this round)");
            return;
        }
        XYChart.Series<String, Number> correct = new XYChart.Series<>();
        correct.setName("Correct");
        XYChart.Series<String, Number> wrong = new XYChart.Series<>();
        wrong.setName("Wrong / time-out");
        XYChart.Series<String, Number> eyes = new XYChart.Series<>();
        eyes.setName("Eyes on screen %");
        XYChart.Series<String, Number> mastery = new XYChart.Series<>();
        mastery.setName("BKT mastery %");

        boolean anyCamera = false;
        for (QuestionResultData q : questions) {
            String label = "Q" + q.getQuestionNumber();
            double seconds = Math.round(q.getResponseTimeMs() / 100.0) / 10.0;
            // Each question goes into ONE of the two bar series; the other gets 0.
            correct.getData().add(new XYChart.Data<>(label, q.isCorrect() ? seconds : 0));
            wrong.getData().add(new XYChart.Data<>(label, q.isCorrect() ? 0 : seconds));
            mastery.getData().add(new XYChart.Data<>(label, q.getMasteryAfter()));
            if (q.getLookingPercent() != null) {
                anyCamera = true;
                eyes.getData().add(new XYChart.Data<>(label, Math.round(q.getLookingPercent())));
            }
        }
        timeChart.getData().add(correct);
        timeChart.getData().add(wrong);
        if (anyCamera) {
            questionChart.getData().add(eyes);
        }
        questionChart.getData().add(mastery);
    }

    private void addProfileRow(int row, String name, String description, int value) {
        VBox text = new VBox(0, makeLabel(name, "section-title"), makeLabel(description, "small-text"));
        text.setPrefWidth(250);

        ProgressBar bar = new ProgressBar(value / 100.0);
        bar.setPrefWidth(150);
        bar.getStyleClass().add("meter");
        String level;
        if (value >= 75) {
            bar.getStyleClass().add("level-strong");
            level = "Strong";
        } else if (value >= 50) {
            bar.getStyleClass().add("level-developing");
            level = "Developing";
        } else {
            bar.getStyleClass().add("level-support");
            level = "Needs support";
        }
        profileGrid.add(text, 0, row);
        profileGrid.add(bar, 1, row);
        Label valueLabel = makeLabel(value + "  " + level, "insight");
        valueLabel.setWrapText(false);
        valueLabel.setMinWidth(130);
        profileGrid.add(valueLabel, 2, row);
    }
}
