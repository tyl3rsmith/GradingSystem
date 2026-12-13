package csv;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

// Exports data to UTF-8 CSV files.
public class CSVWriter {

    public void writeCSV(String filePath, List<String[]> rows) throws IOException {
        writeCSV(filePath, rows, null);
    }

    public void writeCSV(
            String filePath,
            List<String[]> rows,
            String[] header
    ) throws IOException {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("A file path is required.");
        }
        if (rows == null) {
            throw new IllegalArgumentException("Rows cannot be null.");
        }

        for (String[] row : rows) {
            if (row == null) {
                throw new IllegalArgumentException(
                        "Rows cannot contain null entries."
                );
            }
            if (header != null && row.length != header.length) {
                throw new IllegalArgumentException(
                        "Mismatch between header and data."
                );
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
                Path.of(filePath),
                StandardCharsets.UTF_8
        )) {
            if (header != null) {
                writeRow(writer, header);
            }
            for (String[] row : rows) {
                writeRow(writer, row);
            }
        }
    }

    private static void writeRow(BufferedWriter writer, String[] fields)
            throws IOException {
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                writer.write(',');
            }

            String field = fields[i] == null ? "" : fields[i];
            boolean quote = field.contains(",")
                    || field.contains("\"")
                    || field.contains("\n")
                    || field.contains("\r");

            if (quote) {
                writer.write('"');
                writer.write(field.replace("\"", "\"\""));
                writer.write('"');
            } else {
                writer.write(field);
            }
        }
        writer.newLine();
    }
}
