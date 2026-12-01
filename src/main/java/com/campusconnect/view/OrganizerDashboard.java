package com.campusconnect.view;

import com.campusconnect.model.Event;
import com.campusconnect.model.Organizer;
import com.campusconnect.model.Student;
import com.campusconnect.service.EventService;
import com.campusconnect.service.RegistrationService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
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
import java.util.List;
import java.util.Objects;

public class OrganizerDashboard extends JFrame {
    private static final Color BACKGROUND_COLOR = new Color(242, 246, 250);
    private static final Color TEXT_COLOR = new Color(35, 54, 75);
    private static final Color BUTTON_COLOR = new Color(28, 132, 130);
    private static final Color SECONDARY_BUTTON_COLOR = new Color(47, 76, 112);

    private final Organizer organizer;
    private final WelcomeFrame welcomeFrame;
    private final EventService eventService = new EventService();
    private final RegistrationService registrationService = new RegistrationService();
    private final DefaultTableModel eventsTableModel = createEventsTableModel();
    private final JTable eventsTable = new JTable(eventsTableModel);

    public OrganizerDashboard(Organizer organizer) {
        this(organizer, null);
    }

    public OrganizerDashboard(Organizer organizer, WelcomeFrame welcomeFrame) {
        super("CampusConnect - Organizer Dashboard");
        if (organizer == null) {
            throw new IllegalArgumentException("Organizer must not be null");
        }
        this.organizer = organizer;
        this.welcomeFrame = welcomeFrame;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 680);
        setMinimumSize(new Dimension(850, 540));
        setLocationRelativeTo(null);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 20));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 28, 28));
        contentPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        contentPanel.add(createEventsPanel(), BorderLayout.CENTER);
        setContentPane(contentPanel);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                showWelcomeFrame();
            }
        });

        refreshEvents();
    }

    private JPanel createHeaderPanel() {
        JLabel titleLabel = new JLabel("CampusConnect");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 27));
        titleLabel.setForeground(TEXT_COLOR);

        JLabel welcomeLabel = new JLabel(
                "Welcome, " + organizer.getName() + "  |  " + organizer.getClubName());
        welcomeLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        welcomeLabel.setForeground(new Color(92, 107, 121));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(welcomeLabel);

        JButton logoutButton = createButton("Logout", SECONDARY_BUTTON_COLOR);
        logoutButton.addActionListener(event -> returnToWelcome());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.add(textPanel, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);
        return headerPanel;
    }

    private JPanel createEventsPanel() {
        eventsTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        eventsTable.setRowHeight(26);
        eventsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        eventsTable.setAutoCreateRowSorter(true);
        eventsTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        panel.add(new JScrollPane(eventsTable), BorderLayout.CENTER);

        JButton createButton = createButton("Create Event", BUTTON_COLOR);
        JButton editButton = createButton("Edit Event", SECONDARY_BUTTON_COLOR);
        JButton deleteButton = createButton("Delete Event", SECONDARY_BUTTON_COLOR);
        JButton registeredStudentsButton =
                createButton("View Registered Students", BUTTON_COLOR);

        createButton.addActionListener(event -> showEventForm(null));
        editButton.addActionListener(event -> editSelectedEvent());
        deleteButton.addActionListener(event -> deleteSelectedEvent());
        registeredStudentsButton.addActionListener(event -> viewRegisteredStudents());

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);
        buttonsPanel.add(createButton);
        buttonsPanel.add(editButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(registeredStudentsButton);
        panel.add(buttonsPanel, BorderLayout.SOUTH);
        return panel;
    }

    private DefaultTableModel createEventsTableModel() {
        String[] columnNames = {
                "Event ID", "Event Title", "Date", "Start Time",
                "Venue", "Capacity", "Available Seats"
        };
        return new DefaultTableModel(new Object[0][columnNames.length], columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JButton createButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(text.length() > 18 ? 210 : 150, 42));
        return button;
    }

    private void refreshEvents() {
        try {
            List<Event> events = eventService.getOrganizerEvents(organizer.getUserId());
            List<Object[]> rows = new ArrayList<>();

            for (Event event : events) {
                int availableSeats = registrationService.getAvailableSeats(event.getEventId());
                rows.add(new Object[] {
                        event.getEventId(),
                        event.getTitle(),
                        event.getDate(),
                        event.getStartTime(),
                        event.getVenue(),
                        event.getCapacity(),
                        availableSeats
                });
            }

            eventsTableModel.setRowCount(0);
            for (Object[] row : rows) {
                eventsTableModel.addRow(row);
            }
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        } catch (IOException exception) {
            showError("Unable to load events: " + exception.getMessage());
        }
    }

    private Event getSelectedEvent() {
        int selectedRow = eventsTable.getSelectedRow();
        if (selectedRow < 0) {
            showWarning("Select an event first.");
            return null;
        }

        int modelRow = eventsTable.convertRowIndexToModel(selectedRow);
        String eventId = (String) eventsTableModel.getValueAt(modelRow, 0);
        try {
            Event event = null;
            for (Event organizerEvent : eventService.getOrganizerEvents(organizer.getUserId())) {
                if (Objects.equals(organizerEvent.getEventId(), eventId)) {
                    event = organizerEvent;
                    break;
                }
            }
            if (event == null) {
                showError("The selected event could not be found.");
                refreshEvents();
                return null;
            }
            if (!Objects.equals(event.getOrganizerId(), organizer.getUserId())) {
                showError("You can manage only your own events.");
                return null;
            }
            return event;
        } catch (IOException exception) {
            showError("Unable to load the selected event: " + exception.getMessage());
            return null;
        }
    }

    private void editSelectedEvent() {
        Event event = getSelectedEvent();
        if (event == null) {
            return;
        }
        if (!event.isUpcoming()) {
            showWarning("An event cannot be edited after it has started.");
            return;
        }
        showEventForm(event);
    }

    private void deleteSelectedEvent() {
        Event event = getSelectedEvent();
        if (event == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete \"" + event.getTitle()
                        + "\"? Its registrations will also be deleted.",
                "Confirm Event Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            eventService.deleteEvent(organizer.getUserId(), event.getEventId());
            refreshEvents();
            JOptionPane.showMessageDialog(
                    this,
                    "The event and its registrations were deleted.",
                    "Event Deleted",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | IllegalArgumentException | IllegalStateException exception) {
            showError("Unable to delete event: " + exception.getMessage());
        }
    }

    private void showEventForm(Event event) {
        EventFormDialog dialog = new EventFormDialog(this, organizer, event);
        dialog.setVisible(true);
        refreshEvents();
    }

    private void viewRegisteredStudents() {
        Event event = getSelectedEvent();
        if (event == null) {
            return;
        }

        try {
            List<Student> students = registrationService.getRegisteredStudents(
                    organizer.getUserId(), event.getEventId());
            List<Object[]> rows = new ArrayList<>();
            for (Student student : students) {
                rows.add(new Object[] {student.getName(), student.getUsn(), student.getEmail()});
            }

            showRegisteredStudentsDialog(event, rows);
        } catch (IOException exception) {
            showError("Unable to load registered students: " + exception.getMessage());
        } catch (IllegalArgumentException exception) {
            showError(exception.getMessage());
        }
    }

    private void showRegisteredStudentsDialog(Event event, List<Object[]> rows) {
        JDialog dialog = new JDialog(this, "Registered Students", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(620, 420);
        dialog.setMinimumSize(new Dimension(500, 340));
        dialog.setLocationRelativeTo(this);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 16));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 22, 18, 22));

        JLabel titleLabel = new JLabel(event.getTitle(), JLabel.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(TEXT_COLOR);

        JPanel headingPanel = new JPanel(new GridLayout(rows.isEmpty() ? 2 : 1, 1, 0, 8));
        headingPanel.setOpaque(false);
        headingPanel.add(titleLabel);
        if (rows.isEmpty()) {
            JLabel emptyLabel = new JLabel(
                    "No students have registered for this event yet.", JLabel.CENTER);
            emptyLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
            emptyLabel.setForeground(new Color(92, 107, 121));
            headingPanel.add(emptyLabel);
        }

        DefaultTableModel studentsModel = new DefaultTableModel(
                new Object[0][3], new String[] {"Name", "USN", "Email"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Object[] row : rows) {
            studentsModel.addRow(row);
        }

        JTable studentsTable = new JTable(studentsModel);
        studentsTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        studentsTable.setRowHeight(26);
        studentsTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        contentPanel.add(headingPanel, BorderLayout.NORTH);
        contentPanel.add(new JScrollPane(studentsTable), BorderLayout.CENTER);

        JButton closeButton = createButton("Close", SECONDARY_BUTTON_COLOR);
        closeButton.addActionListener(action -> dialog.dispose());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeButton);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(contentPanel);
        dialog.setVisible(true);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Check Selection", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this, message, "Organizer Dashboard Error", JOptionPane.ERROR_MESSAGE);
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
}
