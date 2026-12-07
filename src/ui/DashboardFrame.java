package ui;

import model.Professor;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class DashboardFrame extends JFrame {
    private final Professor professor;

    public DashboardFrame(Professor professor) {
        super("Grading System — Dashboard");
        this.professor = Objects.requireNonNull(professor);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(new Color(242, 245, 250));
        content.setPreferredSize(new Dimension(850, 550));

        JLabel greeting = new JLabel("Hello, Professor!");
        greeting.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        content.add(greeting);

        setContentPane(content);
        pack();
        setLocationRelativeTo(null);
    }
}