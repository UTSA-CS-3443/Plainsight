package edu.utsa.cs3443.plainsight.brandon;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class FriendsController {

    public Button sendMessageButton;
    public Button addFriendButton;
    public Button removeFriendButton;
    @FXML
    private ListView<String> friendsListView;

    @FXML
    private TextField usernameField;

    private ContactService contactService;
    private String currentUser;
    private ChatService chatService;
    private SyncService syncService;
    private Runnable saveContacts, onBack, onSettings;
    private java.util.function.Function<String, String> resolveUser;
    @FXML
    private ListView<Message> messagesListView;
    @FXML
    private TextField messageField;
    @FXML
    private javafx.scene.control.Label conversationLabel, statusLabel;

    public void configure(String currentUser, ContactService contacts, ChatService chat, SyncService sync,
                          Runnable saveContacts, Runnable onBack, Runnable onSettings, java.util.function.Function<String, String> resolveUser) {
        this.currentUser = currentUser;
        this.contactService = contacts;
        this.chatService = chat;
        this.syncService = sync;
        this.saveContacts = saveContacts;
        this.onBack = onBack;
        this.onSettings = onSettings;
        this.resolveUser = resolveUser;
        refreshFriendsList();
    }

    @FXML
    public void initialize() {
        contactService = new ContactService();
        refreshFriendsList();
        friendsListView.getSelectionModel().selectedItemProperty().addListener((obs, oldName, name) -> refreshConversation());
        friendsListView.setPlaceholder(new javafx.scene.control.Label("Add a local user to begin"));
        messagesListView.setPlaceholder(new javafx.scene.control.Label("Select a friend to view messages"));
        messagesListView.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Message message, boolean empty) {
                super.updateItem(message, empty);
                setText(null);
                setGraphic(null);
                if (empty || message == null) return;
                boolean own = message.sender().equals(currentUser);
                javafx.scene.control.Label name = new javafx.scene.control.Label(message.sender());
                name.getStyleClass().add("message-name");
                javafx.scene.control.Label bubble = new javafx.scene.control.Label(message.content());
                bubble.setWrapText(true);
                bubble.getStyleClass().add("message-bubble");
                if (own) bubble.getStyleClass().add("message-bubble-own");
                bubble.maxWidthProperty().bind(messagesListView.widthProperty().subtract(100).multiply(0.8));
                javafx.scene.control.Label time = new javafx.scene.control.Label(message.timestamp().format(java.time.format.DateTimeFormatter.ofPattern("MM/dd h:mm a")));
                time.getStyleClass().add("message-time");
                javafx.scene.layout.VBox content = new javafx.scene.layout.VBox(4, name, bubble, time);
                content.setAlignment(own ? javafx.geometry.Pos.TOP_RIGHT : javafx.geometry.Pos.TOP_LEFT);
                javafx.scene.layout.HBox row = new javafx.scene.layout.HBox(content);
                row.setAlignment(own ? javafx.geometry.Pos.TOP_RIGHT : javafx.geometry.Pos.TOP_LEFT);
                row.prefWidthProperty().bind(messagesListView.widthProperty().subtract(70));
                setGraphic(row);
            }
        });
    }

    @FXML
    private void handleAddFriend() {
        String username = usernameField.getText().trim();

        if (username.isEmpty()) {
            showAlert("Please enter a username.");
            return;
        }

        String resolved = resolveUser.apply(username);
        if (resolved == null) {
            showAlert("That local account does not exist. Create it on the login screen first.");
            return;
        }
        if (resolved.equalsIgnoreCase(currentUser)) {
            showAlert("Choose another local user.");
            return;
        }
        Contact contact = new Contact(resolved, false);

        if (contactService.addContact(contact)) {
            usernameField.clear();
            persistContacts();
            refreshFriendsList();
        } else {
            showAlert("This friend is already in your list.");
        }
    }

    @FXML
    private void handleRemoveFriend() {
        String selectedFriend =
                friendsListView.getSelectionModel().getSelectedItem();

        if (selectedFriend == null) {
            showAlert("Please select a friend to remove.");
            return;
        }

        if (contactService.removeContact(selectedFriend)) {
            persistContacts();
            refreshFriendsList();
        }
    }

    private void refreshFriendsList() {
        friendsListView.getItems().clear();

        for (Contact contact : contactService.getContacts()) {
            friendsListView.getItems().add(contact.getUsername());
        }
    }

    private void persistContacts() {
        try {
            saveContacts.run();
            statusLabel.setText("Friend list saved.");
        } catch (RuntimeException e) {
            showAlert("Could not save friends: " + e.getMessage());
        }
    }

    public void openDirectMessage(String username) {
        friendsListView.getSelectionModel().select(username);
    }

    private void refreshConversation() {
        String friend = friendsListView.getSelectionModel().getSelectedItem();
        conversationLabel.setText(friend == null ? "Direct messages" : "Conversation with " + friend);
        messagesListView.getItems().setAll(friend == null || chatService == null ? java.util.List.of() : chatService.getConversation(currentUser, friend));
        if (!messagesListView.getItems().isEmpty()) messagesListView.scrollTo(messagesListView.getItems().size() - 1);
    }

    @FXML
    private void handleSendMessage() {
        String friend = friendsListView.getSelectionModel().getSelectedItem();
        if (friend == null || messageField.getText().isBlank()) {
            showAlert("Select a friend and enter a message.");
            return;
        }
        try {
            chatService.restoreMessages(syncService.loadMessages());
            chatService.sendMessage(currentUser, friend, messageField.getText());
            syncService.saveMessages(chatService.getAllMessages());
            messageField.clear();
            refreshConversation();
            statusLabel.setText("Message saved on this computer.");
        } catch (java.io.IOException | RuntimeException e) {
            showAlert("Cannot save message: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        try {
            chatService.restoreMessages(syncService.loadMessages());
            refreshConversation();
            statusLabel.setText("Messages refreshed.");
        } catch (java.io.IOException | RuntimeException e) {
            showAlert("Cannot load messages: " + e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        onBack.run();
    }

    @FXML
    private void handleSettings() {
        onSettings.run();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Plainsight");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
