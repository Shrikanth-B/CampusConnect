package com.campusconnect.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Event {
    private String eventId;
    private String title;
    private String description;
    private LocalDate date;
    private LocalTime startTime;
    private String venue;
    private int capacity;
    private String organizerId;

    public Event(String eventId, String title, String description, LocalDate date,
                 LocalTime startTime, String venue, int capacity, String organizerId) {
        this.eventId = eventId;
        this.title = title;
        this.description = description;
        this.date = date;
        this.startTime = startTime;
        this.venue = venue;
        this.capacity = capacity;
        this.organizerId = organizerId;
    }

    public String getEventId() {
        return eventId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(String organizerId) {
        this.organizerId = organizerId;
    }

    public boolean isUpcoming() {
        if (date == null || startTime == null) {
            throw new IllegalStateException("Event date and start time must be set");
        }
        return LocalDateTime.of(date, startTime).isAfter(LocalDateTime.now());
    }

    public int getAvailableSeats(int registeredCount) {
        return capacity - registeredCount;
    }
}
