package com.campusconnect.model;

public class Registration {
    private final String registrationId;
    private final String studentId;
    private final String eventId;

    public Registration(String registrationId, String studentId, String eventId) {
        this.registrationId = registrationId;
        this.studentId = studentId;
        this.eventId = eventId;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getEventId() {
        return eventId;
    }
}
