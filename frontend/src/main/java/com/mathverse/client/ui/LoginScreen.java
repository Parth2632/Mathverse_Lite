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

/**
 * Login screen. Students go to their home screen, parents go to the dashboard.
 * Concepts: inheritance (extends BaseScreen), overriding, event handling (lambdas on buttons).
 */
public class LoginScreen extends BaseScreen {

    private TextField usernameField;
    private PasswordField passwordField;
    private Label errorLabel;

    public LoginScreen(MainApp app) {
        super(app, null); // no title bar: the logo is the title
    }

    @Override
    protected Node buildContent() {
        Label logo = makeLabel("MathVerse", "logo");
        Label subtitle = makeLabel("A maths adventure for grades 6 and 7", "subtitle");

        usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setMaxWidth(340);

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(340);

        errorLabel = makeLabel("", "error-text");
        Label hint = makeLabel("Demo:  alex / 1234 (student)     parent / 1234 (parent)", "small-text");

        // Event handling: the lambda runs when the button is clicked or Enter is pressed.
        Button loginButton = makeButton("Let's go!", "big-button");
        loginButton.setOnAction(event -> handleLogin());
        passwordField.setOnAction(event -> handleLogin());
        Effects.addHoverGrow(loginButton);

        Button signUpButton = makeButton("New here? Create an account", "ghost-button");
        signUpButton.setOnAction(event -> app.showScreen(new SignUpScreen(app)));

        VBox box = new VBox(18, logo, subtitle, usernameField, passwordField, loginButton, errorLabel,
                signUpButton, hint);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private void handleLogin() {
        // A quick local call, so we can do it on the UI thread.
        UserInfo user = app.getApi().login(usernameField.getText(), passwordField.getText());
        if (user == null) {
            errorLabel.setText("Login failed. Check your username and password.");
            Effects.shake(passwordField);
            return;
        }
        app.setCurrentUser(user);
        if (user.isParent()) {
            app.showScreen(new DashboardScreen(app));
        } else {
            app.showScreen(new HomeScreen(app));
        }
    }
}
