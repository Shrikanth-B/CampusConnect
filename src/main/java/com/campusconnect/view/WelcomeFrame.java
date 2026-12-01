package com.campusconnect.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public class WelcomeFrame extends JFrame {
    private static final Color BACKGROUND_COLOR = new Color(242, 246, 250);
    private static final Color STUDENT_BUTTON_COLOR = new Color(28, 132, 130);
    private static final Color ORGANIZER_BUTTON_COLOR = new Color(47, 76, 112);

    public WelcomeFrame() {
        super("CampusConnect - Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(760, 500);
        setMinimumSize(new Dimension(620, 420));
        setLocationRelativeTo(null);

        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(48, 36, 48, 36));

        JPanel welcomePanel = new JPanel();
        welcomePanel.setOpaque(false);
        welcomePanel.setLayout(new javax.swing.BoxLayout(welcomePanel, javax.swing.BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("CampusConnect");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 34));
        titleLabel.setForeground(new Color(35, 54, 75));
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(
                "College event and student activity management system");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(92, 107, 121));
        subtitleLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel promptLabel = new JLabel("Continue as");
        promptLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        promptLabel.setForeground(new Color(47, 62, 78));
        promptLabel.setAlignmentX(CENTER_ALIGNMENT);

        JButton studentButton = createRoleButton(
                "Student Login / Register", STUDENT_BUTTON_COLOR);
        studentButton.addActionListener(event -> openStudentAuthentication());

        JButton organizerButton = createRoleButton(
                "Organizer Login / Register", ORGANIZER_BUTTON_COLOR);
        organizerButton.addActionListener(event -> openOrganizerAuthentication());

        welcomePanel.add(titleLabel);
        welcomePanel.add(javax.swing.Box.createVerticalStrut(12));
        welcomePanel.add(subtitleLabel);
        welcomePanel.add(javax.swing.Box.createVerticalStrut(36));
        welcomePanel.add(promptLabel);
        welcomePanel.add(javax.swing.Box.createVerticalStrut(18));
        welcomePanel.add(studentButton);
        welcomePanel.add(javax.swing.Box.createVerticalStrut(14));
        welcomePanel.add(organizerButton);

        contentPanel.add(welcomePanel, BorderLayout.CENTER);
        setContentPane(contentPanel);
    }

    private JButton createRoleButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(300, 46));
        button.setMaximumSize(new Dimension(300, 46));
        button.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        return button;
    }

    private void openStudentAuthentication() {
        setVisible(false);
        StudentAuthFrame authenticationFrame = new StudentAuthFrame(this);
        authenticationFrame.setVisible(true);
    }

    private void openOrganizerAuthentication() {
        setVisible(false);
        OrganizerAuthFrame authenticationFrame = new OrganizerAuthFrame(this);
        authenticationFrame.setVisible(true);
    }
}
