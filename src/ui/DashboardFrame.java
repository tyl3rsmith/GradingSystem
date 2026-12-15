package ui;

import model.Course;
import model.Professor;
import services.AssignmentManager;
import services.CourseManager;
import services.GradeManager;
import services.GradebookManager;
import services.LoginManager;
import services.RosterManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.Year;
import java.util.List;
import java.util.Objects;

/**
 * DashboardFrame provides the main dashboard for the professor after
 * logging in. It displays the professor's classes and allows them to
 * create new classes, copy assignments from existing classes, open
 * classes, delete classes, and log out. It uses the manager classes
 * to load and modify course data and refreshes the class list when
 * changes are made.
 */

public class DashboardFrame extends JFrame {
    private final Professor professor;
    private final CourseManager courseManager;
    private final LoginManager loginManager;
    private final RosterManager rosterManager;
    private final GradeManager gradeManager;
    private final AssignmentManager assignmentManager;
    private final GradebookManager gradebookManager;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{
                    "Class", "Semester", "Year", "Assignments",
                    "Weight mode", "Course ID"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable courseTable = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel(" ");

    public DashboardFrame(
            Professor professor,
            CourseManager courseManager,
            LoginManager loginManager,
            RosterManager rosterManager,
            GradeManager gradeManager,
            AssignmentManager assignmentManager,
            GradebookManager gradebookManager
    ) {
        super("Grading System — Classes");

        this.professor = Objects.requireNonNull(professor);
        this.courseManager = Objects.requireNonNull(courseManager);
        this.loginManager = Objects.requireNonNull(loginManager);
        this.rosterManager = Objects.requireNonNull(rosterManager);
        this.gradeManager = Objects.requireNonNull(gradeManager);
        this.assignmentManager = Objects.requireNonNull(assignmentManager);
        this.gradebookManager = Objects.requireNonNull(gradebookManager);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(buildContent());
        pack();
        setLocationRelativeTo(null);

        refreshCourses();
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(new Color(242, 245, 250));
        content.setBorder(new EmptyBorder(28, 32, 24, 32));
        content.setPreferredSize(new Dimension(900, 600));

        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setOpaque(false);

        JPanel headings = new JPanel();
        headings.setLayout(new BoxLayout(headings, BoxLayout.Y_AXIS));
        headings.setOpaque(false);

        JLabel title = new JLabel("Classes");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));

        JLabel greeting = new JLabel("Hello, " + professor.getName());
        greeting.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        greeting.setForeground(new Color(95, 105, 120));

        headings.add(title);
        headings.add(Box.createVerticalStrut(6));
        headings.add(greeting);

        JButton openButton = new JButton("Open class");
        openButton.setEnabled(false);
        openButton.addActionListener(event -> openSelectedCourse());

        JButton deleteButton = new JButton("Delete class");
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(event -> deleteSelectedCourse());

        courseTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                boolean hasSelection = courseTable.getSelectedRow() >= 0;
                openButton.setEnabled(hasSelection);
                deleteButton.setEnabled(hasSelection);
            }
        });

        JButton addButton = new JButton("Add class");
        addButton.addActionListener(event -> addClass());

        JButton logoutButton = new JButton("Log out");
        logoutButton.addActionListener(event -> logOut());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(openButton);
        actions.add(addButton);
        actions.add(deleteButton);
        actions.add(logoutButton);

        header.add(headings, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        courseTable.setRowHeight(32);
        courseTable.setFillsViewportHeight(true);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        courseTable.setAutoCreateRowSorter(true);

        courseTable.getColumnModel().getColumn(5).setMinWidth(0);
        courseTable.getColumnModel().getColumn(5).setMaxWidth(0);
        courseTable.getColumnModel().getColumn(5).setPreferredWidth(0);

        JScrollPane tableScrollPane = new JScrollPane(courseTable);
        tableScrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(220, 225, 234)
        ));

        statusLabel.setBorder(new EmptyBorder(2, 0, 0, 0));
        statusLabel.setForeground(new Color(95, 105, 120));

        content.add(header, BorderLayout.NORTH);
        content.add(tableScrollPane, BorderLayout.CENTER);
        content.add(statusLabel, BorderLayout.SOUTH);

        return content;
    }

    private void refreshCourses() {
        try {
            courseManager.loadCourses(professor);
            List<Course> courses = professor.getCourses();
            tableModel.setRowCount(0);

            for (Course course : courses) {
                String weightMode = "TYPE".equals(course.getWeightingMode())
                        ? "By assignment type"
                        : "By assignment";

                tableModel.addRow(new Object[]{
                        course.getName(),
                        course.getSemester(),
                        course.getYear(),
                        course.getAssignmentCount(),
                        weightMode,
                        course.getId()
                });
            }

            statusLabel.setForeground(new Color(95, 105, 120));
            statusLabel.setText(courses.isEmpty()
                    ? "No classes yet. Select “Add class” to get started."
                    : "Showing " + courses.size()
                            + (courses.size() == 1 ? " class." : " classes."));
        } catch (RuntimeException exception) {
            statusLabel.setForeground(new Color(180, 45, 45));
            statusLabel.setText(
                    "Could not load classes: " + exception.getMessage()
            );
        }
    }

    private void openSelectedCourse() {
        int selectedViewRow = courseTable.getSelectedRow();
        if (selectedViewRow < 0) {
            return;
        }

        int selectedModelRow =
                courseTable.convertRowIndexToModel(selectedViewRow);
        int courseId = ((Number) tableModel.getValueAt(
                selectedModelRow, 5
        )).intValue();

        try {
            Course course = courseManager.openCourse(courseId);
            setVisible(false);

            CourseDetailFrame detailFrame = new CourseDetailFrame(
                    course,
                    courseManager,
                    rosterManager,
                    gradeManager,
                    assignmentManager,
                    gradebookManager,
                    () -> {
                        refreshCourses();
                        setVisible(true);
                    }
            );
            detailFrame.setVisible(true);
        } catch (RuntimeException exception) {
            setVisible(true);
            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Could not open class",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void addClass() {
        List<Course> existingCourses;
        try {
            courseManager.loadCourses(professor);
            existingCourses = professor.getCourses();
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not load existing classes for templates: "
                            + exception.getMessage(),
                    "Could not load class templates",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JTextField nameField = new JTextField(18);
        JComboBox<String> semesterField = new JComboBox<>(
                new String[]{"Spring", "Summer", "Fall", "Winter"}
        );
        JSpinner yearField = new JSpinner(new SpinnerNumberModel(
                Year.now().getValue(), 2000, 2100, 1
        ));
        yearField.setEditor(new JSpinner.NumberEditor(yearField, "#"));
        JComboBox<String> weightingField = new JComboBox<>(
                new String[]{"By assignment", "By assignment type"}
        );
        JComboBox<CourseTemplateOption> templateField = new JComboBox<>();
        templateField.addItem(new CourseTemplateOption(null));
        for (Course existingCourse : existingCourses) {
            templateField.addItem(new CourseTemplateOption(existingCourse));
        }
        templateField.addActionListener(event -> {
            Course template = selectedTemplate(templateField);
            if (template == null) {
                weightingField.setEnabled(true);
                return;
            }

            weightingField.setSelectedItem(
                    "ASSIGNMENT".equals(template.getWeightingMode())
                            ? "By assignment"
                            : "By assignment type"
            );
            weightingField.setEnabled(false);
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.add(new JLabel("Class name:"));
        form.add(nameField);
        form.add(new JLabel("Semester:"));
        form.add(semesterField);
        form.add(new JLabel("Year:"));
        form.add(yearField);
        form.add(new JLabel("Weighting mode:"));
        form.add(weightingField);
        form.add(new JLabel("Copy assignments from:"));
        form.add(templateField);

        int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add class",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String weightingMode = weightingField.getSelectedIndex() == 0
                ? "ASSIGNMENT"
                : "TYPE";

        Course template = selectedTemplate(templateField);
        int createdCourseId = -1;
        try {
            createdCourseId = courseManager.createCourse(
                    professor,
                    nameField.getText(),
                    (String) semesterField.getSelectedItem(),
                    (Integer) yearField.getValue(),
                    0,
                    weightingMode
            );
            if (template != null) {
                assignmentManager.copyAssignmentsFrom(
                        courseManager.openCourse(template.getId()),
                        createdCourseId
                );
            }
            refreshCourses();
            statusLabel.setText(template == null
                    ? "Created " + nameField.getText().trim() + "."
                    : "Created " + nameField.getText().trim()
                            + " using " + template.getName() + " as its template.");
        } catch (RuntimeException exception) {
            String errorMessage = exception.getMessage();
            if (createdCourseId > 0) {
                try {
                    courseManager.deleteCourse(createdCourseId);
                } catch (RuntimeException cleanupException) {
                    exception.addSuppressed(cleanupException);
                    errorMessage += "\nThe partially created class could not "
                            + "be removed: " + cleanupException.getMessage();
                }
                refreshCourses();
            }
            JOptionPane.showMessageDialog(
                    this,
                    errorMessage,
                    "Could not add class",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static Course selectedTemplate(
            JComboBox<CourseTemplateOption> templateField
    ) {
        CourseTemplateOption option =
                (CourseTemplateOption) templateField.getSelectedItem();
        return option == null ? null : option.course();
    }

    private void deleteSelectedCourse() {
        int selectedViewRow = courseTable.getSelectedRow();
        if (selectedViewRow < 0) {
            return;
        }

        int selectedModelRow =
                courseTable.convertRowIndexToModel(selectedViewRow);
        int courseId = ((Number) tableModel.getValueAt(
                selectedModelRow, 5
        )).intValue();
        String courseName = String.valueOf(
                tableModel.getValueAt(selectedModelRow, 0)
        );
        String semester = String.valueOf(
                tableModel.getValueAt(selectedModelRow, 1)
        );
        String year = String.valueOf(
                tableModel.getValueAt(selectedModelRow, 2)
        );

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete " + courseName + " (" + semester + " " + year + ")?\n\n"
                        + "This also removes its roster, assignments, scores, and grading scale.",
                "Delete class",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            courseManager.deleteCourse(courseId);
            refreshCourses();
            statusLabel.setForeground(new Color(55, 125, 80));
            statusLabel.setText("Deleted " + courseName + ".");
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    exception.getMessage(),
                    "Could not delete class",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void logOut() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Log out of the Grading System?",
                "Confirm log out",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        dispose();

        LoginFrame loginFrame = new LoginFrame(
                loginManager,
                signedInProfessor -> new DashboardFrame(
                        signedInProfessor,
                        courseManager,
                        loginManager,
                        rosterManager,
                        gradeManager,
                        assignmentManager,
                        gradebookManager
                ).setVisible(true)
        );
        loginFrame.setVisible(true);
    }

    private record CourseTemplateOption(Course course) {
        @Override
        public String toString() {
            return course == null
                    ? "Start from scratch"
                    : course.getName() + " — " + course.getSemesterInfo();
        }
    }
}
