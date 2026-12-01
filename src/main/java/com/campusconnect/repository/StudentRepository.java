package com.campusconnect.repository;

import com.campusconnect.model.Student;
import com.campusconnect.util.CsvFileHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class StudentRepository {
    private static final String FILE_PATH = "data/students.csv";

    public void save(Student student) throws IOException {
        parseStudentId(student.getUserId());
        if (findById(student.getUserId()) != null) {
            throw new IOException("Student ID already exists: " + student.getUserId());
        }
        CsvFileHandler.appendRow(FILE_PATH, toRow(student));
    }

    public Student findById(String userId) throws IOException {
        for (Student student : findAll()) {
            if (Objects.equals(student.getUserId(), userId)) {
                return student;
            }
        }
        return null;
    }

    public Student findByEmail(String email) throws IOException {
        for (Student student : findAll()) {
            if (email != null && student.getEmail() != null
                    && student.getEmail().equalsIgnoreCase(email)) {
                return student;
            }
        }
        return null;
    }

    public List<Student> findAll() throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<Student> students = new ArrayList<>();
        for (String[] row : CsvFileHandler.readAll(FILE_PATH)) {
            students.add(toStudent(row));
        }
        return students;
    }

    public void update(Student student) throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<String[]> rows = CsvFileHandler.readAll(FILE_PATH);
        boolean found = false;

        for (int i = 0; i < rows.size(); i++) {
            Student existingStudent = toStudent(rows.get(i));
            if (Objects.equals(existingStudent.getUserId(), student.getUserId())) {
                rows.set(i, toRow(student));
                found = true;
                break;
            }
        }

        if (!found) {
            throw new IOException("Student not found: " + student.getUserId());
        }
        CsvFileHandler.writeAll(FILE_PATH, rows);
    }

    public void delete(String userId) throws IOException {
        CsvFileHandler.ensureFileExists(FILE_PATH);
        List<String[]> rows = CsvFileHandler.readAll(FILE_PATH);
        List<String[]> remainingRows = new ArrayList<>();
        boolean found = false;

        for (String[] row : rows) {
            Student student = toStudent(row);
            if (Objects.equals(student.getUserId(), userId)) {
                found = true;
            } else {
                remainingRows.add(row);
            }
        }

        if (!found) {
            throw new IOException("Student not found: " + userId);
        }
        CsvFileHandler.writeAll(FILE_PATH, remainingRows);
    }

    public String generateNextId() throws IOException {
        int highestId = 0;
        for (Student student : findAll()) {
            highestId = Math.max(highestId, parseStudentId(student.getUserId()));
        }

        if (highestId == Integer.MAX_VALUE) {
            throw new IOException("No further student IDs are available");
        }
        return String.format(Locale.ROOT, "S%03d", highestId + 1);
    }

    private String[] toRow(Student student) {
        return new String[] {
                student.getUserId(),
                student.getName(),
                student.getEmail(),
                student.getPassword(),
                student.getUsn()
        };
    }

    private Student toStudent(String[] row) throws IOException {
        if (row.length != 5) {
            throw new IOException("Invalid student record: expected 5 fields but found " + row.length);
        }
        parseStudentId(row[0]);
        return new Student(row[0], row[1], row[2], row[3], row[4]);
    }

    private int parseStudentId(String userId) throws IOException {
        if (userId == null || !userId.matches("S[0-9]+")) {
            throw new IOException("Invalid student ID: " + userId);
        }

        try {
            int idNumber = Integer.parseInt(userId.substring(1));
            if (idNumber == 0) {
                throw new IOException("Invalid student ID: " + userId);
            }
            return idNumber;
        } catch (NumberFormatException exception) {
            throw new IOException("Invalid student ID: " + userId, exception);
        }
    }
}
