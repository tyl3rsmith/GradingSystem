package services.impl;

import csv.CSVReader;
import csv.CSVValidator;
import database.StudentDAO;
import model.Student;
import services.ImportResult;
import services.RosterManager;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
    public List<Student> getRoster(int courseId) {
        return studentDAO.getRoster(courseId);
    }

    @Override
    public Map<String, String> getRosterNotes(int courseId) {
        return studentDAO.getRosterNotes(courseId);
    }

    @Override
    public void saveStudentNote(int courseId, String studentId, String note) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("A student must be selected.");
        }
        studentDAO.updateRosterNote(courseId, studentId, note);
    }

}
