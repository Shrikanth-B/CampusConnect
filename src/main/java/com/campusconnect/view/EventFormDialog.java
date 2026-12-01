package com.campusconnect.view;

import com.campusconnect.model.Event;
import com.campusconnect.model.Organizer;
import com.campusconnect.service.EventService;
import com.campusconnect.util.ValidationUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class EventFormDialog extends JDialog {
    private static final Color BACKGROUND_COLOR = new Color(242, 246, 250);
    private static final Color TEXT_COLOR = new Color(35, 54, 75);
    private static final Color BUTTON_COLOR = new Color(28, 132, 130);
    private static final Color SECONDARY_BUTTON_COLOR = new Color(47, 76, 112);

    private final Organizer organizer;
    private final Event existingEvent;
    private final EventService eventService = new EventService();
    private final JTextField titleField = new JTextField(24);
    private final JTextArea descriptionArea = new JTextArea(4, 24);
    private final JTextField dateField = new JTextField(24);
    private final JTextField startTimeField = new JTextField(24);
    private final JTextField venueField = new JTextField(24);
    private final JTextField capacityField = new JTextField(24);

    public EventFormDialog(JFrame owner, Organizer organizer, Event existingEvent) {
        super(owner, existingEvent == null ? "Create Event" : "Edit Event", true);
        if (organizer == null) {
            throw new IllegalArgumentException("Organizer must not be null");
        }
        this.organizer = organizer;
        this.existingEvent = existingEvent;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(560, 520);
        setMinimumSize(new Dimension(500, 460));
        setLocationRelativeTo(owner);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 18));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel headingLabel = new JLabel(
                existingEvent == null ? "Create Event" : "Edit Event", JLabel.CENTER);
        headingLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        headingLabel.setForeground(TEXT_COLOR);

        contentPanel.add(headingLabel, BorderLayout.NORTH);
        contentPanel.add(createFormPanel(), BorderLayout.CENTER);
        contentPanel.add(createButtonsPanel(), BorderLayout.SOUTH);
        setContentPane(contentPanel);

        populateExistingEvent();
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 12, 12));
        formPanel.setBackground(BACKGROUND_COLOR);

        addField(formPanel, "Event title", titleField);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        addField(formPanel, "Description", new JScrollPane(descriptionArea));
        addField(formPanel, "Date (YYYY-MM-DD)", dateField);
        addField(formPanel, "Starting time (HH:MM)", startTimeField);
        addField(formPanel, "Venue", venueField);
        addField(formPanel, "Capacity", capacityField);
        return formPanel;
    }

    private void addField(JPanel panel, String labelText, java.awt.Component input) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setForeground(TEXT_COLOR);
        if (input instanceof JTextField) {
            input.setFont(new Font("SansSerif", Font.PLAIN, 14));
        }
        panel.add(label);
        panel.add(input);
    }

    private JPanel createButtonsPanel() {
        JButton saveButton = createButton(
                existingEvent == null ? "Create Event" : "Save Changes", BUTTON_COLOR);
        saveButton.addActionListener(action -> saveEvent());

        JButton cancelButton = createButton("Cancel", SECONDARY_BUTTON_COLOR);
        cancelButton.addActionListener(action -> dispose());

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);
        buttonsPanel.add(cancelButton);
        buttonsPanel.add(saveButton);
        return buttonsPanel;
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

    private void populateExistingEvent() {
        if (existingEvent == null) {
            return;
        }

        titleField.setText(existingEvent.getTitle());
        descriptionArea.setText(existingEvent.getDescription());
        dateField.setText(existingEvent.getDate().toString());
        startTimeField.setText(existingEvent.getStartTime().toString());
        venueField.setText(existingEvent.getVenue());
        capacityField.setText(Integer.toString(existingEvent.getCapacity()));
    }

    private void saveEvent() {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String dateText = dateField.getText().trim();
        String timeText = startTimeField.getText().trim();
        String venue = venueField.getText().trim();
        String capacityText = capacityField.getText().trim();

        if (!ValidationUtil.isNotEmpty(title)
                || !ValidationUtil.isNotEmpty(description)
                || !ValidationUtil.isNotEmpty(dateText)
                || !ValidationUtil.isNotEmpty(timeText)
                || !ValidationUtil.isNotEmpty(venue)
                || !ValidationUtil.isNotEmpty(capacityText)) {
            showError("All event fields are required.");
            return;
        }

        try {
            LocalDate date = LocalDate.parse(dateText);
            LocalTime startTime = LocalTime.parse(timeText);
            int capacity = Integer.parseInt(capacityText);

            if (!ValidationUtil.isValidDateTime(date, startTime)) {
                showError("Event date and starting time must be in the future.");
                return;
            }
            if (!ValidationUtil.isValidCapacity(capacity)) {
                showError("Capacity must be greater than zero.");
                return;
            }

            if (existingEvent == null) {
                eventService.createEvent(
                        organizer.getUserId(), title, description, date, startTime, venue, capacity);
                JOptionPane.showMessageDialog(
                        this, "Event created successfully.", "Event Created",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                if (!existingEvent.isUpcoming()) {
                    showError("An event cannot be edited after it has started.");
                    return;
                }
                Event updatedEvent = new Event(
                        existingEvent.getEventId(),
                        title,
                        description,
                        date,
                        startTime,
                        venue,
                        capacity,
                        existingEvent.getOrganizerId());
                eventService.updateEvent(organizer.getUserId(), updatedEvent);
                JOptionPane.showMessageDialog(
                        this, "Event updated successfully.", "Event Updated",
                        JOptionPane.INFORMATION_MESSAGE);
            }
            dispose();
        } catch (DateTimeParseException exception) {
            showError("Enter a valid date (YYYY-MM-DD) and time (HH:MM).");
        } catch (NumberFormatException exception) {
            showError("Capacity must be a whole number.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showError(exception.getMessage());
        } catch (IOException exception) {
            showError("Unable to save the event: " + exception.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Event Form Error", JOptionPane.ERROR_MESSAGE);
    }
}
