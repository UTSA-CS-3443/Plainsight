package edu.utsa.cs3443.plainsight.mason;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;


public final class CsvFiles {
    private CsvFiles() {
    }

    public static Path dataFile(String name) {
        return Path.of(System.getProperty("plainsight.dataDir", "data")).resolve(name);
    }

    public static List<List<String>> read(Path file) {
        try {
            if (!Files.exists(file)) return new ArrayList<>();
            String text = Files.readString(file);
            List<List<String>> rows = new ArrayList<>();
            List<String> row = new ArrayList<>();
            StringBuilder cell = new StringBuilder();
            boolean quoted = false;
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c == '"') {
                    if (quoted && i + 1 < text.length() && text.charAt(i + 1) == '"') {
                        cell.append('"');
                        i++;
                    } else quoted = !quoted;
                } else if (c == ',' && !quoted) {
                    row.add(cell.toString());
                    cell.setLength(0);
                } else if ((c == '\n' || c == '\r') && !quoted) {
                    if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') i++;
                    row.add(cell.toString());
                    cell.setLength(0);
                    rows.add(row);
                    row = new ArrayList<>();
                } else cell.append(c);
            }
            if (quoted) throw new IOException("Unclosed quote in CSV file");
            if (!row.isEmpty() || !cell.isEmpty()) {
                row.add(cell.toString());
                rows.add(row);
            }
            return rows;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file.getFileName(), e);
        }
    }


    public static void write(Path file, List<List<String>> rows) {
        Path temporary = null;
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            StringBuilder text = new StringBuilder();
            for (List<String> row : rows) {
                for (int i = 0; i < row.size(); i++) {
                    if (i > 0) text.append(',');
                    text.append('"').append(row.get(i).replace("\"", "\"\"")).append('"');
                }
                text.append('\n');
            }
            temporary = Files.createTempFile(file.toAbsolutePath().getParent(), "plainsight-", ".tmp");
            Files.writeString(temporary, text);
            Files.move(temporary, file.toAbsolutePath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot save " + file.getFileName(), e);
        } finally {
            if (temporary != null) try {
                Files.deleteIfExists(temporary);
            } catch (IOException ignored) {
            }
        }
    }
}
