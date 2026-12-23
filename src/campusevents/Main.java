package campusevents;

import campusevents.controller.CommandInvoker;
import campusevents.controller.EventController;
import campusevents.model.CampusEventFacade;
import campusevents.model.participant.ParticipantType;
import campusevents.model.policy.FifoPriorityPolicy;
import campusevents.model.policy.StaffFirstPriorityPolicy;
import campusevents.view.ConsoleView;
import java.time.LocalDate;
import java.util.EnumSet;

/**
 * Scripted, reproducible demo. Run it and read the output top to bottom:
 * every step names the pattern it exercises.
 */
public class Main {

    private static void step(String text) {
        System.out.println();
        System.out.println("=== " + text);
    }

    public static void main(String[] args) {
        ConsoleView view = new ConsoleView();
        CampusEventFacade facade = new CampusEventFacade();
        CommandInvoker invoker = new CommandInvoker();
        EventController controller = new EventController(view, facade, invoker);

        step("1. Sample data: participants and events (Facade, Observer: CREATED)");
        facade.addParticipant("P1", "Sara", "STUDENT");
        facade.addParticipant("P2", "Omar", "STUDENT");
        facade.addParticipant("P3", "Nour", "STUDENT");
        facade.addParticipant("P4", "Mona", "STUDENT");
        facade.addParticipant("S1", "Dr. Hany", "STAFF");
        LocalDate day = LocalDate.of(2026, 12, 20);
        controller.createEvent("AI Workshop", day, 2, true, new StaffFirstPriorityPolicy()); // E1
        controller.createEvent("Career Fair", day.plusDays(1), 1, true, new FifoPriorityPolicy()); // E2
        controller.createEvent("Robotics Talk", day.plusDays(2), 1, false, new FifoPriorityPolicy()); // E3
        controller.createEvent("Open Lab 1", day.plusDays(3), 10, true, new FifoPriorityPolicy()); // E4
        controller.createEvent("Open Lab 2", day.plusDays(4), 10, true, new FifoPriorityPolicy()); // E5
        controller.createEvent("Faculty Meeting", day.plusDays(5), 5, true, new FifoPriorityPolicy(),
                EnumSet.of(ParticipantType.STAFF)); // E6: staff only
        controller.createEvent("", day, 5, true, new FifoPriorityPolicy()); // invalid: no title
        controller.searchEvents("");

        step("2. E1 (capacity 2): two registrations fill it (Command, State: OPEN -> FULL)");
        controller.register("P1", "E1");
        controller.register("P2", "E1");

        step("3. E1 full: Nour, then Dr. Hany are waitlisted (State: FULL)");
        controller.register("P3", "E1");
        controller.register("S1", "E1");

        step("4. Invalid: duplicate registration");
        controller.register("P1", "E1");

        step("5. Sara cancels E1: staff-first Strategy promotes Dr. Hany, not Nour");
        controller.cancel("P1", "E1");
        controller.searchEvents("AI");

        step("6. E2 (FIFO policy): Mona takes the seat, Omar then Dr. Hany wait");
        controller.register("P4", "E2");
        controller.register("P2", "E2");
        controller.register("S1", "E2");

        step("7. Mona cancels E2: FIFO Strategy promotes Omar (first in line), not the staff member");
        controller.cancel("P4", "E2");

        step("8. E3 has no waiting list: second registration is rejected");
        controller.register("P1", "E3");
        controller.register("P4", "E3");

        step("9. Audience rule (Strategy, eligibility): E6 is staff-only, a student is refused, staff is accepted");
        controller.register("P1", "E6");
        controller.register("S1", "E6");

        step("10. Attendance (Command) and invalid attendance");
        controller.markAttendance("S1", "E1");
        controller.markAttendance("P3", "E1");   // rejected: Nour is only waitlisted
        controller.undoLast();                   // undoes the last SUCCESSFUL command: Dr. Hany's attendance
        controller.markAttendance("S1", "E1");   // marked again

        step("11. Invalid cancellation: Mona is not registered for E1");
        controller.cancel("P4", "E1");

        step("12. Undo (Command): Mona registers for Open Lab 1, then the registration is undone");
        controller.register("P4", "E4");
        controller.undoLast();

        step("13. Registration limit (Strategy): Omar already has E1 and E2, takes Open Lab 1 (3rd), Open Lab 2 is refused");
        controller.register("P2", "E4");
        controller.register("P2", "E5");

        step("14. Update event: E3 capacity 1 -> 2, then Nour can register (State, Facade)");
        controller.updateEvent("E3", "Robotics Talk", day.plusDays(2), 2);
        controller.register("P3", "E3");

        step("15. Close E1: waiting people are released, new registrations are rejected (State: CLOSED)");
        controller.closeRegistration("E1");
        controller.register("P4", "E1");
        controller.closeRegistration("E1");      // invalid: already closed

        step("16. Final state of all events");
        controller.searchEvents("");
    }
}
