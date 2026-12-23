# Campus Events

A Java console application for managing campus events, registration, waitlists and attendance. It runs a scripted demo with six events and five participants. All data lives in memory and resets on each run.

**CSE336s · Software Design Patterns · Fall 2026**  
Scenario B — Campus Event Management | Team ID — unassigned

[Run the demo](#run-the-demo) · [Follow the 16 steps](#demo-walkthrough) · [Explore the patterns](#six-design-patterns) · [Open the report](docs/CampusEvents_Report.pdf) · [Download the slides](docs/CampusEvents_Design_Patterns.pptx)

## Run the demo

Install **JDK 17 or newer**. Open the project folder in NetBeans and choose **Run Project** (F6), or use one of the terminal options below. The main class is [`campusevents.Main`](src/campusevents/Main.java).

If you need a local copy, clone the repository first.

```sh
git clone https://github.com/johnhany11/Campus-Events.git
cd Campus-Events
```

### Maven

Run the demo from the folder containing [`pom.xml`](pom.xml).

```sh
mvn compile exec:java
```

To run the checks and build a standalone JAR, use the following commands.

```sh
mvn clean package
java -jar target/CampusEvents.jar
```

### NetBeans and Ant

The [NetBeans project](nbproject/project.xml) uses [`build.xml`](build.xml). With Ant 1.10 or newer, run `ant run` for the demo. To run the checks and build the JAR, use `ant clean build`, then `java -jar dist/CampusEvents.jar`.

### JDK only

The application uses only the Java standard library. To compile and run it directly, use these commands from the repository root.

```sh
javac -encoding UTF-8 -d out -sourcepath src src/campusevents/Main.java test/ProjectChecks.java
java -cp out campusevents.Main
```

### What to expect

The demo takes no input. Some steps deliberately trigger `Error:` messages to show how the system handles invalid requests. Each successful change produces a participant notice and a numbered audit entry. The run ends with a summary of all six events.

### Run the checks

Run `mvn test` or `ant test` to execute [ProjectChecks](test/ProjectChecks.java). If you compiled with `javac`, run `java -cp out ProjectChecks`.

The expected result is **38/38 checks passed**. The checks cover state transitions, waitlist order, attendance, capacity changes, eligibility, cancellation and event validation.

## Who gets the next seat?

Compare steps **5** and **7**. Both events are full when someone cancels. Each event supplies its own [priority policy](src/campusevents/model/policy/PriorityPolicy.java) to the [waitlist](src/campusevents/model/Waitlist.java).

| Event | Waiting in arrival order | Policy | Who gets the seat? |
| --- | --- | --- | --- |
| AI Workshop (E1) | Nour, Dr. Hany | Staff first | Dr. Hany is the first staff member in line. |
| Career Fair (E2) | Omar, Dr. Hany | First in, first out (FIFO) | Omar joined the queue first. |

Follow the `CANCELLED` and `PROMOTED` audit entries. [`RegistrationService`](src/campusevents/model/RegistrationService.java) releases the seat, asks the waitlist for the next registration and confirms that same record. The event returns to `FULL` in both cases.

## Six design patterns

[![Simplified UML showing the controller, commands, facade, services, states, policies and observers](docs/CampusEvents_UML_Simplified.png)](docs/CampusEvents_UML_Simplified.pdf)

[Open the simplified UML as a PDF](docs/CampusEvents_UML_Simplified.pdf) · [Inspect the detailed class diagram](docs/CampusEvents_UML.png)

| Pattern | How the classes work together | Demo steps |
| --- | --- | --- |
| MVC | [`EventController`](src/campusevents/controller/EventController.java) handles requests, the [model](src/campusevents/model) owns the data and rules, and [`ConsoleView`](src/campusevents/view/ConsoleView.java) displays results and errors. | 1, 16 |
| State | [`Event`](src/campusevents/model/Event.java) delegates registration to `OpenState`, `FullState` or `ClosedState`. The state determines whether a request gets a seat, joins a queue or fails. | 2–3, 8, 14–15 |
| Strategy | [`PriorityPolicy`](src/campusevents/model/policy/PriorityPolicy.java) selects the next person. [`EligibilityPolicy`](src/campusevents/model/policy/EligibilityPolicy.java) lets the service check audience restrictions and the three-registration limit. | 5, 7, 9, 13 |
| Observer | [`EventPublisher`](src/campusevents/model/observer/EventPublisher.java) sends each `EventChange` to `ParticipantNotifier` and `AuditLog`. The two observers produce separate console messages. | 1, 5, 7, 15 |
| Command | [`CommandInvoker`](src/campusevents/controller/CommandInvoker.java) runs `RegisterCommand`, `CancelCommand` and `AttendanceCommand`. Only successful commands enter the undo history. | 10, 12 |
| Facade | [`CampusEventFacade`](src/campusevents/model/CampusEventFacade.java) connects the participant, event and registration services. Increasing capacity through the facade also triggers waitlist promotion when people are waiting. | 1, 14–15 |

## Demo walkthrough

The steps follow [`Main.java`](src/campusevents/Main.java) in execution order.

| Step | Action and expected result |
| --- | --- |
| 1 | Add four students and one staff member. Create six events, reject a blank title and list the events. |
| 2 | Sara and Omar take both AI Workshop seats. E1 changes from `OPEN` to `FULL`. |
| 3 | Nour and then Dr. Hany join the E1 waitlist. |
| 4 | Sara tries to register again. The service rejects the duplicate. |
| 5 | Sara cancels. Staff priority gives Dr. Hany the seat. The controller searches for titles containing “AI”. |
| 6 | Mona takes the only Career Fair seat. Omar and then Dr. Hany join the E2 waitlist. |
| 7 | Mona cancels. FIFO gives Omar the seat. |
| 8 | Sara fills Robotics Talk (E3). Mona cannot join because E3 has no waitlist. |
| 9 | The staff-only Faculty Meeting (E6) rejects Sara and accepts Dr. Hany. |
| 10 | Mark Dr. Hany present at E1. Reject attendance for waitlisted Nour, undo Dr. Hany’s check-in and mark him present again. |
| 11 | Reject Mona’s cancellation because she has no E1 registration. |
| 12 | Register Mona for Open Lab 1 (E4), then undo the registration. |
| 13 | Omar takes his third active registration at E4. The limit blocks a fourth at Open Lab 2 (E5). |
| 14 | Increase E3 capacity from one to two. Nour takes the new seat. |
| 15 | Close E1 and clear its waitlist. Reject a new registration and a second attempt to close it. |
| 16 | Print all six events with their final states, available seats and waitlist counts. |

Two rules matter when interpreting the output. A waitlisted registration counts toward the limit of three until it is cancelled or cleared. Undoing a cancellation submits a fresh registration request, so a participant may rejoin the waitlist if someone else has already taken the seat.

## Team and project materials

| Team member | Student ID | Contribution |
| --- | --- | --- |
| Mina Faleh Aziz | 2301028 | Event management and State |
| Rahma Yosry Mohamed | 2300976 | Participants, eligibility and priority strategies |
| John Hany Hanna | 2300282 | Registration logic, attendance, waitlist promotion and Facade |
| Fatma Wael Taher | 2300974 | Observer notifications and audit logging |
| Shahinda Gamal | 2301029 | MVC, Command and the console demo |

[Design report (PDF)](docs/CampusEvents_Report.pdf) · [Editable report (Word)](docs/CampusEvents_Report.docx) · [Presentation (PowerPoint)](docs/CampusEvents_Design_Patterns.pptx) · [Integration notes](CHANGES.md)
