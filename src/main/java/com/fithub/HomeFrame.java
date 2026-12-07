package com.fithub;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Calendar;

public class HomeFrame extends JFrame {
    private static final Color NAVY = new Color(17, 35, 56);
    private static final Color TEAL = new Color(0, 157, 150);
    private static final Color LIGHT = new Color(246, 249, 250);

    private final JComboBox<String> planField = new JComboBox<>();
    private final JSpinner startDateField = createDateTimeSpinner(new Date());
    private final JSpinner endDateField = createDateTimeSpinner(futureDate());
    private final JTextField priceField = new JTextField();
    private final JTextField descriptionField = new JTextField();
    private final Map<String, PlanDetails> plans = new LinkedHashMap<>();

    public HomeFrame(String username) {
        setTitle("FitHub | Home");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(760, 580));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        buildUi(username);
        loadPlans();
    }

    private void buildUi(String username) {
        JPanel panel = new JPanel(new BorderLayout(0, 24));
        panel.setBackground(LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(28, 48, 36, 48));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel brand = new JLabel("FitHub");
        brand.setForeground(NAVY);
        brand.setFont(new Font("SansSerif", Font.BOLD, 22));

        JButton logoutButton = new JButton("Logout");
        logoutButton.setBackground(NAVY);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        logoutButton.setFocusPainted(false);
        logoutButton.addActionListener(event -> logout());
        topBar.add(brand, BorderLayout.WEST);
        topBar.add(logoutButton, BorderLayout.EAST);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(LIGHT);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.insets = new Insets(8, 10, 8, 10);

        JLabel title = new JLabel("Choose your membership plan");
        title.setForeground(NAVY);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        addComponent(content, constraints, 0, 0, 2, title);

        JLabel welcome = new JLabel("Welcome, " + username + ". Select your plan and preferred dates.");
        welcome.setForeground(new Color(92, 105, 113));
        welcome.setFont(new Font("SansSerif", Font.PLAIN, 15));
        addComponent(content, constraints, 1, 0, 2, welcome);

        addField(content, constraints, 2, 0, "Plan name", planField);
        addField(content, constraints, 2, 1, "Price", priceField);
        addField(content, constraints, 4, 0, "Start date and time", startDateField);
        addField(content, constraints, 4, 1, "End date and time", endDateField);
        addField(content, constraints, 6, 0, "Description", descriptionField);

        configureReadOnlyField(priceField);
        configureReadOnlyField(descriptionField);

        JButton proceedButton = createButton("Proceed", TEAL, Color.WHITE);
        JButton resetButton = createButton("Reset", Color.WHITE, NAVY);
        resetButton.setBorder(BorderFactory.createLineBorder(new Color(190, 201, 205)));
        addComponent(content, constraints, 8, 0, 1, proceedButton);
        addComponent(content, constraints, 8, 1, 1, resetButton);

        planField.addActionListener(event -> updatePlanDetails());
        resetButton.addActionListener(event -> resetFields());

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        setContentPane(panel);
    }

    private void addField(JPanel panel, GridBagConstraints constraints, int row, int column,
                          String labelText, Component field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(NAVY);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        addComponent(panel, constraints, row, column, 1, label);

        field.setPreferredSize(new Dimension(0, 42));
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        if (field instanceof javax.swing.JComponent component) {
            component.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(205, 215, 218)),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        }
        if (field instanceof JSpinner spinner) {
            spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy HH:mm"));
        }
        addComponent(panel, constraints, row + 1, column, 1, field);
    }

    private void addComponent(JPanel panel, GridBagConstraints originalConstraints,
                              int row, int column, int width, Component component) {
        GridBagConstraints constraints = (GridBagConstraints) originalConstraints.clone();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.gridwidth = width;
        panel.add(component, constraints);
    }

    private void configureReadOnlyField(JTextField field) {
        field.setEditable(false);
        field.setBackground(Color.WHITE);
        field.setForeground(NAVY);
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

    private void loadPlans() {
        String query = "SELECT PlanName, Price, Description FROM MembershipPlans ORDER BY PlanID";
        String dbPassword = System.getenv().getOrDefault("GYMPORTAL_DB_PASSWORD", "");
        planField.addItem("Select a plan");

        try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/gymportal", "root", dbPassword);
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                String name = result.getString("PlanName");
                plans.put(name, new PlanDetails(result.getBigDecimal("Price"),
                        result.getString("Description")));
                planField.addItem(name);
            }
        } catch (SQLException exception) {
            showMessage("Could not load membership plans from the database.");
        }
    }

    private void updatePlanDetails() {
        PlanDetails selectedPlan = plans.get(planField.getSelectedItem());
        if (selectedPlan == null) {
            priceField.setText("");
            descriptionField.setText("");
            return;
        }
        priceField.setText(selectedPlan.price().toPlainString());
        descriptionField.setText(selectedPlan.description());
    }

    private void resetFields() {
        planField.setSelectedIndex(0);
        startDateField.setValue(new Date());
        endDateField.setValue(futureDate());
        updatePlanDetails();
    }

    private static JSpinner createDateTimeSpinner(Date value) {
        return new JSpinner(new SpinnerDateModel(value, null, null, Calendar.MINUTE));
    }

    private static Date futureDate() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, 1);
        return calendar.getTime();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "FitHub", JOptionPane.INFORMATION_MESSAGE);
    }

    private record PlanDetails(java.math.BigDecimal price, String description) {
    }

    private void logout() {
        new LoginFrame().setVisible(true);
        dispose();
    }
}