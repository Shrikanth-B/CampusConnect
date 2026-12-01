package com.campusconnect.repository;

import com.campusconnect.model.Event;
import com.campusconnect.util.CsvFileHandler;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class EventRepository {
    private static final String FILE_PATH = "data/events.csv";

    public void save(Event event) throws IOException {
        parseEventId(event.getEventId());
        if (findById(event.getEventId()) != null) {
            throw new IOException("Event ID already exists: " + event.getEventId());
        }
        CsvFileHandler.appendRow(FILE_PATH, toRow(event));
    }

    public Event findById(String eventId) throws IOException {
        for (Event event : findAll()) {
            if (Objects.equals(event.getEventId(), eventId)) {
                return event;
            }
        }
        return null;
    }

    public List<Event> findAll() throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<Event> events = new ArrayList<>();
        for (String[] row : CsvFileHandler.readAll(FILE_PATH)) {
            events.add(toEvent(row));
        }
        return events;
    }

    public List<Event> findByOrganizerId(String organizerId) throws IOException {
        List<Event> organizerEvents = new ArrayList<>();
        for (Event event : findAll()) {
            if (Objects.equals(event.getOrganizerId(), organizerId)) {
                organizerEvents.add(event);
            }
        }
        return organizerEvents;
    }

    public void update(Event event) throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<String[]> rows = CsvFileHandler.readAll(FILE_PATH);
        boolean found = false;

        for (int i = 0; i < rows.size(); i++) {
            Event existingEvent = toEvent(rows.get(i));
            if (Objects.equals(existingEvent.getEventId(), event.getEventId())) {
                rows.set(i, toRow(event));
                found = true;
                break;
            }
        }

        if (!found) {
            throw new IOException("Event not found: " + event.getEventId());
        }
        CsvFileHandler.writeAll(FILE_PATH, rows);
    }

    public void delete(String eventId) throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<String[]> rows = CsvFileHandler.readAll(FILE_PATH);
        List<String[]> remainingRows = new ArrayList<>();
        boolean found = false;

        for (String[] row : rows) {
            Event event = toEvent(row);
            if (Objects.equals(event.getEventId(), eventId)) {
                found = true;
            } else {
                remainingRows.add(row);
            }
        }

        if (!found) {
            throw new IOException("Event not found: " + eventId);
        }
        CsvFileHandler.writeAll(FILE_PATH, remainingRows);
    }

    public String generateNextId() throws IOException {
        int highestId = 0;
        for (Event event : findAll()) {
            highestId = Math.max(highestId, parseEventId(event.getEventId()));
        }

        if (highestId == Integer.MAX_VALUE) {
            throw new IOException("No further event IDs are available");
        }
        return String.format(Locale.ROOT, "E%03d", highestId + 1);
    }

    private String[] toRow(Event event) throws IOException {
        if (event.getDate() == null) {
            throw new IOException("Event date cannot be null");
        }
        if (event.getStartTime() == null) {
            throw new IOException("Event start time cannot be null");
        }
        if (event.getCapacity() <= 0) {
            throw new IOException("Event capacity must be greater than zero: " + event.getCapacity());
        }
        return new String[] {
                event.getEventId(),
                event.getTitle(),
                event.getDescription(),
                event.getDate().toString(),
                event.getStartTime().toString(),
                event.getVenue(),
                Integer.toString(event.getCapacity()),
                event.getOrganizerId()
        };
    }

    private Event toEvent(String[] row) throws IOException {
        if (row.length != 8) {
            throw new IOException("Invalid event record: expected 8 fields but found " + row.length);
        }

        parseEventId(row[0]);

        LocalDate date;
        try {
            date = LocalDate.parse(row[3]);
        } catch (DateTimeParseException exception) {
            throw new IOException("Invalid event date: " + row[3], exception);
        }

        LocalTime startTime;
        try {
            startTime = LocalTime.parse(row[4]);
        } catch (DateTimeParseException exception) {
            throw new IOException("Invalid event start time: " + row[4], exception);
        }

        int capacity;
        try {
            capacity = Integer.parseInt(row[6]);
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid event capacity: " + row[6], exception);
        }
        if (capacity <= 0) {
            throw new IOException("Event capacity must be greater than zero: " + capacity);
        }

        return new Event(row[0], row[1], row[2], date, startTime, row[5], capacity, row[7]);
    }

    private int parseEventId(String eventId) throws IOException {
        if (eventId == null || !eventId.matches("E[0-9]+")) {
            throw new IOException("Invalid event ID: " + eventId);
        }

        try {
            int idNumber = Integer.parseInt(eventId.substring(1));
            if (idNumber == 0) {
                throw new IOException("Invalid event ID: " + eventId);
            }
            return idNumber;
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid event ID: " + eventId, exception);
        }
    }
}
