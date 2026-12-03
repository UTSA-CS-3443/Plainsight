package edu.utsa.cs3443.plainsight.santiago.model;

public class AppPreferences {
    private String theme;

    public AppPreferences(String theme) {
        this.theme = theme;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }
}
