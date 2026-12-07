package com.fithub;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.Calendar;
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

public class MembersManagementFrame extends JFrame {
    private static final Color NAVY = new Color(17, 35, 56);
    private static final Color TEAL = new Color(0, 157, 150);
    private static final Color LIGHT = new Color(246, 249, 250);
    private static final String DATABASE_URL = "jdbc:mysql://localhost:3306/gymportal";

    private final JComboBox<String> memberIdField = new JComboBox<>();
    private final JTextField nameField = new JTextField();
    private final JComboBox<String> genderField = new JComboBox<>(
            new String[]{"Select gender", "Male", "Female", "Other"});
    private final JSpinner dobField = new JSpinner(new SpinnerDateModel(
            new java.util.Date(), null, new java.util.Date(), Calendar.DAY_OF_MONTH));
    private final JTextField phoneField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<String> statusField = new JComboBox<>(
            new String[]{"Active", "Inactive"});
    private final JTextField usernameField = new JTextField();

    public MembersManagementFrame() {
        setTitle("FitHub | Members Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setMinimumSize(new Dimension(760, 600));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        buildUi();
        loadMemberIds();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(28, 48, 40, 48));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Members Management");
        title.setForeground(NAVY);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        JButton backButton = createButton("Back to Admin Home", NAVY, Color.WHITE);
        backButton.addActionListener(event -> backToAdminHome());
        header.add(title, BorderLayout.WEST);
        header.add(backButton, BorderLayout.EAST);

        JPanel form = new JPanel(new GridLayout(5, 2, 24, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 215, 218)),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)));
        memberIdField.setEditable(true);
        memberIdField.addActionListener(event -> loadSelectedMember());
        dobField.setEditor(new JSpinner.DateEditor(dobField, "dd/MM/yyyy"));

        addField(form, "Member ID", memberIdField);
        addField(form, "Full name", nameField);
        addField(form, "Gender", genderField);
        addField(form, "Date of birth", dobField);
        addField(form, "Phone number", phoneField);
        addField(form, "Email address", emailField);
        addField(form, "Password", passwordField);
        addField(form, "Status", statusField);
        addField(form, "Username", usernameField);
        JLabel note = new JLabel("Select an existing ID to view or edit its details.");
        note.setForeground(new Color(92, 105, 113));
        note.setFont(new Font("SansSerif", Font.PLAIN, 12));
        form.add(note);

        JPanel actions = new JPanel(new GridLayout(1, 4, 12, 0));
        actions.setOpaque(false);
        JButton addButton = createButton("Add", TEAL, Color.WHITE);
        JButton updateButton = createButton("Update", NAVY, Color.WHITE);
        JButton deleteButton = createButton("Delete", new Color(180, 55, 55), Color.WHITE);
        JButton resetButton = createButton("Reset", Color.WHITE, NAVY);
        resetButton.setBorder(BorderFactory.createLineBorder(new Color(190, 201, 205)));
        addButton.addActionListener(event -> addMember());
        updateButton.addActionListener(event -> updateMember());
        deleteButton.addActionListener(event -> deleteMember());
        resetButton.addActionListener(event -> resetFields());
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(resetButton);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addField(JPanel panel, String labelText, java.awt.Component field) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setForeground(NAVY);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        if (field instanceof javax.swing.JComponent component) {
            component.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(205, 215, 218)),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        }
        field.setPreferredSize(new Dimension(0, 40));
        wrapper.add(label, BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.CENTER);
        panel.add(wrapper);
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setPreferredSize(new Dimension(0, 44));
        button.setFocusPainted(false);
        return button;
    }

    private Connection openConnection() throws SQLException {
        String dbPassword = System.getenv().getOrDefault("GYMPORTAL_DB_PASSWORD", "");
        return DriverManager.getConnection(DATABASE_URL, "root", dbPassword);
    }

    private void loadMemberIds() {
        memberIdField.removeAllItems();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT MemberID FROM Members ORDER BY MemberID");
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                memberIdField.addItem(String.valueOf(result.getInt("MemberID")));
            }
            memberIdField.setSelectedItem(null);
        } catch (SQLException exception) {
            showMessage("Could not load member IDs. Check the database connection.");
        }
    }

    private void loadSelectedMember() {
        Integer memberId = getMemberId();
        if (memberId == null) {
            return;
        }
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT Name, Gender, DOB, Phone, Email, Password, Status, Username "
                             + "FROM Members WHERE MemberID = ?")) {
            statement.setInt(1, memberId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    nameField.setText(result.getString("Name"));
                    genderField.setSelectedItem(result.getString("Gender"));
                    dobField.setValue(result.getDate("DOB"));
                    phoneField.setText(result.getString("Phone"));
                    emailField.setText(result.getString("Email"));
                    passwordField.setText(result.getString("Password"));
                    statusField.setSelectedItem(result.getString("Status"));
                    usernameField.setText(result.getString("Username"));
                }
            }
        } catch (SQLException exception) {
            showMessage("Could not load that member's details.");
        }
    }

    private void addMember() {
        Integer memberId = getMemberId();
        if (memberId == null || !validateFields()) {
            return;
        }
        try (Connection connection = openConnection()) {
            if (memberExists(connection, memberId)) {
                showMessage("That Member ID already exists. Use Update for an existing member.");
                return;
            }
            if (usernameExists(connection, usernameField.getText().trim(), null)) {
                showMessage("That username already exists. Please choose another.");
                return;
            }
            String query = "INSERT INTO Members "
                    + "(MemberID, Name, Gender, DOB, Phone, Email, Password, Status, Username) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                setMemberParameters(statement, memberId);
                statement.executeUpdate();
            }
            showMessage("Member added successfully.");
            loadMemberIds();
            memberIdField.setSelectedItem(String.valueOf(memberId));
        } catch (SQLException exception) {
            showMessage("Could not add the member. Check the database connection and table structure.");
        }
    }

    private void updateMember() {
        Integer memberId = getMemberId();
        if (memberId == null || !validateFields()) {
            return;
        }
        try (Connection connection = openConnection()) {
            if (!memberExists(connection, memberId)) {
                showMessage("Select an existing Member ID before updating.");
                return;
            }
            if (usernameExists(connection, usernameField.getText().trim(), memberId)) {
                showMessage("That username is already used by another member.");
                return;
            }
            String query = "UPDATE Members SET Name = ?, Gender = ?, DOB = ?, Phone = ?, "
                    + "Email = ?, Password = ?, Status = ?, Username = ? WHERE MemberID = ?";
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                setUpdateParameters(statement, memberId);
                statement.executeUpdate();
            }
            showMessage("Member details updated successfully.");
            loadMemberIds();
            memberIdField.setSelectedItem(String.valueOf(memberId));
        } catch (SQLException exception) {
            showMessage("Could not update the member. Check the database connection.");
        }
    }

    private void deleteMember() {
        Integer memberId = getMemberId();
        if (memberId == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete member " + memberId + "?",
                "Confirm member deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM Members WHERE MemberID = ?")) {
            statement.setInt(1, memberId);
            if (statement.executeUpdate() == 0) {
                showMessage("That member no longer exists.");
                return;
            }
            showMessage("Member deleted successfully.");
            resetFields();
        } catch (SQLException exception) {
            showMessage("Could not delete the member. It may be referenced by another record.");
        }
    }

    private void setMemberParameters(PreparedStatement statement, int memberId) throws SQLException {
        statement.setInt(1, memberId);
        statement.setString(2, nameField.getText().trim());
        statement.setString(3, (String) genderField.getSelectedItem());
        statement.setDate(4, new Date(((java.util.Date) dobField.getValue()).getTime()));
        statement.setString(5, phoneField.getText().trim());
        statement.setString(6, emailField.getText().trim());
        statement.setString(7, new String(passwordField.getPassword()));
        statement.setString(8, (String) statusField.getSelectedItem());
        statement.setString(9, usernameField.getText().trim());
    }

    private void setUpdateParameters(PreparedStatement statement, int memberId) throws SQLException {
        statement.setString(1, nameField.getText().trim());
        statement.setString(2, (String) genderField.getSelectedItem());
        statement.setDate(3, new Date(((java.util.Date) dobField.getValue()).getTime()));
        statement.setString(4, phoneField.getText().trim());
        statement.setString(5, emailField.getText().trim());
        statement.setString(6, new String(passwordField.getPassword()));
        statement.setString(7, (String) statusField.getSelectedItem());
        statement.setString(8, usernameField.getText().trim());
        statement.setInt(9, memberId);
    }

    private boolean validateFields() {
        if (nameField.getText().trim().isEmpty() || "Select gender".equals(genderField.getSelectedItem())
                || phoneField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()
                || new String(passwordField.getPassword()).isEmpty() || usernameField.getText().trim().isEmpty()) {
            showMessage("Please complete every member detail.");
            return false;
        }
        if (!phoneField.getText().trim().matches("\\d{10}")) {
            showMessage("Phone number must contain exactly 10 digits.");
            return false;
        }
        if (!emailField.getText().trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            showMessage("Please enter a valid email address.");
            return false;
        }
        if (new String(passwordField.getPassword()).length() < 5) {
            showMessage("Password must contain at least 5 characters.");
            return false;
        }
        return true;
    }

    private Integer getMemberId() {
        String value = String.valueOf(memberIdField.getEditor().getItem()).trim();
        if (value.isEmpty()) {
            showMessage("Please enter or select a Member ID.");
            return null;
        }
        try {
            int memberId = Integer.parseInt(value);
            if (memberId <= 0) {
                throw new NumberFormatException();
            }
            return memberId;
        } catch (NumberFormatException exception) {
            showMessage("Member ID must be a positive whole number.");
            return null;
        }
    }

    private boolean memberExists(Connection connection, int memberId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT MemberID FROM Members WHERE MemberID = ?")) {
            statement.setInt(1, memberId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private boolean usernameExists(Connection connection, String username, Integer excludedMemberId)
            throws SQLException {
        String query = excludedMemberId == null
                ? "SELECT MemberID FROM Members WHERE Username = ?"
                : "SELECT MemberID FROM Members WHERE Username = ? AND MemberID <> ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, username);
            if (excludedMemberId != null) {
                statement.setInt(2, excludedMemberId);
            }
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private void resetFields() {
        memberIdField.setSelectedItem(null);
        nameField.setText("");
        genderField.setSelectedIndex(0);
        dobField.setValue(new java.util.Date());
        phoneField.setText("");
        emailField.setText("");
        passwordField.setText("");
        statusField.setSelectedIndex(0);
        usernameField.setText("");
        loadMemberIds();
        memberIdField.getEditor().getEditorComponent().requestFocusInWindow();
    }

    private void backToAdminHome() {
        new AdminHomeFrame("Admin").setVisible(true);
        dispose();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "FitHub", JOptionPane.INFORMATION_MESSAGE);
    }
}
