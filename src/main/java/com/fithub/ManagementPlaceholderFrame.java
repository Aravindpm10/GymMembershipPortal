package com.fithub;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class ManagementPlaceholderFrame extends JFrame {
    public ManagementPlaceholderFrame(String pageTitle) {
        setTitle("FitHub | " + pageTitle);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setMinimumSize(new Dimension(760, 580));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(new Color(246, 249, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(60, 40, 60, 40));
        JLabel title = new JLabel(pageTitle, SwingConstants.CENTER);
        title.setForeground(new Color(17, 35, 56));
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        JLabel message = new JLabel("This management page will be implemented next.", SwingConstants.CENTER);
        message.setForeground(new Color(92, 105, 113));
        message.setFont(new Font("SansSerif", Font.PLAIN, 16));
        JButton backButton = new JButton("Back to Admin Home");
        backButton.addActionListener(event -> {
            new AdminHomeFrame("Admin").setVisible(true);
            dispose();
        });
        panel.add(title, BorderLayout.CENTER);
        panel.add(message, BorderLayout.SOUTH);
        panel.add(backButton, BorderLayout.NORTH);
        setContentPane(panel);
    }
}