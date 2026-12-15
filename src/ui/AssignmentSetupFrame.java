package ui;

import model.CompositeAssignment.Assignment;
import model.CompositeAssignment.AssignmentType;
import model.CompositeAssignment.ContinualAssignment;
import model.CompositeAssignment.DiscreteAssignment;
import model.Course;
import services.AssignmentManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * AssignmentSetupFrame provides the interface for managing a course's
 * assignment types and assignments. It allows the professor to create
 * and delete assignment types, add individual assignments and continual
 * groups, organize nested child assignments, edit maximum points, and
 * drop or restore assignments. It displays assignment weights based on
 * the course's weighting mode and uses AssignmentManager to retrieve
 * and update assignment data.
 */

public class AssignmentSetupFrame extends JFrame {
    private final Course course;
    private final AssignmentManager assignmentManager;

    private final DefaultTableModel typeModel = new DefaultTableModel(
            new Object[]{"Type", "Weight"},
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final DefaultTableModel assignmentModel = new DefaultTableModel(
            new Object[]{
                    "Assignment", "Type", "Kind", "Max points",
                    "Weight", "Dropped", "ID"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable typeTable = new JTable(typeModel);
    private final JTable assignmentTable = new JTable(assignmentModel);
    private final JLabel typeStatusLabel = new JLabel(" ");
    private final JLabel assignmentStatusLabel = new JLabel(" ");

    private List<AssignmentType> types = List.of();
    private List<Assignment> assignments = List.of();

    public AssignmentSetupFrame(
            Course course,
            AssignmentManager assignmentManager
    ) {
        super(course.getName() + " — Assignment setup");

        this.course = Objects.requireNonNull(course);
        this.assignmentManager = Objects.requireNonNull(assignmentManager);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setContentPane(buildContent());
        setMinimumSize(new Dimension(900, 580));
        pack();
        setLocationRelativeTo(null);

        refreshData();
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(new EmptyBorder(18, 20, 18, 20));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Assignment types", buildTypesTab());
        tabs.addTab("Assignments", buildAssignmentsTab());

        content.add(tabs, BorderLayout.CENTER);
        return content;
    }

    private JPanel buildTypesTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));

        JButton addTypeButton = new JButton("Add type");
        addTypeButton.addActionListener(event -> addType());

        JButton deleteTypeButton = new JButton("Delete type");
        deleteTypeButton.addActionListener(event -> deleteType());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(addTypeButton);
        toolbar.add(deleteTypeButton);

        typeTable.setRowHeight(28);
        typeTable.setFillsViewportHeight(true);

        typeStatusLabel.setBorder(new EmptyBorder(4, 2, 0, 2));

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(typeTable), BorderLayout.CENTER);
        panel.add(typeStatusLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildAssignmentsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));

        JButton addAssignmentButton = new JButton("Add assignment");
        addAssignmentButton.addActionListener(event -> addAssignment(false));

        JButton addGroupButton = new JButton("Add continual group");
        addGroupButton.addActionListener(event -> addAssignment(true));

        JButton addChildButton = new JButton("Add child assignment");
        addChildButton.addActionListener(event -> addChildAssignment());

        JButton editPointsButton = new JButton("Edit max points");
        editPointsButton.addActionListener(event -> editMaxPoints());

        JButton dropButton = new JButton("Drop / restore");
        dropButton.addActionListener(event -> toggleDropped());

        JButton deleteButton = new JButton("Delete");
        deleteButton.addActionListener(event -> deleteAssignment());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        toolbar.add(addAssignmentButton);
        toolbar.add(addGroupButton);
        toolbar.add(addChildButton);
        toolbar.add(editPointsButton);
        toolbar.add(dropButton);
        toolbar.add(deleteButton);

        assignmentTable.setRowHeight(28);
        assignmentTable.setFillsViewportHeight(true);
        assignmentTable.setAutoCreateRowSorter(true);
        assignmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int idColumn = 6;
        assignmentTable.getColumnModel().getColumn(idColumn).setMinWidth(0);
        assignmentTable.getColumnModel().getColumn(idColumn).setMaxWidth(0);
        assignmentTable.getColumnModel().getColumn(idColumn).setPreferredWidth(0);

        assignmentStatusLabel.setBorder(new EmptyBorder(4, 2, 0, 2));

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(assignmentTable), BorderLayout.CENTER);
        panel.add(assignmentStatusLabel, BorderLayout.SOUTH);

        return panel;
    }

    private void refreshData() {
        try {
            types = assignmentManager.getAssignmentTypes(course.getId());
            assignments = assignmentManager.getAssignments(course.getId());

            typeModel.setRowCount(0);
            for (AssignmentType type : types) {
                typeModel.addRow(new Object[]{
                        type.getName(),
                        formatPercent(type.getWeight())
                });
            }

            assignmentModel.setRowCount(0);
            for (Assignment assignment : assignments) {
                addAssignmentRow(assignment, 0);
            }

            double typeWeightTotal = types.stream()
                    .mapToDouble(AssignmentType::getWeight)
                    .sum();

            double assignmentWeightTotal = assignments.stream()
                    .map(Assignment::getWeight)
                    .filter(Objects::nonNull)
                    .mapToDouble(Double::doubleValue)
                    .sum();

            if ("TYPE".equals(course.getWeightingMode())) {
                typeStatusLabel.setText(
                        "Type weights total: " + formatPercent(typeWeightTotal)
                                + " (target: 100%)."
                );
                assignmentStatusLabel.setText(
                        assignments.size()
                                + (assignments.size() == 1
                                        ? " top-level assignment."
                                        : " top-level assignments.")
                );
            } else {
                typeStatusLabel.setText(types.size()
                        + (types.size() == 1 ? " type." : " types."));
                assignmentStatusLabel.setText(
                        "Top-level assignment weights total: "
                                + formatPercent(assignmentWeightTotal)
                                + " (target: 100%)."
                );
            }
        } catch (RuntimeException exception) {
            typeStatusLabel.setText(
                    "Could not load assignment types: " + exception.getMessage()
            );
            assignmentStatusLabel.setText(
                    "Could not load assignments: " + exception.getMessage()
            );
        }
    }

    private void addAssignmentRow(Assignment assignment, int depth) {
        String displayName = depth == 0
                ? assignment.getName()
                : "    ↳ " + assignment.getName();

        String kind = assignment.isComposite()
                ? "Continual group"
                : "Assignment";

        String maxPoints = assignment instanceof DiscreteAssignment discrete
                ? formatNumber(discrete.getMaxPoints())
                : "—";

        String weight;
        if (depth > 0 || "TYPE".equals(course.getWeightingMode())) {
            weight = formatPercent(assignment.getWeightInType())
                    + " within type/group";
        } else {
            weight = assignment.getWeight() == null
                    ? "—"
                    : formatPercent(assignment.getWeight());
        }

        assignmentModel.addRow(new Object[]{
                displayName,
                assignment.getType().getName(),
                kind,
                maxPoints,
                weight,
                assignment.isDropped() ? "Yes" : "No",
                assignment.getId()
        });

        if (assignment instanceof ContinualAssignment group) {
            for (Assignment child : group.getChildren()) {
                addAssignmentRow(child, depth + 1);
            }
        }
    }

    private void addType() {
        JTextField nameField = new JTextField(18);
        JSpinner weightField = new JSpinner(
                new SpinnerNumberModel(100.0, 0.0, 100.0, 1.0)
        );

        String weightLabel = "TYPE".equals(course.getWeightingMode())
                ? "Type weight (%):"
                : "Type weight (%; unused for this mode):";

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Type name:"));
        form.add(nameField);
        form.add(new JLabel(weightLabel));
        form.add(weightField);

        int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add assignment type",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        double weight =
                ((Number) weightField.getValue()).doubleValue() / 100.0;

        try {
            assignmentManager.createAssignmentType(
                    course.getId(),
                    nameField.getText(),
                    weight
            );
            refreshData();
        } catch (RuntimeException exception) {
            showError("Could not add type: " + exception.getMessage());
        }
    }

    private void addAssignment(boolean continual) {
        if (types.isEmpty()) {
            showError("Add an assignment type before adding assignments.");
            return;
        }

        JComboBox<TypeChoice> typeField = new JComboBox<>();
        for (AssignmentType type : types) {
            typeField.addItem(new TypeChoice(type));
        }

        JTextField nameField = new JTextField(18);
        JSpinner weightField = new JSpinner(
                new SpinnerNumberModel(100.0, 0.0, 100.0, 1.0)
        );
        JSpinner maxPointsField = new JSpinner(
                new SpinnerNumberModel(100.0, 0.01, 1000000.0, 1.0)
        );

        boolean typeWeighting = "TYPE".equals(course.getWeightingMode());
        String weightLabel = typeWeighting
                ? "Weight within type (%):"
                : "Course weight (%):";

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Assignment type:"));
        form.add(typeField);

        if (!continual) {
            form.add(new JLabel("Maximum points:"));
            form.add(maxPointsField);
        }

        form.add(new JLabel(weightLabel));
        form.add(weightField);

        int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                continual ? "Add continual group" : "Add assignment",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        TypeChoice selectedType = (TypeChoice) typeField.getSelectedItem();
        if (selectedType == null) {
            showError("Select an assignment type.");
            return;
        }

        double enteredWeight =
                ((Number) weightField.getValue()).doubleValue() / 100.0;
        double weightInType = typeWeighting ? enteredWeight : 1.0;
        Double assignmentWeight = typeWeighting ? null : enteredWeight;

        try {
            if (continual) {
                assignmentManager.createContinualAssignment(
                        course.getId(),
                        selectedType.type.getId(),
                        nameField.getText(),
                        weightInType,
                        assignmentWeight
                );
            } else {
                assignmentManager.createAssignment(
                        course.getId(),
                        selectedType.type.getId(),
                        nameField.getText(),
                        ((Number) maxPointsField.getValue()).doubleValue(),
                        weightInType,
                        assignmentWeight
                );
            }

            refreshData();
        } catch (RuntimeException exception) {
            showError("Could not add assignment: " + exception.getMessage());
        }
    }

    private void addChildAssignment() {
        List<ContinualAssignment> groups = new ArrayList<>();
        for (Assignment assignment : assignments) {
            collectGroups(assignment, groups);
        }

        if (groups.isEmpty()) {
            showError("Add a continual group before adding a child assignment.");
            return;
        }

        JComboBox<GroupChoice> groupField = new JComboBox<>();
        for (ContinualAssignment group : groups) {
            groupField.addItem(new GroupChoice(group));
        }

        JTextField nameField = new JTextField(18);
        JSpinner maxPointsField = new JSpinner(
                new SpinnerNumberModel(100.0, 0.01, 1000000.0, 1.0)
        );
        JSpinner weightField = new JSpinner(
                new SpinnerNumberModel(100.0, 0.0, 100.0, 1.0)
        );

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Continual group:"));
        form.add(groupField);
        form.add(new JLabel("Assignment name:"));
        form.add(nameField);
        form.add(new JLabel("Maximum points:"));
        form.add(maxPointsField);
        form.add(new JLabel("Weight within group (%):"));
        form.add(weightField);

        int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add child assignment",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        GroupChoice selectedGroup = (GroupChoice) groupField.getSelectedItem();
        if (selectedGroup == null) {
            showError("Select a continual group.");
            return;
        }

        try {
            assignmentManager.addChildAssignment(
                    selectedGroup.group.getId(),
                    nameField.getText(),
                    ((Number) maxPointsField.getValue()).doubleValue(),
                    ((Number) weightField.getValue()).doubleValue() / 100.0
            );
            refreshData();
        } catch (RuntimeException exception) {
            showError("Could not add child assignment: "
                    + exception.getMessage());
        }
    }

    private void collectGroups(
            Assignment assignment,
            List<ContinualAssignment> groups
    ) {
        if (assignment instanceof ContinualAssignment group) {
            groups.add(group);
            for (Assignment child : group.getChildren()) {
                collectGroups(child, groups);
            }
        }
    }

    private Assignment getSelectedAssignment() {
        int viewRow = assignmentTable.getSelectedRow();
        if (viewRow < 0) {
            showError("Select an assignment first.");
            return null;
        }

        int modelRow = assignmentTable.convertRowIndexToModel(viewRow);
        int id = ((Number) assignmentModel.getValueAt(modelRow, 6)).intValue();

        try {
            return assignmentManager.getAssignmentById(id);
        } catch (RuntimeException exception) {
            showError("Could not load assignment: " + exception.getMessage());
            return null;
        }
    }

    private void editMaxPoints() {
        Assignment selected = getSelectedAssignment();
        if (selected == null) {
            return;
        }

        if (!(selected instanceof DiscreteAssignment discrete)) {
            showError("Continual groups do not have max points.");
            return;
        }

        JSpinner pointsField = new JSpinner(
                new SpinnerNumberModel(
                        discrete.getMaxPoints(),
                        0.01,
                        1000000.0,
                        1.0
                )
        );

        int choice = JOptionPane.showConfirmDialog(
                this,
                pointsField,
                "Edit maximum points",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            assignmentManager.updateMaxPoints(
                    selected.getId(),
                    ((Number) pointsField.getValue()).doubleValue()
            );
            refreshData();
        } catch (RuntimeException exception) {
            showError("Could not update max points: " + exception.getMessage());
        }
    }

    private void toggleDropped() {
        Assignment selected = getSelectedAssignment();
        if (selected == null) {
            return;
        }

        try {
            assignmentManager.setDropped(
                    selected.getId(),
                    !selected.isDropped()
            );
            refreshData();
        } catch (RuntimeException exception) {
            showError("Could not update assignment: " + exception.getMessage());
        }
    }

    private void deleteAssignment() {
        Assignment selected = getSelectedAssignment();
        if (selected == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete \"" + selected.getName() + "\"?",
                "Delete assignment",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            assignmentManager.deleteAssignment(selected.getId());
            refreshData();
        } catch (RuntimeException exception) {
            showError("Could not delete assignment: "
                    + exception.getMessage());
        }
    }

        private void deleteType() {
        int row = typeTable.getSelectedRow();
        if (row < 0) {
            showError("Select a type first.");
            return;
        }

        AssignmentType selected = types.get(row);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete type \"" + selected.getName() + "\"?",
                "Delete type",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            assignmentManager.deleteAssignmentType(selected.getId());
            refreshData();
        } catch (RuntimeException exception) {
            showError("Could not delete type: " + exception.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Assignment setup",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static String formatPercent(double value) {
        return String.format("%.1f%%", value * 100.0);
    }

    private static String formatNumber(double value) {
        return value == Math.rint(value)
                ? String.valueOf((long) value)
                : String.valueOf(value);
    }

    private static class TypeChoice {
        private final AssignmentType type;

        private TypeChoice(AssignmentType type) {
            this.type = type;
        }

        @Override
        public String toString() {
            return type.getName();
        }
    }

    private static class GroupChoice {
        private final ContinualAssignment group;

        private GroupChoice(ContinualAssignment group) {
            this.group = group;
        }

        @Override
        public String toString() {
            return group.getName();
        }
    }
}
