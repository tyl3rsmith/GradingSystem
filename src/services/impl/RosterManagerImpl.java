package services.impl;

import csv.CSVReader;
import csv.CSVValidator;
import database.StudentDAO;
import model.Enrollment;
import model.Student;
import services.ImportResult;
import services.RosterManager;
import services.RosterPreview;

import java.io.IOException;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import database.DatabaseConnection;
import java.sql.Connection;

/**
 * Handles roster imports, student notes, and roster reconciliation.
 * It validates CSV files, previews changes to the roster, and applies
 * confirmed changes while preserving historical enrollment records.
 */

public class RosterManagerImpl implements RosterManager {

    private final StudentDAO studentDAO;
    private final CSVReader reader = new CSVReader();
    private final CSVValidator validator = new CSVValidator();

    public RosterManagerImpl(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    @Override
    public ImportResult importRoster(int courseId, String csvPath) throws IOException {
        ImportResult result = new ImportResult();
        List<String[]> rows = reader.readCSV(csvPath);

        if (rows.isEmpty()) {
            result.addError(1, "File is empty.");
            return result;
        }

        Map<String, Integer> header = validator.indexHeader(rows.get(0));
        List<String> missing = validator.missingColumns(header, "student_id");
        if (!missing.isEmpty()) {
            result.addError(1, "Missing required column(s): " + String.join(", ", missing));
            return result;
        }

        Set<String> seen = new HashSet<>();
        for (int i = 1; i < rows.size(); i++) {
            int line = i + 1;
            String[] row = rows.get(i);
            if (validator.isBlankRow(row)) {
                continue;
            }

            String id = validator.value(row, header, "student_id");
            String name = validator.value(row, header, "student_name");
            String email = validator.value(row, header, "email");

            if (id.isEmpty()) {
                result.addError(line, "Student ID is missing.");
                continue;
            }
            if (!seen.add(id)) {
                result.addError(line, "Student ID " + id + " appears more than once in this file.");
                continue;
            }
            if (name.isEmpty()) {
                result.addWarning(line, "Student " + id + " has no name.");
            }
            if (!email.isEmpty() && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                result.addWarning(line, "Email \"" + email + "\" for " + id + " doesn't look valid.");
            }

            studentDAO.saveStudent(new Student(id, name, email));
            studentDAO.enroll(courseId, id);
            result.addSaved();
        }
        return result;
    }

    @Override
    public void saveStudentNote(int courseId, String studentId, String note) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("A student must be selected.");
        }
        studentDAO.updateRosterNote(courseId, studentId, note);
    }



    @Override
    public RosterPreview previewRoster(int courseId, String csvPath) throws IOException, SQLException {
        List<String[]> rows = reader.readCSV(csvPath);

        List<Student> importedStudents = new ArrayList<>();
        List<String> addedIds = new ArrayList<>();
        List<String> retainedIds = new ArrayList<>();
        List<String> reactivatedIds = new ArrayList<>();
        List<String> deactivatedIds = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        // Validate that the CSV is not empty.
        if (rows.isEmpty()) {
            errors.add("The CSV file is empty.");
            return new RosterPreview(importedStudents, addedIds, retainedIds, reactivatedIds, deactivatedIds, errors);
        }

        // Validate required columns.
        Map<String, Integer> header = validator.indexHeader(rows.get(0));
        List<String> missing = validator.missingColumns(header, "student_id");

        if (!missing.isEmpty()) {
            errors.add("Missing required column(s): " + String.join(", ", missing));
            return new RosterPreview(importedStudents, addedIds, retainedIds, reactivatedIds, deactivatedIds, errors);
        }

        // Load all existing enrollments, including inactive ones.
        List<Enrollment> existingEnrollments = studentDAO.getAllEnrollments(courseId);

        Map<String, Enrollment> existingById = new HashMap<>();

        for (Enrollment enrollment : existingEnrollments) {
            String id = enrollment.getStudent().getStudentId();
            existingById.put(id, enrollment);
        }

        Set<String> importedIds = new HashSet<>();

        // Process imported students.
        for (int i = 1; i < rows.size(); i++) {
            int line = i + 1;
            String[] row = rows.get(i);

            if (validator.isBlankRow(row)) {
                continue;
            }

            String id = validator.value(row, header, "student_id");
            String name = validator.value(row, header, "student_name");
            String email = validator.value(row, header, "email");

            if (id.isEmpty()) {
                errors.add("Line " + line + ": Student ID is missing.");
                continue;
            }

            if (!importedIds.add(id)) {
                errors.add("Line " + line + ": Student ID " + id + " appears more than once.");
                continue;
            }

            if (name.isEmpty()) {
                // Keep the student in the preview, but report the missing name.
                errors.add("Line " + line + ": Student " + id + " has no name.");
            }

            if (!email.isEmpty() && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                errors.add("Line " + line + ": Invalid email for student " + id + ".");
            }

            importedStudents.add(new Student(id, name, email));
            Enrollment existing = existingById.get(id);

            if (existing == null) {
                addedIds.add(id);
            } else if (!existing.isActive()) {
                reactivatedIds.add(id);
            } else {
                retainedIds.add(id);
            }
        }

        // Find currently active students missing from the new CSV.
        for (Enrollment enrollment : existingEnrollments) {
            String id = enrollment.getStudent().getStudentId();

            if (enrollment.isActive() && !importedIds.contains(id)) {
                deactivatedIds.add(id);
            }
        }

        return new RosterPreview(importedStudents, addedIds, retainedIds, reactivatedIds, deactivatedIds, errors);
    }


    @Override
    public ImportResult applyRosterPreview(int courseId, RosterPreview preview) throws SQLException {
        ImportResult result = new ImportResult();

        // Do not apply invalid previews or ones with errors.
        if (preview == null) {
            throw new IllegalArgumentException("Roster preview cannot be null.");
        }

        if (preview.hasErrors()) {
            throw new IllegalArgumentException("Cannot apply a roster preview containing errors.");
        }

        Connection conn = DatabaseConnection.getConnection();
        boolean originalAutoCommit = conn.getAutoCommit(); // Keep track of the connection's original transaction setting.

        try {
            conn.setAutoCommit(false); // We must manually commit changes.

            // Make sure the database still matches the preview.
            validatePreviewIsCurrent(courseId, preview);

            // Save student information and enroll/reactivate students.
            for (Student student : preview.importedStudents()) {

                studentDAO.saveStudent(student);
                studentDAO.enroll(courseId, student.getStudentId());

                result.addSaved();
            }

            // Deactivate students missing from the imported roster.
            for (String studentId : preview.deactivatedIds()) {
                studentDAO.deactivateEnrollment(courseId, studentId);
            }

            // Commit if all changes succeeded.
            conn.commit();

        } catch (SQLException | RuntimeException e) {
            // Undo all changes if anything failed.
            try {
                conn.rollback();
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }

            throw new SQLException("Roster reconciliation failed. All changes were rolled back.", e);

        } finally {
            // Restore the connection's original transaction setting.
            try {
                conn.setAutoCommit(originalAutoCommit);
            } catch (SQLException e) {
                throw new SQLException("Could not restore database auto-commit setting.", e);
            }
        }

        return result;
    }

    private void validatePreviewIsCurrent(int courseId, RosterPreview preview) throws SQLException {
        List<Enrollment> currentEnrollments = studentDAO.getAllEnrollments(courseId);
        Map<String, Boolean> currentStatus = new HashMap<>();

        for (Enrollment enrollment : currentEnrollments) {
            String id = enrollment.getStudent().getStudentId();
            currentStatus.put(id, enrollment.isActive());
        }

        // Students that were already enrolled when the preview was created.
        Map<String, Boolean> expectedStatus = new HashMap<>();

        for (String id : preview.retainedIds()) {
            expectedStatus.put(id, true);
        }

        for (String id : preview.reactivatedIds()) {
            expectedStatus.put(id, false);
        }

        for (String id : preview.deactivatedIds()) {
            expectedStatus.put(id, true);
        }

        // New students should not already have an enrollment.
        for (String id : preview.addedIds()) {
            if (currentStatus.containsKey(id)) {
                throw new SQLException("Roster preview is outdated. Student " + id + " has since been enrolled.");
            }
        }

        // Every existing enrollment must still have the expected status.
        if (!currentStatus.equals(expectedStatus)) {
            throw new SQLException("Roster preview is outdated because enrollments have changed. " + "Please preview the CSV again.");
        }
    }

}
