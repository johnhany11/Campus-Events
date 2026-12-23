package campusevents.model;

import campusevents.model.observer.EventPublisher;
import campusevents.model.participant.Participant;
import campusevents.model.policy.EligibilityPolicy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Registration rules. The service decides WHAT may happen (duplicates, eligibility,
 * "not registered"); the event's current State decides HOW (confirm, waitlist, reject).
 * Every successful change is published so the observers react independently.
 */
public class RegistrationService {
    private final EventPublisher publisher;
    private final EligibilityPolicy[] policies;
    /** participantId -> number of active (confirmed or waitlisted) registrations. */
    private final Map<String, Integer> activeCounts = new HashMap<>();

    public RegistrationService(EventPublisher publisher, EligibilityPolicy... policies) {
        this.publisher = publisher;
        this.policies = policies;
    }

    public Registration register(Participant p, Event e) {
        if (e.findActiveRegistration(p.getParticipantId()) != null) {
            throw new RegistrationException("Duplicate registration: " + p.getName()
                    + " is already registered for '" + e.getTitle() + "'.");
        }
        int active = activeCount(p);
        for (EligibilityPolicy policy : policies) {
            if (!policy.isEligible(p, e, active)) {
                throw new RegistrationException(p.getName() + " cannot register: " + policy.getReason() + ".");
            }
        }
        Registration r = new Registration(p);
        e.register(r); // State decides: confirm, waitlist, or throw
        activeCounts.put(p.getParticipantId(), active + 1);
        publish(r.getStatus() == RegistrationStatus.CONFIRMED ? "REGISTERED" : "WAITLISTED", e, p);
        return r;
    }

    public void cancel(Participant p, Event e) {
        Registration r = requireRegistration(p, e, "Invalid cancellation");
        boolean freedSeat = r.holdsSeat();
        e.cancel(r);
        activeCounts.put(p.getParticipantId(), Math.max(0, activeCount(p) - 1));
        publish("CANCELLED", e, p);
        if (freedSeat) {
            fillFreeSeats(e);
        }
    }

    public void markAttendance(Participant p, Event e) {
        Registration r = requireRegistration(p, e, "Attendance rejected");
        r.markAttended(); // rejects waitlisted people and double check-in
        publish("ATTENDED", e, p);
    }

    public void unmarkAttendance(Participant p, Event e) {
        Registration r = requireRegistration(p, e, "Attendance rejected");
        r.unmarkAttended();
        publish("ATTENDANCE_REVOKED", e, p);
    }

    /** Seat-release handling: give free seats to people on the waitlist, one by one. */
    public void fillFreeSeats(Event e) {
        while (e.canPromote() && !e.getWaitlist().isEmpty()) {
            Registration next = e.getWaitlist().pollNext(); // Strategy picks who
            e.register(next);                               // Open state confirms them
            publish("PROMOTED", e, next.getParticipant());
        }
    }

    /** Registration closed: nobody can be promoted any more, so waiting people are released. */
    public void clearWaitlist(Event e) {
        for (Registration r : new ArrayList<>(e.getRegistrations())) {
            if (r.getStatus() == RegistrationStatus.WAITLISTED) {
                Participant p = r.getParticipant();
                e.cancel(r);
                activeCounts.put(p.getParticipantId(), Math.max(0, activeCount(p) - 1));
                publish("WAITLIST_CLEARED", e, p);
            }
        }
    }

    private Registration requireRegistration(Participant p, Event e, String prefix) {
        Registration r = e.findActiveRegistration(p.getParticipantId());
        if (r == null) {
            throw new RegistrationException(prefix + ": " + p.getName()
                    + " has no registration for '" + e.getTitle() + "'.");
        }
        return r;
    }

    private int activeCount(Participant p) {
        Integer n = activeCounts.get(p.getParticipantId());
        return (n == null) ? 0 : n;
    }

    private void publish(String type, Event e, Participant p) {
        publisher.publish(new EventChange(type, e.getEventId(), p.getParticipantId(), e.getAvailableSeats()));
    }
}
