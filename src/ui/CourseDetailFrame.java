package ui;

import model.Course;
import model.Enrollment;
import model.Student;
import services.AssignmentManager;
import services.CourseManager;
import services.GradeManager;
import services.GradebookManager;
import services.ImportResult;
import services.RosterManager;
import services.RosterPreview;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

/**
 * CourseDetailFrame provides the main interface for managing an individual
 * course. It displays the active student roster and provides access to the
 * gradebook and assignment setup. It allows the professor to edit student
 * notes, import roster and score CSV files, preview and confirm roster
 * reconciliation changes, and view import results. It uses the manager
 * classes to retrieve and update course, roster, assignment, and grade data.
 */

public class CourseDetailFrame extends JFrame {
    private final Course course;
    private final CourseManager courseManager;
    private final RosterManager rosterManager;
    private final GradeManager gradeManager;
    private final AssignmentManager assignmentManager;
    private final GradebookPanel gradebookPanel;
    private final Runnable onBack;

    private final DefaultTableModel rosterModel = new DefaultTableModel(
            new Object[]{"Student ID", "Name", "Email", "Professor notes"},
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable rosterTable = new JTable(rosterModel);
    private final JButton editNoteButton =
            new JButton("Edit note for selected student");

    private final JLabel rosterStatusLabel = new JLabel(" ");

    public CourseDetailFrame(
            Course course,
            CourseManager courseManager,
            RosterManager rosterManager,
            GradeManager gradeManager,
            AssignmentManager assignmentManager,
            GradebookManager gradebookManager,
            Runnable onBack
    ) {
        super(course.getName() + " — Class details");

        this.course = Objects.requireNonNull(course);
        this.courseManager = Objects.requireNonNull(courseManager);
        this.rosterManager = Objects.requireNonNull(rosterManager);
        this.gradeManager = Objects.requireNonNull(gradeManager);
        this.assignmentManager = Objects.requireNonNull(assignmentManager);
        this.gradebookPanel = new GradebookPanel(
                course,
                courseManager,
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

        JLabel subtitle = new JLabel(course.getSemesterInfo().toString());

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

        rosterTable.setRowHeight(30);
        rosterTable.setFillsViewportHeight(true);
        rosterTable.setAutoCreateRowSorter(true);
        rosterTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rosterTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                editNoteButton.setEnabled(rosterTable.getSelectedRow() >= 0);
            }
        });
        rosterTable.getColumnModel().getColumn(0).setPreferredWidth(115);
        rosterTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        rosterTable.getColumnModel().getColumn(2).setPreferredWidth(220);
        rosterTable.getColumnModel().getColumn(3).setPreferredWidth(380);
        rosterTable.getColumnModel().getColumn(3).setCellRenderer(
                new DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column
                    ) {
                        Component component = super.getTableCellRendererComponent(
                                table,
                                value,
                                isSelected,
                                hasFocus,
                                row,
                                column
                        );
                        String note = value == null ? "" : value.toString();
                        setText(note.replace('\n', ' ').replace('\r', ' '));
                        setToolTipText(note.isBlank() ? null : "<html>"
                                + note.replace("&", "&amp;")
                                        .replace("<", "&lt;")
                                        .replace(">", "&gt;")
                                        .replace("\n", "<br>")
                                        .replace("\r", "")
                                + "</html>");
                        return component;
                    }
                }
        );

        editNoteButton.setEnabled(false);
        editNoteButton.addActionListener(event -> editSelectedStudentNote());

        JScrollPane rosterScrollPane = new JScrollPane(rosterTable);
        rosterScrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(220, 225, 234)
        ));

        rosterStatusLabel.setBorder(new EmptyBorder(2, 0, 0, 0));
        rosterStatusLabel.setForeground(new Color(95, 105, 120));

        JPanel rosterPanel = new JPanel(new BorderLayout(0, 8));
        JPanel rosterActions = new JPanel(new BorderLayout());
        rosterActions.setOpaque(false);
        rosterActions.add(
                new JLabel("Notes are visible only in this class roster."),
                BorderLayout.WEST
        );
        rosterActions.add(editNoteButton, BorderLayout.EAST);
        rosterPanel.add(rosterActions, BorderLayout.NORTH);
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
            List<Enrollment> enrollments =
                courseManager.openCourse(course.getId()).getEnrollments();
            rosterModel.setRowCount(0);

            for (Enrollment enrollment : enrollments) {
                Student student = enrollment.getStudent();
                rosterModel.addRow(new Object[]{
                        student.getStudentId(),
                        student.getName(),
                        student.getEmail(),
                        enrollment.getNotes()
                });
            }

            rosterStatusLabel.setForeground(new Color(95, 105, 120));
            rosterStatusLabel.setText(enrollments.isEmpty()
                    ? "No students yet. Import a roster CSV to populate this class."
                    : enrollments.size() + (enrollments.size() == 1
                            ? " student enrolled."
                            : " students enrolled."));
        } catch (RuntimeException exception) {
            rosterStatusLabel.setForeground(new Color(180, 45, 45));
            rosterStatusLabel.setText(
                    "Could not load roster: " + exception.getMessage()
            );
        }
    }

    private void editSelectedStudentNote() {
        int selectedViewRow = rosterTable.getSelectedRow();
        if (selectedViewRow < 0) {
            return;
        }

        int selectedModelRow =
                rosterTable.convertRowIndexToModel(selectedViewRow);
        String studentId = String.valueOf(
                rosterModel.getValueAt(selectedModelRow, 0)
        );
        String studentName = String.valueOf(
                rosterModel.getValueAt(selectedModelRow, 1)
        );
        String existingNote = String.valueOf(
                rosterModel.getValueAt(selectedModelRow, 3)
        );

        JTextArea noteArea = new JTextArea(existingNote, 7, 42);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        JScrollPane noteScrollPane = new JScrollPane(noteArea);

        int choice = JOptionPane.showConfirmDialog(
                this,
                noteScrollPane,
                "Professor note — " + studentName + " (" + studentId + ")",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            rosterManager.saveStudentNote(
                    course.getId(),
                    studentId,
                    noteArea.getText()
            );
            refreshRoster();
            rosterStatusLabel.setForeground(new Color(55, 125, 80));
            rosterStatusLabel.setText("Saved note for " + studentName + ".");
        } catch (RuntimeException exception) {
            showError("Could not save the student note: " + exception.getMessage());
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
            // Step 1: Preview changes without modifying the database.
            RosterPreview preview = rosterManager.previewRoster(
                    course.getId(),
                    file.getAbsolutePath()
            );

            // Step 2: Stop if the CSV contains errors.
            if (preview.hasErrors()) {
                StringBuilder message = new StringBuilder(
                        "The roster CSV contains errors. No changes were made.\n\n"
                );

                for (String error : preview.errors()) {
                    message.append("• ").append(error).append("\n");
                }

                JOptionPane.showMessageDialog(
                        this,
                        new JScrollPane(new JTextArea(message.toString(), 12, 50)),
                        "Roster preview failed",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Step 3: Show the proposed changes.
            StringBuilder message = new StringBuilder()
                    .append("Review the roster changes before applying them.\n\n")
                    .append("Added: ").append(preview.addedIds().size()).append("\n")
                    .append("Retained: ").append(preview.retainedIds().size()).append("\n")
                    .append("Reactivated: ").append(preview.reactivatedIds().size()).append("\n")
                    .append("Deactivated: ").append(preview.deactivatedIds().size()).append("\n\n");

            appendPreviewSection(message, "Added students", preview.addedIds());
            appendPreviewSection(message, "Retained students", preview.retainedIds());
            appendPreviewSection(message, "Reactivated students", preview.reactivatedIds());
            appendPreviewSection(message, "Deactivated students", preview.deactivatedIds());

            JTextArea details = new JTextArea(message.toString(), 20, 55);
            details.setEditable(false);
            details.setLineWrap(true);
            details.setWrapStyleWord(true);
            details.setCaretPosition(0);

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    new JScrollPane(details),
                    "Confirm roster reconciliation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            // Step 4: Apply changes only after confirmation.
            ImportResult result = rosterManager.applyRosterPreview(
                    course.getId(),
                    preview
            );

            refreshRoster();
            gradebookPanel.refresh();

            showImportResult("Roster reconciliation", result);

        } catch (IOException | SQLException | RuntimeException exception) {
            showError("Could not reconcile roster: " + exception.getMessage());
        }
    }

    private void appendPreviewSection(StringBuilder message, String heading, List<String> studentIds) {
        message.append(heading).append(":\n");

        if (studentIds.isEmpty()) {
            message.append("  None\n\n");
            return;
        }

        for (String studentId : studentIds) {
            message.append("  • ").append(studentId).append("\n");
        }

        message.append("\n");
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
                .append("\nSkipped: ").append(result.getSkipped())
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
