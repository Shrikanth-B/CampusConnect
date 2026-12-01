package com.campusconnect.view;

import com.campusconnect.model.Event;
import com.campusconnect.model.Registration;
import com.campusconnect.model.Student;
import com.campusconnect.service.RegistrationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class EventDetailsDialog extends JDialog {
    private static final Color BACKGROUND_COLOR = new Color(242, 246, 250);
    private static final Color TEXT_COLOR = new Color(35, 54, 75);
    private static final Color BUTTON_COLOR = new Color(28, 132, 130);
    private static final Color SECONDARY_BUTTON_COLOR = new Color(47, 76, 112);

    private final Event event;
    private final Student student;
    private final RegistrationService registrationService;
    private final Runnable registrationChangedCallback;
    private final JLabel availableSeatsValue = new JLabel();
    private final JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

    public EventDetailsDialog(JFrame owner, Event event, Student student,
                              RegistrationService registrationService) {
        this(owner, event, student, registrationService, () -> { });
    }

    public EventDetailsDialog(JFrame owner, Event event, Student student,
                              RegistrationService registrationService,
                              Runnable registrationChangedCallback) {
        super(owner, "Event Details", true);
        if (event == null) {
            throw new IllegalArgumentException("Event must not be null");
        }
        if (registrationService == null) {
            throw new IllegalArgumentException("RegistrationService must not be null");
        }
        this.event = event;
        this.student = student;
        this.registrationService = registrationService;
        this.registrationChangedCallback = registrationChangedCallback == null
                ? () -> { }
                : registrationChangedCallback;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(560, 500);
        setMinimumSize(new Dimension(480, 420));
        setLocationRelativeTo(owner);
        setContentPane(createContentPanel());
        refreshRegistrationState();
    }

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new BorderLayout(0, 20));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel titleLabel = new JLabel(event.getTitle(), JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 25));
        titleLabel.setForeground(TEXT_COLOR);

        JPanel detailsPanel = new JPanel(new GridLayout(0, 2, 12, 14));
        detailsPanel.setBackground(BACKGROUND_COLOR);
        addDetail(detailsPanel, "Description", event.getDescription());
        addDetail(detailsPanel, "Date", String.valueOf(event.getDate()));
        addDetail(detailsPanel, "Starting time", String.valueOf(event.getStartTime()));
        addDetail(detailsPanel, "Venue", event.getVenue());
        addDetail(detailsPanel, "Organizer ID", event.getOrganizerId());
        addDetail(detailsPanel, "Capacity", Integer.toString(event.getCapacity()));
        addDetail(detailsPanel, "Available seats", availableSeatsValue);

        JButton closeButton = createButton("Close", SECONDARY_BUTTON_COLOR);
        closeButton.addActionListener(action -> dispose());
        actionPanel.setOpaque(false);
        actionPanel.add(closeButton);

        contentPanel.add(titleLabel, BorderLayout.NORTH);
        contentPanel.add(detailsPanel, BorderLayout.CENTER);
        contentPanel.add(actionPanel, BorderLayout.SOUTH);
        return contentPanel;
    }

    private void addDetail(JPanel panel, String labelText, String value) {
        JLabel label = createDetailLabel(labelText);
        JLabel valueLabel = createDetailLabel(value == null || value.isBlank() ? "Not available" : value);
        panel.add(label);
        panel.add(valueLabel);
    }

    private void addDetail(JPanel panel, String labelText, JLabel valueLabel) {
        panel.add(createDetailLabel(labelText));
        valueLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        valueLabel.setForeground(new Color(92, 107, 121));
        panel.add(valueLabel);
    }

    private JLabel createDetailLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setForeground(TEXT_COLOR);
        return label;
    }

    private JButton createButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(150, 42));
        return button;
    }

    private void refreshRegistrationState() {
        actionPanel.removeAll();
        if (student != null) {
            boolean registrationStateAvailable = false;
            boolean registered = false;
            try {
                registered = isStudentRegistered();
                availableSeatsValue.setText(
                        Integer.toString(registrationService.getAvailableSeats(event.getEventId())));
                registrationStateAvailable = true;
            } catch (IOException | IllegalArgumentException exception) {
                availableSeatsValue.setText("Unavailable");
                showError("Unable to load event registration details: " + exception.getMessage());
            }

            if (!registrationStateAvailable) {
                actionPanel.add(createDetailLabel("Registration status is unavailable."));
            } else if (!event.isUpcoming()) {
                JLabel statusLabel = createDetailLabel("Registration is closed for this event.");
                actionPanel.add(statusLabel);
            } else if (registered) {
                JButton cancelButton = createButton("Cancel Registration", SECONDARY_BUTTON_COLOR);
                cancelButton.addActionListener(action -> cancelRegistration());
                actionPanel.add(cancelButton);
            } else {
                JButton registerButton = createButton("Register", BUTTON_COLOR);
                registerButton.addActionListener(action -> registerStudent());
                actionPanel.add(registerButton);
            }
        } else {
            try {
                availableSeatsValue.setText(
                        Integer.toString(registrationService.getAvailableSeats(event.getEventId())));
            } catch (IOException | IllegalArgumentException exception) {
                availableSeatsValue.setText("Unavailable");
                showError("Unable to load available seats: " + exception.getMessage());
            }
        }

        JButton closeButton = createButton("Close", SECONDARY_BUTTON_COLOR);
        closeButton.addActionListener(action -> dispose());
        actionPanel.add(closeButton);
        actionPanel.revalidate();
        actionPanel.repaint();
    }

    private boolean isStudentRegistered() throws IOException {
        List<Registration> registrations =
                registrationService.getStudentRegistrations(student.getUserId());
        for (Registration registration : registrations) {
            if (Objects.equals(registration.getEventId(), event.getEventId())) {
                return true;
            }
        }
        return false;
    }

    private void registerStudent() {
        if (!event.isUpcoming()) {
            showError("Registration is not allowed after the event starts.");
            refreshRegistrationState();
            return;
        }
        try {
            registrationService.registerStudent(student.getUserId(), event.getEventId());
            registrationChangedCallback.run();
            JOptionPane.showMessageDialog(
                    this, "You are registered for this event.", "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshRegistrationState();
        } catch (IOException | IllegalArgumentException exception) {
            showError("Unable to register for this event: " + exception.getMessage());
        }
    }

    private void cancelRegistration() {
        if (!event.isUpcoming()) {
            showError("Cancellation is not allowed after the event starts.");
            refreshRegistrationState();
            return;
        }
        try {
            registrationService.cancelRegistration(student.getUserId(), event.getEventId());
            registrationChangedCallback.run();
            JOptionPane.showMessageDialog(
                    this, "Your registration has been cancelled.", "Cancellation Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            refreshRegistrationState();
        } catch (IOException | IllegalArgumentException exception) {
            showError("Unable to cancel registration: " + exception.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Event Details Error", JOptionPane.ERROR_MESSAGE);
    }
}
