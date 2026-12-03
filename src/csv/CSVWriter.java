package csv;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Exports data to CSV files
public class CSVWriter {

    public void writeCSV(String filePath, List<String[]> rows) throws IOException {
        if (rows == null) {
            throw new IllegalArgumentException("Rows cannot be null");
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8)) {
            for (String[] row : rows) {
                writer.write(String.join(",", row));
                writer.newLine();
            }
        }
    }
    public void writeCSV(String filePath, List<String[]> rows, String[] header) throws IOException {
        if (rows == null) {
            throw new IllegalArgumentException("Rows cannot be null");
        }

        if (header != null) {
            for (String[] row : rows) {
                if (row.length != header.length) {
                    throw new IllegalArgumentException("Mismatch between header and data");
                }
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8)) {

            writer.write(String.join(",", header));
            writer.newLine();

            for (String[] row : rows) {
                writer.write(String.join(",", row));
                writer.newLine();
            }
        }
    }
}