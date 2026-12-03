package edu.utsa.cs3443.plainsight.mason;

import edu.utsa.cs3443.plainsight.brandon.SyncService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.geometry.Pos;
import javafx.scene.layout.*;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ChatController {
    private PlainsightApp app;
    private ChatService chatService;
    @FXML
    private ListView<Conversation> conversationList;
    @FXML
    private ListView<Message> messageList;
    @FXML
    private TextField searchField, messageField;
    @FXML
    private Label statusLabel, channelTitle, channelDescription, connectionLabel;
    @FXML
    private Button sendButton;
    private List<Conversation> rooms = new ArrayList<>();
    private String selectedRoomId;

    public void configure(PlainsightApp app, ChatService chatService) {
        this.app = app;
        this.chatService = chatService;
    }

    @FXML
    public void initialize() {
        statusLabel.setText("Select a channel to begin.");
        connectionLabel.setText("LOCAL MODE");
        conversationList.getSelectionModel().selectedItemProperty().addListener((observable, oldRoom, newRoom) -> {
            if (newRoom != null && !newRoom.getRoomId().equals(selectedRoomId)) selectRoom(newRoom);
        });
        searchField.textProperty().addListener((observable, oldText, newText) -> handleSearch());
        conversationList.setPlaceholder(sidebarEmpty());
        conversationList.setCellFactory(view -> new ListCell<>() {
            @Override
            protected void updateItem(Conversation room, boolean empty) {
                super.updateItem(room, empty);
                setText(empty || room == null ? null
                        : ("dm".equals(room.getKind()) ? "DM · " : "#  ") + room.getName());
            }
        });
        VBox empty = new VBox(10, new Label("Your conversations, in one place"), new Label("Select a channel or create one to start chatting."));
        empty.setAlignment(Pos.CENTER);
        empty.getChildren().get(0).getStyleClass().add("empty-title");
        empty.getChildren().get(1).getStyleClass().add("empty-subtitle");
        messageList.setPlaceholder(empty);
        sendButton.setDisable(true);
        messageList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Message message, boolean empty) {
                super.updateItem(message, empty);
                setText(null);
                setGraphic(null);
                if (empty || message == null) return;
                boolean own = app != null && message.senderId().equals(app.getCurrentUserId());
                String sender = displayName(message.senderId());
                Label avatar = new Label(initials(sender));
                avatar.getStyleClass().add("message-avatar");
                Label name = new Label(sender);
                name.getStyleClass().add("message-name");
                Label bubble = new Label(message.text());
                bubble.setWrapText(true);
                bubble.getStyleClass().add("message-bubble");
                if (own) bubble.getStyleClass().add("message-bubble-own");
                bubble.maxWidthProperty().bind(messageList.widthProperty().subtract(120).multiply(0.75));
                Label timestamp = new Label(Instant.ofEpochMilli(message.timestamp()).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("h:mm a")));
                timestamp.getStyleClass().add("message-time");
                VBox content = new VBox(4, name, bubble, timestamp);
                content.setAlignment(own ? Pos.TOP_RIGHT : Pos.TOP_LEFT);
                HBox row = own ? new HBox(12, content, avatar) : new HBox(12, avatar, content);
                row.setAlignment(own ? Pos.TOP_RIGHT : Pos.TOP_LEFT);
                row.prefWidthProperty().bind(messageList.widthProperty().subtract(70));
                setGraphic(row);
            }
        });
    }

    private Label sidebarEmpty() {
        Label label = new Label("No matching channels");
        label.setWrapText(true);
        label.getStyleClass().add("sidebar-empty");
        return label;
    }

    private String displayName(String id) {
        String text = id.startsWith("@") ? id.substring(1) : id;
        int colon = text.indexOf(':');
        return colon < 0 ? text : text.substring(0, colon);
    }

    private String initials(String name) {
        String[] words = name.split("[_ .-]+");
        if (words.length > 1 && !words[0].isEmpty() && !words[1].isEmpty())
            return (words[0].charAt(0) + words[1].substring(0, 1)).toUpperCase(Locale.ROOT);
        return name.isEmpty() ? "?" : name.substring(0, Math.min(2, name.length())).toUpperCase(Locale.ROOT);
    }

    private void reloadSidebar() {
        rooms = new ArrayList<>();

        for (Conversation room : chatService.loadConversations()) {
            String roomId = room.getRoomId();
            boolean belongsHere = "hq".equals(activeServerId)
                    ? !roomId.contains(":")
                    : roomId.startsWith(activeServerId + ":");

            if (belongsHere) {
                rooms.add(room);
            }
        }

        for (var friend : new ContactStore().load(app.getCurrentUserId()).getContacts()) {
            String username = friend.getUsername();
            rooms.add(new Conversation("dm:" + username, username, "dm"));
        }
    }

    public void startChat() {
        try {
            reloadServerButtons();
            reloadSidebar();
            handleSearch();
            openConversation("general-chat");
        } catch (IllegalStateException e) {
            showError(e.getMessage());
        }
    }

    public void stopChat() {
    }

    public void openConversation(String roomId) {
        searchField.clear();
        for (Conversation room : rooms)
            if (room.getRoomId().equals(roomId)) {
                conversationList.getSelectionModel().select(room);
                return;
            }
    }

    @FXML
    public void handleRoomSelection() {
        Conversation room = conversationList.getSelectionModel().getSelectedItem();
        if (room != null) selectRoom(room);
    }

    private void selectRoom(Conversation room) {
        boolean dm = "dm".equals(room.getKind());
        channelDescription.setText(dm ? "Direct message" : "Local channel");
        messageField.setPromptText("Message " + (dm ? "@" : "#") + room.getName());
        selectedRoomId = room.getRoomId();
        channelTitle.setText(room.getName());
        channelDescription.setText("Local channel");
        messageField.setPromptText("Message #" + room.getName());
        sendButton.setDisable(false);
        refreshMessages();
    }

    @FXML
    public void handleSend() {
        if (selectedRoomId == null) {
            showError("Select a channel first.");
            return;
        }
        try {
            if (selectedRoomId.startsWith("dm:")) {
                sendDirectMessage(selectedRoomId.substring(3), messageField.getText());
            } else {
                chatService.sendMessage(selectedRoomId, messageField.getText(), app.getCurrentUserId());
            }
            messageField.clear();
            refreshMessages();
        } catch (IllegalArgumentException | IllegalStateException | IOException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private VBox serverButtons;

    private String activeServerId = "hq";

    private void reloadServerButtons() {
        serverButtons.getChildren().clear();

        for (List<String> row : CsvFiles.read(CsvFiles.dataFile("servers.csv"))) {
            String id = row.get(0);
            String name = row.get(1);

            Button button = new Button(initials(name));
            button.getStyleClass().add("space-button");
            if (id.equals(activeServerId)) {
                button.getStyleClass().add("space-active");
            }

            button.setTooltip(new Tooltip(name));
            button.setAccessibleText(name);
            button.setOnAction(event -> switchServer(id, name));

            MenuItem deleteItem = new MenuItem("Delete Server");
            deleteItem.setOnAction(event -> deleteServer(id, name));

            ContextMenu menu = new ContextMenu(deleteItem);
            button.setOnContextMenuRequested(event -> {
                menu.show(button, event.getScreenX(), event.getScreenY());
                event.consume();
            });

            serverButtons.getChildren().add(button);
        }
    }

    private void deleteServer(String id, String name) {
        if ("hq".equals(id)) {
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.initOwner(serverButtons.getScene().getWindow());
        confirm.setTitle("Delete Server");
        confirm.setHeaderText("Delete " + name + "?");
        confirm.setContentText(
                "This permanently deletes this server, its channels, and their messages.");

        ButtonType delete = new ButtonType("Delete Server", ButtonBar.ButtonData.OK_DONE);
        confirm.getButtonTypes().setAll(ButtonType.CANCEL, delete);

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != delete) {
            return;
        }

        try {
            String prefix = id + ":";

            var messagesFile = CsvFiles.dataFile("messages.csv");
            var messages = CsvFiles.read(messagesFile);
            if (messages.removeIf(row -> row.size() >= 2 && row.get(1).startsWith(prefix))) {
                CsvFiles.write(messagesFile, messages);
            }

            var channelsFile = CsvFiles.dataFile("channels.csv");
            var channels = CsvFiles.read(channelsFile);
            if (channels.removeIf(row -> !row.isEmpty() && row.getFirst().startsWith(prefix))) {
                CsvFiles.write(channelsFile, channels);
            }

            var serversFile = CsvFiles.dataFile("servers.csv");
            var servers = CsvFiles.read(serversFile);
            servers.removeIf(row -> !row.isEmpty() && id.equals(row.getFirst()));
            CsvFiles.write(serversFile, servers);

            if (id.equals(activeServerId)) {
                switchServer("hq", "HQ");
            } else {
                reloadServerButtons();
            }
        } catch (IllegalStateException e) {
            showError("Could not finish deleting the server: " + e.getMessage());
        }
    }

    @FXML
    public void handleCreateServer() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.initOwner(serverButtons.getScene().getWindow());
        dialog.setTitle("Create Server");
        dialog.setHeaderText("Create a local server");
        dialog.setContentText("Server name:");

        dialog.showAndWait().map(String::trim).filter(name -> !name.isEmpty())
                .ifPresent(name -> {
                    try {
                        String id = UUID.randomUUID().toString();
                        chatService.joinChannel(id, "general");
                        List<List<String>> rows = CsvFiles.read(CsvFiles.dataFile("servers.csv"));
                        rows.add(List.of(id, name));
                        CsvFiles.write(CsvFiles.dataFile("servers.csv"), rows);
                        switchServer(id, name);
                    } catch (IllegalArgumentException | IllegalStateException e) {
                        showError(e.getMessage());
                    }
                });
    }

    private void switchServer(String id, String name) {
        activeServerId = id;
        selectedRoomId = null;
        conversationList.getSelectionModel().clearSelection();
        messageList.getItems().clear();
        channelTitle.setText(name);
        channelDescription.setText("Select a channel");
        messageField.clear();
        messageField.setPromptText("Select a channel to start messaging");
        sendButton.setDisable(true);

        reloadServerButtons();
        reloadSidebar();
        searchField.clear();
        handleSearch();

        rooms.stream()
                .filter(room -> !"dm".equals(room.getKind()))
                .findFirst()
                .ifPresent(room -> openConversation(room.getRoomId()));
    }

    @FXML
    public void handleJoinChannel() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.initOwner(conversationList.getScene().getWindow());
        dialog.setTitle("Add Channel");
        dialog.setHeaderText("Create or open a channel");
        dialog.setContentText("Channel name:");
        dialog.getEditor().setPromptText("e.g., project-planning");

        dialog.showAndWait().filter(name -> !name.isBlank()).ifPresent(name -> {
            try {
                Conversation room = chatService.joinChannel(activeServerId, name);
                reloadSidebar();

                searchField.clear();
                handleSearch();
                openConversation(room.getRoomId());

                int selectedIndex = conversationList.getSelectionModel().getSelectedIndex();
                if (selectedIndex >= 0) {
                    conversationList.scrollTo(selectedIndex);
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                showError(e.getMessage());
            }
        });
    }

    @FXML
    public void handleSearch() {
        String query = searchField.getText().toLowerCase(Locale.ROOT);
        List<Conversation> filtered = rooms.stream().filter(room -> room.getName().toLowerCase(Locale.ROOT).contains(query)).toList();
        conversationList.getItems().setAll(filtered);
        if (selectedRoomId != null)
            filtered.stream().filter(room -> room.getRoomId().equals(selectedRoomId)).findFirst().ifPresent(room -> conversationList.getSelectionModel().select(room));
    }

    @FXML
    public void handleHome() {
        switchServer("hq", "HQ");
    }

    @FXML
    public void handleRefresh() {
        refreshMessages();
    }

    @FXML
    public void handleOpenFriends() {
        app.showFriendsScreen();
    }

    @FXML
    public void handleOpenSettings() {
        app.showSettingsScreen();
    }

    @FXML
    public void handleLogout() {
        app.logout();
    }

    public void refreshMessages() {
        if (selectedRoomId == null) return;
        try {
            messageList.getItems().setAll(selectedRoomId.startsWith("dm:")
                    ? loadDirectMessages(selectedRoomId.substring(3))
                    : chatService.loadMessages(selectedRoomId));
            if (!messageList.getItems().isEmpty()) messageList.scrollTo(messageList.getItems().size() - 1);
            statusLabel.getStyleClass().remove("status-error");
            statusLabel.setText("Signed in as " + app.getCurrentUserId() + " · Saved on this computer");
        } catch (IllegalStateException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void showError(String message) {
        if (!statusLabel.getStyleClass().contains("status-error"))
            statusLabel.getStyleClass().add("status-error");
        statusLabel.setText(message);
    }

    private SyncService directMessageStore() {
        return new SyncService(
                CsvFiles.dataFile("direct-messages.csv").toString());
    }

    private List<Message> loadDirectMessages(String peer) throws IOException {
        var chat = new edu.utsa.cs3443.plainsight.brandon.ChatService();
        chat.restoreMessages(directMessageStore().loadMessages());

        return chat.getConversation(app.getCurrentUserId(), peer).stream()
                .map(message -> {
                    assert message.getTimestamp() != null;
                    return new Message(
                            "direct-message",
                            selectedRoomId,
                            message.getSender(),
                            message.getContent(),
                            message.getTimestamp()
                                    .atZone(ZoneId.systemDefault())
                                    .toInstant().toEpochMilli());
                })
                .toList();
    }

    private void sendDirectMessage(String peer, String text) throws IOException {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Enter a message first.");
        }

        var store = directMessageStore();
        var chat = new edu.utsa.cs3443.plainsight.brandon.ChatService();
        chat.restoreMessages(store.loadMessages());
        chat.sendMessage(app.getCurrentUserId(), peer, text);
        store.saveMessages(chat.getAllMessages());
    }

}
