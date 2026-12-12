package ui;

import model.Course;
import model.Student;
import services.AssignmentManager;
import services.GradeManager;
import services.GradebookManager;
import services.ImportResult;
import services.RosterManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class CourseDetailFrame extends JFrame {
    private final Course course;
    private final RosterManager rosterManager;
    private final GradeManager gradeManager;
    private final AssignmentManager assignmentManager;
    private final GradebookPanel gradebookPanel;
    private final Runnable onBack;

    private final DefaultTableModel rosterModel = new DefaultTableModel(
            new Object[]{"Student ID", "Name", "Email"},
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JLabel rosterStatusLabel = new JLabel(" ");

    public CourseDetailFrame(
            Course course,
            RosterManager rosterManager,
            GradeManager gradeManager,
            AssignmentManager assignmentManager,
            GradebookManager gradebookManager,
            Runnable onBack
    ) {
        super(course.getName() + " — Class details");

        this.course = Objects.requireNonNull(course);
        this.rosterManager = Objects.requireNonNull(rosterManager);
        this.gradeManager = Objects.requireNonNull(gradeManager);
        this.assignmentManager = Objects.requireNonNull(assignmentManager);
        this.gradebookPanel = new GradebookPanel(
                course,
                assignmentManager,
                gradebookManager
        );
        this.onBack = Objects.requireNonNull(onBack);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setContentPane(buildContent());
        pack();
        setLocationRelativeTo(null);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent event) {
                CourseDetailFrame.this.onBack.run();
            }
        });

        refreshRoster();
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(new Color(242, 245, 250));
        content.setBorder(new EmptyBorder(24, 28, 22, 28));
        content.setPreferredSize(new Dimension(1100, 760));

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);

        JButton backButton = new JButton("Back to classes");
        backButton.addActionListener(event -> dispose());

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel title = new JLabel(course.getName());
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));

        JLabel subtitle = new JLabel(
                course.getSemester() + " " + course.getYear()
        );
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        subtitle.setForeground(new Color(95, 105, 120));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton assignmentButton = new JButton("Assignment setup");
        assignmentButton.addActionListener(event ->
                new AssignmentSetupFrame(course, assignmentManager)
                        .setVisible(true)
        );

        JButton rosterButton = new JButton("Import roster CSV");
        rosterButton.addActionListener(event -> importRoster());

        JButton scoresButton = new JButton("Import scores CSV");
        scoresButton.addActionListener(event -> importScores());

        JButton formatButton = new JButton("CSV format");
        formatButton.addActionListener(event -> showCsvFormat());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(assignmentButton);
        actions.add(rosterButton);
        actions.add(scoresButton);
        actions.add(formatButton);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(backButton);
        left.add(Box.createHorizontalStrut(18));
        left.add(titlePanel);

        header.add(left, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);

        JTable rosterTable = new JTable(rosterModel);
        rosterTable.setRowHeight(30);
        rosterTable.setFillsViewportHeight(true);
        rosterTable.setAutoCreateRowSorter(true);

        JScrollPane rosterScrollPane = new JScrollPane(rosterTable);
        rosterScrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(220, 225, 234)
        ));

        rosterStatusLabel.setBorder(new EmptyBorder(2, 0, 0, 0));
        rosterStatusLabel.setForeground(new Color(95, 105, 120));

        JPanel rosterPanel = new JPanel(new BorderLayout(0, 8));
        rosterPanel.add(rosterScrollPane, BorderLayout.CENTER);
        rosterPanel.add(rosterStatusLabel, BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Roster", rosterPanel);
        tabs.addTab("Gradebook", gradebookPanel);

        content.add(header, BorderLayout.NORTH);
        content.add(tabs, BorderLayout.CENTER);

        return content;
    }

    private void refreshRoster() {
        try {
            List<Student> students = rosterManager.getRoster(course.getId());
            rosterModel.setRowCount(0);

            for (Student student : students) {
                rosterModel.addRow(new Object[]{
                        student.getStudentId(),
                        student.getName(),
                        student.getEmail()
                });
            }

            rosterStatusLabel.setForeground(new Color(95, 105, 120));
            rosterStatusLabel.setText(students.isEmpty()
                    ? "No students yet. Import a roster CSV to populate this class."
                    : students.size() + (students.size() == 1
                            ? " student enrolled."
                            : " students enrolled."));
        } catch (RuntimeException exception) {
            rosterStatusLabel.setForeground(new Color(180, 45, 45));
            rosterStatusLabel.setText(
                    "Could not load roster: " + exception.getMessage()
            );
        }
    }

    private void importRoster() {
        JFileChooser chooser = createCsvChooser();
        chooser.setDialogTitle("Choose roster CSV");

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try {
            ImportResult result = rosterManager.importRoster(
                    course.getId(),
                    file.getAbsolutePath()
            );
            refreshRoster();
            gradebookPanel.refresh();
            showImportResult("Roster import", result);
        } catch (IOException | RuntimeException exception) {
            showError("Could not import roster: " + exception.getMessage());
        }
    }

    private void importScores() {
        JFileChooser chooser = createCsvChooser();
        chooser.setDialogTitle("Choose scores CSV");

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        try {
            ImportResult result = gradeManager.importScores(
                    course.getId(),
                    file.getAbsolutePath()
            );
            gradebookPanel.refresh();
            showImportResult("Scores import", result);
        } catch (IOException | RuntimeException exception) {
            showError("Could not import scores: " + exception.getMessage());
        }
    }

    private JFileChooser createCsvChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files", "csv"));
        return chooser;
    }

    private void showImportResult(String title, ImportResult result) {
        StringBuilder message = new StringBuilder()
                .append("Saved: ").append(result.getSaved())
                .append("\nErrors: ").append(result.getErrors().size())
                .append("\nWarnings: ").append(result.getWarnings().size());

        appendDetails(message, "Errors", result.getErrors());
        appendDetails(message, "Warnings", result.getWarnings());

        JTextArea details = new JTextArea(message.toString(), 16, 58);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setCaretPosition(0);

        int messageType = result.hasErrors()
                ? JOptionPane.WARNING_MESSAGE
                : JOptionPane.INFORMATION_MESSAGE;

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(details),
                title,
                messageType
        );
    }

    private void appendDetails(
            StringBuilder message,
            String heading,
            List<String> details
    ) {
        if (details.isEmpty()) {
            return;
        }

        message.append("\n\n").append(heading).append(":");
        for (String detail : details) {
            message.append("\n• ").append(detail);
        }
    }

    private void showCsvFormat() {
        String formats = """
                Roster CSV
                Required header: student_id
                Optional headers: student_name, email

                Example:
                student_name,student_id,email
                John Smith,10001,john@example.com

                Scores CSV
                Required headers: student_id, assignment_name, score
                Optional header: assignment_type

                Example:
                student_id,assignment_name,assignment_type,score
                10001,Homework 1,Homework,95
                """;

        JOptionPane.showMessageDialog(
                this,
                formats,
                "CSV file formats",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Import error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
