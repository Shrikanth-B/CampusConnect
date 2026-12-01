package com.campusconnect.service;

import com.campusconnect.model.Event;
import com.campusconnect.model.Registration;
import com.campusconnect.model.Student;
import com.campusconnect.repository.EventRepository;
import com.campusconnect.repository.OrganizerRepository;
import com.campusconnect.repository.RegistrationRepository;
import com.campusconnect.repository.StudentRepository;
import com.campusconnect.util.ValidationUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class RegistrationService {
    private final RegistrationRepository registrationRepository = new RegistrationRepository();
    private final StudentRepository studentRepository = new StudentRepository();
    private final EventRepository eventRepository = new EventRepository();
    private final OrganizerRepository organizerRepository = new OrganizerRepository();

    public Registration registerStudent(String studentId, String eventId) throws IOException {
        requireStudent(studentId);
        Event event = requireEvent(eventId);

        if (!event.isUpcoming()) {
            throw new IllegalArgumentException("Registration is closed because the event has started");
        }
        if (registrationRepository.findByStudentAndEvent(studentId, eventId) != null) {
            throw new IllegalArgumentException("Student is already registered for this event");
        }

        int registeredCount = registrationRepository.findByEventId(eventId).size();
        if (registeredCount >= event.getCapacity()) {
            throw new IllegalArgumentException("Event capacity is full");
        }

        Registration registration = new Registration(
                registrationRepository.generateNextId(), studentId, eventId);
        registrationRepository.save(registration);
        return registration;
    }

    public void cancelRegistration(String studentId, String eventId) throws IOException {
        requireStudent(studentId);
        Event event = requireEvent(eventId);
        Registration registration =
                registrationRepository.findByStudentAndEvent(studentId, eventId);
        if (registration == null) {
            throw new IllegalArgumentException(
                    "Registration not found for student " + studentId + " and event " + eventId);
        }
        if (!event.isUpcoming()) {
            throw new IllegalArgumentException("Registration cannot be cancelled after the event starts");
        }

        registrationRepository.delete(registration.getRegistrationId());
    }

    public List<Registration> getStudentRegistrations(String studentId) throws IOException {
        requireStudent(studentId);
        return registrationRepository.findByStudentId(studentId);
    }

    public List<Registration> getEventRegistrations(String organizerId, String eventId) throws IOException {
        if (!ValidationUtil.isNotEmpty(organizerId)) {
            throw new IllegalArgumentException("Organizer ID must not be empty");
        }
        if (organizerRepository.findById(organizerId) == null) {
            throw new IllegalArgumentException("Organizer not found: " + organizerId);
        }

        Event event = requireEvent(eventId);
        if (!Objects.equals(event.getOrganizerId(), organizerId)) {
            throw new IllegalArgumentException("Organizer does not own this event");
        }
        return registrationRepository.findByEventId(eventId);
    }

    public List<Student> getRegisteredStudents(String organizerId, String eventId) throws IOException {
        Event event = requireEvent(eventId);
        if (!ValidationUtil.isNotEmpty(organizerId)
                || !Objects.equals(event.getOrganizerId(), organizerId)) {
            throw new IllegalArgumentException("Organizer does not own this event");
        }
        if (organizerRepository.findById(organizerId) == null) {
            throw new IllegalArgumentException("Organizer not found: " + organizerId);
        }

        List<Student> students = new ArrayList<>();
        for (Registration registration : registrationRepository.findByEventId(eventId)) {
            Student student = studentRepository.findById(registration.getStudentId());
            if (student == null) {
                throw new IOException(
                        "Student record not found for registration: " + registration.getStudentId());
            }
            students.add(student);
        }
        return students;
    }

    public int getAvailableSeats(String eventId) throws IOException {
        Event event = requireEvent(eventId);
        int registeredCount = registrationRepository.findByEventId(eventId).size();
        return event.getAvailableSeats(registeredCount);
    }

    private Student requireStudent(String studentId) throws IOException {
        if (!ValidationUtil.isNotEmpty(studentId)) {
            throw new IllegalArgumentException("Student ID must not be empty");
        }
        Student student = studentRepository.findById(studentId);
        if (student == null) {
            throw new IllegalArgumentException("Student not found: " + studentId);
        }
        return student;
    }

    private Event requireEvent(String eventId) throws IOException {
        if (!ValidationUtil.isNotEmpty(eventId)) {
            throw new IllegalArgumentException("Event ID must not be empty");
        }
        Event event = eventRepository.findById(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }
        return event;
    }
}
