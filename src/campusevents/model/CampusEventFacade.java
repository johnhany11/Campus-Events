package campusevents.model;

import campusevents.model.observer.AuditLog;
import campusevents.model.observer.EventObserver;
import campusevents.model.observer.EventPublisher;
import campusevents.model.observer.ParticipantNotifier;
import campusevents.model.participant.Participant;
import campusevents.model.participant.ParticipantType;
import campusevents.model.policy.AudiencePolicy;
import campusevents.model.policy.PriorityPolicy;
import campusevents.model.policy.RegistrationLimitPolicy;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Facade providing a single entry point to the campus events subsystem.
 * Wires together EventService, ParticipantService, RegistrationService and
 * EventPublisher (Facade pattern).
 * Registration changes (REGISTERED, WAITLISTED, PROMOTED, CANCELLED, ATTENDED) are
 * published by RegistrationService; the facade publishes CREATED, UPDATED and CLOSED.
 */
public class CampusEventFacade {
    private static final int MAX_ACTIVE_REGISTRATIONS = 3;

    private final EventService eventService = new EventService();
    private final ParticipantService participantService = new ParticipantService();
    private final EventPublisher publisher = new EventPublisher();
    private final RegistrationService registrationService;

    public CampusEventFacade() {
        // Interchangeable eligibility rules (Strategy), checked in this order
        registrationService = new RegistrationService(publisher,
            new AudiencePolicy(),
            new RegistrationLimitPolicy(MAX_ACTIVE_REGISTRATIONS));

        // Wire up the observers (Observer pattern)
        publisher.subscribe(new ParticipantNotifier());
        publisher.subscribe(new AuditLog());
    }

    public Event createEvent(String title, LocalDate date, int capacity,
                             boolean waitlistAllowed, PriorityPolicy policy) {
        Event event = eventService.create(title, date, capacity, waitlistAllowed, policy);
        publisher.publish(new EventChange("CREATED", event.getEventId(), "",
            event.getAvailableSeats()));
        return event;
    }

    /** Creates an event that only the given participant types may register for. */
    public Event createEvent(String title, LocalDate date, int capacity,
                             boolean waitlistAllowed, PriorityPolicy policy,
                             Set<ParticipantType> audience) {
        Event event = eventService.create(title, date, capacity, waitlistAllowed, policy, audience);
        publisher.publish(new EventChange("CREATED", event.getEventId(), "",
            event.getAvailableSeats()));
        return event;
    }

    public void updateEvent(String id, String title, LocalDate date, int capacity)
            throws RegistrationException {
        eventService.update(id, title, date, capacity);
        Event event = eventService.findById(id);
        publisher.publish(new EventChange("UPDATED", event.getEventId(), "",
            event.getAvailableSeats()));
        registrationService.fillFreeSeats(event); // a bigger capacity may free seats
    }

    public List<Event> searchEvents(String keyword) {
        return eventService.search(keyword);
    }

    public Event findEvent(String id) {
        return eventService.findById(id);
    }

    public void addParticipant(String id, String name, String type) {
        if ("STAFF".equalsIgnoreCase(type)) {
            participantService.createStaff(id, name);
        } else {
            participantService.createStudent(id, name);
        }
    }

    public void register(String participantId, String eventId) throws RegistrationException {
        registrationService.register(findParticipant(participantId), eventService.findById(eventId));
    }

    public void cancel(String participantId, String eventId) throws RegistrationException {
        registrationService.cancel(findParticipant(participantId), eventService.findById(eventId));
    }

    public void markAttendance(String participantId, String eventId) throws RegistrationException {
        registrationService.markAttendance(findParticipant(participantId), eventService.findById(eventId));
    }

    public void unmarkAttendance(String participantId, String eventId) throws RegistrationException {
        registrationService.unmarkAttendance(findParticipant(participantId), eventService.findById(eventId));
    }

    public void closeRegistration(String eventId) throws RegistrationException {
        Event event = eventService.findById(eventId);
        event.close();
        publisher.publish(new EventChange("CLOSED", eventId, "", event.getAvailableSeats()));
        registrationService.clearWaitlist(event); // nobody on the waitlist can be promoted now
    }

    public void subscribe(EventObserver observer) {
        publisher.subscribe(observer);
    }

    private Participant findParticipant(String participantId) {
        Participant participant = participantService.findById(participantId);
        if (participant == null) {
            throw new RegistrationException("Participant not found: " + participantId);
        }
        return participant;
    }
}
