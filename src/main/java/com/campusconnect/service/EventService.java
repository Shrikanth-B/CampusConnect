package com.campusconnect.service;

import com.campusconnect.model.Event;
import com.campusconnect.model.Organizer;
import com.campusconnect.repository.EventRepository;
import com.campusconnect.repository.OrganizerRepository;
import com.campusconnect.repository.RegistrationRepository;
import com.campusconnect.util.ValidationUtil;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class EventService {
    private final EventRepository eventRepository = new EventRepository();
    private final OrganizerRepository organizerRepository = new OrganizerRepository();
    private final RegistrationRepository registrationRepository = new RegistrationRepository();

    public List<Event> getOrganizerEvents(String organizerId) throws IOException {
        requireOrganizer(organizerId);
        return eventRepository.findByOrganizerId(organizerId);
    }

    public List<Event> getUpcomingEvents() throws IOException {
        List<Event> upcomingEvents = new ArrayList<>();
        for (Event event : eventRepository.findAll()) {
            if (event.isUpcoming()) {
                upcomingEvents.add(event);
            }
        }
        return upcomingEvents;
    }

    public Event findEventById(String eventId) throws IOException {
        if (!ValidationUtil.isNotEmpty(eventId)) {
            throw new IllegalArgumentException("Event ID must not be empty");
        }
        Event event = eventRepository.findById(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }
        return event;
    }

    public Event createEvent(String organizerId, String title, String description, LocalDate date,
                             LocalTime startTime, String venue, int capacity) throws IOException {
        validateEventFields(title, description, date, startTime, venue, capacity);
        requireOrganizer(organizerId);

        Event event = new Event(
                eventRepository.generateNextId(), title, description, date, startTime, venue, capacity, organizerId);
        eventRepository.save(event);
        return event;
    }

    public void updateEvent(String organizerId, Event updatedEvent) throws IOException {
        if (updatedEvent == null) {
            throw new IllegalArgumentException("Updated event must not be null");
        }

        Event existingEvent = eventRepository.findById(updatedEvent.getEventId());
        if (existingEvent == null) {
            throw new IllegalArgumentException("Event not found: " + updatedEvent.getEventId());
        }
        requireOrganizer(organizerId);
        if (!Objects.equals(existingEvent.getOrganizerId(), organizerId)) {
            throw new IllegalStateException("Organizer does not own this event");
        }
        if (!existingEvent.isUpcoming()) {
            throw new IllegalStateException("An event cannot be edited after it has started");
        }

        validateEventFields(
                updatedEvent.getTitle(),
                updatedEvent.getDescription(),
                updatedEvent.getDate(),
                updatedEvent.getStartTime(),
                updatedEvent.getVenue(),
                updatedEvent.getCapacity());

        int registrationCount = registrationRepository.findByEventId(existingEvent.getEventId()).size();
        if (updatedEvent.getCapacity() < registrationCount) {
            throw new IllegalStateException("Capacity cannot be lower than the current registration count");
        }

        Event eventToSave = new Event(
                existingEvent.getEventId(),
                updatedEvent.getTitle(),
                updatedEvent.getDescription(),
                updatedEvent.getDate(),
                updatedEvent.getStartTime(),
                updatedEvent.getVenue(),
                updatedEvent.getCapacity(),
                existingEvent.getOrganizerId());
        eventRepository.update(eventToSave);
    }

    public void deleteEvent(String organizerId, String eventId) throws IOException {
        Event event = eventRepository.findById(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found: " + eventId);
        }
        requireOrganizer(organizerId);
        if (!Objects.equals(event.getOrganizerId(), organizerId)) {
            throw new IllegalStateException("Organizer does not own this event");
        }

        eventRepository.delete(eventId);
        registrationRepository.deleteByEventId(eventId);
    }

    private void validateEventFields(String title, String description, LocalDate date,
                                     LocalTime startTime, String venue, int capacity) {
        if (!ValidationUtil.isNotEmpty(title)) {
            throw new IllegalArgumentException("Event title must not be empty");
        }
        if (!ValidationUtil.isNotEmpty(description)) {
            throw new IllegalArgumentException("Event description must not be empty");
        }
        if (!ValidationUtil.isValidDateTime(date, startTime)) {
            throw new IllegalArgumentException("Event date and start time must be in the future");
        }
        if (!ValidationUtil.isNotEmpty(venue)) {
            throw new IllegalArgumentException("Event venue must not be empty");
        }
        if (!ValidationUtil.isValidCapacity(capacity)) {
            throw new IllegalArgumentException("Event capacity must be greater than zero");
        }
    }

    private void requireOrganizer(String organizerId) throws IOException {
        if (!ValidationUtil.isNotEmpty(organizerId)) {
            throw new IllegalArgumentException("Organizer ID must not be empty");
        }
        Organizer organizer = organizerRepository.findById(organizerId);
        if (organizer == null) {
            throw new IllegalArgumentException("Organizer not found: " + organizerId);
        }
    }
}
