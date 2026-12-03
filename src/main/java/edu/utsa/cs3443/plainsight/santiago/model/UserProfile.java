package edu.utsa.cs3443.plainsight.santiago.model;

public class UserProfile {
    private final String userId;
    private String displayName;
    private String title;
    private String email;
    private String avatarLocation;

    public UserProfile(String userId, String displayName, String title,
                       String email, String avatarLocation) {
        this.userId = userId;
        this.displayName = displayName;
        this.title = title;
        this.email = email;
        this.avatarLocation = avatarLocation;
    }

    public String getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getTitle() {
        return title;
    }

    public String getEmail() {
        return email;
    }

    public String getAvatarLocation() {
        return avatarLocation;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAvatarLocation(String avatarLocation) {
        this.avatarLocation = avatarLocation;
    }
}
