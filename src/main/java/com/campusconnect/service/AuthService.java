package com.campusconnect.service;

import com.campusconnect.model.Organizer;
import com.campusconnect.model.Student;
import com.campusconnect.repository.OrganizerRepository;
import com.campusconnect.repository.StudentRepository;
import com.campusconnect.util.ValidationUtil;

import java.io.IOException;

/**
 * Prototype authentication service. Passwords are stored as plain text in CSV files.
 */
public class AuthService {
    private final StudentRepository studentRepository = new StudentRepository();
    private final OrganizerRepository organizerRepository = new OrganizerRepository();

    public Student registerStudent(String name, String usn, String email, String password) throws IOException {
        if (!ValidationUtil.isNotEmpty(name)) {
            throw new IllegalArgumentException("Student name must not be empty");
        }
        if (!ValidationUtil.isNotEmpty(usn)) {
            throw new IllegalArgumentException("USN must not be empty");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Email format is invalid");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must contain at least 6 characters");
        }
        if (studentRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("A student account with this email already exists");
        }

        Student student = new Student(
                studentRepository.generateNextId(), name, email, password, usn);
        studentRepository.save(student);
        return student;
    }

    public Organizer registerOrganizer(String name, String clubName, String email, String password)
            throws IOException {
        if (!ValidationUtil.isNotEmpty(name)) {
            throw new IllegalArgumentException("Organizer name must not be empty");
        }
        if (!ValidationUtil.isNotEmpty(clubName)) {
            throw new IllegalArgumentException("Club name must not be empty");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Email format is invalid");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must contain at least 6 characters");
        }
        if (organizerRepository.findByEmail(email) != null) {
            throw new IllegalArgumentException("An organizer account with this email already exists");
        }

        Organizer organizer = new Organizer(
                organizerRepository.generateNextId(), name, email, password, clubName);
        organizerRepository.save(organizer);
        return organizer;
    }

    public Student loginStudent(String email, String password) throws IOException {
        Student student = studentRepository.findByEmail(email);
        if (student != null && password != null && password.equals(student.getPassword())) {
            return student;
        }
        return null;
    }

    public Organizer loginOrganizer(String email, String password) throws IOException {
        Organizer organizer = organizerRepository.findByEmail(email);
        if (organizer != null && password != null && password.equals(organizer.getPassword())) {
            return organizer;
        }
        return null;
    }
}
