package csv;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Validates CSV structure and required fields
public class CSVValidator {

    public Map<String, Integer> indexHeader(String[] header) {
        Map<String, Integer> index = new HashMap<>();
        for (int i = 0; i < header.length; i++) {
            String name = header[i].replace("﻿", "").trim().toLowerCase().replace(' ', '_');
            if (!name.isEmpty()) {
                index.putIfAbsent(name, i);
            }
        }
        return index;
    }

    public List<String> missingColumns(Map<String, Integer> header, String... required) {
        List<String> missing = new ArrayList<>();
        for (String column : required) {
            if (!header.containsKey(column)) {
                missing.add(column);
            }
        }
        return missing;
    }

    public boolean isBlankRow(String[] row) {
        for (String value : row) {
            if (value != null && !value.isBlank()) {
                return false;
            }
        }
        return true;
    }

    public String value(String[] row, Map<String, Integer> header, String column) {
        Integer i = header.get(column);
        if (i == null || i >= row.length || row[i] == null) {
            return "";
        }
        return row[i].trim();
    }
    
}
