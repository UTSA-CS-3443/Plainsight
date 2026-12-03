package edu.utsa.cs3443.plainsight.santiago.repository;

import edu.utsa.cs3443.plainsight.santiago.model.AppPreferences;
import edu.utsa.cs3443.plainsight.santiago.model.ConversationSettings;
import edu.utsa.cs3443.plainsight.santiago.model.UserProfile;

public interface LocalRepository {
    void saveProfile(UserProfile profile);

    UserProfile loadProfile();

    void savePreferences(AppPreferences preferences);

    AppPreferences loadPreferences();

    void saveConversationSettings(ConversationSettings settings);

    ConversationSettings loadConversationSettings(String roomId);

    void deleteHistory(String roomId);

    void clearMessageCache();
}
