package ui;

import csv.CSVWriter;
import model.CompositeAssignment.Assignment;
import model.CompositeAssignment.ContinualAssignment;
import model.CompositeAssignment.DiscreteAssignment;
import model.Course;
import model.StudentGrade;
import services.CourseManager;
import services.GradebookManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * GradebookPanel displays the students' assignment scores, overall
 * percentages, and letter grades for a course. It loads the latest
 * course data through CourseManager and obtains calculated gradebook
 * entries through GradebookManager. It also displays class statistics
 * (average, median, and grade distribution), distinguishes inactive
 * students by graying out their rows, allows the professor to refresh
 * the gradebook, and exports the gradebook to a CSV file.
 */

public class GradebookPanel extends JPanel {
    private final Course course;
    private final CourseManager courseManager;
    private final GradebookManager gradebookManager;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Active", "Student ID", "Student", "Total", "Letter"},
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);
    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel averageValue = metricValueLabel();
    private final JLabel medianValue = metricValueLabel();
    private final JLabel gradedStudentsValue = metricValueLabel();
    private final GradeDistributionChart distributionChart =
            new GradeDistributionChart();

    public GradebookPanel(
            Course course,
            CourseManager courseManager,
            GradebookManager gradebookManager
    ) {
        this.course = Objects.requireNonNull(course);
        this.courseManager = Objects.requireNonNull(courseManager);
        this.gradebookManager = Objects.requireNonNull(gradebookManager);

        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JButton refreshButton = new JButton("Refresh gradebook");
        refreshButton.addActionListener(event -> refresh());
        JButton exportButton = new JButton("Export CSV");
        exportButton.addActionListener(event -> exportGradebook());

        JPanel heading = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Student scores and grades");
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        heading.add(title, BorderLayout.WEST);
        JPanel headingActions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        headingActions.setOpaque(false);
        headingActions.add(exportButton);
        headingActions.add(refreshButton);
        heading.add(headingActions, BorderLayout.EAST);

        JPanel metrics = new JPanel(new GridLayout(1, 3, 10, 0));
        metrics.setOpaque(false);
        metrics.add(createMetricCard("Class average", averageValue));
        metrics.add(createMetricCard("Class median", medianValue));
        metrics.add(createMetricCard("Students with grades", gradedStudentsValue));

        JPanel chartSection = new JPanel(new BorderLayout(0, 4));
        chartSection.setOpaque(false);
        JLabel chartTitle = new JLabel("Grade distribution");
        chartTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        chartSection.add(chartTitle, BorderLayout.NORTH);
        chartSection.add(distributionChart, BorderLayout.CENTER);

        JPanel summary = new JPanel();
        summary.setOpaque(false);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.add(metrics);
        summary.add(Box.createVerticalStrut(10));
        summary.add(chartSection);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(summary, BorderLayout.CENTER);

        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        configureTableRenderer();
        table.removeColumn(table.getColumnModel().getColumn(0));

        statusLabel.setBorder(new EmptyBorder(2, 2, 0, 2));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        refresh();
    }

    private void configureTableRenderer() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                int modelRow = table.convertRowIndexToModel(row);
                boolean active = (boolean) tableModel.getValueAt(modelRow, 0);

                if (!isSelected) {
                    component.setForeground(active ? table.getForeground() : Color.GRAY);
                    component.setBackground(active ? table.getBackground() : new Color(235, 235, 235));
                }

                return component;
            }
        };

        table.setDefaultRenderer(Object.class, renderer);
    }

    public void refresh() {
        try {
            Course openedCourse = courseManager.openCourse(course.getId());

            List<AssignmentColumn> scoredAssignments = new ArrayList<>();
            for (Assignment assignment : openedCourse.getAssignments()) {
                collectDiscreteAssignments(
                        assignment,
                        "",
                        false,
                        scoredAssignments
                );
            }

            List<StudentGrade> gradebook =
                    gradebookManager.getGradebook(openedCourse);
            updateSummary(gradebook);

            Object[] columns = new Object[scoredAssignments.size() + 5];

            columns[0] = "Active";
            columns[1] = "Student ID";
            columns[2] = "Student";

            for (int i = 0; i < scoredAssignments.size(); i++) {
                AssignmentColumn column = scoredAssignments.get(i);
                DiscreteAssignment assignment = column.assignment();
                columns[i + 3] = column.displayName() + " (" + formatPoints(assignment.getMaxPoints()) + ")";
            }

            columns[scoredAssignments.size() + 3] = "Total";
            columns[scoredAssignments.size() + 4] = "Letter";

            tableModel.setColumnIdentifiers(columns);

            // Hide the Active column from the displayed table
            if (table.getColumnModel().getColumnCount() > 0) {
                table.removeColumn(table.getColumnModel().getColumn(0));
            }

            tableModel.setRowCount(0);

            for (StudentGrade studentGrade : gradebook) {
                Object[] row = new Object[columns.length];

                row[0] = studentGrade.active();
                row[1] = studentGrade.student().getStudentId();
                row[2] = studentGrade.student().getName();

                for (int i = 0; i < scoredAssignments.size(); i++) {
                    AssignmentColumn assignmentColumn =
                            scoredAssignments.get(i);
                    DiscreteAssignment assignment = assignmentColumn.assignment();
                    Double points = studentGrade.pointsByAssignment()
                            .get(assignment.getId());

                    if (assignmentColumn.dropped()) {
                        row[i + 3] = "Dropped";
                    } else if (points == null) {
                        row[i + 3] = "0 / "
                                + formatPoints(assignment.getMaxPoints());
                    } else {
                        row[i + 3] = formatPoints(points) + " / "
                                + formatPoints(assignment.getMaxPoints());
                    }
                }

                row[scoredAssignments.size() + 3] =
                        studentGrade.percent() == null
                                ? "—"
                                : formatPercent(studentGrade.percent());
                row[scoredAssignments.size() + 4] =
                        studentGrade.letterGrade() == null
                                ? "—"
                                : studentGrade.letterGrade();

                tableModel.addRow(row);
            }

            statusLabel.setForeground(new Color(95, 105, 120));
            if (gradebook.isEmpty()) {
                statusLabel.setText("No enrolled students to show.");
            } else if (scoredAssignments.isEmpty()) {
                statusLabel.setText(
                        "No assignments yet. Add assignments in Assignment setup."
                );
            } else {
                int gradedCount = countGradedStudents(gradebook);
                statusLabel.setText(
                        "Showing " + gradebook.size()
                                + (gradebook.size() == 1
                                        ? " student; "
                                        : " students; ")
                                + gradedCount + " with grades."
                );
            }

            for (int column = 0; column < table.getColumnCount(); column++) {
                table.getColumnModel().getColumn(column).setPreferredWidth(
                        column < 2 ? 140 : 115
                );
            }
        } catch (RuntimeException exception) {
            tableModel.setRowCount(0);
            updateSummary(List.of());
            statusLabel.setForeground(new Color(180, 45, 45));
            statusLabel.setText(
                    "Could not load gradebook: " + exception.getMessage()
            );
        }
    }

    private void exportGradebook() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export gradebook CSV");
        chooser.setFileFilter(
                new FileNameExtensionFilter("CSV files (*.csv)", "csv")
        );

        String safeCourseName = course.getName()
                .replaceAll("[^A-Za-z0-9._-]+", "_");
        if (safeCourseName.isBlank()) {
            safeCourseName = "class";
        }
        chooser.setSelectedFile(
                new File(safeCourseName + "_gradebook.csv")
        );

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = chooser.getSelectedFile().getAbsoluteFile();
        String lowerCaseName = selectedFile.getName()
                .toLowerCase(Locale.ROOT);
        if (!lowerCaseName.endsWith(".csv")) {
            selectedFile = new File(
                    selectedFile.getParentFile(),
                    selectedFile.getName() + ".csv"
            );
        }

        if (selectedFile.exists()) {
            int overwrite = JOptionPane.showConfirmDialog(
                    this,
                    "Replace " + selectedFile.getName() + "?",
                    "Confirm export",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (overwrite != JOptionPane.YES_OPTION) {
                return;
            }
        }

        // Exclude the hidden Active column (model column 0)
        String[] header = new String[tableModel.getColumnCount() - 1];

        for (int column = 1; column < tableModel.getColumnCount(); column++) {
            header[column - 1] = tableModel.getColumnName(column);
        }

        List<String[]> rows = new ArrayList<>();
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            // Skip inactive students.
            boolean active = Boolean.TRUE.equals(tableModel.getValueAt(row, 0));

            if (!active) { continue; }

            // Exclude the hidden Active column from the CSV.
            String[] values = new String[tableModel.getColumnCount() - 1];

            for (int column = 1; column < tableModel.getColumnCount(); column++) {
                Object value = tableModel.getValueAt(row, column);
                values[column - 1] = value == null ? "" : value.toString();
            }

            rows.add(values);
        }

        try {
            new CSVWriter().writeCSV(
                    selectedFile.getAbsolutePath(),
                    rows,
                    header
            );
            JOptionPane.showMessageDialog(
                    this,
                    "Gradebook exported to:\n" + selectedFile.getAbsolutePath(),
                    "Export complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException | RuntimeException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not export gradebook: " + exception.getMessage(),
                    "Export failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updateSummary(List<StudentGrade> gradebook) {
        List<Double> percentages = new ArrayList<>();
        Map<String, GradeBucketAccumulator> bucketAccumulators =
                new HashMap<>();

        // Only active students contribute to class statistics.
        List<StudentGrade> activeStudents = gradebook.stream()
                .filter(StudentGrade::active)
                .toList();

        for (StudentGrade studentGrade : activeStudents) {
            Double percent = studentGrade.percent();
            String letter = studentGrade.letterGrade();

            if (percent == null || letter == null) {
                continue;
            }

            percentages.add(percent);
            bucketAccumulators
                    .computeIfAbsent(letter, GradeBucketAccumulator::new)
                    .add(percent);
        }

        percentages.sort(Double::compareTo);
        int gradedCount = percentages.size();

        if (gradedCount == 0) {
            averageValue.setText("—");
            medianValue.setText("—");
            gradedStudentsValue.setText("0 / " + activeStudents.size());
        } else {
            double average = percentages.stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElseThrow();

            double median = median(percentages);

            averageValue.setText(formatPercent(average));
            medianValue.setText(formatPercent(median));
            gradedStudentsValue.setText(
                    gradedCount + " / " + activeStudents.size()
            );
        }

        List<GradeBucket> buckets = bucketAccumulators.values().stream()
                .map(GradeBucketAccumulator::toBucket)
                .sorted(Comparator.comparingDouble(GradeBucket::averagePercent)
                        .reversed()
                        .thenComparing(GradeBucket::letter))
                .toList();

        distributionChart.setBuckets(buckets);
    }

    private static int countGradedStudents(List<StudentGrade> gradebook) {
        int count = 0;

        for (StudentGrade studentGrade : gradebook) {
            if (studentGrade.active() && studentGrade.percent() != null) {
                count++;
            }
        }

        return count;
    }

    private static double median(List<Double> sortedValues) {
        int middle = sortedValues.size() / 2;
        if (sortedValues.size() % 2 == 1) {
            return sortedValues.get(middle);
        }
        return (sortedValues.get(middle - 1) + sortedValues.get(middle)) / 2.0;
    }

    private void collectDiscreteAssignments(
            Assignment assignment,
            String groupPath,
            boolean parentDropped,
            List<AssignmentColumn> output
    ) {
        if (assignment instanceof ContinualAssignment group) {
            String nestedPath = groupPath.isEmpty()
                    ? group.getName() + " / "
                    : groupPath + group.getName() + " / ";
            boolean dropped = parentDropped || group.isDropped();

            for (Assignment child : group.getChildren()) {
                collectDiscreteAssignments(child, nestedPath, dropped, output);
            }
        } else if (assignment instanceof DiscreteAssignment discrete) {
            output.add(new AssignmentColumn(
                    discrete,
                    groupPath + discrete.getName(),
                    parentDropped || discrete.isDropped()
            ));
        }
    }

    private static JPanel createMetricCard(String title, JLabel value) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 234)),
                new EmptyBorder(9, 12, 9, 12)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        titleLabel.setForeground(new Color(95, 105, 120));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        value.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(value);
        return card;
    }

    private static JLabel metricValueLabel() {
        JLabel label = new JLabel("—");
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 21));
        label.setForeground(new Color(35, 55, 85));
        return label;
    }

    private static String formatPercent(double value) {
        return String.format(Locale.ROOT, "%.1f%%", value);
    }

    private static String formatPoints(double value) {
        return value == Math.rint(value)
                ? String.valueOf((long) value)
                : String.valueOf(value);
    }

    private record AssignmentColumn(
            DiscreteAssignment assignment,
            String displayName,
            boolean dropped
    ) {
    }

    private record GradeBucket(String letter, int count, double averagePercent) {
    }

    private static final class GradeBucketAccumulator {
        private final String letter;
        private int count;
        private double totalPercent;

        private GradeBucketAccumulator(String letter) {
            this.letter = letter;
        }

        private void add(double percent) {
            count++;
            totalPercent += percent;
        }

        private GradeBucket toBucket() {
            return new GradeBucket(letter, count, totalPercent / count);
        }
    }

    private static final class GradeDistributionChart extends JPanel {
        private List<GradeBucket> buckets = List.of();

        private GradeDistributionChart() {
            setOpaque(true);
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 225, 234)),
                    new EmptyBorder(5, 5, 5, 5)
            ));
            setPreferredSize(new Dimension(850, 165));
            setMinimumSize(new Dimension(450, 150));
        }

        private void setBuckets(List<GradeBucket> buckets) {
            this.buckets = List.copyOf(buckets);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                int left = 38;
                int right = 16;
                int top = 12;
                int bottom = 30;
                int chartWidth = getWidth() - left - right;
                int chartHeight = getHeight() - top - bottom;
                int baseline = top + chartHeight;

                if (buckets.isEmpty() || chartWidth <= 0 || chartHeight <= 0) {
                    g2.setColor(new Color(105, 115, 130));
                    String message = "No graded students yet.";
                    FontMetrics metrics = g2.getFontMetrics();
                    g2.drawString(
                            message,
                            Math.max(12, (getWidth() - metrics.stringWidth(message)) / 2),
                            Math.max(20, getHeight() / 2)
                    );
                    return;
                }

                int maximum = buckets.stream()
                        .mapToInt(GradeBucket::count)
                        .max()
                        .orElse(1);
                g2.setFont(getFont().deriveFont(10f));
                FontMetrics fontMetrics = g2.getFontMetrics();

                for (int step = 0; step <= 2; step++) {
                    int value = (int) Math.round(maximum * step / 2.0);
                    int y = baseline - (int) Math.round(
                            chartHeight * value / (double) maximum
                    );
                    g2.setColor(new Color(232, 236, 242));
                    g2.drawLine(left, y, getWidth() - right, y);
                    g2.setColor(new Color(105, 115, 130));
                    g2.drawString(String.valueOf(value), 8, y + 4);
                }

                double slotWidth = chartWidth / (double) buckets.size();
                int barWidth = Math.max(8, (int) Math.min(42, slotWidth * 0.58));
                for (int index = 0; index < buckets.size(); index++) {
                    GradeBucket bucket = buckets.get(index);
                    int barHeight = (int) Math.round(
                            chartHeight * bucket.count() / (double) maximum
                    );
                    int centerX = left + (int) Math.round(
                            slotWidth * (index + 0.5)
                    );
                    int barX = centerX - barWidth / 2;
                    int barY = baseline - barHeight;

                    g2.setColor(new Color(66, 125, 210));
                    g2.fillRoundRect(barX, barY, barWidth, barHeight, 8, 8);

                    g2.setColor(new Color(45, 55, 70));
                    String count = String.valueOf(bucket.count());
                    g2.drawString(
                            count,
                            centerX - fontMetrics.stringWidth(count) / 2,
                            Math.max(top + 10, barY - 4)
                    );

                    g2.setColor(new Color(70, 80, 95));
                    String label = bucket.letter();
                    int labelX = centerX - fontMetrics.stringWidth(label) / 2;
                    g2.drawString(label, labelX, baseline + 19);
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
