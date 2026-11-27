package com.mathverse.client.ui;

import com.mathverse.client.MainApp;
import com.mathverse.client.RegistrationFailedException;
import com.mathverse.client.model.UserInfo;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Create a new account: a student, or a parent linked to an existing student.
 * Concepts: inheritance, event handling, ToggleGroup + listener, try/catch with a custom checked exception.
 */
public class SignUpScreen extends BaseScreen {

    private ToggleButton studentButton;
    private TextField usernameField;
    private PasswordField passwordField;
    private PasswordField confirmField;
    private TextField childField;
    private Label childHint;
    private Label errorLabel;

    public SignUpScreen(MainApp app) {
        super(app, "Create an account");
    }

    @Override
    protected Node buildContent() {
        // ----- choose a role: only one of the two buttons can be selected -----
        studentButton = new ToggleButton("I'm a student");
        ToggleButton parentButton = new ToggleButton("I'm a parent");
        studentButton.getStyleClass().add("role-button");
        parentButton.getStyleClass().add("role-button");
        ToggleGroup roleGroup = new ToggleGroup();
        studentButton.setToggleGroup(roleGroup);
        parentButton.setToggleGroup(roleGroup);
        studentButton.setSelected(true);
        HBox roles = new HBox(12, studentButton, parentButton);
        roles.setAlignment(Pos.CENTER);

        usernameField = makeField("Choose a username");
        passwordField = new PasswordField();
        passwordField.setPromptText("Password (4+ characters)");
        passwordField.setMaxWidth(360);
        confirmField = new PasswordField();
        confirmField.setPromptText("Type the password again");
        confirmField.setMaxWidth(360);
        childField = makeField("Your child's username");
        childHint = makeLabel("Your child needs a student account first.", "small-text");

        // Listener: runs every time the selected role changes.
        roleGroup.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
            if (newToggle == null) {
                oldToggle.setSelected(true); // never allow "nothing selected"
                return;
            }
            showChildField(newToggle == parentButton);
        });
        showChildField(false);

        errorLabel = makeLabel("", "error-text");

        Button createButton = makeButton("Create account", "big-button");
        createButton.setOnAction(event -> handleSignUp());
        Effects.addHoverGrow(createButton);
        Button backButton = makeButton("Back to login", "ghost-button");
        backButton.setOnAction(event -> app.showScreen(new LoginScreen(app)));

        VBox box = new VBox(14, roles, usernameField, passwordField, confirmField, childField, childHint,
                createButton, errorLabel, backButton);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private TextField makeField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setMaxWidth(360);
        return field;
    }

    /** setManaged(false) also removes the empty space the hidden field would take. */
    private void showChildField(boolean show) {
        childField.setVisible(show);
        childField.setManaged(show);
        childHint.setVisible(show);
        childHint.setManaged(show);
    }

    private void handleSignUp() {
        if (!passwordField.getText().equals(confirmField.getText())) {
            errorLabel.setText("The two passwords are different.");
            Effects.shake(confirmField);
            return;
        }
        String role = studentButton.isSelected() ? "STUDENT" : "PARENT";
        try {
            UserInfo user = app.getApi().register(usernameField.getText(), passwordField.getText(),
                    role, childField.getText());
            if (user == null) {
                return; // server not reachable: ApiClient already showed an alert
            }
            app.setCurrentUser(user); // signed up = logged in
            if (user.isParent()) {
                app.showScreen(new DashboardScreen(app));
            } else {
                app.showScreen(new HomeScreen(app));
            }
        } catch (RegistrationFailedException e) {
            errorLabel.setText(e.getMessage()); // e.g. "That username is already taken."
            Effects.shake(errorLabel);
        }
    }
}
