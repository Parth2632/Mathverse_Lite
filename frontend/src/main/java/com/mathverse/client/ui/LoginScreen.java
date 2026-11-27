package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.model.UserInfo;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Login screen in comic style: big logo and stats on the left, the sign-in panel on the right.
 * Students go to their home screen, parents go to the dashboard.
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
        // ----- left: logo, tagline, stats -----
        Label chip = makeLabel("●  MATHS HERO TRAINING", "tag-chip");
        Label math = makeLabel("MATH", "logo-white");
        Label verse = makeLabel("VERSE", "logo-red");
        math.setWrapText(false);
        verse.setWrapText(false);
        HBox logo = new HBox(0, math, verse);
        logo.setRotate(-3); // a little tilt, comic style
        Label subtitle = makeLabel("Train your brain, beat the boss questions and level up your maths powers. "
                + "Built for grades 6 and 7.", "subtitle");
        subtitle.setMaxWidth(480);

        HBox stats = new HBox(36, stat("7", "MATHS TOPICS"), stat("3", "DIFFICULTY LEVELS"), stat("8", "BADGES"));

        VBox left = new VBox(22, chip, logo, subtitle, stats);
        left.setAlignment(Pos.CENTER_LEFT);

        // ----- right: sign-in panel -----
        usernameField = new TextField();
        usernameField.setPromptText("Username");
        passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        errorLabel = makeLabel("", "error-text");

        // Event handling: the lambda runs when the button is clicked or Enter is pressed.
        Button loginButton = makeButton("SIGN IN", "big-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setOnAction(event -> handleLogin());
        passwordField.setOnAction(event -> handleLogin());
        Effects.addHoverGrow(loginButton);

        Button signUpButton = makeButton("New here? Create an account", "ghost-button");
        signUpButton.setMaxWidth(Double.MAX_VALUE);
        signUpButton.setOnAction(event -> app.showScreen(new SignUpScreen(app)));

        VBox panel = new VBox(14, makeLabel("READY, HERO?", "section-title"), usernameField, passwordField,
                loginButton, errorLabel, signUpButton);
        panel.getStyleClass().add("card");
        panel.setPrefWidth(360);
        panel.setMaxHeight(VBox.USE_PREF_SIZE);

        HBox content = new HBox(70, left, panel);
        content.setAlignment(Pos.CENTER);
        return content;
    }

    private VBox stat(String number, String text) {
        return new VBox(-6, makeLabel(number, "big-number"), makeLabel(text, "small-text"));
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
