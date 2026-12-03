package edu.utsa.cs3443.plainsight.mason;

import java.util.List;

public class UserSession {
    private String userId = "";

    public UserSession() {
    }

    public UserSession(String userId) {
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }

    public void readFromCSV() {
        List<List<String>> rows = CsvFiles.read(CsvFiles.dataFile("session.csv"));
        if (rows.size() > 1 && rows.get(1).size() == 1) userId = rows.get(1).getFirst();
    }

    public void writeToCSV() {
        CsvFiles.write(CsvFiles.dataFile("session.csv"), List.of(List.of("username"), List.of(userId)));
    }
}
