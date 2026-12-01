package com.campusconnect.repository;

import com.campusconnect.model.Registration;
import com.campusconnect.util.CsvFileHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class RegistrationRepository {
    private static final String FILE_PATH = "data/registrations.csv";

    public void save(Registration registration) throws IOException {
        parseRegistrationId(registration.getRegistrationId());
        if (findById(registration.getRegistrationId()) != null) {
            throw new IOException("Registration ID already exists: " + registration.getRegistrationId());
        }
        CsvFileHandler.appendRow(FILE_PATH, toRow(registration));
    }

    public Registration findById(String registrationId) throws IOException {
        for (Registration registration : findAll()) {
            if (Objects.equals(registration.getRegistrationId(), registrationId)) {
                return registration;
            }
        }
        return null;
    }

    public List<Registration> findAll() throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<Registration> registrations = new ArrayList<>();
        for (String[] row : CsvFileHandler.readAll(FILE_PATH)) {
            registrations.add(toRegistration(row));
        }
        return registrations;
    }

    public List<Registration> findByStudentId(String studentId) throws IOException {
        List<Registration> studentRegistrations = new ArrayList<>();
        for (Registration registration : findAll()) {
            if (Objects.equals(registration.getStudentId(), studentId)) {
                studentRegistrations.add(registration);
            }
        }
        return studentRegistrations;
    }

    public List<Registration> findByEventId(String eventId) throws IOException {
        List<Registration> eventRegistrations = new ArrayList<>();
        for (Registration registration : findAll()) {
            if (Objects.equals(registration.getEventId(), eventId)) {
                eventRegistrations.add(registration);
            }
        }
        return eventRegistrations;
    }

    public Registration findByStudentAndEvent(String studentId, String eventId) throws IOException {
        for (Registration registration : findAll()) {
            if (Objects.equals(registration.getStudentId(), studentId)
                    && Objects.equals(registration.getEventId(), eventId)) {
                return registration;
            }
        }
        return null;
    }

    public void delete(String registrationId) throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<String[]> rows = CsvFileHandler.readAll(FILE_PATH);
        List<String[]> remainingRows = new ArrayList<>();
        boolean found = false;

        for (String[] row : rows) {
            Registration registration = toRegistration(row);
            if (Objects.equals(registration.getRegistrationId(), registrationId)) {
                found = true;
            } else {
                remainingRows.add(row);
            }
        }

        if (!found) {
            throw new IOException("Registration not found: " + registrationId);
        }
        CsvFileHandler.writeAll(FILE_PATH, remainingRows);
    }

    public void deleteByEventId(String eventId) throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<String[]> rows = CsvFileHandler.readAll(FILE_PATH);
        List<String[]> remainingRows = new ArrayList<>();

        for (String[] row : rows) {
            Registration registration = toRegistration(row);
            if (!Objects.equals(registration.getEventId(), eventId)) {
                remainingRows.add(row);
            }
        }

        CsvFileHandler.writeAll(FILE_PATH, remainingRows);
    }

    public String generateNextId() throws IOException {
        int highestId = 0;
        for (Registration registration : findAll()) {
            highestId = Math.max(highestId, parseRegistrationId(registration.getRegistrationId()));
        }

        if (highestId == Integer.MAX_VALUE) {
            throw new IOException("No further registration IDs are available");
        }
        return String.format(Locale.ROOT, "R%03d", highestId + 1);
    }

    private String[] toRow(Registration registration) {
        return new String[] {
                registration.getRegistrationId(),
                registration.getStudentId(),
                registration.getEventId()
        };
    }

    private Registration toRegistration(String[] row) throws IOException {
        if (row.length != 3) {
            throw new IOException("Invalid registration record: expected 3 fields but found " + row.length);
        }
        parseRegistrationId(row[0]);
        return new Registration(row[0], row[1], row[2]);
    }

    private int parseRegistrationId(String registrationId) throws IOException {
        if (registrationId == null || !registrationId.matches("R[0-9]+")) {
            throw new IOException("Invalid registration ID: " + registrationId);
        }

        try {
            int idNumber = Integer.parseInt(registrationId.substring(1));
            if (idNumber == 0) {
                throw new IOException("Invalid registration ID: " + registrationId);
            }
            return idNumber;
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid registration ID: " + registrationId, exception);
        }
    }
}
