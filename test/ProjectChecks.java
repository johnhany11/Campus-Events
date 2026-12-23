import campusevents.model.*;
import campusevents.model.policy.*;
import campusevents.model.participant.ParticipantType;
import java.io.OutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.EnumSet;

/** Automated checks of the integrated project (State, registration rules, policies, facade). */
public class ProjectChecks {
    static final PrintStream REAL = System.out;
    static int failed = 0, total = 0;

    static void check(String what, boolean ok) {
        total++;
        if (!ok) failed++;
        REAL.println((ok ? "PASS  " : "FAIL  ") + what);
    }

    static boolean rejected(Runnable r, String partOfMessage) {
        try { r.run(); return false; }
        catch (RegistrationException | IllegalArgumentException ex) { return ex.getMessage().contains(partOfMessage); }
    }

    static CampusEventFacade fresh() {
        CampusEventFacade f = new CampusEventFacade();
        f.addParticipant("A", "Ann", "STUDENT");
        f.addParticipant("B", "Bob", "STUDENT");
        f.addParticipant("C", "Cat", "STUDENT");
        f.addParticipant("S", "Sam", "STAFF");
        return f;
    }

    static RegistrationStatus st(Event e, String pid) {
        Registration r = e.findActiveRegistration(pid);
        return r == null ? null : r.getStatus();
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(new OutputStream() { public void write(int b) { } })); // hide observer output
        LocalDate d = LocalDate.of(2026, 12, 20);

        // --- State transitions
        CampusEventFacade f = fresh();
        Event e = f.createEvent("T", d, 2, true, new FifoPriorityPolicy());
        check("new event is OPEN", e.getStatusName().equals("OPEN"));
        f.register("A", e.getEventId()); f.register("B", e.getEventId());
        check("OPEN -> FULL when last seat taken", e.getStatusName().equals("FULL") && e.getAvailableSeats() == 0);
        f.register("C", e.getEventId());
        check("FULL: third person waitlisted", st(e, "C") == RegistrationStatus.WAITLISTED);
        f.cancel("A", e.getEventId());
        check("cancel promotes waitlisted person, event FULL again", st(e, "C") == RegistrationStatus.CONFIRMED && e.getStatusName().equals("FULL"));
        f.cancel("B", e.getEventId());
        check("FULL -> OPEN when nobody waits", e.getStatusName().equals("OPEN") && e.getAvailableSeats() == 1);

        // --- Closed state
        f.closeRegistration(e.getEventId());
        check("register on CLOSED rejected", rejected(() -> f.register("A", e.getEventId()), "closed"));
        check("close twice rejected", rejected(() -> f.closeRegistration(e.getEventId()), "already closed"));
        f.cancel("C", e.getEventId());
        check("cancel on CLOSED allowed", e.getAvailableSeats() == 2 && e.getStatusName().equals("CLOSED"));

        // --- Waitlist cancel, duplicates, not registered
        Event w = f.createEvent("W", d, 1, true, new FifoPriorityPolicy());
        f.register("A", w.getEventId()); f.register("B", w.getEventId());
        f.cancel("B", w.getEventId());
        check("waitlisted person can cancel; event stays FULL", w.getStatusName().equals("FULL") && w.getWaitlistedCount() == 0 && w.getWaitlist().isEmpty());
        check("duplicate rejected", rejected(() -> f.register("A", w.getEventId()), "Duplicate"));
        check("cancel when not registered rejected", rejected(() -> f.cancel("C", w.getEventId()), "Invalid cancellation"));
        check("unknown event rejected", rejected(() -> f.register("A", "E99"), "Event not found"));
        check("unknown participant rejected", rejected(() -> f.register("ZZ", w.getEventId()), "Participant not found"));

        // --- No waitlist
        Event n = f.createEvent("N", d, 1, false, new FifoPriorityPolicy());
        f.register("A", n.getEventId());
        check("full without waitlist rejected", rejected(() -> f.register("B", n.getEventId()), "no waiting list"));
        check("rejected request leaves no registration", st(n, "B") == null);

        // --- Strategy: staff first vs FIFO
        Event sf = f.createEvent("SF", d, 1, true, new StaffFirstPriorityPolicy());
        f.register("A", sf.getEventId()); f.register("B", sf.getEventId()); f.register("S", sf.getEventId());
        f.cancel("A", sf.getEventId());
        check("StaffFirst promotes staff over earlier student", st(sf, "S") == RegistrationStatus.CONFIRMED && st(sf, "B") == RegistrationStatus.WAITLISTED);
        Event ff = f.createEvent("FF", d, 1, true, new FifoPriorityPolicy());
        f.register("A", ff.getEventId()); f.register("B", ff.getEventId()); f.register("S", ff.getEventId());
        f.cancel("A", ff.getEventId());
        check("FIFO promotes earlier student over staff", st(ff, "B") == RegistrationStatus.CONFIRMED && st(ff, "S") == RegistrationStatus.WAITLISTED);

