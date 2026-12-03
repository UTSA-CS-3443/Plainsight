package edu.utsa.cs3443.plainsight.santiago.service;

import edu.utsa.cs3443.plainsight.santiago.model.ConversationSettings;
import edu.utsa.cs3443.plainsight.santiago.repository.LocalRepository;

public class HistoryService {
    private final LocalRepository localRepository;

    public HistoryService(LocalRepository localRepository) {
        this.localRepository = localRepository;
    }

    public void deleteHistory(String roomId) {
        localRepository.deleteHistory(roomId);
    }

    public void clearMessageCache() {
        localRepository.clearMessageCache();
    }

    public ConversationSettings getConversationSettings(String roomId) {
        return localRepository.loadConversationSettings(roomId);
    }

    public void saveConversationSettings(ConversationSettings settings) {
        localRepository.saveConversationSettings(settings);
    }
}
