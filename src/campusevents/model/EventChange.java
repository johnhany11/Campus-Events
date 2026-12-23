package campusevents.model;

/**
 * Immutable event change notification published to observers (Observer pattern).
 */
public class EventChange {
    private final String type;
    private final String eventId;
    private final String participantId;
    private final int availableSeats;

    public EventChange(String type, String eventId, String participantId, int availableSeats) {
        this.type = type;
        this.eventId = eventId;
        this.participantId = participantId;
        this.availableSeats = availableSeats;
    }

    public String getType() {
        return type;
    }

    public String getEventId() {
        return eventId;
    }

    public String getParticipantId() {
        return participantId;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    @Override
    public String toString() {
        return String.format("EventChange[type=%s, eventId=%s, participantId=%s, availableSeats=%d]",
            type, eventId, participantId, availableSeats);
    }
}
