package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.model.DashboardData;
import com.mathverse.client.model.SessionResultData;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Parent dashboard: a table of the linked child's sessions plus a note from the server.
 * Concepts: inheritance, overriding, TableView with collections, background thread + Platform.runLater.
 */
public class DashboardScreen extends BaseScreen {

    private TableView<SessionResultData> table;
    private Label noteLabel;

    public DashboardScreen(MainApp app) {
        super(app, "Parent dashboard");
    }

    @Override
    protected Node buildContent() {
        table = new TableView<>();
        // Each column reads one getter, e.g. "shortDate" -> getShortDate()
        addColumn("Date", "shortDate");
        addColumn("Score", "score");
        addColumn("Out of", "total");
        addColumn("Accuracy", "accuracyText");
        addColumn("Avg time", "avgTimeText");
        addColumn("Idle events", "idleEvents");
        addColumn("Rushed", "rushedAnswers");
        addColumn("Final level", "finalLevel");
        table.getColumns().get(0).setMinWidth(150); // the date needs more room
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setStyle("-fx-font-size: 15px;");

        noteLabel = makeLabel("Loading...", 20);
        noteLabel.setTextFill(Color.web("#3B5BA5"));

        Label disclaimer = new Label("These are simple behaviour signals (e.g. possible distraction), not a medical assessment.");
        disclaimer.setFont(Font.font(13));
        disclaimer.setTextFill(Color.GRAY);

        Button logout = makeButton("Log out");
        logout.setOnAction(event -> app.logout());

        loadSessions();

        VBox content = new VBox(18, table, noteLabel, disclaimer, logout);
        content.setAlignment(Pos.CENTER);
        return content;
    }

    private void addColumn(String title, String property) {
        TableColumn<SessionResultData, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        table.getColumns().add(column);
    }

    private void loadSessions() {
        Long studentId = app.getCurrentUser().getLinkedStudentId();
        if (studentId == null) {
            noteLabel.setText("No student is linked to this account.");
            return;
        }

        // Load on a background thread so the window does not freeze while waiting for the server.
        Thread loader = new Thread(() -> {
            DashboardData data = app.getApi().getStudentSessions(studentId);

            // We are NOT on the JavaFX thread here. Changing UI controls from another thread
            // is not allowed, so Platform.runLater() runs this update on the JavaFX thread.
            Platform.runLater(() -> {
                if (data == null) {
                    noteLabel.setText("Could not load sessions.");
                } else {
                    table.getItems().setAll(data.getSessions());
                    noteLabel.setText("Note: " + data.getNote());
                }
            });
        });
        loader.setDaemon(true);
        loader.start();
    }
}
