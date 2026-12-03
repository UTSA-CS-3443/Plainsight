package edu.utsa.cs3443.plainsight.brandon;

import java.time.Instant;
import java.time.LocalDateTime;

public record Message(String sender, String receiver, String content, LocalDateTime timestamp) {

    public Message(String sender, String receiver, String content) {
        this(sender, receiver, content, LocalDateTime.now());
    }

    // Integration: preserve a saved message's original timestamp.

    @Override
    public String toString() {
        return sender + ": " + content;
    }

    public String getSender() {
        return "";
    }

    public String getContent() {
        return "";
    }

    public Instant getTimestamp() {
        return null;
    }
}
