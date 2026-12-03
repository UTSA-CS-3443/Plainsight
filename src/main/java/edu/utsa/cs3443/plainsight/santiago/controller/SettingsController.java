package edu.utsa.cs3443.plainsight.santiago.controller;

import edu.utsa.cs3443.plainsight.santiago.model.*;
import edu.utsa.cs3443.plainsight.santiago.service.HistoryService;
import edu.utsa.cs3443.plainsight.santiago.service.SettingsService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.Pane;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.function.Consumer;


public class SettingsController {
    private final SettingsService settingsService;
    private final HistoryService historyService;
    public Button clearMessagesButton;
    public Button saveProfileButton;
    public Button logoutButton;
    private String userId;
    private Runnable onBack, onLogout;
    private Consumer<String> onThemeChanged;
    private boolean loading;
    @FXML
    private TextField displayNameField, titleField, emailField, avatarField;
    @FXML
    private ImageView avatarView;
    @FXML
    private ComboBox<String> themeChoice;
    @FXML
    private Label messageLabel, accountLabel;
    @FXML
    private Pane profilePane, privacyPane, appearancePane;

    // Keep Santiago's original constructor. FXMLLoader supplies it through a controller factory.
    public SettingsController(SettingsService settingsService, HistoryService historyService) {
        this.settingsService = settingsService;
        this.historyService = historyService;
    }

    @FXML
    public void initialize() {
        themeChoice.getItems().setAll("Light", "Dark");
        showProfile();
    }

    public void configure(String userId, Runnable onBack, Runnable onLogout, Consumer<String> onThemeChanged) {
        this.userId = userId;
        this.onBack = onBack;
        this.onLogout = onLogout;
        this.onThemeChanged = onThemeChanged;
        loading = true;
        try {
            accountLabel.setText(userId);
            UserProfile profile = settingsService.getProfile();
            if (profile == null) profile = new UserProfile(userId, userId, "", "", "");
            displayNameField.setText(profile.getDisplayName());
            titleField.setText(profile.getTitle());
            emailField.setText(profile.getEmail());
            avatarField.setText(profile.getAvatarLocation());
            updateAvatarPreview();
            AppPreferences preferences = settingsService.getPreferences();
            themeChoice.setValue(preferences == null ? "Light" : preferences.getTheme());
        } catch (RuntimeException e) {
            message("Cannot load settings: " + e.getMessage(), true);
        } finally {
            loading = false;
        }
    }

    @FXML
    private void handleSaveProfile() {
        if (displayNameField.getText().isBlank()) {
            message("Enter a display name.", true);
            return;
        }
        try {
            settingsService.updateProfile(new UserProfile(userId, displayNameField.getText().trim(), titleField.getText().trim(), emailField.getText().trim(), avatarField.getText()));
            message("Profile saved on this computer.", false);
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void handleThemeChange() {
        if (loading || themeChoice.getValue() == null) return;
        try {
            settingsService.changeTheme(themeChoice.getValue());
            onThemeChanged.accept(themeChoice.getValue());
            message("Theme saved.", false);
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void handleDeleteCache() {
        if (!confirm("Clear local messages?", "This permanently deletes ALL channel and direct messages in this computer's shared workspace, for all local accounts. Accounts, channels, profiles and preferences remain. There is no server copy to restore."))
            return;
        try {
            historyService.clearMessageCache();
            message("Local messages cleared. Accounts and settings were kept.", false);
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void handleLogout() {
        if (confirm("Log out?", "Return to the login screen? Saved messages and settings will remain.")) onLogout.run();
    }

    @FXML
    private void handleBack() {
        onBack.run();
    }

    @FXML
    private void handleUploadAvatar() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a profile image");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = chooser.showOpenDialog(avatarView.getScene().getWindow());
        if (file != null) {
            avatarField.setText(file.toURI().toString());
            updateAvatarPreview();
            message("Click Save profile to keep this image.", false);
        }
    }

    @FXML
    private void handleRemoveAvatar() {
        avatarField.clear();
        avatarView.setImage(null);
        message("Click Save profile to keep this change.", false);
    }

    private void updateAvatarPreview() {
        avatarView.setImage(null);
        if (avatarField.getText().isBlank()) return;
        try {
            java.net.URI location = java.net.URI.create(avatarField.getText());
            if (!"file".equalsIgnoreCase(location.getScheme()))
                throw new IllegalArgumentException("Choose an image from this computer.");
            Image image = new Image(location.toString(), 96, 96, true, true);
            if (image.isError())
                throw new IllegalArgumentException("The saved image cannot be opened. Choose another image.");
            avatarView.setImage(image);
        } catch (RuntimeException e) {
            message(e.getMessage(), true);
        }
    }

    @FXML
    private void showProfile() {
        show(profilePane);
    }

    @FXML
    private void showPrivacy() {
        show(privacyPane);
    }

    @FXML
    private void showAppearance() {
        show(appearancePane);
    }

    private void show(Pane selected) {
        for (Pane pane : new Pane[]{profilePane, privacyPane, appearancePane}) {
            pane.setVisible(pane == selected);
            pane.setManaged(pane == selected);
        }
    }

    private boolean confirm(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.CANCEL, ButtonType.OK);
        alert.setHeaderText(title);
        alert.initOwner(avatarView.getScene().getWindow());
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void message(String text, boolean error) {
        messageLabel.setText(text);
        messageLabel.setStyle(error ? "-fx-text-fill: #dc2626;" : "-fx-text-fill: #16a34a;");
    }
}
