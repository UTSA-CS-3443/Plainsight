package edu.utsa.cs3443.plainsight.brandon;

import java.util.ArrayList;
import java.util.List;

public class ChatService {

    private final List<Message> messages;

    public ChatService() {
        messages = new ArrayList<>();
    }

    public void sendMessage(String sender, String receiver, String content) {
        if (sender == null || receiver == null ||
                content == null || content.trim().isEmpty()) {
            return;
        }

        Message message = new Message(sender, receiver, content);
        messages.add(message);
    }

    public List<Message> getConversation(String user1, String user2) {
        List<Message> conversation = new ArrayList<>();

        for (Message message : messages) {
            boolean sent =
                    message.sender().equals(user1) &&
                            message.receiver().equals(user2);

            boolean received =
                    message.sender().equals(user2) &&
                            message.receiver().equals(user1);

            if (sent || received) {
                conversation.add(message);
            }
        }

        return conversation;
    }

    public List<Message> getAllMessages() {
        return new ArrayList<>(messages);
    }

    // Integration: restore the saved conversation list when opening Friends.
    public void restoreMessages(List<Message> savedMessages) {
        messages.clear();
        messages.addAll(savedMessages);
    }

    public void clearMessages() {
        messages.clear();
    }
}
