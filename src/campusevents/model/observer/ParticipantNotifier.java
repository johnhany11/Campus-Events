package campusevents.model.observer;

import campusevents.model.EventChange;

/** Concrete observer: turns every event change into a readable notice for the participant. */
public class ParticipantNotifier extends EventObserver {
    @Override
    public void onEventChanged(EventChange change) {
        System.out.println("[Notice] " + message(change));
    }

    private String message(EventChange c) {
        String who = "To " + c.getParticipantId() + ": ";
        String event = c.getEventId();
        switch (c.getType()) {
            case "CREATED":
                return "Event " + event + " is open for registration (" + c.getAvailableSeats() + " seats).";
            case "UPDATED":
                return "Event " + event + " was updated (" + c.getAvailableSeats() + " seats free).";
            case "CLOSED":
                return "Registration for event " + event + " is now closed.";
            case "REGISTERED":
                return who + "your seat for " + event + " is confirmed (" + c.getAvailableSeats() + " seats left).";
            case "WAITLISTED":
                return who + event + " is full, you are on the waiting list.";
            case "PROMOTED":
                return who + "a seat opened up, you are now confirmed for " + event + ".";
            case "CANCELLED":
                return who + "your registration for " + event + " was cancelled.";
            case "WAITLIST_CLEARED":
                return who + "registration for " + event + " closed, you were removed from the waiting list.";
            case "ATTENDED":
                return who + "your attendance at " + event + " was recorded.";
            case "ATTENDANCE_REVOKED":
                return who + "your attendance at " + event + " was removed.";
            default:
                return c.toString();
        }
    }
}
