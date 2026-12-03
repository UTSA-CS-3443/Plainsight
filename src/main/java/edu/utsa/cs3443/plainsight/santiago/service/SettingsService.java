package edu.utsa.cs3443.plainsight.santiago.service;

import edu.utsa.cs3443.plainsight.santiago.model.AppPreferences;
import edu.utsa.cs3443.plainsight.santiago.model.UserProfile;
import edu.utsa.cs3443.plainsight.santiago.repository.LocalRepository;

public class SettingsService {
    private final LocalRepository localRepository;

    public SettingsService(LocalRepository localRepository) {
        this.localRepository = localRepository;
    }

    public UserProfile getProfile() {
        return localRepository.loadProfile();
    }

    public void updateProfile(UserProfile profile) {
        localRepository.saveProfile(profile);
        // TODO: Call the group's MatrixApiClient for supported Matrix profile fields.
    }

    public AppPreferences getPreferences() {
        return localRepository.loadPreferences();
    }

    public void changeTheme(String theme) {
        AppPreferences preferences = getPreferences();
        if (preferences == null) {
            preferences = new AppPreferences(theme);
        } else {
            preferences.setTheme(theme);
        }
        localRepository.savePreferences(preferences);
    }
}
