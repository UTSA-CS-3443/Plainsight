package edu.utsa.cs3443.plainsight.mason;

import java.util.*;

public class HistoryService {
    public void recordMessage(Message message) {
        List<List<String>> rows = CsvFiles.read(CsvFiles.dataFile("messages.csv"));
        if (rows.isEmpty())
            rows.add(List.of("eventId", "roomId", "senderId", "text", "timestamp"));
        rows.add(List.of(message.eventId(), message.roomId(), message.senderId(), message.text(), Long.toString(message.timestamp())));
        CsvFiles.write(CsvFiles.dataFile("messages.csv"), rows);
    }

    public List<Message> loadMessages(String roomId) {
        List<List<String>> rows = CsvFiles.read(CsvFiles.dataFile("messages.csv"));
        List<Message> messages = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            if (row.size() != 5)
                throw new IllegalStateException("Invalid message record in messages.csv");
            if (row.get(1).equals(roomId))
                messages.add(new Message(row.get(0), row.get(1), row.get(2), row.get(3), Long.parseLong(row.get(4))));
        }
        messages.sort(Comparator.comparingLong(Message::timestamp));
        return messages;
    }
}
