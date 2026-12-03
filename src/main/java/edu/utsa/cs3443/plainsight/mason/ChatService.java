package edu.utsa.cs3443.plainsight.mason;

import java.util.*;

public class ChatService {
    private final HistoryService historyService;

    public ChatService(HistoryService historyService) {
        this.historyService = historyService;
    }

    public List<Conversation> loadConversations() {
        List<List<String>> rows = CsvFiles.read(CsvFiles.dataFile("channels.csv"));
        if (rows.isEmpty()) {
            rows.add(List.of("roomId", "name"));
            for (String name : List.of("welcome-rules", "announcements", "general-chat")) rows.add(List.of(name, name));
            CsvFiles.write(CsvFiles.dataFile("channels.csv"), rows);
        }
        List<Conversation> rooms = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            if (row.size() != 2) throw new IllegalStateException("Invalid channel record in channels.csv");
            rooms.add(new Conversation(row.get(0), row.get(1), "room"));
        }
        return rooms;
    }

    public Conversation joinChannel(String name) {
        return joinChannel("hq", name);
    }

    public Conversation joinChannel(String serverId, String name) {
        name = name.trim().toLowerCase(Locale.ROOT).replace(' ', '-');

        if (name.startsWith("#")) {
            name = name.substring(1);
        }

        if (!name.matches("[a-z0-9_-]{1,40}")) {
            throw new IllegalArgumentException(
                    "Use 1–40 letters, numbers, underscores or hyphens for a channel name."
            );
        }

        String roomId = "hq".equals(serverId) ? name : serverId + ":" + name;

        for (Conversation room : loadConversations()) {
            if (room.getRoomId().equals(roomId)) {
                return room;
            }
        }

        var channelsFile = CsvFiles.dataFile("channels.csv");
        List<List<String>> rows = CsvFiles.read(channelsFile);
        rows.add(List.of(roomId, name));
        CsvFiles.write(channelsFile, rows);

        return new Conversation(roomId, name, "room");
    }

    public List<Message> loadMessages(String roomId) {
        String channelKey = roomId.trim().toLowerCase(java.util.Locale.ROOT);

        List<String> posts = switch (channelKey) {
            case "welcome-rules" -> List.of(
                    "Welcome to Plainsight! Treat other members with respect.",
                    "Keep discussions in the right channel. Use #general-chat for group conversations and DMs for one-on-one messages.",
                    "Keep passwords and other personal information out of chat."
            );
            case "announcements" -> List.of(
                    "Welcome to your Plainsight workspace! Start in #welcome-rules, then introduce yourself in #general-chat.",
                    "Use the small + next to Text Channels to add a channel to your current server. The large + under HQ creates a new server.",
                    "Accounts and messages are saved on this computer."
            );
            default -> List.of();
        };

        List<Message> messages = new ArrayList<>();
        for (int i = 0; i < posts.size(); i++) {
            messages.add(new Message(
                    "builtin:" + channelKey + ":" + i,
                    roomId,
                    "Plainsight",
                    posts.get(i),
                    0L
            ));
        }

        messages.addAll(historyService.loadMessages(roomId));
        return messages;
    }
    public void sendMessage(String roomId, String text, String username) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Enter a message first.");
        }

        if (loadConversations().stream().noneMatch(room -> room.getRoomId().equals(roomId))) {
            throw new IllegalArgumentException("Select an existing channel.");
        }

        historyService.recordMessage(new Message(
                java.util.UUID.randomUUID().toString(),
                roomId,
                username,
                text,
                System.currentTimeMillis()
        ));
    }
}
