package campusevents.model;

/**
 * Thrown for every rejected registration operation (duplicate, full event without
 * waitlist, closed event, invalid cancellation, invalid status change...).
 * Unchecked, so the controller can catch it and show the reason to the view.
 */
public class RegistrationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public RegistrationException(String reason) {
        super(reason);
    }
}
