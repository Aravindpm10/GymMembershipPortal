package com.fithub;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginFrame extends JFrame {
    private static final Color NAVY = new Color(17, 35, 56);
    private static final Color TEAL = new Color(0, 157, 150);
    private static final Color LIGHT = new Color(246, 249, 250);

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public LoginFrame() {
        setTitle("FitHub | Member Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 540);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(LIGHT);

        JPanel brandPanel = new JPanel(new GridBagLayout());
        brandPanel.setBackground(NAVY);
        brandPanel.setPreferredSize(new Dimension(340, 0));

        JLabel brand = new JLabel("FitHub", SwingConstants.CENTER);
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 42));

        JLabel tagline = new JLabel("Your stronger self starts here", SwingConstants.CENTER);
        tagline.setForeground(new Color(190, 216, 216));
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 16));

        GridBagConstraints brandConstraints = new GridBagConstraints();
        brandConstraints.gridx = 0;
        brandConstraints.gridy = 0;
        brandConstraints.insets = new Insets(0, 20, 12, 20);
        brandPanel.add(brand, brandConstraints);
        brandConstraints.gridy = 1;
        brandConstraints.insets = new Insets(0, 20, 0, 20);
        brandPanel.add(tagline, brandConstraints);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(LIGHT);
        formPanel.setBorder(BorderFactory.createEmptyBorder(45, 70, 45, 70));

        GridBagConstraints formConstraints = new GridBagConstraints();
        formConstraints.gridx = 0;
        formConstraints.gridwidth = 2;
        formConstraints.fill = GridBagConstraints.HORIZONTAL;
        formConstraints.weightx = 1;

        JLabel heading = new JLabel("Welcome back");
        heading.setForeground(NAVY);
        heading.setFont(new Font("SansSerif", Font.BOLD, 30));
        formConstraints.gridy = 0;
        formConstraints.insets = new Insets(0, 0, 8, 0);
        formPanel.add(heading, formConstraints);

        JLabel instruction = new JLabel("Sign in to continue your fitness journey");
        instruction.setForeground(new Color(92, 105, 113));
        instruction.setFont(new Font("SansSerif", Font.PLAIN, 14));
        formConstraints.gridy = 1;
        formConstraints.insets = new Insets(0, 0, 32, 0);
        formPanel.add(instruction, formConstraints);

        addField(formPanel, formConstraints, 2, "Username", usernameField);
        addField(formPanel, formConstraints, 4, "Password", passwordField);

        JButton loginButton = createButton("Login", TEAL, Color.WHITE);
        JButton resetButton = createButton("Reset", Color.WHITE, NAVY);
        resetButton.setBorder(BorderFactory.createLineBorder(new Color(190, 201, 205)));

        formConstraints.gridy = 6;
        formConstraints.gridwidth = 1;
        formConstraints.weightx = 0.7;
        formConstraints.insets = new Insets(24, 0, 0, 8);
        formPanel.add(loginButton, formConstraints);

        formConstraints.gridx = 1;
        formConstraints.weightx = 0.3;
        formConstraints.insets = new Insets(24, 8, 0, 0);
        formPanel.add(resetButton, formConstraints);

        JButton registerButton = new JButton("New to FitHub?  Register");
        registerButton.setForeground(TEAL);
        registerButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        registerButton.setContentAreaFilled(false);
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);
        formConstraints.gridx = 0;
        formConstraints.gridy = 7;
        formConstraints.gridwidth = 2;
        formConstraints.weightx = 1;
        formConstraints.insets = new Insets(22, 0, 0, 0);
        formPanel.add(registerButton, formConstraints);

        loginButton.addActionListener(event -> login());
        resetButton.addActionListener(event -> resetFields());
        registerButton.addActionListener(event -> openRegistration());
        passwordField.addActionListener(event -> login());

        root.add(brandPanel, BorderLayout.WEST);
        root.add(formPanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void addField(JPanel panel, GridBagConstraints constraints, int row,
                          String labelText, JTextField field) {
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.gridwidth = 2;
        constraints.insets = new Insets(0, 0, 7, 0);
        JLabel label = new JLabel(labelText);
        label.setForeground(NAVY);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        panel.add(label, constraints);

        constraints.gridy = row + 1;
        constraints.insets = new Insets(0, 0, 15, 0);
        field.setPreferredSize(new Dimension(0, 42));
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 215, 218)),
                BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        panel.add(field, constraints);
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(0, 44));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        return button;
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Please enter both username and password.");
            return;
        }

        String dbPassword = System.getenv().getOrDefault("GYMPORTAL_DB_PASSWORD", "");

        try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gymportal", "root", dbPassword)) {
            if (isAdmin(connection, username, password)) {
                new AdminHomeFrame(username).setVisible(true);
                dispose();
                return;
            }

            if (isMember(connection, username, password)) {
                new HomeFrame(username).setVisible(true);
                dispose();
            } else {
                showMessage("Invalid username or password.");
            }
        } catch (SQLException exception) {
            showMessage("Could not connect to the gymportal database. Set GYMPORTAL_DB_PASSWORD and try again.");
        }
    }

    private boolean isAdmin(Connection connection, String username, String password) throws SQLException {
        String query = "SELECT AdminID FROM Admin WHERE Username = ? AND Password = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private boolean isMember(Connection connection, String username, String password) throws SQLException {
        String query = "SELECT MemberID FROM Members WHERE Username = ? AND Password = ? AND Status = 'Active'";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private void resetFields() {
        usernameField.setText("");
        passwordField.setText("");
        usernameField.requestFocusInWindow();
    }

    private void openRegistration() {
        new RegistrationFrame().setVisible(true);
        dispose();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "FitHub", JOptionPane.INFORMATION_MESSAGE);
    }
}