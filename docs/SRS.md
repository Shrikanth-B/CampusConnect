# CampusConnect
## Software Requirements Specification

## 1. Introduction

CampusConnect is a college-level Java desktop application for college event
and student activity management. Students can discover and register for
events, while student organizers can create and manage their own events.

### 1.1 Purpose

This document defines the functional and non-functional requirements,
constraints, architecture, and data storage approach for CampusConnect. It is
intended to guide the design and implementation of the project.

### 1.2 Scope

CampusConnect will provide separate authentication flows for students and
organizers. Students can browse upcoming events, view event details, manage
their registrations, and cancel registrations before an event starts.
Organizers can create events, manage only events they own, and view the
students registered for their events.

The application will use Java Swing for its desktop GUI and CSV files for local
persistence. It will not use a database, JavaFX, or Spring Boot.

## 2. Overall description

CampusConnect is a single desktop application with role-specific screens and
actions. The application is organized into views, services, repositories,
models, and utilities. Views call services, services use repositories, and
repositories access CSV files. Model classes are shared across these layers.

### 2.1 User classes and characteristics

#### Student

A student can register and log in using a name, USN, email, and password. After
logging in, a student can browse upcoming events, view event details, register
for events, see their own registrations, and cancel their own registrations
before the event starts.

#### Organizer

An organizer can register and log in using a name, club name, email, and
password. After logging in, an organizer can create events, view and manage
only their own events, and view the students registered for those events.
Organizers cannot edit an event after it has started.

## 3. Functional requirements

### 3.1 Authentication and accounts

- **FR-01:** The system shall provide separate authentication screens for
  students and organizers.
- **FR-02:** The system shall allow a student to register with a name, USN,
  email, and password.
- **FR-03:** The system shall allow an organizer to register with a name, club
  name, email, and password.
- **FR-04:** The system shall allow students and organizers to log in.
- **FR-05:** The system shall not allow duplicate email addresses among
  accounts of the same role.
- **FR-06:** The same email address may be used for one student account and
  one organizer account.
- **FR-07:** The system shall assign student IDs in the format `S001`,
  `S002`, and so on.
- **FR-08:** The system shall assign organizer IDs in the format `O001`,
  `O002`, and so on.

### 3.2 Event browsing and registration by students

- **FR-09:** The system shall show students the upcoming events.
- **FR-10:** The system shall allow students to view event details.
- **FR-11:** The system shall allow a student to register for an event if the
  event has not started, has available capacity, and the student is not
  already registered for it.
- **FR-12:** The system shall allow a student to view their personal
  registrations.
- **FR-13:** The system shall allow a student to cancel only their own
  registration, and only before the event starts.
- **FR-14:** The system shall hide past events from the students' upcoming
  event list.

### 3.3 Event management by organizers

- **FR-15:** The system shall allow an organizer to create an event with a
  title, description, date, starting time, venue, capacity, and organizer ID.
- **FR-16:** The system shall automatically assign event IDs in the format
  `E001`, `E002`, and so on.
- **FR-17:** The system shall allow an organizer to view and manage only the
  events associated with that organizer's ID.
- **FR-18:** The system shall allow an organizer to edit and delete their own
  events.
- **FR-19:** The system shall prevent an organizer from editing an event once
  it has started.
- **FR-20:** The system shall prevent an organizer from reducing event
  capacity below the current number of registrations.
- **FR-21:** The system shall allow an organizer to view the students
  registered for their own events. This list shall be shown as a popup from
  the Organizer Dashboard.
- **FR-22:** The system shall keep past events stored and visible to their
  organizer.
- **FR-23:** When an event is deleted, the system shall also delete its
  associated registrations.

## 4. Non-functional requirements

- **NFR-01:** The application shall be a desktop application with a GUI
  implemented using Java Swing.
- **NFR-02:** The implementation shall be understandable and maintainable at
  a level appropriate for a second-year B.E. CSE project.
- **NFR-03:** The application shall use local CSV files for persistence and
  shall not require a database.
- **NFR-04:** The project shall use Maven for project management.

## 5. System constraints

- The application shall be implemented in Java.
- The GUI shall use Java Swing; JavaFX shall not be used.
- Maven shall be used for project management.
- CSV files shall be used for local persistence; no database shall be used.
- Spring Boot shall not be used.
- The architecture shall not include a separate Controller layer.
- The implementation shall remain suitable for a college-level project.

## 6. Business rules

- **BR-01:** Each event shall have a maximum capacity.
- **BR-02:** A student shall not register more than once for the same event.
- **BR-03:** Registration shall be blocked when an event is full.
- **BR-04:** A student may cancel a registration only before the event starts.
- **BR-05:** Students shall not be able to register once the event's starting
  date and time have been reached.
- **BR-06:** Available seats shall be calculated as event capacity minus
  active registrations. The Event class shall not store a separate
  registration count.
- **BR-07:** An organizer may manage only events associated with their
  organizer ID.
- **BR-08:** An organizer shall not be able to edit an event after it has
  started.
- **BR-09:** Event capacity shall not be reduced below its current registration
  count.
- **BR-10:** Past events shall be hidden from students' upcoming event list,
  but retained and visible to their organizer.
- **BR-11:** Deleting an event shall also delete its associated registrations.
- **BR-12:** An email address may be used by at most one account per role, but
  may be shared between one student account and one organizer account.

## 7. Technology stack

- **Programming language:** Java
- **GUI:** Java Swing
- **Build and project management:** Apache Maven
- **Persistence:** Local CSV files
- **Database:** None

JavaFX and Spring Boot are not part of the technology stack.

## 8. System architecture

The application shall follow this flow:

```text
View → Service → Repository → CSV files
```

- **View:** Java Swing screens that display information and accept user
  actions.
- **Service:** Application rules, validation, and coordination of operations.
- **Repository:** Reading and writing application data through CSV files.
- **Model:** Data classes shared across the layers.
- **Util:** Shared CSV file handling and validation utilities.

No separate Controller layer is planned.

### 8.1 Planned model classes

- `User` (abstract)
- `Student` extends `User`
- `Organizer` extends `User`
- `Event`
- `Registration`

### 8.2 Planned service classes

- `AuthService`
- `EventService`
- `RegistrationService`

### 8.3 Planned repository classes

- `StudentRepository`
- `OrganizerRepository`
- `EventRepository`
- `RegistrationRepository`

### 8.4 Planned utility classes

- `CsvFileHandler`
- `ValidationUtil`

### 8.5 GUI screens

1. Welcome Screen
2. Student Authentication
3. Organizer Authentication
4. Student Dashboard, with Upcoming Events and My Registrations tabs
5. Organizer Dashboard, with an event list and action buttons
6. Event Details
7. Event Form, shared for creating and editing events

The registered-students list shall appear as a popup opened from the Organizer
Dashboard.

## 9. Data storage description

The application shall store data locally in these CSV files:

- `students.csv` — student account data, including student ID, name, USN,
  email, and password.
- `organizers.csv` — organizer account data, including organizer ID, name,
  club name, email, and password.
- `events.csv` — event data, including event ID, title, description, date,
  starting time, venue, capacity, and organizer ID.
- `registrations.csv` — registration data, including registration ID,
  student ID, and event ID.

Repositories shall access these files through the CSV file handling utility.
Available seats shall be derived from event capacity and active registrations;
a separate registration count shall not be stored in the `Event` model.
Deleting an event shall remove its associated registration records.
