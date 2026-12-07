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
import java.util.Calendar;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

public class RegistrationFrame extends JFrame {
    private static final Color NAVY = new Color(17, 35, 56);
    private static final Color TEAL = new Color(0, 157, 150);
    private static final Color LIGHT = new Color(246, 249, 250);

    private final JTextField nameField = new JTextField();
    private final JComboBox<String> genderField = new JComboBox<>(
            new String[]{"Select gender", "Male", "Female", "Other"});
    private final JSpinner dobField = new JSpinner(new SpinnerDateModel(
            new Date(), null, new Date(), Calendar.DAY_OF_MONTH));
    private final JTextField phoneField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();

    public RegistrationFrame() {
        setTitle("FitHub | Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(760, 580));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        buildUi();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(LIGHT);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(24, 42, 24, 42));

        JLabel brand = new JLabel("FitHub");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 28));
        JLabel heading = new JLabel("Create your member account");
        heading.setForeground(new Color(190, 216, 216));
        heading.setFont(new Font("SansSerif", Font.PLAIN, 15));
        header.add(brand, BorderLayout.WEST);
        header.add(heading, BorderLayout.EAST);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(LIGHT);
        form.setBorder(BorderFactory.createEmptyBorder(28, 52, 28, 52));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.insets = new Insets(0, 10, 0, 10);

        addField(form, constraints, 0, 0, "Full name", nameField);
        addField(form, constraints, 0, 1, "Gender", genderField);
        addField(form, constraints, 2, 0, "Date of birth", dobField);
        addField(form, constraints, 2, 1, "Phone number", phoneField);
        addField(form, constraints, 4, 0, "Email address", emailField);
        addField(form, constraints, 4, 1, "Username", usernameField);
        addField(form, constraints, 6, 0, "Password", passwordField);

        JLabel note = new JLabel("Use a valid email, exactly 10 phone digits, and a password of at least 5 characters.");
        note.setForeground(new Color(92, 105, 113));
        note.setFont(new Font("SansSerif", Font.PLAIN, 12));
        constraints.gridx = 1;
        constraints.gridy = 6;
        constraints.gridwidth = 1;
        constraints.insets = new Insets(31, 10, 0, 10);
        form.add(note, constraints);

        JButton registerButton = createButton("Register", TEAL, Color.WHITE);
        JButton resetButton = createButton("Reset", Color.WHITE, NAVY);
        resetButton.setBorder(BorderFactory.createLineBorder(new Color(190, 201, 205)));
        constraints.gridx = 0;
        constraints.gridy = 8;
        constraints.gridwidth = 1;
        constraints.insets = new Insets(28, 10, 0, 10);
        form.add(registerButton, constraints);
        constraints.gridx = 1;
        form.add(resetButton, constraints);

        JButton backButton = new JButton("Back to Login");
        backButton.setForeground(TEAL);
        backButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        backButton.setContentAreaFilled(false);
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);
        constraints.gridx = 0;
        constraints.gridy = 9;
        constraints.gridwidth = 2;
        constraints.insets = new Insets(18, 10, 0, 10);
        form.add(backButton, constraints);

        registerButton.addActionListener(event -> registerMember());
        resetButton.addActionListener(event -> resetFields());
        backButton.addActionListener(event -> backToLogin());

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void addField(JPanel panel, GridBagConstraints constraints, int row, int column,
                          String labelText, java.awt.Component field) {
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.gridwidth = 1;
        constraints.insets = new Insets(0, 10, 7, 10);
        JLabel label = new JLabel(labelText);
        label.setForeground(NAVY);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        panel.add(label, constraints);

        constraints.gridy = row + 1;
        constraints.insets = new Insets(0, 10, 19, 10);
        field.setPreferredSize(new Dimension(0, 42));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        if (field instanceof javax.swing.JComponent component) {
            component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 215, 218)),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        }
        if (field instanceof JSpinner spinner) {
            spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        }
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

    private void registerMember() {
        String name = nameField.getText().trim();
        String gender = (String) genderField.getSelectedItem();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || "Select gender".equals(gender) || phone.isEmpty()
                || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showMessage("Please complete every field.");
            return;
        }
        if (!phone.matches("\\d{10}")) {
            showMessage("Phone number must contain exactly 10 digits.");
            return;
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showMessage("Please enter a valid email address.");
            return;
        }
        if (password.length() < 5) {
            showMessage("Password must contain at least 5 characters.");
            return;
        }

        String dbPassword = System.getenv().getOrDefault("GYMPORTAL_DB_PASSWORD", "");
        String checkQuery = "SELECT MemberID FROM Members WHERE Username = ?";
        String insertQuery = "INSERT INTO Members (Name, Gender, DOB, Phone, Email, Password, Status, Username) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'Active', ?)";

        try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gymportal", "root", dbPassword);
             PreparedStatement checkStatement = connection.prepareStatement(checkQuery)) {
            checkStatement.setString(1, username);
            try (ResultSet result = checkStatement.executeQuery()) {
                if (result.next()) {
                    showMessage("That username already exists. Please choose another.");
                    return;
                }
            }

            try (PreparedStatement insertStatement = connection.prepareStatement(insertQuery)) {
                insertStatement.setString(1, name);
                insertStatement.setString(2, gender);
                insertStatement.setDate(3, new java.sql.Date(((Date) dobField.getValue()).getTime()));
                insertStatement.setString(4, phone);
                insertStatement.setString(5, email);
                insertStatement.setString(6, password);
                insertStatement.setString(7, username);
                insertStatement.executeUpdate();
            }
            showMessage("Registration successful. Your FitHub account is now active.");
            resetFields();
        } catch (SQLException exception) {
            showMessage("Registration failed. Check the database connection and try again.");
        }
    }

    private void resetFields() {
        nameField.setText("");
        genderField.setSelectedIndex(0);
        dobField.setValue(new Date());
        phoneField.setText("");
        emailField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        nameField.requestFocusInWindow();
    }

    private void backToLogin() {
        new LoginFrame().setVisible(true);
        dispose();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "FitHub", JOptionPane.INFORMATION_MESSAGE);
    }
}