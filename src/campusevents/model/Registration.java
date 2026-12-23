package campusevents.model;

import campusevents.model.participant.Participant;

/**
 * One participant's registration for one event. Valid status changes only:
 *   PENDING    -> CONFIRMED | WAITLISTED
 *   WAITLISTED -> CONFIRMED | CANCELLED
 *   CONFIRMED  -> CANCELLED | ATTENDED
 *   ATTENDED   -> CONFIRMED   (attendance undone)
 * Anything else is an "invalid status change" and is rejected.
 */
public class Registration {
    private final Participant participant;
    private RegistrationStatus status = RegistrationStatus.PENDING;

    public Registration(Participant participant) {
        if (participant == null) {
            throw new RegistrationException("A registration needs a participant.");
        }
        this.participant = participant;
    }

    public Participant getParticipant() {
        return participant;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    /** True when this registration occupies a seat (confirmed or already attended). */
    public boolean holdsSeat() {
        return status == RegistrationStatus.CONFIRMED || status == RegistrationStatus.ATTENDED;
    }

    public void confirm() {
        moveTo(RegistrationStatus.CONFIRMED, RegistrationStatus.PENDING, RegistrationStatus.WAITLISTED);
    }

    public void putOnWaitlist() {
        moveTo(RegistrationStatus.WAITLISTED, RegistrationStatus.PENDING);
    }

    public void cancel() {
        moveTo(RegistrationStatus.CANCELLED, RegistrationStatus.CONFIRMED, RegistrationStatus.WAITLISTED);
    }

    public void markAttended() {
        moveTo(RegistrationStatus.ATTENDED, RegistrationStatus.CONFIRMED);
    }

    public void unmarkAttended() {
        moveTo(RegistrationStatus.CONFIRMED, RegistrationStatus.ATTENDED);
    }

    private void moveTo(RegistrationStatus target, RegistrationStatus... allowedFrom) {
        for (RegistrationStatus s : allowedFrom) {
            if (status == s) {
                status = target;
                return;
            }
        }
        throw new RegistrationException("Invalid status change: " + status + " -> " + target);
    }

    @Override
    public String toString() {
        return participant.getName() + " [" + status + "]";
    }
}
