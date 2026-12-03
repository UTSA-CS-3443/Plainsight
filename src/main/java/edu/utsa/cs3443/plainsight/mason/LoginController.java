package edu.utsa.cs3443.plainsight.mason;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.nio.file.Files;

public class LoginController {
    public GridPane loginRoot;
    public Button loginButton;
    public Button registerButton;
    private PlainsightApp app;
    private AccountService accountService;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;
    @FXML
    private CheckBox rememberCheckBox;

    public void configure(PlainsightApp app, AccountService accountService) {
        this.app = app;
        this.accountService = accountService;
    }

    @FXML
    public void initialize() {
        errorLabel.managedProperty().bind(errorLabel.visibleProperty());
        errorLabel.visibleProperty().bind(errorLabel.textProperty().isNotEmpty());
        errorLabel.setText("");
        try {
            UserSession saved = new UserSession();
            saved.readFromCSV();
            usernameField.setText(saved.getUserId());
            rememberCheckBox.setSelected(!saved.getUserId().isEmpty());
        } catch (IllegalStateException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    public void handleLogin() {
        authenticate(false);
    }

    @FXML
    public void handleRegister() {
        authenticate(true);
    }

    private void authenticate(boolean register) {
        String username = usernameField.getText().trim(), password = passwordField.getText();
        if (username.isBlank() || password.isBlank()) {
            showError("Enter a username and password.");
            return;
        }
        try {
            UserSession session = register ? accountService.register(username, password) : accountService.login(username, password);
            String savingError = null;
            try {
                if (rememberCheckBox.isSelected())
                    session.writeToCSV();
                else
                    Files.deleteIfExists(CsvFiles.dataFile("session.csv"));
            } catch (Exception e) {
                savingError = e.getMessage();
            }
            passwordField.clear();
            app.onLoggedIn(session);
            if (savingError != null)
                new Alert(Alert.AlertType.WARNING, "Signed in, but could not remember your username: " + savingError).showAndWait();
        } catch (IllegalArgumentException | IllegalStateException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    public void handleLogout() {
        app.logout();
    }

    private void showError(String message) {
        errorLabel.setText(message == null ? "Unable to sign in" : message);
    }
}
