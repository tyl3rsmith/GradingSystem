package services;

import model.Student;

import java.util.List;

/** Stores the results of validating and comparing an imported roster CSV against the course's existing roster */
public record RosterPreview(
        List<Student> importedStudents,
        List<String> addedIds,
        List<String> retainedIds,
        List<String> reactivatedIds,
        List<String> deactivatedIds,
        List<String> errors
) {
    public RosterPreview {
        importedStudents = List.copyOf(importedStudents);
        addedIds = List.copyOf(addedIds);
        retainedIds = List.copyOf(retainedIds);
        reactivatedIds = List.copyOf(reactivatedIds);
        deactivatedIds = List.copyOf(deactivatedIds);
        errors = List.copyOf(errors);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
