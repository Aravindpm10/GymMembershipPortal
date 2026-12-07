package com.fithub;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class AdminHomeFrame extends JFrame {
    private static final Color NAVY = new Color(17, 35, 56);
    private static final Color TEAL = new Color(0, 157, 150);
    private static final Color LIGHT = new Color(246, 249, 250);

    public AdminHomeFrame(String username) {
        setTitle("FitHub | Admin Home");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(760, 580));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        buildUi(username);
    }

    private void buildUi(String username) {
        JPanel root = new JPanel(new BorderLayout(0, 30));
        root.setBackground(LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(28, 48, 48, 48));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel brand = new JLabel("FitHub Admin");
        brand.setForeground(NAVY);
        brand.setFont(new Font("SansSerif", Font.BOLD, 24));

        JButton logoutButton = createButton("Logout", NAVY, Color.WHITE);
        logoutButton.addActionListener(event -> logout());
        topBar.add(brand, BorderLayout.WEST);
        topBar.add(logoutButton, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setOpaque(false);
        JLabel heading = new JLabel("Admin dashboard", SwingConstants.CENTER);
        heading.setForeground(NAVY);
        heading.setFont(new Font("SansSerif", Font.BOLD, 32));
        JLabel welcome = new JLabel("Welcome, " + username + ". Select an area to manage.", SwingConstants.CENTER);
        welcome.setForeground(new Color(92, 105, 113));
        welcome.setFont(new Font("SansSerif", Font.PLAIN, 16));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setOpaque(false);
        titlePanel.add(heading);
        titlePanel.add(welcome);

        JPanel options = new JPanel(new GridLayout(2, 2, 22, 22));
        options.setOpaque(false);
        addOption(options, "Members Management", "Manage registered members");
        addOption(options, "Trainers Management", "Manage gym trainers");
        addOption(options, "Membership Plans Management", "Manage available plans");
        addOption(options, "Memberships Management", "Manage member subscriptions");

        content.add(titlePanel, BorderLayout.NORTH);
        content.add(options, BorderLayout.CENTER);
        root.add(topBar, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void addOption(JPanel parent, String title, String subtitle) {
        JButton option = new JButton("<html><center><b>" + title + "</b><br>"
                + "<font color='#5C6971'>" + subtitle + "</font></center></html>");
        option.setBackground(Color.WHITE);
        option.setForeground(TEAL);
        option.setFont(new Font("SansSerif", Font.PLAIN, 16));
        option.setFocusPainted(false);
        option.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 215, 218)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        option.addActionListener(event -> openManagementPage(title));
        parent.add(option);
    }

    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setMargin(new Insets(10, 18, 10, 18));
        button.setFocusPainted(false);
        return button;
    }

    private void openManagementPage(String title) {
        if ("Members Management".equals(title)) {
            new MembersManagementFrame().setVisible(true);
            dispose();
            return;
        }
        new ManagementPlaceholderFrame(title).setVisible(true);
        dispose();
    }

    private void logout() {
        new LoginFrame().setVisible(true);
        dispose();
    }
}