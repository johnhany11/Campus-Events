package campusevents.model.policy;

import campusevents.model.Event;
import campusevents.model.participant.Participant;

public class AudiencePolicy extends EligibilityPolicy {

    private String reason;

    @Override
    public boolean isEligible(
            Participant participant,
            Event event,
            int value) {

        if (participant == null || event == null) {
            reason = "Invalid participant or event";
            return false;
        }

        if (!event.getAllowedAudience().contains(
                participant.getType())) {

            reason = "Participant type is not allowed";
            return false;
        }

        reason = "Eligible";
        return true;
    }

    @Override
    public String getReason() {
        return reason;
    }
}