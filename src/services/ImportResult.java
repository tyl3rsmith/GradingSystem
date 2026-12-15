
package services;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores the results of a CSV import, including saved and skipped
 * records and any errors or warnings.
 */
public class ImportResult {

    private int saved;
    private int skipped;
    private final List<String> errors = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();

    public void addSaved() { saved++; }

    public void addSkipped() { skipped++; }

    public void addError(int line, String message) {
        errors.add("Line " + line + ": " + message);
    }

    public void addWarning(int line, String message) {
        warnings.add("Line " + line + ": " + message);
    }

    public int getSaved() { return saved; }

    public int getSkipped() { return skipped; }

    public List<String> getErrors() {
        return errors;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
