package com.campusconnect.repository;

import com.campusconnect.model.Organizer;
import com.campusconnect.util.CsvFileHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class OrganizerRepository {
    private static final String FILE_PATH = "data/organizers.csv";

    public void save(Organizer organizer) throws IOException {
        parseOrganizerId(organizer.getUserId());
        if (findById(organizer.getUserId()) != null) {
            throw new IOException("Organizer ID already exists: " + organizer.getUserId());
        }
        CsvFileHandler.appendRow(FILE_PATH, toRow(organizer));
    }

    public Organizer findById(String userId) throws IOException {
        for (Organizer organizer : findAll()) {
            if (Objects.equals(organizer.getUserId(), userId)) {
                return organizer;
            }
        }
        return null;
    }

    public Organizer findByEmail(String email) throws IOException {
        for (Organizer organizer : findAll()) {
            if (email != null && organizer.getEmail() != null
                    && organizer.getEmail().equalsIgnoreCase(email)) {
                return organizer;
            }
        }
        return null;
    }

    public List<Organizer> findAll() throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<Organizer> organizers = new ArrayList<>();
        for (String[] row : CsvFileHandler.readAll(FILE_PATH)) {
            organizers.add(toOrganizer(row));
        }
        return organizers;
    }

    public void update(Organizer organizer) throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<String[]> rows = CsvFileHandler.readAll(FILE_PATH);
        boolean found = false;

        for (int i = 0; i < rows.size(); i++) {
            Organizer existingOrganizer = toOrganizer(rows.get(i));
            if (Objects.equals(existingOrganizer.getUserId(), organizer.getUserId())) {
                rows.set(i, toRow(organizer));
                found = true;
                break;
            }
        }

        if (!found) {
            throw new IOException("Organizer not found: " + organizer.getUserId());
        }
        CsvFileHandler.writeAll(FILE_PATH, rows);
    }

    public void delete(String userId) throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<String[]> rows = CsvFileHandler.readAll(FILE_PATH);
        List<String[]> remainingRows = new ArrayList<>();
        boolean found = false;

        for (String[] row : rows) {
            Organizer organizer = toOrganizer(row);
            if (Objects.equals(organizer.getUserId(), userId)) {
                found = true;
            } else {
                remainingRows.add(row);
            }
        }

        if (!found) {
            throw new IOException("Organizer not found: " + userId);
        }
        CsvFileHandler.writeAll(FILE_PATH, remainingRows);
    }

    public String generateNextId() throws IOException {
        int highestId = 0;
        for (Organizer organizer : findAll()) {
            highestId = Math.max(highestId, parseOrganizerId(organizer.getUserId()));
        }

        if (highestId == Integer.MAX_VALUE) {
            throw new IOException("No further organizer IDs are available");
        }
        return String.format(Locale.ROOT, "O%03d", highestId + 1);
    }

    private String[] toRow(Organizer organizer) {
        return new String[] {
                organizer.getUserId(),
                organizer.getName(),
                organizer.getEmail(),
                organizer.getPassword(),
                organizer.getClubName()
        };
    }

    private Organizer toOrganizer(String[] row) throws IOException {
        if (row.length != 5) {
            throw new IOException("Invalid organizer record: expected 5 fields but found " + row.length);
        }
        parseOrganizerId(row[0]);
        return new Organizer(row[0], row[1], row[2], row[3], row[4]);
    }

    private int parseOrganizerId(String userId) throws IOException {
        if (userId == null || !userId.matches("O[0-9]+")) {
            throw new IOException("Invalid organizer ID: " + userId);
        }

        try {
            int idNumber = Integer.parseInt(userId.substring(1));
            if (idNumber == 0) {
                throw new IOException("Invalid organizer ID: " + userId);
            }
            return idNumber;
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid organizer ID: " + userId, exception);
        }
    }
}
