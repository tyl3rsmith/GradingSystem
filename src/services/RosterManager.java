package services;

import model.Student;

import java.io.IOException;
import java.util.List;

public interface RosterManager {
    ImportResult importRoster(int courseId, String csvPath) throws IOException;
    List<Student> getRoster(int courseId);
}
