package edu.utsa.cs3443.plainsight.mason;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;


public class PlainsightApp extends Application {
    private Stage stage;
    private UserSession currentSession;
    private edu.utsa.cs3443.plainsight.santiago.repository.FileLocalRepository settingsRepository;
    private edu.utsa.cs3443.plainsight.santiago.service.SettingsService settingsService;
    private String currentTheme = "Light";
    private final AccountService accountService = new AccountService();
    private final ChatService chatService = new ChatService(new HistoryService());

    @Override
    public void start(Stage stage) {
        loadFonts();
        this.stage = stage;
        stage.setTitle("Plainsight — Local");
        stage.setMinWidth(1040);
        stage.setMinHeight(680);
        showLoginScreen();
        stage.show();
    }

    public static void loadFonts() {
        for (String weight : new String[]{"Regular", "SemiBold", "Bold"}) {
            java.net.URL font = PlainsightApp.class.getResource("fonts/Inter-" + weight + ".ttf");
            if (font != null)
                javafx.scene.text.Font.loadFont(font.toExternalForm(), 13);
        }
    }

    public void showLoginScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("login-view.fxml"));
            Parent root = loader.load();
            ((LoginController) loader.getController()).configure(this, accountService);
            stage.setScene(new Scene(root, 1280, 830));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load login screen", e);
        }
    }

    public void onLoggedIn(UserSession session) {
        currentSession = session;
        settingsRepository = new edu.utsa.cs3443.plainsight.santiago.repository.FileLocalRepository(CsvFiles.dataFile("settings").resolve(session.getUserId()));
        settingsService = new edu.utsa.cs3443.plainsight.santiago.service.SettingsService(settingsRepository);
        try {
            edu.utsa.cs3443.plainsight.santiago.model.AppPreferences saved = settingsService.getPreferences();
            currentTheme = saved == null ? "Light" : saved.getTheme();
        } catch (IllegalStateException e) {
            currentTheme = "Light";
            notice("Settings", "Saved theme could not be loaded: " + e.getMessage());
        }
        showChatScreen();
    }

    public String getCurrentUserId() {
        return currentSession == null ? "" : currentSession.getUserId();
    }

    public void showChatScreen() {
        if (currentSession == null) {
            showLoginScreen();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("chat-view.fxml"));
            Parent root = loader.load();
            ChatController controller = loader.getController();
            controller.configure(this, chatService);
            stage.setScene(new Scene(root, 1280, 830));
            controller.startChat();
            applyTheme(currentTheme);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load chat screen", e);
        }
    }

    public void showFriendsScreen() {
        showFriendsScreen(null);
    }

    public void showFriendsScreen(String friendUsername) {

        if (currentSession == null) {
            showLoginScreen();
            return;
        }
        try {
            ContactStore store = new ContactStore();
            edu.utsa.cs3443.plainsight.brandon.ContactService contacts = store.load(getCurrentUserId());
            edu.utsa.cs3443.plainsight.brandon.ChatService directChat = new edu.utsa.cs3443.plainsight.brandon.ChatService();
            edu.utsa.cs3443.plainsight.brandon.SyncService sync = new edu.utsa.cs3443.plainsight.brandon.SyncService(CsvFiles.dataFile("direct-messages.csv").toString());
            directChat.restoreMessages(sync.loadMessages());
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/utsa/cs3443/plainsight/brandon/friends-view.fxml"));
            Parent root = loader.load();
            root.getStylesheets().add(getClass().getResource("plainsight.css").toExternalForm());
            edu.utsa.cs3443.plainsight.brandon.FriendsController controller = loader.getController();
            String username = getCurrentUserId();
            controller.configure(username, contacts, directChat, sync, () -> store.save(username, contacts), this::showChatScreen, this::showSettingsScreen, accountService::findUsername);
            if (friendUsername != null) {
                controller.openDirectMessage(friendUsername);
            }
            stage.setScene(new Scene(root, 1280, 830));
            applyTheme(currentTheme);
        } catch (IOException | RuntimeException e) {
            notice("Friends", "Cannot open Friends: " + e.getMessage());
        }
    }

    public void showSettingsScreen() {
        if (currentSession == null) {
            showLoginScreen();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/utsa/cs3443/plainsight/santiago/settings/settings-view.fxml"));
            loader.setControllerFactory(type -> new edu.utsa.cs3443.plainsight.santiago.controller.SettingsController(settingsService, new edu.utsa.cs3443.plainsight.santiago.service.HistoryService(settingsRepository)));
            Parent root = loader.load();
            root.getStylesheets().add(getClass().getResource("plainsight.css").toExternalForm());
            edu.utsa.cs3443.plainsight.santiago.controller.SettingsController controller = loader.getController();
            controller.configure(getCurrentUserId(), this::showChatScreen, this::logout, this::applyTheme);
            stage.setScene(new Scene(root, 1280, 830));
            applyTheme(currentTheme);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load settings screen", e);
        }
    }

    private void applyTheme(String theme) {
        currentTheme = theme;
        Parent root = stage.getScene().getRoot();
        root.getStyleClass().remove("dark-theme");
        if ("Dark".equals(theme)) root.getStyleClass().add("dark-theme");
    }

    private void notice(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, text);
        alert.setHeaderText(title);
        alert.showAndWait();
    }

    public void logout() {
        currentSession = null;
        settingsRepository = null;
        settingsService = null;
        currentTheme = "Light";
        showLoginScreen();
    }
}
