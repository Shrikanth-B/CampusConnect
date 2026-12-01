# CampusConnect

CampusConnect is a Java Swing college event and student activity management
system. It provides separate workflows for students and organizers and stores
application data locally in CSV files.

## Project overview

Colleges and student clubs need a simple way to announce activities, manage
event capacity, and keep track of student registrations. CampusConnect
demonstrates these workflows in a desktop application without requiring a
database server.

### Objectives

- Provide distinct student and organizer account workflows.
- Let students find upcoming events and manage their registrations.
- Let organizers manage their own events and see who registered.
- Demonstrate a layered Java application using Swing and CSV persistence.

## Features

### Student

- Register and log in with name, USN, email, and password.
- Browse upcoming events and see available seats.
- View event details.
- Register for an event if it has not started, has capacity, and the student
  has not already registered.
- View personal registrations.
- Cancel a registration before the event starts.

### Organizer

- Register and log in with name, club name, email, and password.
- View events belonging to the logged-in organizer, including past events.
- Create events and edit events that have not started.
- Delete owned events and their associated registrations.
- View registered students' names, USNs, and email addresses.

## Technologies

- Java 25 (the Maven compiler target)
- Java Swing for the desktop user interface
- Apache Maven for build management
- CSV files for local persistence

The project has no database, JavaFX, Spring Boot, or external runtime library
dependencies.

## Architecture

The application follows:

```text
View → Service → Repository → CSV File Handler → CSV files
```

- **View** contains Swing frames and dialogs. Views call services rather than
  repositories.
- **Service** contains application rules and coordinates operations.
- **Repository** reads and writes models using the CSV utility.
- **CSV File Handler** handles UTF-8 CSV parsing, escaping, and file operations.
- **Model** contains the application data types.

## Project structure

```text
CampusConnect/
├── data/
│   ├── .gitkeep
│   └── (runtime CSV files; ignored by Git)
├── docs/
│   └── SRS.md
├── src/
│   ├── main/
│   │   ├── java/com/campusconnect/
│   │   │   ├── Main.java
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── util/
│   │   │   └── view/
│   │   └── resources/
│   └── test/
├── .gitignore
├── pom.xml
└── README.md
```

### Important classes

- `Main` starts the Swing application on the Event Dispatch Thread.
- `User` is the abstract base class for `Student` and `Organizer`.
- `Event` stores event details and calculates available seats from a supplied
  registration count.
- `Registration` links a student to an event.
- `AuthService` handles student and organizer registration and login.
- `EventService` validates event changes, enforces organizer ownership, and
  provides event listings.
- `RegistrationService` enforces event registration rules and returns
  registration and registered-student data.
- The repositories persist students, organizers, events, and registrations.
- `CsvFileHandler` parses and writes CSV data.
- The `view` package contains the welcome/authentication screens, student and
  organizer dashboards, and event details/form dialogs.

## Object-oriented concepts

- **Inheritance:** `Student` and `Organizer` extend the abstract `User` class;
  Swing screens extend `JFrame` or `JDialog`.
- **Encapsulation:** Model fields are private and accessed through methods such
  as `getUsn()` and `getCapacity()`.
- **Abstraction and separation of concerns:** Views call service operations
  such as `registerStudent()` and `createEvent()` without handling CSV parsing.
- **Polymorphism:** Table models override `isCellEditable()` so dashboard tables
  can display rows without allowing direct edits.

## CSV persistence

Repositories create and use these files under `data/` as needed:

| File | Stored data |
| --- | --- |
| `students.csv` | Student ID, name, email, password, and USN |
| `organizers.csv` | Organizer ID, name, email, password, and club name |
| `events.csv` | Event ID, title, description, date, start time, venue, capacity, and organizer ID |
| `registrations.csv` | Registration ID, student ID, and event ID |

Available seats are calculated from event capacity and current registrations;
the count is not stored in the `Event` model. CSV files are local runtime data
and are excluded from Git by `.gitignore`. Do not publish populated runtime
CSV files.

## Prerequisites

- JDK 25 or newer
- Apache Maven installed and available on `PATH`

Check the installed tools:

```shell
java -version
mvn -version
```

## Build and run

Run these commands from the project root:

```shell
mvn clean compile
java -cp target/classes com.campusconnect.Main
```

The application uses paths relative to its working directory. Run it from the
project root so runtime data is stored in the project's `data/` directory.

## Limitations and future improvements

- Passwords are currently stored as plain text in local CSV files. This is a
  college-project prototype and should not be used for real accounts.
- CSV files are local to the working copy; there is no shared or remote storage.
- Atomic CSV replacement protects individual file writes, but operations
  involving multiple files are not a single transaction.
- Registration capacity and duplicate checks are not one synchronized
  transaction, so simultaneous registration attempts could race.
- There are no automated test classes in `src/test` yet.
- Possible future work includes password hashing, automated tests, safer
  multi-file operations, backups, and packaged application distribution.

## Author

- **Name:** [Your Name]
- **Institution:** [Your College/Institution]
- **Course/Department:** [Your Course or Department]
- **Contact:** [Your Email Address]
