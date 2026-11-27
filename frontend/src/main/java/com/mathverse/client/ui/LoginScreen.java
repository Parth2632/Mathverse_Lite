package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.model.UserInfo;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Login screen. Students go to the quiz, parents go to the dashboard.
 * Concepts: inheritance (extends BaseScreen), overriding, event handling (lambdas on buttons).
 */
public class LoginScreen extends BaseScreen {

    private TextField usernameField;
    private PasswordField passwordField;
    private Label errorLabel;

    public LoginScreen(MainApp app) {
        super(app, "MathVerse Lite");
    }

    @Override
    protected Node buildContent() {
        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setFont(Font.font(22));
        usernameField.setMaxWidth(320);

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setFont(Font.font(22));
        passwordField.setMaxWidth(320);

        errorLabel = makeLabel("", 18);
        errorLabel.setTextFill(Color.CRIMSON);

        Label hint = new Label("Demo: alex / 1234 (student)   parent / 1234 (parent)");
        hint.setFont(Font.font(15));
        hint.setTextFill(Color.GRAY);

        // Event handling: the lambda runs when the button is clicked or Enter is pressed.
        Button loginButton = makeButton("Log in");
        loginButton.setOnAction(event -> handleLogin());
        passwordField.setOnAction(event -> handleLogin());

        VBox box = new VBox(18, makeLabel("Let's practise maths!", 24), usernameField,
                passwordField, loginButton, errorLabel, hint);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private void handleLogin() {
        // A quick local call, so we can do it on the UI thread.
        UserInfo user = app.getApi().login(usernameField.getText(), passwordField.getText());
        if (user == null) {
            errorLabel.setText("Login failed. Check your username and password.");
            return;
        }
        app.setCurrentUser(user);
        if (user.isParent()) {
            app.showScreen(new DashboardScreen(app));
        } else {
            app.showScreen(new QuizScreen(app));
        }
    }
}
