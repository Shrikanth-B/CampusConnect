package com.campusconnect.view;

import com.campusconnect.model.Organizer;
import com.campusconnect.service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class OrganizerAuthFrame extends JFrame {
    private static final Color BACKGROUND_COLOR = new Color(242, 246, 250);
    private static final Color TEXT_COLOR = new Color(35, 54, 75);
    private static final Color BUTTON_COLOR = new Color(28, 132, 130);

    private final AuthService authService = new AuthService();
    private final WelcomeFrame welcomeFrame;
    private boolean dashboardOpened;
    private final JTextField loginEmailField = new JTextField(22);
    private final JPasswordField loginPasswordField = new JPasswordField(22);
    private final JTextField nameField = new JTextField(22);
    private final JTextField clubNameField = new JTextField(22);
    private final JTextField registrationEmailField = new JTextField(22);
    private final JPasswordField registrationPasswordField = new JPasswordField(22);

    public OrganizerAuthFrame() {
        this(null);
    }

    public OrganizerAuthFrame(WelcomeFrame welcomeFrame) {
        super("CampusConnect - Organizer Account");
        this.welcomeFrame = welcomeFrame;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(560, 500);
        setMinimumSize(new Dimension(500, 450));
        setLocationRelativeTo(null);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 20));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));

        JLabel headingLabel = new JLabel("Organizer Account", JLabel.CENTER);
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 25));
        headingLabel.setForeground(TEXT_COLOR);

        JLabel subtitleLabel = new JLabel(
                "Sign in or create your CampusConnect organizer account", JLabel.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(92, 107, 121));

        JPanel headingPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        headingPanel.setOpaque(false);
        headingPanel.add(headingLabel);
        headingPanel.add(subtitleLabel);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabbedPane.addTab("Organizer Login", createLoginPanel());
        tabbedPane.addTab("Organizer Registration", createRegistrationPanel());

        contentPanel.add(headingPanel, BorderLayout.NORTH);
        contentPanel.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(contentPanel);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                if (OrganizerAuthFrame.this.welcomeFrame != null && !dashboardOpened) {
                    OrganizerAuthFrame.this.welcomeFrame.setVisible(true);
                }
            }
        });
    }

    private JPanel createLoginPanel() {
        JPanel fieldsPanel = createFieldsPanel();
        addField(fieldsPanel, "Email", loginEmailField);
        addField(fieldsPanel, "Password", loginPasswordField);

        JButton loginButton = createActionButton("Login");
        loginButton.addActionListener(event -> loginOrganizer());

        return createTabPanel(fieldsPanel, loginButton);
    }

    private JPanel createRegistrationPanel() {
        JPanel fieldsPanel = createFieldsPanel();
        addField(fieldsPanel, "Full name", nameField);
        addField(fieldsPanel, "Club name", clubNameField);
        addField(fieldsPanel, "Email", registrationEmailField);
        addField(fieldsPanel, "Password", registrationPasswordField);

        JButton registerButton = createActionButton("Register");
        registerButton.addActionListener(event -> registerOrganizer());

        return createTabPanel(fieldsPanel, registerButton);
    }

    private JPanel createFieldsPanel() {
        JPanel fieldsPanel = new JPanel(new GridLayout(0, 2, 12, 16));
        fieldsPanel.setBackground(BACKGROUND_COLOR);
        return fieldsPanel;
    }

    private void addField(JPanel fieldsPanel, String labelText, JTextField inputField) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setForeground(TEXT_COLOR);
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        fieldsPanel.add(label);
        fieldsPanel.add(inputField);
    }

    private JPanel createTabPanel(JPanel fieldsPanel, JButton actionButton) {
        JPanel tabPanel = new JPanel(new BorderLayout(0, 24));
        tabPanel.setBackground(BACKGROUND_COLOR);
        tabPanel.setBorder(BorderFactory.createEmptyBorder(28, 18, 18, 18));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(actionButton);

        tabPanel.add(fieldsPanel, BorderLayout.NORTH);
        tabPanel.add(buttonPanel, BorderLayout.SOUTH);
        return tabPanel;
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(BUTTON_COLOR);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(140, 42));
        return button;
    }

    private void loginOrganizer() {
        String email = loginEmailField.getText().trim();
        String password = new String(loginPasswordField.getPassword());

        try {
            Organizer organizer = authService.loginOrganizer(email, password);
            if (organizer == null) {
                showError("Invalid email or password.");
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Welcome, " + organizer.getName() + "! Login successful.",
                    "Login Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            OrganizerDashboard dashboard = new OrganizerDashboard(organizer, welcomeFrame);
            dashboardOpened = true;
            dashboard.setVisible(true);
            dispose();
        } catch (IOException exception) {
            showError("Unable to access organizer records: " + exception.getMessage());
        }
    }

    private void registerOrganizer() {
        String name = nameField.getText().trim();
        String clubName = clubNameField.getText().trim();
        String email = registrationEmailField.getText().trim();
        String password = new String(registrationPasswordField.getPassword());

        try {
            Organizer organizer =
                    authService.registerOrganizer(name, clubName, email, password);
            JOptionPane.showMessageDialog(
                    this,
                    "Registration successful. You can now log in, " + organizer.getName() + ".",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        } catch (IOException exception) {
            showError("Unable to save organizer registration: " + exception.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Organizer Account Error", JOptionPane.ERROR_MESSAGE);
    }
}
