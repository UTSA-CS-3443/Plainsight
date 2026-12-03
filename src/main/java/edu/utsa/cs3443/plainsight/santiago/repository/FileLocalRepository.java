package edu.utsa.cs3443.plainsight.santiago.repository;

import edu.utsa.cs3443.plainsight.santiago.model.AppPreferences;
import edu.utsa.cs3443.plainsight.santiago.model.ConversationSettings;
import edu.utsa.cs3443.plainsight.santiago.model.UserProfile;
import edu.utsa.cs3443.plainsight.mason.CsvFiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


public record FileLocalRepository(Path dataDirectoryPath) implements LocalRepository {

    @Override
    public void saveProfile(UserProfile profile) {
        CsvFiles.write(dataDirectoryPath.resolve("profile.csv"), List.of(
                List.of("userId", "displayName", "title", "email", "avatarLocation"),
                List.of(profile.getUserId(), profile.getDisplayName(), profile.getTitle(), profile.getEmail(), profile.getAvatarLocation())));
    }

    @Override
    public UserProfile loadProfile() {
        List<List<String>> rows = CsvFiles.read(dataDirectoryPath.resolve("profile.csv"));
        if (rows.size() < 2) return null;
        List<String> row = rows.get(1);
        if (row.size() != 5) throw new IllegalStateException("Invalid saved profile");
        return new UserProfile(row.get(0), row.get(1), row.get(2), row.get(3), row.get(4));
    }

    @Override
    public void savePreferences(AppPreferences preferences) {
        CsvFiles.write(dataDirectoryPath.resolve("preferences.csv"), List.of(List.of("theme"), List.of(preferences.getTheme())));
    }

    @Override
    public AppPreferences loadPreferences() {
        List<List<String>> rows = CsvFiles.read(dataDirectoryPath.resolve("preferences.csv"));
        return rows.size() < 2 ? null : new AppPreferences(rows.get(1).get(0));
    }

    @Override
    public void saveConversationSettings(ConversationSettings settings) {
        List<List<String>> rows = CsvFiles.read(dataDirectoryPath.resolve("conversation-settings.csv"));
        if (rows.isEmpty()) rows.add(List.of("roomId", "localLabel", "historyClearCutoff"));
        rows.subList(1, rows.size()).removeIf(row -> row.get(0).equals(settings.getRoomId()));
        rows.add(List.of(settings.getRoomId(), settings.getLocalLabel(), Long.toString(settings.getHistoryClearCutoff())));
        CsvFiles.write(dataDirectoryPath.resolve("conversation-settings.csv"), rows);
    }

    @Override
    public ConversationSettings loadConversationSettings(String roomId) {
        List<List<String>> rows = CsvFiles.read(dataDirectoryPath.resolve("conversation-settings.csv"));
        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            if (row.get(0).equals(roomId))
                return new ConversationSettings(roomId, row.get(1), Long.parseLong(row.get(2)));
        }
        return new ConversationSettings(roomId, "", 0);
    }

    @Override
    public void deleteHistory(String roomId) {
        List<List<String>> rows = CsvFiles.read(CsvFiles.dataFile("messages.csv"));
        if (!rows.isEmpty()) {
            rows.subList(1, rows.size()).removeIf(row -> row.size() > 1 && row.get(1).equals(roomId));
            CsvFiles.write(CsvFiles.dataFile("messages.csv"), rows);
        }
    }

    @Override
    public void clearMessageCache() {
        // Local messages are the only copy: confirmation in the controller explains this.
        try {
            Files.deleteIfExists(CsvFiles.dataFile("direct-messages.csv"));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot clear direct messages", e);
        }
        CsvFiles.write(CsvFiles.dataFile("messages.csv"), List.of(List.of("eventId", "roomId", "senderId", "text", "timestamp")));
    }
}
