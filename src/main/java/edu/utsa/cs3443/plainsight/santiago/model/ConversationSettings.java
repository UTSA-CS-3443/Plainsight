package edu.utsa.cs3443.plainsight.santiago.model;

public class ConversationSettings {
    private final String roomId;
    private String localLabel;
    private long historyClearCutoff;

    public ConversationSettings(String roomId, String localLabel, long historyClearCutoff) {
        this.roomId = roomId;
        this.localLabel = localLabel;
        this.historyClearCutoff = historyClearCutoff;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getLocalLabel() {
        return localLabel;
    }

    public long getHistoryClearCutoff() {
        return historyClearCutoff;
    }

    public void setLocalLabel(String localLabel) {
        this.localLabel = localLabel;
    }

    public void setHistoryClearCutoff(long historyClearCutoff) {
        this.historyClearCutoff = historyClearCutoff;
    }
}
