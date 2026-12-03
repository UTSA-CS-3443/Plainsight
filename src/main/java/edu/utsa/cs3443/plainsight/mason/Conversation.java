package edu.utsa.cs3443.plainsight.mason;

public class Conversation {
    private final String roomId;
    private String name;
    private final String kind;
    private String spaceId;
    private boolean encrypted;

    public Conversation(String roomId, String name, String kind) {
        this.roomId = roomId;
        this.name = name;
        this.kind = kind;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getKind() {
        return kind;
    }

    public String getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(String spaceId) {
        this.spaceId = spaceId;
    }

    public boolean isEncrypted() {
        return encrypted;
    }

    public void setEncrypted(boolean value) {
        encrypted = value;
    }

    @Override
    public String toString() {
        return name + (encrypted ? " [encrypted: unsupported]" : "");
    }
}
