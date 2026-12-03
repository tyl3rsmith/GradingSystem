package csv;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// Reads and parses CSV files
public class CSVReader {

    public List<String[]> readCSV(String filePath) throws IOException {

        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path is required.");
        }

        List<String[]> rows = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {

            String line;

            while ((line = br.readLine()) != null) {
                String[] values = line.split(",", -1);

                for (int i = 0; i < values.length; i++) {
                    values[i] = values[i].trim();
                }

                rows.add(values);
            }
        }

        return rows;
    }

    // option to skip the csv header
    public List<String[]> readCSV(String filePath, boolean skipHeader) throws IOException {

        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("File path is required.");
        }

        List<String[]> rows = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(Path.of(filePath), StandardCharsets.UTF_8)) {

            String line;

            if (skipHeader) {
                br.readLine();
            }

            while ((line = br.readLine()) != null) {
                String[] values = line.split(",", -1);

                for (int i = 0; i < values.length; i++) {
                    values[i] = values[i].trim();
                }

                rows.add(values);
            }
        }

        return rows;
    }
}