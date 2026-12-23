package campusevents.model;

import campusevents.model.participant.ParticipantType;
import campusevents.model.policy.PriorityPolicy;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Owns the events (in-memory). Used by CampusEventFacade. */
public class EventService {
    private final Map<String, Event> events = new LinkedHashMap<>();
    private int nextNumber = 1;

    public Event create(String title, LocalDate date, int capacity,
                        boolean waitlistAllowed, PriorityPolicy policy) {
        return create(title, date, capacity, waitlistAllowed, policy, null);
    }

    /** Same as above, but only the given participant types may register (null = everyone). */
    public Event create(String title, LocalDate date, int capacity,
                        boolean waitlistAllowed, PriorityPolicy policy,
                        Set<ParticipantType> audience) {
        String id = "E" + nextNumber;
        Event e = new Event(id, title, date, capacity, waitlistAllowed, policy); // validates
        if (audience != null) {
            e.restrictAudience(audience);                                         // validates
        }
        nextNumber++;
        events.put(id, e);
        return e;
    }

    public void update(String id, String title, LocalDate date, int capacity) {
        findById(id).update(title, date, capacity);
    }

    /** Case-insensitive title search. An empty keyword lists every event. */
    public List<Event> search(String keyword) {
        String k = (keyword == null) ? "" : keyword.trim().toLowerCase();
        List<Event> result = new ArrayList<>();
        for (Event e : events.values()) {
            if (k.isEmpty() || e.getTitle().toLowerCase().contains(k)) {
                result.add(e);
            }
        }
        return result;
    }

    public Event findById(String id) {
        Event e = events.get(id);
        if (e == null) {
            throw new RegistrationException("Event not found: " + id);
        }
        return e;
    }
}
