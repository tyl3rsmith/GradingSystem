package services;

import model.Student;

import java.util.List;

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