        // --- Attendance
        Event at = f.createEvent("AT", d, 1, true, new FifoPriorityPolicy());
        f.register("A", at.getEventId()); f.register("B", at.getEventId());
        f.markAttendance("A", at.getEventId());
        check("attended keeps seat taken", at.getAvailableSeats() == 0 && st(at, "A") == RegistrationStatus.ATTENDED);
        check("double check-in rejected", rejected(() -> f.markAttendance("A", at.getEventId()), "Invalid status change"));
        check("waitlisted cannot attend", rejected(() -> f.markAttendance("B", at.getEventId()), "Invalid status change"));
        check("attended cannot cancel", rejected(() -> f.cancel("A", at.getEventId()), "Invalid status change"));
        f.unmarkAttendance("A", at.getEventId());
        check("attendance undone -> CONFIRMED", st(at, "A") == RegistrationStatus.CONFIRMED);

        // --- Update
        CampusEventFacade h = fresh();
        Event up = h.createEvent("UP", d, 1, true, new FifoPriorityPolicy());
        h.register("A", up.getEventId()); h.register("B", up.getEventId());
        h.updateEvent(up.getEventId(), "UP", d, 2);
        check("capacity increase promotes the waitlisted person", st(up, "B") == RegistrationStatus.CONFIRMED && up.getStatusName().equals("FULL"));
        check("capacity below taken seats rejected", rejected(() -> h.updateEvent(up.getEventId(), "UP", d, 1), "Cannot reduce capacity"));
        check("invalid update (capacity 0) rejected", rejected(() -> h.updateEvent(up.getEventId(), "UP", d, 0), "capacity"));

        // --- Eligibility limit (3 active registrations)
        CampusEventFacade g = fresh();
        Event[] ev = new Event[4];
        for (int i = 0; i < 4; i++) ev[i] = g.createEvent("L" + i, d, 5, true, new FifoPriorityPolicy());
        for (int i = 0; i < 3; i++) g.register("A", ev[i].getEventId());
        check("4th active registration refused by limit policy", rejected(() -> g.register("A", ev[3].getEventId()), "limit"));
        g.cancel("A", ev[0].getEventId());
        g.register("A", ev[3].getEventId());
        check("limit frees up after a cancellation", st(ev[3], "A") == RegistrationStatus.CONFIRMED);
        Event full = g.createEvent("F", d, 1, false, new FifoPriorityPolicy());
        g.register("B", full.getEventId());
        try { g.register("C", full.getEventId()); } catch (RegistrationException ex) { }
        for (int i = 0; i < 3; i++) g.register("C", ev[i + 1].getEventId());
        check("rejected request does not use up the limit", st(ev[3], "C") == RegistrationStatus.CONFIRMED);

        // --- Audience policy
        CampusEventFacade a = fresh();
        Event staffOnly = a.createEvent("Staff", d, 3, true, new FifoPriorityPolicy(), EnumSet.of(ParticipantType.STAFF));
        check("student refused by audience policy", rejected(() -> a.register("A", staffOnly.getEventId()), "not allowed"));
        a.register("S", staffOnly.getEventId());
        check("staff accepted for staff-only event", st(staffOnly, "S") == RegistrationStatus.CONFIRMED);
        check("student refusal leaves no registration", st(staffOnly, "A") == null);
        check("empty audience rejected", rejected(() -> a.createEvent("X", d, 3, true, new FifoPriorityPolicy(), EnumSet.noneOf(ParticipantType.class)), "participant type"));

        // --- Closing releases the waitlist
        CampusEventFacade c = fresh();
        Event cl = c.createEvent("CL", d, 1, true, new FifoPriorityPolicy());
        c.register("A", cl.getEventId()); c.register("B", cl.getEventId()); c.register("C", cl.getEventId());
        c.closeRegistration(cl.getEventId());
        check("close releases waitlisted people", cl.getWaitlistedCount() == 0 && cl.getWaitlist().isEmpty()
                && st(cl, "B") == null && st(cl, "C") == null && st(cl, "A") == RegistrationStatus.CONFIRMED);
        Event[] more = new Event[3];
        for (int i = 0; i < 3; i++) more[i] = c.createEvent("M" + i, d, 5, true, new FifoPriorityPolicy());
        for (int i = 0; i < 3; i++) c.register("B", more[i].getEventId());
        check("released waitlist frees the person's registration limit", st(more[2], "B") == RegistrationStatus.CONFIRMED);

        // --- Undo of a cancel (what the Command undo does)
        CampusEventFacade u = fresh();
        Event ue = u.createEvent("U", d, 1, true, new FifoPriorityPolicy());
        u.register("A", ue.getEventId()); u.register("B", ue.getEventId());
        u.cancel("A", ue.getEventId());   // B is promoted
        u.register("A", ue.getEventId()); // undo of the cancel
        check("undo of a cancel after promotion puts the person on the waitlist", st(ue, "A") == RegistrationStatus.WAITLISTED && st(ue, "B") == RegistrationStatus.CONFIRMED);

        // --- Event validation
        check("blank title rejected", rejected(() -> g.createEvent(" ", d, 3, true, new FifoPriorityPolicy()), "title"));
        check("capacity 0 rejected", rejected(() -> g.createEvent("X", d, 0, true, new FifoPriorityPolicy()), "capacity"));
        check("search is case-insensitive", g.searchEvents("l1").size() == 1 && g.searchEvents("").size() == 5);

        System.setOut(REAL);
        REAL.println("\n" + (total - failed) + "/" + total + " checks passed");
        if (failed > 0) System.exit(1);
    }
}
