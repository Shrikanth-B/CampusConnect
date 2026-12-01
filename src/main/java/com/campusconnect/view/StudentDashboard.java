package com.campusconnect.view;

import com.campusconnect.model.Event;
import com.campusconnect.model.Registration;
import com.campusconnect.model.Student;
import com.campusconnect.service.EventService;
import com.campusconnect.service.RegistrationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentDashboard extends JFrame {
    private static final Color BACKGROUND_COLOR = new Color(242, 246, 250);
    private static final Color TEXT_COLOR = new Color(35, 54, 75);
    private static final Color BUTTON_COLOR = new Color(28, 132, 130);

    private final Student student;
    private final WelcomeFrame welcomeFrame;
    private final EventService eventService = new EventService();
    private final RegistrationService registrationService = new RegistrationService();
    private final DefaultTableModel eventsTableModel = createTableModel(new String[] {
            "Event ID", "Event Title", "Date", "Start Time", "Venue", "Available Seats"
    });
    private final DefaultTableModel registrationsTableModel = createTableModel(new String[] {
            "Registration ID", "Event ID", "Event Title", "Date", "Venue"
    });
    private final JTable eventsTable = createTable(eventsTableModel);
    private final JTable registrationsTable = createTable(registrationsTableModel);
    private final Map<String, Event> upcomingEventsById = new HashMap<>();
    private final Map<String, Registration> registrationsById = new HashMap<>();
    private final Map<String, Event> registeredEventsByRegistrationId = new HashMap<>();

    public StudentDashboard(Student student) {
        this(student, null);
    }

    public StudentDashboard(Student student, WelcomeFrame welcomeFrame) {
        super("CampusConnect - Student Dashboard");
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null");
        }
        this.student = student;
        this.welcomeFrame = welcomeFrame;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(800, 520));
        setLocationRelativeTo(null);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 20));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));
        contentPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabbedPane.addTab("Upcoming Events", createEventsPanel());
        tabbedPane.addTab("My Registrations", createRegistrationsPanel());
        contentPanel.add(tabbedPane, BorderLayout.CENTER);

        setContentPane(contentPanel);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                showWelcomeFrame();
            }
        });
        refreshStudentData();
    }

    private JPanel createHeaderPanel() {
        JLabel titleLabel = new JLabel("CampusConnect");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 27));
        titleLabel.setForeground(TEXT_COLOR);

        JLabel welcomeLabel = new JLabel("Welcome, " + student.getName());
        welcomeLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        welcomeLabel.setForeground(new Color(92, 107, 121));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(welcomeLabel);

        JButton logoutButton = createButton("Logout");
        logoutButton.addActionListener(event -> returnToWelcome());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(textPanel, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel createEventsPanel() {
        JPanel panel = createTablePanel(eventsTable);
        JButton detailsButton = createButton("View Details");
        JButton registerButton = createButton("Register");
        detailsButton.addActionListener(event -> viewSelectedUpcomingEvent());
        registerButton.addActionListener(event -> viewSelectedUpcomingEvent());

        JPanel buttonsPanel = createButtonsPanel();
        buttonsPanel.add(detailsButton);
        buttonsPanel.add(registerButton);
        panel.add(buttonsPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createRegistrationsPanel() {
        JPanel panel = createTablePanel(registrationsTable);
        JButton detailsButton = createButton("View Details");
        JButton cancelButton = createButton("Cancel Registration");
        detailsButton.addActionListener(event -> viewSelectedRegistrationEvent());
        cancelButton.addActionListener(event -> cancelSelectedRegistration());

        JPanel buttonsPanel = createButtonsPanel();
        buttonsPanel.add(detailsButton);
        buttonsPanel.add(cancelButton);
        panel.add(buttonsPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createTablePanel(JTable table) {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 8, 8, 8));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createButtonsPanel() {
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);
        return buttonsPanel;
    }

    private DefaultTableModel createTableModel(String[] columnNames) {
        return new DefaultTableModel(new Object[0][columnNames.length], columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        return table;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(BUTTON_COLOR);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(170, 42));
        return button;
    }

    private void refreshStudentData() {
        refreshUpcomingEvents();
        refreshStudentRegistrations();
    }

    private void refreshUpcomingEvents() {
        try {
            List<Event> events = eventService.getUpcomingEvents();
            List<Object[]> rows = new ArrayList<>();
            Map<String, Event> eventsById = new HashMap<>();

            for (Event event : events) {
                rows.add(new Object[] {
                        event.getEventId(),
                        event.getTitle(),
                        event.getDate(),
                        event.getStartTime(),
                        event.getVenue(),
                        registrationService.getAvailableSeats(event.getEventId())
                });
                eventsById.put(event.getEventId(), event);
            }

            eventsTableModel.setRowCount(0);
            for (Object[] row : rows) {
                eventsTableModel.addRow(row);
            }
            upcomingEventsById.clear();
            upcomingEventsById.putAll(eventsById);
        } catch (IOException | IllegalArgumentException exception) {
            showError("Unable to load upcoming events: " + exception.getMessage());
        }
    }

    private void refreshStudentRegistrations() {
        try {
            List<Registration> registrations =
                    registrationService.getStudentRegistrations(student.getUserId());
            List<Object[]> rows = new ArrayList<>();
            Map<String, Registration> registrationsByRegistrationId = new HashMap<>();
            Map<String, Event> eventsByRegistrationId = new HashMap<>();

            for (Registration registration : registrations) {
                Event event = eventService.findEventById(registration.getEventId());
                rows.add(new Object[] {
                        registration.getRegistrationId(),
                        event.getEventId(),
                        event.getTitle(),
                        event.getDate(),
                        event.getVenue()
                });
                registrationsByRegistrationId.put(registration.getRegistrationId(), registration);
                eventsByRegistrationId.put(registration.getRegistrationId(), event);
            }

            registrationsTableModel.setRowCount(0);
            for (Object[] row : rows) {
                registrationsTableModel.addRow(row);
            }
            registrationsById.clear();
            registrationsById.putAll(registrationsByRegistrationId);
            registeredEventsByRegistrationId.clear();
            registeredEventsByRegistrationId.putAll(eventsByRegistrationId);
        } catch (IOException | IllegalArgumentException exception) {
            showError("Unable to load your registrations: " + exception.getMessage());
        }
    }

    private void viewSelectedUpcomingEvent() {
        Event event = getSelectedUpcomingEvent();
        if (event != null) {
            openEventDetails(event);
        }
    }

    private Event getSelectedUpcomingEvent() {
        int selectedRow = eventsTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Select an event first.");
            return null;
        }

        int modelRow = eventsTable.convertRowIndexToModel(selectedRow);
        String eventId = (String) eventsTableModel.getValueAt(modelRow, 0);
        Event event = upcomingEventsById.get(eventId);
        if (event == null) {
            showError("The selected event is no longer available. Refresh the table and try again.");
            refreshUpcomingEvents();
        }
        return event;
    }

    private void viewSelectedRegistrationEvent() {
        Registration registration = getSelectedRegistration();
        if (registration == null) {
            return;
        }

        Event event = registeredEventsByRegistrationId.get(registration.getRegistrationId());
        if (event == null) {
            showError("The event for this registration could not be found.");
            refreshStudentRegistrations();
            return;
        }
        openEventDetails(event);
    }

    private Registration getSelectedRegistration() {
        int selectedRow = registrationsTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Select a registration first.");
            return null;
        }

        int modelRow = registrationsTable.convertRowIndexToModel(selectedRow);
        String registrationId = (String) registrationsTableModel.getValueAt(modelRow, 0);
        Registration registration = registrationsById.get(registrationId);
        if (registration == null) {
            showError("The selected registration is no longer available. Refresh the table and try again.");
            refreshStudentRegistrations();
        }
        return registration;
    }

    private void openEventDetails(Event event) {
        EventDetailsDialog dialog = new EventDetailsDialog(
                this, event, student, registrationService, this::refreshStudentData);
        dialog.setVisible(true);
    }

    private void cancelSelectedRegistration() {
        Registration registration = getSelectedRegistration();
        if (registration == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Cancel your registration for this event?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            registrationService.cancelRegistration(
                    student.getUserId(), registration.getEventId());
            refreshStudentData();
            JOptionPane.showMessageDialog(
                    this, "Your registration has been cancelled.", "Cancellation Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | IllegalArgumentException exception) {
            showError("Unable to cancel registration: " + exception.getMessage());
        }
    }

    private void returnToWelcome() {
        dispose();
    }

    private void showWelcomeFrame() {
        if (welcomeFrame == null) {
            new WelcomeFrame().setVisible(true);
        } else {
            welcomeFrame.setVisible(true);
            welcomeFrame.toFront();
        }
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Check Selection", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Student Dashboard Error", JOptionPane.ERROR_MESSAGE);
    }
}
