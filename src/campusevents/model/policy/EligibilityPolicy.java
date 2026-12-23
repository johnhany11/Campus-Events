package campusevents.model.policy;

import campusevents.model.Event;
import campusevents.model.participant.Participant;

public abstract class EligibilityPolicy {

    public abstract boolean isEligible(
        Participant participant,
        Event event,
        int value
    );

    public abstract String getReason();
}