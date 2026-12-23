package campusevents.model.policy;

import campusevents.model.Event;
import campusevents.model.participant.Participant;

public class RegistrationLimitPolicy extends EligibilityPolicy {

    private int maxRegistrations;
    private String reason;

    public RegistrationLimitPolicy(int maxRegistrations) {
        this.maxRegistrations = maxRegistrations;
    }

    @Override
    public boolean isEligible(
            Participant participant,
            Event event,
            int activeRegistrationCount) {

        if (activeRegistrationCount >= maxRegistrations) {

            reason = "Registration limit exceeded";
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