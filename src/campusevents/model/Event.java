package campusevents.model;

import campusevents.model.participant.ParticipantType;
import campusevents.model.policy.PriorityPolicy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Context of the State pattern. It never asks "if full / if closed":
 * register, cancel and close are delegated to the current EventState.
 * 'registrations' holds the active ones (CONFIRMED, ATTENDED, WAITLISTED).
 */
public class Event {
    private final String eventId;
    private String title;
    private LocalDate date;
    private int capacity;
    private final boolean waitlistAllowed;
    private final Set<ParticipantType> allowedAudience = EnumSet.allOf(ParticipantType.class);
    private final List<Registration> registrations = new ArrayList<>();
    private final Waitlist waitlist;
    private EventState state = new OpenState();

    public Event(String eventId, String title, LocalDate date, int capacity,
                 boolean waitlistAllowed, PriorityPolicy policy) {
        validate(title, date, capacity);
        if (policy == null) {
            throw new IllegalArgumentException("Invalid event: a priority policy is required.");
        }
        this.eventId = eventId;
        this.title = title;
        this.date = date;
        this.capacity = capacity;
        this.waitlistAllowed = waitlistAllowed;
        this.waitlist = new Waitlist(policy);
    }

    private static void validate(String title, LocalDate date, int capacity) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid event: title is required.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Invalid event: date is required.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Invalid event: capacity must be at least 1.");
        }
    }

    // ----- delegated to the current state -----
    public void register(Registration r) {
        state.register(this, r);
    }

    public void cancel(Registration r) {
        state.cancel(this, r);
    }

    public void close() {
        state.close(this);
    }

    public boolean canPromote() {
        return state.canPromote();
    }

    public String getStatusName() {
        return state.getName();
    }

    public void setState(EventState s) {
        this.state = s;
    }

    /** Limits registration to the given participant types (default: everyone). */
    public void restrictAudience(Set<ParticipantType> audience) {
        if (audience == null || audience.isEmpty()) {
            throw new IllegalArgumentException("Invalid event: at least one participant type must be allowed.");
        }
        allowedAudience.clear();
        allowedAudience.addAll(audience);
    }

    /** Changes title/date/capacity. The capacity cannot drop below the seats already taken. */
    public void update(String newTitle, LocalDate newDate, int newCapacity) {
        validate(newTitle, newDate, newCapacity);
        int taken = seatsTaken();
        if (newCapacity < taken) {
            throw new RegistrationException("Cannot reduce capacity to " + newCapacity
                    + ": " + taken + " seats are already taken.");
        }
        this.title = newTitle;
        this.date = newDate;
        this.capacity = newCapacity;
        state.capacityChanged(this);
    }

    // ----- queries -----
    public int getAvailableSeats() {
        return capacity - seatsTaken();
    }

    public int getWaitlistedCount() {
        int n = 0;
        for (Registration r : registrations) {
            if (r.getStatus() == RegistrationStatus.WAITLISTED) {
                n++;
            }
        }
        return n;
    }

    /** The active registration of this participant, or null. */
    public Registration findActiveRegistration(String participantId) {
        for (Registration r : registrations) {
            if (r.getParticipant().getParticipantId().equals(participantId)) {
                return r;
            }
        }
        return null;
    }

    public List<Registration> getRegistrations() {
        return Collections.unmodifiableList(registrations);
    }

    public Waitlist getWaitlist() {
        return waitlist;
    }

    public Set<ParticipantType> getAllowedAudience() {
        return Collections.unmodifiableSet(allowedAudience);
    }

    public String getEventId() {
        return eventId;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isWaitlistAllowed() {
        return waitlistAllowed;
    }

    // ----- helpers for the state classes (same package only) -----
    void addRegistration(Registration r) {
        if (!registrations.contains(r)) {
            registrations.add(r);
        }
    }

    void releaseRegistration(Registration r) {
        if (!registrations.contains(r)) {
            throw new RegistrationException("That registration does not belong to '" + title + "'.");
        }
        boolean wasWaitlisted = (r.getStatus() == RegistrationStatus.WAITLISTED);
        r.cancel(); // validates the status change first
        registrations.remove(r);
        if (wasWaitlisted) {
            waitlist.remove(r);
        }
    }

    private int seatsTaken() {
        int n = 0;
        for (Registration r : registrations) {
            if (r.holdsSeat()) {
                n++;
            }
        }
        return n;
    }

    @Override
    public String toString() {
        return eventId + " | " + title + " | " + date + " | " + getStatusName()
                + " | seats " + getAvailableSeats() + "/" + capacity
                + " | waitlist " + getWaitlistedCount() + (waitlistAllowed ? "" : " (none allowed)")
                + (allowedAudience.size() < ParticipantType.values().length ? " | only " + allowedAudience : "");
    }
}
