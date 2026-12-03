package edu.utsa.cs3443.plainsight.mason;


public record Message(String eventId, String roomId, String senderId, String text, long timestamp) {
}
