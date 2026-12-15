package ui;

import model.Professor;
import services.LoginManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Creates the professor sign-in window.
 * It collects the username and password, passes them to LoginManager
 * for authentication, and sends the authenticated Professor to the
 * next screen through the login success callback. It also displays
 * error messages when the login fails.
 */

public class LoginFrame extends JFrame {
    private final LoginManager loginManager;
    private final Consumer<Professor> onLoginSuccess;

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel statusLabel = new JLabel(" ");

    public LoginFrame(
            LoginManager loginManager,
            Consumer<Professor> onLoginSuccess
    ) {
        super("Grading System — Sign In");

        this.loginManager = Objects.requireNonNull(loginManager);
        this.onLoginSuccess = Objects.requireNonNull(onLoginSuccess);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setContentPane(buildContent());
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildContent() {
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(new Color(242, 245, 250));
        background.setBorder(new EmptyBorder(32, 32, 32, 32));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 234)),
                new EmptyBorder(30, 32, 28, 32)
        ));

        JLabel heading = new JLabel("Professor sign in");
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to manage your classes and grades.");
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        subtitle.setForeground(new Color(95, 105, 120));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(heading);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(26));
        card.add(createField("Username", usernameField));
        card.add(Box.createVerticalStrut(16));
        card.add(createField("Password", passwordField));
        card.add(Box.createVerticalStrut(12));

        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(10));

        JButton signInButton = new JButton("Sign in");
        signInButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        signInButton.setForeground(Color.WHITE);
        signInButton.setBackground(new Color(45, 100, 205));
        signInButton.setFocusPainted(false);
        signInButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        signInButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        signInButton.addActionListener(event -> handleLogin());

        card.add(signInButton);
        background.add(card);

        getRootPane().setDefaultButton(signInButton);
        return background;
    }

    private JPanel createField(String labelText, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));

        field.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(330, 38));

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();
        String password = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');

        if (username.isBlank() || password.isBlank()) {
            showError("Enter both your username and password.");
            passwordField.setText("");
            return;
        }

        Professor professor;
        try {
            professor = loginManager.login(username, password);
        } catch (IllegalArgumentException exception) {
            showError("Invalid username or password.");
            passwordField.setText("");
            return;
        } catch (RuntimeException exception) {
            showError("Login is unavailable right now. Please try again.");
            passwordField.setText("");
            return;
        }

        passwordField.setText("");

        if (professor == null) {
            showError("Invalid username or password.");
            return;
        }

        dispose();
        onLoginSuccess.accept(professor);
    }

    private void showError(String message) {
        statusLabel.setForeground(new Color(180, 45, 45));
        statusLabel.setText(message);
    }
}
