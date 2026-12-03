package edu.utsa.cs3443.plainsight.mason;

import java.util.*;

public class AccountService {
    public UserSession register(String username, String password) {
        String name = validateUsername(username);
        if (password == null || password.length() < 4)
            throw new IllegalArgumentException("Use a password with at least 4 characters.");
        List<List<String>> rows = CsvFiles.read(CsvFiles.dataFile("users.csv"));
        if (rows.isEmpty()) rows.add(List.of("username", "password"));
        for (int i = 1; i < rows.size(); i++)
            if (rows.get(i).getFirst().equalsIgnoreCase(name))
                throw new IllegalArgumentException("That username already exists. Choose another or sign in.");
        rows.add(List.of(name, password));
        CsvFiles.write(CsvFiles.dataFile("users.csv"), rows);
        return new UserSession(name);
    }

    public UserSession login(String username, String password) {
        String name = validateUsername(username);
        List<List<String>> rows = CsvFiles.read(CsvFiles.dataFile("users.csv"));
        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            if (row.size() == 2 && row.get(0).equalsIgnoreCase(name) && row.get(1).equals(password))
                return new UserSession(row.get(0));
        }
        throw new IllegalArgumentException("Username or password is incorrect. New here? Click Create local account.");
    }


    public String findUsername(String username) {
        List<List<String>> rows = CsvFiles.read(CsvFiles.dataFile("users.csv"));
        for (int i = 1; i < rows.size(); i++)
            if (rows.get(i).size() == 2 && rows.get(i).getFirst().equalsIgnoreCase(username.trim()))
                return rows.get(i).getFirst();
        return null;
    }

    private String validateUsername(String username) {
        String name = username == null ? "" : username.trim();
        if (!name.matches("[A-Za-z0-9_.-]{3,24}"))
            throw new IllegalArgumentException("Use 3–24 letters, numbers, periods, underscores or hyphens for your username.");
        return name;
    }
}
