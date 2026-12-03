package edu.utsa.cs3443.plainsight.brandon;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SyncService {

    private final Path filePath;

    public SyncService(String fileName) {
        this.filePath = Path.of(fileName);
    }

    public void saveMessages(List<Message> messages)
            throws IOException {

        if (filePath.toAbsolutePath().getParent() != null)
            Files.createDirectories(filePath.toAbsolutePath().getParent());
        List<String> lines = new ArrayList<>();

        for (Message message : messages) {
            String line =
                    escape(message.sender()) + "," +
                            escape(message.receiver()) + "," +
                            escape(message.content()) + "," + message.timestamp();

            lines.add(line);
        }

        Files.write(filePath, lines, StandardCharsets.UTF_8);
    }

    public List<Message> loadMessages() throws IOException {
        List<Message> messages = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return messages;
        }

        List<String> lines =
                Files.readAllLines(filePath, StandardCharsets.UTF_8);

        for (String line : lines) {
            String[] parts = line.split(",", 4);

            if (parts.length >= 3) {
                messages.add(new Message(
                        unescape(parts[0]),
                        unescape(parts[1]),
                        unescape(parts[2]),
                        parts.length == 4 ? java.time.LocalDateTime.parse(parts[3]) : java.time.LocalDateTime.now()
                ));
            }
        }

        return messages;
    }

    private String escape(String value) {
        return value.replace("%", "%25")
                .replace(",", "%2C")
                .replace("\n", "%0A")
                .replace("\r", "%0D");
    }

    private String unescape(String value) {
        return value.replace("%0D", "\r")
                .replace("%0A", "\n")
                .replace("%2C", ",")
                .replace("%25", "%");
    }
}
